package com.fadhakkir.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.widget.RemoteViews
import com.fadhakkir.app.MainActivity
import com.fadhakkir.app.R
import com.fadhakkir.app.alarm.AlarmScheduler
import com.fadhakkir.app.data.SettingsRepository
import com.fadhakkir.app.prayer.HijriCalendarHelper
import com.fadhakkir.app.prayer.PrayerTimeCalculator

class PrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
        val settings = SettingsRepository(context).getSettingsSync()
        AlarmScheduler.scheduleNextPrayerWidgetRefresh(context, settings)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_WIDGET_REFRESH) {
            updateAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_WIDGET_REFRESH = "com.fadhakkir.app.ACTION_WIDGET_REFRESH"

        fun updateAllWidgets(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val cn = ComponentName(context, PrayerWidgetProvider::class.java)
            val ids = mgr.getAppWidgetIds(cn)
            if (ids.isNotEmpty()) {
                for (id in ids) {
                    updateSingleWidget(context, mgr, id)
                }
                val settings = SettingsRepository(context).getSettingsSync()
                AlarmScheduler.scheduleNextPrayerWidgetRefresh(context, settings)
            }
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val mgr = AppWidgetManager.getInstance(context)
            if (!mgr.isRequestPinAppWidgetSupported) return false
            val cn = ComponentName(context, PrayerWidgetProvider::class.java)
            return mgr.requestPinAppWidget(cn, null, null)
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val settings = SettingsRepository(context).getSettingsSync()
            val schedule = PrayerTimeCalculator.calculateSchedule(settings)
            val hijri = HijriCalendarHelper.today(settings.hijriDayOffset)
            val greeting = PrayerTimeCalculator.greetingForHour()

            val views = RemoteViews(context.packageName, R.layout.widget_prayer_card)
            views.setTextViewText(R.id.widget_greeting, greeting)
            views.setTextViewText(R.id.widget_hijri_date, hijri.formatted())
            views.setTextViewText(R.id.widget_city_name, settings.cityName)
            views.setTextViewText(R.id.widget_next_prayer_name, schedule.nextPrayer.type.fullArabicName)
            views.setTextViewText(R.id.widget_next_prayer_time, schedule.nextPrayer.formattedArabicTime)

            val targetElapsedBase = SystemClock.elapsedRealtime() + schedule.remainingMillis
            views.setChronometer(R.id.widget_countdown, targetElapsedBase, "%s", true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                views.setChronometerCountDown(R.id.widget_countdown, true)
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
