package app.astra.browser.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.astra.browser.model.AstraAccent
import app.astra.browser.model.AstraWallpaper

@Composable
fun AstraLogo(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val sx = size.width / 100f
    val sy = size.height / 100f

    val aPath = Path().apply {
      moveTo(50f * sx, 4f * sy)
      quadraticTo(54f * sx, 4f * sy, 57f * sx, 11f * sy)
      lineTo(94f * sx, 90f * sy)
      lineTo(68f * sx, 79f * sy)
      lineTo(50f * sx, 35f * sy)
      lineTo(32f * sx, 79f * sy)
      lineTo(6f * sx, 90f * sy)
      lineTo(43f * sx, 11f * sy)
      quadraticTo(46f * sx, 4f * sy, 50f * sx, 4f * sy)
      close()
    }

    drawPath(
      path = aPath,
      brush = Brush.linearGradient(
        colorStops = arrayOf(
          0.0f to Color(0xFFBFFBFF),
          0.46f to Color(0xFF9985FF),
          1.0f to Color(0xFFED86FF),
        ),
        start = Offset.Zero,
        end = Offset(size.width * 0.8f, size.height),
      ),
    )

    val starPath = Path().apply {
      moveTo(50f * sx, 51f * sy)
      quadraticTo(52f * sx, 72f * sy, 71f * sx, 74f * sy)
      quadraticTo(52f * sx, 76f * sy, 50f * sx, 96f * sy)
      quadraticTo(48f * sx, 76f * sy, 29f * sx, 74f * sy)
      quadraticTo(48f * sx, 72f * sy, 50f * sx, 51f * sy)
      close()
    }
    drawPath(path = starPath, color = Color.White)
  }
}

