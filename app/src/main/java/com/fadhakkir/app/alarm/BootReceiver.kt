package com.fadhakkir.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fadhakkir.app.data.SettingsRepository
import com.fadhakkir.app.widget.PrayerWidgetProvider

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val settings = SettingsRepository(context).getSettingsSync()
            AlarmScheduler.rescheduleAll(context, settings)
            PrayerWidgetProvider.updateAllWidgets(context)
        }
    }
}
