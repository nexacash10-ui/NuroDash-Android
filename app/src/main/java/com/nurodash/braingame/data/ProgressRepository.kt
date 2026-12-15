package com.nurodash.braingame.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nurodash.braingame.domain.AccentPalette
import com.nurodash.braingame.domain.AchievementId
import com.nurodash.braingame.domain.AppLanguage
import com.nurodash.braingame.domain.AppThemeMode
import com.nurodash.braingame.domain.AvatarBadge
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.PlayerProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.nuroDashDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nurodash_progress_v1"
)

class ProgressRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val XP = intPreferencesKey("xp")
        val COINS = intPreferencesKey("coins")
        val TOTAL_GAMES = intPreferencesKey("total_games")
        val TOTAL_CORRECT = intPreferencesKey("total_correct")
        val TOTAL_ATTEMPTS = intPreferencesKey("total_attempts")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_DAILY_DATE = stringPreferencesKey("last_daily_date")
        val PLAYED_MODES = stringSetPreferencesKey("played_modes")
        val ACHIEVEMENTS = stringSetPreferencesKey("achievements")
        val UNLOCKED_AVATARS = stringSetPreferencesKey("unlocked_avatars")
        val SELECTED_AVATAR = stringPreferencesKey("selected_avatar")
        val UNLOCKED_PALETTES = stringSetPreferencesKey("unlocked_palettes")
        val SELECTED_PALETTE = stringPreferencesKey("selected_palette")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")

        fun bestScoreKey(mode: GameMode) = intPreferencesKey("best_${mode.id}")
    }

    val progressFlow: Flow<PlayerProgress> = context.nuroDashDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else emit(emptyPreferences())
        }
        .map { prefs ->
            val bests = buildMap {
                for (mode in GameMode.entries) {
                    val v = prefs[Keys.bestScoreKey(mode)] ?: 0
                    if (v > 0) put(mode, v)
                }
            }
            val played = (prefs[Keys.PLAYED_MODES] ?: emptySet())
                .mapNotNull { id -> GameMode.entries.firstOrNull { it.id == id } }
                .toSet()
            val achievements = (prefs[Keys.ACHIEVEMENTS] ?: emptySet())
                .mapNotNull { AchievementId.fromId(it) }
                .toSet()
            val unlockedAvatars = ((prefs[Keys.UNLOCKED_AVATARS] ?: setOf(AvatarBadge.SPARK.id))
                .map { AvatarBadge.fromId(it) }
                .toSet()) + AvatarBadge.SPARK
            val unlockedPalettes = ((prefs[Keys.UNLOCKED_PALETTES] ?: setOf(AccentPalette.OCEAN.id))
                .map { AccentPalette.fromId(it) }
                .toSet()) + AccentPalette.OCEAN

            PlayerProgress(
                onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
                xp = (prefs[Keys.XP] ?: 0).coerceAtLeast(0),
                coins = (prefs[Keys.COINS] ?: 0).coerceAtLeast(0),
                totalGames = (prefs[Keys.TOTAL_GAMES] ?: 0).coerceAtLeast(0),
                totalCorrect = (prefs[Keys.TOTAL_CORRECT] ?: 0).coerceAtLeast(0),
                totalAttempts = (prefs[Keys.TOTAL_ATTEMPTS] ?: 0).coerceAtLeast(0),
                dailyStreak = (prefs[Keys.DAILY_STREAK] ?: 0).coerceAtLeast(0),
                lastDailyDate = prefs[Keys.LAST_DAILY_DATE] ?: "",
                bestScores = bests,
                playedModes = played,
                unlockedAchievements = achievements,
                unlockedAvatars = unlockedAvatars,
                selectedAvatar = AvatarBadge.fromId(prefs[Keys.SELECTED_AVATAR] ?: AvatarBadge.SPARK.id),
                unlockedPalettes = unlockedPalettes,
                selectedPalette = AccentPalette.fromId(prefs[Keys.SELECTED_PALETTE] ?: AccentPalette.OCEAN.id),
                themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.id),
                language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code),
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
            )
        }

    suspend fun saveProgress(progress: PlayerProgress) {
        context.nuroDashDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = progress.onboardingCompleted
            prefs[Keys.XP] = progress.xp
            prefs[Keys.COINS] = progress.coins
            prefs[Keys.TOTAL_GAMES] = progress.totalGames
            prefs[Keys.TOTAL_CORRECT] = progress.totalCorrect
            prefs[Keys.TOTAL_ATTEMPTS] = progress.totalAttempts
            prefs[Keys.DAILY_STREAK] = progress.dailyStreak
            prefs[Keys.LAST_DAILY_DATE] = progress.lastDailyDate
            prefs[Keys.PLAYED_MODES] = progress.playedModes.map { it.id }.toSet()
            prefs[Keys.ACHIEVEMENTS] = progress.unlockedAchievements.map { it.id }.toSet()
            prefs[Keys.UNLOCKED_AVATARS] = progress.unlockedAvatars.map { it.id }.toSet()
            prefs[Keys.SELECTED_AVATAR] = progress.selectedAvatar.id
            prefs[Keys.UNLOCKED_PALETTES] = progress.unlockedPalettes.map { it.id }.toSet()
            prefs[Keys.SELECTED_PALETTE] = progress.selectedPalette.id
            prefs[Keys.THEME_MODE] = progress.themeMode.id
            prefs[Keys.LANGUAGE] = progress.language.code
            prefs[Keys.SOUND_ENABLED] = progress.soundEnabled
            prefs[Keys.HAPTICS_ENABLED] = progress.hapticsEnabled
            for (mode in GameMode.entries) {
                prefs[Keys.bestScoreKey(mode)] = progress.bestScores[mode] ?: 0
            }
        }
    }

    suspend fun setOnboardingCompleted() {
        context.nuroDashDataStore.edit { it[Keys.ONBOARDING_DONE] = true }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.nuroDashDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.nuroDashDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.nuroDashDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.nuroDashDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun resetGameProgressKeepSettings() {
        context.nuroDashDataStore.edit { prefs ->
            prefs[Keys.XP] = 0
            prefs[Keys.COINS] = 0
            prefs[Keys.TOTAL_GAMES] = 0
            prefs[Keys.TOTAL_CORRECT] = 0
            prefs[Keys.TOTAL_ATTEMPTS] = 0
            prefs[Keys.DAILY_STREAK] = 0
            prefs[Keys.LAST_DAILY_DATE] = ""
            prefs[Keys.PLAYED_MODES] = emptySet()
            prefs[Keys.ACHIEVEMENTS] = emptySet()
            prefs[Keys.UNLOCKED_AVATARS] = setOf(AvatarBadge.SPARK.id)
            prefs[Keys.SELECTED_AVATAR] = AvatarBadge.SPARK.id
            prefs[Keys.UNLOCKED_PALETTES] = setOf(AccentPalette.OCEAN.id)
            prefs[Keys.SELECTED_PALETTE] = AccentPalette.OCEAN.id
            for (mode in GameMode.entries) {
                prefs[Keys.bestScoreKey(mode)] = 0
            }
        }
    }
}
