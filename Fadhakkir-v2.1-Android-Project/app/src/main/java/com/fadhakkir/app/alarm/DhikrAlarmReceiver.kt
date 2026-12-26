package com.fadhakkir.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fadhakkir.app.data.AdhkarData
import com.fadhakkir.app.data.SettingsRepository
import com.fadhakkir.app.notification.NotificationHelper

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
                    val dhikr = AdhkarData.periodicPool.random()
                    NotificationHelper.showDhikrNotification(
                        context = context,
                        settings = settings,
                        isCustom = false,
                        title = "فَذَكِّر — تذكير بذكر الله",
                        body = dhikr
                    )
                    AlarmScheduler.scheduleIntervalAlarm(
                        context,
                        AlarmScheduler.TYPE_PERIODIC,
                        3101,
                        settings.periodicIntervalMinutes
                    )
                }
            }
        }
    }
}
