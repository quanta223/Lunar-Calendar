package com.example.lunar.engine

import com.example.lunar.model.AlmanacInfo
import com.example.lunar.model.CalendarGridCell
import com.example.lunar.model.DayDetail
import com.example.lunar.model.FestivalOccurrence
import com.example.lunar.model.LunarDate
import com.example.lunar.model.LunarFestival
import com.example.lunar.model.SimpleDate
import com.example.lunar.model.ZodiacSign

/**
 * Pure-Kotlin East Asian Lunisolar Calendar Engine (1900 - 2100).
 * Supports both English and authentic Vietnamese Âm Lịch localization (Can Chi, Con Giáp,
 * Vietnamese Lunar Festivals including Giỗ Tổ Hùng Vương & Ông Công Ông Táo, and Thập Nhị Trực).
 */
object LunarCalendarEngine {

  const val MIN_YEAR = 1900
  const val MAX_YEAR = 2100

  private val EPOCH_GREGORIAN = SimpleDate(1900, 1, 31)
  private val EPOCH_DAY_1900_01_31 = EPOCH_GREGORIAN.toEpochDay()

  private val LUNAR_INFO = intArrayOf(
    0x04bd8, 0x04ae0, 0x0a570, 0x054d5, 0x0d260, 0x0d950, 0x16554, 0x056a0, 0x09ad0, 0x055d2, // 1900-1909
    0x04ae0, 0x0a5b6, 0x0a4d0, 0x0d250, 0x1d255, 0x0b540, 0x0d6a0, 0x0ada2, 0x095b0, 0x14977, // 1910-1919
    0x04970, 0x0a4b0, 0x0b4b5, 0x06a50, 0x06d40, 0x1ab54, 0x02b60, 0x09570, 0x052f2, 0x04970, // 1920-1929
    0x06566, 0x0d4a0, 0x0ea50, 0x06e95, 0x05ad0, 0x02b60, 0x186e3, 0x092e0, 0x1c8d7, 0x0c950, // 1930-1939
    0x0d4a0, 0x1d8a6, 0x0b550, 0x056a0, 0x1a5b4, 0x025d0, 0x092d0, 0x0d2b2, 0x0a950, 0x0b557, // 1940-1949
    0x06ca0, 0x0b550, 0x15355, 0x04da0, 0x0a5b0, 0x14573, 0x052b0, 0x0a9a8, 0x0e950, 0x06aa0, // 1950-1959
    0x0aea6, 0x0ab50, 0x04b60, 0x0aae4, 0x0a570, 0x05260, 0x0f263, 0x0d950, 0x05b57, 0x056a0, // 1960-1969
    0x096d0, 0x04dd5, 0x04ad0, 0x0a4d0, 0x0d4d4, 0x0d250, 0x0d558, 0x0b540, 0x0b6a0, 0x195a6, // 1970-1979
    0x095b0, 0x049b0, 0x0a974, 0x0a4b0, 0x0b27a, 0x06a50, 0x06d40, 0x0af46, 0x0ab60, 0x09570, // 1980-1989
    0x04af5, 0x04970, 0x064b0, 0x074a3, 0x0ea50, 0x06b58, 0x055c0, 0x0ab60, 0x096d5, 0x092e0, // 1990-1999
    0x0c960, 0x0d954, 0x0d4a0, 0x0da50, 0x07552, 0x056a0, 0x0abb7, 0x025d0, 0x092d0, 0x0cab5, // 2000-2009
    0x0a950, 0x0b4a0, 0x0baa4, 0x0ad50, 0x055d9, 0x04ba0, 0x0a5b0, 0x15176, 0x052b0, 0x0a930, // 2010-2019
    0x07954, 0x06aa0, 0x0ad50, 0x05b52, 0x04b60, 0x0a6e6, 0x0a4e0, 0x0d260, 0x0ea65, 0x0d530, // 2020-2029
    0x05aa0, 0x076a3, 0x096d0, 0x04afb, 0x04ad0, 0x0a4d0, 0x1d0b6, 0x0d250, 0x0d520, 0x0dd45, // 2030-2039
    0x0b5a0, 0x056d0, 0x055b2, 0x049b0, 0x0a577, 0x0a4b0, 0x0aa50, 0x1b255, 0x06d20, 0x0ada0, // 2040-2049
    0x14b63, 0x09370, 0x049f8, 0x04970, 0x064b0, 0x168a6, 0x0ea50, 0x06b20, 0x1a6c4, 0x0aae0, // 2050-2059
    0x0a2e0, 0x0d2e3, 0x0c960, 0x0d557, 0x0d4a0, 0x0da50, 0x05d55, 0x056a0, 0x0a6d0, 0x055d4, // 2060-2069
    0x052d0, 0x0a9b8, 0x0a950, 0x0b4a0, 0x0b6a6, 0x0ad50, 0x055a0, 0x0aba4, 0x0a5b0, 0x052b0, // 2070-2079
    0x0b273, 0x06930, 0x07337, 0x06aa0, 0x0ad50, 0x14b55, 0x04b60, 0x0a570, 0x054e4, 0x0d160, // 2080-2089
    0x0e968, 0x0d520, 0x0daa0, 0x16aa6, 0x056d0, 0x04ae0, 0x0a9d4, 0x0a2d0, 0x0d150, 0x0f252, // 2090-2099
    0x0d520                                                                                   // 2100
  )

