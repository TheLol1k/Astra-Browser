package app.astra.browser.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.astra.browser.model.AstraAccent
import app.astra.browser.model.AstraClockStyle
import app.astra.browser.model.AstraSettings
import app.astra.browser.model.AstraWallpaper
import app.astra.browser.model.BookmarkItem
import app.astra.browser.model.BrowserTab
import app.astra.browser.model.DownloadItem
import app.astra.browser.model.HistoryItem
import app.astra.browser.model.WebThemeMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import app.astra.browser.ui.AstraViewModel
import app.astra.browser.ui.components.AstraLogo
import app.astra.browser.ui.components.AstraWallpaperBackground
import app.astra.browser.ui.theme.AstraHairline
import app.astra.browser.ui.theme.AstraSurface
import app.astra.browser.ui.theme.AstraSurfaceElevated
import app.astra.browser.ui.theme.AstraTextSecondary
import app.astra.browser.ui.theme.AstraVoid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeSheet(
  accent: Color,
  onSignInGoogle: () -> Unit,
  onSkip: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onSkip,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = AstraSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      AstraLogo(modifier = Modifier.size(54.dp))
      Spacer(Modifier.height(14.dp))
      Text(
        text = "Добро пожаловать в Astra",
        color = Color.White,
        fontSize = 21.sp,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(8.dp))
      Text(
        text = "Быстрый браузер с защитой от трекеров, YLite и настройкой под себя. Хотите сразу войти в аккаунт Google?",
        color = AstraTextSecondary,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(22.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(accent)
          .clickable(onClick = onSignInGoogle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Box(
          modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(Color(0xFF0B0D16)),
          contentAlignment = Alignment.Center,
        ) {
          Text("G", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Text(
          text = "Войти в Google",
          color = Color(0xFF0B0D16),
          fontSize = 15.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }

      Spacer(Modifier.height(8.dp))

      TextButton(
        onClick = onSkip,
        modifier = Modifier.fillMaxWidth().height(44.dp),
      ) {
        Text("Пропустить", color = AstraTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
      }

      Spacer(Modifier.height(6.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefaultBrowserSheet(
  accent: Color,
  onSetNow: () -> Unit,
  onMaybeLater: () -> Unit,
  onNeverAsk: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onMaybeLater,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = AstraSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Rounded.Public, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
      }
      Spacer(Modifier.height(14.dp))
      Text(
        text = "Сделать Astra браузером по умолчанию?",
        color = Color.White,
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = "Ссылки из мессенджеров и других приложений будут открываться сразу в Astra.",
        color = AstraTextSecondary,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(20.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(accent)
          .clickable(onClick = onSetNow),
        contentAlignment = Alignment.Center,
      ) {
        Text("Сделать сейчас", color = Color(0xFF0B0D16), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
      }

      Spacer(Modifier.height(8.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(46.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(AstraSurfaceElevated)
          .clickable(onClick = onMaybeLater),
        contentAlignment = Alignment.Center,
      ) {
        Text("Возможно потом", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
      }

      Spacer(Modifier.height(4.dp))

      TextButton(
        onClick = onNeverAsk,
        modifier = Modifier.fillMaxWidth().height(42.dp),
      ) {
        Text("Больше не предлагать", color = AstraTextSecondary, fontSize = 13.sp)
      }

      Spacer(Modifier.height(6.dp))
    }
  }
}

@Composable
fun TabSwitcherOverlay(
  tabs: List<BrowserTab>,
  activeTabId: String,
  settings: AstraSettings,
  thumbnails: Map<String, ImageBitmap>,
  accent: Color,
  memoryMb: Int,
  onSelectTab: (String) -> Unit,
  onCloseTab: (String) -> Unit,
  onNewTab: (incognito: Boolean) -> Unit,
  onCloseAll: () -> Unit,
  onHibernateBackground: () -> Unit,
  onDismiss: () -> Unit,
) {
  Surface(
    color = AstraVoid,
    modifier = Modifier.fillMaxSize(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text("Вкладки", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
          if (memoryMb > 0) {
            Text(
              text = "${tabs.size} · ОЗУ $memoryMb МБ",
              color = AstraTextSecondary,
              fontSize = 12.sp,
            )
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (tabs.size > 1) {
            TextButton(onClick = onHibernateBackground) {
              Text("Усыпить фон", color = accent, fontSize = 13.sp)
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Закрыть", tint = Color.White)
          }
        }
      }

      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        modifier = Modifier.weight(1f),
      ) {
        items(tabs, key = { it.id }) { tab ->
          val isActive = tab.id == activeTabId
          val preview = thumbnails[tab.id]
          Column(
            modifier = Modifier
              .animateItem()
              .clip(RoundedCornerShape(18.dp))
              .background(if (tab.isIncognito) Color(0xFF1A152B) else AstraSurfaceElevated)
              .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) accent else AstraHairline,
                shape = RoundedCornerShape(18.dp),
              )
              .clickable {
                onSelectTab(tab.id)
                onDismiss()
              },
          ) {
            // Chrome-style tab card header
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(if (tab.isIncognito) Color(0xFF211A36) else AstraSurface)
                .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (tab.isIncognito) {
                Icon(
                  Icons.Rounded.VisibilityOff,
                  contentDescription = null,
                  tint = accent,
                  modifier = Modifier.size(14.dp),
                )
              } else if (tab.isStartPage) {
                AstraLogo(modifier = Modifier.size(14.dp))
              } else {
                Icon(
                  Icons.Rounded.Public,
                  contentDescription = null,
                  tint = accent,
                  modifier = Modifier.size(14.dp),
                )
              }
              Spacer(Modifier.width(6.dp))
              Text(
                text = tab.title.ifBlank { "Новая вкладка" },
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Закрыть вкладку",
                tint = AstraTextSecondary,
                modifier = Modifier
                  .size(20.dp)
                  .clip(CircleShape)
                  .clickable { onCloseTab(tab.id) }
                  .padding(2.dp),
              )
            }

            // Chrome-style live thumbnail preview area
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.82f)
                .background(AstraVoid),
              contentAlignment = Alignment.Center,
            ) {
              when {
                tab.isStartPage -> {
                  AstraWallpaperBackground(
                    wallpaper = settings.wallpaper,
                    accent = settings.accent,
                  )
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AstraLogo(modifier = Modifier.size(30.dp))
                    Spacer(Modifier.height(6.dp))
                    Text(
                      text = if (tab.isIncognito) "Инкогнито" else "Astra",
                      color = Color.White.copy(alpha = 0.85f),
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Medium,
                    )
                  }
                }

                preview != null -> {
                  Image(
                    bitmap = preview,
                    contentDescription = tab.title,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize(),
                  )
                }

                else -> {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(12.dp),
                  ) {
                    Icon(
                      Icons.Rounded.Public,
                      contentDescription = null,
                      tint = accent.copy(alpha = 0.65f),
                      modifier = Modifier.size(28.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                      text = AstraViewModel.extractDomain(tab.url),
                      color = AstraTextSecondary,
                      fontSize = 11.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }

              if (tab.isHibernated) {
                Box(
                  modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xCC0B0D16))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                  Text("Спит", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                }
              }
            }
          }
        }
      }

      HorizontalDivider(color = AstraHairline)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(AstraSurface)
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = {
            onNewTab(true)
            onDismiss()
          },
        ) {
          Icon(Icons.Rounded.VisibilityOff, contentDescription = "Приватная вкладка", tint = Color.White)
        }

        Row(
          modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(accent)
            .clickable {
              onNewTab(false)
              onDismiss()
            }
            .padding(horizontal = 24.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF0B0D16), modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(6.dp))
          Text("Новая вкладка", color = Color(0xFF0B0D16), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }

        IconButton(
          onClick = {
            onCloseAll()
            onDismiss()
          },
        ) {
          Icon(Icons.Rounded.DeleteOutline, contentDescription = "Закрыть все", tint = Color(0xFFFF8A8A))
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AstraMenuSheet(
  settings: AstraSettings,
  isBookmarked: Boolean,
  canGoForward: Boolean,
  isStartPage: Boolean,
  memoryMb: Int,
  blockedCount: Int,
  bookmarksCount: Int,
  historyCount: Int,
  downloadsCount: Int,
  onDismiss: () -> Unit,
  onForward: () -> Unit,
  onReload: () -> Unit,
  onHome: () -> Unit,
  onNewIncognito: () -> Unit,
  onToggleBookmark: () -> Unit,
  onShare: () -> Unit,
  onFindInPage: () -> Unit,
  onToggleDesktop: () -> Unit,
  onToggleYLite: () -> Unit,
  onToggleShield: () -> Unit,
  onOpenAstraSettings: () -> Unit,
  onOpenWebTheme: () -> Unit,
  onOpenBookmarks: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenDownloads: () -> Unit,
  onHibernateAndClear: () -> Unit,
) {
  val accent = settings.accent.color
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = AstraSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(bottom = 14.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        QuickCircleAction(
          icon = Icons.AutoMirrored.Rounded.ArrowForward,
          label = "Вперёд",
          enabled = canGoForward,
          active = false,
          accent = accent,
        ) { onDismiss(); onForward() }

        QuickCircleAction(
          icon = Icons.Rounded.Refresh,
          label = "Обновить",
          enabled = !isStartPage,
          active = false,
          accent = accent,
        ) { onDismiss(); onReload() }

        QuickCircleAction(
          icon = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
          label = "Закладка",
          enabled = !isStartPage,
          active = isBookmarked,
          accent = accent,
        ) { onDismiss(); onToggleBookmark() }

        QuickCircleAction(
          icon = Icons.Rounded.Share,
          label = "Поделиться",
          enabled = !isStartPage,
          active = false,
          accent = accent,
        ) { onDismiss(); onShare() }

        QuickCircleAction(
          icon = Icons.Rounded.DesktopWindows,
          label = "ПК-версия",
          enabled = true,
          active = settings.desktopMode,
          accent = accent,
        ) { onDismiss(); onToggleDesktop() }
      }

      Spacer(Modifier.height(10.dp))
      HorizontalDivider(color = AstraHairline)
      Spacer(Modifier.height(4.dp))

      MenuListRow(Icons.Rounded.Home, "Стартовая страница") { onDismiss(); onHome() }
      MenuListRow(Icons.Rounded.VisibilityOff, "Новая приватная вкладка") { onDismiss(); onNewIncognito() }
      MenuListRow(Icons.Rounded.Bookmark, "Закладки", trailing = bookmarksCount.takeIf { it > 0 }?.toString()) {
        onDismiss(); onOpenBookmarks()
      }
      MenuListRow(Icons.Rounded.History, "История", trailing = historyCount.takeIf { it > 0 }?.toString()) {
        onDismiss(); onOpenHistory()
      }
      MenuListRow(Icons.Rounded.Download, "Загрузки", trailing = downloadsCount.takeIf { it > 0 }?.toString()) {
        onDismiss(); onOpenDownloads()
      }
      if (!isStartPage) {
        MenuListRow(Icons.Rounded.Search, "Найти на странице") { onDismiss(); onFindInPage() }
      }
      MenuListRow(
        icon = Icons.Rounded.Tune,
        title = "Настройки Astra",
        trailingDot = accent,
      ) { onDismiss(); onOpenAstraSettings() }
      MenuListRow(
        icon = Icons.Rounded.Brightness6,
        title = "Тема браузера",
        trailing = settings.webThemeMode.label,
      ) { onDismiss(); onOpenWebTheme() }

      Spacer(Modifier.height(4.dp))
      HorizontalDivider(color = AstraHairline)
      Spacer(Modifier.height(4.dp))

      MenuSwitchRow(
        icon = Icons.Rounded.Shield,
        title = "Защита от трекеров",
        subtitle = if (blockedCount > 0) "Заблокировано: $blockedCount" else "Ускоряет загрузку страниц",
        checked = settings.blockTrackers,
        accent = accent,
        onCheckedChange = { onToggleShield() },
      )
      MenuSwitchRow(
        icon = Icons.Rounded.PlayArrow,
        title = "YLite для YouTube",
        subtitle = "Убирает рекламные блоки на YouTube",
        checked = settings.yLiteEnabled,
        accent = accent,
        onCheckedChange = { onToggleYLite() },
      )

      Spacer(Modifier.height(6.dp))
      HorizontalDivider(color = AstraHairline)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onDismiss(); onHibernateAndClear() }
          .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Memory, contentDescription = null, tint = AstraTextSecondary, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(14.dp))
          Text(
            text = if (memoryMb > 0) "Память: $memoryMb МБ" else "Оптимизация памяти",
            color = AstraTextSecondary,
            fontSize = 13.sp,
          )
        }
        Text("Усыпить фон", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
      }
    }
  }
}

@Composable
private fun QuickCircleAction(
  icon: ImageVector,
  label: String,
  enabled: Boolean,
  active: Boolean,
  accent: Color,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(62.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(enabled = enabled, onClick = onClick)
      .padding(vertical = 4.dp),
  ) {
    Box(
      modifier = Modifier
        .size(44.dp)
        .clip(CircleShape)
        .background(if (active) accent.copy(alpha = 0.2f) else AstraSurfaceElevated),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = when {
          !enabled -> Color(0x38FFFFFF)
          active -> accent
          else -> Color.White
        },
        modifier = Modifier.size(21.dp),
      )
    }
    Spacer(Modifier.height(6.dp))
    Text(
      text = label,
      color = if (enabled) Color.White.copy(alpha = 0.85f) else Color(0x38FFFFFF),
      fontSize = 11.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun MenuListRow(
  icon: ImageVector,
  title: String,
  trailing: String? = null,
  trailingDot: Color? = null,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 20.dp, vertical = 13.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.82f), modifier = Modifier.size(21.dp))
    Spacer(Modifier.width(16.dp))
    Text(title, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
    if (trailing != null) {
      Text(trailing, color = AstraTextSecondary, fontSize = 13.sp)
    }
    if (trailingDot != null) {
      Box(
        modifier = Modifier
          .size(16.dp)
          .clip(CircleShape)
          .background(trailingDot),
      )
    }
  }
}

@Composable
private fun MenuSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  accent: Color,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 20.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.82f), modifier = Modifier.size(21.dp))
    Spacer(Modifier.width(16.dp))
    Column(Modifier.weight(1f)) {
      Text(title, color = Color.White, fontSize = 15.sp)
      Text(subtitle, color = AstraTextSecondary, fontSize = 12.sp)
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = Color(0xFF0B0D16),
        checkedTrackColor = accent,
      ),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AstraSettingsSheet(
  settings: AstraSettings,
  isDefaultBrowser: Boolean,
  onSelectAccent: (AstraAccent) -> Unit,
  onSelectClockStyle: (AstraClockStyle) -> Unit,
  onSelectWallpaper: (AstraWallpaper) -> Unit,
  onRequestDefaultBrowser: () -> Unit,
  onDismiss: () -> Unit,
) {
  val accent = settings.accent.color
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = AstraSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 6.dp),
    ) {
      Text("Настройки Astra", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)

      Spacer(Modifier.height(18.dp))
      Text("Тема", color = AstraTextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
      Spacer(Modifier.height(12.dp))

      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AstraAccent.entries.chunked(4).forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            row.forEach { item ->
              val selected = item == settings.accent
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                  .weight(1f)
                  .clickable { onSelectAccent(item) },
              ) {
                Box(
                  modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(item.color),
                  contentAlignment = Alignment.Center,
                ) {
                  if (selected) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF0B0D16), modifier = Modifier.size(19.dp))
                  }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                  text = item.label,
                  color = if (selected) Color.White else AstraTextSecondary,
                  fontSize = 12.sp,
                )
              }
            }
          }
        }
      }

      Spacer(Modifier.height(20.dp))
      Text("Стиль часов", color = AstraTextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
      Spacer(Modifier.height(10.dp))

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AstraClockStyle.entries.chunked(3).forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            row.forEach { style ->
              val selected = style == settings.clockStyle
              Column(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (selected) accent.copy(alpha = 0.14f) else AstraSurfaceElevated)
                  .border(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) accent else AstraHairline,
                    shape = RoundedCornerShape(14.dp),
                  )
                  .clickable { onSelectClockStyle(style) }
                  .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                AstraClockText(
                  timeText = "22:56",
                  style = style,
                  accent = accent,
                  fontSize = 22.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text = style.label,
                  color = if (selected) accent else AstraTextSecondary,
                  fontSize = 11.sp,
                )
              }
            }
          }
        }
      }

      Spacer(Modifier.height(20.dp))
      Text("Обои", color = AstraTextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
      Spacer(Modifier.height(10.dp))

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AstraWallpaper.entries.chunked(3).forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            row.forEach { wp ->
              val selected = wp == settings.wallpaper
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                  .weight(1f)
                  .clickable { onSelectWallpaper(wp) },
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.65f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                      width = if (selected) 2.dp else 1.dp,
                      color = if (selected) accent else AstraHairline,
                      shape = RoundedCornerShape(12.dp),
                    ),
                  contentAlignment = Alignment.Center,
                ) {
                  AstraWallpaperBackground(wallpaper = wp, accent = settings.accent)
                  if (selected) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                  }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                  text = wp.label,
                  color = if (selected) Color.White else AstraTextSecondary,
                  fontSize = 12.sp,
                )
              }
            }
            repeat(3 - row.size) {
              Spacer(Modifier.weight(1f))
            }
          }
        }
      }

      if (!isDefaultBrowser) {
        Spacer(Modifier.height(18.dp))
        HorizontalDivider(color = AstraHairline)
        Spacer(Modifier.height(12.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AstraSurfaceElevated)
            .clickable {
              onDismiss()
              onRequestDefaultBrowser()
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Public, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text("Браузер по умолчанию", color = Color.White, fontSize = 14.sp)
          }
          Text("Назначить", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksHistorySheet(
  initialTab: Int,
  accent: Color,
  bookmarks: List<BookmarkItem>,
  history: List<HistoryItem>,
  onOpenUrl: (String) -> Unit,
  onRemoveBookmark: (String) -> Unit,
  onClearHistory: () -> Unit,
  onDismiss: () -> Unit,
) {
  var tabIndex by remember { mutableIntStateOf(initialTab) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = AstraSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .height(480.dp)
        .navigationBarsPadding()
        .padding(horizontal = 16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          SheetTabChip("Закладки", tabIndex == 0, accent) { tabIndex = 0 }
          SheetTabChip("История", tabIndex == 1, accent) { tabIndex = 1 }
        }
        if (tabIndex == 1 && history.isNotEmpty()) {
          TextButton(onClick = onClearHistory) {
            Text("Очистить", color = Color(0xFFFF8A8A), fontSize = 13.sp)
          }
        }
      }

      Spacer(Modifier.height(10.dp))

      if (tabIndex == 0) {
        if (bookmarks.isEmpty()) {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Закладок пока нет", color = AstraTextSecondary)
          }
        } else {
          LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(bookmarks, key = { it.id }) { b ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    onDismiss()
                    onOpenUrl(b.url)
                  }
                  .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(Modifier.weight(1f)) {
                  Text(b.title, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(b.url, color = AstraTextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { onRemoveBookmark(b.id) }) {
                  Icon(Icons.Rounded.DeleteOutline, contentDescription = "Удалить", tint = AstraTextSecondary)
                }
              }
            }
          }
        }
      } else {
        if (history.isEmpty()) {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("История пуста", color = AstraTextSecondary)
          }
        } else {
          LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(history, key = { it.id }) { h ->
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    onDismiss()
                    onOpenUrl(h.url)
                  }
                  .padding(horizontal = 10.dp, vertical = 10.dp),
              ) {
                Text(h.title, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(h.url, color = AstraTextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SheetTabChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(18.dp))
      .background(if (selected) accent.copy(alpha = 0.18f) else Color.Transparent)
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 7.dp),
  ) {
    Text(label, color = if (selected) accent else AstraTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaContextSheet(
  url: String,
  isImage: Boolean,
  onOpenNewTab: () -> Unit,
  onDownload: () -> Unit,
  onCopyLink: () -> Unit,
  onShare: () -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = AstraSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(bottom = 14.dp),
    ) {
      Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
        Text(
          text = if (isImage) "Изображение" else "Ссылка",
          color = Color.White,
          fontSize = 16.sp,
          fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(3.dp))
        Text(
          text = url,
          color = AstraTextSecondary,
          fontSize = 12.sp,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(Modifier.height(8.dp))
      HorizontalDivider(color = AstraHairline)
      Spacer(Modifier.height(4.dp))

      MenuListRow(Icons.AutoMirrored.Rounded.OpenInNew, "Открыть в новой вкладке") {
        onDismiss()
        onOpenNewTab()
      }
      if (isImage) {
        MenuListRow(Icons.Rounded.Download, "Скачать изображение") {
          onDismiss()
          onDownload()
        }
      }
      MenuListRow(Icons.Rounded.ContentCopy, "Копировать ссылку") {
        onDismiss()
        onCopyLink()
      }
      MenuListRow(Icons.Rounded.Share, "Поделиться") {
        onDismiss()
        onShare()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsSheet(
  downloads: List<DownloadItem>,
  accent: Color,
  onOpenItem: (DownloadItem) -> Unit,
  onRemoveItem: (String) -> Unit,
  onClearAll: () -> Unit,
  onOpenSystemDownloads: () -> Unit,
  onDismiss: () -> Unit,
) {
  val fmt = remember { SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = AstraSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .height(500.dp)
        .navigationBarsPadding()
        .padding(horizontal = 16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Загрузки", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (downloads.isNotEmpty()) {
            TextButton(onClick = onClearAll) {
              Text("Очистить", color = Color(0xFFFF8A8A), fontSize = 13.sp)
            }
          }
          IconButton(onClick = onOpenSystemDownloads) {
            Icon(Icons.Rounded.FolderOpen, contentDescription = "Папка Загрузки", tint = accent)
          }
        }
      }

      Spacer(Modifier.height(8.dp))

      if (downloads.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(AstraSurfaceElevated),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.Download, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text("Загрузок пока нет", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text("Скачанные файлы появятся здесь", color = AstraTextSecondary, fontSize = 13.sp)
          }
        }
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(bottom = 14.dp),
        ) {
          items(downloads, key = { it.id }) { item ->
            val icon = when {
              item.mimeType.startsWith("image/") -> Icons.Rounded.Image
              item.mimeType.startsWith("video/") -> Icons.Rounded.VideoFile
              item.mimeType.startsWith("audio/") -> Icons.Rounded.AudioFile
              else -> Icons.Rounded.Description
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AstraSurfaceElevated)
                .clickable { onOpenItem(item) }
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.fileName.ifBlank { "Файл" },
                  color = Color.White,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                val host = if (item.url.startsWith("http")) AstraViewModel.extractDomain(item.url) else "Сохранено"
                Text(
                  text = "$host · ${fmt.format(Date(item.createdAt))}",
                  color = AstraTextSecondary,
                  fontSize = 12.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              IconButton(onClick = { onRemoveItem(item.id) }) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Удалить", tint = AstraTextSecondary, modifier = Modifier.size(19.dp))
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebThemeSheet(
  current: WebThemeMode,
  accent: Color,
  onSelect: (WebThemeMode) -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = AstraSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
      Text("Тема браузера", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
      Spacer(Modifier.height(4.dp))
      Text("Применяется к оформлению открытых сайтов", color = AstraTextSecondary, fontSize = 13.sp)
      Spacer(Modifier.height(14.dp))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WebThemeMode.entries.forEach { mode ->
          val selected = mode == current
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(if (selected) accent.copy(alpha = 0.16f) else AstraSurfaceElevated)
              .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else AstraHairline,
                shape = RoundedCornerShape(14.dp),
              )
              .clickable {
                onSelect(mode)
                onDismiss()
              }
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = mode.label,
              color = if (selected) accent else Color.White,
              fontSize = 15.sp,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
            if (selected) {
              Icon(Icons.Rounded.Check, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
          }
        }
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}
