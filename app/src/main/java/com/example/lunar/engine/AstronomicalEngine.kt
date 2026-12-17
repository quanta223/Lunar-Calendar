package com.example.lunar.engine

import com.example.lunar.model.MoonPhaseEvent
import com.example.lunar.model.MoonPhaseInfo
import com.example.lunar.model.MoonPhaseType
import com.example.lunar.model.SimpleDate
import com.example.lunar.model.SolarTerm
import com.example.lunar.model.SolarTermOccurrence
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure-Kotlin astronomical engine implementing Jean Meeus's Astronomical Algorithms
 * for Julian Day, Solar Apparent Longitude (24 Solar Terms), Moon Phase Illumination,
 * Synodic Age, and Primary Lunar Phase Events (New, First Quarter, Full, Last Quarter).
 */
object AstronomicalEngine {

  const val SYNODIC_MONTH = 29.530588861

  private const val DEG_TO_RAD = PI / 180.0

  private val SOLAR_TERMS_EN = listOf(
    SolarTerm(0, "Minor Cold", "小寒", "Winter", 285, "Deep winter cold settles across the northern hemisphere."),
    SolarTerm(1, "Major Cold", "大寒", "Winter", 300, "The coldest peak of winter before spring begins to stir."),
    SolarTerm(2, "Start of Spring", "立春", "Spring", 315, "First stirring of spring warmth and renewal of nature."),
    SolarTerm(3, "Rain Water", "雨水", "Spring", 330, "Snow melts into gentle rain nourishing early sprouts."),
    SolarTerm(4, "Awakening of Insects", "驚蟄", "Spring", 345, "Spring thunder awakens hibernating life."),
    SolarTerm(5, "Vernal Equinox", "春分", "Spring", 0, "Day and night stand in equal balance."),
    SolarTerm(6, "Clear and Bright", "清明", "Spring", 15, "Skies clear, blossoms open, and ancestors are honored."),
    SolarTerm(7, "Grain Rain", "穀雨", "Spring", 30, "Warm rains nourish newly planted grains and tea leaves."),
    SolarTerm(8, "Start of Summer", "立夏", "Summer", 45, "Early summer arrives with flourishing greenery."),
    SolarTerm(9, "Grain Buds", "小滿", "Summer", 60, "Summer crops begin to plump and fill with grain."),
    SolarTerm(10, "Grain in Ear", "芒種", "Summer", 75, "Busy season of harvesting wheat and planting rice."),
    SolarTerm(11, "Summer Solstice", "夏至", "Summer", 90, "Longest day of the year as sunlight reaches its zenith."),
    SolarTerm(12, "Minor Heat", "小暑", "Summer", 105, "Summer warmth deepens into mid-season heat."),
    SolarTerm(13, "Major Heat", "大暑", "Summer", 120, "Height of summer sun and humid warmth."),
    SolarTerm(14, "Start of Autumn", "立秋", "Autumn", 135, "First crisp whispers of autumn arrive in the evening air."),
    SolarTerm(15, "End of Heat", "處暑", "Autumn", 150, "Summer heat recedes and skies turn clear."),
    SolarTerm(16, "White Dew", "白露", "Autumn", 165, "Cool nights condense silver dew upon morning leaves."),
    SolarTerm(17, "Autumnal Equinox", "秋分", "Autumn", 180, "Day and night balance again beneath harvest skies."),
    SolarTerm(18, "Cold Dew", "寒露", "Autumn", 195, "Dew chills as autumn deepens toward frost."),
    SolarTerm(19, "Frost's Descent", "霜降", "Autumn", 210, "First frost silvers the fields before winter."),
    SolarTerm(20, "Start of Winter", "立冬", "Winter", 225, "Harvests are stored and winter stillness begins."),
    SolarTerm(21, "Minor Snow", "小雪", "Winter", 240, "First light snowfalls dust the northern hills."),
    SolarTerm(22, "Major Snow", "大雪", "Winter", 255, "Snow deepens and winter nights grow long."),
    SolarTerm(23, "Winter Solstice", "冬至", "Winter", 270, "Longest night of the year, celebrating the return of light.")
  )

