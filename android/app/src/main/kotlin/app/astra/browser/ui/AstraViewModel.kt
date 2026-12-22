package app.astra.browser.ui

import android.app.Application
import android.net.Uri
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.astra.browser.data.AstraStore
import app.astra.browser.model.AstraAccent
import app.astra.browser.model.AstraClockStyle
import app.astra.browser.model.AstraSettings
import app.astra.browser.model.AstraUiState
import app.astra.browser.model.AstraWallpaper
import app.astra.browser.model.BookmarkItem
import app.astra.browser.model.BrowserTab
import app.astra.browser.model.DownloadItem
import app.astra.browser.model.HistoryItem
import app.astra.browser.model.QuickLink
import app.astra.browser.model.SearchEngine
import app.astra.browser.model.WebThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class AstraViewModel(application: Application) : AndroidViewModel(application) {
  private val store = AstraStore(application)
  private var suggestJob: Job? = null

  private val _state = MutableStateFlow(createInitialState())
  val state: StateFlow<AstraUiState> = _state.asStateFlow()

  private fun createInitialState(): AstraUiState {
    val restored = store.loadSession()
    val tabs = restored?.first ?: listOf(BrowserTab())
    val activeId = restored?.second ?: tabs.first().id
    return AstraUiState(
      tabs = tabs,
      activeTabId = activeId,
      settings = store.loadSettings(),
      quickLinks = store.loadQuickLinks(),
      bookmarks = store.loadBookmarks(),
      history = store.loadHistory(),
      downloads = store.loadDownloads(),
      memoryMb = 0,
    )
  }

  private fun persistCurrentSession() {
    val s = _state.value
    store.saveSession(s.tabs, s.activeTabId)
  }

  /** Measures RAM on-demand (when opening menu/tabs) instead of polling continuously. */
  fun refreshMemorySnapshot() {
    viewModelScope.launch(Dispatchers.Default) {
      val mb = AstraStore.readMemoryMb()
      _state.update { it.copy(memoryMb = mb) }
    }
  }

  fun fetchSearchSuggestions(query: String) {
    suggestJob?.cancel()
    val trimmed = query.trim()
    if (trimmed.length < 2 || trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
      _state.update { it.copy(searchSuggestions = emptyList()) }
      return
    }
    suggestJob = viewModelScope.launch(Dispatchers.IO) {
      delay(140)
      val engine = _state.value.settings.searchEngine
      val results = runCatching {
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val conn = (URL(engine.suggestTemplate.format(encoded)).openConnection() as HttpURLConnection).apply {
          connectTimeout = 1800
          readTimeout = 1800
          setRequestProperty("User-Agent", "Mozilla/5.0")
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        val arr = JSONArray(body)
        if (arr.length() >= 2) {
          val list = arr.getJSONArray(1)
          (0 until minOf(list.length(), 6)).map { list.getString(it) }
        } else emptyList()
      }.getOrDefault(emptyList())
      _state.update { it.copy(searchSuggestions = results) }
    }
  }

  fun clearSearchSuggestions() {
    suggestJob?.cancel()
    _state.update { it.copy(searchSuggestions = emptyList()) }
  }

  fun resolveInputToUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
      return trimmed
    }
    if (!trimmed.contains(' ') && (Patterns.WEB_URL.matcher(trimmed).matches() || trimmed.contains('.'))) {
      return "https://$trimmed"
    }
    val encoded = URLEncoder.encode(trimmed, "UTF-8")
    return _state.value.settings.searchEngine.searchTemplate.format(encoded)
  }

  fun navigateActiveTab(input: String): String {
    val url = resolveInputToUrl(input)
    if (url.isBlank()) return ""
    clearSearchSuggestions()
    _state.update { s ->
      s.copy(
        tabs = s.tabs.map { tab ->
          if (tab.id == s.activeTabId) {
            tab.copy(
              url = url,
              title = extractDomain(url),
              isLoading = true,
              progress = 10,
              isHibernated = false,
              lastActiveMs = System.currentTimeMillis(),
            )
          } else tab
        },
        findInPageQuery = null,
      )
    }
    persistCurrentSession()
    return url
  }

  fun openNewTab(url: String = "", isIncognito: Boolean = false): BrowserTab {
    val resolved = if (url.isBlank()) "" else resolveInputToUrl(url)
    val tab = BrowserTab(
      url = resolved,
      title = if (resolved.isBlank()) {
        if (isIncognito) "Приватная вкладка" else "Новая вкладка"
      } else extractDomain(resolved),
      isIncognito = isIncognito,
      isLoading = resolved.isNotBlank(),
    )
    _state.update { s ->
      s.copy(
        tabs = s.tabs + tab,
        activeTabId = tab.id,
        findInPageQuery = null,
      )
    }
    persistCurrentSession()
    return tab
  }

  fun selectTab(tabId: String) {
    _state.update { s ->
      if (s.tabs.none { it.id == tabId }) s
      else s.copy(
        activeTabId = tabId,
        findInPageQuery = null,
        tabs = s.tabs.map {
          if (it.id == tabId) it.copy(isHibernated = false, lastActiveMs = System.currentTimeMillis()) else it
        },
      )
    }
    persistCurrentSession()
  }

  fun switchAdjacentTab(delta: Int): Boolean {
    val s = _state.value
    if (s.tabs.size <= 1) return false
    val idx = s.tabs.indexOfFirst { it.id == s.activeTabId }
    if (idx == -1) return false
    val nextIdx = (idx + delta).coerceIn(0, s.tabs.lastIndex)
    if (nextIdx == idx) return false
    selectTab(s.tabs[nextIdx].id)
    return true
  }

  fun closeTab(tabId: String) {
    _state.update { s ->
      val remaining = s.tabs.filterNot { it.id == tabId }
      if (remaining.isEmpty()) {
        val fresh = BrowserTab()
        s.copy(tabs = listOf(fresh), activeTabId = fresh.id, findInPageQuery = null)
      } else {
        val newActive = if (s.activeTabId == tabId) remaining.last().id else s.activeTabId
        s.copy(tabs = remaining, activeTabId = newActive, findInPageQuery = null)
      }
    }
    persistCurrentSession()
  }

  fun closeAllTabs() {
    val fresh = BrowserTab()
    _state.update { it.copy(tabs = listOf(fresh), activeTabId = fresh.id, findInPageQuery = null) }
    persistCurrentSession()
  }

  fun goHomeActiveTab() {
    _state.update { s ->
      s.copy(
        tabs = s.tabs.map { tab ->
          if (tab.id == s.activeTabId) {
            tab.copy(
              url = "",
              title = if (tab.isIncognito) "Приватная вкладка" else "Новая вкладка",
              isLoading = false,
              progress = 0,
              canGoBack = false,
              canGoForward = false,
            )
          } else tab
        },
        findInPageQuery = null,
      )
    }
    persistCurrentSession()
  }

  fun updateTabFromEngine(
    tabId: String,
    url: String?,
    title: String?,
    loading: Boolean?,
    progress: Int?,
    canBack: Boolean,
    canForward: Boolean,
  ) {
    val shouldSave = !url.isNullOrBlank() || !title.isNullOrBlank()
    _state.update { s ->
      s.copy(
        tabs = s.tabs.map { tab ->
          if (tab.id == tabId && !tab.isStartPage) {
            tab.copy(
              url = url?.takeIf { it.isNotBlank() && it != "about:blank" } ?: tab.url,
              title = title?.takeIf { it.isNotBlank() } ?: tab.title,
              isLoading = loading ?: tab.isLoading,
              progress = progress ?: tab.progress,
              canGoBack = canBack,
              canGoForward = canForward,
            )
          } else tab
        },
      )
    }
    if (shouldSave) persistCurrentSession()
  }

  fun markTabsHibernated(tabIds: List<String>) {
    if (tabIds.isEmpty()) return
    val idSet = tabIds.toSet()
    _state.update { s ->
      s.copy(
        tabs = s.tabs.map { tab ->
          if (tab.id in idSet && !tab.isStartPage) tab.copy(isHibernated = true, isLoading = false) else tab
        },
      )
    }
  }

  fun incrementBlockedCount() {
    _state.update { it.copy(blockedCount = it.blockedCount + 1) }
  }

  fun recordHistory(title: String, url: String) {
    _state.update { s ->
      val filtered = s.history.filterNot { it.url == url }
      val updated = (listOf(HistoryItem(title = title, url = url)) + filtered).take(200)
      store.saveHistory(updated)
      s.copy(history = updated)
    }
  }

  fun clearHistory() {
    store.saveHistory(emptyList())
    _state.update { it.copy(history = emptyList()) }
  }

  fun recordDownload(item: DownloadItem) {
    _state.update { s ->
      val updated = (listOf(item) + s.downloads).take(150)
      store.saveDownloads(updated)
      s.copy(downloads = updated)
    }
  }

  fun removeDownload(id: String) {
    _state.update { s ->
      val updated = s.downloads.filterNot { it.id == id }
      store.saveDownloads(updated)
      s.copy(downloads = updated)
    }
  }

  fun clearDownloads() {
    store.saveDownloads(emptyList())
    _state.update { it.copy(downloads = emptyList()) }
  }

  fun toggleBookmarkForActiveTab(): Boolean {
    val tab = _state.value.activeTab
    if (tab.isStartPage) return false
    val exists = _state.value.bookmarks.any { it.url == tab.url }
    val updated = if (exists) {
      _state.value.bookmarks.filterNot { it.url == tab.url }
    } else {
      listOf(BookmarkItem(title = tab.title.ifBlank { extractDomain(tab.url) }, url = tab.url)) + _state.value.bookmarks
    }
    store.saveBookmarks(updated)
    _state.update { it.copy(bookmarks = updated) }
    return !exists
  }

  fun removeBookmark(id: String) {
    val updated = _state.value.bookmarks.filterNot { it.id == id }
    store.saveBookmarks(updated)
    _state.update { it.copy(bookmarks = updated) }
  }

  fun addQuickLink(title: String, rawUrl: String) {
    val url = resolveInputToUrl(rawUrl)
    if (url.isBlank()) return
    val link = QuickLink(
      title = title.trim().ifBlank { extractDomain(url) },
      url = url,
      colorHex = _state.value.settings.accent.colorHex,
    )
    val updated = _state.value.quickLinks + link
    store.saveQuickLinks(updated)
    _state.update { it.copy(quickLinks = updated) }
  }

  fun removeQuickLink(id: String) {
    val updated = _state.value.quickLinks.filterNot { it.id == id }
    store.saveQuickLinks(updated)
    _state.update { it.copy(quickLinks = updated) }
  }

  fun updateSettings(transform: (AstraSettings) -> AstraSettings) {
    _state.update { s ->
      val next = transform(s.settings)
      store.saveSettings(next)
      s.copy(settings = next)
    }
  }

  fun setAccent(accent: AstraAccent) = updateSettings { it.copy(accent = accent) }
  fun setWallpaper(wallpaper: AstraWallpaper) = updateSettings { it.copy(wallpaper = wallpaper) }
  fun setClockStyle(style: AstraClockStyle) = updateSettings { it.copy(clockStyle = style) }
  fun setWebThemeMode(mode: WebThemeMode) = updateSettings { it.copy(webThemeMode = mode) }
  fun setSearchEngine(engine: SearchEngine) = updateSettings { it.copy(searchEngine = engine) }
  fun markOnboardingDone() = updateSettings { it.copy(onboardingDone = true) }
  fun markNeverAskDefaultBrowser() = updateSettings { it.copy(neverAskDefaultBrowser = true) }
  fun setFindInPage(query: String?) = _state.update { it.copy(findInPageQuery = query) }

  companion object {
    fun extractDomain(url: String): String {
      return runCatching {
        Uri.parse(url).host?.removePrefix("www.")?.ifBlank { url } ?: url
      }.getOrDefault(url)
    }
  }
}
