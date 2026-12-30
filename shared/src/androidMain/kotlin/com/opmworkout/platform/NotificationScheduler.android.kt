package com.opmworkout.platform

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.opmworkout.data.WorkoutRepository
import java.time.LocalDate
import java.util.Calendar

internal const val OPM_REMINDER_CHANNEL_ID = "opm_daily_dojo_reminder"
private const val OPM_REMINDER_REQUEST_CODE = 10101
private const val OPM_NOTIFICATION_ID = 10102
private const val EXTRA_HOUR = "extra_reminder_hour"
private const val EXTRA_MINUTE = "extra_reminder_minute"

internal fun ensureReminderChannel(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channel = NotificationChannel(
        OPM_REMINDER_CHANNEL_ID,
        "Daily Hero Training",
        NotificationManager.IMPORTANCE_DEFAULT,
    ).apply {
        description = "Daily reminders for your Pocket Dojo workout and protected rest days."
    }
    manager.createNotificationChannel(channel)
}

internal fun scheduleNextDailyAlarm(context: Context, hour: Int, minute: Int) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val clampedHour = hour.coerceIn(0, 23)
    val clampedMinute = minute.coerceIn(0, 59)

    val trigger = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, clampedHour)
        set(Calendar.MINUTE, clampedMinute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
            add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    val intent = Intent(context, OpmReminderReceiver::class.java).apply {
        putExtra(EXTRA_HOUR, clampedHour)
        putExtra(EXTRA_MINUTE, clampedMinute)
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        OPM_REMINDER_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    alarmManager.cancel(pendingIntent)
    runCatching {
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            trigger.timeInMillis,
            pendingIntent,
        )
    }.onFailure {
        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            trigger.timeInMillis,
            pendingIntent,
        )
    }
}

private class AndroidNotificationScheduler(
    private val context: Context,
) : NotificationScheduler {

    override fun hasPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    override fun requestPermission(onResult: (Boolean) -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || hasPermission()) {
            onResult(hasPermission())
            return
        }
        AndroidPlatformBridge.requestNotificationPermission(onResult)
    }

    override fun scheduleDailyReminder(hour: Int, minute: Int) {
        ensureReminderChannel(context)
        scheduleNextDailyAlarm(context, hour, minute)
    }

    override fun cancelReminders() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, OpmReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            OPM_REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}

/**
 * BroadcastReceiver delivering daily Pocket Dojo reminders and rescheduling the next day's alarm.
 */
class OpmReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AndroidPlatformBridge.init(context)
        val repo = WorkoutRepository(createPlatformKeyValueStorage())
        val persisted = repo.load()
        val prefs = persisted.preferences

        if (!prefs.notificationsEnabled || !prefs.hasCompletedOnboarding) {
            return
        }

        val hour = intent.getIntExtra(EXTRA_HOUR, prefs.reminderHour)
        val minute = intent.getIntExtra(EXTRA_MINUTE, prefs.reminderMinute)

        // Re-arm for tomorrow so daily reminders continue reliably without exact-alarm permission
        scheduleNextDailyAlarm(context, hour, minute)

        val todayEpoch = LocalDate.now().toEpochDay()
        val todayLog = persisted.workoutLogs[todayEpoch]
        if (todayLog != null && todayLog.isFullTrainingCompletion) {
            return
        }

        val isRestDay = persisted.restDaySchedule.isRestDay(todayEpoch)
        val (title, body) = if (isRestDay) {
            "Cozy Rest Day in the Pocket Dojo" to
                "Your streak is protected today. Sip some tea or tap an optional 10-min stretch!"
        } else {
            "Hero Training Ready — Level ${prefs.currentLevel}" to
                "5 balanced pillars are waiting in your Pocket Dojo. Keep your streak burning!"
        }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ensureReminderChannel(context)
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP }
        val contentIntent = launchIntent?.let {
            PendingIntent.getActivity(
                context,
                OPM_NOTIFICATION_ID,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        val notification = NotificationCompat.Builder(context, OPM_REMINDER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .apply {
                if (contentIntent != null) setContentIntent(contentIntent)
            }
            .build()

        try {
            NotificationManagerCompat.from(context).notify(OPM_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission may have been revoked between check and notify
        }
    }
}

/**
 * Restores the daily training alarm after device reboot if notifications are enabled.
 */
class OpmBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        AndroidPlatformBridge.init(context)
        val repo = WorkoutRepository(createPlatformKeyValueStorage())
        val prefs = repo.load().preferences
        if (prefs.hasCompletedOnboarding && prefs.notificationsEnabled) {
            ensureReminderChannel(context)
            scheduleNextDailyAlarm(context, prefs.reminderHour, prefs.reminderMinute)
        }
    }
}

actual fun createPlatformNotificationScheduler(): NotificationScheduler {
    val context = AndroidPlatformBridge.contextOrNull() ?: return NoOpNotificationScheduler
    return AndroidNotificationScheduler(context)
}
