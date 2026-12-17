package com.example.lunar.wallpaper

import com.example.lunar.engine.AstronomicalEngine
import com.example.lunar.engine.LunarCalendarEngine
import com.example.lunar.model.MoonPhaseType
import com.example.lunar.model.SimpleDate

/**
 * Matches any Gregorian date to a curated holiday/celestial WallpaperTheme based on
 * active Lunar Festivals, Solar Terms, and Full Moon phases.
 */
object HolidayWallpaperMatcher {

  fun matchForDate(date: SimpleDate): HolidayWallpaperMatch {
    val lunar = LunarCalendarEngine.toLunar(date, isVietnamese = false)
    val solarTerm = AstronomicalEngine.getSolarTermOnDate(date, isVietnamese = false)
    val moon = AstronomicalEngine.getMoonPhase(date)

    // 1. Lunar New Year / Tết festive window (12/23 Ông Táo, New Year's Eve, 1/1 - 1/5, 1/15 Lantern)
    if (!lunar.isLeapMonth) {
      val nextDayLunar = LunarCalendarEngine.toLunar(date.plusDays(1))
      val isNewYearsEve = lunar.month == 12 && nextDayLunar.month == 1 && nextDayLunar.day == 1 && !nextDayLunar.isLeapMonth
      when {
        lunar.month == 1 && lunar.day in 1..5 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.LUNAR_NEW_YEAR,
          isHolidayMatch = true,
          reasonEn = "Lunar New Year celebration (Day ${lunar.day})",
          reasonVi = "Không khí Tết Nguyên Đán (Mùng ${lunar.day})",
          date = date
        )
        isNewYearsEve -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.LUNAR_NEW_YEAR,
          isHolidayMatch = true,
          reasonEn = "Lunar New Year's Eve",
          reasonVi = "Đêm Giao Thừa đón năm mới",
          date = date
        )
        lunar.month == 12 && lunar.day == 23 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.LUNAR_NEW_YEAR,
          isHolidayMatch = true,
          reasonEn = "Kitchen God Day / Little New Year",
          reasonVi = "Lễ Ông Công Ông Táo (23 tháng Chạp)",
          date = date
        )
        lunar.month == 1 && lunar.day == 15 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.LUNAR_NEW_YEAR,
          isHolidayMatch = true,
          reasonEn = "Lantern Festival (1st Full Moon)",
          reasonVi = "Tết Nguyên Tiêu (Rằm Tháng Giêng)",
          date = date
        )

        // 2. Mid-Autumn / Full Moon festivals
        lunar.month == 8 && lunar.day in 14..16 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.MID_AUTUMN,
          isHolidayMatch = true,
          reasonEn = "Mid-Autumn Harvest Moon",
          reasonVi = "Tết Trung Thu (Trăng Rằm Tháng Tám)",
          date = date
        )
        lunar.month == 7 && lunar.day == 15 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.MID_AUTUMN,
          isHolidayMatch = true,
          reasonEn = "Vu Lan / Spirit Lantern Festival",
          reasonVi = "Lễ Vu Lan (Rằm Tháng Bảy)",
          date = date
        )

        // 3. Spring Festivals (3/3 Hàn Thực, 3/10 Hùng Kings, 4/15 Phật Đản)
        lunar.month == 3 && lunar.day == 10 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.SPRING_BLOSSOM,
          isHolidayMatch = true,
          reasonEn = "Hung Kings' Commemoration Day",
          reasonVi = "Giỗ Tổ Hùng Vương (10/3 Âm lịch)",
          date = date
        )
        lunar.month == 3 && lunar.day == 3 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.SPRING_BLOSSOM,
          isHolidayMatch = true,
          reasonEn = "Cold Food Festival",
          reasonVi = "Tết Hàn Thực (3/3 Âm lịch)",
          date = date
        )
        lunar.month == 4 && lunar.day == 15 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.SPRING_BLOSSOM,
          isHolidayMatch = true,
          reasonEn = "Vesak / Buddha's Birthday",
          reasonVi = "Lễ Phật Đản (15/4 Âm lịch)",
          date = date
        )

        // 4. Summer Festivals (5/5 Đoan Ngọ, 7/7 Thất Tịch)
        lunar.month == 5 && lunar.day == 5 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.SUMMER_SOLSTICE,
          isHolidayMatch = true,
          reasonEn = "Dragon Boat Festival",
          reasonVi = "Tết Đoan Ngọ (5/5 Âm lịch)",
          date = date
        )
        lunar.month == 7 && lunar.day == 7 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.SUMMER_SOLSTICE,
          isHolidayMatch = true,
          reasonEn = "Qixi Star Festival",
          reasonVi = "Lễ Thất Tịch (7/7 Âm lịch)",
          date = date
        )

        // 5. Autumn/Winter Festivals (9/9, 10/15, 12/8)
        lunar.month == 9 && lunar.day == 9 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.WINTER_SOLSTICE,
          isHolidayMatch = true,
          reasonEn = "Double Ninth Festival",
          reasonVi = "Tết Trùng Cửu (9/9 Âm lịch)",
          date = date
        )
        lunar.month == 10 && lunar.day == 15 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.WINTER_SOLSTICE,
          isHolidayMatch = true,
          reasonEn = "Lower Yuan Harvest Thanksgiving",
          reasonVi = "Tết Hạ Nguyên (15/10 Âm lịch)",
          date = date
        )
        lunar.month == 12 && lunar.day == 8 -> return HolidayWallpaperMatch(
          theme = WallpaperTheme.WINTER_SOLSTICE,
          isHolidayMatch = true,
          reasonEn = "Laba Winter Festival",
          reasonVi = "Lễ Lạp Bát (8/12 Âm lịch)",
          date = date
        )
      }
    }

    // 6. Solar Term Seasonal Highlights
    when (solarTerm?.index) {
      2, 5, 6 -> return HolidayWallpaperMatch(
        theme = WallpaperTheme.SPRING_BLOSSOM,
        isHolidayMatch = true,
        reasonEn = "Solar Term: ${solarTerm.name}",
        reasonVi = "Tiết Khí: ${AstronomicalEngine.getSolarTermOnDate(date, true)?.name ?: solarTerm.name}",
        date = date
      )
      11 -> return HolidayWallpaperMatch(
        theme = WallpaperTheme.SUMMER_SOLSTICE,
        isHolidayMatch = true,
        reasonEn = "Summer Solstice",
        reasonVi = "Tiết Hạ Chí",
        date = date
      )
      17 -> return HolidayWallpaperMatch(
        theme = WallpaperTheme.MID_AUTUMN,
        isHolidayMatch = true,
        reasonEn = "Autumnal Equinox",
        reasonVi = "Tiết Thu Phân",
        date = date
      )
      23 -> return HolidayWallpaperMatch(
        theme = WallpaperTheme.WINTER_SOLSTICE,
        isHolidayMatch = true,
        reasonEn = "Winter Solstice",
        reasonVi = "Tiết Đông Chí",
        date = date
      )
    }

    // 7. Monthly Full Moon (Day 15 or astronomical Full Moon)
    if (lunar.day == 15 || moon.phaseType == MoonPhaseType.FULL_MOON) {
      return HolidayWallpaperMatch(
        theme = WallpaperTheme.MID_AUTUMN,
        isHolidayMatch = true,
        reasonEn = "Monthly Full Moon",
        reasonVi = "Ngày Trăng Tròn (Rằm)",
        date = date
      )
    }

    // Default everyday observatory theme
    return HolidayWallpaperMatch(
      theme = WallpaperTheme.OBSERVATORY,
      isHolidayMatch = false,
      reasonEn = "Daily Celestial Observatory",
      reasonVi = "Đài Thiên Văn Hằng Ngày",
      date = date
    )
  }

  /**
   * Finds the next [limit] upcoming holiday wallpaper transitions starting from [fromDate].
   */
  fun findUpcomingHolidayMatches(fromDate: SimpleDate, limit: Int = 5): List<HolidayWallpaperMatch> {
    val results = mutableListOf<HolidayWallpaperMatch>()
    var cursor = fromDate
    var lastAddedReason = ""
    repeat(370) {
      val match = matchForDate(cursor)
      if (match.isHolidayMatch && match.reasonEn != lastAddedReason) {
        // Group consecutive days of the same multi-day festival (e.g. Tet 1/1-1/5)
        val isContinuation = results.lastOrNull()?.let { prev ->
          prev.theme == match.theme && prev.date.daysUntil(match.date) <= 5L
        } ?: false
        if (!isContinuation) {
          results.add(match)
          lastAddedReason = match.reasonEn
          if (results.size >= limit) return results
        }
      }
      cursor = cursor.plusDays(1)
    }
    return results
  }
}
