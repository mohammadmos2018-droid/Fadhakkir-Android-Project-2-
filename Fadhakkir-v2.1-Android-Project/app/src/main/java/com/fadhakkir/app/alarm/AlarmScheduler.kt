package com.fadhakkir.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.fadhakkir.app.data.AppSettings
import com.fadhakkir.app.prayer.PrayerTimeCalculator
import com.fadhakkir.app.widget.PrayerWidgetProvider

object AlarmScheduler {

    const val EXTRA_ALARM_TYPE = "extra_alarm_type"
    const val TYPE_PERIODIC = "periodic"
    const val TYPE_CUSTOM = "custom"

    private const val REQ_PERIODIC = 3101
    private const val REQ_CUSTOM = 3102
    private const val REQ_WIDGET = 3103

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    fun rescheduleAll(context: Context, settings: AppSettings) {
        if (settings.periodicEnabled && !(settings.customEnabled && settings.customOnlyToday)) {
            scheduleIntervalAlarm(context, TYPE_PERIODIC, REQ_PERIODIC, settings.periodicIntervalMinutes)
        } else {
            cancelAlarm(context, TYPE_PERIODIC, REQ_PERIODIC)
        }

        if (settings.customEnabled && settings.customText.isNotBlank()) {
            scheduleIntervalAlarm(context, TYPE_CUSTOM, REQ_CUSTOM, settings.customIntervalMinutes)
        } else {
            cancelAlarm(context, TYPE_CUSTOM, REQ_CUSTOM)
        }

        scheduleNextPrayerWidgetRefresh(context, settings)
    }

    fun scheduleIntervalAlarm(context: Context, type: String, reqCode: Int, intervalMinutes: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = System.currentTimeMillis() + intervalMinutes.coerceIn(1, 1440) * 60_000L
        val pi = buildPendingIntent(context, type, reqCode)
        scheduleSafe(am, triggerAt, pi)
    }

    fun scheduleNextPrayerWidgetRefresh(context: Context, settings: AppSettings) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val schedule = PrayerTimeCalculator.calculateSchedule(settings)
        val triggerAt = schedule.nextPrayer.epochMillis + 5_000L
        val intent = Intent(context, PrayerWidgetProvider::class.java).apply {
            action = PrayerWidgetProvider.ACTION_WIDGET_REFRESH
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_WIDGET,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleSafe(am, triggerAt, pi)
    }

    private fun cancelAlarm(context: Context, type: String, reqCode: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(buildPendingIntent(context, type, reqCode))
    }

    private fun buildPendingIntent(context: Context, type: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, DhikrAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_TYPE, type)
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun scheduleSafe(am: AlarmManager, triggerAtMillis: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                }
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }
}
