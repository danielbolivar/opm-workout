package com.opmworkout.platform

import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

private object IosNotificationScheduler : NotificationScheduler {
    private const val REMINDER_ID = "com.opmworkout.daily_reminder"
    private var cachedAuthorized: Boolean = false

    init {
        refreshAuthorizationState()
    }

    private fun refreshAuthorizationState() {
        UNUserNotificationCenter.currentNotificationCenter()
            .getNotificationSettingsWithCompletionHandler { settings ->
                val status = settings?.authorizationStatus
                cachedAuthorized = status == UNAuthorizationStatusAuthorized ||
                    status == UNAuthorizationStatusProvisional
            }
    }

    override fun hasPermission(): Boolean {
        refreshAuthorizationState()
        return cachedAuthorized
    }

    override fun requestPermission(onResult: (Boolean) -> Unit) {
        val options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
        UNUserNotificationCenter.currentNotificationCenter()
            .requestAuthorizationWithOptions(options) { granted, _ ->
                cachedAuthorized = granted
                onResult(granted)
            }
    }

    override fun scheduleDailyReminder(hour: Int, minute: Int) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removePendingNotificationRequestsWithIdentifiers(listOf(REMINDER_ID))

        val content = UNMutableNotificationContent().apply {
            setTitle("Pocket Dojo Training Ready")
            setBody("Your 5 balanced pillars (or cozy protected rest day) are waiting in Z-City.")
            setSound(UNNotificationSound.defaultSound)
        }

        val components = NSDateComponents().apply {
            setHour(hour.coerceIn(0, 23).toLong())
            setMinute(minute.coerceIn(0, 59).toLong())
        }

        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
            dateComponents = components,
            repeats = true,
        )

        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = REMINDER_ID,
            content = content,
            trigger = trigger,
        )

        center.addNotificationRequest(request) { _ -> }
    }

    override fun cancelReminders() {
        UNUserNotificationCenter.currentNotificationCenter()
            .removePendingNotificationRequestsWithIdentifiers(listOf(REMINDER_ID))
    }
}

actual fun createPlatformNotificationScheduler(): NotificationScheduler = IosNotificationScheduler