  private val SOLAR_TERMS_VI = listOf(
    SolarTerm(0, "Tiểu Hàn", "Tiểu Hàn", "Mùa Đông", 285, "Thời tiết bước vào giai đoạn rét nhẹ đầu đông."),
    SolarTerm(1, "Đại Hàn", "Đại Hàn", "Mùa Đông", 300, "Đỉnh điểm giá rét cuối đông trước khi lập xuân."),
    SolarTerm(2, "Lập Xuân", "Lập Xuân", "Mùa Xuân", 315, "Khởi đầu mùa xuân mới, vạn vật đâm chồi nảy lộc."),
    SolarTerm(3, "Vũ Thủy", "Vũ Thủy", "Mùa Xuân", 330, "Mưa xuân ẩm ấm tưới mát cây cối sinh trưởng."),
    SolarTerm(4, "Kinh Trập", "Kinh Trập", "Mùa Xuân", 345, "Sấm xuân vang lên đánh thức muôn loài sau mùa đông."),
    SolarTerm(5, "Xuân Phân", "Xuân Phân", "Mùa Xuân", 0, "Ngày và đêm dài bằng nhau giữa tiết xuân."),
    SolarTerm(6, "Thanh Minh", "Thanh Minh", "Mùa Xuân", 15, "Trời quang mây tạnh, dịp tảo mộ tri ân tổ tiên."),
    SolarTerm(7, "Cốc Vũ", "Cốc Vũ", "Mùa Xuân", 30, "Mưa rào mùa xuân giúp lúa và hoa màu phát triển."),
    SolarTerm(8, "Lập Hạ", "Lập Hạ", "Mùa Hè", 45, "Khởi đầu mùa hạ với ánh nắng chan hòa và cây xanh tốt."),
    SolarTerm(9, "Tiểu Mãn", "Tiểu Mãn", "Mùa Hè", 60, "Hạt lúa bắt đầu căng mẩy vào kỳ đầu hạ."),
    SolarTerm(10, "Mang Chủng", "Mang Chủng", "Mùa Hè", 75, "Mùa thu hoạch lúa chiêm và gieo cấy vụ mùa."),
    SolarTerm(11, "Hạ Chí", "Hạ Chí", "Mùa Hè", 90, "Ngày dài nhất trong năm khi mặt trời lên cao nhất."),
    SolarTerm(12, "Tiểu Thử", "Tiểu Thử", "Mùa Hè", 105, "Nắng nóng mùa hè bắt đầu tăng dần."),
    SolarTerm(13, "Đại Thử", "Đại Thử", "Mùa Hè", 120, "Thời điểm nắng nóng cao độ nhất trong năm."),
    SolarTerm(14, "Lập Thu", "Lập Thu", "Mùa Thu", 135, "Khởi đầu mùa thu, gió heo may se mát về đêm."),
    SolarTerm(15, "Xử Thử", "Xử Thử", "Mùa Thu", 150, "Cái nóng mùa hè dần lắng xuống, bầu trời trong xanh."),
    SolarTerm(16, "Bạch Lộ", "Bạch Lộ", "Mùa Thu", 165, "Sương mai đọng trắng trên lá cây vào buổi sớm."),
    SolarTerm(17, "Thu Phân", "Thu Phân", "Mùa Thu", 180, "Ngày và đêm cân bằng trở lại giữa tiết thu."),
    SolarTerm(18, "Hàn Lộ", "Hàn Lộ", "Mùa Thu", 195, "Hơi sương trở lạnh báo hiệu thu đã đi qua nửa chặng."),
    SolarTerm(19, "Sương Giáng", "Sương Giáng", "Mùa Thu", 210, "Sương muối xuất hiện trước khi chuyển sang mùa đông."),
    SolarTerm(20, "Lập Đông", "Lập Đông", "Mùa Đông", 225, "Khởi đầu mùa đông, thời tiết chuyển lạnh rõ rệt."),
    SolarTerm(21, "Tiểu Tuyết", "Tiểu Tuyết", "Mùa Đông", 240, "Khí lạnh tăng cường ở các vùng núi cao phương Bắc."),
    SolarTerm(22, "Đại Tuyết", "Đại Tuyết", "Mùa Đông", 255, "Mùa đông đi vào độ sâu, đêm dài ngày ngắn."),
    SolarTerm(23, "Đông Chí", "Đông Chí", "Mùa Đông", 270, "Đêm dài nhất trong năm, đánh dấu sự trở lại của ánh dương.")
  )

