package com.opmworkout.platform

import com.opmworkout.domain.DayOfWeek

interface AppClock {
    fun todayEpochDay(): Long
    fun todayDayOfWeek(): DayOfWeek = DayOfWeek.fromEpochDay(todayEpochDay())
    fun currentTimeMillis(): Long
}

class MutableAppClock(
    var epochDay: Long,
    var timeMillis: Long = epochDay * 86_400_000L + 36_000_000L,
) : AppClock {
    override fun todayEpochDay(): Long = epochDay
    override fun currentTimeMillis(): Long = timeMillis
}

expect fun createPlatformClock(): AppClock
