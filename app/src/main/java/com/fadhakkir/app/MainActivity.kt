package com.fadhakkir.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import com.fadhakkir.app.alarm.AlarmScheduler
import com.fadhakkir.app.data.AdhkarData
import com.fadhakkir.app.data.SettingsRepository
import com.fadhakkir.app.location.OneTimeLocationProvider
import com.fadhakkir.app.notification.NatureSoundPlayer
import com.fadhakkir.app.notification.NotificationHelper
import com.fadhakkir.app.prayer.HijriCalendarHelper
import com.fadhakkir.app.prayer.PrayerTimeCalculator
import com.fadhakkir.app.ui.components.CityAndLocationBottomSheet
import com.fadhakkir.app.ui.screens.AdhkarScreen
import com.fadhakkir.app.ui.screens.CustomDhikrScreen
import com.fadhakkir.app.ui.screens.HomeScreen
import com.fadhakkir.app.ui.screens.PrayerTimesScreen
import com.fadhakkir.app.ui.screens.SettingsScreen
import com.fadhakkir.app.ui.theme.FadhakkirTheme
import com.fadhakkir.app.widget.PrayerWidgetProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FadhakkirRoot()
        }
    }

    override fun onStop() {
        super.onStop()
        NatureSoundPlayer.stop()
    }
}

private enum class NavTab(val labelAr: String, val icon: ImageVector) {
    HOME("الرئيسية", Icons.Rounded.Home),
    ADHKAR("الأذكار", Icons.Rounded.MenuBook),
    PRAYER("المواقيت", Icons.Rounded.AccessTime),
    CUSTOM("مخصص", Icons.Rounded.NotificationsActive),
    SETTINGS("الإعدادات", Icons.Rounded.Tune)
}

