package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chispa_prefs")

enum class RoastIntensity(val label: String, val description: String) {
    AUTO("Auto (CEFR)", "Calibrates bite automatically to your level"),
    LIGHT("Playful", "Gentle spark — A1/A2 friendly teasing"),
    MEDIUM("Medium Bite", "Cheeky sarcasm with crisp corrections"),
    SURGICAL("Surgical", "Direct C1+ precision — no hand-holding")
}

data class ChispaPreferences(
    val activeLanguageCode: String = "en-GB", // Canonical FreeLingo default
    val nativeLanguage: String = "English",
    val learnerName: String = "Learner",
    val roastIntensity: RoastIntensity = RoastIntensity.AUTO,
    val autoSpeakResponses: Boolean = true,
    val bargeInEnabled: Boolean = true,
    val streakDays: Int = 1,
    val totalXp: Int = 0,
    val todayXp: Int = 0,
    val lastActiveEpochDay: Long = 0L,
    val hasCompletedIntro: Boolean = false
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ACTIVE_LANGUAGE = stringPreferencesKey("active_language")
        val NATIVE_LANGUAGE = stringPreferencesKey("native_language")
        val LEARNER_NAME = stringPreferencesKey("learner_name")
        val ROAST_INTENSITY = stringPreferencesKey("roast_intensity")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val BARGE_IN = booleanPreferencesKey("barge_in")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val TODAY_XP = intPreferencesKey("today_xp")
        val LAST_ACTIVE_DAY = longPreferencesKey("last_active_day")
        val HAS_COMPLETED_INTRO = booleanPreferencesKey("has_completed_intro")
    }

    val preferences: Flow<ChispaPreferences> = context.dataStore.data.map { prefs ->
        val rawIntensity = prefs[Keys.ROAST_INTENSITY] ?: RoastIntensity.AUTO.name
        val intensity = RoastIntensity.entries.firstOrNull { it.name == rawIntensity } ?: RoastIntensity.AUTO
        val today = LocalDate.now().toEpochDay()
        val lastDay = prefs[Keys.LAST_ACTIVE_DAY] ?: 0L
        val todayXp = if (lastDay == today) (prefs[Keys.TODAY_XP] ?: 0) else 0
        ChispaPreferences(
            activeLanguageCode = prefs[Keys.ACTIVE_LANGUAGE] ?: "en-GB",
            nativeLanguage = prefs[Keys.NATIVE_LANGUAGE] ?: "English",
            learnerName = prefs[Keys.LEARNER_NAME] ?: "Learner",
            roastIntensity = intensity,
            autoSpeakResponses = prefs[Keys.AUTO_SPEAK] ?: true,
            bargeInEnabled = prefs[Keys.BARGE_IN] ?: true,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 1,
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            todayXp = todayXp,
            lastActiveEpochDay = lastDay,
            hasCompletedIntro = prefs[Keys.HAS_COMPLETED_INTRO] ?: false
        )
    }

    suspend fun setActiveLanguage(code: String) {
        context.dataStore.edit { it[Keys.ACTIVE_LANGUAGE] = code }
    }

    suspend fun setNativeLanguage(name: String) {
        context.dataStore.edit { it[Keys.NATIVE_LANGUAGE] = name }
    }

    suspend fun setLearnerName(name: String) {
        context.dataStore.edit { it[Keys.LEARNER_NAME] = name.trim().ifEmpty { "Learner" } }
    }

    suspend fun setRoastIntensity(intensity: RoastIntensity) {
        context.dataStore.edit { it[Keys.ROAST_INTENSITY] = intensity.name }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun setBargeIn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BARGE_IN] = enabled }
    }

    suspend fun markIntroCompleted() {
        context.dataStore.edit { it[Keys.HAS_COMPLETED_INTRO] = true }
    }

    suspend fun awardXp(points: Int) {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { prefs ->
            val currentTotal = prefs[Keys.TOTAL_XP] ?: 0
            val lastDay = prefs[Keys.LAST_ACTIVE_DAY] ?: 0L
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val currentTodayXp = if (lastDay == today) (prefs[Keys.TODAY_XP] ?: 0) else 0
            val nextStreak = when {
                lastDay == today -> currentStreak.coerceAtLeast(1)
                lastDay == today - 1L -> currentStreak + 1
                else -> 1
            }
            prefs[Keys.TOTAL_XP] = currentTotal + points
            prefs[Keys.TODAY_XP] = currentTodayXp + points
            prefs[Keys.STREAK_DAYS] = nextStreak
            prefs[Keys.LAST_ACTIVE_DAY] = today
        }
    }
}
