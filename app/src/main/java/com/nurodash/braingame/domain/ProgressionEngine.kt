package com.nurodash.braingame.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object ProgressionEngine {

    const val STANDARD_DURATION_SECONDS = 60

    fun comboMultiplier(streak: Int): Int = when {
        streak >= 9 -> 4
        streak >= 6 -> 3
        streak >= 3 -> 2
        else -> 1
    }

    fun calculatePoints(basePoints: Int, streakBeforeAnswer: Int): Int {
        val multiplier = comboMultiplier(streakBeforeAnswer + 1)
        return (basePoints.coerceAtLeast(10)) * multiplier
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

    fun calculateXpReward(score: Int, correctCount: Int, isPractice: Boolean, isDaily: Boolean): Int {
        if (correctCount <= 0 && score <= 0) return if (isPractice) 5 else 10
        val base = (score / 16) + (correctCount * 3)
        val raw = if (isPractice) (base / 2).coerceAtLeast(6) else base.coerceAtLeast(15)
        return if (isDaily) (raw * 1.25).toInt() else raw
    }

    fun calculateCoinsReward(score: Int, isPractice: Boolean, isDaily: Boolean): Int {
        if (isPractice) return (score / 100).coerceIn(2, 12)
        val base = (score / 30).coerceAtLeast(10)
        return if (isDaily) base + 20 else base
    }

    fun dailySeedForDate(isoDate: String): Long {
        var hash = 1125899906842597L
        for (ch in "NURODASH_DAILY_$isoDate") {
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

    fun unlockOrSelectAvatar(current: PlayerProgress, badge: AvatarBadge): PlayerProgress {
        if (badge in current.unlockedAvatars) {
            return current.copy(selectedAvatar = badge)
        }
        if (current.coins < badge.cost) return current
        return current.copy(
            coins = current.coins - badge.cost,
            unlockedAvatars = current.unlockedAvatars + badge,
            selectedAvatar = badge
        )
    }

    fun unlockOrSelectPalette(current: PlayerProgress, palette: AccentPalette): PlayerProgress {
        if (palette in current.unlockedPalettes) {
            return current.copy(selectedPalette = palette)
        }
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
        isPractice: Boolean,
        isDaily: Boolean,
        todayIso: String,
        score: Int,
        correctCount: Int,
        wrongCount: Int,
        maxComboMultiplier: Int
    ): Pair<PlayerProgress, GameSessionSummary> {
        val xpEarned = calculateXpReward(score, correctCount, isPractice, isDaily)
        val coinsEarned = calculateCoinsReward(score, isPractice, isDaily)
        val oldLevel = current.level
        val newXp = current.xp + xpEarned
        val newLevel = calculateLevel(newXp)
        val leveledUp = newLevel > oldLevel

        val previousBest = current.bestScores[mode] ?: 0
        val isNewBest = !isPractice && score > 0 && score > previousBest
        val updatedBests = current.bestScores.toMutableMap()
        if (isNewBest) {
            updatedBests[mode] = score
        }

        val updatedPlayedModes = current.playedModes.toMutableSet()
        if (mode.isIndividualMode) {
            updatedPlayedModes.add(mode)
        }

        val updatedDailyStreak = if (isDaily && !isPractice) {
            nextDailyStreak(current.lastDailyDate, current.dailyStreak, todayIso)
        } else {
            current.dailyStreak
        }
        val updatedLastDaily = if (isDaily && !isPractice) todayIso else current.lastDailyDate

        val updatedTotalGames = current.totalGames + 1
        val totalAttemptsThisGame = correctCount + wrongCount
        val accuracyPercent = if (totalAttemptsThisGame <= 0) 0 else (correctCount * 100) / totalAttemptsThisGame

        val newlyUnlocked = mutableSetOf<AchievementId>()
        fun unlock(id: AchievementId, condition: Boolean) {
            if (condition && id !in current.unlockedAchievements) {
                newlyUnlocked.add(id)
            }
        }

        unlock(AchievementId.FIRST_SPRINT, !isPractice)
        unlock(AchievementId.FEVER_MAX, maxComboMultiplier >= 4)
        unlock(AchievementId.HIGH_SCORER, !isPractice && score >= 1000)
        unlock(AchievementId.SHARPSHOOTER, !isPractice && totalAttemptsThisGame >= 10 && accuracyPercent >= 90)
        unlock(AchievementId.DAILY_HERO, isDaily && !isPractice)
        unlock(AchievementId.EXPLORER, updatedPlayedModes.containsAll(GameMode.individualModes))
        unlock(AchievementId.STREAK_3, updatedDailyStreak >= 3)
        unlock(AchievementId.VETERAN, updatedTotalGames >= 20)

        val updatedProgress = current.copy(
            xp = newXp,
            coins = current.coins + coinsEarned,
            totalGames = updatedTotalGames,
            totalCorrect = current.totalCorrect + correctCount,
            totalAttempts = current.totalAttempts + totalAttemptsThisGame,
            dailyStreak = updatedDailyStreak,
            lastDailyDate = updatedLastDaily,
            bestScores = updatedBests,
            playedModes = updatedPlayedModes,
            unlockedAchievements = current.unlockedAchievements + newlyUnlocked
        )

        val summary = GameSessionSummary(
            mode = mode,
            isPractice = isPractice,
            isDaily = isDaily,
            score = score,
            correctCount = correctCount,
            wrongCount = wrongCount,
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
