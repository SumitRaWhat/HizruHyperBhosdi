package com.miunlock.app.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.miunlock.app.MainActivity
import com.miunlock.app.MiUnlockApp
import com.miunlock.app.R
import com.miunlock.app.data.DebugLog
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Quota reminder: a notification 10 minutes before the daily quota
 * reset (00:00 Beijing time = 21:30 IST), so the user can open the
 * app, sign in and tap Start in time. Re-arms itself for the next
 * day after firing, and on boot. Toggle lives in Settings.
 */
object QuotaReminderScheduler {
    const val CHANNEL = "quota_reminder"
    private const val REQUEST_CODE = 6911
    private const val NOTIFICATION_ID = 6912
    private const val LEAD_MS = 10 * 60_000L

    /** Next reminder moment strictly after [fromMs]: reset minus 10 min. */
    fun nextTriggerMs(fromMs: Long = System.currentTimeMillis()): Long {
        val zone = ZoneId.of("Asia/Shanghai")
        val todayReset = Instant.ofEpochMilli(fromMs).atZone(zone).toLocalDate()
            .plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val trigger = todayReset - LEAD_MS
        return if (trigger > fromMs) trigger else trigger + 24 * 3_600_000L
    }

    fun schedule(context: Context) {
        // Never let a reminder crash the app: some OEM builds (HyperOS
        // included) throw SecurityException from setAlarmClock even
        // though stock Android exempts it. Fall back to an inexact
        // alarm, and give up quietly if even that is refused.
        runCatching {
            val trigger = nextTriggerMs()
            val alarm = context.getSystemService(AlarmManager::class.java)
            val show = PendingIntent.getActivity(
                context, REQUEST_CODE,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            runCatching {
                alarm.setAlarmClock(
                    AlarmManager.AlarmClockInfo(trigger, show), reminderIntent(context),
                )
            }.onFailure {
                alarm.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, trigger, reminderIntent(context),
                )
            }
            DebugLog.add("Quota reminder scheduled for ${Instant.ofEpochMilli(trigger)}")
        }.onFailure {
            runCatching { DebugLog.add("Quota reminder not scheduled: ${it.message}") }
        }
    }

    fun cancel(context: Context) {
        runCatching {
            context.getSystemService(AlarmManager::class.java).cancel(reminderIntent(context))
        }
    }

    /** Schedule or cancel to match the stored toggle. */
    suspend fun sync(context: Context) {
        runCatching {
            val app = context.applicationContext as MiUnlockApp
            if (app.container.settingsStore.current().quotaReminder) {
                schedule(context)
            } else {
                cancel(context)
            }
        }
    }

    fun showNotification(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL, "Quota reminder", NotificationManager.IMPORTANCE_HIGH,
                ).apply { description = "10 minutes before the quota reset" },
            )
        }
        val open = PendingIntent.getActivity(
            context, REQUEST_CODE,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Quota resets in 10 minutes")
            .setContentText(
                "Open HizruQuotaUnlock, sign in and tap Start before 9:30 PM IST.",
            )
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        runCatching { manager.notify(NOTIFICATION_ID, notification) }
    }

    private fun reminderIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, REQUEST_CODE,
        Intent(context, QuotaReminderReceiver::class.java).setAction(ACTION_QUOTA_REMINDER),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    const val ACTION_QUOTA_REMINDER = "com.miunlock.app.QUOTA_REMINDER"
}

class QuotaReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != QuotaReminderScheduler.ACTION_QUOTA_REMINDER) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as MiUnlockApp
                val settings = app.container.settingsStore.current()
                if (settings.quotaReminder) {
                    if (settings.statusNotifications) {
                        QuotaReminderScheduler.showNotification(context)
                    }
                    // Arm tomorrow's reminder.
                    QuotaReminderScheduler.schedule(context)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
