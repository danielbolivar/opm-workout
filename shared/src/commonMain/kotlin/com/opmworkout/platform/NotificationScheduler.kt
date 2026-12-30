package com.opmworkout.platform

interface NotificationScheduler {
    fun hasPermission(): Boolean
    fun requestPermission(onResult: (Boolean) -> Unit)
    fun scheduleDailyReminder(hour: Int, minute: Int)
    fun cancelReminders()
}

object NoOpNotificationScheduler : NotificationScheduler {
    override fun hasPermission(): Boolean = true
    override fun requestPermission(onResult: (Boolean) -> Unit) = onResult(true)
    override fun scheduleDailyReminder(hour: Int, minute: Int) = Unit
    override fun cancelReminders() = Unit
}

expect fun createPlatformNotificationScheduler(): NotificationScheduler
