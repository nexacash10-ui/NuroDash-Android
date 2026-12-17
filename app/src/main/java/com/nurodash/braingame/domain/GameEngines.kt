package com.nurodash.braingame.domain

import kotlin.random.Random

enum class TrackItemType(
    val emoji: String,
    val isHazard: Boolean,
    val canJumpOver: Boolean,
    val scaredByHorn: Boolean
) {
    BANANA("🍌", isHazard = true, canJumpOver = true, scaredByHorn = false),
    BARRIER("🚧", isHazard = true, canJumpOver = true, scaredByHorn = false),
    PUDDLE("💧", isHazard = true, canJumpOver = true, scaredByHorn = false),
    COW("🐄", isHazard = true, canJumpOver = false, scaredByHorn = true),
    SWEET("🍡", isHazard = false, canJumpOver = false, scaredByHorn = false),
    COIN("🪙", isHazard = false, canJumpOver = false, scaredByHorn = false),
    CHILI("🌶️", isHazard = false, canJumpOver = false, scaredByHorn = false)
}

data class TrackEntity(
    val id: Int,
    val lane: Int,
    val progressY: Float,
    val type: TrackItemType,
    val resolved: Boolean = false,
    val scaredOffsetX: Float = 0f
)

object LevelCatalog {
    val runLevels: List<GameLevelSpec> = listOf(
        GameLevelSpec(GameMode.LUNGI_RUN, 1, 220, 0.021f, 0xFF334155, 0xFF16A34A, 0xFFE2E8F0),
        GameLevelSpec(GameMode.LUNGI_RUN, 2, 320, 0.024f, 0xFF3B2F4A, 0xFFEA580C, 0xFFFDE047),
        GameLevelSpec(GameMode.LUNGI_RUN, 3, 420, 0.026f, 0xFF292524, 0xFF65A30D, 0xFFA8A29E, isRailTheme = true),
        GameLevelSpec(GameMode.LUNGI_RUN, 4, 520, 0.028f, 0xFF1E293B, 0xFF0F766E, 0xFF38BDF8, isRainTheme = true),
        GameLevelSpec(GameMode.LUNGI_RUN, 5, 650, 0.031f, 0xFF1E1B4B, 0xFF9333EA, 0xFFFACC15, isRailTheme = true)
    )

    val puzzleLevels: List<GameLevelSpec> = (1..8).map { lvl ->
        GameLevelSpec(
            mode = GameMode.FUNNY_PUZZLE,
            levelNumber = lvl,
            targetDistanceMeters = 100,
            baseSpeed = 0f,
            roadBgHex = 0xFF312E81,
            shoulderHex = 0xFF7C3AED,
            stripeHex = 0xFFFACC15
        )
    }

    val raceLevels: List<GameLevelSpec> = listOf(
        GameLevelSpec(GameMode.CRAZY_RACE, 1, 260, 0.022f, 0xFF3F3F46, 0xFF16A34A, 0xFFF8FAFC),
        GameLevelSpec(GameMode.CRAZY_RACE, 2, 360, 0.025f, 0xFF1E293B, 0xFFD97706, 0xFFFACC15),
        GameLevelSpec(GameMode.CRAZY_RACE, 3, 460, 0.027f, 0xFF27272A, 0xFF15803D, 0xFF4ADE80),
        GameLevelSpec(GameMode.CRAZY_RACE, 4, 560, 0.030f, 0xFF0F172A, 0xFF7C3AED, 0xFF38BDF8, isRainTheme = true),
        GameLevelSpec(GameMode.CRAZY_RACE, 5, 700, 0.033f, 0xFF1E1B4B, 0xFFEC4899, 0xFFFACC15)
    )

    fun levelsFor(mode: GameMode): List<GameLevelSpec> = when (mode) {
        GameMode.LUNGI_RUN -> runLevels
        GameMode.FUNNY_PUZZLE -> puzzleLevels
        GameMode.CRAZY_RACE -> raceLevels
    }

    fun getLevel(mode: GameMode, levelNumber: Int): GameLevelSpec {
        val list = levelsFor(mode)
        return list.firstOrNull { it.levelNumber == levelNumber } ?: list.first()
    }
}

object TrackWaveEngine {
    const val LANE_COUNT = 3
    const val PLAYER_HIT_MIN_Y = 0.72f
    const val PLAYER_HIT_MAX_Y = 0.85f

    fun spawnWave(
        mode: GameMode,
        waveIndex: Int,
        nextIdStart: Int,
        levelNumber: Int,
        random: Random = Random.Default
    ): List<TrackEntity> {
        val lanes = listOf(0, 1, 2).shuffled(random)
        val hazardCount = if (levelNumber >= 3 && random.nextFloat() < 0.45f) 2 else 1

        val hazardPool = if (mode == GameMode.LUNGI_RUN) {
            listOf(TrackItemType.BANANA, TrackItemType.BARRIER, TrackItemType.PUDDLE, TrackItemType.COW)
        } else {
            listOf(TrackItemType.COW, TrackItemType.BANANA, TrackItemType.BARRIER)
        }

        val entities = mutableListOf<TrackEntity>()
        var nextId = nextIdStart

        for (i in 0 until hazardCount) {
            val hazardType = hazardPool[random.nextInt(hazardPool.size)]
            entities.add(
                TrackEntity(
                    id = nextId++,
                    lane = lanes[i],
                    progressY = -0.05f,
                    type = hazardType
                )
            )
        }

        val safeLane = lanes[hazardCount]
        if (random.nextFloat() < 0.78f) {
            val bonus = when {
                waveIndex % 4 == 0 -> TrackItemType.CHILI
                mode == GameMode.LUNGI_RUN && random.nextFloat() < 0.55f -> TrackItemType.SWEET
                else -> TrackItemType.COIN
            }
            entities.add(
                TrackEntity(
                    id = nextId,
                    lane = safeLane,
                    progressY = -0.05f,
                    type = bonus
                )
            )
        }

        return entities
    }

    fun stepSpeed(baseSpeed: Float, turboActive: Boolean): Float {
        return if (turboActive) baseSpeed * 1.48f else baseSpeed
    }
}

/**
 * Pure domain validator for all 8 Interactive Visual Comedy Puzzles!
 */
object FunnyPuzzleValidator {
    const val TOTAL_PUZZLES = 8

    fun isFishCloseEnoughToCat(fishOffsetX: Float, fishOffsetY: Float): Boolean {
        // Cat sits at roughly (-0.30, 0.0), fish starts at (+0.30, 0.0) -> dragging left <= -0.42 feeds kitty!
        return fishOffsetX <= -0.42f && kotlin.math.abs(fishOffsetY) <= 0.35f
    }

    fun isCloudMovedOffSun(cloudOffsetX: Float, cloudOffsetY: Float): Boolean {
        return kotlin.math.hypot(cloudOffsetX, cloudOffsetY) >= 0.28f
    }

    fun areLeavesMovedAside(leavesOffsetX: Float): Boolean {
        return kotlin.math.abs(leavesOffsetX) >= 0.26f
    }

    fun isConeClearedFromParking(coneOffsetX: Float, coneOffsetY: Float): Boolean {
        return kotlin.math.hypot(coneOffsetX, coneOffsetY) >= 0.26f
    }
}