  private val STEMS_EN = listOf("Jia", "Yi", "Bing", "Ding", "Wu", "Ji", "Geng", "Xin", "Ren", "Gui")
  private val STEMS_HANZI = listOf("甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸")
  private val STEMS_VI = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")

  private val BRANCHES_EN = listOf(
    "Zi", "Chou", "Yin", "Mao", "Chen", "Si", "Wu", "Wei", "Shen", "You", "Xu", "Hai"
  )
  private val BRANCHES_HANZI = listOf(
    "子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥"
  )
  private val BRANCHES_VI = listOf(
    "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"
  )

  private val ELEMENTS_EN = listOf(
    "Wood", "Wood", "Fire", "Fire", "Earth", "Earth", "Metal", "Metal", "Water", "Water"
  )
  private val ELEMENTS_VI = listOf(
    "Mộc", "Mộc", "Hỏa", "Hỏa", "Thổ", "Thổ", "Kim", "Kim", "Thủy", "Thủy"
  )

  private val MONTH_NAMES_EN = listOf(
    "1st Month", "2nd Month", "3rd Month", "4th Month", "5th Month", "6th Month",
    "7th Month", "8th Month", "9th Month", "10th Month", "11th Month", "12th Month"
  )
  private val MONTH_NAMES_HANZI = listOf(
    "正月", "二月", "三月", "四月", "五月", "六月",
    "七月", "八月", "九月", "十月", "冬月", "臘月"
  )
  private val MONTH_NAMES_VI = listOf(
    "Tháng Giêng", "Tháng Hai", "Tháng Ba", "Tháng Tư", "Tháng Năm", "Tháng Sáu",
    "Tháng Bảy", "Tháng Tám", "Tháng Chín", "Tháng Mười", "Tháng Một", "Tháng Chạp"
  )

  private val DAY_NAMES_HANZI = listOf(
    "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
    "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
    "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
  )

  private data class OfficerSpec(
    val nameEn: String,
    val hanzi: String,
    val meaningEn: String,
    val auspiciousEn: List<String>,
    val avoidEn: List<String>,
    val nameVi: String,
    val meaningVi: String,
    val auspiciousVi: List<String>,
    val avoidVi: List<String>,
    val isGood: Boolean,
  )

