package com.fadhakkir.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessAlarm
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fadhakkir.app.data.AppSettings
import com.fadhakkir.app.data.AppThemeMode
import com.fadhakkir.app.data.NatureSound
import com.fadhakkir.app.prayer.HijriCalendarHelper
import com.fadhakkir.app.ui.components.NatureSoundAndAlertSection

@Composable
fun SettingsScreen(
    settings: AppSettings,
    hijriDate: HijriCalendarHelper.HijriDate,
    hasNotificationPermission: Boolean,
    hasExactAlarmPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onPinWidgetClick: () -> Unit,
    onUpdatePrayerAlerts: (Boolean) -> Unit,
    onUpdateGeneralNotifications: (
        enabled: Boolean,
        intervalMinutes: Int,
        vibration: Boolean,
        sound: Boolean,
        silent: Boolean,
        natureSound: NatureSound
    ) -> Unit,
    onPreviewSound: (NatureSound) -> Unit,
    onTestGeneralNotification: () -> Unit,
    onUpdateHijriOffset: (Int) -> Unit,
    onUpdateThemeMode: (AppThemeMode) -> Unit
) {
    val periodicPresets = listOf(1, 2, 5, 10, 15, 30, 60, 120, 180)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "الإعدادات",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "أداة الشاشة الرئيسية (Widget)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "تطبيق مصغر تابع لتطبيق فَذَكِّر يظهر على الشاشة الرئيسية ليعرض التاريخ الهجري والمدينة والصلاة القادمة والعداد التنازلي تلقائيًا.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onPinWidgetClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إضافة الأداة للشاشة الرئيسية")
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessAlarm,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "تنبيهات أوقات الصلاة",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "تذكير قبل الأذان بـ ٥ دقائق وإشعار عند دخول وقت الأذان تلقائيًا",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = settings.prayerAlertsEnabled,
                        onCheckedChange = onUpdatePrayerAlerts
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "التذكير الدوري بالأذكار",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "إشعارات الأذكار الدورية، الصلاة على النبي ﷺ فقط يوم الجمعة، وتذكيرات عرفة والعيد",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.periodicEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateGeneralNotifications(
                                    enabled,
                                    settings.periodicIntervalMinutes,
                                    settings.generalVibrationEnabled,
                                    settings.generalSoundEnabled,
                                    settings.generalSilentMode,
                                    settings.generalNatureSound
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(periodicPresets) { mins ->
                            val lbl = when (mins) {
                                1 -> "كل دقيقة"
                                2 -> "كل دقيقتين"
                                60 -> "كل ساعة"
                                120 -> "كل ساعتين"
                                180 -> "كل ٣ ساعات"
                                else -> "كل $mins د"
                            }
                            FilterChip(
                                selected = settings.periodicIntervalMinutes == mins,
                                onClick = {
                                    onUpdateGeneralNotifications(
                                        settings.periodicEnabled,
                                        mins,
                                        settings.generalVibrationEnabled,
                                        settings.generalSoundEnabled,
                                        settings.generalSilentMode,
                                        settings.generalNatureSound
                                    )
                                },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onTestGeneralNotification,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Rounded.NotificationsActive, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تجربة الإشعار الدوري الآن")
                    }
                }
            }
        }

        item {
            NatureSoundAndAlertSection(
                title = "مؤثرات الإشعارات العامة (بشكل عام)",
                vibrationEnabled = settings.generalVibrationEnabled,
                soundEnabled = settings.generalSoundEnabled,
                silentMode = settings.generalSilentMode,
                selectedSound = settings.generalNatureSound,
                onVibrationChange = { v ->
                    val newSilent = !v && !settings.generalSoundEnabled
                    onUpdateGeneralNotifications(
                        settings.periodicEnabled,
                        settings.periodicIntervalMinutes,
                        v,
                        settings.generalSoundEnabled,
                        newSilent,
                        settings.generalNatureSound
                    )
                },
                onSoundChange = { s ->
                    val newSilent = !s && !settings.generalVibrationEnabled
                    if (s) onPreviewSound(settings.generalNatureSound)
                    onUpdateGeneralNotifications(
                        settings.periodicEnabled,
                        settings.periodicIntervalMinutes,
                        settings.generalVibrationEnabled,
                        s,
                        newSilent,
                        settings.generalNatureSound
                    )
                },
                onSilentChange = { isSilent ->
                    val newVib = !isSilent
                    val newSound = false
                    onUpdateGeneralNotifications(
                        settings.periodicEnabled,
                        settings.periodicIntervalMinutes,
                        newVib,
                        newSound,
                        isSilent,
                        settings.generalNatureSound
                    )
                },
                onSelectSound = { chosen ->
                    onUpdateGeneralNotifications(
                        settings.periodicEnabled,
                        settings.periodicIntervalMinutes,
                        settings.generalVibrationEnabled,
                        settings.generalSoundEnabled,
                        settings.generalSilentMode,
                        chosen
                    )
                },
                onPreviewSound = onPreviewSound
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "أذونات التنبيه الدقيق",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!hasNotificationPermission) {
                        Button(
                            onClick = onRequestNotificationPermission,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("تفعيل إذن الإشعارات")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "إذن المنبهات الدقيقة",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (hasExactAlarmPermission) "مفعل — تعمل التذكيرات وتنبيهات الأذان في موعدها بالثانية" else "ضروري لعمل تنبيهات الأذان والتذكيرات بانتظام في الخلفية",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!hasExactAlarmPermission) {
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(onClick = onOpenExactAlarmSettings) {
                                Text("تفعيل")
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ضبط التقويم الهجري (أم القرى)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "التاريخ الحالي: ${hijriDate.formatted()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "إزاحة اليوم (-٣ إلى +٣)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onUpdateHijriOffset(settings.hijriDayOffset - 1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "إنقاص يوم")
                            }
                            Text(
                                text = "${settings.hijriDayOffset}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(onClick = { onUpdateHijriOffset(settings.hijriDayOffset + 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "زيادة يوم")
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "المظهر والوضع الليلي",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onUpdateThemeMode(mode) },
                                label = {
                                    Text(
                                        text = mode.labelAr,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "تطبيق فَذَكِّر — الإصدار ٢.٥",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "مرجعية الأذكار: السنة النبوية الصحيحة (الدرر السنية). يعمل التطبيق محليًا ويدعم هواتف 32 بت و64 بت معًا، مع أداة الشاشة الرئيسية وتنبيهات الأذان وأصوات طبيعية هادئة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
