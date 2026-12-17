package com.nurodash.braingame.domain

enum class GameMode(
    val id: String,
    val levelCount: Int,
    val accentHex: Long,
    val secondaryHex: Long,
    val emoji: String
) {
    LUNGI_RUN("lungi_run", 5, 0xFF2563EB, 0xFF0EA5E9, "🏃"),
    FUNNY_PUZZLE("funny_puzzle", 8, 0xFF8B5CF6, 0xFFEC4899, "🧠"),
    CRAZY_RACE("crazy_race", 5, 0xFFF97316, 0xFFEF4444, "🛺");

    companion object {
        val totalMaxStarsAll: Int get() = entries.sumOf { it.levelCount * 3 }
        fun fromId(id: String): GameMode = entries.firstOrNull { it.id == id } ?: LUNGI_RUN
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

enum class LungiStyle(
    val id: String,
    val cost: Int,
    val lungiPrimaryHex: Long,
    val lungiStripeHex: Long,
    val gamchaHex: Long
) {
    CLASSIC("classic", 0, 0xFF1D4ED8, 0xFF93C5FD, 0xFFEF4444),
    ROYAL("royal", 50, 0xFFB45309, 0xFFFDE047, 0xFF7C3AED),
    NEON("neon", 90, 0xFF059669, 0xFF6EE7B7, 0xFFF97316),
    HERO("hero", 140, 0xFFDC2626, 0xFFFCA5A5, 0xFFFACC15);

    companion object {
        fun fromId(id: String): LungiStyle = entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class FunnyRide(val id: String, val emoji: String, val cost: Int, val bodyHex: Long) {
    RICKSHAW("rickshaw", "🛺", 0, 0xFF10B981),
    TORTOISE("tortoise", "🐢", 40, 0xFF22C55E),
    CHICKEN("chicken", "🐔", 80, 0xFFF59E0B),
    BANANA("banana", "🍌", 120, 0xFFEAB308),
    UFO("ufo", "🛸", 200, 0xFF8B5CF6);

    companion object {
        fun fromId(id: String): FunnyRide = entries.firstOrNull { it.id == id } ?: RICKSHAW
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
    STAR_HUNTER("star_hunter"),
    DAILY_HERO("daily_hero"),
    EXPLORER("explorer"),
    STREAK_3("streak_3"),
    VETERAN("veteran");

    companion object {
        fun fromId(id: String): AchievementId? = entries.firstOrNull { it.id == id }
    }
}

data class GameLevelSpec(
    val mode: GameMode,
    val levelNumber: Int,
    val targetDistanceMeters: Int,
    val baseSpeed: Float,
    val roadBgHex: Long,
    val shoulderHex: Long,
    val stripeHex: Long,
    val isRailTheme: Boolean = false,
    val isRainTheme: Boolean = false
)

data class PlayerProgress(
    val onboardingCompleted: Boolean = false,
    val xp: Int = 0,
    val coins: Int = 0,
    val totalGames: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyDate: String = "",
    val bestScores: Map<GameMode, Int> = emptyMap(),
    val playedModes: Set<GameMode> = emptySet(),
    val levelStars: Map<String, Int> = emptyMap(),
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val unlockedLungis: Set<LungiStyle> = setOf(LungiStyle.CLASSIC),
    val selectedLungi: LungiStyle = LungiStyle.CLASSIC,
    val unlockedRides: Set<FunnyRide> = setOf(FunnyRide.RICKSHAW),
    val selectedRide: FunnyRide = FunnyRide.RICKSHAW,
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

    fun starsFor(mode: GameMode, levelNumber: Int): Int = levelStars["${mode.id}_$levelNumber"] ?: 0

    fun isLevelUnlocked(mode: GameMode, levelNumber: Int): Boolean {
        if (levelNumber <= 1) return true
        return starsFor(mode, levelNumber - 1) > 0
    }

    fun totalStarsFor(mode: GameMode): Int = (1..mode.levelCount).sumOf { starsFor(mode, it) }

    val totalStarsAll: Int get() = GameMode.entries.sumOf { totalStarsFor(it) }
}

data class GameSessionSummary(
    val mode: GameMode,
    val levelNumber: Int,
    val isPractice: Boolean,
    val isDaily: Boolean,
    val levelCleared: Boolean,
    val starsEarned: Int,
    val score: Int,
    val distanceMeters: Int,
    val hitsTaken: Int,
    val maxComboMultiplier: Int,
    val xpEarned: Int,
    val coinsEarned: Int,
    val isNewPersonalBest: Boolean,
    val leveledUp: Boolean,
    val newlyUnlockedAchievements: Set<AchievementId>
)
