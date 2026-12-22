package app.astra.browser.data

import android.content.Context
import android.net.Uri
import android.os.Debug
import app.astra.browser.model.AstraAccent
import app.astra.browser.model.AstraClockStyle
import app.astra.browser.model.AstraSettings
import app.astra.browser.model.AstraWallpaper
import app.astra.browser.model.BookmarkItem
import app.astra.browser.model.BrowserTab
import app.astra.browser.model.DownloadItem
import app.astra.browser.model.HistoryItem
import app.astra.browser.model.QuickLink
import app.astra.browser.model.SearchEngine
import app.astra.browser.model.WebThemeMode
import org.json.JSONArray
import org.json.JSONObject

class AstraStore(context: Context) {
  private val prefs = context.getSharedPreferences("astra_browser_v1", Context.MODE_PRIVATE)

  fun loadSettings(): AstraSettings = AstraSettings(
    accent = AstraAccent.fromId(prefs.getString("accent", null)),
    wallpaper = AstraWallpaper.fromId(prefs.getString("wallpaper", null)),
    clockStyle = AstraClockStyle.fromId(prefs.getString("clock_style", null)),
    searchEngine = SearchEngine.fromId(prefs.getString("search_engine", null)),
    barAtBottom = prefs.getBoolean("bar_at_bottom", true),
    yLiteEnabled = prefs.getBoolean("ylite_enabled", true),
    blockTrackers = prefs.getBoolean("block_trackers", true),
    desktopMode = prefs.getBoolean("desktop_mode", false),
    webThemeMode = WebThemeMode.fromId(prefs.getString("web_theme_mode", null)),
    onboardingDone = prefs.getBoolean("onboarding_done", false),
    neverAskDefaultBrowser = prefs.getBoolean("never_ask_default_browser", false),
  )

  fun saveSettings(s: AstraSettings) {
    prefs.edit()
      .putString("accent", s.accent.id)
      .putString("wallpaper", s.wallpaper.id)
      .putString("clock_style", s.clockStyle.id)
      .putString("search_engine", s.searchEngine.id)
      .putBoolean("bar_at_bottom", s.barAtBottom)
      .putBoolean("ylite_enabled", s.yLiteEnabled)
      .putBoolean("block_trackers", s.blockTrackers)
      .putBoolean("desktop_mode", s.desktopMode)
      .putString("web_theme_mode", s.webThemeMode.id)
      .putBoolean("onboarding_done", s.onboardingDone)
      .putBoolean("never_ask_default_browser", s.neverAskDefaultBrowser)
      .apply()
  }

  fun loadQuickLinks(): List<QuickLink> {
    val raw = prefs.getString("quick_links", null) ?: return defaultQuickLinks()
    return runCatching {
      val arr = JSONArray(raw)
      (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        QuickLink(
          id = o.optString("id"),
          title = o.optString("title"),
          url = o.optString("url"),
          colorHex = o.optLong("color", 0xFFBDA4FF),
        )
      }.ifEmpty { defaultQuickLinks() }
    }.getOrElse { defaultQuickLinks() }
  }

  fun saveQuickLinks(links: List<QuickLink>) {
    val arr = JSONArray()
    links.forEach { link ->
      arr.put(JSONObject().apply {
        put("id", link.id)
        put("title", link.title)
        put("url", link.url)
        put("color", link.colorHex)
      })
    }
    prefs.edit().putString("quick_links", arr.toString()).apply()
  }