  private val TWELVE_OFFICERS = listOf(
    OfficerSpec(
      "Establish", "建", "New beginnings and steady foundation.",
      listOf("Travel", "Planning", "Meetings"), listOf("Excavation", "Moving"),
      "Trực Kiến", "Khởi đầu thuận lợi, đặt nền tảng vững vàng.",
      listOf("Xuất hành", "Lập kế hoạch", "Gặp gỡ"), listOf("Động thổ", "Chuyển nhà"), true
    ),
    OfficerSpec(
      "Remove", "除", "Cleansing, renewal, and releasing obstacles.",
      listOf("Declutter", "Healing", "Haircut"), listOf("Weddings", "Long Travel"),
      "Trực Trừ", "Thanh lọc, dọn dẹp và giải trừ trở ngại.",
      listOf("Dọn dẹp", "Chữa bệnh", "Cắt tóc"), listOf("Cưới hỏi", "Đi xa"), true
    ),
    OfficerSpec(
      "Full", "滿", "Abundance, celebration, and harvest energy.",
      listOf("Celebrations", "Harvest", "Signing"), listOf("Litigation", "Medical"),
      "Trực Mãn", "Viên mãn, sung túc và thích hợp việc mừng vui.",
      listOf("Lễ tiệc", "Thu hoạch", "Ký kết"), listOf("Kiện tụng", "Chữa bệnh"), true
    ),
    OfficerSpec(
      "Balance", "平", "Harmony, negotiation, and steady progress.",
      listOf("Repair", "Decorating", "Study"), listOf("Major Ventures"),
      "Trực Bình", "Hài hòa, bình ổn và thuận lợi thương lượng.",
      listOf("Sửa chữa", "Trang trí", "Học tập"), listOf("Khởi sự lớn"), false
    ),
    OfficerSpec(
      "Stable", "定", "Stability, commitment, and lasting agreements.",
      listOf("Marriage", "Contracts", "Planting"), listOf("Lawsuits", "Travel"),
      "Trực Định", "Ổn định, bền vững và tốt cho việc cam kết.",
      listOf("Cưới hỏi", "Ký hợp đồng", "Trồng trọt"), listOf("Kiện tụng", "Xuất hành"), true
    ),
    OfficerSpec(
      "Initiate", "執", "Taking decisive action and upholding order.",
      listOf("Building", "Hiring", "Study"), listOf("Moving", "Lending"),
      "Trực Chấp", "Giữ vững kỷ cương và thực thi công việc.",
      listOf("Xây dựng", "Tuyển dụng", "Học tập"), listOf("Chuyển nhà", "Cho vay"), true
    ),
    OfficerSpec(
      "Break", "破", "Clearing old structures; best for quiet reflection.",
      listOf("Demolition", "Rest"), listOf("Marriage", "Opening", "Travel"),
      "Trực Phá", "Ngày hao tán, thích hợp tháo dỡ hoặc nghỉ ngơi.",
      listOf("Tháo dỡ", "Nghỉ ngơi"), listOf("Cưới hỏi", "Khai trương", "Xuất hành"), false
    ),
    OfficerSpec(
      "Danger", "危", "Heightened caution; favor careful planning.",
      listOf("Meditation", "Study"), listOf("Climbing", "Water Travel", "Signing"),
      "Trực Nguy", "Cần thận trọng, ưu tiên việc nhẹ nhàng và suy xét.",
      listOf("Tĩnh tâm", "Nghiên cứu"), listOf("Leo cao", "Đi sông nước", "Ký kết"), false
    ),
    OfficerSpec(
      "Success", "成", "Achievement, completion, and auspicious ventures.",
      listOf("Opening", "Marriage", "Moving", "Study"), listOf("Litigation"),
      "Trực Thành", "Hoàng đạo cát tường, thuận lợi thành tựu mọi việc.",
      listOf("Khai trương", "Cưới hỏi", "Nhập trạch", "Học tập"), listOf("Kiện tụng"), true
    ),
    OfficerSpec(
      "Receive", "收", "Gathering rewards, saving, and collecting.",
      listOf("Collecting", "Buying", "Banking"), listOf("Medical", "Funerals"),
      "Trực Thu", "Thu nạp tài lộc, tích lũy và thu hoạch.",
      listOf("Thu nợ", "Mua sắm", "Tích lũy"), listOf("Chữa bệnh", "Tang lễ"), true
    ),
    OfficerSpec(
      "Open", "開", "Expansion, welcoming fortune, and fresh starts.",
      listOf("Opening", "Travel", "Marriage", "Moving"), listOf("Burial"),
      "Trực Khai", "Khai mở vận may, tốt cho khởi sự và xuất hành.",
      listOf("Khai trương", "Xuất hành", "Cưới hỏi", "Nhập trạch"), listOf("An táng"), true
    ),
    OfficerSpec(
      "Close", "閉", "Rest, consolidation, and inner contemplation.",
      listOf("Rest", "Storage", "Reflection"), listOf("Opening", "Travel", "Surgery"),
      "Trực Bế", "Thu mình nghỉ ngơi, cất giữ và hoàn thiện nội tại.",
      listOf("Nghỉ ngơi", "Lưu trữ", "Tĩnh dưỡng"), listOf("Khai trương", "Xuất hành", "Phẫu thuật"), false
    )
  )

  private val LUCKY_DIRECTIONS_EN = listOf(
    "Northeast", "East", "Southeast", "South", "Southwest", "West", "Northwest", "North"
  )
  private val LUCKY_DIRECTIONS_VI = listOf(
    "Đông Bắc", "Đông", "Đông Nam", "Nam", "Tây Nam", "Tây", "Tây Bắc", "Bắc"
  )

  fun leapMonthOfYear(lunarYear: Int): Int {
    if (lunarYear !in MIN_YEAR..MAX_YEAR) return 0
    return LUNAR_INFO[lunarYear - MIN_YEAR] and 0xf
  }

  fun leapMonthDays(lunarYear: Int): Int {
    if (leapMonthOfYear(lunarYear) == 0) return 0
    return if ((LUNAR_INFO[lunarYear - MIN_YEAR] and 0x10000) != 0) 30 else 29
  }

