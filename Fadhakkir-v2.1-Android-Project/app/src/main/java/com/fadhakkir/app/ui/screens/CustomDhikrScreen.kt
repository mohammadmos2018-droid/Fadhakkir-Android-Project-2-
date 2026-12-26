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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fadhakkir.app.data.AdhkarData
import com.fadhakkir.app.data.AppSettings
import com.fadhakkir.app.data.NatureSound
import com.fadhakkir.app.ui.components.NatureSoundAndAlertSection

@Composable
fun CustomDhikrScreen(
    settings: AppSettings,
    onSaveCustomDhikr: (
        enabled: Boolean,
        text: String,
        intervalMinutes: Int,
        onlyToday: Boolean,
        vibration: Boolean,
        sound: Boolean,
        silent: Boolean,
        natureSound: NatureSound
    ) -> Unit,
    onPreviewSound: (NatureSound) -> Unit,
    onTestCustomNotification: (
        text: String,
        vibration: Boolean,
        sound: Boolean,
        silent: Boolean,
        natureSound: NatureSound
    ) -> Unit
) {
    var enabled by remember { mutableStateOf(settings.customEnabled) }
    var text by remember { mutableStateOf(settings.customText) }
    var intervalMinutes by remember { mutableIntStateOf(settings.customIntervalMinutes) }
    var intervalInput by remember { mutableStateOf(settings.customIntervalMinutes.toString()) }
    var onlyToday by remember { mutableStateOf(settings.customOnlyToday) }
    var vibration by remember { mutableStateOf(settings.customVibrationEnabled) }
    var sound by remember { mutableStateOf(settings.customSoundEnabled) }
    var silent by remember { mutableStateOf(settings.customSilentMode) }
    var selectedSound by remember { mutableStateOf(settings.customNatureSound) }

    LaunchedEffect(settings) {
        enabled = settings.customEnabled
        text = settings.customText
        intervalMinutes = settings.customIntervalMinutes
        intervalInput = settings.customIntervalMinutes.toString()
        onlyToday = settings.customOnlyToday
        vibration = settings.customVibrationEnabled
        sound = settings.customSoundEnabled
        silent = settings.customSilentMode
        selectedSound = settings.customNatureSound
    }

    val presets = listOf(1, 2, 5, 15, 30, 60, 120)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "الإشعار المخصص",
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تفعيل إشعار الذكر المخصص",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "قناة مستقلة بإعدادات صوت واهتزاز خاصة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = enabled, onCheckedChange = { enabled = it })
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("نص الذكر المخصص") },
                        placeholder = { Text("اكتب ذِكرك أو دعاءك هنا...") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "اقتراحات سريعة:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AdhkarData.customSuggestions) { suggestion ->
                            FilterChip(
                                selected = text == suggestion,
                                onClick = { text = suggestion },
                                label = { Text(suggestion, maxLines = 1) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ذكر واحد فقط لهذا اليوم",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "يُوقف الأذكار الدورية اليوم ويُبقي هذا الذكر وحده طوال اليوم",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = onlyToday, onCheckedChange = { onlyToday = it })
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
                        text = "الفاصل الزمني للتكرار (بدءًا من دقيقة واحدة)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(presets) { mins ->
                            val lbl = when (mins) {
                                1 -> "كل دقيقة"
                                2 -> "كل دقيقتين"
                                60 -> "كل ساعة"
                                120 -> "كل ساعتين"
                                else -> "كل $mins د"
                            }
                            FilterChip(
                                selected = intervalMinutes == mins,
                                onClick = {
                                    intervalMinutes = mins
                                    intervalInput = mins.toString()
                                },
                                label = { Text(lbl) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = intervalInput,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }
                            intervalInput = digits
                            digits.toIntOrNull()?.let { v ->
                                intervalMinutes = v.coerceIn(1, 1440)
                            }
                        },
                        label = { Text("أو أدخل أي عدد دقائق (من ١ إلى ١٤٤٠)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            NatureSoundAndAlertSection(
                title = "إعدادات التنبيه والأصوات الطبيعية",
                vibrationEnabled = vibration,
                soundEnabled = sound,
                silentMode = silent,
                selectedSound = selectedSound,
                onVibrationChange = { v ->
                    vibration = v
                    if (v) silent = false
                    else if (!sound) silent = true
                },
                onSoundChange = { s ->
                    sound = s
                    if (s) {
                        silent = false
                        onPreviewSound(selectedSound)
                    } else if (!vibration) {
                        silent = true
                    }
                },
                onSilentChange = { isSilent ->
                    silent = isSilent
                    if (isSilent) {
                        vibration = false
                        sound = false
                    } else {
                        vibration = true
                        sound = false
                    }
                },
                onSelectSound = { chosen -> selectedSound = chosen },
                onPreviewSound = onPreviewSound
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val finalMinutes = intervalInput.toIntOrNull()?.coerceIn(1, 1440) ?: intervalMinutes
                        onSaveCustomDhikr(
                            enabled,
                            text.trim().ifEmpty { AdhkarData.customSuggestions.first() },
                            finalMinutes,
                            onlyToday,
                            vibration,
                            sound,
                            silent,
                            selectedSound
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("حفظ وجدولة الذكر", style = MaterialTheme.typography.titleSmall)
                }

                OutlinedButton(
                    onClick = {
                        onTestCustomNotification(
                            text.trim().ifEmpty { AdhkarData.customSuggestions.first() },
                            vibration,
                            sound,
                            silent,
                            selectedSound
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.NotificationsActive, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تجربة ذِكرك المخصص الآن", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}
