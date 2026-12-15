package com.nurodash.braingame

import com.nurodash.braingame.domain.AchievementId
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.PlayerProgress
import com.nurodash.braingame.domain.ProgressionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionEngineTest {

    @Test
    fun comboMultiplier_scalesUpTo4x() {
        assertEquals(1, ProgressionEngine.comboMultiplier(0))
        assertEquals(1, ProgressionEngine.comboMultiplier(2))
        assertEquals(2, ProgressionEngine.comboMultiplier(3))
        assertEquals(3, ProgressionEngine.comboMultiplier(6))
        assertEquals(4, ProgressionEngine.comboMultiplier(9))
        assertEquals(4, ProgressionEngine.comboMultiplier(25))
    }

    @Test
    fun dailySeed_isDeterministicForSameDateAndDiffersAcrossDates() {
        val s1 = ProgressionEngine.dailySeedForDate("2026-12-15")
        val s2 = ProgressionEngine.dailySeedForDate("2026-12-15")
        val s3 = ProgressionEngine.dailySeedForDate("2026-12-16")
        assertEquals(s1, s2)
        assertNotEquals(s1, s3)
    }

    @Test
    fun dailyStreak_incrementsConsecutivelyAndResetsOnGap() {
        assertEquals(1, ProgressionEngine.nextDailyStreak("", 0, "2026-12-15"))
        assertEquals(2, ProgressionEngine.nextDailyStreak("2026-12-15", 1, "2026-12-16"))
        assertEquals(2, ProgressionEngine.nextDailyStreak("2026-12-16", 2, "2026-12-16"))
        assertEquals(1, ProgressionEngine.nextDailyStreak("2026-12-16", 5, "2026-12-18"))
    }

    @Test
    fun applySessionResult_updatesBestScoresAndAchievementsCorrectly() {
        val initial = PlayerProgress()
        val (updated, summary) = ProgressionEngine.applySessionResult(
            current = initial,
            mode = GameMode.QUICK_MATH,
            isPractice = false,
            isDaily = true,
            todayIso = "2026-12-15",
            score = 1200,
            correctCount = 18,
            wrongCount = 1,
            maxComboMultiplier = 4
        )
        assertTrue(summary.isNewPersonalBest)
        assertEquals(1200, updated.bestScores[GameMode.QUICK_MATH])
        assertEquals(1, updated.dailyStreak)
        assertTrue(AchievementId.FIRST_SPRINT in updated.unlockedAchievements)
        assertTrue(AchievementId.FEVER_MAX in updated.unlockedAchievements)
        assertTrue(AchievementId.HIGH_SCORER in updated.unlockedAchievements)
        assertTrue(AchievementId.SHARPSHOOTER in updated.unlockedAchievements)
        assertTrue(AchievementId.DAILY_HERO in updated.unlockedAchievements)

        // Practice mode must NOT overwrite timed personal best
        val (afterPractice, practiceSummary) = ProgressionEngine.applySessionResult(
            current = updated,
            mode = GameMode.QUICK_MATH,
            isPractice = true,
            isDaily = false,
            todayIso = "2026-12-15",
            score = 5000,
            correctCount = 30,
            wrongCount = 0,
            maxComboMultiplier = 4
        )
        assertFalse(practiceSummary.isNewPersonalBest)
        assertEquals(1200, afterPractice.bestScores[GameMode.QUICK_MATH])
    }
}
