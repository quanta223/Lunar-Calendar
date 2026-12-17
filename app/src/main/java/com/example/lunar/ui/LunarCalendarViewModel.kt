package com.example.lunar.ui

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lunar.engine.AstronomicalEngine
import com.example.lunar.engine.LunarCalendarEngine
import com.example.lunar.model.CalendarGridCell
import com.example.lunar.model.DayDetail
import com.example.lunar.model.FestivalOccurrence
import com.example.lunar.model.MoonPhaseEvent
import com.example.lunar.model.SimpleDate
import com.example.lunar.model.SolarTermOccurrence
import com.example.lunar.wallpaper.HolidayWallpaperMatch
import com.example.lunar.wallpaper.HolidayWallpaperMatcher
import com.example.lunar.wallpaper.HolidayWallpaperScheduler
import com.example.lunar.wallpaper.WallpaperPreferencesRepository
import com.example.lunar.wallpaper.WallpaperSettings
import com.example.lunar.wallpaper.WallpaperTheme
import com.example.lunar.wallpaper.WallpaperVisibility
import com.example.lunar.widget.LunarWidgetUpdater
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LunarTab {
  CALENDAR,
  MOON,
  CONVERTER,
  WALLPAPER
}

enum class ConverterDirection {
  SOLAR_TO_LUNAR,
  LUNAR_TO_SOLAR
}

enum class AlmanacDirectoryFilter {
  FESTIVALS,
  SOLAR_TERMS
}

@Immutable
data class LunarUiState(
  val today: SimpleDate,
  val displayedYear: Int,
  val displayedMonth: Int,
  val selectedDate: SimpleDate,
  val selectedTab: LunarTab = LunarTab.CALENDAR,
  val themeMode: AppThemeMode = AppThemeMode.NIGHT,
  val language: AppLanguage = AppLanguage.AUTO,
  val isVietnamese: Boolean = false,
  val monthGrid: List<CalendarGridCell> = emptyList(),
  val selectedDayDetail: DayDetail,
  val moonScrubDate: SimpleDate,
  val moonScrubDetail: DayDetail,
  val upcomingPhases: List<MoonPhaseEvent> = emptyList(),
  val directoryYear: Int,
  val directoryFilter: AlmanacDirectoryFilter = AlmanacDirectoryFilter.FESTIVALS,
  val yearFestivals: List<FestivalOccurrence> = emptyList(),
  val yearSolarTerms: List<SolarTermOccurrence> = emptyList(),
  val converterDirection: ConverterDirection = ConverterDirection.SOLAR_TO_LUNAR,
  val solarInput: SimpleDate,
  val solarConvertedDetail: DayDetail,
  val lunarInputYear: Int,
  val lunarInputMonth: Int,
  val lunarInputDay: Int,
  val lunarInputIsLeap: Boolean,
  val lunarConvertedGregorian: SimpleDate?,
  val lunarConvertedDetail: DayDetail?,
  // Wallpaper state
  val wallpaperSettings: WallpaperSettings = WallpaperSettings(),
  val previewWallpaperTheme: WallpaperTheme = WallpaperTheme.OBSERVATORY,
  val previewWallpaperDate: SimpleDate = today,
  val previewWallpaperDetail: DayDetail = selectedDayDetail,
  val todayHolidayMatch: HolidayWallpaperMatch,
  val upcomingHolidayMatches: List<HolidayWallpaperMatch> = emptyList(),
  val isApplyingWallpaper: Boolean = false,
  val wallpaperStatusMessage: String? = null,
  val lastApplySucceeded: Boolean? = null,
  val lastApplyFeedbackText: String? = null,
  val customPhotoRevision: Int = 0,
) {
  val isShowingTodayMonth: Boolean
    get() = displayedYear == today.year && displayedMonth == today.month

  val isTodaySelected: Boolean
    get() = selectedDate == today
}

