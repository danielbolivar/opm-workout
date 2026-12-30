package com.opmworkout.domain

import kotlinx.serialization.Serializable

/**
 * Pure Kotlin Multiplatform representation of ISO-8601 days of the week (Monday = 1 .. Sunday = 7).
 */
@Serializable
enum class DayOfWeek(
    val isoDayNumber: Int,
    val shortName: String,
    val singleLetter: String,
    val fullName: String,
) {
    MONDAY(1, "Mon", "M", "Monday"),
    TUESDAY(2, "Tue", "T", "Tuesday"),
    WEDNESDAY(3, "Wed", "W", "Wednesday"),
    THURSDAY(4, "Thu", "T", "Thursday"),
    FRIDAY(5, "Fri", "F", "Friday"),
    SATURDAY(6, "Sat", "S", "Saturday"),
    SUNDAY(7, "Sun", "S", "Sunday"),
    ;

    companion object {
        val ordered: List<DayOfWeek> = entries

        fun fromIsoDayNumber(iso: Int): DayOfWeek =
            entries.firstOrNull { it.isoDayNumber == iso }
                ?: throw IllegalArgumentException("ISO day number must be in 1..7, got $iso")

        /**
         * Unix epoch day 0 (1970-01-01) was Thursday (ISO 4).
         */
        fun fromEpochDay(epochDay: Long): DayOfWeek {
            val zeroBased = MathFloorMod.floorMod(epochDay + 3L, 7L).toInt()
            return fromIsoDayNumber(zeroBased + 1)
        }
    }
}

/**
 * Pure Kotlin Gregorian calendar date converted from/to Unix epoch days (1970-01-01 = 0).
 */
@Serializable
data class CalendarDate(
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
) {
    val monthShortName: String
        get() = MONTH_SHORT_NAMES.getOrElse(month - 1) { "???" }

    fun formatShort(): String = "$monthShortName $dayOfMonth"

    fun toEpochDay(): Long = dateToEpochDay(year, month, dayOfMonth)

    companion object {
        private val MONTH_SHORT_NAMES = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
        )

        /**
         * Howard Hinnant's civil-from-days algorithm (exact proleptic Gregorian calendar).
         */
        fun fromEpochDay(epochDay: Long): CalendarDate {
            val z = epochDay + 719468L
            val era = (if (z >= 0L) z else z - 146096L) / 146097L
            val doe = (z - era * 146097L).toInt() // [0, 146096]
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365 // [0, 399]
            val y = yoe + era * 400L
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100) // [0, 365]
            val mp = (5 * doy + 2) / 153 // [0, 11]
            val d = doy - (153 * mp + 2) / 5 + 1 // [1, 31]
            val m = mp + if (mp < 10) 3 else -9 // [1, 12]
            val finalYear = (y + if (m <= 2) 1 else 0).toInt()
            return CalendarDate(year = finalYear, month = m, dayOfMonth = d)
        }

        /**
         * Howard Hinnant's days-from-civil algorithm (inverse of [fromEpochDay]).
         */
        fun dateToEpochDay(year: Int, month: Int, dayOfMonth: Int): Long {
            val y = year.toLong() - if (month <= 2) 1L else 0L
            val era = (if (y >= 0L) y else y - 399L) / 400L
            val yoe = y - era * 400L // [0, 399]
            val doy = (153L * (month + if (month > 2) -3 else 9) + 2L) / 5L + dayOfMonth - 1L
            val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
            return era * 146097L + doe - 719468L
        }
    }
}

internal object MathFloorMod {
    fun floorMod(x: Long, y: Long): Long {
        val r = x % y
        return if (r < 0L) r + y else r
    }
}

fun formatReminderTime(hour: Int, minute: Int): String {
    val clampedHour = hour.coerceIn(0, 23)
    val clampedMinute = minute.coerceIn(0, 59)
    val suffix = if (clampedHour < 12) "AM" else "PM"
    val displayHour = when {
        clampedHour == 0 -> 12
        clampedHour > 12 -> clampedHour - 12
        else -> clampedHour
    }
    val paddedMinute = clampedMinute.toString().padStart(2, '0')
    return "$displayHour:$paddedMinute $suffix"
}
