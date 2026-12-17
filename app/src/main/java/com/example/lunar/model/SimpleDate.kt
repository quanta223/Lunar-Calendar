package com.example.lunar.model

import androidx.compose.runtime.Immutable
import java.util.Calendar
import kotlin.math.floor

/**
 * Lightweight, API-24-compatible Gregorian date representation with exact proleptic
 * Gregorian epoch-day arithmetic (epoch 0 = 1970-01-01).
 */
@Immutable
data class SimpleDate(
  val year: Int,
  val month: Int, // 1..12
  val day: Int,   // 1..31
) : Comparable<SimpleDate> {

  override fun compareTo(other: SimpleDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return day.compareTo(other.day)
  }

  fun toEpochDay(): Long {
    val y = year.toLong()
    val m = month.toLong()
    val d = day.toLong()
    var total = 365L * y
    if (y >= 0) {
      total += (y + 3L) / 4L - (y + 99L) / 100L + (y + 399L) / 400L
    } else {
      total -= y / -4L - y / -100L + y / -400L
    }
    total += (367L * m - 362L) / 12L
    total += d - 1L
    if (m > 2L) {
      total--
      if (!isLeapYear(year)) {
        total--
      }
    }
    return total - DAYS_0000_TO_1970
  }

  fun plusDays(days: Long): SimpleDate = fromEpochDay(toEpochDay() + days)

  fun minusDays(days: Long): SimpleDate = plusDays(-days)

  fun daysUntil(other: SimpleDate): Long = other.toEpochDay() - toEpochDay()

  /**
   * 0 = Sunday, 1 = Monday, ..., 6 = Saturday
   */
  val dayOfWeekIndex: Int
    get() {
      // 1970-01-01 was Thursday (4)
      val mod = ((toEpochDay() + 4L) % 7L + 7L) % 7L
      return mod.toInt()
    }

  val dayOfWeekShort: String
    get() = WEEKDAY_SHORT[dayOfWeekIndex]

  val dayOfWeekFull: String
    get() = WEEKDAY_FULL[dayOfWeekIndex]

  val monthNameFull: String
    get() = MONTH_FULL[month - 1]

  val monthNameShort: String
    get() = MONTH_SHORT[month - 1]

  fun formatDisplay(): String = "$monthNameFull $day, $year"

  fun formatShort(): String = "$monthNameShort $day, $year"

  fun formatIso(): String =
    "%04d-%02d-%02d".format(year, month, day)

  companion object {
    private const val DAYS_0000_TO_1970 = 719528L
    private const val DAYS_PER_CYCLE = 146097L

    private val MONTH_FULL = listOf(
      "January", "February", "March", "April", "May", "June",
      "July", "August", "September", "October", "November", "December"
    )
    private val MONTH_SHORT = listOf(
      "Jan", "Feb", "Mar", "Apr", "May", "Jun",
      "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    private val WEEKDAY_SHORT = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    private val WEEKDAY_FULL = listOf(
      "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    fun today(): SimpleDate {
      val cal = Calendar.getInstance()
      return SimpleDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH)
      )
    }

    fun isLeapYear(year: Int): Boolean =
      (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInMonth(year: Int, month: Int): Int = when (month) {
      1, 3, 5, 7, 8, 10, 12 -> 31
      4, 6, 9, 11 -> 30
      2 -> if (isLeapYear(year)) 29 else 28
      else -> 30
    }

    fun fromEpochDay(epochDay: Long): SimpleDate {
      var zeroDay = epochDay + DAYS_0000_TO_1970
      zeroDay -= 60L
      var adjust = 0L
      if (zeroDay < 0L) {
        val adjustCycles = (zeroDay + 1L) / DAYS_PER_CYCLE - 1L
        adjust = adjustCycles * 400L
        zeroDay += -adjustCycles * DAYS_PER_CYCLE
      }
      var yearEst = (400L * zeroDay + 591L) / DAYS_PER_CYCLE
      var doyEst = zeroDay - (365L * yearEst + yearEst / 4L - yearEst / 100L + yearEst / 400L)
      if (doyEst < 0L) {
        yearEst--
        doyEst = zeroDay - (365L * yearEst + yearEst / 4L - yearEst / 100L + yearEst / 400L)
      }
      yearEst += adjust
      val marchDoy0 = doyEst.toInt()
      val marchMonth0 = (marchDoy0 * 5 + 2) / 153
      val month = (marchMonth0 + 2) % 12 + 1
      val dom = marchDoy0 - (marchMonth0 * 306 + 5) / 10 + 1
      yearEst += (marchMonth0 / 10).toLong()
      return SimpleDate(yearEst.toInt(), month, dom)
    }

    fun fromJulianDay(jd: Double): SimpleDate {
      val z = floor(jd + 0.5).toLong()
      val a = if (z < 2299161L) {
        z
      } else {
        val alpha = floor((z - 1867216.25) / 36524.25).toLong()
        z + 1L + alpha - alpha / 4L
      }
      val b = a + 1524L
      val c = floor((b - 122.1) / 365.25).toLong()
      val d = floor(365.25 * c).toLong()
      val e = floor((b - d) / 30.6001).toLong()
      val day = (b - d - floor(30.6001 * e).toLong()).toInt()
      val month = (if (e < 14L) e - 1L else e - 13L).toInt()
      val year = (if (month > 2) c - 4716L else c - 4715L).toInt()
      return SimpleDate(year, month, day)
    }
  }
}