@Composable
private fun FadhakkirRoot() {
    val context = LocalContext.current
    val repo = remember(context) { SettingsRepository(context) }
    val settings by repo.settingsFlow.collectAsState(initial = remember { repo.getSettingsSync() })
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCitySheet by remember { mutableStateOf(false) }
    var isLocating by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    var hasNotifPerm by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }
    var hasExactAlarmPerm by remember { mutableStateOf(AlarmScheduler.canScheduleExactAlarms(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    DisposableEffect(Unit) {
        onDispose { NatureSoundPlayer.stop() }
    }

    fun executeLocationFetch() {
        scope.launch {
            isLocating = true
            val res = OneTimeLocationProvider.fetchSingleLocation(context)
            isLocating = false
            res.onSuccess { loc ->
                repo.saveOneTimeGpsLocation(
                    cityName = loc.cityName,
                    countryName = loc.countryName,
                    latitude = loc.latitude,
                    longitude = loc.longitude
                )
                AlarmScheduler.rescheduleAll(context, repo.getSettingsSync())
                PrayerWidgetProvider.updateAllWidgets(context)
                showCitySheet = false
                snackbarHostState.showSnackbar("تم تحديد موقعك (${loc.cityName}) وتحديث المواقيت")
            }.onFailure { err ->
                snackbarHostState.showSnackbar(err.message ?: "تعذر تحديد الموقع الجغرافي حاليًا")
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) {
            executeLocationFetch()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("لم يتم منح إذن الموقع؛ يمكنك اختيار مدينتك يدويًا من القائمة")
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        if (!granted) {
            scope.launch { snackbarHostState.showSnackbar("يرجى تفعيل إذن الإشعارات لتصلك تذكيرات الأذكار والأذان") }
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        AlarmScheduler.rescheduleAll(context, repo.getSettingsSync())
        PrayerWidgetProvider.updateAllWidgets(context)
    }

    val schedule = remember(settings, nowMillis) {
        PrayerTimeCalculator.calculateSchedule(settings, nowMillis)
    }
    val hijriDate = remember(settings.hijriDayOffset, nowMillis / 60000L) {
        HijriCalendarHelper.today(settings.hijriDayOffset)
    }

    fun triggerPinWidget() {
        val ok = PrayerWidgetProvider.requestPinWidget(context)
        scope.launch {
            if (ok) {
                snackbarHostState.showSnackbar("اختر «إضافة» لتثبيت أداة فَذَكِّر على الشاشة الرئيسية")
            } else {
                snackbarHostState.showSnackbar("لإضافة الأداة: اضغط مطولًا على الشاشة الرئيسية ← الأدوات المصغرة (Widgets) ← فَذَكِّر")
            }
        }
    }

    FadhakkirTheme(themeMode = settings.themeMode) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        NavTab.entries.forEachIndexed { index, tab ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = {
                                    selectedTab = index
                                    hasExactAlarmPerm = AlarmScheduler.canScheduleExactAlarms(context)
                                },
                                icon = {
                                    Icon(imageVector = tab.icon, contentDescription = tab.labelAr)
                                },
                                label = { Text(tab.labelAr, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (NavTab.entries[selectedTab]) {
                        NavTab.HOME -> HomeScreen(
                            settings = settings,
                            schedule = schedule,
                            hijriDate = hijriDate,
                            onOpenCityPicker = { showCitySheet = true },
                            onOpenCustomTab = { selectedTab = NavTab.CUSTOM.ordinal }
                        )

                        NavTab.ADHKAR -> AdhkarScreen()

                        NavTab.PRAYER -> PrayerTimesScreen(
                            settings = settings,
                            schedule = schedule,
                            onChangeCityClick = { showCitySheet = true },
                            onOffsetChange = { type, delta ->
                                scope.launch {
                                    repo.updatePrayerOffset(type, delta)
                                    AlarmScheduler.rescheduleAll(context, repo.getSettingsSync())
                                    PrayerWidgetProvider.updateAllWidgets(context)
                                }
                            },
                            onResetOffsets = {
                                scope.launch {
                                    repo.resetAllPrayerOffsets()
                                    AlarmScheduler.rescheduleAll(context, repo.getSettingsSync())
                                    PrayerWidgetProvider.updateAllWidgets(context)
                                    snackbarHostState.showSnackbar("تم تصفير جميع الإزاحات اليدوية")
                                }
                            }
                        )

                        NavTab.CUSTOM -> CustomDhikrScreen(
                            settings = settings,
                            onSaveCustomDhikr = { en, txt, mins, onlyToday, vib, snd, silent, nature ->
                                scope.launch {
                                    repo.updateCustomDhikr(en, txt, mins, onlyToday, vib, snd, silent, nature)
                                    val updated = repo.getSettingsSync()
                                    AlarmScheduler.rescheduleAll(context, updated)
                                    snackbarHostState.showSnackbar(
                                        if (en) "تم الحفظ وجدولة الذكر المخصص كل $mins دقيقة"
                                        else "تم حفظ إعدادات الذكر المخصص"
                                    )
                                }
                            },
                            onPreviewSound = { sound -> NatureSoundPlayer.playPreview(context, sound) },
                            onTestCustomNotification = { txt, vib, snd, silent, nature ->
                                val previewSettings = settings.copy(
                                    customVibrationEnabled = if (silent) false else vib,
                                    customSoundEnabled = if (silent) false else snd,
                                    customSilentMode = silent,
                                    customNatureSound = nature
                                )
                                NotificationHelper.showDhikrNotification(
                                    context = context,
                                    settings = previewSettings,
                                    isCustom = true,
                                    title = "ذِكرك المخصص — فَذَكِّر",
                                    body = txt
                                )
                                scope.launch {
                                    val modeText = when {
                                        silent || (!vib && !snd) -> "صامت بدون صوت أو اهتزاز"
                                        snd && vib -> "صوت ${nature.titleAr} + اهتزاز"
                                        snd -> "صوت ${nature.titleAr}"
                                        else -> "اهتزاز فقط"
                                    }
                                    snackbarHostState.showSnackbar("تم إرسال إشعار تجريبي ($modeText)")
                                }
                            }
                        )

                        NavTab.SETTINGS -> SettingsScreen(
                            settings = settings,
                            hijriDate = hijriDate,
                            hasNotificationPermission = hasNotifPerm,
                            hasExactAlarmPermission = hasExactAlarmPerm,
                            onRequestNotificationPermission = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            onOpenExactAlarmSettings = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    runCatching {
                                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    }
                                }
                            },
                            onPinWidgetClick = { triggerPinWidget() },
                            onUpdatePrayerAlerts = { enabled ->
                                scope.launch {
                                    repo.updatePrayerAlertsEnabled(enabled)
                                    AlarmScheduler.rescheduleAll(context, repo.getSettingsSync())
                                    snackbarHostState.showSnackbar(
                                        if (enabled) "تم تفعيل تنبيهات الصلاة (قبل الأذان بـ ٥ دقائق وعند الأذان)"
                                        else "تم إيقاف تنبيهات أوقات الصلاة"
                                    )
                                }
                            },
                            onUpdateGeneralNotifications = { en, mins, vib, snd, silent, nature ->
                                scope.launch {
                                    repo.updateGeneralNotifications(en, mins, vib, snd, silent, nature)
                                    AlarmScheduler.rescheduleAll(context, repo.getSettingsSync())
                                }
                            },
                            onPreviewSound = { sound -> NatureSoundPlayer.playPreview(context, sound) },
                            onTestGeneralNotification = {
                                val (title, body) = AdhkarData.pickPeriodicNotification(hijriDate)
                                NotificationHelper.showDhikrNotification(
                                    context = context,
                                    settings = settings,
                                    isCustom = false,
                                    title = title,
                                    body = body
                                )
                                scope.launch {
                                    snackbarHostState.showSnackbar("تم إرسال إشعار دوري تجريبي حسب إعداداتك")
                                }
                            },
                            onUpdateHijriOffset = { offset ->
                                scope.launch {
                                    repo.updateHijriOffset(offset)
                                    PrayerWidgetProvider.updateAllWidgets(context)
                                }
                            },
                            onUpdateThemeMode = { mode ->
                                scope.launch { repo.updateThemeMode(mode) }
                            }
                        )
                    }
                }
            }

            if (showCitySheet) {
                CityAndLocationBottomSheet(
                    currentCityName = settings.cityName,
                    isGpsLocation = settings.isGpsOneTimeLocation,
                    isLocating = isLocating,
                    onRequestOneTimeLocation = {
                        if (OneTimeLocationProvider.hasLocationPermission(context)) {
                            executeLocationFetch()
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        }
                    },
                    onSelectCity = { city ->
                        scope.launch {
                            repo.selectCity(city)
                            AlarmScheduler.rescheduleAll(context, repo.getSettingsSync())
                            PrayerWidgetProvider.updateAllWidgets(context)
                            showCitySheet = false
                            snackbarHostState.showSnackbar("تم تغيير المدينة إلى ${city.nameAr}")
                        }
                    },
                    onDismiss = { if (!isLocating) showCitySheet = false }
                )
            }
        }
    }
}
