package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed class LocationUiState {
    data object Idle : LocationUiState()
    data object Detecting : LocationUiState()
    data class Detected(val locationName: String) : LocationUiState()
    data object PermissionDenied : LocationUiState()
    data object LocationDisabled : LocationUiState()
    data class Error(val message: String) : LocationUiState()
}

class ClockViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = ClockRepository(
        db.prayerLogDao(),
        db.locationDao(),
        db.appPreferenceDao()
    )

    // Current system Live Time Flow
    private val _currentTime = MutableStateFlow(Calendar.getInstance())
    val currentTime: StateFlow<Calendar> = _currentTime.asStateFlow()

    // Fused location detection status
    private val _locationUiState = MutableStateFlow<LocationUiState>(LocationUiState.Idle)
    val locationUiState: StateFlow<LocationUiState> = _locationUiState.asStateFlow()
    private var locationFetchJob: Job? = null

    // Preferences flow
    val preferences: StateFlow<AppPreference> = repository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreference())

    // All available locations (predefined + custom)
    val locations: StateFlow<List<CustomLocation>> = repository.allLocations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active city coordinates configuration
    val activeCity: StateFlow<CustomLocation> = combine(preferences, locations) { pref, locList ->
        if (pref.autoLocationEnabled) {
            CustomLocation(pref.autoLocationName, pref.autoLatitude, pref.autoLongitude, pref.autoTimezone, false)
        } else {
            locList.find { it.name.lowercase() == pref.selectedCityName.lowercase() }
                ?: locList.find { it.isPredefined } // Fallback to first predefined
                ?: CustomLocation("Lahore", 31.5204, 74.3587, 5.0, true)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        CustomLocation("Lahore", 31.5204, 74.3587, 5.0, true)
    )

    // Calculated prayer times based on current date, selected city, and preferences
    val prayerTimes: StateFlow<PrayerTimesCalculator.PrayerTimes> = combine(
        currentTime,
        activeCity,
        preferences
    ) { time, city, pref ->
        // Use current date for calculations
        val year = time.get(Calendar.YEAR)
        val month = time.get(Calendar.MONTH) + 1 // Calendar months are 0-indexed
        val day = time.get(Calendar.DAY_OF_MONTH)

        val methodEnum = try {
            PrayerTimesCalculator.CalculationMethod.valueOf(pref.calculationMethod)
        } catch (e: Exception) {
            PrayerTimesCalculator.CalculationMethod.KARACHI
        }

        val schoolEnum = try {
            PrayerTimesCalculator.AsrJuristic.valueOf(pref.asrJuristic)
        } catch (e: Exception) {
            PrayerTimesCalculator.AsrJuristic.HANAFI
        }

        PrayerTimesCalculator.calculateTimes(
            year = year,
            month = month,
            day = day,
            coords = PrayerTimesCalculator.Coordinates(city.latitude, city.longitude),
            timezone = city.timezoneOffset,
            method = methodEnum,
            asrJuristic = schoolEnum
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PrayerTimesCalculator.PrayerTimes("05:00", "06:30", "12:30", "15:45", "18:45", "20:15")
    )

    // Log of completed prayers for the active date
    val todayDateString: StateFlow<String> = currentTime.map { time ->
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.format(time.time)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))

    val todayPrayerLog: StateFlow<PrayerLog> = todayDateString.flatMapLatest { date ->
        repository.getLogForDate(date)
    }.map { log ->
        log ?: PrayerLog(date = todayDateString.value)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PrayerLog(""))

    // Active Hijri Date flow
    val currentHijriDate: StateFlow<HijriDate> = combine(currentTime, preferences) { time, pref ->
        val year = time.get(Calendar.YEAR)
        val month = time.get(Calendar.MONTH) + 1
        val date = time.get(Calendar.DAY_OF_MONTH)
        HijriCalendarHelper.getHijriDate(year, month, date, pref.hijriOffsetDays)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        HijriDate(1, "Ramadan", "رمضان المبارک", 1447)
    )

    // Data Structure for the next prayer details
    data class NextPrayerDetails(
        val nameEnglish: String,
        val nameUrdu: String,
        val timeDisplay: String,
        val secondsRemaining: Long,
        val countdownDescription: String,
        val countdownDescriptionUrdu: String
    )

    // Flow for real-time Countdown and Next Prayer identification
    val nextPrayerDetails: StateFlow<NextPrayerDetails?> = combine(
        currentTime,
        prayerTimes
    ) { calendar, times ->
        val nowSecs = calendar.get(Calendar.HOUR_OF_DAY) * 3600 +
                calendar.get(Calendar.MINUTE) * 60 +
                calendar.get(Calendar.SECOND)

        // Parse calculated prayer times to seconds since midnight
        val fajarSecs = parseTimeToSecs(times.fajar)
        val sunriseSecs = parseTimeToSecs(times.sunrise)
        val dhuhrSecs = parseTimeToSecs(times.dhuhr)
        val asrSecs = parseTimeToSecs(times.asr)
        val maghribSecs = parseTimeToSecs(times.maghrib)
        val ishaSecs = parseTimeToSecs(times.isha)

        val prayerEvents = listOf(
            Triple("Fajar", "فجر", fajarSecs),
            Triple("Sunrise", "طلوعِ آفتاب", sunriseSecs),
            Triple("Dhuhr", "ظہر", dhuhrSecs),
            Triple("Asr", "عصر", asrSecs),
            Triple("Maghrib", "مغرب", maghribSecs),
            Triple("Isha", "عشاء", ishaSecs)
        )

        // Find the immediate next upcoming event today
        val upcoming = prayerEvents.firstOrNull { it.third > nowSecs }

        if (upcoming != null) {
            val remSecs = upcoming.third - nowSecs
            val descEn = formatRemainingTimeEn(remSecs, upcoming.first)
            val descUr = formatRemainingTimeUr(remSecs, upcoming.second)
            val timeDisp = formatSecsToClock(upcoming.third)

            NextPrayerDetails(
                nameEnglish = upcoming.first,
                nameUrdu = upcoming.second,
                timeDisplay = timeDisp,
                secondsRemaining = remSecs.toLong(),
                countdownDescription = descEn,
                countdownDescriptionUrdu = descUr
            )
        } else {
            // If all events passed today, the next one is Fajar tomorrow!
            // Total seconds left today + seconds of Fajar tomorrow
            val secsLeftToday = (24 * 3600) - nowSecs
            val remSecs = secsLeftToday + fajarSecs
            val descEn = formatRemainingTimeEn(remSecs, "Fajar")
            val descUr = formatRemainingTimeUr(remSecs, "فجر")
            val timeDisp = formatSecsToClock(fajarSecs)

            NextPrayerDetails(
                nameEnglish = "Fajar",
                nameUrdu = "فجر",
                timeDisplay = timeDisp,
                secondsRemaining = remSecs.toLong(),
                countdownDescription = descEn,
                countdownDescriptionUrdu = descUr
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        // Start live clock ticking with automated prayer bell trigger
        viewModelScope.launch {
            var lastChimedTime = ""
            while (true) {
                val calendar = Calendar.getInstance()
                _currentTime.value = calendar
                
                // Active HH:mm representation
                val hr = calendar.get(Calendar.HOUR_OF_DAY)
                val mn = calendar.get(Calendar.MINUTE)
                val currentHHmm = String.format(Locale.US, "%02d:%02d", hr, mn)
                
                if (currentHHmm != lastChimedTime) {
                    val times = prayerTimes.value
                    val isFajar = currentHHmm == times.fajar
                    val isDhuhr = currentHHmm == times.dhuhr
                    val isAsr = currentHHmm == times.asr
                    val isMaghrib = currentHHmm == times.maghrib
                    val isIsha = currentHHmm == times.isha

                    if (isFajar || isDhuhr || isAsr || isMaghrib || isIsha) {
                        lastChimedTime = currentHHmm
                        // Read preferences and play sound
                        val pref = repository.getPreferencesSync()
                        if (pref?.soundOn == true) {
                            val shouldPlay = when {
                                isFajar -> pref.soundOnFajar
                                isDhuhr -> pref.soundOnDhuhr
                                isAsr -> pref.soundOnAsr
                                isMaghrib -> pref.soundOnMaghrib
                                isIsha -> pref.soundOnIsha
                                else -> false
                            }
                            if (shouldPlay) {
                                triggerPrayerNotificationSound()
                            }
                        }
                    }
                }
                delay(1000)
            }
        }

        // Periodically refresh location if feature is enabled (e.g. every 10 minutes)
        viewModelScope.launch {
            while (true) {
                val pref = repository.getPreferencesSync()
                if (pref?.autoLocationEnabled == true) {
                    requestSingleLocationUpdate()
                }
                delay(600000) // 10 minutes
            }
        }
    }

    fun triggerPrayerNotificationSound() {
        Thread {
            try {
                val pref = preferences.value
                val toneGen = android.media.ToneGenerator(android.media.AudioManager.STREAM_ALARM, 90)
                when (pref?.chimeSoundIndex ?: 0) {
                    0 -> { // Double Bell Ding-Dong (Original)
                        toneGen.startTone(android.media.ToneGenerator.TONE_DTMF_0, 300)
                        Thread.sleep(350)
                        toneGen.startTone(android.media.ToneGenerator.TONE_DTMF_A, 500)
                        Thread.sleep(700)
                        toneGen.startTone(android.media.ToneGenerator.TONE_DTMF_4, 300)
                        Thread.sleep(350)
                        toneGen.startTone(android.media.ToneGenerator.TONE_DTMF_C, 600)
                    }
                    1 -> { // Masjid Al-Haram Resonant Dome (Celestial Chime)
                        toneGen.startTone(android.media.ToneGenerator.TONE_DTMF_5, 250)
                        Thread.sleep(320)
                        toneGen.startTone(android.media.ToneGenerator.TONE_DTMF_9, 250)
                        Thread.sleep(320)
                        toneGen.startTone(android.media.ToneGenerator.TONE_DTMF_D, 400)
                        Thread.sleep(500)
                        toneGen.startTone(android.media.ToneGenerator.TONE_DTMF_B, 700)
                    }
                    2 -> { // Zen Gong (Deep Vibrational Ring)
                        toneGen.startTone(android.media.ToneGenerator.TONE_DTMF_0, 800)
                        Thread.sleep(1100)
                        toneGen.startTone(android.media.ToneGenerator.TONE_DTMF_0, 900)
                    }
                    3 -> { // Oud Traditional Melodic Pluck (Arpeggio)
                        val notes = listOf(
                            android.media.ToneGenerator.TONE_DTMF_1,
                            android.media.ToneGenerator.TONE_DTMF_3,
                            android.media.ToneGenerator.TONE_DTMF_5,
                            android.media.ToneGenerator.TONE_DTMF_7,
                            android.media.ToneGenerator.TONE_DTMF_9,
                            android.media.ToneGenerator.TONE_DTMF_A
                        )
                        for (note in notes) {
                            try {
                                toneGen.startTone(note, 120)
                                Thread.sleep(160)
                            } catch (e: Exception) {}
                        }
                    }
                }
            } catch (e: Exception) {
                // ignore
            }
        }.start()
    }

    fun testBellSound() {
        triggerPrayerNotificationSound()
    }



    private fun parseTimeToSecs(timeStr: String): Int {
        val parts = timeStr.split(":")
        if (parts.size >= 2) {
            return (parts[0].toIntOrNull() ?: 0) * 3600 + (parts[1].toIntOrNull() ?: 0) * 60
        }
        return 0
    }

    private fun formatSecsToClock(secs: Int): String {
        val h = (secs / 3600) % 24
        val m = (secs % 3600) / 60
        val isPm = h >= 12
        val h12 = if (h % 12 == 0) 12 else h % 12
        return String.format(Locale.US, "%02d:%02d %s", h12, m, if (isPm) "PM" else "AM")
    }

    private fun formatRemainingTimeEn(totalSecs: Int, name: String): String {
        val hrs = totalSecs / 3600
        val mins = (totalSecs % 3600) / 60
        val secs = totalSecs % 60
        val builder = StringBuilder("Next is ").append(name).append(" in ")
        if (hrs > 0) builder.append(hrs).append("h ")
        if (mins > 0 || hrs > 0) builder.append(mins).append("m ")
        builder.append(secs).append("s")
        return builder.toString()
    }

    private fun formatRemainingTimeUr(totalSecs: Int, name: String): String {
        val hrs = totalSecs / 3600
        val mins = (totalSecs % 3600) / 60
        val secs = totalSecs % 60
        val builder = StringBuilder("اگلی نماز (").append(name).append(") ")
        if (hrs > 0) builder.append(hrs).append(" گھنٹے ")
        if (mins > 0 || hrs > 0) builder.append(mins).append(" منٹ ")
        builder.append(secs).append(" سیکنڈ میں ہے")
        return builder.toString()
    }

    // Toggle a checked prayer log activity
    fun togglePrayerLogged(prayerKey: String) {
        viewModelScope.launch {
            val date = todayDateString.value
            val currentLog = repository.getLogForDateSync(date) ?: PrayerLog(date = date)
            val updatedLog = when (prayerKey.lowercase()) {
                "fajar" -> currentLog.copy(fajarLogged = !currentLog.fajarLogged)
                "dhuhr" -> currentLog.copy(dhuhrLogged = !currentLog.dhuhrLogged)
                "asr" -> currentLog.copy(asrLogged = !currentLog.asrLogged)
                "maghrib" -> currentLog.copy(maghribLogged = !currentLog.maghribLogged)
                "isha" -> currentLog.copy(ishaLogged = !currentLog.ishaLogged)
                else -> currentLog
            }
            repository.saveOrUpdateLog(updatedLog)
        }
    }

    // Custom Location database modifiers
    fun selectActiveCity(cityName: String) {
        viewModelScope.launch {
            locationFetchJob?.cancel()
            _locationUiState.value = LocationUiState.Idle
            val currentPref = repository.getPreferencesSync()
            repository.updatePreferences(
                currentPref.copy(
                    selectedCityName = cityName,
                    autoLocationEnabled = false
                )
            )
        }
    }

    fun addNewLocation(name: String, lat: Double, lng: Double, tzOffset: Double) {
        viewModelScope.launch {
            // Save to database
            repository.addCustomLocation(name, lat, lng, tzOffset)
            // Auto select new location
            selectActiveCity(name)
        }
    }

    fun deleteSavedLocation(name: String) {
        viewModelScope.launch {
            repository.removeLocation(name)
            // If active city is deleted, reset to Lahore or a predefined
            val currentPref = repository.getPreferencesSync()
            if (currentPref.selectedCityName.lowercase() == name.lowercase()) {
                repository.updatePreferences(currentPref.copy(selectedCityName = "Lahore"))
            }
        }
    }

    // Preference modifiers
    fun updateLanguage(isUrdu: Boolean) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            repository.updatePreferences(cur.copy(isUrdu = isUrdu))
        }
    }

    fun updateCalculationMethod(methodName: String) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            repository.updatePreferences(cur.copy(calculationMethod = methodName))
        }
    }

    fun updateAsrMethod(schoolName: String) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            repository.updatePreferences(cur.copy(asrJuristic = schoolName))
        }
    }

    fun updateHijriAdjustment(offset: Int) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            repository.updatePreferences(cur.copy(hijriOffsetDays = offset))
        }
    }

    fun toggleAutoLocation(enabled: Boolean) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            repository.updatePreferences(cur.copy(autoLocationEnabled = enabled))
            if (enabled) {
                requestSingleLocationUpdate()
            } else {
                locationFetchJob?.cancel()
                _locationUiState.value = LocationUiState.Idle
            }
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) {
            toggleAutoLocation(true)
        } else {
            viewModelScope.launch {
                val cur = repository.getPreferencesSync()
                repository.updatePreferences(cur.copy(autoLocationEnabled = false))
                _locationUiState.value = LocationUiState.PermissionDenied
            }
        }
    }

    fun clearLocationStatus() {
        _locationUiState.value = LocationUiState.Idle
    }

    fun requestSingleLocationUpdate() {
        val context = getApplication<Application>()
        if (!LocationHelper.hasLocationPermission(context)) {
            _locationUiState.value = LocationUiState.PermissionDenied
            return
        }

        locationFetchJob?.cancel()
        locationFetchJob = viewModelScope.launch {
            _locationUiState.value = LocationUiState.Detecting
            when (val result = LocationHelper.fetchCurrentLocation(context)) {
                is LocationFetchResult.Success -> {
                    val cur = repository.getPreferencesSync()
                    repository.updatePreferences(
                        cur.copy(
                            autoLocationEnabled = true,
                            autoLatitude = result.latitude,
                            autoLongitude = result.longitude,
                            autoTimezone = result.timezoneOffsetHours,
                            autoLocationName = result.locationName
                        )
                    )
                    _locationUiState.value = LocationUiState.Detected(result.locationName)
                }
                is LocationFetchResult.PermissionDenied -> {
                    _locationUiState.value = LocationUiState.PermissionDenied
                }
                is LocationFetchResult.LocationServicesDisabled -> {
                    _locationUiState.value = LocationUiState.LocationDisabled
                }
                is LocationFetchResult.Error -> {
                    _locationUiState.value = LocationUiState.Error(result.message)
                }
            }
        }
    }

    fun updateSoundOn(enabled: Boolean) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            if (cur != null) {
                repository.updatePreferences(cur.copy(soundOn = enabled))
            }
        }
    }

    fun updateJamaatEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            if (cur != null) {
                repository.updatePreferences(cur.copy(jamaatEnabled = enabled))
            }
        }
    }

    fun updateJamaatOffsets(fajar: Int, dhuhr: Int, asr: Int, maghrib: Int, isha: Int) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            if (cur != null) {
                repository.updatePreferences(
                    cur.copy(
                        fajarJamaatOffset = fajar,
                        dhuhrJamaatOffset = dhuhr,
                        asrJamaatOffset = asr,
                        maghribJamaatOffset = maghrib,
                        ishaJamaatOffset = isha
                    )
                )
            }
        }
    }

    fun updateTasbihState(count: Int, index: Int) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            if (cur != null) {
                repository.updatePreferences(cur.copy(tasbihCount = count, selectedTasbihIndex = index))
            }
        }
    }

    fun updateIndividualPrayerSound(prayer: String, enabled: Boolean) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            if (cur != null) {
                val updated = when (prayer.lowercase()) {
                    "fajar" -> cur.copy(soundOnFajar = enabled)
                    "dhuhr" -> cur.copy(soundOnDhuhr = enabled)
                    "asr" -> cur.copy(soundOnAsr = enabled)
                    "maghrib" -> cur.copy(soundOnMaghrib = enabled)
                    "isha" -> cur.copy(soundOnIsha = enabled)
                    else -> cur
                }
                repository.updatePreferences(updated)
            }
        }
    }

    fun updateChimeSoundIndex(index: Int) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            if (cur != null) {
                repository.updatePreferences(cur.copy(chimeSoundIndex = index))
            }
        }
    }

    fun updateAmbientTrackIndex(index: Int) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            if (cur != null) {
                repository.updatePreferences(cur.copy(ambientTrackIndex = index))
            }
        }
    }

    fun updateClockThemeIndex(index: Int) {
        viewModelScope.launch {
            val cur = repository.getPreferencesSync()
            if (cur != null) {
                repository.updatePreferences(cur.copy(clockThemeIndex = index))
            }
        }
    }

    // HADITH OF THE DAY STATE & ACTIONS
    private val _currentHadith = MutableStateFlow(HadithProvider.getDailyHadith())
    val currentHadith: StateFlow<Hadith> = _currentHadith.asStateFlow()

    private val _hadithReflection = MutableStateFlow<Pair<String, String>?>(null)
    val hadithReflection: StateFlow<Pair<String, String>?> = _hadithReflection.asStateFlow()

    private val _isHadithLoading = MutableStateFlow(false)
    val isHadithLoading: StateFlow<Boolean> = _isHadithLoading.asStateFlow()

    private val _hadithError = MutableStateFlow<String?>(null)
    val hadithError: StateFlow<String?> = _hadithError.asStateFlow()

    fun generateReflectionForCurrentHadith() {
        viewModelScope.launch {
            _isHadithLoading.value = true
            _hadithError.value = null
            try {
                val result = GeminiService.getDailyHadithReflection(_currentHadith.value)
                if (result != null) {
                    _hadithReflection.value = result
                } else {
                    _hadithError.value = "Unable to generate reflection. Please confirm your API key is active in the Secrets panel."
                }
            } catch (e: Exception) {
                _hadithError.value = "Error: ${e.localizedMessage}"
            } finally {
                _isHadithLoading.value = false
            }
        }
    }

    fun fetchNewHadithViaAI() {
        viewModelScope.launch {
            _isHadithLoading.value = true
            _hadithError.value = null
            _hadithReflection.value = null
            try {
                val newHadith = GeminiService.fetchDynamicHadith()
                if (newHadith != null) {
                    _currentHadith.value = newHadith
                } else {
                    _hadithError.value = "Unable to fetch new Hadith from AI. Please confirm your API key is active in the Secrets panel."
                }
            } catch (e: Exception) {
                _hadithError.value = "Error: ${e.localizedMessage}"
            } finally {
                _isHadithLoading.value = false
            }
        }
    }

    fun resetToDailyHadith() {
        _currentHadith.value = HadithProvider.getDailyHadith()
        _hadithReflection.value = null
        _hadithError.value = null
    }
}

class ClockViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClockViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClockViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
