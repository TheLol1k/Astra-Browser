package app.astra.browser.engine

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.MimeTypeMap
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import app.astra.browser.data.AstraShield
import app.astra.browser.model.DownloadItem
import app.astra.browser.model.WebThemeMode
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream

data class LongPressTarget(
  val url: String,
  val isImage: Boolean,
)

class WebViewPool(
  private val context: Context,
  private val onTabUpdated: (tabId: String, url: String?, title: String?, loading: Boolean?, progress: Int?, canBack: Boolean, canForward: Boolean) -> Unit,
  private val onBlockedRequest: () -> Unit,
  private val onHistoryRecord: (title: String, url: String) -> Unit,
  private val onEnterFullscreen: (View, WebChromeClient.CustomViewCallback) -> Unit,
  private val onExitFullscreen: () -> Unit,
  private val onShowFileChooserRequest: (ValueCallback<Array<Uri>>, WebChromeClient.FileChooserParams) -> Unit,
  private val onLongPressTarget: (LongPressTarget) -> Unit,
  private val onDownloadRecorded: (DownloadItem) -> Unit,
  private val isBlockTrackersEnabled: () -> Boolean,
  private val isYLiteEnabled: () -> Boolean,
  private val isDesktopModeEnabled: () -> Boolean,
  private val getWebThemeMode: () -> WebThemeMode,
) {
  private val views = LinkedHashMap<String, WebView>()
  private var prewarmedWebView: WebView? = null
  private val mainHandler = Handler(Looper.getMainLooper())
  val thumbnails = mutableStateMapOf<String, ImageBitmap>()
  private val desktopUa =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Safari/537.36"

  /** Captures a lightweight (~340px wide, RGB_565) preview of a tab for Chrome-style tab cards. */
  fun captureThumbnail(tabId: String) {
    val wv = views[tabId] ?: return
    if (wv.width <= 0 || wv.height <= 0) return
    runCatching {
      val targetW = 340
      val scale = targetW.toFloat() / wv.width.toFloat()
      val targetH = (wv.height * scale).toInt().coerceIn(200, 560)
      val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.RGB_565)
      val canvas = Canvas(bmp)
      canvas.scale(scale, scale)
      canvas.translate(-wv.scrollX.toFloat(), -wv.scrollY.toFloat())
      wv.draw(canvas)
      thumbnails[tabId] = bmp.asImageBitmap()
    }
  }

  /** Pre-initializes Chromium WebView on idle so first navigation has zero cold-start lag. */
  fun prewarm() {
    if (prewarmedWebView == null && views.isEmpty()) {
      runCatching {
        prewarmedWebView = WebView(context).apply {
          setBackgroundColor(0xFF090B14.toInt())
        }
      }
    }
  }

  fun getOrCreate(tabId: String, isIncognito: Boolean): WebView {
    views[tabId]?.let { return it }
    val base = prewarmedWebView?.also { prewarmedWebView = null } ?: WebView(context)
    val wv = configureWebView(base, tabId, isIncognito)
    views[tabId] = wv
    return wv
  }

  fun getExisting(tabId: String): WebView? = views[tabId]

  fun destroy(tabId: String, keepThumbnail: Boolean = false) {
    if (!keepThumbnail) thumbnails.remove(tabId)
    views.remove(tabId)?.let { wv ->
      wv.stopLoading()
      wv.loadUrl("about:blank")
      wv.onPause()
      wv.removeAllViews()
      wv.destroy()
    }
  }

  fun hibernateBackground(activeTabId: String, maxHotTabs: Int = 5): List<String> {
    val hibernated = mutableListOf<String>()
    val candidates = views.keys.filter { it != activeTabId }
    val toDrop = if (maxHotTabs <= 1) candidates else candidates.dropLast((maxHotTabs - 1).coerceAtLeast(0))
    toDrop.forEach { id ->
      captureThumbnail(id)
      destroy(id, keepThumbnail = true)
      hibernated.add(id)
    }
    return hibernated
  }

  fun applyDesktopMode(enabled: Boolean) {
    views.values.forEach { wv ->
      wv.settings.userAgentString = if (enabled) desktopUa else null
      wv.settings.useWideViewPort = true
      wv.settings.loadWithOverviewMode = true
      if (!wv.url.isNullOrBlank() && wv.url != "about:blank") {
        wv.reload()
      }
    }
  }

  private fun isSystemDark(): Boolean {
    val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return night == Configuration.UI_MODE_NIGHT_YES
  }

  private fun applyWebThemeToView(wv: WebView, mode: WebThemeMode, injectNow: Boolean) {
    val wantDark = when (mode) {
      WebThemeMode.DARK -> true
      WebThemeMode.LIGHT -> false
      WebThemeMode.SYSTEM -> isSystemDark()
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      wv.settings.isAlgorithmicDarkeningAllowed = wantDark
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      @Suppress("DEPRECATION")
      wv.settings.forceDark = when (mode) {
        WebThemeMode.DARK -> WebSettings.FORCE_DARK_ON
        WebThemeMode.LIGHT -> WebSettings.FORCE_DARK_OFF
        WebThemeMode.SYSTEM -> WebSettings.FORCE_DARK_AUTO
      }
    }
    if (injectNow && !wv.url.isNullOrBlank() && wv.url != "about:blank") {
      wv.evaluateJavascript(buildWebThemeJs(wantDark), null)
    }
  }

  fun applyWebTheme(mode: WebThemeMode) {
    views.values.forEach { wv ->
      applyWebThemeToView(wv, mode, injectNow = true)
    }
  }

  private fun buildWebThemeJs(dark: Boolean): String {
    val scheme = if (dark) "dark" else "light"
    return """
      (function() {
        var root = document.documentElement;
        if (!root) return;
        root.style.colorScheme = '$scheme';
        var meta = document.querySelector('meta[name="color-scheme"]');
        if (!meta) {
          meta = document.createElement('meta');
          meta.name = 'color-scheme';
          (document.head || root).appendChild(meta);
        }
        meta.content = '$scheme';
        var old = document.getElementById('astra-web-theme-css');
        if (old) old.remove();
        if (${if (dark) "true" else "false"}) {
          var bg = getComputedStyle(document.body || root).backgroundColor;
          var m = bg && bg.match(/rgba?\((\d+),\s*(\d+),\s*(\d+)(?:,\s*([\d.]+))?\)/);
          var isBright = false;
          if (!m || (m[4] !== undefined && parseFloat(m[4]) === 0)) {
            isBright = true;
          } else {
            var lum = 0.299 * parseInt(m[1]) + 0.587 * parseInt(m[2]) + 0.114 * parseInt(m[3]);
            if (lum > 175) isBright = true;
          }
          if (isBright) {
            var st = document.createElement('style');
            st.id = 'astra-web-theme-css';
            st.textContent = 'html { filter: invert(0.92) hue-rotate(180deg) !important; background: #111 !important; } img, video, picture, canvas, svg, [style*="background-image"] { filter: invert(1) hue-rotate(180deg) !important; }';
            (document.head || root).appendChild(st);
          }
        }
      })();
    """.trimIndent()
  }

  fun destroyAll() {
    prewarmedWebView?.destroy()
    prewarmedWebView = null
    views.keys.toList().forEach { destroy(it) }
  }

  /** Downloads any HTTP/HTTPS, data:, or blob: URL (including images from long-press menu). */
  fun downloadUrl(
    url: String,
    userAgent: String? = null,
    contentDisposition: String? = null,
    mimeType: String? = null,
    referer: String? = null,
    sourceWebView: WebView? = null,
  ) {
    when {
      url.startsWith("data:", ignoreCase = true) -> {
        saveDataUrl(url, null, mimeType)
      }
      url.startsWith("blob:", ignoreCase = true) -> {
        val wv = sourceWebView ?: views.values.lastOrNull()
        if (wv != null) {
          val safeUrl = url.replace("\\", "\\\\").replace("'", "\\'")
          val safeMime = (mimeType ?: "").replace("'", "")
          val guessedName = URLUtil.guessFileName(url, contentDisposition, mimeType).replace("'", "")
          val js = """
            (function() {
              fetch('$safeUrl')
                .then(function(r) { return r.blob(); })
                .then(function(b) {
                  var reader = new FileReader();
                  reader.onloadend = function() {
                    if (window.AstraDownloadBridge) {
                      window.AstraDownloadBridge.saveDataUrl(reader.result, '$guessedName', b.type || '$safeMime');
                    }
                  };
                  reader.readAsDataURL(b);
                })
                .catch(function() {});
            })();
          """.trimIndent()
          wv.evaluateJavascript(js, null)
        } else {
          showToast("Не удалось скачать blob-файл")
        }
      }
      url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true) -> {
        runCatching {
          val resolvedMime = mimeType?.takeIf { it.isNotBlank() && it != "application/octet-stream" }
            ?: guessMimeFromUrl(url)
          var fileName = URLUtil.guessFileName(url, contentDisposition, resolvedMime)
          if (fileName.endsWith(".bin") && resolvedMime != null) {
            val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(resolvedMime)
            if (!ext.isNullOrBlank()) fileName = fileName.removeSuffix(".bin") + "." + ext
          }
          val request = DownloadManager.Request(Uri.parse(url)).apply {
            if (!resolvedMime.isNullOrBlank()) setMimeType(resolvedMime)
            val ua = userAgent ?: WebSettings.getDefaultUserAgent(context)
            addRequestHeader("User-Agent", ua)
            CookieManager.getInstance().getCookie(url)?.takeIf { it.isNotBlank() }?.let { cookie ->
              addRequestHeader("Cookie", cookie)
            }
            if (!referer.isNullOrBlank()) {
              addRequestHeader("Referer", referer)
            }
            setTitle(fileName)
            setDescription("Astra Browser")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
          }
          val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
          val dmId = dm.enqueue(request)
          mainHandler.post {
            onDownloadRecorded(
              DownloadItem(
                fileName = fileName,
                url = url,
                mimeType = resolvedMime ?: "",
                downloadManagerId = dmId,
              ),
            )
          }
          showToast("Загрузка: $fileName")
        }.onFailure {
          showToast("Не удалось скачать файл")
        }
      }
      else -> showToast("Неподдерживаемый тип ссылки")
    }
  }

  private fun saveDataUrl(dataUrl: String, preferredName: String?, fallbackMime: String?) {
    runCatching {
      val commaIdx = dataUrl.indexOf(',')
      if (commaIdx <= 0) throw IllegalArgumentException("Invalid data URL")
      val header = dataUrl.substring(5, commaIdx)
      val payload = dataUrl.substring(commaIdx + 1)
      val mime = header.substringBefore(';').ifBlank { fallbackMime ?: "application/octet-stream" }
      val bytes = if (header.contains(";base64", ignoreCase = true)) {
        Base64.decode(payload, Base64.DEFAULT)
      } else {
        Uri.decode(payload).toByteArray(Charsets.UTF_8)
      }
      val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: "bin"
      val fileName = preferredName?.takeIf { it.isNotBlank() && !it.endsWith(".bin") }
        ?: "astra_${System.currentTimeMillis()}.$ext"

      var savedUriStr: String? = null
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
          put(MediaStore.Downloads.DISPLAY_NAME, fileName)
          put(MediaStore.Downloads.MIME_TYPE, mime)
          put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
          ?: throw IllegalStateException("MediaStore insert failed")
        resolver.openOutputStream(itemUri)?.use { it.write(bytes) }
        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(itemUri, values, null, null)
        savedUriStr = itemUri.toString()
      } else {
        @Suppress("DEPRECATION")
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        dir.mkdirs()
        val file = File(dir, fileName)
        FileOutputStream(file).use { it.write(bytes) }
        savedUriStr = Uri.fromFile(file).toString()
      }
      mainHandler.post {
        onDownloadRecorded(
          DownloadItem(
            fileName = fileName,
            url = dataUrl.take(120),
            mimeType = mime,
            savedUri = savedUriStr,
          ),
        )
      }
      showToast("Сохранено в Загрузки: $fileName")
    }.onFailure {
      showToast("Не удалось сохранить файл")
    }
  }

  private fun guessMimeFromUrl(url: String): String? {
    val ext = MimeTypeMap.getFileExtensionFromUrl(url)?.lowercase() ?: return null
    return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
  }

  private fun showToast(msg: String) {
    mainHandler.post { Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
  }

  private inner class DownloadJsBridge {
    @JavascriptInterface
    fun saveDataUrl(dataUrl: String, fileName: String?, mimeType: String?) {
      saveDataUrl(dataUrl, fileName, mimeType)
    }
  }

  @SuppressLint("SetJavaScriptEnabled")
  private fun configureWebView(wv: WebView, tabId: String, isIncognito: Boolean): WebView {
    return wv.apply {
      setBackgroundColor(0xFF090B14.toInt())
      setLayerType(View.LAYER_TYPE_HARDWARE, null)
      isFocusable = true
      isFocusableInTouchMode = true
      overScrollMode = View.OVER_SCROLL_NEVER

      addJavascriptInterface(DownloadJsBridge(), "AstraDownloadBridge")

      settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = !isIncognito
        cacheMode = if (isIncognito) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
        useWideViewPort = true
        loadWithOverviewMode = true
        builtInZoomControls = true
        displayZoomControls = false
        setSupportZoom(true)
        allowFileAccess = true
        allowContentAccess = true
        mediaPlaybackRequiresUserGesture = false
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        javaScriptCanOpenWindowsAutomatically = false
        offscreenPreRaster = true
        safeBrowsingEnabled = true
        if (isDesktopModeEnabled()) {
          userAgentString = desktopUa
        }
      }

      applyWebThemeToView(this, getWebThemeMode(), injectNow = false)

      CookieManager.getInstance().setAcceptThirdPartyCookies(this, !isIncognito)

      setOnLongClickListener { view ->
        val hit = (view as? WebView)?.hitTestResult ?: return@setOnLongClickListener false
        val extra = hit.extra?.takeIf { it.isNotBlank() } ?: return@setOnLongClickListener false
        when (hit.type) {
          WebView.HitTestResult.IMAGE_TYPE,
          WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE,
          -> {
            onLongPressTarget(LongPressTarget(url = extra, isImage = true))
            true
          }
          WebView.HitTestResult.SRC_ANCHOR_TYPE -> {
            onLongPressTarget(LongPressTarget(url = extra, isImage = false))
            true
          }
          else -> false
        }
      }

      setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
        downloadUrl(
          url = url,
          userAgent = userAgent,
          contentDisposition = contentDisposition,
          mimeType = mimeType,
          referer = this.url,
          sourceWebView = this,
        )
      }

      webViewClient = object : WebViewClient() {
        override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
          if (isBlockTrackersEnabled() && request != null && !request.isForMainFrame) {
            if (AstraShield.shouldBlock(request.url)) {
              onBlockedRequest()
              return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
            }
          }
          return super.shouldInterceptRequest(view, request)
        }

        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
          val uri = request?.url ?: return false
          val scheme = uri.scheme?.lowercase() ?: return false
          if (scheme == "http" || scheme == "https") return false
          if (scheme == "tg" || scheme == "mailto" || scheme == "tel") {
            runCatching {
              val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
              }
              context.startActivity(intent)
            }
            return true
          }
          return true
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
          super.onPageStarted(view, url, favicon)
          if (isBlockTrackersEnabled() || isYLiteEnabled()) {
            view?.evaluateJavascript(AstraShield.GLOBAL_ADBLOCK_JS, null)
          }
          onTabUpdated(
            tabId,
            url,
            view?.title?.takeIf { it.isNotBlank() },
            true,
            12,
            view?.canGoBack() ?: false,
            view?.canGoForward() ?: false,
          )
        }

        override fun onPageFinished(view: WebView?, url: String?) {
          super.onPageFinished(view, url)
          val title = view?.title?.takeIf { it.isNotBlank() } ?: url
          onTabUpdated(
            tabId,
            url,
            title,
            false,
            100,
            view?.canGoBack() ?: false,
            view?.canGoForward() ?: false,
          )
          if (!isIncognito && !url.isNullOrBlank() && url.startsWith("http")) {
            onHistoryRecord(title ?: url, url)
          }
          if (isBlockTrackersEnabled() || isYLiteEnabled()) {
            view?.evaluateJavascript(AstraShield.GLOBAL_ADBLOCK_JS, null)
          }
          view?.let { applyWebThemeToView(it, getWebThemeMode(), injectNow = true) }
          view?.postDelayed({ captureThumbnail(tabId) }, 220)
        }
      }

      webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
          onTabUpdated(
            tabId,
            null,
            null,
            newProgress < 100,
            newProgress,
            view?.canGoBack() ?: false,
            view?.canGoForward() ?: false,
          )
        }

        override fun onReceivedTitle(view: WebView?, title: String?) {
          if (!title.isNullOrBlank()) {
            onTabUpdated(
              tabId,
              null,
              title,
              null,
              null,
              view?.canGoBack() ?: false,
              view?.canGoForward() ?: false,
            )
          }
        }

        override fun onShowFileChooser(
          webView: WebView?,
          filePathCallback: ValueCallback<Array<Uri>>?,
          fileChooserParams: FileChooserParams?,
        ): Boolean {
          if (filePathCallback == null || fileChooserParams == null) return false
          onShowFileChooserRequest(filePathCallback, fileChooserParams)
          return true
        }

        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
          if (view != null && callback != null) {
            onEnterFullscreen(view, callback)
          }
        }

        override fun onHideCustomView() {
          onExitFullscreen()
        }
      }
    }
  }
}
