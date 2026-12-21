package app.astra.browser.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import app.astra.browser.model.AstraAccent

val AstraVoid = Color(0xFF090B12)
val AstraSurface = Color(0xFF10131F)
val AstraSurfaceElevated = Color(0xFF181C2B)
val AstraHairline = Color(0x14FFFFFF)
val AstraTextPrimary = Color(0xFFF3F5FC)
val AstraTextSecondary = Color(0xFF8C92AD)

@Composable
fun AstraBrowserTheme(
  accent: AstraAccent = AstraAccent.IRIS,
  content: @Composable () -> Unit,
) {
  val animatedAccent by animateColorAsState(
    targetValue = accent.color,
    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
    label = "astra_accent",
  )

  val scheme = darkColorScheme(
    primary = animatedAccent,
    onPrimary = Color(0xFF0B0D16),
    secondary = animatedAccent.copy(alpha = 0.85f),
    onSecondary = Color(0xFF0B0D16),
    background = AstraVoid,
    onBackground = AstraTextPrimary,
    surface = AstraSurface,
    onSurface = AstraTextPrimary,
    surfaceVariant = AstraSurfaceElevated,
    onSurfaceVariant = AstraTextSecondary,
    outline = AstraHairline,
  )

  MaterialTheme(
    colorScheme = scheme,
    typography = Typography,
    content = content,
  )
}
