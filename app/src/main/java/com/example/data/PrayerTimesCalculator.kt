package com.example.data

import kotlin.math.*

object PrayerTimesCalculator {
    private fun sinDeg(angle: Double): Double = sin(Math.toRadians(angle))
    private fun cosDeg(angle: Double): Double = cos(Math.toRadians(angle))
    private fun tanDeg(angle: Double): Double = tan(Math.toRadians(angle))
    private fun acosDeg(value: Double): Double = Math.toDegrees(acos(value))
    
    private fun normalize360(angle: Double): Double {
        var a = angle % 360.0
        if (a < 0) a += 360.0
        return a
    }

    private fun normalize24(hours: Double): Double {
        var h = hours % 24.0
        if (h < 0) h += 24.0
        return h
    }

    data class Coordinates(val latitude: Double, val longitude: Double)
    
    enum class CalculationMethod(
        val displayName: String,
        val urduName: String,
        val fajarAngle: Double,
        val ishaAngle: Double,
        val ishaIntervalMin: Int = 0
    ) {
        KARACHI("Karachi (Univ. of Islamic Sciences)", "جامعہ علوم اسلامیہ کراچی", 18.0, 18.0),
        MWL("Muslim World League (MWL)", "رابطہ عالم اسلامی", 18.0, 17.0),
        ISNA("Islamic Society of North America", "اسنا (شمالی امریکہ)", 15.0, 15.0),
        EGYPT("Egyptian Survey General Authority", "مصری جنرل اتھارٹی", 19.5, 17.5),
        UMM_AL_QURA("Umm Al-Qura (Makkah)", "ام القرى مکہ", 18.5, 0.0, ishaIntervalMin = 90)
    }

    enum class AsrJuristic(val displayName: String, val urduName: String, val shadowFactor: Double) {
        STANDARD("Standard (Shafi'i, Maliki, Hanbali)", "شافعی، مالکی، حنبلی", 1.0),
        HANAFI("Hanafi Shafi'i", "حنفی", 2.0)
    }

    data class PrayerTimes(
        val fajar: String,
        val sunrise: String,
        val dhuhr: String,
        val asr: String,
        val maghrib: String,
        val isha: String
    )

    fun calculateTimes(
        year: Int,
        month: Int,
        day: Int,
        coords: Coordinates,
        timezone: Double,
        method: CalculationMethod,
        asrJuristic: AsrJuristic
    ): PrayerTimes {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val A = floor(y / 100.0)
        val B = 2 - A + floor(A / 4.0)
        val JD = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + B - 1524.5
        val D = JD - 2451545.0 

        val g = normalize360(357.529 + 0.98560028 * D)
        val q = normalize360(280.459 + 0.98564736 * D)
        val L = normalize360(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        
        val R = 1.00014 - 0.01671 * cosDeg(g) - 0.00014 * cosDeg(2 * g)
        val e = 23.439 - 0.00000036 * D
        
        val RA = normalize360(Math.toDegrees(atan2(cosDeg(e) * sinDeg(L), cosDeg(L))))
        val declination = Math.toDegrees(asin(sinDeg(e) * sinDeg(L)))
        var diff = q - RA
        if (diff > 180.0) diff -= 360.0
        if (diff < -180.0) diff += 360.0
        val EqT = diff / 15.0 

        val noon = normalize24(12.0 + timezone - coords.longitude / 15.0 - EqT)

        val sunriseAngle = -0.833
        var cosH_sunrise = (sinDeg(sunriseAngle) - sinDeg(coords.latitude) * sinDeg(declination)) / 
                (cosDeg(coords.latitude) * cosDeg(declination))
        cosH_sunrise = cosH_sunrise.coerceIn(-1.0, 1.0)
        val H_sunrise = acosDeg(cosH_sunrise)
        val sunriseTime = noon - H_sunrise / 15.0
        val sunsetTime = noon + H_sunrise / 15.0

        val fajarAngle = method.fajarAngle
        var cosH_fajar = (sinDeg(-fajarAngle) - sinDeg(coords.latitude) * sinDeg(declination)) / 
                (cosDeg(coords.latitude) * cosDeg(declination))
        cosH_fajar = cosH_fajar.coerceIn(-1.0, 1.0)
        val H_fajar = acosDeg(cosH_fajar)
        val fajarTime = noon - H_fajar / 15.0

        val ishaTime = if (method == CalculationMethod.UMM_AL_QURA) {
            sunsetTime + (90.0 / 60.0)
        } else {
            val ishaAngle = method.ishaAngle
            var cosH_isha = (sinDeg(-ishaAngle) - sinDeg(coords.latitude) * sinDeg(declination)) / 
                    (cosDeg(coords.latitude) * cosDeg(declination))
            cosH_isha = cosH_isha.coerceIn(-1.0, 1.0)
            val H_isha = acosDeg(cosH_isha)
            noon + H_isha / 15.0
        }

        val deltaLatDiff = abs(coords.latitude - declination)
        val acotZenith = asrJuristic.shadowFactor + tanDeg(deltaLatDiff)
        val zenithAngle = Math.toDegrees(atan(1.0 / acotZenith))
        val asrAngle = zenithAngle 
        var cosH_asr = (sinDeg(asrAngle) - sinDeg(coords.latitude) * sinDeg(declination)) / 
                (cosDeg(coords.latitude) * cosDeg(declination))
        cosH_asr = cosH_asr.coerceIn(-1.0, 1.0)
        val H_asr = acosDeg(cosH_asr)
        val asrTime = noon + H_asr / 15.0

        return PrayerTimes(
            fajar = formatTime(fajarTime),
            sunrise = formatTime(sunriseTime),
            dhuhr = formatTime(noon),
            asr = formatTime(asrTime),
            maghrib = formatTime(sunsetTime),
            isha = formatTime(ishaTime)
        )
    }

    private fun formatTime(hours: Double): String {
        val totalMinutes = (normalize24(hours) * 60 + 0.5).toInt()
        val h = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        return String.format("%02d:%02d", h, m)
    }
}
