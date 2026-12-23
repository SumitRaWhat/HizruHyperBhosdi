package com.miunlock.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.miunlock.app.MainActivity
import com.miunlock.app.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Home-screen widget: time left until the daily quota reset. */
class QuotaWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray,
    ) {
        ids.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
    }

    private fun buildViews(context: Context): RemoteViews {
        val now = System.currentTimeMillis()
        val reset = nextQuotaResetMs(now)
        val views = RemoteViews(context.packageName, R.layout.widget_quota)
        views.setTextViewText(R.id.widget_countdown, formatCountdown(reset - now))
        views.setTextViewText(
            R.id.widget_reset_at,
            "Resets " + Instant.ofEpochMilli(reset)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("hh:mm a")),
        )
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.widget_root, pending)
        return views
    }

    companion object {
        /** Next quota reset: 00:00 Beijing time (21:30 IST). */
        fun nextQuotaResetMs(nowMs: Long): Long {
            val zone = ZoneId.of("Asia/Shanghai")
            val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
            var reset = today.atStartOfDay(zone).toInstant().toEpochMilli()
            if (reset <= nowMs) {
                reset = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            }
            return reset
        }

        fun formatCountdown(ms: Long): String {
            val total = ms.coerceAtLeast(0) / 1000
            return "%02d:%02d:%02d".format(
                total / 3600, (total % 3600) / 60, total % 60,
            )
        }
    }
}
