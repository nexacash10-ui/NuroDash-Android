package com.nurodash.braingame.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object ProgressionEngine {

    const val MAX_LEVEL_NUMBER = 5

    fun comboMultiplier(streak: Int): Int = when {
        streak >= 9 -> 4
        streak >= 6 -> 3
        streak >= 3 -> 2
        else -> 1
    }

    fun calculatePoints(basePoints: Int, streakBefore: Int): Int {
        val multiplier = comboMultiplier(streakBefore + 1)
        return basePoints.coerceAtLeast(10) * multiplier
    }

    fun calculateStarsForLevelClear(hitsTaken: Int, levelCleared: Boolean): Int {
        if (!levelCleared) return 0
        return when {
            hitsTaken <= 0 -> 3
            hitsTaken == 1 -> 2
            else -> 1
        }
    }

    fun calculateLevel(totalXp: Int): Int {
        var remaining = totalXp.coerceAtLeast(0)
        var level = 1
        while (remaining >= xpForNextLevel(level)) {
            remaining -= xpForNextLevel(level)
            level++
        }
        return level
    }

    fun xpForNextLevel(level: Int): Int = 100 + (level.coerceAtLeast(1) - 1) * 50

    fun xpProgressInLevel(totalXp: Int): Int {
        var remaining = totalXp.coerceAtLeast(0)
        var level = 1
        while (remaining >= xpForNextLevel(level)) {
            remaining -= xpForNextLevel(level)
            level++
        }
        return remaining
    }

    fun calculateXpReward(score: Int, levelCleared: Boolean, isDaily: Boolean): Int {
        val base = (score / 14).coerceAtLeast(12) + if (levelCleared) 35 else 5
        return if (isDaily) (base * 1.25).toInt() else base
    }

    fun calculateCoinsReward(score: Int, starsEarned: Int, isDaily: Boolean): Int {
        val base = (score / 25).coerceAtLeast(10) + (starsEarned * 12)
        return if (isDaily) base + 20 else base
    }

    fun dailySeedForDate(isoDate: String): Long {
        var hash = 1125899906842597L
        for (ch in "NURODASH_LUNGI_$isoDate") {
            hash = 31L * hash + ch.code.toLong()
        }
        return hash
    }

    fun nextDailyStreak(previousDateIso: String, previousStreak: Int, todayIso: String): Int {
        if (previousDateIso == todayIso) return previousStreak.coerceAtLeast(1)
        if (previousDateIso.isBlank()) return 1
        return try {
            val prev = LocalDate.parse(previousDateIso)
            val today = LocalDate.parse(todayIso)
            val days = ChronoUnit.DAYS.between(prev, today)
            if (days == 1L) previousStreak + 1 else 1
        } catch (_: Exception) {
            1
        }
    }

    fun unlockOrSelectLungi(current: PlayerProgress, style: LungiStyle): PlayerProgress {
        if (style in current.unlockedLungis) return current.copy(selectedLungi = style)
        if (current.coins < style.cost) return current
        return current.copy(
            coins = current.coins - style.cost,
            unlockedLungis = current.unlockedLungis + style,
            selectedLungi = style
        )
    }

    fun unlockOrSelectRide(current: PlayerProgress, ride: FunnyRide): PlayerProgress {
        if (ride in current.unlockedRides) return current.copy(selectedRide = ride)
        if (current.coins < ride.cost) return current
        return current.copy(
            coins = current.coins - ride.cost,
            unlockedRides = current.unlockedRides + ride,
            selectedRide = ride
        )
    }

    fun unlockOrSelectPalette(current: PlayerProgress, palette: AccentPalette): PlayerProgress {
        if (palette in current.unlockedPalettes) return current.copy(selectedPalette = palette)
        if (current.coins < palette.cost) return current
        return current.copy(
            coins = current.coins - palette.cost,
            unlockedPalettes = current.unlockedPalettes + palette,
            selectedPalette = palette
        )
    }

    fun applySessionResult(
        current: PlayerProgress,
        mode: GameMode,
        levelNumber: Int,
        isPractice: Boolean,
        isDaily: Boolean,
        levelCleared: Boolean,
        todayIso: String,
        score: Int,
        distanceMeters: Int,
        hitsTaken: Int,
        maxComboMultiplier: Int
    ): Pair<PlayerProgress, GameSessionSummary> {
        val starsEarned = if (isPractice) 0 else calculateStarsForLevelClear(hitsTaken, levelCleared)
        val xpEarned = calculateXpReward(score, levelCleared, isDaily)
        val coinsEarned = calculateCoinsReward(score, starsEarned, isDaily)

        val oldLevel = current.level
        val newXp = current.xp + xpEarned
        val leveledUp = calculateLevel(newXp) > oldLevel

        val previousBest = current.bestScores[mode] ?: 0
        val isNewBest = score > 0 && score > previousBest
        val updatedBests = current.bestScores.toMutableMap()
        if (isNewBest) updatedBests[mode] = score

        val updatedLevelStars = current.levelStars.toMutableMap()
        if (!isPractice && starsEarned > 0) {
            val key = "${mode.id}_$levelNumber"
            updatedLevelStars[key] = maxOf(updatedLevelStars[key] ?: 0, starsEarned)
        }

        val updatedPlayed = current.playedModes + mode
        val updatedStreak = if (isDaily && (levelCleared || distanceMeters >= 150)) {
            nextDailyStreak(current.lastDailyDate, current.dailyStreak, todayIso)
        } else {
            current.dailyStreak
        }
        val updatedLastDaily = if (isDaily && (levelCleared || distanceMeters >= 150)) todayIso else current.lastDailyDate
        val updatedTotalGames = current.totalGames + 1

        val newlyUnlocked = mutableSetOf<AchievementId>()
        fun unlock(id: AchievementId, cond: Boolean) {
            if (cond && id !in current.unlockedAchievements) newlyUnlocked.add(id)
        }

        unlock(AchievementId.FIRST_SPRINT, levelCleared)
        unlock(AchievementId.FEVER_MAX, maxComboMultiplier >= 4)
        unlock(AchievementId.HIGH_SCORER, score >= 1000)
        unlock(AchievementId.STAR_HUNTER, starsEarned == 3)
        unlock(AchievementId.DAILY_HERO, isDaily && (levelCleared || distanceMeters >= 150))
        unlock(AchievementId.EXPLORER, updatedPlayed.containsAll(GameMode.entries))
        unlock(AchievementId.STREAK_3, updatedStreak >= 3)
        unlock(AchievementId.VETERAN, updatedTotalGames >= 15)

        val updatedProgress = current.copy(
            xp = newXp,
            coins = current.coins + coinsEarned,
            totalGames = updatedTotalGames,
            dailyStreak = updatedStreak,
            lastDailyDate = updatedLastDaily,
            bestScores = updatedBests,
            playedModes = updatedPlayed,
            levelStars = updatedLevelStars,
            unlockedAchievements = current.unlockedAchievements + newlyUnlocked
        )

        val summary = GameSessionSummary(
            mode = mode,
            levelNumber = levelNumber,
            isPractice = isPractice,
            isDaily = isDaily,
            levelCleared = levelCleared,
            starsEarned = starsEarned,
            score = score,
            distanceMeters = distanceMeters,
            hitsTaken = hitsTaken,
            maxComboMultiplier = maxComboMultiplier,
            xpEarned = xpEarned,
            coinsEarned = coinsEarned,
            isNewPersonalBest = isNewBest,
            leveledUp = leveledUp,
            newlyUnlockedAchievements = newlyUnlocked
        )
        return updatedProgress to summary
    }
}
