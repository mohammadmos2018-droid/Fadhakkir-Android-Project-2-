package com.fadhakkir.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fadhakkir_settings_v21")

class SettingsRepository(private val context: Context) {

    private val syncPrefs: SharedPreferences =
        context.getSharedPreferences("fadhakkir_sync_prefs_v21", Context.MODE_PRIVATE)

    private object Keys {
        val CITY_NAME = stringPreferencesKey("city_name")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val FAJR_ANGLE = doublePreferencesKey("fajr_angle")
        val ISHA_ANGLE = doublePreferencesKey("isha_angle")
        val ISHA_MINUTES = intPreferencesKey("isha_minutes")
        val IS_GPS_LOCATION = booleanPreferencesKey("is_gps_location")

        val FAJR_OFFSET = intPreferencesKey("fajr_offset")
        val DHUHR_OFFSET = intPreferencesKey("dhuhr_offset")
        val ASR_OFFSET = intPreferencesKey("asr_offset")
        val MAGHRIB_OFFSET = intPreferencesKey("maghrib_offset")
        val ISHA_OFFSET = intPreferencesKey("isha_offset")

        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PRAYER_ALERTS_ENABLED = booleanPreferencesKey("prayer_alerts_enabled")

        val PERIODIC_ENABLED = booleanPreferencesKey("periodic_enabled")
        val PERIODIC_INTERVAL = intPreferencesKey("periodic_interval")
        val GENERAL_VIBRATION = booleanPreferencesKey("general_vibration")
        val GENERAL_SOUND = booleanPreferencesKey("general_sound")
        val GENERAL_SILENT = booleanPreferencesKey("general_silent")
        val GENERAL_NATURE_SOUND = stringPreferencesKey("general_nature_sound")

        val CUSTOM_ENABLED = booleanPreferencesKey("custom_enabled")
        val CUSTOM_TEXT = stringPreferencesKey("custom_text")
        val CUSTOM_INTERVAL = intPreferencesKey("custom_interval")
        val CUSTOM_ONLY_TODAY = booleanPreferencesKey("custom_only_today")
        val CUSTOM_VIBRATION = booleanPreferencesKey("custom_vibration")
        val CUSTOM_SOUND = booleanPreferencesKey("custom_sound")
        val CUSTOM_SILENT = booleanPreferencesKey("custom_silent")
        val CUSTOM_NATURE_SOUND = stringPreferencesKey("custom_nature_sound")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { p ->
        val settings = AppSettings(
            cityName = p[Keys.CITY_NAME] ?: CitiesCatalog.defaultCity.nameAr,
            countryName = p[Keys.COUNTRY_NAME] ?: CitiesCatalog.defaultCity.countryAr,
            latitude = p[Keys.LATITUDE] ?: CitiesCatalog.defaultCity.latitude,
            longitude = p[Keys.LONGITUDE] ?: CitiesCatalog.defaultCity.longitude,
            fajrAngle = p[Keys.FAJR_ANGLE] ?: CitiesCatalog.defaultCity.fajrAngle,
            ishaAngle = p[Keys.ISHA_ANGLE] ?: CitiesCatalog.defaultCity.ishaAngle,
            ishaMinutesAfterMaghrib = p[Keys.ISHA_MINUTES] ?: 0,
            isGpsOneTimeLocation = p[Keys.IS_GPS_LOCATION] ?: false,

            fajrOffset = p[Keys.FAJR_OFFSET] ?: 0,
            dhuhrOffset = p[Keys.DHUHR_OFFSET] ?: 0,
            asrOffset = p[Keys.ASR_OFFSET] ?: 0,
            maghribOffset = p[Keys.MAGHRIB_OFFSET] ?: 0,
            ishaOffset = p[Keys.ISHA_OFFSET] ?: 0,

            hijriDayOffset = p[Keys.HIJRI_OFFSET] ?: 0,
            themeMode = AppThemeMode.fromKey(p[Keys.THEME_MODE]),
            prayerAlertsEnabled = p[Keys.PRAYER_ALERTS_ENABLED] ?: true,

            periodicEnabled = p[Keys.PERIODIC_ENABLED] ?: true,
            periodicIntervalMinutes = p[Keys.PERIODIC_INTERVAL] ?: 60,
            generalVibrationEnabled = p[Keys.GENERAL_VIBRATION] ?: true,
            generalSoundEnabled = p[Keys.GENERAL_SOUND] ?: false,
            generalSilentMode = p[Keys.GENERAL_SILENT] ?: false,
            generalNatureSound = NatureSound.fromKey(p[Keys.GENERAL_NATURE_SOUND]),

            customEnabled = p[Keys.CUSTOM_ENABLED] ?: false,
            customText = p[Keys.CUSTOM_TEXT] ?: "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            customIntervalMinutes = p[Keys.CUSTOM_INTERVAL] ?: 30,
            customOnlyToday = p[Keys.CUSTOM_ONLY_TODAY] ?: false,
            customVibrationEnabled = p[Keys.CUSTOM_VIBRATION] ?: true,
            customSoundEnabled = p[Keys.CUSTOM_SOUND] ?: false,
            customSilentMode = p[Keys.CUSTOM_SILENT] ?: false,
            customNatureSound = NatureSound.fromKey(p[Keys.CUSTOM_NATURE_SOUND])
        )
        mirrorToSyncPrefs(settings)
        settings
    }