@Composable
fun QuickSiteIcon(
  url: String,
  title: String,
  fallbackColor: Color,
  modifier: Modifier = Modifier,
) {
  val lower = url.lowercase()
  val shape = RoundedCornerShape(16.dp)
  val rim = Color(0x26FFFFFF)

  when {
    lower.contains("youtube.com") || lower.contains("youtu.be") -> {
      Box(
        modifier = modifier
          .clip(shape)
          .background(Brush.linearGradient(listOf(Color(0xFFFF2B4A), Color(0xFFC80E2A))))
          .border(0.8.dp, rim, shape),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.size(22.dp)) {
          val w = size.width
          val h = size.height
          val tri = Path().apply {
            moveTo(w * 0.30f, h * 0.18f)
            lineTo(w * 0.84f, h * 0.50f)
            lineTo(w * 0.30f, h * 0.82f)
            close()
          }
          drawPath(tri, color = Color.White)
        }
      }
    }

    lower.contains("github.com") -> {
      Box(
        modifier = modifier
          .clip(shape)
          .background(Brush.linearGradient(listOf(Color(0xFF23293B), Color(0xFF131723))))
          .border(0.8.dp, rim, shape),
        contentAlignment = Alignment.Center,
      ) {
        // Clean GitHub cat-head silhouette
        Canvas(modifier = Modifier.size(25.dp)) {
          val w = size.width
          val h = size.height
          val head = Path().apply {
            // Left ear
            moveTo(w * 0.24f, h * 0.36f)
            lineTo(w * 0.20f, h * 0.14f)
            lineTo(w * 0.38f, h * 0.24f)
            // Top head
            quadraticTo(w * 0.50f, h * 0.20f, w * 0.62f, h * 0.24f)
            // Right ear
            lineTo(w * 0.80f, h * 0.14f)
            lineTo(w * 0.76f, h * 0.36f)
            // Right cheek & chin
            quadraticTo(w * 0.86f, h * 0.54f, w * 0.74f, h * 0.72f)
            quadraticTo(w * 0.65f, h * 0.82f, w * 0.58f, h * 0.82f)
            lineTo(w * 0.58f, h * 0.90f)
            lineTo(w * 0.42f, h * 0.90f)
            lineTo(w * 0.42f, h * 0.82f)
            // Left chin & cheek
            quadraticTo(w * 0.35f, h * 0.82f, w * 0.26f, h * 0.72f)
            quadraticTo(w * 0.14f, h * 0.54f, w * 0.24f, h * 0.36f)
            close()
          }
          drawPath(head, color = Color(0xFFF3F5FC))
        }
      }
    }

    lower.contains("telegram.org") || lower.contains("t.me") -> {
      Box(
        modifier = modifier
          .clip(shape)
          .background(Brush.linearGradient(listOf(Color(0xFF39BAFA), Color(0xFF1D89D6))))
          .border(0.8.dp, rim, shape),
        contentAlignment = Alignment.Center,
      ) {
        // Crisp Telegram paper plane
        Canvas(modifier = Modifier.size(24.dp)) {
          val w = size.width
          val h = size.height
          val plane = Path().apply {
            moveTo(w * 0.88f, h * 0.16f)
            lineTo(w * 0.10f, h * 0.47f)
            lineTo(w * 0.37f, h * 0.57f)
            lineTo(w * 0.74f, h * 0.31f)
            lineTo(w * 0.46f, h * 0.63f)
            lineTo(w * 0.74f, h * 0.84f)
            close()
          }
          drawPath(plane, color = Color.White)
          val fold = Path().apply {
            moveTo(w * 0.37f, h * 0.57f)
            lineTo(w * 0.43f, h * 0.79f)
            lineTo(w * 0.52f, h * 0.68f)
            close()
          }
          drawPath(fold, color = Color(0xFFD2ECFF))
        }
      }
    }

    lower.contains("wikipedia.org") -> {
      Box(
        modifier = modifier
          .clip(shape)
          .background(Brush.linearGradient(listOf(Color(0xFF282E42), Color(0xFF171B2A))))
          .border(0.8.dp, rim, shape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "W",
          color = Color(0xFFF5F6FF),
          fontSize = 23.sp,
          fontWeight = FontWeight.Medium,
          fontFamily = FontFamily.Serif,
        )
      }
    }

    else -> {
      Box(
        modifier = modifier
          .clip(shape)
          .background(
            Brush.linearGradient(
              listOf(fallbackColor.copy(alpha = 0.24f), Color(0xFF171B2B)),
            ),
          )
          .border(0.8.dp, fallbackColor.copy(alpha = 0.35f), shape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = title.trim().take(1).uppercase().ifEmpty { "•" },
          color = fallbackColor,
          fontSize = 20.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

private data class StarPoint(val x: Float, val y: Float, val r: Float, val alpha: Float)

@Composable
fun AstraWallpaperBackground(
  wallpaper: AstraWallpaper,
  accent: AstraAccent,
  modifier: Modifier = Modifier,
) {
  val stars = remember {
    List(48) { i ->
      val fx = ((i * 79 + 13) % 100) / 100f
      val fy = ((i * 43 + 19) % 78) / 100f
      val r = if (i % 9 == 0) 1.6f else 1.0f
      val a = 0.14f + ((i * 23) % 38) / 100f
      StarPoint(fx, fy, r, a)
    }
  }

  val accentColor = accent.color

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height

    when (wallpaper) {
      AstraWallpaper.ORBIT -> {
        drawRect(
          brush = Brush.verticalGradient(
            listOf(Color(0xFF070912), Color(0xFF0C0F1F), Color(0xFF151230)),
          ),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(accentColor.copy(alpha = 0.24f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.94f),
            radius = w * 0.85f,
          ),
          center = Offset(w * 0.5f, h * 0.94f),
          radius = w * 0.85f,
        )
        stars.forEach { s ->
          drawCircle(
            color = Color.White.copy(alpha = s.alpha),
            radius = s.r,
            center = Offset(s.x * w, s.y * h),
          )
        }
        val horizon = Path().apply {
          moveTo(0f, h * 0.91f)
          quadraticTo(w * 0.5f, h * 0.83f, w, h * 0.91f)
          lineTo(w, h)
          lineTo(0f, h)
          close()
        }
        drawPath(horizon, color = Color(0xFF090B12))
        val rim = Path().apply {
          moveTo(0f, h * 0.91f)
          quadraticTo(w * 0.5f, h * 0.83f, w, h * 0.91f)
        }
        drawPath(
          path = rim,
          brush = Brush.horizontalGradient(
            listOf(Color.Transparent, accentColor.copy(alpha = 0.72f), Color.Transparent),
          ),
          style = Stroke(width = 2.2f),
        )
      }

      AstraWallpaper.MIDNIGHT -> {
        drawRect(
          brush = Brush.verticalGradient(
            listOf(Color(0xFF080A14), Color(0xFF0D1122), Color(0xFF090B12)),
          ),
        )
        drawCircle(
          brush = Brush.radialGradient(
            listOf(accentColor.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(w * 0.82f, h * 0.16f),
            radius = w * 0.75f,
          ),
          center = Offset(w * 0.82f, h * 0.16f),
          radius = w * 0.75f,
        )
      }

      AstraWallpaper.DUSK -> {
        drawRect(
          brush = Brush.verticalGradient(
            listOf(Color(0xFF0D0B18), Color(0xFF23152C), Color(0xFF140D1B)),
          ),
        )
        drawCircle(
          brush = Brush.radialGradient(
            listOf(Color(0xFFE07A68).copy(alpha = 0.18f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.82f),
            radius = w * 0.85f,
          ),
          center = Offset(w * 0.5f, h * 0.82f),
          radius = w * 0.85f,
        )
      }

      AstraWallpaper.AURORA -> {
        drawRect(
          brush = Brush.verticalGradient(
            listOf(Color(0xFF060B12), Color(0xFF0B1A26), Color(0xFF080D16)),
          ),
        )
        drawCircle(
          brush = Brush.radialGradient(
            listOf(Color(0xFF4BE3B5).copy(alpha = 0.16f), Color.Transparent),
            center = Offset(w * 0.25f, h * 0.24f),
            radius = w * 0.8f,
          ),
          center = Offset(w * 0.25f, h * 0.24f),
          radius = w * 0.8f,
        )
      }

      AstraWallpaper.OBSIDIAN -> {
        drawRect(color = Color(0xFF090A0E))
      }
    }
  }
}
