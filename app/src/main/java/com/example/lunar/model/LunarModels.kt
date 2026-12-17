package com.example.lunar.model

import androidx.compose.runtime.Immutable

@Immutable
data class LunarDate(
  val year: Int,
  val month: Int,          // 1..12
  val day: Int,            // 1..30
  val isLeapMonth: Boolean,
  val yearGanZhi: String,
  val yearGanZhiSecondary: String, // Hanzi in EN, or Year label in VI
  val monthGanZhi: String,
  val dayGanZhi: String,
  val zodiac: ZodiacSign,
  val zodiacLocalized: String,
  val element: String,
  val monthNameLocalized: String,
  val monthShortLabel: String,
  val dayNameLocalized: String,
  val dayShortLabel: String,
  val fullDisplay: String,
  val subtitleDisplay: String,
) {
  val shortCellLabel: String
    get() = if (day == 1) monthShortLabel else dayShortLabel
}

enum class ZodiacSign(
  val englishName: String,
  val hanzi: String,
  val vietnameseName: String,
  val branchIndex: Int,
) {
  RAT("Rat", "鼠", "Chuột", 0),
  OX("Ox", "牛", "Trâu", 1),
  TIGER("Tiger", "虎", "Hổ", 2),
  RABBIT("Rabbit", "兔", "Mèo", 3),
  DRAGON("Dragon", "龍", "Rồng", 4),
  SNAKE("Snake", "蛇", "Rắn", 5),
  HORSE("Horse", "馬", "Ngựa", 6),
  GOAT("Goat", "羊", "Dê", 7),
  MONKEY("Monkey", "猴", "Khỉ", 8),
  ROOSTER("Rooster", "雞", "Gà", 9),
  DOG("Dog", "狗", "Chó", 10),
  PIG("Pig", "豬", "Lợn", 11);

  companion object {
    fun fromLunarYear(lunarYear: Int): ZodiacSign {
      val idx = ((lunarYear - 1900) % 12 + 12) % 12
      return entries[idx]
    }
  }
}

enum class MoonPhaseType(
  val displayName: String,
  val shortName: String,
) {
  NEW_MOON("New Moon", "New"),
  WAXING_CRESCENT("Waxing Crescent", "Wax Cres"),
  FIRST_QUARTER("First Quarter", "1st Qtr"),
  WAXING_GIBBOUS("Waxing Gibbous", "Wax Gib"),
  FULL_MOON("Full Moon", "Full"),
  WANING_GIBBOUS("Waning Gibbous", "Wan Gib"),
  LAST_QUARTER("Last Quarter", "Last Qtr"),
  WANING_CRESCENT("Waning Crescent", "Wan Cres"),
}

@Immutable
data class MoonPhaseInfo(
  val ageDays: Double,
  val cycleFraction: Double,
  val illuminationPercent: Int,
  val illuminationFraction: Double,
  val phaseType: MoonPhaseType,
  val isWaxing: Boolean,
  val distanceKm: Int,
)

@Immutable
data class MoonPhaseEvent(
  val phaseType: MoonPhaseType,
  val date: SimpleDate,
  val timeFormatted: String,
  val daysAway: Int,
)

@Immutable
data class SolarTerm(
  val index: Int,
  val name: String,
  val badge: String,       // Hanzi in EN, short Vietnamese name in VI
  val season: String,
  val solarLongitudeDeg: Int,
  val description: String,
)

@Immutable
data class SolarTermOccurrence(
  val solarTerm: SolarTerm,
  val date: SimpleDate,
)

@Immutable
data class LunarFestival(
  val name: String,
  val badge: String,       // Hanzi in EN, compact VI tag in VI
  val cellTag: String,     // Compact label for calendar grid cell
  val description: String,
  val isMajor: Boolean,
)

@Immutable
data class FestivalOccurrence(
  val festival: LunarFestival,
  val gregorianDate: SimpleDate,
  val lunarDate: LunarDate,
)

@Immutable
data class AlmanacInfo(
  val dayOfficer: String,
  val dayOfficerBadge: String,
  val officerMeaning: String,
  val auspicious: List<String>,
  val avoid: List<String>,
  val luckyDirection: String,
  val clashZodiac: String,
  val isAuspiciousDay: Boolean,
)

@Immutable
data class DayDetail(
  val gregorianDate: SimpleDate,
  val lunarDate: LunarDate,
  val moonPhase: MoonPhaseInfo,
  val solarTerm: SolarTerm?,
  val festivals: List<LunarFestival>,
  val almanac: AlmanacInfo,
  val isToday: Boolean,
)

@Immutable
data class CalendarGridCell(
  val date: SimpleDate,
  val lunarDate: LunarDate,
  val moonPhase: MoonPhaseInfo,
  val solarTerm: SolarTerm?,
  val primaryFestival: LunarFestival?,
  val isCurrentMonth: Boolean,
  val isToday: Boolean,
  val isAuspicious: Boolean,
)
