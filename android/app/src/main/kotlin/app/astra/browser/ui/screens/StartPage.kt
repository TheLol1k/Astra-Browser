package app.astra.browser.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.astra.browser.model.AstraClockStyle
import app.astra.browser.model.AstraSettings
import app.astra.browser.model.QuickLink
import app.astra.browser.ui.components.AstraLogo
import app.astra.browser.ui.components.AstraWallpaperBackground
import app.astra.browser.ui.components.QuickSiteIcon
import app.astra.browser.ui.theme.AstraSurface
import app.astra.browser.ui.theme.AstraTextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AstraClockText(
  timeText: String,
  style: AstraClockStyle,
  accent: Color,
  fontSize: TextUnit = 54.sp,
) {
  val textStyle = when (style) {
    AstraClockStyle.CLASSIC -> TextStyle(
      fontSize = fontSize,
      fontWeight = FontWeight.SemiBold,
      fontFamily = FontFamily.SansSerif,
      letterSpacing = (-2).sp,
      color = Color.White.copy(alpha = 0.95f),
      fontFeatureSettings = "tnum",
    )
    AstraClockStyle.THIN -> TextStyle(
      fontSize = fontSize,
      fontWeight = FontWeight.Light,
      fontFamily = FontFamily.SansSerif,
      letterSpacing = 0.sp,
      color = Color.White.copy(alpha = 0.92f),
      fontFeatureSettings = "tnum",
    )
    AstraClockStyle.SERIF -> TextStyle(
      fontSize = fontSize,
      fontWeight = FontWeight.Normal,
      fontFamily = FontFamily.Serif,
      letterSpacing = (-1).sp,
      color = Color.White.copy(alpha = 0.95f),
      fontFeatureSettings = "tnum",
    )
    AstraClockStyle.MONO -> TextStyle(
      fontSize = (fontSize.value * 0.9f).sp,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.Monospace,
      letterSpacing = 0.5.sp,
      color = accent,
      fontFeatureSettings = "tnum",
    )
    AstraClockStyle.BOLD -> TextStyle(
      fontSize = (fontSize.value * 1.04f).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.SansSerif,
      letterSpacing = (-2.5).sp,
      color = Color.White,
      fontFeatureSettings = "tnum",
    )
    AstraClockStyle.GLOW -> TextStyle(
      fontSize = fontSize,
      fontWeight = FontWeight.Medium,
      fontFamily = FontFamily.SansSerif,
      letterSpacing = 0.5.sp,
      color = Color.White,
      shadow = Shadow(color = accent.copy(alpha = 0.85f), offset = Offset.Zero, blurRadius = 26f),
      fontFeatureSettings = "tnum",
    )
  }

  Text(
    text = timeText,
    style = textStyle,
    maxLines = 1,
  )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StartPage(
  settings: AstraSettings,
  quickLinks: List<QuickLink>,
  tabCount: Int,
  isIncognito: Boolean,
  onNavigate: (String) -> Unit,
  onOpenOmnibox: () -> Unit,
  onOpenAstraSettings: () -> Unit,
  onOpenMenu: () -> Unit,
  onOpenTabs: () -> Unit,
  onAddQuickLink: (title: String, url: String) -> Unit,
  onRemoveQuickLink: (id: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showAddLinkDialog by remember { mutableStateOf(false) }
  var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
  val entrance = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    entrance.animateTo(
      targetValue = 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
    )
  }

  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(15_000)
    }
  }

  val timeText = remember(nowMillis) {
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
  }
  val dateText = remember(nowMillis) {
    SimpleDateFormat("d MMMM", Locale.getDefault()).format(Date(nowMillis))
  }
  val accent = settings.accent.color

  Box(modifier = modifier.fillMaxSize()) {
    AstraWallpaperBackground(
      wallpaper = settings.wallpaper,
      accent = settings.accent,
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          val p = entrance.value
          alpha = p
          translationY = (1f - p) * 26f
        }
        .padding(horizontal = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Clean top header: Настройки Astra on left, 3 dots on right
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x66161A2B))
            .clickable(onClick = onOpenAstraSettings)
            .padding(horizontal = 12.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = "Настройки Astra",
            tint = accent,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = "Настройки Astra",
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onOpenMenu,
            modifier = Modifier.size(40.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.MoreVert,
              contentDescription = "Меню",
              tint = Color.White,
              modifier = Modifier.size(25.dp),
            )
          }

          Spacer(Modifier.width(10.dp))

          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(RoundedCornerShape(9.dp))
              .border(
                width = 1.8.dp,
                color = if (isIncognito) accent else Color.White.copy(alpha = 0.88f),
                shape = RoundedCornerShape(9.dp),
              )
              .clickable(onClick = onOpenTabs),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (tabCount > 99) "∞" else tabCount.toString(),
              color = if (isIncognito) accent else Color.White,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      Spacer(Modifier.height(26.dp))

      // Clean Astra logo + wordmark
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        AstraLogo(modifier = Modifier.size(40.dp))
        Spacer(Modifier.width(10.dp))
        Text(
          text = "Astra",
          color = Color.White,
          fontSize = 28.sp,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = (-0.8).sp,
        )
      }

      Spacer(Modifier.height(10.dp))

      // Live Digital Clock (configurable via Настройки Astra)
      AstraClockText(
        timeText = timeText,
        style = settings.clockStyle,
        accent = accent,
        fontSize = 54.sp,
      )

      if (isIncognito) {
        Spacer(Modifier.height(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            Icons.Rounded.VisibilityOff,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(14.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(
            text = "Приватный режим — история не сохраняется",
            color = AstraTextSecondary,
            fontSize = 12.sp,
          )
        }
      }

      Spacer(Modifier.height(24.dp))

      // Search trigger — opens instant Omnibox with live suggestions
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .clip(RoundedCornerShape(26.dp))
          .background(Color(0xCC161A2B))
          .clickable(onClick = onOpenOmnibox)
          .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = Color.White.copy(alpha = 0.58f),
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
          text = "Поиск в ${settings.searchEngine.label} или адрес",
          color = Color.White.copy(alpha = 0.56f),
          fontSize = 15.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(Color(settings.searchEngine.badgeColorHex).copy(alpha = 0.9f)),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = settings.searchEngine.badgeLetter,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(Modifier.height(26.dp))

      // Clean borderless Quick Access tiles + subtle "+" tile
      LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
      ) {
        items(quickLinks, key = { it.id }) { link ->
          Column(
            modifier = Modifier
              .clip(RoundedCornerShape(16.dp))
              .combinedClickable(
                onClick = { onNavigate(link.url) },
                onLongClick = { onRemoveQuickLink(link.id) },
              )
              .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            QuickSiteIcon(
              url = link.url,
              title = link.title,
              fallbackColor = Color(link.colorHex),
              modifier = Modifier.size(54.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
              text = link.title,
              color = Color.White.copy(alpha = 0.88f),
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }
        }

        item(key = "add_tile") {
          Column(
            modifier = Modifier
              .clip(RoundedCornerShape(16.dp))
              .clickable { showAddLinkDialog = true }
              .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x1EFFFFFF))
                .border(0.8.dp, Color(0x26FFFFFF), RoundedCornerShape(16.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Добавить сайт",
                tint = Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(23.dp),
              )
            }
            Spacer(Modifier.height(8.dp))
            Text(
              text = "Добавить",
              color = Color.White.copy(alpha = 0.62f),
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
            )
          }
        }
      }
    }
  }

  if (showAddLinkDialog) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showAddLinkDialog = false },
      containerColor = AstraSurface,
      title = { Text("Добавить сайт", color = Color.White) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Название") },
            singleLine = true,
          )
          OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("Адрес (например, habr.com)") },
            singleLine = true,
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (url.isNotBlank()) {
              onAddQuickLink(title, url)
              showAddLinkDialog = false
            }
          },
        ) {
          Text("Добавить", color = accent)
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddLinkDialog = false }) {
          Text("Отмена", color = AstraTextSecondary)
        }
      },
    )
  }
}
