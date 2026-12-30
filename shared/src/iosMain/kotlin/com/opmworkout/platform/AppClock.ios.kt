package com.opmworkout.platform

import com.opmworkout.domain.CalendarDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970

private object IosAppClock : AppClock {
    override fun todayEpochDay(): Long {
        val now = NSDate()
        val calendar = NSCalendar.currentCalendar
        val units = NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay
        val components = calendar.components(units, fromDate = now)
        return CalendarDate.dateToEpochDay(
            year = components.year.toInt(),
            month = components.month.toInt(),
            dayOfMonth = components.day.toInt(),
        )
    }

    override fun currentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()
}

actual fun createPlatformClock(): AppClock = IosAppClock
