package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ClockRepository(
    private val prayerLogDao: PrayerLogDao,
    private val locationDao: LocationDao,
    private val appPreferenceDao: AppPreferenceDao
) {
    // Predefined default cities (cannot be modified, globally available)
    val predefinedCities = listOf(
        CustomLocation("Lahore", 31.5204, 74.3587, 5.0, true),
        CustomLocation("Karachi", 24.8607, 67.0011, 5.0, true),
        CustomLocation("Islamabad", 33.6844, 73.0479, 5.0, true),
        CustomLocation("Faisalabad", 31.4504, 73.1350, 5.0, true),
        CustomLocation("Multan", 30.1575, 71.5249, 5.0, true),
        CustomLocation("Peshawar", 33.9971, 71.5721, 5.0, true),
        CustomLocation("Quetta", 30.1798, 66.9750, 5.0, true),
        CustomLocation("Makkah", 21.3891, 39.8579, 3.0, true),
        CustomLocation("Madinah", 24.5247, 39.5692, 3.0, true),
        CustomLocation("London", 51.5074, -0.1278, 1.0, true),
        CustomLocation("New York", 40.7128, -74.0060, -5.0, true),
        CustomLocation("Tokyo", 35.6762, 139.6503, 9.0, true)
    )

    // Combine predefined cities and database-sourced custom locations
    val allLocations: Flow<List<CustomLocation>> = locationDao.getAllLocations().map { customList ->
        val list = mutableListOf<CustomLocation>()
        list.addAll(predefinedCities)
        list.addAll(customList.filter { !it.isPredefined })
        list
    }

    // Get current logger info
    fun getLogForDate(date: String): Flow<PrayerLog?> = prayerLogDao.getLogForDate(date)

    suspend fun getLogForDateSync(date: String): PrayerLog? = prayerLogDao.getLogForDateSync(date)

    suspend fun saveOrUpdateLog(log: PrayerLog) {
        prayerLogDao.insertOrUpdateLog(log)
    }

    // Custom Location managers
    suspend fun addCustomLocation(name: String, lat: Double, lng: Double, tz: Double) {
        val loc = CustomLocation(name, lat, lng, tz, false)
        locationDao.insertLocation(loc)
    }

    suspend fun removeLocation(name: String) {
        locationDao.deleteLocation(name)
    }

    // User preferences managers
    val userPreferences: Flow<AppPreference> = appPreferenceDao.getPreferences().map { it ?: AppPreference() }

    suspend fun getPreferencesSync(): AppPreference = appPreferenceDao.getPreferencesSync() ?: AppPreference()

    suspend fun updatePreferences(pref: AppPreference) {
        appPreferenceDao.updatePreferences(pref)
    }
}