  fun monthDays(lunarYear: Int, month: Int): Int {
    if (lunarYear !in MIN_YEAR..MAX_YEAR || month !in 1..12) return 29
    val bit = 0x10000 shr month
    return if ((LUNAR_INFO[lunarYear - MIN_YEAR] and bit) != 0) 30 else 29
  }

  fun lunarYearDays(lunarYear: Int): Int {
    var sum = 348
    val info = LUNAR_INFO[lunarYear - MIN_YEAR]
    var mask = 0x8000
    while (mask > 0x8) {
      if ((info and mask) != 0) sum++
      mask = mask shr 1
    }
    return sum + leapMonthDays(lunarYear)
  }

  fun toLunar(date: SimpleDate, isVietnamese: Boolean = false): LunarDate {
    val clamped = clampDate(date)
    var offset = (clamped.toEpochDay() - EPOCH_DAY_1900_01_31).toInt()

    var year = MIN_YEAR
    while (year <= MAX_YEAR && offset >= 0) {
      val daysInYear = lunarYearDays(year)
      if (offset < daysInYear) break
      offset -= daysInYear
      year++
    }
    if (year > MAX_YEAR) {
      year = MAX_YEAR
    }

    val leapMonth = leapMonthOfYear(year)
    var isLeap = false
    var leapDone = false
    var month = 1
    while (month <= 12 && offset >= 0) {
      val daysInMonth: Int
      if (leapMonth > 0 && month == (leapMonth + 1) && !isLeap && !leapDone) {
        month--
        isLeap = true
        leapDone = true
        daysInMonth = leapMonthDays(year)
      } else {
        daysInMonth = monthDays(year, month)
      }

      if (offset < daysInMonth) break
      offset -= daysInMonth

      if (isLeap && month == leapMonth) {
        isLeap = false
      }
      month++
    }

    val day = (offset + 1).coerceIn(1, 30)
    return buildLunarDate(year, month.coerceIn(1, 12), day, isLeap, clamped, isVietnamese)
  }

  fun toGregorian(
    lunarYear: Int,
    lunarMonth: Int,
    lunarDay: Int,
    isLeapMonth: Boolean = false,
  ): SimpleDate? {
    if (lunarYear !in MIN_YEAR..MAX_YEAR || lunarMonth !in 1..12) return null
    val leapMonth = leapMonthOfYear(lunarYear)
    if (isLeapMonth && leapMonth != lunarMonth) return null
    val maxDay = if (isLeapMonth) leapMonthDays(lunarYear) else monthDays(lunarYear, lunarMonth)
    if (lunarDay !in 1..maxDay) return null

    var offset = 0L
    for (y in MIN_YEAR until lunarYear) {
      offset += lunarYearDays(y)
    }

    for (m in 1 until lunarMonth) {
      offset += monthDays(lunarYear, m)
      if (leapMonth == m) {
        offset += leapMonthDays(lunarYear)
      }
    }
    if (isLeapMonth) {
      offset += monthDays(lunarYear, lunarMonth)
    }
    offset += (lunarDay - 1)

    return SimpleDate.fromEpochDay(EPOCH_DAY_1900_01_31 + offset)
  }

