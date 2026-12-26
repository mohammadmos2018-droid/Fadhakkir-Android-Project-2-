package com.fadhakkir.app.prayer

import java.util.Calendar
import kotlin.math.floor

object HijriCalendarHelper {

    private val arabicDays = arrayOf(
        "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"
    )

    private val hijriMonths = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    data class HijriDate(
        val dayName: String,
        val day: Int,
        val month: Int,
        val monthName: String,
        val year: Int
    ) {
        fun formatted(): String = "$dayName، $day $monthName ${year}هـ"
    }

    fun today(dayOffset: Int = 0): HijriDate {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        val jd = gregorianToJd(gYear, gMonth, gDay)
        val (hYear, hMonth, hDay) = jdToHijri(jd)
        val safeMonthIndex = (hMonth - 1).coerceIn(0, 11)
        val safeDow = dayOfWeek.coerceIn(0, 6)

        return HijriDate(
            dayName = arabicDays[safeDow],
            day = hDay,
            month = safeMonthIndex + 1,
            monthName = hijriMonths[safeMonthIndex],
            year = hYear
        )
    }

    private fun gregorianToJd(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day.toLong() +
            (153 * m + 2) / 5 +
            365L * y +
            y / 4 -
            y / 100 +
            y / 400 -
            32045
    }

    private fun jdToHijri(jd: Long): Triple<Int, Int, Int> {
        var l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toLong()
        l = l - 10631 * n + 354
        val j = (floor((10985 - l) / 5316.0).toLong() * floor((50 * l) / 17719.0).toLong()) +
            (floor(l / 5670.0).toLong() * floor((43 * l) / 15238.0).toLong())
        l = l - (floor((30 - j) / 15.0).toLong() * floor((17719 * j) / 50.0).toLong()) -
            (floor(j / 16.0).toLong() * floor((15238 * j) / 43.0).toLong()) + 29
        val month = floor((24 * l) / 709.0).toInt()
        val day = (l - floor((709 * month) / 24.0).toLong()).toInt()
        val year = (30 * n + j - 30).toInt()
        return Triple(year, month, day)
    }
}
