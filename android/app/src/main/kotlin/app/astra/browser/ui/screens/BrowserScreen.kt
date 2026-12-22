package app.astra.browser.ui.screens

import android.app.Activity
import android.app.DownloadManager
import android.app.role.RoleManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import app.astra.browser.engine.LongPressTarget
import app.astra.browser.engine.WebViewPool
import app.astra.browser.model.SearchEngine
import app.astra.browser.ui.AstraViewModel
import app.astra.browser.ui.theme.AstraHairline
import app.astra.browser.ui.theme.AstraSurface
import app.astra.browser.ui.theme.AstraSurfaceElevated
import app.astra.browser.ui.theme.AstraTextSecondary
import app.astra.browser.ui.theme.AstraVoid
import kotlinx.coroutines.delay

@Composable
fun BrowserScreen(
  viewModel: AstraViewModel,
  externalUrlToOpen: String?,
  onExternalUrlConsumed: () -> Unit,
) {
  val context = LocalContext.current
  val state by viewModel.state.collectAsState()
  val activeTab = state.activeTab
  val accent = state.settings.accent.color

  var showTabSwitcher by remember { mutableStateOf(false) }
  var showMenuSheet by remember { mutableStateOf(false) }
  var showAstraSettings by remember { mutableStateOf(false) }
  var showWebThemeSheet by remember { mutableStateOf(false) }
  var showWelcomeSheet by remember { mutableStateOf(false) }
  var showDefaultBrowserSheet by remember { mutableStateOf(false) }
  var defaultPromptCheckedThisLaunch by remember { mutableStateOf(false) }
  var bookmarksHistoryInitialTab by remember { mutableStateOf<Int?>(null) }
  var showDownloadsSheet by remember { mutableStateOf(false) }
  var showOmnibox by remember { mutableStateOf(false) }
  var fullscreenView by remember { mutableStateOf<View?>(null) }
  var fullscreenCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
  var longPressTarget by remember { mutableStateOf<LongPressTarget?>(null) }
  var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

  val fileChooserLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult(),
  ) { result ->
    val cb = pendingFileCallback
    pendingFileCallback = null
    if (cb == null) return@rememberLauncherForActivityResult
    val uris = if (result.resultCode == Activity.RESULT_OK && result.data != null) {
      val data = result.data!!
      val clip = data.clipData
      when {
        clip != null && clip.itemCount > 0 -> Array(clip.itemCount) { i -> clip.getItemAt(i).uri }
        data.data != null -> arrayOf(data.data!!)
        else -> null
      }
    } else null
    cb.onReceiveValue(uris)
  }

  val roleLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult(),
  ) {
    // System dialog handled the default browser role selection.
  }

  fun launchDefaultBrowserRequest() {
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val rm = context.getSystemService(RoleManager::class.java)
        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_BROWSER) && !rm.isRoleHeld(RoleManager.ROLE_BROWSER)) {
          roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_BROWSER))
          return
        }
      }
      context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
    }.onFailure {
      Toast.makeText(context, "Откройте Настройки → Приложения по умолчанию", Toast.LENGTH_SHORT).show()
    }
  }

  fun maybePromptDefaultBrowser() {
    if (defaultPromptCheckedThisLaunch) return
    defaultPromptCheckedThisLaunch = true
    if (!viewModel.state.value.settings.neverAskDefaultBrowser && !isAstraDefaultBrowser(context)) {
      showDefaultBrowserSheet = true
    }
  }

  // First-run welcome & per-launch default browser check
  LaunchedEffect(Unit) {
    delay(420)
    if (!viewModel.state.value.settings.onboardingDone) {
      showWelcomeSheet = true
    } else {
      maybePromptDefaultBrowser()
    }
  }

  val pool = remember(context) {
    WebViewPool(
      context = context,
      onTabUpdated = { tabId, url, title, loading, progress, canBack, canForward ->
        viewModel.updateTabFromEngine(tabId, url, title, loading, progress, canBack, canForward)
      },
      onBlockedRequest = { viewModel.incrementBlockedCount() },
      onHistoryRecord = { title, url -> viewModel.recordHistory(title, url) },
      onEnterFullscreen = { view, cb ->
        fullscreenView = view
        fullscreenCallback = cb
      },
      onExitFullscreen = {
        fullscreenCallback?.onCustomViewHidden()
        fullscreenView = null
        fullscreenCallback = null
      },
      onShowFileChooserRequest = { callback, params ->
        pendingFileCallback?.onReceiveValue(null)
        pendingFileCallback = callback
        runCatching {
          val intent = params.createIntent().apply {
            if (params.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE) {
              putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            }
          }
          fileChooserLauncher.launch(intent)
        }.onFailure {
          pendingFileCallback = null
          callback.onReceiveValue(null)
          Toast.makeText(context, "Не удалось открыть выбор файла", Toast.LENGTH_SHORT).show()
        }
      },
      onLongPressTarget = { target -> longPressTarget = target },
      onDownloadRecorded = { item -> viewModel.recordDownload(item) },
      isBlockTrackersEnabled = { viewModel.state.value.settings.blockTrackers },
      isYLiteEnabled = { viewModel.state.value.settings.yLiteEnabled },
      isDesktopModeEnabled = { viewModel.state.value.settings.desktopMode },
      getWebThemeMode = { viewModel.state.value.settings.webThemeMode },
    )
  }

  // Pre-warm WebView engine right after first frame so first navigation feels instant
  LaunchedEffect(pool) {
    delay(250)
    pool.prewarm()
  }

  DisposableEffect(pool) {
    onDispose { pool.destroyAll() }
  }

  fun navigateCurrent(rawInput: String) {
    val url = viewModel.navigateActiveTab(rawInput)
    if (url.isNotBlank()) {
      val tab = viewModel.state.value.activeTab
      val wv = pool.getOrCreate(tab.id, tab.isIncognito)
      wv.loadUrl(url)
      val hibernated = pool.hibernateBackground(tab.id, maxHotTabs = 5)
      viewModel.markTabsHibernated(hibernated)
    }
  }

  LaunchedEffect(externalUrlToOpen) {
    if (!externalUrlToOpen.isNullOrBlank()) {
      val tab = viewModel.openNewTab(externalUrlToOpen)
      pool.getOrCreate(tab.id, tab.isIncognito).loadUrl(tab.url)
      onExternalUrlConsumed()
    }
  }

  LaunchedEffect(activeTab.id, activeTab.url) {
    if (!activeTab.isStartPage) {
      val wv = pool.getOrCreate(activeTab.id, activeTab.isIncognito)
      if (wv.url.isNullOrBlank() || wv.url == "about:blank") {
        wv.loadUrl(activeTab.url)
      }
    }
  }

  BackHandler(enabled = fullscreenView != null || showOmnibox || showTabSwitcher || !activeTab.isStartPage) {
    when {
      fullscreenView != null -> {
        fullscreenCallback?.onCustomViewHidden()
        fullscreenView = null
        fullscreenCallback = null
      }
      showOmnibox -> {
        viewModel.clearSearchSuggestions()
        showOmnibox = false
      }
      showTabSwitcher -> showTabSwitcher = false
      else -> {
        val wv = pool.getExisting(activeTab.id)
        if (wv != null && wv.canGoBack()) {
          wv.goBack()
        } else {
          viewModel.goHomeActiveTab()
        }
      }
    }
  }

  val isBookmarked = remember(state.bookmarks, activeTab.url) {
    !activeTab.isStartPage && state.bookmarks.any { it.url == activeTab.url }
  }

  val topBarComposable: @Composable () -> Unit = {
    AstraTopBar(
      activeTab = activeTab,
      tabCount = state.tabs.size,
      accent = accent,
      onBack = {
        val wv = pool.getExisting(activeTab.id)
        if (wv != null && wv.canGoBack()) wv.goBack()
        else if (!activeTab.isStartPage) viewModel.goHomeActiveTab()
      },
      onReloadOrStop = {
        val wv = pool.getExisting(activeTab.id)
        if (activeTab.isLoading) wv?.stopLoading() else wv?.reload()
      },
      onAddressClick = { showOmnibox = true },
      onSwipeTab = { delta ->
        if (!activeTab.isStartPage) pool.captureThumbnail(activeTab.id)
        viewModel.switchAdjacentTab(delta)
      },
      onSwipeDownTabs = {
        if (!activeTab.isStartPage) pool.captureThumbnail(activeTab.id)
        viewModel.refreshMemorySnapshot()
        showTabSwitcher = true
      },
      onMenuClick = {
        viewModel.refreshMemorySnapshot()
        showMenuSheet = true
      },
      onTabsClick = {
        if (!activeTab.isStartPage) pool.captureThumbnail(activeTab.id)
        viewModel.refreshMemorySnapshot()
        showTabSwitcher = true
      },
    )
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(AstraVoid),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding(),
    ) {
      if (!activeTab.isStartPage) {
        topBarComposable()
      }

      AnimatedVisibility(visible = state.findInPageQuery != null) {
        FindInPageBar(
          query = state.findInPageQuery.orEmpty(),
          accent = accent,
          onQueryChange = { q ->
            viewModel.setFindInPage(q)
            pool.getExisting(activeTab.id)?.findAllAsync(q)
          },
          onNext = { pool.getExisting(activeTab.id)?.findNext(true) },
          onPrev = { pool.getExisting(activeTab.id)?.findNext(false) },
          onClose = {
            pool.getExisting(activeTab.id)?.clearMatches()
            viewModel.setFindInPage(null)
          },
        )
      }

      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        if (activeTab.isStartPage) {
          StartPage(
            settings = state.settings,
            quickLinks = state.quickLinks,
            tabCount = state.tabs.size,
            isIncognito = activeTab.isIncognito,
            onNavigate = { navigateCurrent(it) },
            onOpenOmnibox = { showOmnibox = true },
            onOpenAstraSettings = { showAstraSettings = true },
            onOpenMenu = {
              viewModel.refreshMemorySnapshot()
              showMenuSheet = true
            },
            onOpenTabs = {
              viewModel.refreshMemorySnapshot()
              showTabSwitcher = true
            },
            onAddQuickLink = { title, url -> viewModel.addQuickLink(title, url) },
            onRemoveQuickLink = { viewModel.removeQuickLink(it) },
          )
        } else {
          AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
              FrameLayout(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                  ViewGroup.LayoutParams.MATCH_PARENT,
                  ViewGroup.LayoutParams.MATCH_PARENT,
                )
              }
            },
            update = { container ->
              val wv = pool.getOrCreate(activeTab.id, activeTab.isIncognito)
              if (wv.url.isNullOrBlank() || wv.url == "about:blank") {
                wv.loadUrl(activeTab.url)
              }
              if (container.childCount == 0 || container.getChildAt(0) != wv) {
                (wv.parent as? ViewGroup)?.removeView(wv)
                container.removeAllViews()
                container.addView(
                  wv,
                  FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                  ),
                )
              }
            },
          )
        }
      }
    }

    AnimatedVisibility(
      visible = showOmnibox,
      enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
        slideInVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)) { it / 10 },
      exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
        slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { it / 12 },
    ) {
      val clipboardText = remember(showOmnibox) {
        runCatching {
          val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
          cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim()
            ?.takeIf { it.isNotBlank() && it != activeTab.url && it.length < 300 }
        }.getOrNull()
      }

      OmniboxOverlay(
        initialUrl = activeTab.url,
        accent = accent,
        searchEngine = state.settings.searchEngine,
        clipboardText = clipboardText,
        liveSuggestions = state.searchSuggestions,
        bookmarks = state.bookmarks,
        history = state.history,
        onQueryChanged = { viewModel.fetchSearchSuggestions(it) },
        onSelectSearchEngine = { viewModel.setSearchEngine(it) },
        onSubmit = { input ->
          showOmnibox = false
          navigateCurrent(input)
        },
        onDismiss = {
          viewModel.clearSearchSuggestions()
          showOmnibox = false
        },
      )
    }

    AnimatedVisibility(
      visible = showTabSwitcher,
      enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
        scaleIn(
          initialScale = 0.94f,
          animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        ),
      exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
        scaleOut(
          targetScale = 0.95f,
          animationSpec = spring(stiffness = Spring.StiffnessMedium),
        ),
    ) {
      TabSwitcherOverlay(
        tabs = state.tabs,
        activeTabId = activeTab.id,
        settings = state.settings,
        thumbnails = pool.thumbnails,
        accent = accent,
        memoryMb = state.memoryMb,
        onSelectTab = { viewModel.selectTab(it) },
        onCloseTab = { id ->
          pool.destroy(id)
          viewModel.closeTab(id)
        },
        onNewTab = { incognito -> viewModel.openNewTab(isIncognito = incognito) },
        onCloseAll = {
          pool.destroyAll()
          viewModel.closeAllTabs()
        },
        onHibernateBackground = {
          val dropped = pool.hibernateBackground(activeTab.id, maxHotTabs = 1)
          viewModel.markTabsHibernated(dropped)
          Toast.makeText(
            context,
            if (dropped.isEmpty()) "Фоновые вкладки уже спят" else "Выгружено вкладок: ${dropped.size}",
            Toast.LENGTH_SHORT,
          ).show()
        },
        onDismiss = { showTabSwitcher = false },
      )
    }

    fullscreenView?.let { fsView ->
      AndroidView(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black),
        factory = { ctx ->
          FrameLayout(ctx).apply {
            (fsView.parent as? ViewGroup)?.removeView(fsView)
            addView(
              fsView,
              FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
              ),
            )
          }
        },
      )
    }
  }

  if (showMenuSheet) {
    AstraMenuSheet(
      settings = state.settings,
      isBookmarked = isBookmarked,
      canGoForward = activeTab.canGoForward,
      isStartPage = activeTab.isStartPage,
      memoryMb = state.memoryMb,
      blockedCount = state.blockedCount,
      bookmarksCount = state.bookmarks.size,
      historyCount = state.history.size,
      downloadsCount = state.downloads.size,
      onDismiss = { showMenuSheet = false },
      onForward = { pool.getExisting(activeTab.id)?.takeIf { it.canGoForward() }?.goForward() },
      onReload = { pool.getExisting(activeTab.id)?.reload() },
      onHome = { viewModel.goHomeActiveTab() },
      onNewIncognito = { viewModel.openNewTab(isIncognito = true) },
      onToggleBookmark = {
        val added = viewModel.toggleBookmarkForActiveTab()
        Toast.makeText(context, if (added) "Сохранено в закладки" else "Удалено из закладок", Toast.LENGTH_SHORT).show()
      },
      onShare = {
        if (!activeTab.isStartPage) {
          val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, activeTab.title)
            putExtra(Intent.EXTRA_TEXT, activeTab.url)
          }
          context.startActivity(Intent.createChooser(intent, "Поделиться"))
        }
      },
      onFindInPage = {
        if (!activeTab.isStartPage) viewModel.setFindInPage("")
      },
      onToggleDesktop = {
        val next = !state.settings.desktopMode
        viewModel.updateSettings { it.copy(desktopMode = next) }
        pool.applyDesktopMode(next)
      },
      onToggleYLite = { viewModel.updateSettings { it.copy(yLiteEnabled = !it.yLiteEnabled) } },
      onToggleShield = { viewModel.updateSettings { it.copy(blockTrackers = !it.blockTrackers) } },
      onOpenAstraSettings = { showAstraSettings = true },
      onOpenWebTheme = { showWebThemeSheet = true },
      onOpenBookmarks = { bookmarksHistoryInitialTab = 0 },
      onOpenHistory = { bookmarksHistoryInitialTab = 1 },
      onOpenDownloads = { showDownloadsSheet = true },
      onHibernateAndClear = {
        val dropped = pool.hibernateBackground(activeTab.id, maxHotTabs = 1)
        viewModel.markTabsHibernated(dropped)
        Toast.makeText(
          context,
          if (dropped.isEmpty()) "Фоновые вкладки уже спят" else "Выгружено вкладок: ${dropped.size}",
          Toast.LENGTH_SHORT,
        ).show()
      },
    )
  }

  if (showAstraSettings) {
    AstraSettingsSheet(
      settings = state.settings,
      isDefaultBrowser = isAstraDefaultBrowser(context),
      onSelectAccent = { viewModel.setAccent(it) },
      onSelectClockStyle = { viewModel.setClockStyle(it) },
      onSelectWallpaper = { viewModel.setWallpaper(it) },
      onRequestDefaultBrowser = { launchDefaultBrowserRequest() },
      onDismiss = { showAstraSettings = false },
    )
  }

  if (showWebThemeSheet) {
    WebThemeSheet(
      current = state.settings.webThemeMode,
      accent = accent,
      onSelect = { mode ->
        viewModel.setWebThemeMode(mode)
        pool.applyWebTheme(mode)
      },
      onDismiss = { showWebThemeSheet = false },
    )
  }

  if (showWelcomeSheet) {
    WelcomeSheet(
      accent = accent,
      onSignInGoogle = {
        showWelcomeSheet = false
        viewModel.markOnboardingDone()
        navigateCurrent("https://accounts.google.com/")
      },
      onSkip = {
        showWelcomeSheet = false
        viewModel.markOnboardingDone()
        maybePromptDefaultBrowser()
      },
    )
  }

  if (showDefaultBrowserSheet) {
    DefaultBrowserSheet(
      accent = accent,
      onSetNow = {
        showDefaultBrowserSheet = false
        launchDefaultBrowserRequest()
      },
      onMaybeLater = {
        showDefaultBrowserSheet = false
      },
      onNeverAsk = {
        showDefaultBrowserSheet = false
        viewModel.markNeverAskDefaultBrowser()
      },
    )
  }

  bookmarksHistoryInitialTab?.let { initialTab ->
    BookmarksHistorySheet(
      initialTab = initialTab,
      accent = accent,
      bookmarks = state.bookmarks,
      history = state.history,
      onOpenUrl = { navigateCurrent(it) },
      onRemoveBookmark = { viewModel.removeBookmark(it) },
      onClearHistory = { viewModel.clearHistory() },
      onDismiss = { bookmarksHistoryInitialTab = null },
    )
  }

  if (showDownloadsSheet) {
    DownloadsSheet(
      downloads = state.downloads,
      accent = accent,
      onOpenItem = { item ->
        val opened = runCatching {
          val uri = when {
            item.downloadManagerId > 0L -> {
              val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
              dm.getUriForDownloadedFile(item.downloadManagerId)
            }
            !item.savedUri.isNullOrBlank() -> Uri.parse(item.savedUri)
            else -> null
          }
          if (uri != null) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
              setDataAndType(uri, item.mimeType.ifBlank { "*/*" })
              addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
          } else false
        }.getOrDefault(false)
        if (!opened) {
          runCatching { context.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)) }
            .onFailure { Toast.makeText(context, "Файл ещё загружается или перемещён", Toast.LENGTH_SHORT).show() }
        }
      },
      onRemoveItem = { viewModel.removeDownload(it) },
      onClearAll = { viewModel.clearDownloads() },
      onOpenSystemDownloads = {
        runCatching { context.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)) }
      },
      onDismiss = { showDownloadsSheet = false },
    )
  }

  longPressTarget?.let { target ->
    MediaContextSheet(
      url = target.url,
      isImage = target.isImage,
      onOpenNewTab = {
        if (!activeTab.isStartPage) pool.captureThumbnail(activeTab.id)
        val tab = viewModel.openNewTab(target.url, isIncognito = activeTab.isIncognito)
        pool.getOrCreate(tab.id, tab.isIncognito).loadUrl(tab.url)
      },
      onDownload = {
        pool.downloadUrl(
          url = target.url,
          referer = activeTab.url,
          sourceWebView = pool.getExisting(activeTab.id),
        )
      },
      onCopyLink = {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Astra", target.url))
        Toast.makeText(context, "Ссылка скопирована", Toast.LENGTH_SHORT).show()
      },
      onShare = {
        val intent = Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, target.url)
        }
        context.startActivity(Intent.createChooser(intent, "Поделиться"))
      },
      onDismiss = { longPressTarget = null },
    )
  }
}

