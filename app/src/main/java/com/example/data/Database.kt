package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "prayer_logs")
data class PrayerLog(
    @PrimaryKey val date: String, // format "YYYY-MM-DD"
    val fajarLogged: Boolean = false,
    val dhuhrLogged: Boolean = false,
    val asrLogged: Boolean = false,
    val maghribLogged: Boolean = false,
    val ishaLogged: Boolean = false
)

@Entity(tableName = "custom_locations")
data class CustomLocation(
    @PrimaryKey val name: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffset: Double,
    val isPredefined: Boolean = false
)

@Entity(tableName = "app_preferences")
data class AppPreference(
    @PrimaryKey val id: String = "default_settings",
    val selectedCityName: String = "Lahore",
    val calculationMethod: String = "KARACHI",
    val asrJuristic: String = "HANAFI",
    val isUrdu: Boolean = false,
    val hijriOffsetDays: Int = 0,
    val autoLocationEnabled: Boolean = false,
    val autoLatitude: Double = 31.5204,
    val autoLongitude: Double = 74.3587,
    val autoTimezone: Double = 5.0,
    val autoLocationName: String = "My Location",
    val soundOn: Boolean = true,
    val soundOnFajar: Boolean = true,
    val soundOnDhuhr: Boolean = true,
    val soundOnAsr: Boolean = true,
    val soundOnMaghrib: Boolean = true,
    val soundOnIsha: Boolean = true,
    val jamaatEnabled: Boolean = true,
    val fajarJamaatOffset: Int = 20,
    val dhuhrJamaatOffset: Int = 15,
    val asrJamaatOffset: Int = 15,
    val maghribJamaatOffset: Int = 7,
    val ishaJamaatOffset: Int = 15,
    val tasbihCount: Int = 0,
    val selectedTasbihIndex: Int = 0,
    val chimeSoundIndex: Int = 0,
    val ambientTrackIndex: Int = 0,
    val clockThemeIndex: Int = 0
)

@Dao
interface PrayerLogDao {
    @Query("SELECT * FROM prayer_logs WHERE date = :date")
    fun getLogForDate(date: String): Flow<PrayerLog?>

    @Query("SELECT * FROM prayer_logs WHERE date = :date")
    suspend fun getLogForDateSync(date: String): PrayerLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateLog(log: PrayerLog)
}

@Dao
interface LocationDao {
    @Query("SELECT * FROM custom_locations ORDER BY isPredefined DESC, name ASC")
    fun getAllLocations(): Flow<List<CustomLocation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: CustomLocation)

    @Query("DELETE FROM custom_locations WHERE name = :name")
    suspend fun deleteLocation(name: String)
}

@Dao
interface AppPreferenceDao {
    @Query("SELECT * FROM app_preferences WHERE id = 'default_settings'")
    fun getPreferences(): Flow<AppPreference?>

    @Query("SELECT * FROM app_preferences WHERE id = 'default_settings'")
    suspend fun getPreferencesSync(): AppPreference?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updatePreferences(pref: AppPreference)
}

@Database(
    entities = [PrayerLog::class, CustomLocation::class, AppPreference::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun prayerLogDao(): PrayerLogDao
    abstract fun locationDao(): LocationDao
    abstract fun appPreferenceDao(): AppPreferenceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "azan_clock_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
