package com.example.lunar.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Brightness3
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lunar.ui.components.AppWallpaperBackdrop
import com.example.lunar.ui.screens.CalendarScreen
import com.example.lunar.ui.screens.ConverterAndFestivalsScreen
import com.example.lunar.ui.screens.MoonTrackerScreen
import com.example.lunar.ui.screens.WallpaperScreen
import com.example.lunar.wallpaper.WallpaperPreferencesRepository
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalLunarStrings
import com.example.ui.theme.LunarCalendarTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LunarCalendarApp(
  providedViewModel: LunarCalendarViewModel? = null,
) {
  val context = LocalContext.current
  val viewModel: LunarCalendarViewModel = providedViewModel ?: viewModel(
    factory = remember(context.applicationContext) {
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return LunarCalendarViewModel(
            wallpaperRepository = WallpaperPreferencesRepository(context.applicationContext)
          ) as T
        }
      }
    }
  )

  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val foldingFeature by rememberFoldingFeatureState()
  val customPhotoFile = remember(context.applicationContext) {
    WallpaperPreferencesRepository(context.applicationContext).customPhotoFile
  }

  LaunchedEffect(state.wallpaperStatusMessage) {
    val msg = state.wallpaperStatusMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearWallpaperStatusMessage()
  }

  BackHandler(enabled = state.selectedTab != LunarTab.CALENDAR) {
    viewModel.selectTab(LunarTab.CALENDAR)
  }

  LunarCalendarTheme(
    themeMode = state.themeMode,
    isVietnamese = state.isVietnamese
  ) {
    val strings = LocalLunarStrings.current
    val activeTheme = state.wallpaperSettings.activeAppTheme
    val cardAlpha = if (activeTheme != null) state.wallpaperSettings.visibility.cardAlpha else 1f

    CompositionLocalProvider(LocalCardContainerAlpha provides cardAlpha) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val adaptiveInfo = rememberAdaptiveLayoutInfo(
          windowWidthDp = maxWidth,
          windowHeightDp = maxHeight,
          foldingFeature = foldingFeature
        )

        AppWallpaperBackdrop(
          activeTheme = activeTheme,
          visibility = state.wallpaperSettings.visibility,
          themeMode = state.themeMode,
          showMoonOverlay = state.wallpaperSettings.showMoonOverlay,
          dayDetail = state.selectedDayDetail,
          customPhotoFile = customPhotoFile,
          customPhotoRevision = state.customPhotoRevision,
          modifier = Modifier.fillMaxSize()
        )

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = Color.Transparent,
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          topBar = {
            TopAppBar(
              title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.Brightness3,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = strings.appTitle,
                    style = if (adaptiveInfo.isUltraCompact) {
                      MaterialTheme.typography.titleMedium
                    } else {
                      MaterialTheme.typography.titleLarge
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              },
              actions = {
                val langCode = if (state.isVietnamese) "VI" else "EN"
                val langDisplay = if (state.isVietnamese) "Tiếng Việt" else "English"
                Surface(
                  onClick = { viewModel.cycleLanguage(context.applicationContext) },
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .semantics {
                      contentDescription = strings.languageButtonDescFormat.format(langDisplay)
                    }
                    .testTag("language_mode_button")
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Translate,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = langCode,
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                }

                IconButton(
                  onClick = viewModel::cycleThemeMode,
                  modifier = Modifier.testTag("theme_mode_button")
                ) {
                  val themeIcon = when (state.themeMode) {
                    AppThemeMode.NIGHT -> Icons.Rounded.DarkMode
                    AppThemeMode.PARCHMENT -> Icons.Rounded.LightMode
                    AppThemeMode.SYSTEM -> Icons.Rounded.SettingsBrightness
                  }
                  val themeLabel = if (state.isVietnamese) state.themeMode.labelVi else state.themeMode.labelEn
                  Icon(
                    imageVector = themeIcon,
                    contentDescription = strings.themeButtonDescFormat.format(themeLabel),
                    modifier = Modifier.size(22.dp)
                  )
                }
              },
              colors = TopAppBarDefaults.topAppBarColors(
                containerColor = if (activeTheme != null) {
                  MaterialTheme.colorScheme.background.copy(alpha = 0.45f)
                } else {
                  MaterialTheme.colorScheme.background
                },
                titleContentColor = MaterialTheme.colorScheme.onBackground
              )
            )
          },
          bottomBar = {
            if (!adaptiveInfo.useNavigationRail) {
              NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(
                  alpha = if (activeTheme != null) 0.90f else 1f
                ),
                tonalElevation = 0.dp
              ) {
                LunarTab.entries.forEach { tab ->
                  val selected = state.selectedTab == tab
                  val label = tabLabel(tab, strings)
                  NavigationBarItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(tab) },
                    alwaysShowLabel = !adaptiveInfo.isUltraCompact,
                    icon = {
                      Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = label,
                        modifier = Modifier.size(22.dp)
                      )
                    },
                    label = {
                      Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                    },
                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                  )
                }
              }
            }
          }
        ) { innerPadding ->
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding)
          ) {
            if (adaptiveInfo.useNavigationRail) {
              NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface.copy(
                  alpha = if (activeTheme != null) 0.90f else 1f
                ),
                modifier = Modifier.fillMaxHeight()
              ) {
                Spacer(modifier = Modifier.height(12.dp))
                LunarTab.entries.forEach { tab ->
                  val selected = state.selectedTab == tab
                  val label = tabLabel(tab, strings)
                  NavigationRailItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(tab) },
                    icon = {
                      Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = label,
                        modifier = Modifier.size(22.dp)
                      )
                    },
                    label = {
                      Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                    },
                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                  )
                }
              }
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
            ) {
              when (state.selectedTab) {
                LunarTab.CALENDAR -> CalendarScreen(
                  state = state,
                  adaptiveInfo = adaptiveInfo,
                  onPreviousMonth = viewModel::previousMonth,
                  onNextMonth = viewModel::nextMonth,
                  onJumpToMonthYear = viewModel::jumpToMonthYear,
                  onSelectDate = { viewModel.selectDate(it) },
                  onJumpToToday = viewModel::jumpToToday
                )

                LunarTab.MOON -> MoonTrackerScreen(
                  state = state,
                  adaptiveInfo = adaptiveInfo,
                  onScrubOffset = viewModel::scrubMoonDateByOffset,
                  onSelectDateInCalendar = { viewModel.selectDate(it, switchToCalendar = true) }
                )

                LunarTab.CONVERTER -> ConverterAndFestivalsScreen(
                  state = state,
                  adaptiveInfo = adaptiveInfo,
                  onSetDirection = viewModel::setConverterDirection,
                  onUpdateSolarInput = viewModel::updateSolarConverterInput,
                  onUpdateLunarInput = viewModel::updateLunarConverterInput,
                  onSetDirectoryFilter = viewModel::setDirectoryFilter,
                  onChangeDirectoryYear = viewModel::changeDirectoryYear,
                  onOpenInCalendar = { viewModel.selectDate(it, switchToCalendar = true) }
                )

                LunarTab.WALLPAPER -> WallpaperScreen(
                  state = state,
                  adaptiveInfo = adaptiveInfo,
                  onSelectTheme = viewModel::selectPreviewWallpaperTheme,
                  onSetVisibility = { viewModel.setWallpaperVisibility(it, context.applicationContext) },
                  onToggleMoonOverlay = { viewModel.toggleMoonOverlay(it, context.applicationContext) },
                  onToggleAutoHoliday = { enabled -> viewModel.toggleAutoChangeOnHoliday(enabled, context) },
                  onApplyCurrentWallpaper = { viewModel.applyCurrentWallpaper(context.applicationContext) },
                  onApplyTodayHolidayMatch = { viewModel.applyTodayHolidayWallpaperNow(context.applicationContext) },
                  onClearWallpaper = { viewModel.clearAppWallpaper(context.applicationContext) },
                  onImportCustomPhoto = { uri -> viewModel.importCustomWallpaperPhoto(uri, context) }
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun tabLabel(tab: LunarTab, strings: LocalizedStrings): String = when (tab) {
  LunarTab.CALENDAR -> strings.tabCalendar
  LunarTab.MOON -> strings.tabMoon
  LunarTab.CONVERTER -> strings.tabConverter
  LunarTab.WALLPAPER -> strings.tabWallpaper
}

private fun tabIcon(tab: LunarTab, selected: Boolean) = when (tab) {
  LunarTab.CALENDAR -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
  LunarTab.MOON -> if (selected) Icons.Rounded.Brightness3 else Icons.Outlined.Brightness3
  LunarTab.CONVERTER -> if (selected) Icons.Rounded.SwapHoriz else Icons.Outlined.SwapHoriz
  LunarTab.WALLPAPER -> if (selected) Icons.Rounded.Wallpaper else Icons.Outlined.Wallpaper
}
