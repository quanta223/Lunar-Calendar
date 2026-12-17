package com.example.lunar

import com.example.lunar.engine.AstronomicalEngine
import com.example.lunar.engine.LunarCalendarEngine
import com.example.lunar.model.MoonPhaseType
import com.example.lunar.model.SimpleDate
import com.example.lunar.model.ZodiacSign
import com.example.lunar.wallpaper.HolidayWallpaperMatcher
import com.example.lunar.wallpaper.WallpaperTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LunarCalendarEngineTest {

  @Test
  fun `verify known Lunar New Year dates`() {
    val cny2024 = LunarCalendarEngine.toLunar(SimpleDate(2024, 2, 10))
    assertEquals(2024, cny2024.year)
    assertEquals(1, cny2024.month)
    assertEquals(1, cny2024.day)
    assertFalse(cny2024.isLeapMonth)
    assertEquals(ZodiacSign.DRAGON, cny2024.zodiac)

    val cny2025 = LunarCalendarEngine.toLunar(SimpleDate(2025, 1, 29))
    assertEquals(2025, cny2025.year)
    assertEquals(1, cny2025.month)
    assertEquals(1, cny2025.day)
    assertEquals(ZodiacSign.SNAKE, cny2025.zodiac)

    val cny2026 = LunarCalendarEngine.toLunar(SimpleDate(2026, 2, 17))
    assertEquals(2026, cny2026.year)
    assertEquals(1, cny2026.month)
    assertEquals(1, cny2026.day)
    assertEquals(ZodiacSign.HORSE, cny2026.zodiac)

    val cny2027 = LunarCalendarEngine.toLunar(SimpleDate(2027, 2, 6))
    assertEquals(2027, cny2027.year)
    assertEquals(1, cny2027.month)
    assertEquals(1, cny2027.day)
    assertEquals(ZodiacSign.GOAT, cny2027.zodiac)
  }

  @Test
  fun `verify 2026 Mid-Autumn Festival and 2025 Leap 6th Month`() {
    // Mid-Autumn 2026 is Sept 25, 2026 (8th month, day 15)
    val midAutumn2026 = LunarCalendarEngine.toLunar(SimpleDate(2026, 9, 25))
    assertEquals(2026, midAutumn2026.year)
    assertEquals(8, midAutumn2026.month)
    assertEquals(15, midAutumn2026.day)
    assertFalse(midAutumn2026.isLeapMonth)

    // 2025 has a leap 6th month starting July 25, 2025
    val leap6Day1 = LunarCalendarEngine.toLunar(SimpleDate(2025, 7, 25))
    assertEquals(2025, leap6Day1.year)
    assertEquals(6, leap6Day1.month)
    assertEquals(1, leap6Day1.day)
    assertTrue(leap6Day1.isLeapMonth)
  }

  @Test
  fun `round trip solar to lunar to solar for 2025 and 2026`() {
    var cursor = SimpleDate(2025, 1, 1)
    val end = SimpleDate(2026, 12, 31)
    while (cursor <= end) {
      val lunar = LunarCalendarEngine.toLunar(cursor)
      val back = LunarCalendarEngine.toGregorian(
        lunarYear = lunar.year,
        lunarMonth = lunar.month,
        lunarDay = lunar.day,
        isLeapMonth = lunar.isLeapMonth
      )
      assertNotNull("Null round-trip for $cursor -> $lunar", back)
      assertEquals("Mismatch for $cursor -> $lunar", cursor, back)
      cursor = cursor.plusDays(1)
    }
  }

  @Test
  fun `round trip lunar new year and leap months across 1900 to 2100`() {
    for (year in 1900..2100) {
      val cnyGregorian = LunarCalendarEngine.toGregorian(year, 1, 1, false)
      assertNotNull("Null CNY for $year", cnyGregorian)
      val cnyLunar = LunarCalendarEngine.toLunar(cnyGregorian!!)
      assertEquals(year, cnyLunar.year)
      assertEquals(1, cnyLunar.month)
      assertEquals(1, cnyLunar.day)
      assertFalse(cnyLunar.isLeapMonth)

      val leapMonth = LunarCalendarEngine.leapMonthOfYear(year)
      if (leapMonth > 0) {
        val leapGregorian = LunarCalendarEngine.toGregorian(year, leapMonth, 15, true)
        assertNotNull("Null leap month date for $year leap $leapMonth", leapGregorian)
        val leapLunar = LunarCalendarEngine.toLunar(leapGregorian!!)
        assertEquals(year, leapLunar.year)
        assertEquals(leapMonth, leapLunar.month)
        assertEquals(15, leapLunar.day)
        assertTrue("Expected leap flag for $year/$leapMonth/15", leapLunar.isLeapMonth)
      }
    }
  }

  @Test
  fun `verify 2026 solar terms and moon phases`() {
    val terms2026 = AstronomicalEngine.getSolarTermsForYear(2026)
    assertEquals(24, terms2026.size)
    val vernal = terms2026.first { it.solarTerm.name == "Vernal Equinox" }
    assertEquals(SimpleDate(2026, 3, 20), vernal.date)

    val winterSolstice = terms2026.first { it.solarTerm.name == "Winter Solstice" }
    assertTrue(winterSolstice.date == SimpleDate(2026, 12, 21) || winterSolstice.date == SimpleDate(2026, 12, 22))

    // Lunar New Year day 1 is New Moon; Mid-Autumn day 15 is Full Moon
    val newMoonPhase = AstronomicalEngine.getMoonPhase(SimpleDate(2026, 2, 17))
    assertEquals(MoonPhaseType.NEW_MOON, newMoonPhase.phaseType)
    assertTrue("Expected low illumination on New Moon, got ${newMoonPhase.illuminationPercent}", newMoonPhase.illuminationPercent <= 4)

    val fullMoonPhase = AstronomicalEngine.getMoonPhase(SimpleDate(2026, 9, 25))
    assertTrue(
      "Expected Full/Waxing Gibbous near 100% on 8/15, got ${fullMoonPhase.phaseType} (${fullMoonPhase.illuminationPercent}%)",
      fullMoonPhase.illuminationPercent >= 94
    )
  }

  @Test
  fun `verify Vietnamese lunar localization and festivals`() {
    // 2023 is Quý Mão (Cat / Mèo in Vietnamese zodiac)
    val lunar2023 = LunarCalendarEngine.toLunar(SimpleDate(2023, 6, 1), isVietnamese = true)
    assertEquals("Quý Mão", lunar2023.yearGanZhi)
    assertEquals("Mèo", lunar2023.zodiacLocalized)

    // 2026-02-17 is Tết Nguyên Đán Bính Ngọ
    val tet2026 = LunarCalendarEngine.getDayDetail(SimpleDate(2026, 2, 17), isVietnamese = true)
    assertEquals("Bính Ngọ", tet2026.lunarDate.yearGanZhi)
    assertEquals("Mùng 1, Tháng Giêng", tet2026.lunarDate.fullDisplay)
    assertTrue(tet2026.festivals.any { it.name == "Tết Nguyên Đán" })

    // 2026 Giỗ Tổ Hùng Vương (10/3 ÂL)
    val hungKings = LunarCalendarEngine.toGregorian(2026, 3, 10, false)!!
    val hungKingsDetail = LunarCalendarEngine.getDayDetail(hungKings, isVietnamese = true)
    assertTrue(hungKingsDetail.festivals.any { it.name == "Giỗ Tổ Hùng Vương" })

    val viTerms = AstronomicalEngine.getSolarTermsForYear(2026, isVietnamese = true)
    assertEquals(24, viTerms.size)
    assertTrue(viTerms.any { it.solarTerm.name == "Đông Chí" })
  }

  @Test
  fun `verify holiday wallpaper matching`() {
    val tetMatch = HolidayWallpaperMatcher.matchForDate(SimpleDate(2026, 2, 17))
    assertEquals(WallpaperTheme.LUNAR_NEW_YEAR, tetMatch.theme)
    assertTrue(tetMatch.isHolidayMatch)

    val midAutumnMatch = HolidayWallpaperMatcher.matchForDate(SimpleDate(2026, 9, 25))
    assertEquals(WallpaperTheme.MID_AUTUMN, midAutumnMatch.theme)
    assertTrue(midAutumnMatch.isHolidayMatch)

    val hungKingsDate = LunarCalendarEngine.toGregorian(2026, 3, 10, false)!!
    val hungKingsMatch = HolidayWallpaperMatcher.matchForDate(hungKingsDate)
    assertEquals(WallpaperTheme.SPRING_BLOSSOM, hungKingsMatch.theme)

    val upcoming = HolidayWallpaperMatcher.findUpcomingHolidayMatches(SimpleDate(2026, 12, 16), limit = 5)
    assertEquals(5, upcoming.size)
    assertTrue(upcoming.all { it.isHolidayMatch })
  }
}
