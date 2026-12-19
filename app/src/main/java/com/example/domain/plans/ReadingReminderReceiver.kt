package com.example.domain.plans

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.widget.OriaVerseWidgetProvider
import java.util.Calendar

data class DailyVerseReminderConfig(
    val enabled: Boolean = false,
    val hour: Int = 7,
    val minute: Int = 30
) {
    val formattedTime: String
        get() = String.format("%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
}

object DailyVerseReminderPrefs {
    private const val PREFS_NAME = "oria_daily_reminder_prefs"
    private const val KEY_ENABLED = "daily_verse_enabled"
    private const val KEY_HOUR = "daily_verse_hour"
    private const val KEY_MINUTE = "daily_verse_minute"

    fun read(context: Context): DailyVerseReminderConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return DailyVerseReminderConfig(
            enabled = prefs.getBoolean(KEY_ENABLED, false),
            hour = prefs.getInt(KEY_HOUR, 7).coerceIn(0, 23),
            minute = prefs.getInt(KEY_MINUTE, 30).coerceIn(0, 59)
        )
    }

    fun write(context: Context, config: DailyVerseReminderConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_ENABLED, config.enabled)
            .putInt(KEY_HOUR, config.hour.coerceIn(0, 23))
            .putInt(KEY_MINUTE, config.minute.coerceIn(0, 59))
            .apply()
    }
}

object ReadingReminderScheduler {
    private const val CHANNEL_ID = "oria_reading_reminders"
    const val DAILY_VERSE_ID = "oria_daily_verse"

    fun scheduleDailyReminder(
        context: Context,
        planId: String,
        planTitle: String,
        hour: Int,
        minute: Int
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReadingReminderReceiver::class.java).apply {
            putExtra("plan_id", planId)
            putExtra("plan_title", planTitle)
            putExtra("is_daily_verse", planId == DAILY_VERSE_ID)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            planId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    fun scheduleDailyVerse(context: Context, hour: Int, minute: Int) {
        scheduleDailyReminder(
            context = context,
            planId = DAILY_VERSE_ID,
            planTitle = "Daily Verse",
            hour = hour,
            minute = minute
        )
    }

    fun cancelDailyVerse(context: Context) = cancelReminder(context, DAILY_VERSE_ID)

    fun cancelReminder(context: Context, planId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReadingReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            planId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(pi)
        pi.cancel()
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Verse & Reading Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Gentle daily Verse of the Day and reading plan reminders from ORIA."
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun areNotificationsEnabled(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun createChannelSettingsIntent(context: Context): Intent {
        ensureChannel(context)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                putExtra(Settings.EXTRA_CHANNEL_ID, CHANNEL_ID)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
    }

    /**
     * Posts a real local Daily Verse notification immediately. Returns true if dispatched,
     * false if notification permission is denied/revoked.
     */
    fun sendTestNotification(context: Context): Boolean {
        ensureChannel(context)
        val daily = OriaVerseWidgetProvider.verseForDayOfYear(Calendar.getInstance().get(Calendar.DAY_OF_YEAR))
        val deepLink = Uri.parse("oria://bible/${daily.usfmCode}/${daily.chapter}/${daily.verse}")
        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = deepLink
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            DAILY_VERSE_ID.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("ORIA · ${daily.reference} (${daily.translationCode})")
            .setContentText("\"${daily.text}\"")
            .setStyle(NotificationCompat.BigTextStyle().bigText("\"${daily.text}\""))
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(DAILY_VERSE_ID.hashCode(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    const val CHANNEL = CHANNEL_ID
}

class ReadingReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val isDailyVerse = intent.getBooleanExtra("is_daily_verse", false)
        if (isDailyVerse) {
            ReadingReminderScheduler.sendTestNotification(context)
            return
        }
        val planTitle = intent.getStringExtra("plan_title") ?: "Daily Scripture Reading"
        val planId = intent.getStringExtra("plan_id") ?: "oria_plan"
        ReadingReminderScheduler.ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReadingReminderScheduler.CHANNEL)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("ORIA · $planTitle")
            .setContentText("Your daily Scripture reading is ready offline.")
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(planId.hashCode(), notification)
        } catch (_: SecurityException) {
            // Ignored gracefully if POST_NOTIFICATIONS was revoked after scheduling
        }
    }
}
