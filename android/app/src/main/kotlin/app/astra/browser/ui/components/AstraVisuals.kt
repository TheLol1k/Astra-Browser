package app.astra.browser.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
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
  when {
    lower.contains("youtube.com") || lower.contains("youtu.be") -> {
      Box(
        modifier = modifier
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFFFF1F3D)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(24.dp),
        )
      }
    }

    lower.contains("github.com") -> {
      Box(
        modifier = modifier
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF212636)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Code,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
      }
    }

    lower.contains("telegram.org") || lower.contains("t.me") -> {
      Box(
        modifier = modifier
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF24A1DE)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Send,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    lower.contains("wikipedia.org") -> {
      Box(
        modifier = modifier
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF262A3B)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "W",
          color = Color.White,
          fontSize = 21.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = FontFamily.Serif,
        )
      }
    }

    else -> {
      Box(
        modifier = modifier
          .clip(RoundedCornerShape(14.dp))
          .background(fallbackColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = title.trim().take(1).uppercase().ifEmpty { "•" },
          color = fallbackColor,
          fontSize = 18.sp,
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