  private fun buildLunarDate(
    lunarYear: Int,
    lunarMonth: Int,
    lunarDay: Int,
    isLeap: Boolean,
    gregorian: SimpleDate,
    isVietnamese: Boolean,
  ): LunarDate {
    val yearCycleIdx = ((lunarYear - 1864) % 60 + 60) % 60
    val yearStemIdx = yearCycleIdx % 10
    val yearBranchIdx = yearCycleIdx % 12

    val monthStemIdx = ((yearStemIdx % 5) * 2 + 2 + (lunarMonth - 1)) % 10
    val monthBranchIdx = (2 + (lunarMonth - 1)) % 12

    val daysSinceEpoch = gregorian.toEpochDay() - EPOCH_DAY_1900_01_31
    val dayCycleIdx = (((daysSinceEpoch + 10L) % 60L + 60L) % 60L).toInt()
    val dayStemIdx = dayCycleIdx % 10
    val dayBranchIdx = dayCycleIdx % 12

    val zodiac = ZodiacSign.fromLunarYear(lunarYear)

    return if (isVietnamese) {
      val yearCanChi = "${STEMS_VI[yearStemIdx]} ${BRANCHES_VI[yearBranchIdx]}"
      val monthCanChi = "${STEMS_VI[monthStemIdx]} ${BRANCHES_VI[monthBranchIdx]}"
      val dayCanChi = "${STEMS_VI[dayStemIdx]} ${BRANCHES_VI[dayBranchIdx]}"
      val monthBase = MONTH_NAMES_VI[lunarMonth - 1]
      val monthDisplay = if (isLeap) "$monthBase Nhuận" else monthBase
      val dayDisplay = if (lunarDay <= 10) "Mùng $lunarDay" else "Ngày $lunarDay"
      val cellMonthShort = if (isLeap) "1/${lunarMonth}N" else "1/$lunarMonth"
      val cellDayShort = "$lunarDay"

      LunarDate(
        year = lunarYear,
        month = lunarMonth,
        day = lunarDay,
        isLeapMonth = isLeap,
        yearGanZhi = yearCanChi,
        yearGanZhiSecondary = "Năm $yearCanChi",
        monthGanZhi = monthCanChi,
        dayGanZhi = dayCanChi,
        zodiac = zodiac,
        zodiacLocalized = zodiac.vietnameseName,
        element = ELEMENTS_VI[yearStemIdx],
        monthNameLocalized = monthDisplay,
        monthShortLabel = cellMonthShort,
        dayNameLocalized = dayDisplay,
        dayShortLabel = cellDayShort,
        fullDisplay = "$dayDisplay, $monthDisplay",
        subtitleDisplay = "Năm $yearCanChi · Tháng $monthCanChi · Ngày $dayCanChi"
      )
    } else {
      val yearCanChiEn = "${STEMS_EN[yearStemIdx]}-${BRANCHES_EN[yearBranchIdx]}"
      val yearCanChiHanzi = "${STEMS_HANZI[yearStemIdx]}${BRANCHES_HANZI[yearBranchIdx]}"
      val monthCanChiHanzi = "${STEMS_HANZI[monthStemIdx]}${BRANCHES_HANZI[monthBranchIdx]}"
      val dayCanChiHanzi = "${STEMS_HANZI[dayStemIdx]}${BRANCHES_HANZI[dayBranchIdx]}"
      val monthEn = MONTH_NAMES_EN[lunarMonth - 1]
      val monthHanzi = MONTH_NAMES_HANZI[lunarMonth - 1]
      val dayHanzi = DAY_NAMES_HANZI[lunarDay - 1]
      val full = buildString {
        if (isLeap) append("Leap ")
        append("$monthEn, Day $lunarDay")
      }
      val subtitle = buildString {
        append("$yearCanChiHanzi 年 ")
        if (isLeap) append("閏")
        append("$monthHanzi$dayHanzi · ${monthCanChiHanzi}月 ${dayCanChiHanzi}日")
      }

      LunarDate(
        year = lunarYear,
        month = lunarMonth,
        day = lunarDay,
        isLeapMonth = isLeap,
        yearGanZhi = yearCanChiEn,
        yearGanZhiSecondary = yearCanChiHanzi,
        monthGanZhi = monthCanChiHanzi,
        dayGanZhi = dayCanChiHanzi,
        zodiac = zodiac,
        zodiacLocalized = zodiac.englishName,
        element = ELEMENTS_EN[yearStemIdx],
        monthNameLocalized = if (isLeap) "Leap $monthEn" else monthEn,
        monthShortLabel = if (isLeap) "閏$monthHanzi" else monthHanzi,
        dayNameLocalized = "Day $lunarDay",
        dayShortLabel = dayHanzi,
        fullDisplay = full,
        subtitleDisplay = subtitle
      )
    }
  }