  fun loadBookmarks(): List<BookmarkItem> {
    val raw = prefs.getString("bookmarks", null) ?: return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        BookmarkItem(
          id = o.optString("id"),
          title = o.optString("title"),
          url = o.optString("url"),
          createdAt = o.optLong("createdAt"),
        )
      }
    }.getOrElse { emptyList() }
  }

  fun saveBookmarks(items: List<BookmarkItem>) {
    val arr = JSONArray()
    items.forEach { b ->
      arr.put(JSONObject().apply {
        put("id", b.id)
        put("title", b.title)
        put("url", b.url)
        put("createdAt", b.createdAt)
      })
    }
    prefs.edit().putString("bookmarks", arr.toString()).apply()
  }

  fun loadHistory(): List<HistoryItem> {
    val raw = prefs.getString("history", null) ?: return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        HistoryItem(
          id = o.optString("id"),
          title = o.optString("title"),
          url = o.optString("url"),
          visitedAt = o.optLong("visitedAt"),
        )
      }
    }.getOrElse { emptyList() }
  }

  fun saveHistory(items: List<HistoryItem>) {
    val arr = JSONArray()
    items.take(200).forEach { h ->
      arr.put(JSONObject().apply {
        put("id", h.id)
        put("title", h.title)
        put("url", h.url)
        put("visitedAt", h.visitedAt)
      })
    }
    prefs.edit().putString("history", arr.toString()).apply()
  }

  fun loadDownloads(): List<DownloadItem> {
    val raw = prefs.getString("downloads", null) ?: return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        DownloadItem(
          id = o.optString("id"),
          fileName = o.optString("fileName"),
          url = o.optString("url"),
          mimeType = o.optString("mimeType"),
          downloadManagerId = o.optLong("dmId", -1L),
          savedUri = o.optString("savedUri").takeIf { it.isNotBlank() },
          createdAt = o.optLong("createdAt"),
        )
      }
    }.getOrElse { emptyList() }
  }

  fun saveDownloads(items: List<DownloadItem>) {
    val arr = JSONArray()
    items.take(150).forEach { d ->
      arr.put(JSONObject().apply {
        put("id", d.id)
        put("fileName", d.fileName)
        put("url", d.url)
        put("mimeType", d.mimeType)
        put("dmId", d.downloadManagerId)
        put("savedUri", d.savedUri ?: "")
        put("createdAt", d.createdAt)
      })
    }
    prefs.edit().putString("downloads", arr.toString()).apply()
  }

  fun loadSession(): Pair<List<BrowserTab>, String>? {
    val raw = prefs.getString("session_tabs", null) ?: return null
    return runCatching {
      val arr = JSONArray(raw)
      val activeId = prefs.getString("session_active_id", "") ?: ""
      val tabs = (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        val id = o.optString("id").ifBlank { java.util.UUID.randomUUID().toString() }
        val url = o.optString("url")
        val title = o.optString("title").ifBlank { if (url.isBlank()) "Новая вкладка" else url }
        BrowserTab(
          id = id,
          url = url,
          title = title,
          isIncognito = false,
          isHibernated = false,
        )
      }
      if (tabs.isEmpty()) null
      else {
        val resolvedActive = tabs.firstOrNull { it.id == activeId }?.id ?: tabs.last().id
        tabs to resolvedActive
      }
    }.getOrNull()
  }

  fun saveSession(tabs: List<BrowserTab>, activeTabId: String) {
    val regular = tabs.filterNot { it.isIncognito }
    val toSave = regular.ifEmpty { listOf(BrowserTab()) }
    val arr = JSONArray()
    toSave.forEach { t ->
      arr.put(JSONObject().apply {
        put("id", t.id)
        put("url", t.url)
        put("title", t.title)
      })
    }
    val resolvedActive = toSave.firstOrNull { it.id == activeTabId }?.id ?: toSave.last().id
    prefs.edit()
      .putString("session_tabs", arr.toString())
      .putString("session_active_id", resolvedActive)
      .apply()
  }

  companion object {
    fun defaultQuickLinks(): List<QuickLink> = listOf(
      QuickLink("yt", "YouTube", "https://m.youtube.com", 0xFFFF2E4C),
      QuickLink("gh", "GitHub", "https://github.com", 0xFFE6EDF3),
      QuickLink("tg", "Telegram", "https://web.telegram.org", 0xFF2AABEE),
      QuickLink("wk", "Википедия", "https://ru.wikipedia.org", 0xFFD9DFF0),
    )

    fun readMemoryMb(): Int {
      val info = Debug.MemoryInfo()
      Debug.getMemoryInfo(info)
      val pssKb = info.totalPss
      return if (pssKb > 0) (pssKb / 1024).coerceAtLeast(1) else 0
    }
  }
}

