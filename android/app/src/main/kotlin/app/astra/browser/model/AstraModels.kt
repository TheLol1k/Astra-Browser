package app.astra.browser.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class AstraAccent(
  val id: String,
  val label: String,
  val colorHex: Long,
) {
  IRIS("iris", "Ирис", 0xFFBDA4FF),
  SKY("sky", "Небо", 0xFF81C9FF),
  MINT("mint", "Мята", 0xFF69E7DA),
  LIME("lime", "Лайм", 0xFF97E79B),
  HONEY("honey", "Мёд", 0xFFFFDA7C),
  CORAL("coral", "Коралл", 0xFFFFA27E),
  ROSE("rose", "Роза", 0xFFFF9ECA),
  ICE("ice", "Лёд", 0xFFE1E6F4);

  val color: Color get() = Color(colorHex)

  companion object {
    fun fromId(id: String?): AstraAccent = entries.firstOrNull { it.id == id } ?: IRIS
  }
}

enum class AstraWallpaper(
  val id: String,
  val label: String,
) {
  ORBIT("orbit", "Орбита"),
  MIDNIGHT("midnight", "Полночь"),
  DUSK("dusk", "Сумерки"),
  AURORA("aurora", "Сияние"),
  OBSIDIAN("obsidian", "Графит");

  companion object {
    fun fromId(id: String?): AstraWallpaper = entries.firstOrNull { it.id == id } ?: ORBIT
  }
}

enum class AstraClockStyle(
  val id: String,
  val label: String,
) {
  CLASSIC("classic", "Классика"),
  THIN("thin", "Тонкий"),
  SERIF("serif", "Антиква"),
  MONO("mono", "Код"),
  BOLD("bold", "Крупный"),
  GLOW("glow", "Свечение");

  companion object {
    fun fromId(id: String?): AstraClockStyle = entries.firstOrNull { it.id == id } ?: CLASSIC
  }
}

enum class WebThemeMode(
  val id: String,
  val label: String,
) {
  SYSTEM("system", "Как в системе"),
  DARK("dark", "Тёмная"),
  LIGHT("light", "Светлая");

  companion object {
    fun fromId(id: String?): WebThemeMode = entries.firstOrNull { it.id == id } ?: SYSTEM
  }
}

enum class SearchEngine(
  val id: String,
  val label: String,
  val searchTemplate: String,
  val suggestTemplate: String,
  val badgeLetter: String,
  val badgeColorHex: Long,
) {
  GOOGLE(
    "google",
    "Google",
    "https://www.google.com/search?q=%s",
    "https://suggestqueries.google.com/complete/search?client=firefox&q=%s",
    "G",
    0xFF4285F4,
  ),
  YANDEX(
    "yandex",
    "Яндекс",
    "https://ya.ru/search/?text=%s",
    "https://suggest.yandex.ru/suggest-ff.cgi?part=%s",
    "Я",
    0xFFFC3F1D,
  ),
  DUCKDUCKGO(
    "ddg",
    "DuckDuckGo",
    "https://duckduckgo.com/?q=%s",
    "https://duckduckgo.com/ac/?q=%s&type=list",
    "D",
    0xFFDE5833,
  );

  companion object {
    fun fromId(id: String?): SearchEngine = entries.firstOrNull { it.id == id } ?: GOOGLE
  }
}

data class QuickLink(
  val id: String = UUID.randomUUID().toString(),
  val title: String,
  val url: String,
  val colorHex: Long = 0xFFBDA4FF,
)

data class BookmarkItem(
  val id: String = UUID.randomUUID().toString(),
  val title: String,
  val url: String,
  val createdAt: Long = System.currentTimeMillis(),
)

data class HistoryItem(
  val id: String = UUID.randomUUID().toString(),
  val title: String,
  val url: String,
  val visitedAt: Long = System.currentTimeMillis(),
)

data class DownloadItem(
  val id: String = UUID.randomUUID().toString(),
  val fileName: String,
  val url: String,
  val mimeType: String = "",
  val downloadManagerId: Long = -1L,
  val savedUri: String? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

data class BrowserTab(
  val id: String = UUID.randomUUID().toString(),
  val url: String = "",
  val title: String = "Новая вкладка",
  val isIncognito: Boolean = false,
  val isLoading: Boolean = false,
  val progress: Int = 0,
  val canGoBack: Boolean = false,
  val canGoForward: Boolean = false,
  val isHibernated: Boolean = false,
  val lastActiveMs: Long = System.currentTimeMillis(),
) {
  val isStartPage: Boolean get() = url.isBlank()
}

data class AstraSettings(
  val accent: AstraAccent = AstraAccent.IRIS,
  val wallpaper: AstraWallpaper = AstraWallpaper.ORBIT,
  val clockStyle: AstraClockStyle = AstraClockStyle.CLASSIC,
  val searchEngine: SearchEngine = SearchEngine.GOOGLE,
  val barAtBottom: Boolean = true,
  val yLiteEnabled: Boolean = true,
  val blockTrackers: Boolean = true,
  val desktopMode: Boolean = false,
  val webThemeMode: WebThemeMode = WebThemeMode.SYSTEM,
  val onboardingDone: Boolean = false,
  val neverAskDefaultBrowser: Boolean = false,
)

data class AstraUiState(
  val tabs: List<BrowserTab> = listOf(BrowserTab()),
  val activeTabId: String = "",
  val settings: AstraSettings = AstraSettings(),
  val quickLinks: List<QuickLink> = emptyList(),
  val bookmarks: List<BookmarkItem> = emptyList(),
  val history: List<HistoryItem> = emptyList(),
  val downloads: List<DownloadItem> = emptyList(),
  val searchSuggestions: List<String> = emptyList(),
  val blockedCount: Int = 0,
  val memoryMb: Int = 0,
  val findInPageQuery: String? = null,
) {
  val activeTab: BrowserTab
    get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
}