  fun getAlmanac(
    gregorian: SimpleDate,
    lunar: LunarDate,
    isVietnamese: Boolean = false,
  ): AlmanacInfo {
    val daysSinceEpoch = gregorian.toEpochDay() - EPOCH_DAY_1900_01_31
    val dayCycleIdx = (((daysSinceEpoch + 10L) % 60L + 60L) % 60L).toInt()
    val dayBranchIdx = dayCycleIdx % 12
    val monthBranchIdx = (2 + (lunar.month - 1)) % 12

    val officerIdx = ((dayBranchIdx - monthBranchIdx) % 12 + 12) % 12
    val spec = TWELVE_OFFICERS[officerIdx]

    val clashBranchIdx = (dayBranchIdx + 6) % 12
    val clashZodiac = ZodiacSign.entries[clashBranchIdx]

    return if (isVietnamese) {
      val dir = LUCKY_DIRECTIONS_VI[dayCycleIdx % LUCKY_DIRECTIONS_VI.size]
      AlmanacInfo(
        dayOfficer = spec.nameVi,
        dayOfficerBadge = if (spec.isGood) "Hoàng Đạo" else "Hắc Đạo",
        officerMeaning = spec.meaningVi,
        auspicious = spec.auspiciousVi,
        avoid = spec.avoidVi,
        luckyDirection = dir,
        clashZodiac = "${clashZodiac.vietnameseName} (${BRANCHES_VI[clashBranchIdx]})",
        isAuspiciousDay = spec.isGood
      )
    } else {
      val dir = LUCKY_DIRECTIONS_EN[dayCycleIdx % LUCKY_DIRECTIONS_EN.size]
      AlmanacInfo(
        dayOfficer = spec.nameEn,
        dayOfficerBadge = "${spec.nameEn} · ${spec.hanzi}",
        officerMeaning = spec.meaningEn,
        auspicious = spec.auspiciousEn,
        avoid = spec.avoidEn,
        luckyDirection = dir,
        clashZodiac = "${clashZodiac.englishName} (${clashZodiac.hanzi})",
        isAuspiciousDay = spec.isGood
      )
    }
  }

