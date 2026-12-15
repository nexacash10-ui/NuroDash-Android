package com.nurodash.braingame.domain

enum class GameMode(
    val id: String,
    val isIndividualMode: Boolean,
    val accentHex: Long,
    val secondaryHex: Long,
    val emoji: String
) {
    MIX_RELAY("mix_relay", false, 0xFF2563EB, 0xFF7C3AED, "🤪"),
    MOSQUITO_SLAP("mosquito_slap", true, 0xFFEF4444, 0xFFF97316, "🦟"),
    FEED_PANDA("feed_panda", true, 0xFF10B981, 0xFF059669, "🐼"),
    CATCH_CHICKEN("catch_chicken", true, 0xFFF59E0B, 0xFFEA580C, "🐔"),
    DONT_PRESS("dont_press", true, 0xFFEC4899, 0xFFDB2777, "🚨"),
    SILLY_SPOTTER("silly_spotter", true, 0xFF8B5CF6, 0xFF6366F1, "🤡"),
    SILLY_MATH("silly_math", true, 0xFF0EA5E9, 0xFF2563EB, "🧠");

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

enum class AvatarBadge(val id: String, val emoji: String, val cost: Int) {
    GOOFY("goofy", "😜", 0),
    PANDA("panda", "🐼", 40),
    CHICKEN("chicken", "🐔", 80),
    MOSQUITO("mosquito", "🦟", 120),
    CROWN("crown", "👑", 200);

    companion object {
        fun fromId(id: String): AvatarBadge = entries.firstOrNull { it.id == id } ?: GOOFY
    }
}

enum class AccentPalette(
    val id: String,
    val cost: Int,
    val primaryHex: Long,
    val secondaryHex: Long,
    val darkPrimaryHex: Long
) {
    OCEAN("ocean", 0, 0xFF2563EB, 0xFF7C3AED, 0xFF38BDF8),
    EMERALD("emerald", 50, 0xFF059669, 0xFF0D9488, 0xFF34D399),
    SUNSET("sunset", 100, 0xFFEA580C, 0xFFDB2777, 0xFFFB923C),
    AMETHYST("amethyst", 150, 0xFF7C3AED, 0xFF2563EB, 0xFFA78BFA);

    companion object {
        fun fromId(id: String): AccentPalette = entries.firstOrNull { it.id == id } ?: OCEAN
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
    val unlockedAvatars: Set<AvatarBadge> = setOf(AvatarBadge.GOOFY),
    val selectedAvatar: AvatarBadge = AvatarBadge.GOOFY,
    val unlockedPalettes: Set<AccentPalette> = setOf(AccentPalette.OCEAN),
    val selectedPalette: AccentPalette = AccentPalette.OCEAN,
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