    fun getSettingsSync(): AppSettings {
        val sp = syncPrefs
        return AppSettings(
            cityName = sp.getString("city_name", CitiesCatalog.defaultCity.nameAr) ?: CitiesCatalog.defaultCity.nameAr,
            countryName = sp.getString("country_name", CitiesCatalog.defaultCity.countryAr) ?: CitiesCatalog.defaultCity.countryAr,
            latitude = sp.getFloat("latitude", CitiesCatalog.defaultCity.latitude.toFloat()).toDouble(),
            longitude = sp.getFloat("longitude", CitiesCatalog.defaultCity.longitude.toFloat()).toDouble(),
            fajrAngle = sp.getFloat("fajr_angle", CitiesCatalog.defaultCity.fajrAngle.toFloat()).toDouble(),
            ishaAngle = sp.getFloat("isha_angle", CitiesCatalog.defaultCity.ishaAngle.toFloat()).toDouble(),
            ishaMinutesAfterMaghrib = sp.getInt("isha_minutes", 0),
            isGpsOneTimeLocation = sp.getBoolean("is_gps_location", false),
            fajrOffset = sp.getInt("fajr_offset", 0),
            dhuhrOffset = sp.getInt("dhuhr_offset", 0),
            asrOffset = sp.getInt("asr_offset", 0),
            maghribOffset = sp.getInt("maghrib_offset", 0),
            ishaOffset = sp.getInt("isha_offset", 0),
            hijriDayOffset = sp.getInt("hijri_offset", 0),
            themeMode = AppThemeMode.fromKey(sp.getString("theme_mode", "dark")),
            prayerAlertsEnabled = sp.getBoolean("prayer_alerts_enabled", true),
            periodicEnabled = sp.getBoolean("periodic_enabled", true),
            periodicIntervalMinutes = sp.getInt("periodic_interval", 60),
            generalVibrationEnabled = sp.getBoolean("general_vibration", true),
            generalSoundEnabled = sp.getBoolean("general_sound", false),
            generalSilentMode = sp.getBoolean("general_silent", false),
            generalNatureSound = NatureSound.fromKey(sp.getString("general_nature_sound", NatureSound.WATER_DROP.key)),
            customEnabled = sp.getBoolean("custom_enabled", false),
            customText = sp.getString("custom_text", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ") ?: "",
            customIntervalMinutes = sp.getInt("custom_interval", 30),
            customOnlyToday = sp.getBoolean("custom_only_today", false),
            customVibrationEnabled = sp.getBoolean("custom_vibration", true),
            customSoundEnabled = sp.getBoolean("custom_sound", false),
            customSilentMode = sp.getBoolean("custom_silent", false),
            customNatureSound = NatureSound.fromKey(sp.getString("custom_nature_sound", NatureSound.WATER_DROP.key))
        )
    }

    private fun mirrorToSyncPrefs(s: AppSettings) {
        syncPrefs.edit()
            .putString("city_name", s.cityName)
            .putString("country_name", s.countryName)
            .putFloat("latitude", s.latitude.toFloat())
            .putFloat("longitude", s.longitude.toFloat())
            .putFloat("fajr_angle", s.fajrAngle.toFloat())
            .putFloat("isha_angle", s.ishaAngle.toFloat())
            .putInt("isha_minutes", s.ishaMinutesAfterMaghrib)
            .putBoolean("is_gps_location", s.isGpsOneTimeLocation)
            .putInt("fajr_offset", s.fajrOffset)
            .putInt("dhuhr_offset", s.dhuhrOffset)
            .putInt("asr_offset", s.asrOffset)
            .putInt("maghrib_offset", s.maghribOffset)
            .putInt("isha_offset", s.ishaOffset)
            .putInt("hijri_offset", s.hijriDayOffset)
            .putString("theme_mode", s.themeMode.key)
            .putBoolean("prayer_alerts_enabled", s.prayerAlertsEnabled)
            .putBoolean("periodic_enabled", s.periodicEnabled)
            .putInt("periodic_interval", s.periodicIntervalMinutes)
            .putBoolean("general_vibration", s.generalVibrationEnabled)
            .putBoolean("general_sound", s.generalSoundEnabled)
            .putBoolean("general_silent", s.generalSilentMode)
            .putString("general_nature_sound", s.generalNatureSound.key)
            .putBoolean("custom_enabled", s.customEnabled)
            .putString("custom_text", s.customText)
            .putInt("custom_interval", s.customIntervalMinutes)
            .putBoolean("custom_only_today", s.customOnlyToday)
            .putBoolean("custom_vibration", s.customVibrationEnabled)
            .putBoolean("custom_sound", s.customSoundEnabled)
            .putBoolean("custom_silent", s.customSilentMode)
            .putString("custom_nature_sound", s.customNatureSound.key)
            .apply()
    }

    suspend fun selectCity(city: CityOption) {
        context.dataStore.edit { p ->
            p[Keys.CITY_NAME] = city.nameAr
            p[Keys.COUNTRY_NAME] = city.countryAr
            p[Keys.LATITUDE] = city.latitude
            p[Keys.LONGITUDE] = city.longitude
            p[Keys.FAJR_ANGLE] = city.fajrAngle
            p[Keys.ISHA_ANGLE] = city.ishaAngle
            p[Keys.ISHA_MINUTES] = city.ishaMinutesAfterMaghrib ?: 0
            p[Keys.IS_GPS_LOCATION] = false
        }
        mirrorToSyncPrefs(
            getSettingsSync().copy(
                cityName = city.nameAr,
                countryName = city.countryAr,
                latitude = city.latitude,
                longitude = city.longitude,
                fajrAngle = city.fajrAngle,
                ishaAngle = city.ishaAngle,
                ishaMinutesAfterMaghrib = city.ishaMinutesAfterMaghrib ?: 0,
                isGpsOneTimeLocation = false
            )
        )
    }

    suspend fun saveOneTimeGpsLocation(
        cityName: String,
        countryName: String,
        latitude: Double,
        longitude: Double
    ) {
        val nearest = CitiesCatalog.findNearest(latitude, longitude)
        context.dataStore.edit { p ->
            p[Keys.CITY_NAME] = cityName
            p[Keys.COUNTRY_NAME] = countryName
            p[Keys.LATITUDE] = latitude
            p[Keys.LONGITUDE] = longitude
            p[Keys.FAJR_ANGLE] = nearest.fajrAngle
            p[Keys.ISHA_ANGLE] = nearest.ishaAngle
            p[Keys.ISHA_MINUTES] = nearest.ishaMinutesAfterMaghrib ?: 0
            p[Keys.IS_GPS_LOCATION] = true
        }
        mirrorToSyncPrefs(
            getSettingsSync().copy(
                cityName = cityName,
                countryName = countryName,
                latitude = latitude,
                longitude = longitude,
                fajrAngle = nearest.fajrAngle,
                ishaAngle = nearest.ishaAngle,
                ishaMinutesAfterMaghrib = nearest.ishaMinutesAfterMaghrib ?: 0,
                isGpsOneTimeLocation = true
            )
        )
    }

    suspend fun updatePrayerOffset(type: PrayerType, deltaMinutes: Int) {
        val current = getSettingsSync()
        val newVal = (current.offsetFor(type) + deltaMinutes).coerceIn(-60, 60)
        context.dataStore.edit { p ->
            when (type) {
                PrayerType.FAJR -> p[Keys.FAJR_OFFSET] = newVal
                PrayerType.DHUHR -> p[Keys.DHUHR_OFFSET] = newVal
                PrayerType.ASR -> p[Keys.ASR_OFFSET] = newVal
                PrayerType.MAGHRIB -> p[Keys.MAGHRIB_OFFSET] = newVal
                PrayerType.ISHA -> p[Keys.ISHA_OFFSET] = newVal
            }
        }
        val updated = when (type) {
            PrayerType.FAJR -> current.copy(fajrOffset = newVal)
            PrayerType.DHUHR -> current.copy(dhuhrOffset = newVal)
            PrayerType.ASR -> current.copy(asrOffset = newVal)
            PrayerType.MAGHRIB -> current.copy(maghribOffset = newVal)
            PrayerType.ISHA -> current.copy(ishaOffset = newVal)
        }
        mirrorToSyncPrefs(updated)
    }

    suspend fun resetAllPrayerOffsets() {
        context.dataStore.edit { p ->
            p[Keys.FAJR_OFFSET] = 0
            p[Keys.DHUHR_OFFSET] = 0
            p[Keys.ASR_OFFSET] = 0
            p[Keys.MAGHRIB_OFFSET] = 0
            p[Keys.ISHA_OFFSET] = 0
        }
        mirrorToSyncPrefs(
            getSettingsSync().copy(
                fajrOffset = 0, dhuhrOffset = 0, asrOffset = 0, maghribOffset = 0, ishaOffset = 0
            )
        )
    }

    suspend fun updateHijriOffset(offset: Int) {
        val clamped = offset.coerceIn(-3, 3)
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = clamped }
        mirrorToSyncPrefs(getSettingsSync().copy(hijriDayOffset = clamped))
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
        mirrorToSyncPrefs(getSettingsSync().copy(themeMode = mode))
    }