@Composable
private fun AstraTopBar(
  activeTab: app.astra.browser.model.BrowserTab,
  tabCount: Int,
  accent: Color,
  onBack: () -> Unit,
  onReloadOrStop: () -> Unit,
  onAddressClick: () -> Unit,
  onSwipeTab: (Int) -> Unit,
  onSwipeDownTabs: () -> Unit,
  onMenuClick: () -> Unit,
  onTabsClick: () -> Unit,
) {
  var dragX by remember { mutableFloatStateOf(0f) }
  var dragY by remember { mutableFloatStateOf(0f) }
  var visualOffsetX by remember { mutableFloatStateOf(0f) }

  val smoothProgress by animateFloatAsState(
    targetValue = (activeTab.progress / 100f).coerceIn(0.06f, 1f),
    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
    label = "bar_progress",
  )
  val smoothPillShift by animateFloatAsState(
    targetValue = visualOffsetX,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    label = "pill_shift",
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(AstraSurface),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .padding(start = 6.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.size(40.dp),
      ) {
        Icon(
          Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Назад",
          tint = Color.White,
          modifier = Modifier.size(21.dp),
        )
      }

      Spacer(Modifier.width(4.dp))

      // Address Pill with live GPU swipe feedback
      Row(
        modifier = Modifier
          .weight(1f)
          .height(40.dp)
          .graphicsLayer { translationX = smoothPillShift }
          .clip(RoundedCornerShape(20.dp))
          .background(if (activeTab.isIncognito) Color(0xFF1D1631) else AstraSurfaceElevated)
          .pointerInput(Unit) {
            detectDragGestures(
              onDragStart = {
                dragX = 0f
                dragY = 0f
                visualOffsetX = 0f
              },
              onDragCancel = {
                visualOffsetX = 0f
              },
              onDragEnd = {
                when {
                  dragY > 65f -> onSwipeDownTabs()
                  dragX > 85f -> onSwipeTab(-1)
                  dragX < -85f -> onSwipeTab(1)
                }
                visualOffsetX = 0f
              },
              onDrag = { _, dragAmount ->
                dragX += dragAmount.x
                dragY += dragAmount.y
                visualOffsetX = (dragX * 0.22f).coerceIn(-28f, 28f)
              },
            )
          }
          .clickable(onClick = onAddressClick)
          .padding(start = 13.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = when {
            activeTab.isIncognito -> Icons.Rounded.VisibilityOff
            activeTab.url.startsWith("https://") -> Icons.Rounded.Lock
            else -> Icons.Rounded.Search
          },
          contentDescription = null,
          tint = if (activeTab.url.startsWith("https://") || activeTab.isIncognito) accent else AstraTextSecondary,
          modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = AstraViewModel.extractDomain(activeTab.url),
          color = Color.White,
          fontSize = 14.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        IconButton(
          onClick = onReloadOrStop,
          modifier = Modifier.size(30.dp),
        ) {
          Icon(
            imageVector = if (activeTab.isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
            contentDescription = if (activeTab.isLoading) "Стоп" else "Обновить",
            tint = AstraTextSecondary,
            modifier = Modifier.size(17.dp),
          )
        }
      }

      Spacer(Modifier.width(6.dp))

      // 3-dots Menu button, followed by Tabs button (never covers page content)
      IconButton(onClick = onMenuClick, modifier = Modifier.size(40.dp)) {
        Icon(Icons.Rounded.MoreVert, contentDescription = "Меню", tint = Color.White, modifier = Modifier.size(25.dp))
      }

      Spacer(Modifier.width(6.dp))

      Box(
        modifier = Modifier
          .size(32.dp)
          .clip(RoundedCornerShape(9.dp))
          .border(1.8.dp, if (activeTab.isIncognito) accent else Color.White.copy(alpha = 0.88f), RoundedCornerShape(9.dp))
          .clickable(onClick = onTabsClick),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (tabCount > 99) "∞" else tabCount.toString(),
          color = if (activeTab.isIncognito) accent else Color.White,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
        )
      }

      Spacer(Modifier.width(6.dp))
    }

    if (activeTab.isLoading) {
      LinearProgressIndicator(
        progress = { smoothProgress },
        color = accent,
        trackColor = Color.Transparent,
        modifier = Modifier.fillMaxWidth().height(2.dp),
      )
    } else {
      HorizontalDivider(color = AstraHairline)
    }
  }
}

