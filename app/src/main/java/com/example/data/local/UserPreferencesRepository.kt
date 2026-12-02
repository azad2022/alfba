package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "alefba_prefs")

data class UserSettings(
    val soundEffectsEnabled: Boolean = true,
    val backgroundMusicEnabled: Boolean = false,
    val speechSpeed: Float = 0.88f,
    val fullVersionUnlocked: Boolean = false,
    val bonusStars: Int = 0,
    val streakDays: Int = 1,
    val lastActiveDay: String = "",
    val lastDailyGiftDay: String = "",
    val tracingPracticeCount: Int = 0,
    val voiceRecordingCount: Int = 0
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val BG_MUSIC = booleanPreferencesKey("bg_music")
        val SPEECH_SPEED = floatPreferencesKey("speech_speed")
        val FULL_UNLOCKED = booleanPreferencesKey("full_unlocked")
        val BONUS_STARS = intPreferencesKey("bonus_stars")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_ACTIVE_DAY = stringPreferencesKey("last_active_day")
        val LAST_GIFT_DAY = stringPreferencesKey("last_gift_day")
        val TRACING_COUNT = intPreferencesKey("tracing_count")
        val VOICE_COUNT = intPreferencesKey("voice_count")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS] ?: true,
            backgroundMusicEnabled = prefs[Keys.BG_MUSIC] ?: false,
            speechSpeed = prefs[Keys.SPEECH_SPEED] ?: 0.88f,
            fullVersionUnlocked = prefs[Keys.FULL_UNLOCKED] ?: false,
            bonusStars = prefs[Keys.BONUS_STARS] ?: 0,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 1,
            lastActiveDay = prefs[Keys.LAST_ACTIVE_DAY] ?: "",
            lastDailyGiftDay = prefs[Keys.LAST_GIFT_DAY] ?: "",
            tracingPracticeCount = prefs[Keys.TRACING_COUNT] ?: 0,
            voiceRecordingCount = prefs[Keys.VOICE_COUNT] ?: 0
        )
    }

    suspend fun setSoundEffects(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    suspend fun setBackgroundMusic(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BG_MUSIC] = enabled }
    }

    suspend fun setSpeechSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.SPEECH_SPEED] = speed }
    }

    suspend fun setFullVersionUnlocked(unlocked: Boolean) {
        context.dataStore.edit { it[Keys.FULL_UNLOCKED] = unlocked }
    }

    suspend fun updateDailyVisit(today: String, yesterday: String) {
        context.dataStore.edit { prefs ->
            val prevDay = prefs[Keys.LAST_ACTIVE_DAY] ?: ""
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 1
            if (prevDay != today) {
                val nextStreak = if (prevDay == yesterday) currentStreak + 1 else 1
                prefs[Keys.STREAK_DAYS] = nextStreak
                prefs[Keys.LAST_ACTIVE_DAY] = today
            }
        }
    }

    suspend fun claimDailyGift(today: String, rewardStars: Int) {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.LAST_GIFT_DAY] != today) {
                prefs[Keys.LAST_GIFT_DAY] = today
                prefs[Keys.BONUS_STARS] = (prefs[Keys.BONUS_STARS] ?: 0) + rewardStars
            }
        }
    }

    suspend fun incrementTracingCount() {
        context.dataStore.edit { prefs ->
            prefs[Keys.TRACING_COUNT] = (prefs[Keys.TRACING_COUNT] ?: 0) + 1
        }
    }

    suspend fun incrementVoiceCount() {
        context.dataStore.edit { prefs ->
            prefs[Keys.VOICE_COUNT] = (prefs[Keys.VOICE_COUNT] ?: 0) + 1
        }
    }

    suspend fun resetAllStats() {
        context.dataStore.edit { prefs ->
            prefs[Keys.BONUS_STARS] = 0
            prefs[Keys.STREAK_DAYS] = 1
            prefs[Keys.LAST_GIFT_DAY] = ""
            prefs[Keys.TRACING_COUNT] = 0
            prefs[Keys.VOICE_COUNT] = 0
            prefs[Keys.FULL_UNLOCKED] = false
        }
    }
}