    suspend fun updatePrayerAlertsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRAYER_ALERTS_ENABLED] = enabled }
        mirrorToSyncPrefs(getSettingsSync().copy(prayerAlertsEnabled = enabled))
    }

    suspend fun updateGeneralNotifications(
        enabled: Boolean,
        intervalMinutes: Int,
        vibration: Boolean,
        sound: Boolean,
        silent: Boolean,
        natureSound: NatureSound
    ) {
        val safeInterval = intervalMinutes.coerceIn(1, 1440)
        val effVib = if (silent) false else vibration
        val effSound = if (silent) false else sound
        context.dataStore.edit { p ->
            p[Keys.PERIODIC_ENABLED] = enabled
            p[Keys.PERIODIC_INTERVAL] = safeInterval
            p[Keys.GENERAL_VIBRATION] = effVib
            p[Keys.GENERAL_SOUND] = effSound
            p[Keys.GENERAL_SILENT] = silent
            p[Keys.GENERAL_NATURE_SOUND] = natureSound.key
        }
        mirrorToSyncPrefs(
            getSettingsSync().copy(
                periodicEnabled = enabled,
                periodicIntervalMinutes = safeInterval,
                generalVibrationEnabled = effVib,
                generalSoundEnabled = effSound,
                generalSilentMode = silent,
                generalNatureSound = natureSound
            )
        )
    }

    suspend fun updateCustomDhikr(
        enabled: Boolean,
        text: String,
        intervalMinutes: Int,
        onlyToday: Boolean,
        vibration: Boolean,
        sound: Boolean,
        silent: Boolean,
        natureSound: NatureSound
    ) {
        val safeInterval = intervalMinutes.coerceIn(1, 1440)
        val effVib = if (silent) false else vibration
        val effSound = if (silent) false else sound
        context.dataStore.edit { p ->
            p[Keys.CUSTOM_ENABLED] = enabled
            p[Keys.CUSTOM_TEXT] = text
            p[Keys.CUSTOM_INTERVAL] = safeInterval
            p[Keys.CUSTOM_ONLY_TODAY] = onlyToday
            p[Keys.CUSTOM_VIBRATION] = effVib
            p[Keys.CUSTOM_SOUND] = effSound
            p[Keys.CUSTOM_SILENT] = silent
            p[Keys.CUSTOM_NATURE_SOUND] = natureSound.key
        }
        mirrorToSyncPrefs(
            getSettingsSync().copy(
                customEnabled = enabled,
                customText = text,
                customIntervalMinutes = safeInterval,
                customOnlyToday = onlyToday,
                customVibrationEnabled = effVib,
                customSoundEnabled = effSound,
                customSilentMode = silent,
                customNatureSound = natureSound
            )
        )
    }
}
