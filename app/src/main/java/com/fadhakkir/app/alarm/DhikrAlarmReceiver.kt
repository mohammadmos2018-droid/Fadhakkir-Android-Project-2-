package com.fadhakkir.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fadhakkir.app.data.AdhkarData
import com.fadhakkir.app.data.SettingsRepository
import com.fadhakkir.app.notification.NotificationHelper
import com.fadhakkir.app.prayer.HijriCalendarHelper
import com.fadhakkir.app.widget.PrayerWidgetProvider

class DhikrAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_TYPE) ?: return
        val repo = SettingsRepository(context)
        val settings = repo.getSettingsSync()

        when (type) {
            AlarmScheduler.TYPE_CUSTOM -> {
                if (settings.customEnabled && settings.customText.isNotBlank()) {
                    NotificationHelper.showDhikrNotification(
                        context = context,
                        settings = settings,
                        isCustom = true,
                        title = "ذِكرك المخصص — فَذَكِّر",
                        body = settings.customText
                    )
                    AlarmScheduler.scheduleIntervalAlarm(
                        context,
                        AlarmScheduler.TYPE_CUSTOM,
                        3102,
                        settings.customIntervalMinutes
                    )
                }
            }

            AlarmScheduler.TYPE_PERIODIC -> {
                if (settings.periodicEnabled && !(settings.customEnabled && settings.customOnlyToday)) {
                    val hijri = HijriCalendarHelper.today(settings.hijriDayOffset)
                    val (title, body) = AdhkarData.pickPeriodicNotification(hijri)
                    NotificationHelper.showDhikrNotification(
                        context = context,
                        settings = settings,
                        isCustom = false,
                        title = title,
                        body = body
                    )
                    AlarmScheduler.scheduleIntervalAlarm(
                        context,
                        AlarmScheduler.TYPE_PERIODIC,
                        3101,
                        settings.periodicIntervalMinutes
                    )
                }
            }

            AlarmScheduler.TYPE_PRAYER_BEFORE -> {
                val prayerName = intent.getStringExtra(AlarmScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
                if (settings.prayerAlertsEnabled) {
                    NotificationHelper.showDhikrNotification(
                        context = context,
                        settings = settings,
                        isCustom = false,
                        title = "اقترب موعد $prayerName",
                        body = "بقي ٥ دقائق على أذان $prayerName — استعد للصلاة",
                        notificationId = NotificationHelper.PRAYER_BEFORE_NOTIF_ID
                    )
                }
                AlarmScheduler.scheduleNextPrayerAlerts(context, settings)
            }

            AlarmScheduler.TYPE_PRAYER_TIME -> {
                val prayerName = intent.getStringExtra(AlarmScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
                if (settings.prayerAlertsEnabled) {
                    NotificationHelper.showDhikrNotification(
                        context = context,
                        settings = settings,
                        isCustom = false,
                        title = "حان الآن موعد $prayerName",
                        body = "حيّ على الصلاة — حان وقت أذان $prayerName في ${settings.cityName}",
                        notificationId = NotificationHelper.PRAYER_TIME_NOTIF_ID
                    )
                }
                AlarmScheduler.scheduleNextPrayerAlerts(context, settings)
                PrayerWidgetProvider.updateAllWidgets(context)
            }
        }
    }
}
