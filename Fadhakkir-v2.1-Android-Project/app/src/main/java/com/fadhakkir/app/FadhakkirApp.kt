package com.fadhakkir.app

import android.app.Application
import com.fadhakkir.app.alarm.AlarmScheduler
import com.fadhakkir.app.data.SettingsRepository
import com.fadhakkir.app.notification.NotificationHelper
import com.fadhakkir.app.widget.PrayerWidgetProvider

class FadhakkirApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureDefaultChannels(this)
        val settings = SettingsRepository(this).getSettingsSync()
        AlarmScheduler.rescheduleAll(this, settings)
        PrayerWidgetProvider.updateAllWidgets(this)
    }
}