object AstraShield {
  private val blockedHosts = setOf(
    // Google Ads & Analytics
    "doubleclick.net", "googleadservices.com", "googlesyndication.com",
    "adservice.google.com", "adservice.google.ru", "pagead2.googlesyndication.com",
    "tpc.googlesyndication.com", "google-analytics.com", "googletagmanager.com",
    "googletagservices.com", "ads.youtube.com", "ad.doubleclick.net",
    "stats.g.doubleclick.net", "cm.g.doubleclick.net", "imasdk.googleapis.com",
    "fundingchoicesmessages.google.com",
    // Yandex Direct / RTB / Metrika / AdFox
    "an.yandex.ru", "bs.yandex.ru", "yabs.yandex.ru", "yabs.yandex.com",
    "mc.yandex.ru", "mc.yandex.com", "yandexadexchange.net", "ads.adfox.ru",
    "banners.adfox.ru", "fenix.adfox.ru", "adfox.yandex.ru", "dsp.yandex.ru",
    "awaps.yandex.ru", "awaps.yandex.net", "extmaps-api.yandex.net",
    // VK / Mail.ru / MyTarget / Rambler / Runet
    "ad.mail.ru", "r.mail.ru", "top-fwz1.mail.ru", "target.my.com",
    "ad.adriver.ru", "content.adriver.ru", "adriver.ru", "begun.ru",
    "ssp.rambler.ru", "dsp.rambler.ru", "ad.rambler.ru", "counter.rambler.ru",
    "relap.io", "smi2.ru", "smi2.net", "lentainform.com", "marketgid.com",
    "mgid.com", "directadvert.ru", "redtram.com", "mediametrics.ru",
    "adskeeper.com", "adskeeper.co.uk", "trafmag.com", "teasernet.com",
    "rtbsystem.com", "hybrid.ai", "buzzoola.com", "nativeroll.tv",
    "pladform.ru", "rutarget.ru", "soloway.ru", "betweenx.com", "betweendigital.com",
    "otm-r.com", "weborama.fr", "weborama.ru", "tns-counter.ru", "liveinternet.ru",
    // Global Ad Networks, Popunders & Trackers
    "connect.facebook.net", "pixel.facebook.com", "an.facebook.com",
    "ads.twitter.com", "analytics.twitter.com", "ads-api.twitter.com",
    "analytics.tiktok.com", "ads.tiktok.com", "amazon-adsystem.com",
    "aax.amazon-adsystem.com", "adnxs.com", "ib.adnxs.com", "taboola.com",
    "cdn.taboola.com", "outbrain.com", "widgets.outbrain.com", "criteo.com",
    "criteo.net", "static.criteo.net", "pubmatic.com", "rubiconproject.com",
    "openx.net", "casalemedia.com", "indexww.com", "smartadserver.com",
    "sharethrough.com", "bidswitch.net", "lijit.com", "33across.com",
    "teads.tv", "revcontent.com", "zemanta.com", "media.net",
    "adroll.com", "adform.net", "adcolony.com", "applovin.com",
    "unityads.unity3d.com", "vungle.com", "chartboost.com", "inmobi.com",
    "propellerads.com", "popads.net", "popcash.net", "exoclick.com",
    "syndication.exoclick.com", "trafficjunky.net", "juicyads.com",
    "adsterra.com", "profitablegatecpm.com", "highperformanceformat.com",
    "scorecardresearch.com", "quantserve.com", "chartbeat.com", "chartbeat.net",
    "hotjar.com", "static.hotjar.com", "mixpanel.com", "amplitude.com",
    "segment.io", "segment.com", "sentry.io", "newrelic.com", "nr-data.net",
    "clarity.ms", "bat.bing.com", "ads.linkedin.com", "px.ads.linkedin.com",
    "ads.reddit.com", "events.redditmedia.com", "ads.pinterest.com",
    "ct.pinterest.com", "moatads.com", "doubleverify.com", "adsafeprotected.com",
    "serving-sys.com", "flashtalking.com", "yieldmo.com", "triplelift.com",
    "spotxchange.com", "spotx.tv", "springserve.com", "undertone.com",
    "gumgum.com", "kargo.com", "sovrn.com", "rhythmone.com", "sonobi.com",
  )