  fun getFestivalsOnDate(
    gregorian: SimpleDate,
    lunar: LunarDate,
    solarTermIndex: Int?,
    isVietnamese: Boolean = false,
  ): List<LunarFestival> {
    val result = mutableListOf<LunarFestival>()
    if (!lunar.isLeapMonth) {
      if (isVietnamese) {
        when {
          lunar.month == 1 && lunar.day == 1 -> result += LunarFestival(
            "Tết Nguyên Đán", "Mùng 1 Tết", "Tết", "Ngày đầu tiên của năm mới Âm lịch, sum họp gia đình và chúc xuân.", true
          )
          lunar.month == 1 && lunar.day == 15 -> result += LunarFestival(
            "Tết Nguyên Tiêu (Rằm Tháng Giêng)", "Rằm Giêng", "Rằm", "Đêm trăng tròn đầu tiên của năm mới, đi chùa cầu bình an.", true
          )
          lunar.month == 3 && lunar.day == 3 -> result += LunarFestival(
            "Tết Hàn Thực", "3/3 ÂL", "Hàn Thực", "Ngày truyền thống làm bánh trôi, bánh chay dâng cúng tổ tiên.", false
          )
          lunar.month == 3 && lunar.day == 10 -> result += LunarFestival(
            "Giỗ Tổ Hùng Vương", "10/3 ÂL", "Giỗ Tổ", "Quốc lễ tưởng nhớ công ơn dựng nước của các Vua Hùng.", true
          )
          lunar.month == 4 && lunar.day == 15 -> result += LunarFestival(
            "Lễ Phật Đản", "15/4 ÂL", "Phật Đản", "Ngày kỷ niệm Đức Phật đản sinh với nghi thức tắm Phật và thả hoa đăng.", true
          )
          lunar.month == 5 && lunar.day == 5 -> result += LunarFestival(
            "Tết Đoan Ngọ", "5/5 ÂL", "Đoan Ngọ", "Tết diệt sâu bọ giữa năm với cơm rượu nếp và trái cây mùa hạ.", true
          )
          lunar.month == 7 && lunar.day == 7 -> result += LunarFestival(
            "Lễ Thất Tịch", "7/7 ÂL", "Thất Tịch", "Ngày truyền thuyết Ngưu Lang - Chức Nữ gặp nhau bên sông Ngân.", false
          )
          lunar.month == 7 && lunar.day == 15 -> result += LunarFestival(
            "Lễ Vu Lan (Rằm Tháng Bảy)", "Vu Lan", "Vu Lan", "Mùa báo hiếu cha mẹ, tưởng nhớ tổ tiên và làm việc thiện.", true
          )
          lunar.month == 8 && lunar.day == 15 -> result += LunarFestival(
            "Tết Trung Thu", "Trung Thu", "Trung Thu", "Tết thiếu nhi và đoàn viên dưới ánh trăng rằm sáng nhất năm.", true
          )
          lunar.month == 9 && lunar.day == 9 -> result += LunarFestival(
            "Tết Trùng Cửu", "9/9 ÂL", "Trùng Cửu", "Ngày lễ mùa thu kính trọng người cao tuổi và thưởng ngoạn cảnh sắc.", false
          )
          lunar.month == 10 && lunar.day == 15 -> result += LunarFestival(
            "Tết Hạ Nguyên", "15/10 ÂL", "Hạ Nguyên", "Lễ tạ ơn trời đất và tổ tiên sau mùa vụ thu hoạch.", false
          )
          lunar.month == 12 && lunar.day == 23 -> result += LunarFestival(
            "Ông Công Ông Táo", "23 Chạp", "Ông Táo", "Tiễn Táo Quân chầu trời, dọn dẹp nhà cửa đón Tết sắp về.", true
          )
        }
        if (lunar.month == 12) {
          val nextDayLunar = toLunar(gregorian.plusDays(1), isVietnamese = true)
          if (nextDayLunar.month == 1 && nextDayLunar.day == 1 && !nextDayLunar.isLeapMonth) {
            result += LunarFestival(
              "Giao Thừa (Tất Niên)", "Tất Niên", "Giao Thừa", "Bữa cơm sum vầy cuối năm và khoảnh khắc thiêng liêng đón năm mới.", true
            )
          }
        }
      } else {
        when {
          lunar.month == 1 && lunar.day == 1 -> result += LunarFestival(
            "Lunar New Year", "春節", "春節", "First day of the lunar year, welcoming spring and family reunion.", true
          )
          lunar.month == 1 && lunar.day == 15 -> result += LunarFestival(
            "Lantern Festival", "元宵節", "元宵", "First full moon of the lunar year celebrated with glowing lanterns.", true
          )
          lunar.month == 2 && lunar.day == 2 -> result += LunarFestival(
            "Dragon Raises Head", "龍抬頭", "龍抬頭", "Traditional spring awakening and start of agricultural season.", false
          )
          lunar.month == 5 && lunar.day == 5 -> result += LunarFestival(
            "Dragon Boat Festival", "端午節", "端午", "Honoring Qu Yuan with dragon boat races and zongzi rice dumplings.", true
          )
          lunar.month == 7 && lunar.day == 7 -> result += LunarFestival(
            "Qixi Festival", "七夕", "七夕", "Celestial romance of the Weaver Girl and Cowherd across the Milky Way.", true
          )
          lunar.month == 7 && lunar.day == 15 -> result += LunarFestival(
            "Spirit Festival", "中元節", "中元", "Mid-year lantern offerings honoring ancestors and departed spirits.", false
          )
          lunar.month == 8 && lunar.day == 15 -> result += LunarFestival(
            "Mid-Autumn Festival", "中秋節", "中秋", "Harvest moon reunion celebrated beneath the brightest full moon.", true
          )
          lunar.month == 9 && lunar.day == 9 -> result += LunarFestival(
            "Double Ninth Festival", "重陽節", "重陽", "Autumn mountain climbing, chrysanthemums, and honoring elders.", true
          )
          lunar.month == 12 && lunar.day == 8 -> result += LunarFestival(
            "Laba Festival", "臘八節", "臘八", "Warm eight-treasure congee heralding the approach of New Year.", false
          )
          lunar.month == 12 && lunar.day == 23 -> result += LunarFestival(
            "Little New Year", "小年", "小年", "Year-end sweeping and offerings for a harmonious household.", false
          )
        }
        if (lunar.month == 12) {
          val nextDayLunar = toLunar(gregorian.plusDays(1), isVietnamese = false)
          if (nextDayLunar.month == 1 && nextDayLunar.day == 1 && !nextDayLunar.isLeapMonth) {
            result += LunarFestival(
              "Lunar New Year's Eve", "除夕", "除夕", "Evening feast and vigil bidding farewell to the passing year.", true
            )
          }
        }
      }
    }

    if (solarTermIndex == 6) {
      if (isVietnamese) {
        result += LunarFestival(
          "Tết Thanh Minh", "Thanh Minh", "Thanh Minh", "Dịp tảo mộ, sửa sang phần mộ gia tiên trong tiết trời xuân ấm.", true
        )
      } else {
        result += LunarFestival(
          "Qingming Festival", "清明節", "清明", "Tomb-Sweeping Day for spring outings and honoring forebears.", true
        )
      }
    } else if (solarTermIndex == 23) {
      if (isVietnamese) {
        result += LunarFestival(
          "Lễ Đông Chí", "Đông Chí", "Đông Chí", "Ngày đêm dài nhất năm, sum họp thưởng thức chè trôi nước ấm áp.", false
        )
      } else {
        result += LunarFestival(
          "Winter Solstice Feast", "冬至", "冬至", "Celebrating the longest night and return of lengthening daylight.", false
        )
      }
    }

    return result
  }

