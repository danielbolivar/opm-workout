package com.opmworkout.platform

import java.time.LocalDate

private object AndroidAppClock : AppClock {
    override fun todayEpochDay(): Long = LocalDate.now().toEpochDay()
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
}

actual fun createPlatformClock(): AppClock = AndroidAppClock
