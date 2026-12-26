package com.fadhakkir.app.prayer

import com.fadhakkir.app.data.AppSettings
import com.fadhakkir.app.data.PrayerType
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PrayerEntry(
    val type: PrayerType,
    val epochMillis: Long,
    val formattedArabicTime: String,
    val offsetMinutes: Int
)

data class DayPrayerSchedule(
    val prayers: List<PrayerEntry>,
    val nextPrayer: PrayerEntry,
    val remainingMillis: Long
)

object PrayerTimeCalculator {

    private fun toRad(deg: Double): Double = deg * Math.PI / 180.0
    private fun toDeg(rad: Double): Double = rad * 180.0 / Math.PI
    private fun dSin(d: Double): Double = sin(toRad(d))
    private fun dCos(d: Double): Double = cos(toRad(d))
    private fun dTan(d: Double): Double = tan(toRad(d))
    private fun dArcSin(x: Double): Double = toDeg(asin(x.coerceIn(-1.0, 1.0)))
    private fun dArcCos(x: Double): Double = toDeg(acos(x.coerceIn(-1.0, 1.0)))
    private fun dArcTan2(y: Double, x: Double): Double = toDeg(atan2(y, x))
    private fun dArcCot(x: Double): Double = toDeg(atan(1.0 / x))

    private fun fixAngle(a: Double): Double {
        var v = a - 360.0 * floor(a / 360.0)
        if (v < 0) v += 360.0
        return v
    }

    private fun fixHour(a: Double): Double {
        var v = a - 24.0 * floor(a / 24.0)
        if (v < 0) v += 24.0
        return v
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dSin(g) + 0.020 * dSin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = dArcTan2(dCos(e) * dSin(l), dCos(l)) / 15.0
        val decl = dArcSin(dSin(e) * dSin(l))
        val eqTime = q / 15.0 - fixHour(ra)
        return decl to eqTime
    }

    private fun sunAngleTime(jd: Double, lat: Double, angle: Double, midday: Double, isCcw: Boolean): Double {
        val (decl, _) = sunPosition(jd)
        val num = -dSin(angle) - dSin(decl) * dSin(lat)
        val den = dCos(decl) * dCos(lat)
        val cosVal = (num / den).coerceIn(-0.9999, 0.9999)
        val t = dArcCos(cosVal) / 15.0
        return if (isCcw) midday - t else midday + t
    }

    private fun asrTime(jd: Double, lat: Double, midday: Double, factor: Double = 1.0): Double {
        val (decl, _) = sunPosition(jd)
        val angle = -dArcCot(factor + dTan(abs(lat - decl)))
        val num = -dSin(angle) - dSin(decl) * dSin(lat)
        val den = dCos(decl) * dCos(lat)
        val cosVal = (num / den).coerceIn(-0.9999, 0.9999)
        val t = dArcCos(cosVal) / 15.0
        return midday + t
    }

    private fun computeHoursForDate(cal: Calendar, settings: AppSettings): Map<PrayerType, Double> {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzHours = TimeZone.getDefault().getOffset(cal.timeInMillis) / 3600000.0
        val lat = settings.latitude
        val lon = settings.longitude

        val jDate = julianDate(year, month, day) - lon / (15.0 * 24.0)
        val (_, eqMid) = sunPosition(jDate + 0.5)
        val midday = fixHour(12.0 - eqMid)

        val fajrRaw = sunAngleTime(jDate + 0.21, lat, settings.fajrAngle, midday, isCcw = true)
        val dhuhrRaw = midday + (2.0 / 60.0)
        val asrRaw = asrTime(jDate + 0.62, lat, midday, factor = 1.0)
        val maghribRaw = sunAngleTime(jDate + 0.75, lat, 0.833, midday, isCcw = false)
        val ishaRaw = if (settings.ishaMinutesAfterMaghrib > 0) {
            maghribRaw + settings.ishaMinutesAfterMaghrib / 60.0
        } else {
            sunAngleTime(jDate + 0.82, lat, settings.ishaAngle, midday, isCcw = false)
        }

        val tzAdj = tzHours - lon / 15.0
        return mapOf(
            PrayerType.FAJR to fixHour(fajrRaw + tzAdj + settings.fajrOffset / 60.0),
            PrayerType.DHUHR to fixHour(dhuhrRaw + tzAdj + settings.dhuhrOffset / 60.0),
            PrayerType.ASR to fixHour(asrRaw + tzAdj + settings.asrOffset / 60.0),
            PrayerType.MAGHRIB to fixHour(maghribRaw + tzAdj + settings.maghribOffset / 60.0),
            PrayerType.ISHA to fixHour(ishaRaw + tzAdj + settings.ishaOffset / 60.0)
        )
    }

    private fun buildPrayerEntries(dayCal: Calendar, settings: AppSettings): List<PrayerEntry> {
        val hours = computeHoursForDate(dayCal, settings)
        val base = dayCal.clone() as Calendar
        base.set(Calendar.HOUR_OF_DAY, 0)
        base.set(Calendar.MINUTE, 0)
        base.set(Calendar.SECOND, 0)
        base.set(Calendar.MILLISECOND, 0)

        return PrayerType.entries.map { type ->
            val hDouble = hours[type] ?: 0.0
            val totalMinutes = Math.round(hDouble * 60.0).toInt().coerceIn(0, 1439)
            val hour24 = totalMinutes / 60
            val minute = totalMinutes % 60
            val c = base.clone() as Calendar
            c.set(Calendar.HOUR_OF_DAY, hour24)
            c.set(Calendar.MINUTE, minute)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
            PrayerEntry(
                type = type,
                epochMillis = c.timeInMillis,
                formattedArabicTime = formatArabicTime12(hour24, minute),
                offsetMinutes = settings.offsetFor(type)
            )
        }
    }

    fun getUpcomingPrayers(settings: AppSettings, nowMillis: Long = System.currentTimeMillis()): List<PrayerEntry> {
        val today = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        return buildPrayerEntries(today, settings) + buildPrayerEntries(tomorrow, settings)
    }

    fun calculateSchedule(settings: AppSettings, nowMillis: Long = System.currentTimeMillis()): DayPrayerSchedule {
        val today = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val todayEntries = buildPrayerEntries(today, settings)
        val upcomingToday = todayEntries.firstOrNull { it.epochMillis > nowMillis }

        val nextEntry = if (upcomingToday != null) {
            upcomingToday
        } else {
            val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            buildPrayerEntries(tomorrow, settings).first()
        }

        val remaining = (nextEntry.epochMillis - nowMillis).coerceAtLeast(0L)
        return DayPrayerSchedule(
            prayers = todayEntries,
            nextPrayer = nextEntry,
            remainingMillis = remaining
        )
    }

    fun formatArabicTime12(hour24: Int, minute: Int): String {
        val isPm = hour24 >= 12
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val suffix = if (isPm) "م" else "ص"
        val raw = String.format(Locale.US, "%02d:%02d %s", hour12, minute, suffix)
        return toArabicIndicDigits(raw)
    }

    fun formatCountdown(millis: Long): String {
        val totalSec = (millis / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600L
        val m = (totalSec % 3600L) / 60L
        val s = totalSec % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun toArabicIndicDigits(input: String): String {
        val map = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') sb.append(map[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    fun greetingForHour(hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String {
        return when (hourOfDay) {
            in 4..11 -> "صباح الذكر والطمأنينة"
            in 12..16 -> "طاب يومك بذكر الله"
            else -> "مساء السكينة والذكر"
        }
    }
}