  private val blockedPathTokens = listOf(
    "/pagead/", "/adserver/", "/adservice/", "/ads/ga-audiences",
    "/doubleclick/", "/yandex_rtb", "/adfox/", "/popunder",
    "/vast.xml", "/vmap.xml", "/prebid.", "adsbygoogle.js",
    "/gpt/pubads_impl", "/banners/ad_", "/ad_banner",
  )

  fun shouldBlock(uri: Uri?): Boolean {
    if (uri == null) return false
    val host = uri.host?.lowercase() ?: return false
    if (host in blockedHosts) return true
    var dot = host.indexOf('.')
    while (dot != -1) {
      val suffix = host.substring(dot + 1)
      if (suffix in blockedHosts) return true
      dot = host.indexOf('.', dot + 1)
    }
    val pathAndQuery = (uri.encodedPath ?: "").lowercase()
    if (pathAndQuery.length > 4) {
      for (token in blockedPathTokens) {
        if (pathAndQuery.contains(token)) return true
      }
    }
    return false
  }

  /** Global cosmetic AdBlock CSS + YouTube ad skipper injected on every website. */
  const val GLOBAL_ADBLOCK_JS: String = """
    (function() {
      if (!document.getElementById('astra-adblock-css')) {
        var style = document.createElement('style');
        style.id = 'astra-adblock-css';
        style.textContent = [
          'ins.adsbygoogle, .adsbygoogle, [id^="google_ads_iframe"], [id^="div-gpt-ad"], .google-auto-placed,',
          '[id^="yandex_rtb"], [class*="yandex_rtb"], .ya-direct, [data-bem*="direct"], .DirectBanner,',
          '[id^="adfox_"], [class*="adfox-banner"], .adfox_banner,',
          '[data-ad-block], .ads_ad_box, .ads_ads_box, .trg-b-banner-block, [id^="trg-b-"],',
          '[class*="ad-banner"], [class*="ad_banner"], [id*="ad-banner"], [id*="ad_banner"],',
          '[class*="ad-container"], [class*="ad-wrapper"], [class*="ad-slot"], [data-ad-slot], [data-ad-unit],',
          '[aria-label="Advertisement"], [aria-label="Реклама"], [data-testid="placementTracking"],',
          '.taboola-widget, [id^="taboola-"], .OUTBRAIN, [id^="outbrain_"], .mgbox, [id^="M"][id*="ScriptRoot"],',
          'iframe[src*="doubleclick.net"], iframe[src*="googlesyndication.com"], iframe[src*="an.yandex.ru"],',
          'iframe[src*="adfox"], iframe[src*="adnxs.com"], iframe[src*="criteo."], iframe[src*="taboola."],',
          'ytd-ad-slot-renderer, ytd-in-feed-ad-layout-renderer, ytd-banner-promo-renderer,',
          'ytd-promoted-sparkles-web-renderer, ytm-promoted-sparkles-web-renderer, ytm-promoted-video-renderer,',
          'ytm-companion-slot, #player-ads, #masthead-ad, .ytp-ad-overlay-container, .ytp-ad-text-overlay,',
          'tp-yt-paper-dialog:has(ytd-enforcement-message-view-model)',
          '{ display: none !important; visibility: hidden !important; height: 0 !important; min-height: 0 !important; pointer-events: none !important; }'
        ].join(' ');
        var target = document.head || document.documentElement;
        if (target) target.appendChild(style);
      }
      if (!window.__astraAdSkipInstalled && (location.hostname.indexOf('youtube.com') !== -1 || location.hostname.indexOf('youtu.be') !== -1)) {
        window.__astraAdSkipInstalled = true;
        var skipYtAd = function() {
          var player = document.querySelector('.ad-showing');
          if (player) {
            var v = player.querySelector('video');
            if (v && isFinite(v.duration) && v.duration > 0) {
              v.muted = true;
              v.currentTime = v.duration;
            }
          }
          var btn = document.querySelector('.ytp-skip-ad-button, .ytp-ad-skip-button, .ytp-ad-skip-button-modern');
          if (btn) btn.click();
        };
        setInterval(skipYtAd, 350);
      }
    })();
  """
}