  fun toJulianDay(year: Int, month: Int, day: Int, hourUtc: Double = 12.0): Double {
    var y = year
    var m = month
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = y / 100
    val b = 2 - a + (a / 4)
    val dayFraction = day + hourUtc / 24.0
    return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + dayFraction + b - 1524.5
  }

  /**
   * Calculates Moon Phase metrics for a given Gregorian date (evaluated at local noon).
   */
  fun getMoonPhase(date: SimpleDate): MoonPhaseInfo {
    val jdNoon = toJulianDay(date.year, date.month, date.day, 5.0) // ~12:00 UTC+7

    val kApprox = (jdNoon - 2451550.09766) / SYNODIC_MONTH
    val kFloor = floor(kApprox).toInt()

    var prevNewMoon = truePhaseJd(kFloor.toDouble())
    if (prevNewMoon > jdNoon) {
      prevNewMoon = truePhaseJd((kFloor - 1).toDouble())
    }
    var nextNewMoon = truePhaseJd((kFloor + 1).toDouble())
    if (nextNewMoon <= prevNewMoon + 1.0) {
      nextNewMoon = truePhaseJd((kFloor + 2).toDouble())
    }

    val ageDays = (jdNoon - prevNewMoon).coerceIn(0.0, SYNODIC_MONTH)
    val lunationLength = (nextNewMoon - prevNewMoon).coerceAtLeast(29.0)
    val cycleFraction = (ageDays / lunationLength).coerceIn(0.0, 1.0)

    val t = (jdNoon - 2451545.0) / 36525.0
    val d = normalizeDeg(
      297.8501921 + 445267.1114034 * t - 0.0018819 * t * t + t * t * t / 545868.0
    )
    val m = normalizeDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t)
    val mPrime = normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t)

    val phaseAngleDeg = 180.0 - d -
      6.289 * sin(mPrime * DEG_TO_RAD) +
      2.100 * sin(m * DEG_TO_RAD) -
      1.274 * sin((2 * d - mPrime) * DEG_TO_RAD) -
      0.658 * sin(2 * d * DEG_TO_RAD) -
      0.214 * sin(2 * mPrime * DEG_TO_RAD) -
      0.110 * sin(d * DEG_TO_RAD)

    val illumination = ((1.0 + cos(phaseAngleDeg * DEG_TO_RAD)) / 2.0).coerceIn(0.0, 1.0)
    val illuminationPercent = (illumination * 100.0).roundToInt().coerceIn(0, 100)

    val distanceKm = (385000.56 - 20905.355 * cos(mPrime * DEG_TO_RAD) -
      3699.111 * cos((2 * d - mPrime) * DEG_TO_RAD) -
      2955.968 * cos(2 * d * DEG_TO_RAD) -
      569.925 * cos(2 * mPrime * DEG_TO_RAD)).roundToInt()

    val isWaxing = cycleFraction < 0.5
    val phaseType = classifyPhase(cycleFraction, illuminationPercent)

    return MoonPhaseInfo(
      ageDays = ageDays,
      cycleFraction = cycleFraction,
      illuminationPercent = illuminationPercent,
      illuminationFraction = illumination,
      phaseType = phaseType,
      isWaxing = isWaxing,
      distanceKm = distanceKm
    )
  }

  private fun classifyPhase(cycleFraction: Double, illuminationPercent: Int): MoonPhaseType {
    return when {
      cycleFraction < 0.032 || cycleFraction > 0.968 || illuminationPercent <= 2 -> MoonPhaseType.NEW_MOON
      cycleFraction < 0.218 -> MoonPhaseType.WAXING_CRESCENT
      cycleFraction < 0.282 -> MoonPhaseType.FIRST_QUARTER
      cycleFraction < 0.468 -> MoonPhaseType.WAXING_GIBBOUS
      cycleFraction < 0.532 || illuminationPercent >= 98 -> MoonPhaseType.FULL_MOON
      cycleFraction < 0.718 -> MoonPhaseType.WANING_GIBBOUS
      cycleFraction < 0.782 -> MoonPhaseType.LAST_QUARTER
      else -> MoonPhaseType.WANING_CRESCENT
    }
  }

  fun getUpcomingMoonPhases(
    fromDate: SimpleDate,
    count: Int = 6,
    tzOffsetHours: Double = getDeviceTimezoneOffsetHours(),
  ): List<MoonPhaseEvent> {
    val startJd = toJulianDay(fromDate.year, fromDate.month, fromDate.day, 0.0) - tzOffsetHours / 24.0
    val kBase = floor((startJd - 2451550.09766) / SYNODIC_MONTH) - 1.0

    val candidates = mutableListOf<MoonPhaseEvent>()
    val phaseOffsets = listOf(
      0.0 to MoonPhaseType.NEW_MOON,
      0.25 to MoonPhaseType.FIRST_QUARTER,
      0.5 to MoonPhaseType.FULL_MOON,
      0.75 to MoonPhaseType.LAST_QUARTER
    )

    var kOffset = 0
    while (candidates.size < count && kOffset < 6) {
      val kCycle = kBase + kOffset
      for ((fraction, type) in phaseOffsets) {
        val jdUtc = truePhaseJd(kCycle + fraction)
        val jdLocal = jdUtc + tzOffsetHours / 24.0
        val eventDate = SimpleDate.fromJulianDay(jdLocal)
        if (eventDate >= fromDate) {
          val dayFrac = (jdLocal + 0.5) - floor(jdLocal + 0.5)
          val totalMinutes = (dayFrac * 1440.0).roundToInt().coerceIn(0, 1439)
          val hh = totalMinutes / 60
          val mm = totalMinutes % 60
          val timeStr = "%02d:%02d".format(hh, mm)
          val daysAway = fromDate.daysUntil(eventDate).toInt()
          candidates.add(
            MoonPhaseEvent(
              phaseType = type,
              date = eventDate,
              timeFormatted = timeStr,
              daysAway = daysAway
            )
          )
        }
      }
      kOffset++
    }
    return candidates.sortedBy { it.date }.take(count)
  }

  fun truePhaseJd(k: Double): Double {
    val t = k / 1236.85
    val t2 = t * t
    val t3 = t2 * t
    val t4 = t3 * t

    var jde = 2451550.09766 +
      SYNODIC_MONTH * k +
      0.00015437 * t2 -
      0.000000150 * t3 +
      0.00000000073 * t4

    val e = 1.0 - 0.002516 * t - 0.0000074 * t2
    val m = normalizeDeg(2.5534 + 29.10535670 * k - 0.0000014 * t2 - 0.00000011 * t3) * DEG_TO_RAD
    val mPrime = normalizeDeg(201.5643 + 385.81693528 * k + 0.0107582 * t2 + 0.00001238 * t3) * DEG_TO_RAD
    val f = normalizeDeg(160.7108 + 390.67050284 * k - 0.0016118 * t2 - 0.00000227 * t3) * DEG_TO_RAD
    val omega = normalizeDeg(124.7746 - 1.56375588 * k + 0.0020672 * t2 + 0.00000215 * t3) * DEG_TO_RAD

    val frac = ((k - floor(k)) * 4.0).roundToInt() % 4
    val correction = when (frac) {
      0 -> {
        -0.40720 * sin(mPrime) +
          0.17241 * e * sin(m) +
          0.01608 * sin(2 * mPrime) +
          0.01039 * sin(2 * f) +
          0.00739 * e * sin(mPrime - m) -
          0.00514 * e * sin(mPrime + m) +
          0.00208 * e * e * sin(2 * m) -
          0.00111 * sin(mPrime - 2 * f) -
          0.00057 * sin(mPrime + 2 * f) +
          0.00056 * e * sin(2 * mPrime + m) -
          0.00042 * sin(3 * mPrime) +
          0.00042 * e * sin(m + 2 * f) +
          0.00038 * e * sin(m - 2 * f) -
          0.00024 * e * sin(2 * mPrime - m) -
          0.00017 * sin(omega)
      }
      2 -> {
        -0.40614 * sin(mPrime) +
          0.17302 * e * sin(m) +
          0.01614 * sin(2 * mPrime) +
          0.01043 * sin(2 * f) +
          0.00734 * e * sin(mPrime - m) -
          0.00515 * e * sin(mPrime + m) +
          0.00209 * e * e * sin(2 * m) -
          0.00111 * sin(mPrime - 2 * f) -
          0.00057 * sin(mPrime + 2 * f) +
          0.00056 * e * sin(2 * mPrime + m) -
          0.00042 * sin(3 * mPrime) +
          0.00042 * e * sin(m + 2 * f) +
          0.00038 * e * sin(m - 2 * f) -
          0.00024 * e * sin(2 * mPrime - m) -
          0.00017 * sin(omega)
      }
      else -> {
        var q = -0.62801 * sin(mPrime) +
          0.17172 * e * sin(m) -
          0.01183 * e * sin(mPrime + m) +
          0.00862 * sin(2 * mPrime) +
          0.00804 * sin(2 * f) +
          0.00454 * e * sin(mPrime - m) +
          0.00204 * e * e * sin(2 * m) -
          0.00180 * sin(mPrime - 2 * f) -
          0.00070 * sin(mPrime + 2 * f) -
          0.00040 * sin(3 * mPrime) -
          0.00034 * e * sin(2 * mPrime - m) +
          0.00032 * e * sin(m + 2 * f) +
          0.00032 * e * sin(m - 2 * f) -
          0.00028 * e * e * sin(mPrime + 2 * m) +
          0.00027 * e * sin(2 * mPrime + m) -
          0.00017 * sin(omega)
        val w = 0.00306 - 0.00038 * e * cos(m) + 0.00026 * cos(mPrime) -
          0.00002 * cos(mPrime - m) + 0.00002 * cos(mPrime + m) + 0.00002 * cos(2 * f)
        q += if (frac == 1) w else -w
        q
      }
    }

    jde += correction
    return jde - 0.0008
  }

  fun solarApparentLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val l0 = normalizeDeg(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
    val m = normalizeDeg(357.52911 + 35999.05029 * t - 0.0001537 * t * t) * DEG_TO_RAD
    val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(m) +
      (0.019993 - 0.000101 * t) * sin(2 * m) +
      0.000289 * sin(3 * m)
    val trueLong = l0 + c
    val omega = (125.04 - 1934.136 * t) * DEG_TO_RAD
    val apparent = trueLong - 0.00569 - 0.00478 * sin(omega)
    return normalizeDeg(apparent)
  }

  fun getSolarTermsForYear(year: Int, isVietnamese: Boolean = false): List<SolarTermOccurrence> {
    val terms = if (isVietnamese) SOLAR_TERMS_VI else SOLAR_TERMS_EN
    val tzHours = if (isVietnamese) 7.0 else 8.0
    return terms.map { term ->
      val date = findSolarTermDate(year, term, tzHours)
      SolarTermOccurrence(term, date)
    }
  }

  fun getSolarTermOnDate(date: SimpleDate, isVietnamese: Boolean = false): SolarTerm? {
    return getSolarTermsForYear(date.year, isVietnamese).firstOrNull { it.date == date }?.solarTerm
  }

  private fun findSolarTermDate(year: Int, term: SolarTerm, tzHours: Double): SimpleDate {
    val approxMonth = (term.index / 2) + 1
    val approxDay = if (term.index % 2 == 0) 6 else 21
    var jd = toJulianDay(year, approxMonth, approxDay, 4.0)

    val target = term.solarLongitudeDeg.toDouble()
    repeat(6) {
      val currentLong = solarApparentLongitude(jd)
      var diff = target - currentLong
      if (diff > 180.0) diff -= 360.0
      if (diff < -180.0) diff += 360.0
      jd += diff / 0.98564736
    }

    val jdLocal = jd + tzHours / 24.0
    return SimpleDate.fromJulianDay(jdLocal)
  }

  private fun normalizeDeg(deg: Double): Double {
    val r = deg % 360.0
    return if (r < 0.0) r + 360.0 else r
  }

  private fun getDeviceTimezoneOffsetHours(): Double {
    return try {
      TimeZone.getDefault().rawOffset / 3600000.0
    } catch (_: Exception) {
      0.0
    }
  }
}
