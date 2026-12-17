package com.example.lunar.ui

import androidx.compose.runtime.Immutable
import com.example.lunar.model.MoonPhaseType
import com.example.lunar.model.ZodiacSign
import java.util.Locale

enum class AppLanguage(val shortLabel: String, val displayName: String) {
  AUTO("Auto", "Auto"),
  ENGLISH("EN", "English"),
  VIETNAMESE("VI", "Tiếng Việt");

  fun isVietnameseActive(): Boolean = when (this) {
    VIETNAMESE -> true
    ENGLISH -> false
    AUTO -> Locale.getDefault().language.equals("vi", ignoreCase = true)
  }
}

@Immutable
data class LocalizedStrings(
  val isVietnamese: Boolean,
  val appTitle: String,
  val tabCalendar: String,
  val tabMoon: String,
  val tabConverter: String,
  val tabWallpaper: String,
  val todayButton: String,
  val todayBadge: String,
  val weekdaysShort: List<String>,
  val weekdaysFull: List<String>,
  val monthsFull: List<String>,
  val monthsShort: List<String>,
  val jumpDialogTitle: String,
  val jumpDialogConfirm: String,
  val jumpDialogCancel: String,
  val previousMonthDesc: String,
  val nextMonthDesc: String,
  val chooseMonthYearDesc: String,
  val dailyAlmanacTitle: String,
  val auspiciousLabel: String,
  val avoidLabel: String,
  val luckyDirectionPrefix: String,
  val clashZodiacPrefix: String,
  val solarTermPrefix: String,
  val illuminatedFormat: String,
  val litShortFormat: String,
  val dayCountLabel: String,
  val synodicAgeLabel: String,
  val cycleDirectionLabel: String,
  val waxingText: String,
  val waningText: String,
  val distanceLabel: String,
  val lunationProgressLabel: String,
  val scrubCycleTitle: String,
  val resetLabel: String,
  val minus15Days: String,
  val plus15Days: String,
  val upcomingPhasesTitle: String,
  val upcomingPhasesSubtitle: String,
  val tomorrowLabel: String,
  val inDaysFormat: String,
  val openInCalendarShort: String,
  val viewOnCalendar: String,
  val converterTitle: String,
  val solarToLunar: String,
  val lunarToSolar: String,
  val yearLabel: String,
  val lunarYearLabel: String,
  val monthLabel: String,
  val dayLabel: String,
  val leapMonthTogglePrefix: String,
  val leapMonthNoteFormat: String,
  val annualDirectoryTitle: String,
  val festivalsFilter: String,
  val solarTermsFilter: String,
  val themeButtonDescFormat: String,
  val languageButtonDescFormat: String,
  val moonIllustrationDescFormat: String,
  // Wallpaper strings
  val wallpaperStudioTitle: String,
  val wallpaperPreviewBadge: String,
  val wallpaperSelectThemeTitle: String,
  val wallpaperPickPhotoLabel: String,
  val wallpaperVisibilityLabel: String,
  val wallpaperOverlayToggleTitle: String,
  val wallpaperOverlayToggleSubtitle: String,
  val wallpaperSetButton: String,
  val wallpaperResetButton: String,
  val wallpaperApplyingButton: String,
  val wallpaperAutoHolidayTitle: String,
  val wallpaperAutoHolidaySubtitle: String,
  val wallpaperTodayMatchPrefix: String,
  val wallpaperApplyTodayMatch: String,
  val wallpaperUpcomingScheduleTitle: String,
  val wallpaperUpcomingScheduleHint: String,
  val wallpaperAppliedSuccess: String,
  val wallpaperAppliedSuccessFormat: String,
  val wallpaperResetSuccess: String,
  val wallpaperActiveBadgeFormat: String,
  val wallpaperDefaultPlainBadge: String,
  val wallpaperPhotoImported: String,
  // Widget strings
  val widgetCardTitle: String,
  val widgetCardSubtitle: String,
  val widgetAddToHomeButton: String,
  val widgetPinPromptOpened: String,
  val widgetManualAddHint: String,
  val widgetRefreshDesc: String,
) {
  fun moonPhaseDisplayName(type: MoonPhaseType): String = if (!isVietnamese) {
    type.displayName
  } else {
    when (type) {
      MoonPhaseType.NEW_MOON -> "Trăng Non"
      MoonPhaseType.WAXING_CRESCENT -> "Trăng Lưỡi Liềm Đầu Tháng"
      MoonPhaseType.FIRST_QUARTER -> "Bán Nguyệt Đầu Tháng"
      MoonPhaseType.WAXING_GIBBOUS -> "Trăng Khuyết Đầu Tháng"
      MoonPhaseType.FULL_MOON -> "Trăng Tròn"
      MoonPhaseType.WANING_GIBBOUS -> "Trăng Khuyết Cuối Tháng"
      MoonPhaseType.LAST_QUARTER -> "Bán Nguyệt Cuối Tháng"
      MoonPhaseType.WANING_CRESCENT -> "Trăng Lưỡi Liềm Cuối Tháng"
    }
  }

  fun zodiacDisplayName(sign: ZodiacSign): String = if (!isVietnamese) {
    sign.englishName
  } else {
    when (sign) {
      ZodiacSign.RAT -> "Chuột"
      ZodiacSign.OX -> "Trâu"
      ZodiacSign.TIGER -> "Hổ"
      ZodiacSign.RABBIT -> "Mèo"
      ZodiacSign.DRAGON -> "Rồng"
      ZodiacSign.SNAKE -> "Rắn"
      ZodiacSign.HORSE -> "Ngựa"
      ZodiacSign.GOAT -> "Dê"
      ZodiacSign.MONKEY -> "Khỉ"
      ZodiacSign.ROOSTER -> "Gà"
      ZodiacSign.DOG -> "Chó"
      ZodiacSign.PIG -> "Lợn"
    }
  }

  fun formatGregorianDisplay(year: Int, month: Int, day: Int): String = if (!isVietnamese) {
    "${monthsFull[month - 1]} $day, $year"
  } else {
    "$day Tháng $month, $year"
  }

  fun formatGregorianShort(year: Int, month: Int, day: Int): String = if (!isVietnamese) {
    "${monthsShort[month - 1]} $day, $year"
  } else {
    "%02d/%02d/%04d".format(day, month, year)
  }

  fun formatWeekdayAndDate(dayOfWeekIndex: Int, year: Int, month: Int, day: Int): String {
    val wd = weekdaysFull[dayOfWeekIndex]
    return "$wd, ${formatGregorianShort(year, month, day)}"
  }

  fun formatWeekdayFullAndDisplay(dayOfWeekIndex: Int, year: Int, month: Int, day: Int): String {
    val wd = weekdaysFull[dayOfWeekIndex]
    return "$wd, ${formatGregorianDisplay(year, month, day)}"
  }
}

