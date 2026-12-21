package app.astra.browser

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.astra.browser.ui.AstraViewModel
import app.astra.browser.ui.screens.BrowserScreen
import app.astra.browser.ui.theme.AstraBrowserTheme

class MainActivity : ComponentActivity() {
  private val viewModel: AstraViewModel by viewModels()
  private var pendingExternalUrl by mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    requestHighRefreshRate()

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )

    handleIncomingIntent(intent)

    setContent {
      val state by viewModel.state.collectAsState()
      AstraBrowserTheme(accent = state.settings.accent) {
        BrowserScreen(
          viewModel = viewModel,
          externalUrlToOpen = pendingExternalUrl,
          onExternalUrlConsumed = { pendingExternalUrl = null },
        )
      }
    }
  }

  /** Opts into the highest available display refresh rate (90/120/144 Hz) even with WebView active. */
  private fun requestHighRefreshRate() {
    runCatching {
      val currentDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        display
      } else {
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay
      } ?: return

      val activeMode = currentDisplay.mode
      val bestMode = currentDisplay.supportedModes
        .filter { it.physicalWidth == activeMode.physicalWidth && it.physicalHeight == activeMode.physicalHeight }
        .maxByOrNull { it.refreshRate }

      val params = window.attributes
      if (bestMode != null) {
        params.preferredDisplayModeId = bestMode.modeId
        params.preferredRefreshRate = bestMode.refreshRate
      } else {
        params.preferredRefreshRate = 120f
      }
      window.attributes = params
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    handleIncomingIntent(intent)
  }

  private fun handleIncomingIntent(intent: Intent?) {
    if (intent?.action == Intent.ACTION_VIEW) {
      val url = intent.dataString
      if (!url.isNullOrBlank()) {
        pendingExternalUrl = url
      }
    }
  }
}
