package com.example.lunar.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.lunar.model.SimpleDate
import com.example.lunar.ui.AdaptiveLayoutInfo
import com.example.lunar.ui.LocalCardContainerAlpha
import com.example.lunar.ui.LunarUiState
import com.example.lunar.ui.components.MiniMoonGlyph
import com.example.lunar.wallpaper.HolidayWallpaperMatch
import com.example.lunar.wallpaper.WallpaperPreferencesRepository
import com.example.lunar.wallpaper.WallpaperRenderer
import com.example.lunar.wallpaper.WallpaperTheme
import com.example.lunar.wallpaper.WallpaperVisibility
import com.example.lunar.widget.LunarWidgetUpdater
import com.example.ui.theme.LocalLunarStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun WallpaperScreen(
  state: LunarUiState,
  adaptiveInfo: AdaptiveLayoutInfo,
  onSelectTheme: (WallpaperTheme, SimpleDate) -> Unit,
  onSetVisibility: (WallpaperVisibility) -> Unit,
  onToggleMoonOverlay: (Boolean) -> Unit,
  onToggleAutoHoliday: (Boolean) -> Unit,
  onApplyCurrentWallpaper: () -> Unit,
  onApplyTodayHolidayMatch: () -> Unit,
  onClearWallpaper: () -> Unit,
  onImportCustomPhoto: (android.net.Uri) -> Unit,
  modifier: Modifier = Modifier,
) {
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
    onResult = { uri -> uri?.let(onImportCustomPhoto) }
  )

  val launchPhotoPicker = {
    photoPickerLauncher.launch(
      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    )
  }

  when {
    adaptiveInfo.isTabletopPosture -> {
      val topHeight = adaptiveInfo.topPaneMaxHeightDp ?: (adaptiveInfo.windowHeightDp * 0.44f)
      Column(modifier = modifier.fillMaxSize()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = (topHeight - 56.dp).coerceAtLeast(160.dp))
            .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 6.dp),
          contentAlignment = Alignment.Center
        ) {
          WallpaperLivePreviewCard(
            state = state,
            previewWidth = 148.dp,
            compactMode = true
          )
        }
        Spacer(modifier = Modifier.height(adaptiveInfo.hingeVerticalGapDp))
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          WallpaperStyleAndApplyCard(
            state = state,
            isUltraCompact = adaptiveInfo.isUltraCompact,
            onSelectTheme = { onSelectTheme(it, state.today) },
            onPickCustomPhoto = launchPhotoPicker,
            onSetVisibility = onSetVisibility,
            onToggleMoonOverlay = onToggleMoonOverlay,
            onApplyCurrentWallpaper = onApplyCurrentWallpaper,
            onClearWallpaper = onClearWallpaper
          )
          HolidayAutoWallpaperCard(
            state = state,
            onToggleAutoHoliday = onToggleAutoHoliday,
            onApplyTodayHolidayMatch = onApplyTodayHolidayMatch,
            onPreviewMatch = { match -> onSelectTheme(match.theme, match.date) }
          )
          HomeScreenWidgetCard(state = state)
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }

    adaptiveInfo.isTwoPane -> {
      Row(
        modifier = modifier
          .fillMaxSize()
          .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(adaptiveInfo.hingeHorizontalGapDp)
      ) {
        Column(
          modifier = Modifier
            .weight(adaptiveInfo.leftPaneWidthFraction)
            .fillMaxHeight()
            .verticalScroll(rememberScrollState()),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          WallpaperLivePreviewCard(
            state = state,
            previewWidth = if (adaptiveInfo.windowHeightDp < 600.dp) 180.dp else 230.dp,
            compactMode = adaptiveInfo.isCompactHeight
          )
          Spacer(modifier = Modifier.height(16.dp))
        }

        Column(
          modifier = Modifier
            .weight(1f - adaptiveInfo.leftPaneWidthFraction)
            .fillMaxHeight()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          WallpaperStyleAndApplyCard(
            state = state,
            isUltraCompact = false,
            onSelectTheme = { onSelectTheme(it, state.today) },
            onPickCustomPhoto = launchPhotoPicker,
            onSetVisibility = onSetVisibility,
            onToggleMoonOverlay = onToggleMoonOverlay,
            onApplyCurrentWallpaper = onApplyCurrentWallpaper,
            onClearWallpaper = onClearWallpaper
          )
          HolidayAutoWallpaperCard(
            state = state,
            onToggleAutoHoliday = onToggleAutoHoliday,
            onApplyTodayHolidayMatch = onApplyTodayHolidayMatch,
            onPreviewMatch = { match -> onSelectTheme(match.theme, match.date) }
          )
          HomeScreenWidgetCard(state = state)
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }

    else -> {
      val previewW = when {
        adaptiveInfo.isUltraCompact -> 144.dp
        adaptiveInfo.isCompactHeight -> 152.dp
        else -> 168.dp
      }
      Column(
        modifier = modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = adaptiveInfo.horizontalPadding, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        WallpaperLivePreviewCard(
          state = state,
          previewWidth = previewW,
          compactMode = adaptiveInfo.isUltraCompact || adaptiveInfo.isCompactHeight
        )
        Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
          WallpaperStyleAndApplyCard(
            state = state,
            isUltraCompact = adaptiveInfo.isUltraCompact,
            onSelectTheme = { onSelectTheme(it, state.today) },
            onPickCustomPhoto = launchPhotoPicker,
            onSetVisibility = onSetVisibility,
            onToggleMoonOverlay = onToggleMoonOverlay,
            onApplyCurrentWallpaper = onApplyCurrentWallpaper,
            onClearWallpaper = onClearWallpaper
          )
        }
        Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
          HolidayAutoWallpaperCard(
            state = state,
            onToggleAutoHoliday = onToggleAutoHoliday,
            onApplyTodayHolidayMatch = onApplyTodayHolidayMatch,
            onPreviewMatch = { match -> onSelectTheme(match.theme, match.date) }
          )
        }
        Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
          HomeScreenWidgetCard(state = state)
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun WallpaperLivePreviewCard(
  state: LunarUiState,
  previewWidth: Dp,
  compactMode: Boolean,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val strings = LocalLunarStrings.current
  var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

  LaunchedEffect(
    state.previewWallpaperTheme,
    state.previewWallpaperDetail,
    state.wallpaperSettings.showMoonOverlay,
    state.isVietnamese,
    state.customPhotoRevision
  ) {
    val bmp = withContext(Dispatchers.Default) {
      val repo = WallpaperPreferencesRepository(context.applicationContext)
      WallpaperRenderer.renderPreviewBitmap(
        context = context.applicationContext,
        theme = state.previewWallpaperTheme,
        detail = state.previewWallpaperDetail,
        showMoonOverlay = state.wallpaperSettings.showMoonOverlay,
        isVietnamese = state.isVietnamese,
        customPhotoFile = repo.customPhotoFile
      )
    }
    previewBitmap = bmp
  }

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      border = BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline),
      shadowElevation = 6.dp,
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier
        .width(previewWidth)
        .aspectRatio(if (compactMode) 9f / 13.5f else 9f / 14.5f)
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        previewBitmap?.let { bmp ->
          Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = state.previewWallpaperTheme.localizedTitle(strings.isVietnamese),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        } ?: Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }

        Column(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 18.dp, start = 10.dp, end = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = strings.appTitle,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White.copy(alpha = 0.94f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = strings.formatWeekdayAndDate(
              state.previewWallpaperDate.dayOfWeekIndex,
              state.previewWallpaperDate.year,
              state.previewWallpaperDate.month,
              state.previewWallpaperDate.day
            ),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Surface(
          color = Color(0x990B1020),
          shape = CircleShape,
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 10.dp)
        ) {
          Text(
            text = strings.wallpaperPreviewBadge,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFE8C67D),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
      }
    }

    Text(
      text = state.previewWallpaperTheme.localizedTitle(strings.isVietnamese),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )

    val activeTheme = state.wallpaperSettings.activeAppTheme
    Surface(
      shape = CircleShape,
      color = if (activeTheme != null) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.82f)
      } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
      },
      border = BorderStroke(
        1.dp,
        if (activeTheme != null) {
          MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        } else {
          MaterialTheme.colorScheme.outlineVariant
        }
      ),
      modifier = Modifier.testTag("active_wallpaper_badge")
    ) {
      Text(
        text = if (activeTheme != null) {
          strings.wallpaperActiveBadgeFormat.format(activeTheme.localizedTitle(strings.isVietnamese))
        } else {
          strings.wallpaperDefaultPlainBadge
        },
        style = MaterialTheme.typography.labelMedium,
        color = if (activeTheme != null) {
          MaterialTheme.colorScheme.onPrimaryContainer
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WallpaperStyleAndApplyCard(
  state: LunarUiState,
  isUltraCompact: Boolean,
  onSelectTheme: (WallpaperTheme) -> Unit,
  onPickCustomPhoto: () -> Unit,
  onSetVisibility: (WallpaperVisibility) -> Unit,
  onToggleMoonOverlay: (Boolean) -> Unit,
  onApplyCurrentWallpaper: () -> Unit,
  onClearWallpaper: () -> Unit,
) {
  val strings = LocalLunarStrings.current
  val cardAlpha = LocalCardContainerAlpha.current
  val themes = remember(state.wallpaperSettings.hasCustomPhoto) {
    WallpaperTheme.entries.filter {
      it != WallpaperTheme.CUSTOM_PHOTO || state.wallpaperSettings.hasCustomPhoto
    }
  }

  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha)
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(if (isUltraCompact) 12.dp else 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = Icons.Rounded.Wallpaper,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
          )
          Text(
            text = strings.wallpaperSelectThemeTitle,
            style = if (isUltraCompact) {
              MaterialTheme.typography.titleLarge
            } else {
              MaterialTheme.typography.headlineMedium
            },
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        OutlinedButton(
          onClick = onPickCustomPhoto,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("wallpaper_pick_photo_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.PhotoLibrary,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.wallpaperPickPhotoLabel, style = MaterialTheme.typography.labelLarge)
        }
      }

      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(themes) { theme ->
          val selected = state.previewWallpaperTheme == theme
          val isApplied = state.wallpaperSettings.activeAppTheme == theme
          Surface(
            onClick = { onSelectTheme(theme) },
            shape = MaterialTheme.shapes.medium,
            color = if (selected) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            border = if (selected) {
              BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            } else {
              BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            },
            modifier = Modifier
              .width(152.dp)
              .minimumInteractiveComponentSize()
              .testTag("wallpaper_theme_${theme.id}")
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(themeSwatchColor(theme))
                )
                if (isApplied || selected) {
                  Icon(
                    imageVector = if (isApplied) Icons.Rounded.CheckCircle else Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = theme.localizedTitle(strings.isVietnamese),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) {
                  MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                  MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = theme.localizedSubtitle(strings.isVietnamese),
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) {
                  MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = strings.wallpaperVisibilityLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          WallpaperVisibility.entries.forEach { visibility ->
            FilterChip(
              selected = state.wallpaperSettings.visibility == visibility,
              onClick = { onSetVisibility(visibility) },
              label = { Text(visibility.localizedLabel(strings.isVietnamese)) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("wallpaper_visibility_${visibility.id}")
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
          Text(
            text = strings.wallpaperOverlayToggleTitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = strings.wallpaperOverlayToggleSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Switch(
          checked = state.wallpaperSettings.showMoonOverlay,
          onCheckedChange = onToggleMoonOverlay,
          modifier = Modifier.testTag("wallpaper_overlay_switch")
        )
      }

      Button(
        onClick = onApplyCurrentWallpaper,
        enabled = !state.isApplyingWallpaper,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("apply_wallpaper_button")
      ) {
        Icon(
          imageVector = Icons.Rounded.Wallpaper,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(strings.wallpaperSetButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }

      if (state.wallpaperSettings.activeAppTheme != null) {
        TextButton(
          onClick = onClearWallpaper,
          modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .minimumInteractiveComponentSize()
            .testTag("clear_wallpaper_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.Clear,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.wallpaperResetButton)
        }
      }

      state.lastApplyFeedbackText?.let { feedback ->
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("wallpaper_apply_feedback_banner")
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp)
            )
            Text(
              text = feedback,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HolidayAutoWallpaperCard(
  state: LunarUiState,
  onToggleAutoHoliday: (Boolean) -> Unit,
  onApplyTodayHolidayMatch: () -> Unit,
  onPreviewMatch: (HolidayWallpaperMatch) -> Unit,
) {
  val strings = LocalLunarStrings.current
  val cardAlpha = LocalCardContainerAlpha.current
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha)
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
            Text(
              text = strings.wallpaperAutoHolidayTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = strings.wallpaperAutoHolidaySubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Switch(
          checked = state.wallpaperSettings.autoChangeOnHoliday,
          onCheckedChange = onToggleAutoHoliday,
          modifier = Modifier.testTag("auto_holiday_wallpaper_switch")
        )
      }

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = "${strings.wallpaperTodayMatchPrefix}: ${state.todayHolidayMatch.localizedReason(strings.isVietnamese)}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
          )
          Text(
            text = state.todayHolidayMatch.theme.localizedTitle(strings.isVietnamese),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
          )
          OutlinedButton(
            onClick = onApplyTodayHolidayMatch,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("apply_today_holiday_wallpaper_button")
          ) {
            Text(strings.wallpaperApplyTodayMatch)
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = strings.wallpaperUpcomingScheduleTitle,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = strings.wallpaperUpcomingScheduleHint,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        state.upcomingHolidayMatches.forEach { match ->
          val dateStr = strings.formatGregorianShort(match.date.year, match.date.month, match.date.day)
          Surface(
            onClick = { onPreviewMatch(match) },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("holiday_wp_match_${match.date.formatIso()}")
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(14.dp)
                  .clip(CircleShape)
                  .background(themeSwatchColor(match.theme))
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = match.localizedReason(strings.isVietnamese),
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "$dateStr · ${match.theme.localizedTitle(strings.isVietnamese)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun themeSwatchColor(theme: WallpaperTheme): Color = when (theme) {
  WallpaperTheme.OBSERVATORY -> Color(0xFF1F3263)
  WallpaperTheme.LUNAR_NEW_YEAR -> Color(0xFFC93B32)
  WallpaperTheme.MID_AUTUMN -> Color(0xFFE8C67D)
  WallpaperTheme.SPRING_BLOSSOM -> Color(0xFF3E8C73)
  WallpaperTheme.SUMMER_SOLSTICE -> Color(0xFFD97848)
  WallpaperTheme.WINTER_SOLSTICE -> Color(0xFF3976A8)
  WallpaperTheme.CUSTOM_PHOTO -> Color(0xFF8B7AC7)
}

@Composable
private fun HomeScreenWidgetCard(state: LunarUiState) {
  val context = LocalContext.current
  val strings = LocalLunarStrings.current
  val cardAlpha = LocalCardContainerAlpha.current
  var pinFeedback by remember { mutableStateOf<String?>(null) }
  val todayDetail = state.selectedDayDetail
  val activeTheme = state.wallpaperSettings.activeAppTheme
  var widgetBackdrop by remember { mutableStateOf<Bitmap?>(null) }

  LaunchedEffect(
    activeTheme,
    state.wallpaperSettings.visibility,
    state.customPhotoRevision
  ) {
    widgetBackdrop = if (activeTheme != null) {
      withContext(Dispatchers.Default) {
        val repo = WallpaperPreferencesRepository(context.applicationContext)
        WallpaperRenderer.renderWidgetBackdropBitmap(
          context = context.applicationContext,
          theme = activeTheme,
          visibility = state.wallpaperSettings.visibility,
          customPhotoFile = repo.customPhotoFile
        )
      }
    } else {
      null
    }
  }

  val nextFestival = remember(state.today, strings.isVietnamese) {
    com.example.lunar.engine.LunarCalendarEngine.findNextUpcomingFestival(
      state.today,
      strings.isVietnamese
    )
  }
  val locale = if (strings.isVietnamese) java.util.Locale("vi", "VN") else java.util.Locale.ENGLISH
  val weekdayUpper = strings.weekdaysFull[todayDetail.gregorianDate.dayOfWeekIndex].uppercase(locale)
  val gregorianNumeric = if (strings.isVietnamese) {
    "${todayDetail.gregorianDate.day}/${todayDetail.gregorianDate.month}/${todayDetail.gregorianDate.year}"
  } else {
    "${todayDetail.gregorianDate.month}/${todayDetail.gregorianDate.day}/${todayDetail.gregorianDate.year}"
  }
  val lunarLine = if (strings.isVietnamese) {
    "${todayDetail.lunarDate.day} Tháng ${todayDetail.lunarDate.month}, ${todayDetail.lunarDate.yearGanZhi}"
  } else {
    "${todayDetail.lunarDate.day} ${todayDetail.lunarDate.monthNameLocalized}, ${todayDetail.lunarDate.yearGanZhi}"
  }
  val festivalLine = todayDetail.festivals.firstOrNull()?.name
    ?: todayDetail.solarTerm?.name
    ?: nextFestival?.let {
      "${it.festival.name} (${it.gregorianDate.day}/${it.gregorianDate.month})"
    }
    ?: "${todayDetail.almanac.dayOfficer} · ${strings.litShortFormat.format(todayDetail.moonPhase.illuminationPercent)}"

  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha)
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Rounded.Widgets,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.widgetCardTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = strings.widgetCardSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      // Live mini preview matching the synced home screen widget & active app wallpaper
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (widgetBackdrop == null) Color(0xFFFFFFFF) else Color(0xFF121B31),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(modifier = Modifier.fillMaxWidth()) {
          widgetBackdrop?.let { bmp ->
            Image(
              bitmap = bmp.asImageBitmap(),
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize()
            )
          }
          val fgPrimary = if (widgetBackdrop != null) Color(0xFFFDFBF7) else Color(0xFF14223B)
          val fgLunar = if (widgetBackdrop != null) Color(0xFFFFDF95) else Color(0xFF2B3E60)
          val fgCoral = if (widgetBackdrop != null) Color(0xFFFF967D) else Color(0xFFE55335)

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Text(
                  text = weekdayUpper,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = fgPrimary,
                  maxLines = 1
                )
                MiniMoonGlyph(
                  cycleFraction = todayDetail.moonPhase.cycleFraction,
                  modifier = Modifier.size(16.dp)
                )
              }
              Text(
                text = gregorianNumeric,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = fgPrimary,
                maxLines = 1
              )
              Text(
                text = lunarLine,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = fgLunar,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = festivalLine,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = fgCoral,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              MiniMoonGlyph(
                cycleFraction = todayDetail.moonPhase.cycleFraction,
                modifier = Modifier.size(34.dp)
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = strings.litShortFormat.format(todayDetail.moonPhase.illuminationPercent),
                style = MaterialTheme.typography.labelSmall,
                color = fgLunar
              )
            }
          }
        }
      }

      OutlinedButton(
        onClick = {
          val requested = LunarWidgetUpdater.requestPinWidget(context)
          pinFeedback = if (requested) {
            strings.widgetPinPromptOpened
          } else {
            strings.widgetManualAddHint
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("add_widget_button")
      ) {
        Icon(
          imageVector = Icons.Rounded.Widgets,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(strings.widgetAddToHomeButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }

      pinFeedback?.let { feedback ->
        Text(
          text = feedback,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.testTag("widget_pin_feedback")
        )
      }
    }
  }
}