class LunarCalendarViewModel(
  initialToday: SimpleDate = SimpleDate.today(),
  initialLanguage: AppLanguage = AppLanguage.VIETNAMESE,
  private val wallpaperRepository: WallpaperPreferencesRepository? = null,
) : ViewModel() {

  private val _uiState: MutableStateFlow<LunarUiState>

  init {
    val clampedToday = clampDate(initialToday)
    val isVi = initialLanguage.isVietnameseActive()
    val initialLunar = LunarCalendarEngine.toLunar(clampedToday, isVi)
    val initialDetail = LunarCalendarEngine.getDayDetail(clampedToday, clampedToday, isVi)
    val initialGrid = LunarCalendarEngine.buildMonthGrid(clampedToday.year, clampedToday.month, clampedToday, isVi)
    val initialPhases = AstronomicalEngine.getUpcomingMoonPhases(clampedToday, count = 6)
    val initialFestivals = LunarCalendarEngine.getFestivalsForGregorianYear(clampedToday.year, isVi)
    val initialTerms = AstronomicalEngine.getSolarTermsForYear(clampedToday.year, isVi)
    val todayMatch = HolidayWallpaperMatcher.matchForDate(clampedToday)
    val upcomingMatches = HolidayWallpaperMatcher.findUpcomingHolidayMatches(clampedToday, limit = 5)

    _uiState = MutableStateFlow(
      LunarUiState(
        today = clampedToday,
        displayedYear = clampedToday.year,
        displayedMonth = clampedToday.month,
        selectedDate = clampedToday,
        language = initialLanguage,
        isVietnamese = isVi,
        monthGrid = initialGrid,
        selectedDayDetail = initialDetail,
        moonScrubDate = clampedToday,
        moonScrubDetail = initialDetail,
        upcomingPhases = initialPhases,
        directoryYear = clampedToday.year,
        yearFestivals = initialFestivals,
        yearSolarTerms = initialTerms,
        solarInput = clampedToday,
        solarConvertedDetail = initialDetail,
        lunarInputYear = initialLunar.year,
        lunarInputMonth = initialLunar.month,
        lunarInputDay = initialLunar.day,
        lunarInputIsLeap = initialLunar.isLeapMonth,
        lunarConvertedGregorian = clampedToday,
        lunarConvertedDetail = initialDetail,
        todayHolidayMatch = todayMatch,
        upcomingHolidayMatches = upcomingMatches,
        previewWallpaperTheme = todayMatch.theme,
        previewWallpaperDate = clampedToday,
        previewWallpaperDetail = initialDetail,
      )
    )

    wallpaperRepository?.let { repo ->
      viewModelScope.launch {
        val savedLanguage = runCatching { repo.getAppLanguage() }.getOrNull()
        if (savedLanguage != null && savedLanguage != _uiState.value.language) {
          setLanguage(savedLanguage, context = null, persist = false)
        }
        var didInitialHolidayCheck = false
        repo.settingsFlow.collect { settings ->
          val todayIso = _uiState.value.today.formatIso()
          val currentMatch = _uiState.value.todayHolidayMatch
          if (!didInitialHolidayCheck) {
            didInitialHolidayCheck = true
            if (settings.autoChangeOnHoliday &&
              (settings.lastAutoAppliedDateIso != todayIso || settings.activeAppTheme != currentMatch.theme)
            ) {
              repo.recordApplied(currentMatch.theme, todayIso, isAuto = true)
              return@collect
            }
          }
          _uiState.update { state ->
            state.copy(
              wallpaperSettings = settings,
              previewWallpaperTheme = if (state.previewWallpaperDate == state.today &&
                settings.selectedTheme != WallpaperTheme.CUSTOM_PHOTO
              ) {
                settings.selectedTheme
              } else {
                state.previewWallpaperTheme
              }
            )
          }
        }
      }
    }
  }

  val uiState: StateFlow<LunarUiState> = _uiState.asStateFlow()

  fun selectTab(tab: LunarTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun cycleThemeMode() {
    _uiState.update { state ->
      val next = when (state.themeMode) {
        AppThemeMode.NIGHT -> AppThemeMode.PARCHMENT
        AppThemeMode.PARCHMENT -> AppThemeMode.SYSTEM
        AppThemeMode.SYSTEM -> AppThemeMode.NIGHT
      }
      state.copy(themeMode = next)
    }
  }

  fun setLanguage(
    language: AppLanguage,
    context: Context? = null,
    persist: Boolean = true,
  ) {
    _uiState.update { state ->
      val isVi = language.isVietnameseActive()
      rebuildLocalizedData(state.copy(language = language, isVietnamese = isVi))
    }
    if (persist) {
      wallpaperRepository?.let { repo ->
        viewModelScope.launch {
          runCatching { repo.setAppLanguage(language) }
          if (context != null) {
            LunarWidgetUpdater.updateAll(context.applicationContext)
          }
        }
      }
    }
  }

  fun cycleLanguage(context: Context? = null) {
    val next = if (_uiState.value.isVietnamese) AppLanguage.ENGLISH else AppLanguage.VIETNAMESE
    setLanguage(next, context = context, persist = true)
  }

  private fun rebuildLocalizedData(state: LunarUiState): LunarUiState {
    val isVi = state.isVietnamese
    return state.copy(
      monthGrid = LunarCalendarEngine.buildMonthGrid(state.displayedYear, state.displayedMonth, state.today, isVi),
      selectedDayDetail = LunarCalendarEngine.getDayDetail(state.selectedDate, state.today, isVi),
      moonScrubDetail = LunarCalendarEngine.getDayDetail(state.moonScrubDate, state.today, isVi),
      previewWallpaperDetail = LunarCalendarEngine.getDayDetail(state.previewWallpaperDate, state.today, isVi),
      yearFestivals = LunarCalendarEngine.getFestivalsForGregorianYear(state.directoryYear, isVi),
      yearSolarTerms = AstronomicalEngine.getSolarTermsForYear(state.directoryYear, isVi),
      solarConvertedDetail = LunarCalendarEngine.getDayDetail(state.solarInput, state.today, isVi),
      lunarConvertedDetail = state.lunarConvertedGregorian?.let {
        LunarCalendarEngine.getDayDetail(it, state.today, isVi)
      }
    )
  }

  fun selectDate(date: SimpleDate, switchToCalendar: Boolean = false) {
    val clamped = clampDate(date)
    _uiState.update { state ->
      val needsNewGrid = clamped.year != state.displayedYear || clamped.month != state.displayedMonth
      val newGrid = if (needsNewGrid) {
        LunarCalendarEngine.buildMonthGrid(clamped.year, clamped.month, state.today, state.isVietnamese)
      } else {
        state.monthGrid
      }
      val detail = LunarCalendarEngine.getDayDetail(clamped, state.today, state.isVietnamese)
      state.copy(
        displayedYear = clamped.year,
        displayedMonth = clamped.month,
        selectedDate = clamped,
        monthGrid = newGrid,
        selectedDayDetail = detail,
        moonScrubDate = clamped,
        moonScrubDetail = detail,
        upcomingPhases = AstronomicalEngine.getUpcomingMoonPhases(clamped, count = 6),
        selectedTab = if (switchToCalendar) LunarTab.CALENDAR else state.selectedTab
      )
    }
  }

  fun previousMonth() {
    _uiState.update { state ->
      val (y, m) = if (state.displayedMonth == 1) {
        (state.displayedYear - 1) to 12
      } else {
        state.displayedYear to (state.displayedMonth - 1)
      }
      if (y < LunarCalendarEngine.MIN_YEAR) return@update state
      updateMonth(state, y, m)
    }
  }

  fun nextMonth() {
    _uiState.update { state ->
      val (y, m) = if (state.displayedMonth == 12) {
        (state.displayedYear + 1) to 1
      } else {
        state.displayedYear to (state.displayedMonth + 1)
      }
      if (y > LunarCalendarEngine.MAX_YEAR) return@update state
      updateMonth(state, y, m)
    }
  }

  fun jumpToMonthYear(year: Int, month: Int) {
    val clampedYear = year.coerceIn(LunarCalendarEngine.MIN_YEAR, LunarCalendarEngine.MAX_YEAR)
    val clampedMonth = month.coerceIn(1, 12)
    _uiState.update { state -> updateMonth(state, clampedYear, clampedMonth) }
  }

  fun jumpToToday() {
    selectDate(_uiState.value.today, switchToCalendar = true)
  }

  fun scrubMoonDateByOffset(dayOffsetFromSelected: Int) {
    _uiState.update { state ->
      val target = clampDate(state.selectedDate.plusDays(dayOffsetFromSelected.toLong()))
      state.copy(
        moonScrubDate = target,
        moonScrubDetail = LunarCalendarEngine.getDayDetail(target, state.today, state.isVietnamese)
      )
    }
  }

  fun setDirectoryFilter(filter: AlmanacDirectoryFilter) {
    _uiState.update { it.copy(directoryFilter = filter) }
  }

  fun changeDirectoryYear(delta: Int) {
    _uiState.update { state ->
      val nextYear = (state.directoryYear + delta)
        .coerceIn(LunarCalendarEngine.MIN_YEAR, LunarCalendarEngine.MAX_YEAR)
      if (nextYear == state.directoryYear) return@update state
      state.copy(
        directoryYear = nextYear,
        yearFestivals = LunarCalendarEngine.getFestivalsForGregorianYear(nextYear, state.isVietnamese),
        yearSolarTerms = AstronomicalEngine.getSolarTermsForYear(nextYear, state.isVietnamese)
      )
    }
  }

  fun setConverterDirection(direction: ConverterDirection) {
    _uiState.update { it.copy(converterDirection = direction) }
  }

  fun updateSolarConverterInput(year: Int, month: Int, day: Int) {
    val safeYear = year.coerceIn(LunarCalendarEngine.MIN_YEAR, LunarCalendarEngine.MAX_YEAR)
    val safeMonth = month.coerceIn(1, 12)
    val maxDay = SimpleDate.daysInMonth(safeYear, safeMonth)
    val safeDay = day.coerceIn(1, maxDay)
    val candidate = clampDate(SimpleDate(safeYear, safeMonth, safeDay))
    _uiState.update { state ->
      state.copy(
        solarInput = candidate,
        solarConvertedDetail = LunarCalendarEngine.getDayDetail(candidate, state.today, state.isVietnamese)
      )
    }
  }

  fun updateLunarConverterInput(
    year: Int,
    month: Int,
    day: Int,
    isLeap: Boolean,
  ) {
    val safeYear = year.coerceIn(LunarCalendarEngine.MIN_YEAR, LunarCalendarEngine.MAX_YEAR)
    val safeMonth = month.coerceIn(1, 12)
    val yearLeapMonth = LunarCalendarEngine.leapMonthOfYear(safeYear)
    val safeLeap = isLeap && yearLeapMonth == safeMonth
    val maxDay = if (safeLeap) {
      LunarCalendarEngine.leapMonthDays(safeYear)
    } else {
      LunarCalendarEngine.monthDays(safeYear, safeMonth)
    }
    val safeDay = day.coerceIn(1, maxDay)
    val gregorian = LunarCalendarEngine.toGregorian(safeYear, safeMonth, safeDay, safeLeap)
    _uiState.update { state ->
      state.copy(
        lunarInputYear = safeYear,
        lunarInputMonth = safeMonth,
        lunarInputDay = safeDay,
        lunarInputIsLeap = safeLeap,
        lunarConvertedGregorian = gregorian,
        lunarConvertedDetail = gregorian?.let {
          LunarCalendarEngine.getDayDetail(it, state.today, state.isVietnamese)
        }
      )
    }
  }

  // Wallpaper Actions (in-app wallpaper only)
  fun selectPreviewWallpaperTheme(theme: WallpaperTheme, previewDate: SimpleDate = _uiState.value.today) {
    _uiState.update { state ->
      val detail = LunarCalendarEngine.getDayDetail(previewDate, state.today, state.isVietnamese)
      state.copy(
        previewWallpaperTheme = theme,
        previewWallpaperDate = previewDate,
        previewWallpaperDetail = detail,
        wallpaperSettings = state.wallpaperSettings.copy(selectedTheme = theme),
        lastApplyFeedbackText = null,
        lastApplySucceeded = null
      )
    }
    wallpaperRepository?.let { repo ->
      viewModelScope.launch { repo.setSelectedTheme(theme) }
    }
  }

  fun setWallpaperVisibility(visibility: WallpaperVisibility, context: Context? = null) {
    _uiState.update {
      it.copy(wallpaperSettings = it.wallpaperSettings.copy(visibility = visibility))
    }
    wallpaperRepository?.let { repo ->
      viewModelScope.launch {
        repo.setVisibility(visibility)
        if (context != null) {
          LunarWidgetUpdater.updateAll(context.applicationContext)
        }
      }
    }
  }

  fun toggleMoonOverlay(enabled: Boolean, context: Context? = null) {
    _uiState.update { it.copy(wallpaperSettings = it.wallpaperSettings.copy(showMoonOverlay = enabled)) }
    wallpaperRepository?.let { repo ->
      viewModelScope.launch {
        repo.setShowMoonOverlay(enabled)
        if (context != null) {
          LunarWidgetUpdater.updateAll(context.applicationContext)
        }
      }
    }
  }

  fun toggleAutoChangeOnHoliday(enabled: Boolean, context: Context) {
    _uiState.update { it.copy(wallpaperSettings = it.wallpaperSettings.copy(autoChangeOnHoliday = enabled)) }
    HolidayWallpaperScheduler.syncSchedule(context.applicationContext, enabled)
    wallpaperRepository?.let { repo ->
      viewModelScope.launch {
        repo.setAutoChangeOnHoliday(enabled)
      }
    }
    if (enabled && _uiState.value.todayHolidayMatch.isHolidayMatch) {
      applyTodayHolidayWallpaperNow(context)
    }
  }

  fun importCustomWallpaperPhoto(uri: Uri, context: Context) {
    val repo = wallpaperRepository ?: WallpaperPreferencesRepository(context.applicationContext)
    val strings = LunarStringsProvider.get(_uiState.value.isVietnamese)
    viewModelScope.launch {
      val saved = repo.saveCustomPhotoFromUri(uri)
      if (saved) {
        _uiState.update { state ->
          state.copy(
            previewWallpaperTheme = WallpaperTheme.CUSTOM_PHOTO,
            previewWallpaperDate = state.today,
            previewWallpaperDetail = LunarCalendarEngine.getDayDetail(state.today, state.today, state.isVietnamese),
            wallpaperSettings = state.wallpaperSettings.copy(
              selectedTheme = WallpaperTheme.CUSTOM_PHOTO,
              activeAppTheme = WallpaperTheme.CUSTOM_PHOTO,
              hasCustomPhoto = true
            ),
            customPhotoRevision = state.customPhotoRevision + 1,
            wallpaperStatusMessage = strings.wallpaperAppliedSuccess,
            lastApplySucceeded = true,
            lastApplyFeedbackText = strings.wallpaperAppliedSuccessFormat.format(
              WallpaperTheme.CUSTOM_PHOTO.localizedTitle(state.isVietnamese)
            )
          )
        }
        runCatching {
          repo.recordApplied(WallpaperTheme.CUSTOM_PHOTO, _uiState.value.today.formatIso(), isAuto = false)
          LunarWidgetUpdater.updateAll(context.applicationContext)
        }
      }
    }
  }

  fun applyCurrentWallpaper(context: Context? = null) {
    val state = _uiState.value
    applyAppWallpaperInternal(
      theme = state.previewWallpaperTheme,
      isAuto = false,
      context = context
    )
  }

  fun applyTodayHolidayWallpaperNow(context: Context? = null) {
    val state = _uiState.value
    val match = state.todayHolidayMatch
    val todayDetail = LunarCalendarEngine.getDayDetail(state.today, state.today, state.isVietnamese)
    _uiState.update {
      it.copy(
        previewWallpaperTheme = match.theme,
        previewWallpaperDate = state.today,
        previewWallpaperDetail = todayDetail,
        wallpaperSettings = it.wallpaperSettings.copy(selectedTheme = match.theme)
      )
    }
    applyAppWallpaperInternal(
      theme = match.theme,
      isAuto = true,
      context = context
    )
  }

  fun clearAppWallpaper(context: Context? = null) {
    val strings = LunarStringsProvider.get(_uiState.value.isVietnamese)
    _uiState.update { state ->
      state.copy(
        wallpaperSettings = state.wallpaperSettings.copy(activeAppTheme = null),
        wallpaperStatusMessage = strings.wallpaperResetSuccess,
        lastApplySucceeded = true,
        lastApplyFeedbackText = strings.wallpaperResetSuccess
      )
    }
    wallpaperRepository?.let { repo ->
      viewModelScope.launch {
        repo.clearActiveWallpaper()
        if (context != null) {
          LunarWidgetUpdater.updateAll(context.applicationContext)
        }
      }
    }
  }

  private fun applyAppWallpaperInternal(
    theme: WallpaperTheme,
    isAuto: Boolean,
    context: Context? = null,
  ) {
    val state = _uiState.value
    val strings = LunarStringsProvider.get(state.isVietnamese)
    val themeName = theme.localizedTitle(state.isVietnamese)
    val todayIso = state.today.formatIso()

    _uiState.update {
      it.copy(
        wallpaperSettings = it.wallpaperSettings.copy(
          selectedTheme = theme,
          activeAppTheme = theme,
          lastAutoAppliedDateIso = if (isAuto) todayIso else it.wallpaperSettings.lastAutoAppliedDateIso
        ),
        isApplyingWallpaper = false,
        wallpaperStatusMessage = strings.wallpaperAppliedSuccess,
        lastApplySucceeded = true,
        lastApplyFeedbackText = strings.wallpaperAppliedSuccessFormat.format(themeName)
      )
    }

    wallpaperRepository?.let { repo ->
      viewModelScope.launch {
        runCatching {
          repo.recordApplied(theme, todayIso, isAuto = isAuto)
          if (context != null) {
            LunarWidgetUpdater.updateAll(context.applicationContext)
          }
        }
      }
    }
  }

  fun clearWallpaperStatusMessage() {
    _uiState.update { it.copy(wallpaperStatusMessage = null) }
  }

  private fun updateMonth(state: LunarUiState, year: Int, month: Int): LunarUiState {
    val maxDay = SimpleDate.daysInMonth(year, month)
    val targetDay = state.selectedDate.day.coerceAtMost(maxDay)
    val newSelected = clampDate(SimpleDate(year, month, targetDay))
    val detail = LunarCalendarEngine.getDayDetail(newSelected, state.today, state.isVietnamese)
    return state.copy(
      displayedYear = year,
      displayedMonth = month,
      selectedDate = newSelected,
      monthGrid = LunarCalendarEngine.buildMonthGrid(year, month, state.today, state.isVietnamese),
      selectedDayDetail = detail,
      moonScrubDate = newSelected,
      moonScrubDetail = detail,
      upcomingPhases = AstronomicalEngine.getUpcomingMoonPhases(newSelected, count = 6)
    )
  }

  private fun clampDate(date: SimpleDate): SimpleDate {
    val minDate = SimpleDate(1900, 1, 31)
    val maxDate = SimpleDate(2100, 12, 31)
    return when {
      date < minDate -> minDate
      date > maxDate -> maxDate
      else -> date
    }
  }
}
