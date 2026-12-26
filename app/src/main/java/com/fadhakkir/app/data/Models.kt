package com.fadhakkir.app.data

import com.fadhakkir.app.R

enum class NatureSound(
    val key: String,
    val titleAr: String,
    val subtitleAr: String,
    val rawResId: Int
) {
    WATER_DROP(
        key = "water_drop",
        titleAr = "قطرة ماء",
        subtitleAr = "صوت قطرة ماء قصير وهادئ",
        rawResId = R.raw.nature_water_drop
    ),
    BIRD_CHIRP(
        key = "bird_chirp",
        titleAr = "صفير عصفور",
        subtitleAr = "زقزقة ناعمة قصيرة وهادئة",
        rawResId = R.raw.nature_bird_chirp
    ),
    WATER_STREAM(
        key = "water_stream",
        titleAr = "خرير ماء",
        subtitleAr = "نبضة ماء طبيعية هادئة",
        rawResId = R.raw.nature_water_stream
    ),
    SOFT_BREEZE(
        key = "soft_breeze",
        titleAr = "نسيم هادئ",
        subtitleAr = "همسة هواء طبيعية خفيفة",
        rawResId = R.raw.nature_soft_breeze
    );

    companion object {
        fun fromKey(key: String?): NatureSound =
            entries.firstOrNull { it.key == key } ?: WATER_DROP
    }
}

enum class AppThemeMode(val key: String, val labelAr: String) {
    DARK("dark", "ليلي"),
    LIGHT("light", "نهاري"),
    SYSTEM("system", "تلقائي");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: DARK
    }
}

enum class PrayerType(val key: String, val arabicName: String, val fullArabicName: String) {
    FAJR("fajr", "الفجر", "صلاة الفجر"),
    DHUHR("dhuhr", "الظهر", "صلاة الظهر"),
    ASR("asr", "العصر", "صلاة العصر"),
    MAGHRIB("maghrib", "المغرب", "صلاة المغرب"),
    ISHA("isha", "العشاء", "صلاة العشاء")
}

data class CityOption(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val fajrAngle: Double = 18.0,
    val ishaAngle: Double = 17.0,
    val ishaMinutesAfterMaghrib: Int? = null
)

object CitiesCatalog {
    val cities: List<CityOption> = listOf(
        CityOption("damascus", "دمشق", "سوريا", 33.5138, 36.2765, 18.5, 17.5),
        CityOption("aleppo", "حلب", "سوريا", 36.2021, 37.1343, 18.5, 17.5),
        CityOption("homs", "حمص", "سوريا", 34.7324, 36.7137, 18.5, 17.5),
        CityOption("latakia", "اللاذقية", "سوريا", 35.5317, 35.7918, 18.5, 17.5),
        CityOption("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, 18.5, 0.0, 90),
        CityOption("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6112, 18.5, 0.0, 90),
        CityOption("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, 18.5, 0.0, 90),
        CityOption("jeddah", "جدة", "السعودية", 21.4858, 39.1925, 18.5, 0.0, 90),
        CityOption("jerusalem", "القدس الشريف", "فلسطين", 31.7683, 35.2137, 18.5, 17.5),
        CityOption("amman", "عمّان", "الأردن", 31.9454, 35.9284, 18.5, 17.5),
        CityOption("beirut", "بيروت", "لبنان", 33.8938, 35.5018, 18.5, 17.5),
        CityOption("cairo", "القاهرة", "مصر", 30.0444, 31.2357, 19.5, 17.5),
        CityOption("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, 19.5, 17.5),
        CityOption("baghdad", "بغداد", "العراق", 33.3152, 44.3661, 18.5, 17.5),
        CityOption("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, 18.0, 17.5),
        CityOption("doha", "الدوحة", "قطر", 25.2854, 51.5310, 18.0, 0.0, 90),
        CityOption("dubai", "دبي", "الإمارات", 25.2048, 55.2708, 18.2, 18.2),
        CityOption("abudhabi", "أبوظبي", "الإمارات", 24.4539, 54.3773, 18.2, 18.2),
        CityOption("tunis", "تونس", "تونس", 36.8065, 10.1815, 18.0, 18.0),
        CityOption("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, 18.0, 17.0),
        CityOption("rabat", "الرباط", "المغرب", 34.0209, -6.8416, 19.0, 17.0),
        CityOption("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, 18.0, 17.0),
        CityOption("bucharest", "بوخارست", "رومانيا", 44.4268, 26.1025, 18.0, 17.0)
    )

    val defaultCity: CityOption = cities.first()

    fun findNearest(lat: Double, lon: Double): CityOption {
        return cities.minByOrNull { c ->
            val dLat = c.latitude - lat
            val dLon = c.longitude - lon
            dLat * dLat + dLon * dLon
        } ?: defaultCity
    }
}

data class DhikrItem(
    val id: String,
    val title: String,
    val text: String,
    val targetCount: Int,
    val source: String,
    val category: DhikrCategory
)

enum class DhikrCategory(val labelAr: String) {
    MORNING("أذكار الصباح"),
    EVENING("أذكار المساء"),
    SLEEP("أذكار النوم")
}

data class AppSettings(
    val cityName: String = CitiesCatalog.defaultCity.nameAr,
    val countryName: String = CitiesCatalog.defaultCity.countryAr,
    val latitude: Double = CitiesCatalog.defaultCity.latitude,
    val longitude: Double = CitiesCatalog.defaultCity.longitude,
    val fajrAngle: Double = CitiesCatalog.defaultCity.fajrAngle,
    val ishaAngle: Double = CitiesCatalog.defaultCity.ishaAngle,
    val ishaMinutesAfterMaghrib: Int = 0,
    val isGpsOneTimeLocation: Boolean = false,

    val fajrOffset: Int = 0,
    val dhuhrOffset: Int = 0,
    val asrOffset: Int = 0,
    val maghribOffset: Int = 0,
    val ishaOffset: Int = 0,

    val hijriDayOffset: Int = 0,
    val themeMode: AppThemeMode = AppThemeMode.DARK,

    // تنبيهات الصلاة (قبل الأذان بـ 5 دقائق وعند الأذان)
    val prayerAlertsEnabled: Boolean = true,

    // التذكير الدوري العام (تلقائياً: الاهتزاز مفعل والصوت مطفأ)
    val periodicEnabled: Boolean = true,
    val periodicIntervalMinutes: Int = 60,
    val generalVibrationEnabled: Boolean = true,
    val generalSoundEnabled: Boolean = false,
    val generalSilentMode: Boolean = false,
    val generalNatureSound: NatureSound = NatureSound.WATER_DROP,

    // الإشعار المخصص (تلقائياً: الاهتزاز مفعل والصوت مطفأ)
    val customEnabled: Boolean = false,
    val customText: String = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
    val customIntervalMinutes: Int = 30,
    val customOnlyToday: Boolean = false,
    val customVibrationEnabled: Boolean = true,
    val customSoundEnabled: Boolean = false,
    val customSilentMode: Boolean = false,
    val customNatureSound: NatureSound = NatureSound.WATER_DROP
) {
    fun offsetFor(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajrOffset
        PrayerType.DHUHR -> dhuhrOffset
        PrayerType.ASR -> asrOffset
        PrayerType.MAGHRIB -> maghribOffset
        PrayerType.ISHA -> ishaOffset
    }
}
