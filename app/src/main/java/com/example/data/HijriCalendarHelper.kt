package com.example.data

import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val monthNameEnglish: String,
    val monthNameUrdu: String,
    val year: Int
)

object HijriCalendarHelper {
    fun getHijriDate(year: Int, month: Int, date: Int, offsetDays: Int): HijriDate {
        // Julian date representation
        val totalDays = julianDate(year, month, date).toInt() + offsetDays
        
        // Hegira Epoch is Julian Day 1948440
        val diff = totalDays - 1948440
        
        // Tabular calendar constants
        val cycle = 10631
        val yearsInCycle = 30
        
        val nCycle = diff / cycle
        var remainingDays = diff % cycle
        
        if (remainingDays < 0) {
            remainingDays += cycle
        }
        
        var calculatedYear = nCycle * yearsInCycle + 1
        
        val leapPattern = listOf(2, 5, 7, 10, 13, 16, 18, 21, 24, 26, 29)
        
        for (yIdx in 1..30) {
            val isLeap = leapPattern.contains(yIdx)
            val dInYear = if (isLeap) 355 else 354
            if (remainingDays < dInYear) {
                calculatedYear += (yIdx - 1)
                break
            } else {
                remainingDays -= dInYear
                if (yIdx == 30) {
                    calculatedYear += 30
                }
            }
        }
        
        // Calculate Month
        val monthDays = intArrayOf(30, 29, 30, 29, 30, 29, 30, 29, 30, 29, 30, 29)
        var calculatedMonth = 1
        var calculatedDay = 1
        
        var accum = 0
        val isLeapYear = leapPattern.contains((calculatedYear % 30))
        for (mIdx in 0..11) {
            val dInMonth = if (mIdx == 11 && isLeapYear) 30 else monthDays[mIdx]
            if (accum + dInMonth > remainingDays) {
                calculatedMonth = mIdx + 1
                calculatedDay = remainingDays - accum + 1
                break
            }
            accum += dInMonth
        }
        
        val islamicMonthsEnglish = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        
        val islamicMonthsUrdu = listOf(
            "محرم الحرام", "صفر المظفر", "ربیع الاول", "ربیع الثانی",
            "جمادی الاول", "جمادی الثانی", "رجب المرجب", "شعبان المعظم",
            "رمضان المبارک", "شوال المکرم", "ذوالقعدہ", "ذوالحجہ"
        )
        
        return HijriDate(
            day = calculatedDay,
            monthNameEnglish = islamicMonthsEnglish.getOrElse(calculatedMonth - 1) { "Muharram" },
            monthNameUrdu = islamicMonthsUrdu.getOrElse(calculatedMonth - 1) { "محرم" },
            year = calculatedYear
        )
    }
    
    private fun julianDate(y: Int, m: Int, d: Int): Double {
        var year = y
        var month = m
        if (month <= 2) {
            year -= 1
            month += 12
        }
        val a = floor(year / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (year + 4716)) + floor(30.6001 * (month + 1)) + d + b - 1524.5
    }
}