object LunarStringsProvider {
  private val English = LocalizedStrings(
    isVietnamese = false,
    appTitle = "Lunar Calendar",
    tabCalendar = "Calendar",
    tabMoon = "Moon & Sky",
    tabConverter = "Converter",
    tabWallpaper = "Wallpaper",
    todayButton = "Today",
    todayBadge = "TODAY",
    weekdaysShort = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
    weekdaysFull = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"),
    monthsFull = listOf(
      "January", "February", "March", "April", "May", "June",
      "July", "August", "September", "October", "November", "December"
    ),
    monthsShort = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
    jumpDialogTitle = "Jump to Month & Year",
    jumpDialogConfirm = "View Month",
    jumpDialogCancel = "Cancel",
    previousMonthDesc = "Previous month",
    nextMonthDesc = "Next month",
    chooseMonthYearDesc = "Choose month and year",
    dailyAlmanacTitle = "Daily Almanac",
    auspiciousLabel = "Auspicious · 宜",
    avoidLabel = "Avoid · 忌",
    luckyDirectionPrefix = "Lucky Dir",
    clashZodiacPrefix = "Clash",
    solarTermPrefix = "Solar Term",
    illuminatedFormat = "%d%% Illuminated",
    litShortFormat = "%d%% lit",
    dayCountLabel = "Day %d",
    synodicAgeLabel = "Synodic Age",
    cycleDirectionLabel = "Cycle Direction",
    waxingText = "Waxing (Growing)",
    waningText = "Waning (Receding)",
    distanceLabel = "Distance",
    lunationProgressLabel = "Lunation Progress",
    scrubCycleTitle = "Scrub Lunar Cycle (±15 days)",
    resetLabel = "Reset",
    minus15Days = "-15 days",
    plus15Days = "+15 days",
    upcomingPhasesTitle = "Upcoming Major Phases",
    upcomingPhasesSubtitle = "Tap any lunar phase to inspect that day on the calendar.",
    tomorrowLabel = "Tomorrow",
    inDaysFormat = "In %dd",
    openInCalendarShort = "Open %s in Calendar",
    viewOnCalendar = "View on Calendar",
    converterTitle = "Date Converter",
    solarToLunar = "Solar → Lunar",
    lunarToSolar = "Lunar → Solar",
    yearLabel = "Year",
    lunarYearLabel = "Lunar Year",
    monthLabel = "Month",
    dayLabel = "Day",
    leapMonthTogglePrefix = "Leap Month",
    leapMonthNoteFormat = "Note: Lunar %d has a leap month after Month %d.",
    annualDirectoryTitle = "Annual Almanac",
    festivalsFilter = "Festivals",
    solarTermsFilter = "24 Solar Terms",
    themeButtonDescFormat = "Theme: %s",
    languageButtonDescFormat = "Language: %s",
    moonIllustrationDescFormat = "Moon phase illustration: %s",
    wallpaperStudioTitle = "App Wallpaper",
    wallpaperPreviewBadge = "App Preview",
    wallpaperSelectThemeTitle = "Choose App Wallpaper",
    wallpaperPickPhotoLabel = "Pick Photo",
    wallpaperVisibilityLabel = "Backdrop Intensity",
    wallpaperOverlayToggleTitle = "Show Moon & Lunar Badge",
    wallpaperOverlayToggleSubtitle = "Display today's moon phase over your app wallpaper",
    wallpaperSetButton = "Set App Wallpaper",
    wallpaperResetButton = "Clear Wallpaper",
    wallpaperApplyingButton = "Applying...",
    wallpaperAutoHolidayTitle = "Auto-Change on Holidays",
    wallpaperAutoHolidaySubtitle = "Automatically switch app wallpaper on Lunar festivals, solar terms & full moons",
    wallpaperTodayMatchPrefix = "Today's Match",
    wallpaperApplyTodayMatch = "Apply Today's Match",
    wallpaperUpcomingScheduleTitle = "Upcoming Holiday Wallpapers",
    wallpaperUpcomingScheduleHint = "Tap any holiday below to preview its automatic app wallpaper.",
    wallpaperAppliedSuccess = "App wallpaper updated!",
    wallpaperAppliedSuccessFormat = "Active app wallpaper: \"%s\".",
    wallpaperResetSuccess = "Reset to clean theme background.",
    wallpaperActiveBadgeFormat = "Active in App: %s",
    wallpaperDefaultPlainBadge = "Default Clean Background",
    wallpaperPhotoImported = "Photo loaded — tap Set App Wallpaper to apply.",
    widgetCardTitle = "Home Screen Widget",
    widgetCardSubtitle = "Pin today's lunar date, Can-Chi, and live moon phase directly to your home screen.",
    widgetAddToHomeButton = "Add Widget to Home Screen",
    widgetPinPromptOpened = "Widget pin dialog opened — confirm on your home screen to place it.",
    widgetManualAddHint = "Long-press an empty space on your home screen, open Widgets, and select Lunar Calendar.",
    widgetRefreshDesc = "Refresh widget",
  )