  fun getFestivalsForGregorianYear(year: Int, isVietnamese: Boolean = false): List<FestivalOccurrence> {
    val start = SimpleDate(year.coerceIn(MIN_YEAR, MAX_YEAR), 1, 1)
    val end = SimpleDate(year.coerceIn(MIN_YEAR, MAX_YEAR), 12, 31)
    val solarTermsByDate = AstronomicalEngine.getSolarTermsForYear(start.year, isVietnamese)
      .associateBy({ it.date }, { it.solarTerm })

    val list = mutableListOf<FestivalOccurrence>()
    var cursor = start
    while (cursor <= end) {
      val lunar = toLunar(cursor, isVietnamese)
      val term = solarTermsByDate[cursor]
      val festivals = getFestivalsOnDate(cursor, lunar, term?.index, isVietnamese)
      for (f in festivals) {
        list.add(FestivalOccurrence(f, cursor, lunar))
      }
      cursor = cursor.plusDays(1)
    }
    return list
  }

  fun findNextUpcomingFestival(
    fromDate: SimpleDate,
    isVietnamese: Boolean = true,
  ): FestivalOccurrence? {
    val start = clampDate(fromDate)
    val solarTermsByYear = mutableMapOf<Int, Map<SimpleDate, com.example.lunar.model.SolarTerm>>()
    for (offset in 0..366) {
      val date = start.plusDays(offset.toLong())
      if (date.year > MAX_YEAR) break
      val termMap = solarTermsByYear.getOrPut(date.year) {
        AstronomicalEngine.getSolarTermsForYear(date.year, isVietnamese)
          .associateBy({ it.date }, { it.solarTerm })
      }
      val lunar = toLunar(date, isVietnamese)
      val term = termMap[date]
      val festivals = getFestivalsOnDate(date, lunar, term?.index, isVietnamese)
      val primary = festivals.firstOrNull { it.isMajor } ?: festivals.firstOrNull()
      if (primary != null) {
        return FestivalOccurrence(primary, date, lunar)
      }
    }
    return null
  }

  fun getDayDetail(
    date: SimpleDate,
    today: SimpleDate = SimpleDate.today(),
    isVietnamese: Boolean = false,
  ): DayDetail {
    val lunar = toLunar(date, isVietnamese)
    val moon = AstronomicalEngine.getMoonPhase(date)
    val solarTerm = AstronomicalEngine.getSolarTermOnDate(date, isVietnamese)
    val festivals = getFestivalsOnDate(date, lunar, solarTerm?.index, isVietnamese)
    val almanac = getAlmanac(date, lunar, isVietnamese)
    return DayDetail(
      gregorianDate = date,
      lunarDate = lunar,
      moonPhase = moon,
      solarTerm = solarTerm,
      festivals = festivals,
      almanac = almanac,
      isToday = date == today
    )
  }

  fun buildMonthGrid(
    year: Int,
    month: Int,
    today: SimpleDate = SimpleDate.today(),
    isVietnamese: Boolean = false,
  ): List<CalendarGridCell> {
    val firstOfMonth = SimpleDate(year, month, 1)
    val startOffset = firstOfMonth.dayOfWeekIndex
    val gridStart = firstOfMonth.minusDays(startOffset.toLong())

    val solarTermMap = buildMap {
      AstronomicalEngine.getSolarTermsForYear(year, isVietnamese).forEach { put(it.date, it.solarTerm) }
      if (month == 1 && year > MIN_YEAR) {
        AstronomicalEngine.getSolarTermsForYear(year - 1, isVietnamese).forEach { put(it.date, it.solarTerm) }
      }
      if (month == 12 && year < MAX_YEAR) {
        AstronomicalEngine.getSolarTermsForYear(year + 1, isVietnamese).forEach { put(it.date, it.solarTerm) }
      }
    }

    return List(42) { idx ->
      val d = gridStart.plusDays(idx.toLong())
      val lunar = toLunar(d, isVietnamese)
      val moon = AstronomicalEngine.getMoonPhase(d)
      val term = solarTermMap[d]
      val festivals = getFestivalsOnDate(d, lunar, term?.index, isVietnamese)
      val almanac = getAlmanac(d, lunar, isVietnamese)
      CalendarGridCell(
        date = d,
        lunarDate = lunar,
        moonPhase = moon,
        solarTerm = term,
        primaryFestival = festivals.firstOrNull(),
        isCurrentMonth = d.year == year && d.month == month,
        isToday = d == today,
        isAuspicious = almanac.isAuspiciousDay
      )
    }
  }

  private fun clampDate(date: SimpleDate): SimpleDate {
    if (date < EPOCH_GREGORIAN) return EPOCH_GREGORIAN
    val maxDate = SimpleDate(MAX_YEAR, 12, 31)
    if (date > maxDate) return maxDate
    return date
  }
}
