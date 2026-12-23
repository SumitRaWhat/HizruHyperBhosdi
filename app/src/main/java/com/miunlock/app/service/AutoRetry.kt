package com.miunlock.app.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.miunlock.app.MainActivity
import com.miunlock.app.MiUnlockApp
import com.miunlock.app.data.DebugLog
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Auto-retry: after a quota-full result, start the apply service again
 * before the next quota reset (00:00 Beijing). The service itself waits
 * for the exact reset moment, so the alarm fires 30 minutes early.
 *
 * Uses setAlarmClock: exact, survives Doze, no exact-alarm permission
 * needed. The trade-off is the system alarm-clock icon while scheduled.
 */
object AutoRetryScheduler {
    private const val REQUEST_CODE = 6907
    private const val LEAD_MS = 30 * 60_000L

    /** Next quota reset strictly after [fromMs], minus the lead time. */
    fun nextTriggerMs(fromMs: Long = System.currentTimeMillis()): Long {
        val zone = ZoneId.of("Asia/Shanghai")
        var reset = Instant.ofEpochMilli(fromMs).atZone(zone).toLocalDate()
            .plusDays(1).atStartOfDay(zone)
        // If today's reset is still ahead by more than the lead, use it:
        // quota-full before reset means the reset that matters is tonight's.
        val todayReset = Instant.ofEpochMilli(fromMs).atZone(zone).toLocalDate()
            .atStartOfDay(zone).plusDays(1)
        if (todayReset.toInstant().toEpochMilli() - LEAD_MS > fromMs) reset = todayReset
        return reset.toInstant().toEpochMilli() - LEAD_MS
    }

    suspend fun schedule(context: Context): Long {
        val app = context.applicationContext as MiUnlockApp
        val trigger = nextTriggerMs()
        val alarm = context.getSystemService(AlarmManager::class.java)
        val show = PendingIntent.getActivity(
            context, REQUEST_CODE,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        runCatching {
            alarm.setAlarmClock(AlarmManager.AlarmClockInfo(trigger, show), retryIntent(context))
        }.onFailure {
            runCatching {
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, retryIntent(context))
            }
        }
        val settings = app.container.settingsStore.current()
        app.container.settingsStore.save(settings.copy(nextRetryEpochMs = trigger))
        DebugLog.add("Авто-повтор запланирован на ${Instant.ofEpochMilli(trigger)}")
        return trigger
    }

    suspend fun cancel(context: Context) {
        val app = context.applicationContext as MiUnlockApp
        context.getSystemService(AlarmManager::class.java).cancel(retryIntent(context))
        val settings = app.container.settingsStore.current()
        if (settings.nextRetryEpochMs != 0L) {
            app.container.settingsStore.save(settings.copy(nextRetryEpochMs = 0L))
        }
    }

    /** Re-arm after reboot, or fire now if the moment passed while off. */
    suspend fun restore(context: Context) {
        val app = context.applicationContext as MiUnlockApp
        val settings = app.container.settingsStore.current()
        if (!settings.autoRetryNextDay || settings.nextRetryEpochMs == 0L) return
        if (settings.nextRetryEpochMs <= System.currentTimeMillis()) {
            app.container.settingsStore.save(settings.copy(nextRetryEpochMs = 0L))
            UnlockService.start(context)
        } else {
            val alarm = context.getSystemService(AlarmManager::class.java)
            val show = PendingIntent.getActivity(
                context, REQUEST_CODE,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            runCatching {
                alarm.setAlarmClock(
                    AlarmManager.AlarmClockInfo(settings.nextRetryEpochMs, show),
                    retryIntent(context),
                )
            }.onFailure {
                runCatching {
                    alarm.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, settings.nextRetryEpochMs, retryIntent(context),
                    )
                }
            }
        }
    }

    private fun retryIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, REQUEST_CODE,
        Intent(context, AutoRetryReceiver::class.java).setAction(ACTION_AUTO_RETRY),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    const val ACTION_AUTO_RETRY = "com.miunlock.app.AUTO_RETRY"
}

class AutoRetryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != AutoRetryScheduler.ACTION_AUTO_RETRY) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as MiUnlockApp
                val settings = app.container.settingsStore.current()
                if (settings.autoRetryNextDay) {
                    app.container.settingsStore.save(settings.copy(nextRetryEpochMs = 0L))
                    UnlockService.start(context)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