  private val Vietnamese = LocalizedStrings(
    isVietnamese = true,
    appTitle = "Lịch Âm",
    tabCalendar = "Lịch",
    tabMoon = "Mặt Trăng",
    tabConverter = "Đổi Ngày",
    tabWallpaper = "Hình Nền",
    todayButton = "Hôm nay",
    todayBadge = "HÔM NAY",
    weekdaysShort = listOf("CN", "T2", "T3", "T4", "T5", "T6", "T7"),
    weekdaysFull = listOf("Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy"),
    monthsFull = listOf(
      "Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
      "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"
    ),
    monthsShort = listOf("Th1", "Th2", "Th3", "Th4", "Th5", "Th6", "Th7", "Th8", "Th9", "Th10", "Th11", "Th12"),
    jumpDialogTitle = "Chọn Tháng & Năm",
    jumpDialogConfirm = "Xem Tháng",
    jumpDialogCancel = "Đóng",
    previousMonthDesc = "Tháng trước",
    nextMonthDesc = "Tháng sau",
    chooseMonthYearDesc = "Chọn tháng và năm",
    dailyAlmanacTitle = "Thông Tin Ngày",
    auspiciousLabel = "Nên làm",
    avoidLabel = "Kiêng kỵ",
    luckyDirectionPrefix = "Xuất hành",
    clashZodiacPrefix = "Tuổi xung",
    solarTermPrefix = "Tiết khí",
    illuminatedFormat = "Sáng %d%%",
    litShortFormat = "Sáng %d%%",
    dayCountLabel = "Ngày %d",
    synodicAgeLabel = "Tuổi Trăng",
    cycleDirectionLabel = "Chu Kỳ",
    waxingText = "Trăng tròn dần",
    waningText = "Trăng khuyết dần",
    distanceLabel = "Khoảng Cách",
    lunationProgressLabel = "Tiến Trình Chu Kỳ",
    scrubCycleTitle = "Kéo Xem Chu Kỳ Trăng (±15 ngày)",
    resetLabel = "Đặt lại",
    minus15Days = "-15 ngày",
    plus15Days = "+15 ngày",
    upcomingPhasesTitle = "Các Pha Trăng Sắp Tới",
    upcomingPhasesSubtitle = "Chạm vào một pha trăng để xem chi tiết ngày đó trên lịch.",
    tomorrowLabel = "Ngày mai",
    inDaysFormat = "Còn %d ngày",
    openInCalendarShort = "Xem %s trên Lịch",
    viewOnCalendar = "Xem trên Lịch",
    converterTitle = "Chuyển Đổi Ngày",
    solarToLunar = "Dương → Âm",
    lunarToSolar = "Âm → Dương",
    yearLabel = "Năm",
    lunarYearLabel = "Năm Âm",
    monthLabel = "Tháng",
    dayLabel = "Ngày",
    leapMonthTogglePrefix = "Tháng Nhuận",
    leapMonthNoteFormat = "Lưu ý: Năm %d có tháng %d nhuận.",
    annualDirectoryTitle = "Sự Kiện Trong Năm",
    festivalsFilter = "Ngày Lễ",
    solarTermsFilter = "24 Tiết Khí",
    themeButtonDescFormat = "Giao diện: %s",
    languageButtonDescFormat = "Ngôn ngữ: %s",
    moonIllustrationDescFormat = "Minh họa pha trăng: %s",
    wallpaperStudioTitle = "Hình Nền Ứng Dụng",
    wallpaperPreviewBadge = "Xem Trước",
    wallpaperSelectThemeTitle = "Chọn Hình Nền",
    wallpaperPickPhotoLabel = "Chọn Ảnh",
    wallpaperVisibilityLabel = "Độ Rõ Hình Nền",
    wallpaperOverlayToggleTitle = "Hiện Pha Trăng & Ngày Âm",
    wallpaperOverlayToggleSubtitle = "Hiển thị biểu tượng mặt trăng trên hình nền ứng dụng",
    wallpaperSetButton = "Đặt Hình Nền Ứng Dụng",
    wallpaperResetButton = "Xóa Hình Nền",
    wallpaperApplyingButton = "Đang áp dụng...",
    wallpaperAutoHolidayTitle = "Tự Động Đổi Theo Ngày Lễ",
    wallpaperAutoHolidaySubtitle = "Tự đổi hình nền ứng dụng vào dịp Tết, Trung Thu, Rằm và Tiết Khí",
    wallpaperTodayMatchPrefix = "Phù hợp hôm nay",
    wallpaperApplyTodayMatch = "Áp Dụng Theo Hôm Nay",
    wallpaperUpcomingScheduleTitle = "Lịch Đổi Hình Nền Sắp Tới",
    wallpaperUpcomingScheduleHint = "Chạm vào ngày lễ bất kỳ để xem trước hình nền tự động.",
    wallpaperAppliedSuccess = "Đã đổi hình nền ứng dụng!",
    wallpaperAppliedSuccessFormat = "Đang dùng hình nền \"%s\" cho ứng dụng.",
    wallpaperResetSuccess = "Đã đặt lại nền mặc định.",
    wallpaperActiveBadgeFormat = "Đang dùng: %s",
    wallpaperDefaultPlainBadge = "Nền Mặc Định",
    wallpaperPhotoImported = "Đã tải ảnh — chạm Đặt Hình Nền Ứng Dụng để áp dụng.",
    widgetCardTitle = "Tiện Ích Màn Hình Chính",
    widgetCardSubtitle = "Ghim ngày âm lịch, Can Chi và pha trăng hôm nay ngay trên màn hình chính.",
    widgetAddToHomeButton = "Thêm Tiện Ích Ra Màn Hình",
    widgetPinPromptOpened = "Đã mở hộp thoại ghim tiện ích — hãy xác nhận trên màn hình chính.",
    widgetManualAddHint = "Nhấn giữ khoảng trống trên màn hình chính, chọn Tiện ích (Widgets) rồi chọn Lịch Âm.",
    widgetRefreshDesc = "Làm mới tiện ích",
  )

  fun get(isVietnamese: Boolean): LocalizedStrings = if (isVietnamese) Vietnamese else English
}
