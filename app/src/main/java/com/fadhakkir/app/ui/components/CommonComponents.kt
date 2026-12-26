package com.fadhakkir.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fadhakkir.app.data.AppSettings
import com.fadhakkir.app.data.CitiesCatalog
import com.fadhakkir.app.data.CityOption
import com.fadhakkir.app.data.NatureSound
import com.fadhakkir.app.prayer.DayPrayerSchedule
import com.fadhakkir.app.prayer.HijriCalendarHelper
import com.fadhakkir.app.prayer.PrayerTimeCalculator
import com.fadhakkir.app.ui.theme.FadhakkirColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PrayerHeroCard(
    settings: AppSettings,
    schedule: DayPrayerSchedule,
    hijriDate: HijriCalendarHelper.HijriDate,
    onCityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            FadhakkirColors.HeroGradStart,
            FadhakkirColors.HeroGradMid,
            FadhakkirColors.HeroGradEnd
        )
    )
    val greeting = remember { PrayerTimeCalculator.greetingForHour() }
    val countdown = PrayerTimeCalculator.formatCountdown(schedule.remainingMillis)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(gradient)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(26.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = size.width * 0.16f
            val cy = size.height * 0.48f
            val rOuter = size.height * 0.44f
            val rInner = rOuter * 0.56f
            val path = Path()
            val points = 16
            for (i in 0 until points) {
                val angle = Math.toRadians(i * (360.0 / points))
                val r = if (i % 2 == 0) rOuter else rInner
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = Color.White.copy(alpha = 0.08f), style = Stroke(width = 2f))
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = rOuter * 1.15f,
                center = Offset(size.width * 0.85f, size.height * 0.85f),
                style = Stroke(width = 2f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        color = FadhakkirColors.GoldAccent.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = hijriDate.formatted(),
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    onClick = onCityClick,
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (settings.isGpsOneTimeLocation) Icons.Rounded.MyLocation else Icons.Rounded.LocationOn,
                            contentDescription = "تغيير المدينة",
                            tint = FadhakkirColors.GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = settings.cityName,
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "الصلاة القادمة",
                        color = Color(0xFFBBD7C9),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = schedule.nextPrayer.type.fullArabicName,
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 23.sp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF2B5443))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = schedule.nextPrayer.formattedArabicTime,
                                color = FadhakkirColors.GoldAccent,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "المتبقي للأذان",
                        color = Color(0xFFBBD7C9),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = countdown,
                            color = FadhakkirColors.GoldAccent,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityAndLocationBottomSheet(
    currentCityName: String,
    isGpsLocation: Boolean,
    isLocating: Boolean,
    onRequestOneTimeLocation: () -> Unit,
    onSelectCity: (CityOption) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    val filteredCities = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) CitiesCatalog.cities
        else CitiesCatalog.cities.filter { it.nameAr.contains(q) || it.countryAr.contains(q) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "تحديد المدينة والموقع",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "اختر موقعك الجغرافي لمرة واحدة أو اختر مدينتك من القائمة",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                onClick = { if (!isLocating) onRequestOneTimeLocation() },
                shape = RoundedCornerShape(18.dp),
                color = FadhakkirColors.EmeraldHighlight,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (isGpsLocation) FadhakkirColors.GoldAccent else FadhakkirColors.MintIcon.copy(alpha = 0.7f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(FadhakkirColors.GoldAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLocating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = FadhakkirColors.GoldAccent
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = FadhakkirColors.GoldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isLocating) "جارٍ التقاط موقعك الحالي لمرة واحدة..." else "موقعي الجغرافي الحالي (لمرة واحدة)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "تحديد مواقيت الصلاة الأقرب إليك فوراً دون تتبع مستمر في الخلفية",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFBBD7C9)
                        )
                    }

                    if (isGpsLocation && !isLocating) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "محدد",
                            tint = FadhakkirColors.GoldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث عن مدينة أو دولة...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredCities, key = { it.id }) { city ->
                    val selected = !isGpsLocation && city.nameAr == currentCityName
                    Surface(
                        onClick = { onSelectCity(city) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = if (selected) {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        } else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = city.nameAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = city.countryAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "محدد",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun natureSoundIcon(sound: NatureSound): ImageVector = when (sound) {
    NatureSound.WATER_DROP -> Icons.Rounded.WaterDrop
    NatureSound.BIRD_CHIRP -> Icons.Rounded.GraphicEq
    NatureSound.WATER_STREAM -> Icons.Rounded.Waves
    NatureSound.SOFT_BREEZE -> Icons.Rounded.Air
}

@Composable
fun NatureSoundAndAlertSection(
    title: String,
    vibrationEnabled: Boolean,
    soundEnabled: Boolean,
    silentMode: Boolean,
    selectedSound: NatureSound,
    onVibrationChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onSilentChange: (Boolean) -> Unit,
    onSelectSound: (NatureSound) -> Unit,
    onPreviewSound: (NatureSound) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "الوضع التلقائي هو الاهتزاز فقط؛ ويمكنك تفعيل صوت طبيعي قصير وهادئ أو جعل الإشعارات صامتة بالكامل.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            AlertToggleRow(
                icon = Icons.Rounded.Vibration,
                title = "الاهتزاز عند الإشعار (تلقائي)",
                subtitle = "تنبيه لطيف بالاهتزاز دون إزعاج",
                checked = vibrationEnabled && !silentMode,
                onCheckedChange = onVibrationChange
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )

            AlertToggleRow(
                icon = Icons.Rounded.VolumeUp,
                title = "تفعيل الصوت الطبيعي (بدون موسيقى)",
                subtitle = if (soundEnabled && !silentMode) "النغمة المختارة: ${selectedSound.titleAr}" else "مطفأ افتراضيًا — فعّله لاختيار صوت من الطبيعة",
                checked = soundEnabled && !silentMode,
                onCheckedChange = onSoundChange
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )

            AlertToggleRow(
                icon = Icons.Rounded.NotificationsOff,
                title = "إيقاف الاهتزاز والصوت (إشعار صامت)",
                subtitle = "تصلك الإشعارات في الشريط فقط دون أي صوت أو اهتزاز",
                checked = silentMode || (!vibrationEnabled && !soundEnabled),
                onCheckedChange = onSilentChange
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "أصوات من الطبيعة (قصيرة وهادئة — بدون موسيقى)",
                style = MaterialTheme.typography.labelLarge,
                color = if (soundEnabled && !silentMode) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NatureSound.entries.forEach { sound ->
                    val isSelected = selectedSound == sound
                    val activeColors = soundEnabled && !silentMode
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isSelected && activeColors -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            isSelected -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                        },
                        border = if (isSelected && activeColors) {
                            BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectSound(sound)
                                onPreviewSound(sound)
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected && activeColors) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = natureSoundIcon(sound),
                                    contentDescription = null,
                                    tint = if (isSelected && activeColors) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sound.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = sound.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "مختار",
                                    tint = if (activeColors) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }

                            IconButton(
                                onClick = { onPreviewSound(sound) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "استماع للصوت",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
