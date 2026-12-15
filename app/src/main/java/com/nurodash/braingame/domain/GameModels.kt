package com.nurodash.braingame.domain

enum class GameMode(val id: String, val isIndividualMode: Boolean) {
    MIX_RELAY("mix_relay", false),
    QUICK_MATH("quick_math", true),
    MEMORY_FLASH("memory_flash", true),
    REFLEX_RUSH("reflex_rush", true),
    COLOR_TRAP("color_trap", true),
    ODD_ONE_OUT("odd_one_out", true),
    PATTERN_MASTER("pattern_master", true);

    companion object {
        val individualModes: List<GameMode> = entries.filter { it.isIndividualMode }
        fun fromId(id: String): GameMode = entries.firstOrNull { it.id == id } ?: MIX_RELAY
    }
}

enum class AppThemeMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromId(id: String): AppThemeMode = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    BENGALI("bn");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class AchievementId(val id: String) {
    FIRST_SPRINT("first_sprint"),
    FEVER_MAX("fever_max"),
    HIGH_SCORER("high_scorer"),
    SHARPSHOOTER("sharpshooter"),
    DAILY_HERO("daily_hero"),
    EXPLORER("explorer"),
    STREAK_3("streak_3"),
    VETERAN("veteran");

    companion object {
        fun fromId(id: String): AchievementId? = entries.firstOrNull { it.id == id }
    }
}

enum class ColorChoice(val symbol: String, val colorHex: Long) {
    RED("●", 0xFFEF4444),
    BLUE("■", 0xFF3B82F6),
    GREEN("▲", 0xFF10B981),
    AMBER("◆", 0xFFF59E0B)
}

data class PlayerProgress(
    val onboardingCompleted: Boolean = false,
    val xp: Int = 0,
    val coins: Int = 0,
    val totalGames: Int = 0,
    val totalCorrect: Int = 0,
    val totalAttempts: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyDate: String = "",
    val bestScores: Map<GameMode, Int> = emptyMap(),
    val playedModes: Set<GameMode> = emptySet(),
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
) {
    val level: Int get() = ProgressionEngine.calculateLevel(xp)
    val xpInCurrentLevel: Int get() = ProgressionEngine.xpProgressInLevel(xp)
    val xpRequiredForNextLevel: Int get() = ProgressionEngine.xpForNextLevel(level)
    val overallAccuracyPercent: Int
        get() = if (totalAttempts <= 0) 0 else ((totalCorrect * 100) / totalAttempts).coerceIn(0, 100)
}

data class GameSessionSummary(
    val mode: GameMode,
    val isPractice: Boolean,
    val isDaily: Boolean,
    val score: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val maxComboMultiplier: Int,
    val xpEarned: Int,
    val coinsEarned: Int,
    val isNewPersonalBest: Boolean,
    val leveledUp: Boolean,
    val newlyUnlockedAchievements: Set<AchievementId>
) {
    val totalAttempts: Int get() = correctCount + wrongCount
    val accuracyPercent: Int
        get() = if (totalAttempts <= 0) 0 else ((correctCount * 100) / totalAttempts).coerceIn(0, 100)
}
