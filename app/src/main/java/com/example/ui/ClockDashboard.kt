package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppPreference
import com.example.data.CustomLocation
import com.example.data.Hadith
import com.example.data.PrayerTimesCalculator
import com.example.data.PrayerTimesCalculator.CalculationMethod
import com.example.data.PrayerTimesCalculator.AsrJuristic
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.content.Context
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer

// Theme Colors for visual aesthetic
private val SpiritualDarkBg = Color(0xFF090D16) // Deep starry sky
private val AccentGold = Color(0xFFFFC107)      // Radiant Gold for alerts/highlights
private val EmeraldPrimary = Color(0xFF00A86B)  // Vibrant emerald
private val EmeraldSecondary = Color(0xFF064E3B)// Rich forest emerald
private val DeepSlateSurface = Color(0xFF131B2E)// Premium surface

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ClockDashboard(
    viewModel: ClockViewModel,
    modifier: Modifier = Modifier
) {
    val currentTime by viewModel.currentTime.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val activeCity by viewModel.activeCity.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
    val todayPrayerLog by viewModel.todayPrayerLog.collectAsStateWithLifecycle()
    val currentHijriDate by viewModel.currentHijriDate.collectAsStateWithLifecycle()
    val nextPrayerDetails by viewModel.nextPrayerDetails.collectAsStateWithLifecycle()
    val locationsList by viewModel.locations.collectAsStateWithLifecycle()
    val currentHadith by viewModel.currentHadith.collectAsStateWithLifecycle()
    val hadithReflection by viewModel.hadithReflection.collectAsStateWithLifecycle()
    val isHadithLoading by viewModel.isHadithLoading.collectAsStateWithLifecycle()
    val hadithError by viewModel.hadithError.collectAsStateWithLifecycle()

    var showLocationDialog by remember { mutableStateOf(false) }
    var showAddLocationDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showStandbyClockDialog by remember { mutableStateOf(false) }

    // Helpers based on translations
    val isUrdu = preferences.isUrdu

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(SpiritualDarkBg),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Azan Alarm Icon",
                            tint = AccentGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = if (isUrdu) "القرآن کلاک" else "Al-Noor clock",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = if (isUrdu) "نماز کے اوقات اور کلاک" else "Core Clock & Prayers",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                            )
                        }
                    }
                },
                actions = {
                    // Bilingual language switcher pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable { viewModel.updateLanguage(!isUrdu) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Toggle Language",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isUrdu) "English" else "اردو",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    IconButton(
                        onClick = { showStandbyClockDialog = true },
                        modifier = Modifier.testTag("open_standby_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Open Standby Bedside Clock",
                            tint = AccentGold
                        )
                    }

                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Open Calculation Method Settings",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Title Panel: Active Location Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("location_picker_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSlateSurface.copy(alpha = 0.85f)),
                onClick = { showLocationDialog = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(EmeraldSecondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Location Pin",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = activeCity.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                                if (preferences.autoLocationEnabled) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(AccentGold.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "GPS",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                color = AccentGold
                                            )
                                        )
                                    }
                                }
                            }
                            Text(
                                text = String.format(Locale.US, "Lat: %.3f, Lng: %.3f (GMT+%d)", activeCity.latitude, activeCity.longitude, activeCity.timezoneOffset.toInt()),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isUrdu) "بدلیں" else "Change",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Change Location Icon",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Beautiful Large Live Clock Frame
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                shape = RoundedCornerShape(24.dp),
                color = DeepSlateSurface.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            // Subtly draw decorative clock circular markings with glowing emerald radial lines
                            drawCircle(
                                color = EmeraldPrimary.copy(alpha = 0.05f),
                                radius = size.height * 0.45f,
                                center = Offset(size.width * 0.15f, size.height * 0.5f),
                                style = Stroke(width = 2f)
                            )
                        }
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        // Digital Clock display
                        val timeFormatter = SimpleDateFormat("hh:mm", Locale.US)
                        val secondsFormatter = SimpleDateFormat("ss", Locale.US)
                        val amPmFormatter = SimpleDateFormat("a", Locale.US)
                        
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = timeFormatter.format(currentTime.time),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 58.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    letterSpacing = (-1).sp
                                )
                            )
                            Column(
                                modifier = Modifier.padding(bottom = 8.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = ":" + secondsFormatter.format(currentTime.time),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = AccentGold
                                    )
                                )
                                Text(
                                    text = amPmFormatter.format(currentTime.time),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Live Greg and Hijri dates
                        val formattedGregDate = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(currentTime.time)
                        Text(
                            text = formattedGregDate,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Custom Hijri date string
                        val hijriStr = if (isUrdu) {
                            "${currentHijriDate.day} ${currentHijriDate.monthNameUrdu} ${currentHijriDate.year}ھ"
                        } else {
                            "${currentHijriDate.day} ${currentHijriDate.monthNameEnglish}, ${currentHijriDate.year} AH"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(AccentGold)
                            )
                            Text(
                                text = hijriStr,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AccentGold
                                )
                            )
                        }
                    }

                    // A subtle custom graphic representation of the sun or moon in the background corner
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.CenterEnd)
                            .drawBehind {
                                // Draw crescent and elegant star
                                val path = androidx.compose.ui.graphics.Path().apply {
                                    addOval(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
                                }
                                drawArc(
                                    color = EmeraldPrimary.copy(alpha = 0.15f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 4f)
                                )
                                // Pulsing sun/moon core glow element
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(EmeraldPrimary.copy(alpha = 0.2f), Color.Transparent),
                                        center = Offset(size.width * 0.5f, size.height * 0.5f)
                                    ),
                                    radius = size.width * 0.45f
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Kaaba/Mosque direction indicator",
                                tint = EmeraldPrimary.copy(alpha = 0.5f),
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (isUrdu) "قبلہ" else "Qibla 262°",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // Real-Time Next Prayer Countdown Panel
            nextPrayerDetails?.let { details ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = EmeraldSecondary.copy(alpha = 0.4f)
                    ),
                    border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(AccentGold)
                                )
                                Text(
                                    text = if (isUrdu) "اگلی نماز: ${details.nameUrdu}" else "Next Prayer: ${details.nameEnglish}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isUrdu) details.countdownDescriptionUrdu else details.countdownDescription,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = AccentGold
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = details.timeDisplay,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // MULTI-TAB NAVIGATION ROW (Responsive Horizontal Scroll Selection)
            var activeTab by remember { mutableStateOf(0) }
            
            // Local Helper method to parse hh:mm time and add Sunni Congregational offsets
            fun calculateJamaatTime(timeStr: String, offsetMins: Int): String {
                try {
                    val parts = timeStr.split(":")
                    if (parts.size >= 2) {
                        val hr = parts[0].toIntOrNull() ?: 0
                        val mn = parts[1].toIntOrNull() ?: 0
                        val totalMins = hr * 60 + mn + offsetMins
                        val finalHr = (totalMins / 60) % 24
                        val finalMn = totalMins % 60
                        val isPm = finalHr >= 12
                        val hr12 = if (finalHr % 12 == 0) 12 else finalHr % 12
                        return String.format(Locale.US, "%02d:%02d %s", hr12, finalMn, if (isPm) "PM" else "AM")
                    }
                } catch (e: Exception) {
                    // fall back
                }
                return timeStr
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    Triple(0, if (isUrdu) "اوقات و اذان" else "Al-Noor Clock", Icons.Default.Home),
                    Triple(1, if (isUrdu) "چھ کلمات" else "Six Kalimas", Icons.Default.Info),
                    Triple(2, if (isUrdu) "تلاوت قرآن" else "Holy Quran", Icons.Default.Star),
                    Triple(3, if (isUrdu) "تسبیح کاؤنٹر" else "Tasbih Counter", Icons.Default.Refresh),
                    Triple(4, if (isUrdu) "اسلامی گائیڈ" else "Islamic Items", Icons.Default.List)
                )

                tabs.forEach { (index, title, icon) ->
                    val isSelected = activeTab == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) EmeraldPrimary else DeepSlateSurface)
                            .border(1.dp, if (isSelected) EmeraldPrimary else Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                            .clickable { activeTab = index }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("tab_chip_$index"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }
                }
            }

            // CONTROLLER PANELS BASED ON ACTIVETAB
            when (activeTab) {
                0 -> {
                    // TAB 0: CLASSIC AZAN CLOCK & SUNNI CONGREGATIONAL TRACKER
                    Text(
                        text = if (isUrdu) "آج کے اوقات اور نماز ریکارڈ" else "Daily Prayer Times & Tracker",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    // Grid of prayer cards
                    val prayerList = listOf(
                        Triple("Fajar", "فجر", prayerTimes.fajar),
                        Triple("Sunrise", "سورج طلوع", prayerTimes.sunrise),
                        Triple("Dhuhr", "ظہر", prayerTimes.dhuhr),
                        Triple("Asr", "عصر", prayerTimes.asr),
                        Triple("Maghrib", "مغرب", prayerTimes.maghrib),
                        Triple("Isha", "عشاء", prayerTimes.isha)
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        prayerList.forEach { prayer ->
                            val nameEn = prayer.first
                            val nameUr = prayer.second
                            val timeStr = prayer.third

                            val isNext = nextPrayerDetails?.nameEnglish == nameEn
                            val isCompleted = when (nameEn.lowercase()) {
                                "fajar" -> todayPrayerLog.fajarLogged
                                "dhuhr" -> todayPrayerLog.dhuhrLogged
                                "asr" -> todayPrayerLog.asrLogged
                                "maghrib" -> todayPrayerLog.maghribLogged
                                "isha" -> todayPrayerLog.ishaLogged
                                else -> false
                            }
                            val isDecorativeOnly = nameEn == "Sunrise"

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("prayer_card_${nameEn.lowercase()}"),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        isNext -> EmeraldSecondary.copy(alpha = 0.9f)
                                        isCompleted -> DeepSlateSurface.copy(alpha = 0.5f)
                                        else -> DeepSlateSurface
                                    }
                                ),
                                border = BorderStroke(
                                    width = if (isNext) 2.dp else 1.dp,
                                    color = when {
                                        isNext -> EmeraldPrimary
                                        isCompleted -> EmeraldPrimary.copy(alpha = 0.4f)
                                        else -> Color.White.copy(alpha = 0.05f)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isNext -> AccentGold.copy(alpha = 0.2f)
                                                        isCompleted -> EmeraldPrimary.copy(alpha = 0.2f)
                                                        else -> Color.White.copy(alpha = 0.05f)
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when {
                                                    isCompleted -> Icons.Default.Check
                                                    isNext -> Icons.Default.PlayArrow
                                                    else -> Icons.Default.Notifications
                                                },
                                                contentDescription = "Prayer state icon",
                                                tint = when {
                                                    isNext -> AccentGold
                                                    isCompleted -> EmeraldPrimary
                                                    else -> Color.White.copy(alpha = 0.4f)
                                                },
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = if (isUrdu) nameUr else nameEn,
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isNext) AccentGold else Color.White
                                                    )
                                                )
                                                if (isNext) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(AccentGold.copy(alpha = 0.15f))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = if (isUrdu) "فعال" else "ACTIVE",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 8.sp,
                                                                color = AccentGold
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                            
                                            // Secondary language caption
                                            Text(
                                                text = if (isUrdu) nameEn else nameUr,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color.White.copy(alpha = 0.4f)
                                                )
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        val parsedTime = try {
                                            val parts = timeStr.split(":")
                                            val hr = parts[0].toInt()
                                            val mn = parts[1].toInt()
                                            val isPm = hr >= 12
                                            val hr12 = if (hr % 12 == 0) 12 else hr % 12
                                            String.format(Locale.US, "%02d:%02d %s", hr12, mn, if (isPm) "PM" else "AM")
                                        } catch (e: Exception) {
                                            timeStr
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = parsedTime,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                            )
                                            
                                            // SUNNI CONGREGATIONAL PRAYER JAME 'AT INDICATIONS
                                            if (preferences.jamaatEnabled && !isDecorativeOnly) {
                                                val offsetValue = when (nameEn.lowercase()) {
                                                    "fajar" -> preferences.fajarJamaatOffset
                                                    "dhuhr" -> preferences.dhuhrJamaatOffset
                                                    "asr" -> preferences.asrJamaatOffset
                                                    "maghrib" -> preferences.maghribJamaatOffset
                                                    "isha" -> preferences.ishaJamaatOffset
                                                    else -> 0
                                                }
                                                val jamaatClockStr = calculateJamaatTime(timeStr, offsetValue)
                                                Text(
                                                    text = if (isUrdu) "جماعت: $jamaatClockStr" else "Jama'at: $jamaatClockStr",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = AccentGold.copy(alpha = 0.9f),
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 11.sp
                                                    ),
                                                    modifier = Modifier.padding(top = 2.dp)
                                                )
                                            }
                                        }

                                        if (!isDecorativeOnly) {
                                            IconButton(
                                                onClick = { viewModel.togglePrayerLogged(nameEn) },
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .testTag("log_checkbox_${nameEn.lowercase()}")
                                            ) {
                                                Icon(
                                                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                                                    contentDescription = "Mark done button",
                                                    tint = if (isCompleted) EmeraldPrimary else Color.White.copy(alpha = 0.25f),
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.width(40.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Curated Dynamic 'Hadith of the Day' Component
                    HadithOfTheDayComponent(
                        viewModel = viewModel,
                        isUrdu = isUrdu,
                        currentHadith = currentHadith,
                        hadithReflection = hadithReflection,
                        isHadithLoading = isHadithLoading,
                        hadithError = hadithError
                    )
                }

                1 -> {
                    // TAB 1: SIX KALIMAS STUDY PANEL (Beautiful swipeable/expanded layouts)
                    data class Kalima(val num: String, val titleEn: String, val titleUr: String, val arabic: String, val translit: String, val eng: String, val urd: String)
                    val kalimas = listOf(
                        Kalima(
                            "1", "Tayyabah (Belief)", "طیبہ (پاکیزگی)",
                            "لَا إِلٰهَ إِلَّا اللهُ مُحَمَّدٌ رَسُولُ اللهِ",
                            "La ilaha illallah Muhammadur Rasulullah",
                            "There is no God but Allah, and Muhammad is His Messenger.",
                            "اللہ کے سوا کوئی معبود نہیں اور حضرت محمد صلی اللہ علیہ وسلم اللہ کے سچے رسول ہیں۔"
                        ),
                        Kalima(
                            "2", "Shahadah (Witness)", "شہادت (گواہی)",
                            "أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
                            "Ashhadu al la ilaha illallahu wahdahu la sharika lahu wa ashhadu anna Muhammadan abduhu wa rasuluhu",
                            "I bear witness that there is no God but Allah, He is alone, without partner; and I bear witness that Muhammad is His servant and His Messenger.",
                            "میں گواہی دیتا ہوں کہ اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے، اور میں گواہی دیتا ہوں کہ حضرت محمد صلی اللہ علیہ وسلم اس کے بندے اور رسول ہیں۔"
                        ),
                        Kalima(
                            "3", "Tamjeed (Glorification)", "تمجید (بزرگی)",
                            "سُبْحَانَ اللهِ وَالْحَمْدُ للهِ وَلَا إِلٰهَ إِلَّا اللهُ وَاللهُ أَكْبَرُ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ الْعَلِيِّ الْعَظِيمِ",
                            "Subhanallahi walhamdulillahi wa la ilaha illallahu wallahu akbar wa la hawla wa la quwwata illa billahil aliyyil azim",
                            "Glory be to Allah, and all praise is to Allah, and there is no God but Allah, and Allah is the Greatest; and there is no power nor strength except from Allah, the Most High, the Most Supreme.",
                            "پاک ہے اللہ، اور تمام تعریفیں اللہ ہی کے لیے ہیں، اور اللہ کے سوا کوئی معبود نہیں، اور اللہ سب سے بڑا ہے، اور گناہوں سے بچنے کی طاقت اور نیکی کرنے کی ہمت نہیں مگر اللہ عالی مقام کی طرف سے۔"
                        ),
                        Kalima(
                            "4", "Tawheed (Oneness)", "توحید (ایک ہونا)",
                            "لَا إِلٰهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، يُحْيِي وَيُمِيتُ، وَهُوَ حَيٌّ لَا يَمُوتُ أَبَدًا أَبَدًا، ذُو الْجَلَالِ وَالْإِكْرَامِ، بِيَدِهِ الْخَيْرُ، وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
                            "La ilaha illallahu wahdahu la sharika lahu lahul mulku wa lahul hamdu yuhyi wa yumitu wa huwa hayyul la yamutu abadan abada. Dhul jalali wal ikrami biyadihil khairu wa huwa ala kulli shai'in qadir",
                            "There is no God but Allah, He is alone, having no partner. His is the sovereignty, and His is the praise. He gives life and causes death, and He is alive, never dying. Owner of majesty and honor, in His hand is all goodness, and He is capable of all things.",
                            "اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے اس کا کوئی شریک نہیں، اسی کی بادشاہی ہے، اور اسی کے لیے تعریف ہے، وہی زندہ کرتا ہے اور مارتا ہے اور وہ ہمیشہ ہمیشہ زندہ ہے کبھی نہیں مرے گا، عظمت اور برکت والا ہے، بھلائی اسی کے ہاتھ میں ہے اور وہ ہر چیز پر قادر ہے۔"
                        ),
                        Kalima(
                            "5", "Istighfar (Forgiveness)", "استغفار (توبہ)",
                            "أَسْتَغْفِرُ اللهَ رَبِّي مِنْ كُلِّ ذَنْبٍ أَذْنَبْتُهُ عَمْدًا أَوْ خَطَأً سِرًّا أَوْ عَلَانِيَةً وَأَتُوبُ إِلَيْهِ مِنَ الذَّنْبِ الَّذِي أَعْلَمُ وَمِنَ الذَّنْبِ الَّذِي لَا أَعْلَمُ، إِنَّكَ أَنْتَ عَلَّامُ الْغُيُوبِ وَسَتَّارُ الْعُيُوبِ وَغَفَّارُ الذُّنُوبِ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ الْعَلِيِّ الْعَظِيمِ",
                            "Astaghfirullaha rabbi min kulli dhanbin adnabtuhu amdan aw khata'an sirran aw alaniyaten wa atubu ilaihi minadh dhanbille dhi alamu wa minadh dhanbille dhi la alamu innaka anta allamul ghuyubi wa sattarul uyubi wa ghaffarudh dhunubi wa la hawla wa la quwwata illa billahil aliyyil azim",
                            "I seek forgiveness from Allah, my Lord, for every sin I committed, intentionally or accidentally, secretly or openly, and I turn to Him in repentance from the sin I know and the sin I do not know. Indeed, You are the Knower of secrets, the Concealer of faults, and the Forgiver of sins, and there is no power nor strength except from Allah, the Most High, the Most Exalted.",
                            "میں اللہ سے اپنے تمام گناہوں کی معافی مانگتا ہوں جو میں نے جان بوجھ کر یا بھول کر، چھپ کر یا ظاہر ہو کر کیے، اور میں اس گناہ سے توبہ کرتا ہوں جس کو میں جانتا ہوں اور اس گناہ سے بھی جس کو میں نہیں جانتا، بے شک تو غیبوں کا جاننے والا اور گناہوں کا بخشنے والا ہے۔"
                        ),
                        Kalima(
                            "6", "Rad-de-Kufr (Disbelief Rejection)", "ردِ کفر (انکارِ کفر)",
                            "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ أَنْ أُشْرِكَ بِكَ شَيْئًا وَأَنَا أَعْلَمُ بِهِ، وَأَسْتَغْفِرُكَ لِمَا لَا أَعْلَمُ بِهِ، تُبْتُ عَنْهُ وَتَبَرَّأْتُ مِنَ الْكُفْرِ وَالشِّرْکِ وَالْکَذِبِ وَالْغِيبَةِ وَالْبِدْعَةِ وَالنَّمِيمَةِ وَالْفَوَاحِشِ وَالْبُهْتَانِ وَالْمَعَاصِي كُلِّهَا، وَأَسْلَمْتُ وَأَقُولُ لَا إِلٰهَ إِلَّا اللهُ مُحَمَّدٌ رَسُولُ اللهِ",
                            "Allahumma inni a'udhu bika min an ushrika bika shaian wa ana a'lamu bih wa astaghfiruka lima la a'lamu bih tubtu anhu wa tabarratu minal kufri washshirki walkadhbi walghaybati walbid'ati wannamimati wal fawahishi walbuhtani wal ma'asi kulliha wa aslamtu wa aqulu la ilaha illallahu Muhammadur Rasulullah",
                            "O Allah! I seek refuge in You from associating anything with You while I know it, and I seek Your forgiveness for that which I do not know. I repent from it and free myself from disbelief, polytheism, falsehood, backbiting, innovation, slander, obscenities, libel, and all sins, and I submit and say: There is no God but Allah, Muhammad is His Messenger.",
                            "اے اللہ! میں تیری پناہ مانگتا ہوں اس بات سے کہ میں کسی چیز کو تیرے ساتھ شریک کروں جانتے بوجھتے، اور تجھ سے معافی مانگتا ہوں اس گناہ کی جس کا مجھے علم نہیں۔ میں نے اس سے توبہ کی اور مبرّٰی ہوا کفر، شرک، جھوٹ، غیبت اور تمام گناہوں سے، اور میں کہتا ہوں کہ اللہ کے سوا کوئی معبود نہیں اور حضرت محمد صلی اللہ علیہ وسلم اللہ کے رسول ہیں۔"
                        )
                    )

                    var selectedKalimaNum by remember { mutableStateOf("1") }

                    Text(
                        text = if (isUrdu) "چھ کلماتِ اسلام" else "Understand the Six Kalimas of Islam",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )

                    // Kalima Number Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        kalimas.forEach { k ->
                            val isSelected = selectedKalimaNum == k.num
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) EmeraldPrimary else DeepSlateSurface)
                                    .border(1.dp, if (isSelected) AccentGold else Color.White.copy(alpha = 0.1f), CircleShape)
                                    .clickable { selectedKalimaNum = k.num },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = k.num,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // Active Kalima Display Card
                    val activeKalima = kalimas.find { it.num == selectedKalimaNum } ?: kalimas[0]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "کلمہ نمبر ${activeKalima.num}: ${activeKalima.titleUr}" else "Kalima #${activeKalima.num}: ${activeKalima.titleEn}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = AccentGold,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            // Arabic Presentation (Large font size, center aligned, premium line height)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.02f)
                            ) {
                                Text(
                                    text = activeKalima.arabic,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = 24.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 38.sp
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                )
                            }

                            // Transliteration
                            Column {
                                Text(
                                    text = "Transliteration:",
                                    style = MaterialTheme.typography.labelSmall.copy(color = AccentGold, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = activeKalima.translit,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f), fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                )
                            }

                            // English Translation
                            Column {
                                Text(
                                    text = "English Translation:",
                                    style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = activeKalima.eng,
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                                )
                            }

                            // Urdu Translation
                            Column {
                                Text(
                                    text = "اردو ترجمہ:",
                                    style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = activeKalima.urd,
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White, textAlign = TextAlign.Right),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: HOLY QURAN CLASSROOM READER
                    data class QuranVerse(val ar: String, val en: String, val ur: String)
                    data class SurahDetails(val nameEn: String, val nameAr: String, val meaning: String, val verses: List<QuranVerse>)
                    
                    val surahs = listOf(
                        SurahDetails(
                            "Surah Al-Fatiha", "الفاتحة", "The Opening",
                            listOf(
                                QuranVerse("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Beneficent, the Merciful.", "اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔"),
                                QuranVerse("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Praise be to Allah, Lord of the Worlds.", "تمام تعریفیں اللہ ہی کے لیے ہیں جو تمام جہانوں کا پالنے والا ہے۔"),
                                QuranVerse("الرَّحْمَٰنِ الرَّحِيمِ", "The Beneficent, the Merciful.", "بڑا مہربان نہایت رحم والا ہے۔"),
                                QuranVerse("مَالِكِ يَوْمِ الدِّينِ", "Master of the Day of Judgment.", "جزاء کے دن کا مالک ہے۔"),
                                QuranVerse("إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "You alone we worship and You alone we ask for help.", "ہم تیری ہی عبادت کرتے ہیں اور تجھ ہی سے مدد مانگتے ہیں۔"),
                                QuranVerse("اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide us to the straight path.", "ہمیں سیدھے راستے پر چلا۔"),
                                QuranVerse("صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "The path of those upon whom You have bestowed favor, not of those who earned wrath or went astray.", "ان لوگوں کے راستے پر جن پر تو نے انعام کیا، نہ کہ ان پر جن پر غضب ڈھایا گیا اور نہ گمراہوں کے۔")
                            )
                        ),
                        SurahDetails(
                            "Surah Al-Ikhlas", "الإخلاص", "The Sincerity",
                            listOf(
                                QuranVerse("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Beneficent, the Merciful.", "اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔"),
                                QuranVerse("قُلْ هُوَ اللَّهُ أَحَدٌ", "Say: He is Allah, the Absolute One.", "فرما دیجئے: وہ اللہ ایک ہے۔"),
                                QuranVerse("اللَّهُ الصَّمَدُ", "Allah, the Eternal, Self-Sufficient.", "اللہ بے نیاز اور سب کا سہارا ہے۔"),
                                QuranVerse("لَمْ يَلِدْ وَلَمْ يُولَدْ", "He does not beget, nor was He begotten.", "نہ اس سے کوئی پیدا ہوا ہے اور نہ وہ کسی سے پیدا ہوا ہے۔"),
                                QuranVerse("وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "And there is none comparable to Him.", "اور اس کا کوئی ہمسر نہیں ہے۔")
                            )
                        ),
                        SurahDetails(
                            "Surah Al-Falaq", "الفلق", "The Daybreak",
                            listOf(
                                QuranVerse("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Beneficent, the Merciful.", "اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔"),
                                QuranVerse("قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Say: I seek refuge in the Lord of daybreak.", "کہہ دیجئے: میں پناہ مانگتا ہوں صبح کے رب کی رب العزت کی۔"),
                                QuranVerse("مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created.", "ہر اس چیز کے شر سے جو اس نے پیدا کی ہے۔"),
                                QuranVerse("وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles.", "اور اندھیری رات کے شر سے جب وہ چھا جائے۔"),
                                QuranVerse("وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "And from the evil of the blowers in knots.", "اور گرہوں میں پھونک مارنے والیوں کے شر سے۔"),
                                QuranVerse("وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.", "اور حسد کرنے والے کے شر سے جب وہ حسد کرے۔")
                            )
                        ),
                        SurahDetails(
                            "Surah An-Nas", "الناس", "Mankind",
                            listOf(
                                QuranVerse("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Beneficent, the Merciful.", "اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔"),
                                QuranVerse("قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say: I seek refuge in the Lord of mankind.", "کہہ دیجئے: میں انسانوں کے مالک و پروردگار کی پناہ مانگتا ہوں۔"),
                                QuranVerse("مَلِكِ النَّاسِ", "The Sovereign of mankind.", "جو تمام انسانوں کا بادشاہ ہے۔"),
                                QuranVerse("إِلَٰهِ النَّاسِ", "The True God of mankind.", "جو انسانوں کا سچا معبود ہے۔"),
                                QuranVerse("مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the whispering, retreating devil.", "وسوسہ ڈالنے والے وسوسہ گر کے شر سے جو پیچھے ہٹ جانے والا ہے۔"),
                                QuranVerse("الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers [evil warnings] into the breasts of mankind.", "جو لوگوں کے سینوں میں وسوسے ڈالتا ہے۔"),
                                QuranVerse("مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind.", "خواہ وہ جنات میں سے ہو یا انسانوں میں سے۔")
                            )
                        )
                    )

                    var selectedSurahIdx by remember { mutableStateOf(0) }
                    var isRecitingQuran by remember { mutableStateOf(false) }
                    var versePlayingIdx by remember { mutableStateOf(-1) }

                    // Launching automated audio pacing highlights
                    LaunchedEffect(isRecitingQuran, selectedSurahIdx) {
                        if (isRecitingQuran) {
                            val targetSurah = surahs[selectedSurahIdx]
                            for (idx in targetSurah.verses.indices) {
                                versePlayingIdx = idx
                                // Emit a gentle short synthesized tone representing melodic speech flow!
                                Thread {
                                    try {
                                        val toneG = android.media.ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION, 65)
                                        toneG.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 100)
                                    } catch (e: Exception) { /* ... */ }
                                }.start()
                                
                                delay(3500) // Delay per verse to let them focus-study
                            }
                            isRecitingQuran = false
                            versePlayingIdx = -1
                        } else {
                            versePlayingIdx = -1
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUrdu) "تلاوتِ قرآنِ پاک" else "Holy Quran Recitation Classes",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { isRecitingQuran = !isRecitingQuran },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isRecitingQuran) AccentGold.copy(alpha = 0.2f) else Color.Transparent)
                            ) {
                                Icon(
                                    imageVector = if (isRecitingQuran) Icons.Default.Close else Icons.Default.PlayArrow,
                                    contentDescription = "Read recitations aloud",
                                    tint = if (isRecitingQuran) AccentGold else EmeraldPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = if (isRecitingQuran) (if (isUrdu) "جاری ہے..." else "Audio Live") else (if (isUrdu) "تلاوت" else "Recite"),
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                            )
                        }
                    }

                    // Surah selection buttons
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        surahs.forEachIndexed { idx, surah ->
                            val isSelected = selectedSurahIdx == idx
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) EmeraldPrimary else DeepSlateSurface)
                                    .clickable { 
                                        selectedSurahIdx = idx 
                                        isRecitingQuran = false
                                        versePlayingIdx = -1
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (isUrdu) surah.nameAr else surah.nameEn,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    // Active Surah Content
                    val activeSurah = surahs[selectedSurahIdx]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = activeSurah.nameEn,
                                        style = MaterialTheme.typography.titleMedium.copy(color = AccentGold, fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "(${activeSurah.meaning})",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.5f))
                                    )
                                }
                                Text(
                                    text = activeSurah.nameAr,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            }

                            Divider(color = Color.White.copy(alpha = 0.08f))

                            // List of Verses inside the selected Surah
                            activeSurah.verses.forEachIndexed { vIdx, verse ->
                                val isHighlighted = versePlayingIdx == vIdx
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isHighlighted) EmeraldPrimary.copy(alpha = 0.15f) else Color.Transparent)
                                        .padding(8.dp)
                                        .border(if (isHighlighted) 1.dp else 0.dp, if (isHighlighted) EmeraldPrimary else Color.Transparent, RoundedCornerShape(8.dp))
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = verse.ar,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                color = if (isHighlighted) AccentGold else Color.White,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Right
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        
                                        Text(
                                            text = verse.en,
                                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.7f))
                                        )

                                        Text(
                                            text = verse.ur,
                                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.5f), textAlign = TextAlign.Right),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // TAB 3: DIGITAL TASBIH CLICKER & DUAS
                    val predefinedTasbihPhrases = listOf(
                        Pair("سُبْحَانَ اللهِ", "Subhan Allah (Glory be to Allah)"),
                        Pair("الْحَمْدُ للهِ", "Alhamdulillah (All praise to Allah)"),
                        Pair("اللهُ أَكْبَرُ", "Allahu Akbar (Allah is Greatest)"),
                        Pair("أَسْتَغْفِرُ اللهَ", "Astaghfirullah (I seek forgiveness)"),
                        Pair("صَلَّى اللهُ عَلَيْهِ وَآلِهِ وَسَلَّمَ", "Salutations upon Holy Prophet")
                    )

                    var localCount by remember { mutableStateOf(preferences.tasbihCount) }
                    var selectedIdx by remember { mutableStateOf(preferences.selectedTasbihIndex) }

                    // Sync changes continuously to viewmodel
                    val saveState: (Int, Int) -> Unit = { count, idx ->
                        localCount = count
                        selectedIdx = idx
                        viewModel.updateTasbihState(count, idx)
                    }

                    Text(
                        text = if (isUrdu) "ڈیجیٹل تسبیح کاؤنٹر" else "Digital Tasbih & Salutations",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )

                    // Selection buttons
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        predefinedTasbihPhrases.forEachIndexed { index, pair ->
                            val isChosen = selectedIdx == index
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isChosen) EmeraldSecondary.copy(alpha = 0.8f) else DeepSlateSurface)
                                    .clickable { saveState(localCount, index) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pair.first,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                                    )
                                    Text(
                                        text = pair.second,
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.5f))
                                    )
                                }
                                if (isChosen) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(AccentGold)
                                    )
                                }
                            }
                        }
                    }

                    // Large Clicker Ring
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val activePrompt = predefinedTasbihPhrases[selectedIdx]
                            Text(
                                text = activePrompt.first,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGold,
                                textAlign = TextAlign.Center
                            )

                            // Giant Tap Counter Button
                            Box(
                                modifier = Modifier
                                    .size(140.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(EmeraldPrimary.copy(alpha = 0.3f), EmeraldSecondary)
                                        )
                                    )
                                    .border(2.dp, AccentGold, CircleShape)
                                    .clickable {
                                        // Acoustic Click tick
                                        Thread {
                                            try {
                                                val dg = android.media.ToneGenerator(android.media.AudioManager.STREAM_SYSTEM, 60)
                                                dg.startTone(android.media.ToneGenerator.TONE_PROP_PROMPT, 60)
                                            } catch (e: Exception) { /* ignore */ }
                                        }.start()

                                        saveState(localCount + 1, selectedIdx)
                                    }
                                    .testTag("tasbih_tap_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = localCount.toString(),
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isUrdu) "ٹیپ کریں" else "TAP",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = AccentGold)
                                    )
                                }
                            }

                            // Controls Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                TextButton(
                                    onClick = { saveState(0, selectedIdx) },
                                    modifier = Modifier.testTag("tasbih_reset_button")
                                ) {
                                    Text(
                                        text = if (isUrdu) "ری سیٹ" else "RESET",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                4 -> {
                    // TAB 4: ISLAMIC GUIDE ELEMENTS (99 Names of Allah & Daily Duas)
                    var activePageSubMenu by remember { mutableStateOf(0) } // 0=99 Names, 1=Duas, 2=Qibla Compass, 3=Chimes

                    // Sub navigation bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val subTabs = listOf(
                            Triple(0, if (isUrdu) "٩٩ اسماء اﻟﺤﺴﻨﻰ" else "99 Names", Icons.Default.Favorite),
                            Triple(1, if (isUrdu) "مسنون دعائیں" else "Masnoon Duas", Icons.Default.Star),
                            Triple(2, if (isUrdu) "قبلہ کمپاس" else "Qibla Compass", Icons.Default.LocationOn),
                            Triple(3, if (isUrdu) "الارم چائمز" else "Alert Chimes", Icons.Default.Notifications)
                        )
                        subTabs.forEach { (index, title, icon) ->
                            val isSelected = activePageSubMenu == index
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) EmeraldPrimary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.04f))
                                    .border(1.dp, if (isSelected) AccentGold else Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                    .clickable { activePageSubMenu = index }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = title,
                                        tint = if (isSelected) AccentGold else Color.White.copy(alpha = 0.4f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (activePageSubMenu == 0) {
                        // 99 Names of Allah Table view
                        val names = listOf(
                            Triple("الرَّحْمَنُ", "The Beneficent", "نہایت مہربان"),
                            Triple("الرَّحِيمُ", "The Merciful", "نہایت رحم والا"),
                            Triple("الْمَلِکُ", "The Absolute Ruler", "حقیقی بادشاہ"),
                            Triple("الْقُدُّوسُ", "The Pure / Holy", "ہر عیب سے پاک"),
                            Triple("السَّلَامُ", "The Source of Peace", "سلامتی دینے والا"),
                            Triple("الْمُؤْمِنُ", "The Inspirer of Faith", "امن و امان دینے والا"),
                            Triple("الْمُهَيْمِنُ", "The Guardian / Preserver", "نگہبان و محافظ"),
                            Triple("الْعَزِیزُ", "The Victorious / Mighty", "غالب و با عزت"),
                            Triple("الْجَبَّارُ", "The Compeller / Restorer", "زبردست درست کرنے والا"),
                            Triple("الْمُتَکَبِّرُ", "The Supreme / Majestic", "بزرگی اور عظمت والا")
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            names.forEachIndexed { i, triple ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = DeepSlateSurface)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "#${i+1}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = AccentGold, fontWeight = FontWeight.Bold)
                                        )
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = triple.first,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = triple.second,
                                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = triple.third,
                                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.5f))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // मसून दुआएं / Essential Duas
                        val duas = listOf(
                            Triple(
                                if (isUrdu) "صبح اٹھنے کی دعا" else "Dua After Waking Up",
                                "الْحَمْدُ للهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
                                if (isUrdu) "تمام تعریفیں اللہ کے لیے ہیں جس نے ہمیں مارنے کے بعد زندہ کیا اور اسی کی طرف اٹھنا ہے۔" else "All praise is to Allah Who gave us life after causing us to die, and to Him is the resurrection."
                            ),
                            Triple(
                                if (isUrdu) "سوتے وقت کی دعا" else "Dua Before Sleeping",
                                "اللَّهُمَّ بِاسْمِكَ أَمُوتُ وَأَحْيَا",
                                if (isUrdu) "اے اللہ! میں تیرے نام کے ساتھ مرتا ہوں اور جیتا ہوں۔" else "O Allah, with Your name I die and I live."
                            ),
                            Triple(
                                if (isUrdu) "مسجد میں داخل ہونے کی دعا" else "Dua on Entering Mosque",
                                "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
                                if (isUrdu) "اے اللہ! میرے لیے اپنی رحمت کے دروازے کھول دے۔" else "O Allah, open for me the gates of Your mercy."
                            ),
                            Triple(
                                if (isUrdu) "کھانے سے پہلے کی دعا" else "Dua Before Eating",
                                "بِسْمِ اللَّهِ وَعَلَى بَرَكَةِ اللَّهِ",
                                if (isUrdu) "اللہ کے نام سے اور اللہ کی برکت پر شروع کرتا ہوں۔" else "In the name of Allah and upon the blessings of Allah."
                            ),
                            Triple(
                                if (isUrdu) "سفر کی دعا" else "Dua for Travelling",
                                "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنْقَلِبُونَ",
                                if (isUrdu) "پاک ہے وہ ذات جس نے اسے ہمارے لیے تابع کر دیا حالانکہ ہم اسے قابو کرنے والے نہ تھے اور یقیناً ہم اپنے رب کی طرف لوٹنے والے ہیں۔" else "Glory to Him Who has brought this vehicle under our control, and we could not have done it by ourselves, and to our Lord we shall return."
                            )
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            duas.forEach { (title, arabic, translation) ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
                                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.15f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.bodyMedium.copy(color = AccentGold, fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = arabic,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                            lineHeight = 28.sp
                                        )
                                        Text(
                                            text = translation,
                                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.7f))
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (activePageSubMenu == 2) {
                        // TAB 4: SUB-TAB 2 - QIBLA COMPASS
                        val context = LocalContext.current
                        var deviceHeading by remember { mutableStateOf(0f) }
                        val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
                        val compassSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ORIENTATION) }

                        if (compassSensor != null) {
                            DisposableEffect(Unit) {
                                val listener = object : SensorEventListener {
                                    override fun onSensorChanged(event: SensorEvent) {
                                        deviceHeading = event.values[0]
                                    }
                                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                                }
                                sensorManager.registerListener(listener, compassSensor, SensorManager.SENSOR_DELAY_UI)
                                onDispose {
                                    sensorManager.unregisterListener(listener)
                                }
                            }
                        }

                        // Calculate Qibla bearing
                        val latRad = Math.toRadians(activeCity.latitude)
                        val lngRad = Math.toRadians(activeCity.longitude)
                        val latKaaba = Math.toRadians(21.4225)
                        val lngKaaba = Math.toRadians(39.8262)
                        val dLng = lngKaaba - lngRad
                        val yRad = Math.sin(dLng)
                        val xRad = Math.cos(latRad) * Math.tan(latKaaba) - Math.sin(latRad) * Math.cos(dLng)
                        val qiblaBearingRad = Math.atan2(yRad, xRad)
                        val qiblaBearingDeg = (Math.toDegrees(qiblaBearingRad) + 360.0) % 360.0

                        // Haversine distance
                        val earthRadiusKm = 6371.0
                        val dLat = Math.toRadians(21.4225 - activeCity.latitude)
                        val dLon = Math.toRadians(39.8262 - activeCity.longitude)
                        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                                Math.cos(Math.toRadians(activeCity.latitude)) * Math.cos(Math.toRadians(21.4225)) *
                                Math.sin(dLon / 2) * Math.sin(dLon / 2)
                        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
                        val distanceKm = earthRadiusKm * c

                        val qiblaTitle = if (isUrdu) "مقدس کعبہ کی سمت" else "HOLY KAABA DIRECTION"
                        val distanceText = if (isUrdu) "بیت اللہ کا فاصلہ: ${String.format(Locale.US, "%,.0f", distanceKm)} کلومیٹر" else "Distance to Holy Kaaba: ${String.format(Locale.US, "%,.0f", distanceKm)} km"
                        val angleText = if (isUrdu) "قبلہ کا زاویہ: ${String.format(Locale.US, "%.1f", qiblaBearingDeg)}° شمالی سمت سے" else "Qibla Angle: ${String.format(Locale.US, "%.1f", qiblaBearingDeg)}° from North"
                        val compassInstrText = if (isUrdu) "اپنے فون کو گھمائیں تاکہ سنہری ہلال تیر کے نشان کے مطابق ہو جائے۔ کعبہ کمپاس لوکیشن کوآرڈینیٹس کی بنیاد پر درست کام کرتا ہے۔" else "Rotate your device until the golden crescent points directly up. Compass auto-aligns using active coordinate systems."

                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = DeepSlateSurface),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.2f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = qiblaTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(color = AccentGold, fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${activeCity.name} (${String.format(Locale.US, "%.2f", activeCity.latitude)}°, ${String.format(Locale.US, "%.2f", activeCity.longitude)}°)",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.6f))
                                    )
                                    Text(
                                        text = distanceText,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = angleText,
                                        style = MaterialTheme.typography.bodySmall.copy(color = AccentGold.copy(alpha = 0.8f))
                                    )
                                }
                            }

                            // Dynamic Visual Qibla Compass
                            Box(
                                modifier = Modifier
                                    .size(240.dp)
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(listOf(DeepSlateSurface, SpiritualDarkBg)))
                                    .border(3.dp, Brush.sweepGradient(listOf(AccentGold, EmeraldPrimary, AccentGold)), CircleShape)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // Rotating dial (ticks + N/S/E/W coordinates)
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            rotationZ = -deviceHeading
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Ticks details
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val r = size.width / 2
                                        for (angle in 0 until 360 step 30) {
                                            val angleRad = Math.toRadians(angle.toDouble())
                                            val startX = r + (r - 12) * Math.sin(angleRad).toFloat()
                                            val startY = r - (r - 12) * Math.cos(angleRad).toFloat()
                                            val endX = r + r * Math.sin(angleRad).toFloat()
                                            val endY = r - r * Math.cos(angleRad).toFloat()
                                            
                                            drawLine(
                                                color = if (angle == 0) Color.Red else Color.White.copy(alpha = 0.4f),
                                                start = Offset(startX, startY),
                                                end = Offset(endX, endY),
                                                strokeWidth = if (angle % 90 == 0) 3f else 1.5f
                                            )
                                        }
                                    }

                                    // Compass Direction Titles overlay
                                    Text(
                                        text = "N",
                                        color = Color.Red,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)
                                    )
                                    Text(
                                        text = "S",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                                    )
                                    Text(
                                        text = "E",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)
                                    )
                                    Text(
                                        text = "W",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp)
                                    )
                                }

                                // Golden compass needle pointing to Mecca relative to dial
                                Canvas(modifier = Modifier.fillMaxSize().graphicsLayer {
                                    rotationZ = (qiblaBearingDeg - deviceHeading).toFloat()
                                }) {
                                    val r = size.width / 2
                                    
                                    // Draw Mecca pointer (gorgeous gold arrow pointing straight up when rotation matches)
                                    val path = Path().apply {
                                        moveTo(r, 48f)
                                        lineTo(r - 14f, r - 10f)
                                        lineTo(r - 5f, r - 10f)
                                        lineTo(r - 5f, r + 70f)
                                        lineTo(r + 5f, r + 70f)
                                        lineTo(r + 5f, r - 10f)
                                        lineTo(r + 14f, r - 10f)
                                        close()
                                    }
                                    
                                    // Gold fill
                                    drawPath(
                                        path = path,
                                        color = AccentGold
                                    )
                                    
                                    // Center gold pivot
                                    drawCircle(
                                        color = Color.Black,
                                        radius = 12f,
                                        center = Offset(r, r)
                                    )
                                    drawCircle(
                                        color = AccentGold,
                                        radius = 6f,
                                        center = Offset(r, r)
                                    )
                                    
                                    // Draw crescent moon on tip
                                    drawCircle(
                                        color = Color.White,
                                        radius = 8f,
                                        center = Offset(r, 28f)
                                    )
                                    drawCircle(
                                        color = AccentGold,
                                        radius = 7f,
                                        center = Offset(r + 3f, 28f)
                                    )
                                }
                                
                                // Holy Kaaba silhouette static in the very center representing target
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.8f))
                                        .border(1.dp, AccentGold, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🕋", fontSize = 16.sp)
                                }
                            }

                            Text(
                                text = compassInstrText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.5f),
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }

                    if (activePageSubMenu == 3) {
                        // TAB 4: SUB-TAB 3 - ALERT CHIMES SELECTOR
                        val chimeOptions = listOf(
                            Triple(0, if (isUrdu) "کلاسک ڈبل بیل (ڈنگ ڈونگ)" else "Classic Double Bell", if (isUrdu) "ہلکی اور سریلی آواز جو گھروں کے لیے بہترین ہے" else "Clear sweet resonant chime sounding like a traditional dome bell."),
                            Triple(1, if (isUrdu) "مسجد الرومانی (روحانی چائم)" else "Celestial Dome Melody", if (isUrdu) "بلند گونج دار آواز جو تاریخی مساجد کا احساس دلا سکے" else "Bright celestial echo inspired by towering stone arcade minarets."),
                            Triple(2, if (isUrdu) "پرامن زِن گونگ" else "Zen Deep Gong", if (isUrdu) "عمیق اور پُرسکون آواز جو تزکیہ نفس کے لیے لاجواب ہے" else "Deep vibrational gong with long organic sustain, creating a meditative alert."),
                            Triple(3, if (isUrdu) "تسبیحی عود دھن" else "Oud Traditional Arpeggio", if (isUrdu) "عرب کی خوبصورت روایتی تسبیحی عود دھن" else "An organic traditional plucked acoustic arpeggio, highly authentic.")
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "اذان اور نماز کے اوقات کی خوبصورت آواز منتخب کریں" else "Select Prayer Times Chime Alert",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.SemiBold)
                            )

                            chimeOptions.forEach { (index, title, desc) ->
                                val isSelected = preferences.chimeSoundIndex == index
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { 
                                            viewModel.updateChimeSoundIndex(index)
                                            viewModel.triggerPrayerNotificationSound()
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) EmeraldSecondary.copy(alpha = 0.25f) else DeepSlateSurface
                                    ),
                                    border = BorderStroke(
                                        1.dp, 
                                        if (isSelected) AccentGold else EmeraldPrimary.copy(alpha = 0.15f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                RadioButton(
                                                    selected = isSelected,
                                                    onClick = { 
                                                        viewModel.updateChimeSoundIndex(index)
                                                        viewModel.triggerPrayerNotificationSound()
                                                    },
                                                    colors = RadioButtonDefaults.colors(selectedColor = AccentGold)
                                                )
                                                Text(
                                                    text = title,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        color = if (isSelected) AccentGold else Color.White,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                                if (isSelected) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(AccentGold.copy(alpha = 0.15f))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = if (isUrdu) "فعال" else "ACTIVE",
                                                            fontSize = 10.sp,
                                                            color = AccentGold,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = desc,
                                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.6f)),
                                                modifier = Modifier.padding(start = 12.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                viewModel.updateChimeSoundIndex(index)
                                                viewModel.triggerPrayerNotificationSound()
                                            },
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (isSelected) AccentGold else Color.White.copy(alpha = 0.05f))
                                                .size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Test Melody",
                                                tint = if (isSelected) Color.Black else Color.White,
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

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // BEDSIDE STANDBY CLOCK SCREEN SAVER DIALOG
    if (showStandbyClockDialog) {
        Dialog(
            onDismissRequest = { showStandbyClockDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = SpiritualDarkBg
            ) {
                // We keep track fractionally of breath state (Inhale, Hold, Exhale)
                var breathTimePassed by remember { mutableStateOf(0) }
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(1000)
                        breathTimePassed = (breathTimePassed + 1) % 12
                    }
                }

                val breathState = when {
                    breathTimePassed < 4 -> if (isUrdu) "سانس اندر کھینچیں..." else "Inhale deeply..."
                    breathTimePassed < 8 -> if (isUrdu) "سانس روکیں..." else "Hold breath..."
                    else -> if (isUrdu) "سانس باہر چھوڑیں..." else "Exhale completely..."
                }

                val breathPercent = when {
                    breathTimePassed < 4 -> (breathTimePassed + 1) / 4f
                    breathTimePassed < 8 -> 1f
                    else -> (12 - breathTimePassed) / 4f
                }

                val animatedCircleRadius by animateFloatAsState(
                    targetValue = 60f + (breathPercent * 40f),
                    animationSpec = tween(1000, easing = LinearEasing)
                )

                // Current formatted live date and time
                val timeFormat = SimpleDateFormat("hh:mm:ss a", Locale.US)
                val dateFormat = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US)
                val urduDateFormat = SimpleDateFormat("EEEE, d MMMM yyyy", Locale(if (isUrdu) "ur" else "en"))

                val timeStr = timeFormat.format(currentTime.time)
                val dateStr = if (isUrdu) urduDateFormat.format(currentTime.time) else dateFormat.format(currentTime.time)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    DeepSlateSurface.copy(alpha = 0.6f),
                                    SpiritualDarkBg
                                )
                            )
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Top absolute bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isUrdu) "نور بیڈ سائیڈ کلاک" else "Al-Noor Bedside Standby",
                                style = MaterialTheme.typography.titleMedium.copy(color = AccentGold, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (isUrdu) "پرامن ڈیسک ٹاپ ڈیسک آرائشی" else "Ambient Desk Companion Mode",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.5f))
                            )
                        }

                        IconButton(
                            onClick = { showStandbyClockDialog = false },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Exit Standby",
                                tint = Color.White
                            )
                        }
                    }

                    // Content center
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Ticking Analog Clock
                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.02f))
                                .border(2.dp, AccentGold.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = size.width / 2
                                val center = Offset(r, r)

                                // Dial ticks
                                for (i in 0 until 12) {
                                    val angleRad = Math.toRadians((i * 30).toDouble())
                                    val start = Offset(
                                        r + (r - 8) * Math.sin(angleRad).toFloat(),
                                        r - (r - 8) * Math.cos(angleRad).toFloat()
                                    )
                                    val end = Offset(
                                        r + r * Math.sin(angleRad).toFloat(),
                                        r - r * Math.cos(angleRad).toFloat()
                                    )
                                    drawLine(
                                        color = AccentGold.copy(alpha = 0.5f),
                                        start = start,
                                        end = end,
                                        strokeWidth = 2f
                                    )
                                }

                                // Get time angles
                                val calendar = currentTime
                                val sec = calendar.get(java.util.Calendar.SECOND)
                                val min = calendar.get(java.util.Calendar.MINUTE)
                                val hour = calendar.get(java.util.Calendar.HOUR)

                                // Seconds hand
                                val secAngleRad = Math.toRadians((sec * 6).toDouble())
                                val secLen = r - 16
                                drawLine(
                                    color = Color.Red,
                                    start = center,
                                    end = Offset(
                                        r + secLen * Math.sin(secAngleRad).toFloat(),
                                        r - secLen * Math.cos(secAngleRad).toFloat()
                                    ),
                                    strokeWidth = 1.5f
                                )

                                // Minutes hand
                                val minAngleRad = Math.toRadians((min * 6).toDouble())
                                val minLen = r - 24
                                drawLine(
                                    color = Color.White,
                                    start = center,
                                    end = Offset(
                                        r + minLen * Math.sin(minAngleRad).toFloat(),
                                        r - minLen * Math.cos(minAngleRad).toFloat()
                                    ),
                                    strokeWidth = 3f
                                )

                                // Hours hand
                                val hourAngleRad = Math.toRadians(((hour * 30) + (min * 0.5)).toDouble())
                                val hourLen = r - 40
                                drawLine(
                                    color = AccentGold,
                                    start = center,
                                    end = Offset(
                                        r + hourLen * Math.sin(hourAngleRad).toFloat(),
                                        r - hourLen * Math.cos(hourAngleRad).toFloat()
                                    ),
                                    strokeWidth = 5.0f
                                )

                                // Central pin
                                drawCircle(color = AccentGold, radius = 5f, center = center)
                            }
                        }

                        // Digital Clock Display
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = timeStr,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 2.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.drawBehind {
                                    // Soft golden glow below time
                                    drawCircle(
                                        color = AccentGold.copy(alpha = 0.08f),
                                        radius = size.width,
                                        center = center
                                    )
                                }
                            )
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                        // Breathing mindfulness bubble
                        Card(
                            modifier = Modifier.width(280.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.02f)),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.1f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(animatedCircleRadius.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(
                                                        EmeraldPrimary.copy(alpha = 0.4f),
                                                        EmeraldSecondary.copy(alpha = 0.08f)
                                                    )
                                                )
                                            )
                                            .border(1.dp, EmeraldPrimary.copy(alpha = 0.5f), CircleShape)
                                    )
                                }
                                Text(
                                    text = breathState,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                )
                                val breatheDescLabel = if (isUrdu) "آرام سے بیٹھیں اور کلاک کے تال کے مطابق سانس لیں۔" else "Relax your mind and synchronize your breaths."
                                Text(
                                    text = breatheDescLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.4f), textAlign = TextAlign.Center)
                                )
                            }
                        }
                    }

                    // Next Prayer Alert at the Bottom
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        nextPrayerDetails?.let { details ->
                            val prayerTitle = if (isUrdu) details.nameUrdu else details.nameEnglish
                            val countdownDesc = if (isUrdu) details.countdownDescriptionUrdu else details.countdownDescription
                            val prayerDisplay = if (isUrdu) "اگلی نماز: $prayerTitle (${details.timeDisplay})" else "Next Prayer: $prayerTitle at ${details.timeDisplay}"
                            val timerDisplay = if (isUrdu) "باقی وقت: $countdownDesc" else "Time Remaining: $countdownDesc"
                            Text(
                                text = prayerDisplay,
                                style = MaterialTheme.typography.bodyMedium.copy(color = AccentGold, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = timerDisplay,
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.6f))
                            )
                        }
                    }
                }
            }
        }
    }

    // LOCATION SELECTION DIALOG
    if (showLocationDialog) {
        Dialog(onDismissRequest = { showLocationDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp),
                shape = RoundedCornerShape(20.dp),
                color = DeepSlateSurface,
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUrdu) "مقام منتخب کریں" else "Select Location",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        IconButton(onClick = { showLocationDialog = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (preferences.autoLocationEnabled) EmeraldSecondary.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.02f)
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (preferences.autoLocationEnabled) EmeraldPrimary else Color.White.copy(alpha = 0.1f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "GPS Auto Tracking",
                                    tint = if (preferences.autoLocationEnabled) AccentGold else Color.White.copy(alpha = 0.4f),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = if (isUrdu) "خودکار مقام (GPS)" else "Auto Location (GPS)",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                    Text(
                                        text = if (isUrdu) "موجودہ پوزیشن خودکار طور پر حاصل کریں" else "Automatically update using GPS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White.copy(alpha = 0.5f)
                                        )
                                    )
                                }
                            }
                            
                            val context = LocalContext.current
                            val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                                contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
                            ) { permissions ->
                                val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true
                                val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
                                if (fineGranted || coarseGranted) {
                                    viewModel.toggleAutoLocation(true)
                                } else {
                                    viewModel.toggleAutoLocation(false)
                                }
                            }

                            Switch(
                                checked = preferences.autoLocationEnabled,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        val hasFine = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                        val hasCoarse = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                        if (hasFine || hasCoarse) {
                                            viewModel.toggleAutoLocation(true)
                                        } else {
                                            permissionLauncher.launch(
                                                arrayOf(
                                                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                                                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                                                )
                                            )
                                        }
                                    } else {
                                        viewModel.toggleAutoLocation(false)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = EmeraldPrimary,
                                    checkedTrackColor = EmeraldSecondary
                                ),
                                modifier = Modifier.testTag("auto_location_toggle")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            showLocationDialog = false
                            showAddLocationDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_custom_location_trigger")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Custom Coordinate")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = if (isUrdu) "نیا ذاتی شہر درج کریں" else "Add Custom Location")
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Location list
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(locationsList) { location ->
                            val isSelected = location.name.lowercase() == activeCity.name.lowercase()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) EmeraldSecondary else Color.White.copy(alpha = 0.04f))
                                    .clickable {
                                        viewModel.selectActiveCity(location.name)
                                        showLocationDialog = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = location.name + if (location.isPredefined) " (System)" else "",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                    Text(
                                        text = "Lat: ${location.latitude}, Lng: ${location.longitude}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color.White.copy(alpha = 0.5f)
                                        )
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected Location",
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    if (!location.isPredefined) {
                                        IconButton(
                                            onClick = { viewModel.deleteSavedLocation(location.name) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Custom Location",
                                                tint = Color.Red.copy(alpha = 0.8f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ADD CUSTOM COORDINATES DIALOG
    if (showAddLocationDialog) {
        Dialog(onDismissRequest = { showAddLocationDialog = false }) {
            var customName by remember { mutableStateOf("") }
            var customLat by remember { mutableStateOf("") }
            var customLng by remember { mutableStateOf("") }
            var customTz by remember { mutableStateOf("5.0") }
            var errorText by remember { mutableStateOf("") }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = DeepSlateSurface,
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isUrdu) "نیا ذاتی شہر درج کریں" else "Add Custom Coordinates",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("City Name / مقام کا نام") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = EmeraldPrimary,
                            unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_location_name_input")
                    )

                    OutlinedTextField(
                        value = customLat,
                        onValueChange = { customLat = it },
                        label = { Text("Latitude / عرض بلد (e.g. 31.52)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = EmeraldPrimary,
                            unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_location_lat_input")
                    )

                    OutlinedTextField(
                        value = customLng,
                        onValueChange = { customLng = it },
                        label = { Text("Longitude / طول بلد (e.g. 74.35)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = EmeraldPrimary,
                            unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_location_lng_input")
                    )

                    OutlinedTextField(
                        value = customTz,
                        onValueChange = { customTz = it },
                        label = { Text("Timezone GMT Offset / ٹائم زون (e.g. 5)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = EmeraldPrimary,
                            unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_location_tz_input")
                    )

                    if (errorText.isNotEmpty()) {
                        Text(
                            text = errorText,
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = { showAddLocationDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                        }

                        Button(
                            onClick = {
                                val latDouble = customLat.toDoubleOrNull()
                                val lngDouble = customLng.toDoubleOrNull()
                                val tzDouble = customTz.toDoubleOrNull()

                                if (customName.trim().isEmpty()) {
                                    errorText = "Please enter city name."
                                } else if (latDouble == null || latDouble < -90.0 || latDouble > 90.0) {
                                    errorText = "Invalid Latitude (-90 to 90)."
                                } else if (lngDouble == null || lngDouble < -180.0 || lngDouble > 180.0) {
                                    errorText = "Invalid Longitude (-180 to 180)."
                                } else if (tzDouble == null || tzDouble < -12.0 || tzDouble > 14.0) {
                                    errorText = "Invalid GMT timezone offset (-12 to 14)."
                                } else {
                                    errorText = ""
                                    viewModel.addNewLocation(customName.trim(), latDouble, lngDouble, tzDouble)
                                    showAddLocationDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_custom_location_button")
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }

    // CALCULATION METHOD SETTINGS DIALOG
    if (showSettingsDialog) {
        Dialog(onDismissRequest = { showSettingsDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 680.dp),
                shape = RoundedCornerShape(20.dp),
                color = DeepSlateSurface,
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUrdu) "حساب کا طریقہ اور مسلک" else "Calculation Setup",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        IconButton(onClick = { showSettingsDialog = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.08f))

                    // Calculation method title
                    Text(
                        text = if (isUrdu) "قواعدِ حساب (فجر اور عشاء)" else "Twilight Angle Rule (Fajar & Isha)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentGold
                        )
                    )

                    // Method list selection
                    CalculationMethod.values().forEach { method ->
                        val isSelected = preferences.calculationMethod == method.name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) EmeraldSecondary.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.02f))
                                .clickable { viewModel.updateCalculationMethod(method.name) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { viewModel.updateCalculationMethod(method.name) },
                                colors = RadioButtonDefaults.colors(selectedColor = EmeraldPrimary)
                            )
                            Column {
                                Text(
                                    text = if (isUrdu) method.urduName else method.displayName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = "Fajar: ${method.fajarAngle}° | Isha: " + (if (method == CalculationMethod.UMM_AL_QURA) "+90min" else "${method.ishaAngle}°"),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.5f)
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Juristic Asr shadow selection
                    Text(
                        text = if (isUrdu) "مسلک (عصر کا شیڈو فیکٹر)" else "Asr School of Thought (Shadow ratio)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentGold
                        )
                    )

                    AsrJuristic.values().forEach { juristic ->
                        val isSelected = preferences.asrJuristic == juristic.name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) EmeraldSecondary.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.02f))
                                .clickable { viewModel.updateAsrMethod(juristic.name) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { viewModel.updateAsrMethod(juristic.name) },
                                colors = RadioButtonDefaults.colors(selectedColor = EmeraldPrimary)
                            )
                            Column {
                                Text(
                                    text = if (isUrdu) juristic.urduName else juristic.displayName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = "Shadow Factor: ${juristic.shadowFactor}x",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.5f)
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Prayer Notification Sounds Header
                    Text(
                        text = if (isUrdu) "نماز اذان اور گھنٹی آوازیں" else "Prayer Alerts & Bell Sounds",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentGold
                        )
                    )

                    // Master Sound switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.02f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isUrdu) "ماسٹر آڈیو الرٹ" else "Master Audio Notification",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = if (isUrdu) "تمام نمازوں کے لیے آواز فعال یا غیر فعال کریں" else "Enable sounds for all prayer times",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            )
                        }
                        Switch(
                            checked = preferences.soundOn,
                            onCheckedChange = { viewModel.updateSoundOn(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = EmeraldPrimary,
                                checkedTrackColor = EmeraldSecondary
                            ),
                            modifier = Modifier.testTag("master_sound_switch")
                        )
                    }

                    if (preferences.soundOn) {
                        val prayersToToggle = listOf(
                            Triple("Fajar", "فجر", preferences.soundOnFajar),
                            Triple("Dhuhr", "ظہر", preferences.soundOnDhuhr),
                            Triple("Asr", "عصر", preferences.soundOnAsr),
                            Triple("Maghrib", "مغرب", preferences.soundOnMaghrib),
                            Triple("Isha", "عشاء", preferences.soundOnIsha)
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp)
                        ) {
                            prayersToToggle.forEach { (english, urdu, isSoundOn) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.02f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = english,
                                            tint = if (isSoundOn) AccentGold else Color.White.copy(alpha = 0.25f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isUrdu) urdu else english,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            )
                                        )
                                    }
                                    Switch(
                                        checked = isSoundOn,
                                        onCheckedChange = { checked ->
                                            viewModel.updateIndividualPrayerSound(english, checked)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = EmeraldPrimary,
                                            checkedTrackColor = EmeraldSecondary
                                        ),
                                        modifier = Modifier.testTag("sound_switch_${english.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Hijri Date Adjustments
                    Text(
                        text = if (isUrdu) "ہجری تاریخ کا ایڈجسٹمنٹ (دن)" else "Hijri Date Offset (Days)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentGold
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(-2, -1, 0, 1, 2).forEach { offset ->
                            val isSelected = preferences.hijriOffsetDays == offset
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) EmeraldPrimary else Color.White.copy(alpha = 0.05f))
                                    .border(1.dp, if (isSelected) AccentGold else Color.White.copy(alpha = 0.1f), CircleShape)
                                    .clickable { viewModel.updateHijriAdjustment(offset) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (if (offset >= 0) "+" else "") + offset.toString(),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { showSettingsDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = if (isUrdu) "مکمل" else "Apply Settings")
                    }
                }
            }
        }
    }
}

@Composable
fun HadithOfTheDayComponent(
    viewModel: ClockViewModel,
    isUrdu: Boolean,
    currentHadith: Hadith,
    hadithReflection: Pair<String, String>?,
    isHadithLoading: Boolean,
    hadithError: String?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp)
            .testTag("hadith_of_the_day_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = DeepSlateSurface.copy(alpha = 0.85f)
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // HEADER ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(AccentGold.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info, // Beautiful info book symbol
                            contentDescription = "Hadith Icon",
                            tint = AccentGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Text(
                            text = if (isUrdu) "حدیثِ مبارکہ (آج کا دن)" else "Hadith of the Day",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentGold,
                                fontSize = 16.sp
                            )
                        )
                        Text(
                            text = if (isUrdu) "رحمت و حکمت" else "Inspiration & Wisdom",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.4f)
                            )
                        )
                    }
                }

                // Topic Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldPrimary.copy(alpha = 0.15f))
                        .border(1.dp, EmeraldPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isUrdu) currentHadith.topicUrdu else currentHadith.topicEnglish,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            // HADITH MAIN QUOTE BOX
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.02f))
                    .border(1.dp, Color.White.copy(alpha = 0.03f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Huge artistic double quote marks
                    Text(
                        text = "“",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold.copy(alpha = 0.3f),
                        lineHeight = 20.sp,
                        modifier = Modifier.height(24.dp)
                    )

                    // The Core text based on active language
                    Text(
                        text = if (isUrdu) currentHadith.urduText else currentHadith.englishText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            lineHeight = 24.sp
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    // Secondary language soft translation
                    Text(
                        text = if (isUrdu) currentHadith.englishText else currentHadith.urduText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.5f),
                            lineHeight = 18.sp
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp).padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Divider(color = Color.White.copy(alpha = 0.05f), thickness = 1.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUrdu) currentHadith.narratorUrdu else currentHadith.narratorEnglish,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.45f),
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = if (isUrdu) currentHadith.sourceUrdu else currentHadith.sourceEnglish,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AccentGold.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // DYNAMIC REFLECTION CONTENT
            hadithReflection?.let { reflection ->
                val reflectionText = if (isUrdu) reflection.second else reflection.first
                val secondaryReflectionText = if (isUrdu) reflection.first else reflection.second

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    EmeraldSecondary.copy(alpha = 0.4f),
                                    DeepSlateSurface.copy(alpha = 0.3f)
                                )
                            )
                        )
                        .border(1.dp, EmeraldPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "AI Reflection",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isUrdu) "روحانی و عملی سوچ (AI عکاسی)" else "Spiritual & Practical Reflection (AI Insight)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            )
                        }

                        Text(
                            text = reflectionText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Normal,
                                lineHeight = 20.sp
                            )
                        )

                        Text(
                            text = secondaryReflectionText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.6f),
                                lineHeight = 16.sp
                            )
                        )
                    }
                }
            }

            // LOADER STATE
            if (isHadithLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            color = AccentGold,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = if (isUrdu) "اے آئی رابطے میں ہے..." else "Gemini is reflecting...",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                        )
                    }
                }
            }

            // ERROR DISPLAY
            hadithError?.let { err ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Red.copy(alpha = 0.08f))
                        .border(1.dp, Color.Red.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error",
                            tint = Color.Red,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isUrdu) "اے آئی سروس میں مسئلہ" else "AI Service Notice",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.Red
                            )
                        )
                    }

                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f))
                    )

                    Divider(color = Color.White.copy(alpha = 0.1f), thickness = 0.5.dp)

                    Text(
                        text = if (isUrdu)
                            "ہدایت: گوگل اے آئی اسٹوڈیو میں 'Secrets' کے پینل میں جا کر GEMINI_API_KEY شامل کریں۔"
                        else
                            "Tip: Make sure you have configured a valid GEMINI_API_KEY in Google AI Studio's Secrets panel.",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White.copy(alpha = 0.5f),
                            lineHeight = 14.sp
                        )
                    )
                }
            }

            // ACTION BUTTONS SECTION
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Generate reflection AI Button
                if (hadithReflection == null && !isHadithLoading) {
                    Button(
                        onClick = { viewModel.generateReflectionForCurrentHadith() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hadith_ai_reflection_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "AI Reflection Icon",
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isUrdu) "اے آئی غور و فکر حاصل کریں" else "AI spiritual reflection",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }

                // Fetch new Hadith via AI
                if (!isHadithLoading) {
                    OutlinedButton(
                        onClick = { viewModel.fetchNewHadithViaAI() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hadith_ai_new_hadith_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Fetch New Hadith Icon",
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isUrdu) "نیا اے آئی تحفہ حاصل کریں" else "Discover new via AI",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }

            // Quick reset button to return to calendar daily value
            val isCustomHadith = currentHadith != com.example.data.HadithProvider.getDailyHadith()
            if (isCustomHadith && !isHadithLoading) {
                TextButton(
                    onClick = { viewModel.resetToDailyHadith() },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("hadith_reset_button"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Return to Daily",
                            tint = AccentGold.copy(alpha = 0.8f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isUrdu) "آج کی اصلی یاد دہانی کلاک پر لائیں" else "Reset to calendar's Hadith of the Day",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AccentGold.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