@Composable
private fun OmniboxOverlay(
  initialUrl: String,
  accent: Color,
  searchEngine: SearchEngine,
  clipboardText: String?,
  liveSuggestions: List<String>,
  bookmarks: List<app.astra.browser.model.BookmarkItem>,
  history: List<app.astra.browser.model.HistoryItem>,
  onQueryChanged: (String) -> Unit,
  onSelectSearchEngine: (SearchEngine) -> Unit,
  onSubmit: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var text by remember { mutableStateOf(initialUrl) }
  var engineMenuExpanded by remember { mutableStateOf(false) }
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
  }

  val localMatches = remember(text, bookmarks, history) {
    val q = text.trim().lowercase()
    val combined = (bookmarks.map { it.title to it.url } + history.map { it.title to it.url })
      .distinctBy { it.second }
    if (q.isEmpty()) combined.take(6)
    else combined.filter { it.first.lowercase().contains(q) || it.second.lowercase().contains(q) }.take(5)
  }

  Surface(
    color = AstraVoid,
    modifier = Modifier.fillMaxSize(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
        .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(AstraSurfaceElevated)
          .padding(start = 8.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box {
          Box(
            modifier = Modifier
              .size(30.dp)
              .clip(CircleShape)
              .background(Color(searchEngine.badgeColorHex))
              .clickable { engineMenuExpanded = true },
            contentAlignment = Alignment.Center,
          ) {
            Text(searchEngine.badgeLetter, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }
          DropdownMenu(
            expanded = engineMenuExpanded,
            onDismissRequest = { engineMenuExpanded = false },
            containerColor = AstraSurface,
          ) {
            SearchEngine.entries.forEach { engine ->
              DropdownMenuItem(
                text = { Text(engine.label, color = Color.White) },
                onClick = {
                  engineMenuExpanded = false
                  onSelectSearchEngine(engine)
                },
              )
            }
          }
        }

        Spacer(Modifier.width(10.dp))

        Box(modifier = Modifier.weight(1f)) {
          if (text.isEmpty()) {
            Text("Поиск в ${searchEngine.label} или URL", color = AstraTextSecondary, fontSize = 15.sp)
          }
          BasicTextField(
            value = text,
            onValueChange = {
              text = it
              onQueryChanged(it)
            },
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
            cursorBrush = SolidColor(accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { if (text.isNotBlank()) onSubmit(text) }),
            modifier = Modifier
              .fillMaxWidth()
              .focusRequester(focusRequester),
          )
        }

        if (text.isNotEmpty()) {
          IconButton(
            onClick = {
              text = ""
              onQueryChanged("")
            },
            modifier = Modifier.size(30.dp),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = "Очистить", tint = AstraTextSecondary, modifier = Modifier.size(17.dp))
          }
        }
        Spacer(Modifier.width(4.dp))
        Text(
          text = "Отмена",
          color = accent,
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
          modifier = Modifier.clickable(onClick = onDismiss),
        )
      }

      if (!clipboardText.isNullOrBlank()) {
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AstraSurface)
            .clickable { onSubmit(clipboardText) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(10.dp))
          Column(Modifier.weight(1f)) {
            Text("Перейти по скопированному", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(clipboardText, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }

      Spacer(Modifier.height(8.dp))

      LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        // Live search suggestions from Google / Yandex / DuckDuckGo
        items(liveSuggestions) { suggestion ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { onSubmit(suggestion) }
              .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = AstraTextSecondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
            Text(suggestion, color = Color.White, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }

        // Matching bookmarks & history
        items(localMatches, key = { it.second }) { (title, url) ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { onSubmit(url) }
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.Public, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
              Text(title, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text(url, color = AstraTextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FindInPageBar(
  query: String,
  accent: Color,
  onQueryChange: (String) -> Unit,
  onNext: () -> Unit,
  onPrev: () -> Unit,
  onClose: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(AstraSurface)
      .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .weight(1f)
        .clip(RoundedCornerShape(14.dp))
        .background(AstraSurfaceElevated)
        .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
      if (query.isEmpty()) {
        Text("Поиск на странице…", color = AstraTextSecondary, fontSize = 14.sp)
      }
      BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
        cursorBrush = SolidColor(accent),
        modifier = Modifier.fillMaxWidth(),
      )
    }
    IconButton(onClick = onPrev) { Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Предыдущее", tint = Color.White) }
    IconButton(onClick = onNext) { Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Следующее", tint = Color.White) }
    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Закрыть", tint = Color.White) }
  }
}

private fun isAstraDefaultBrowser(context: Context): Boolean {
  return runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val rm = context.getSystemService(RoleManager::class.java)
      if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_BROWSER)) {
        return rm.isRoleHeld(RoleManager.ROLE_BROWSER)
      }
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))
    val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      context.packageManager.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
    } else {
      @Suppress("DEPRECATION")
      context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
    }
    resolved?.activityInfo?.packageName == context.packageName
  }.getOrDefault(false)
}
