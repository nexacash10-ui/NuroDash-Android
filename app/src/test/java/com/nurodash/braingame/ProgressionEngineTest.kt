package com.nurodash.braingame

import com.nurodash.braingame.domain.AccentPalette
import com.nurodash.braingame.domain.AchievementId
import com.nurodash.braingame.domain.AvatarBadge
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
        assertEquals(2, ProgressionEngine.comboMultiplier(3))
        assertEquals(3, ProgressionEngine.comboMultiplier(6))
        assertEquals(4, ProgressionEngine.comboMultiplier(9))
    }

    @Test
    fun dailySeed_isDeterministicForSameDate() {
        val s1 = ProgressionEngine.dailySeedForDate("2026-12-15")
        val s2 = ProgressionEngine.dailySeedForDate("2026-12-15")
        val s3 = ProgressionEngine.dailySeedForDate("2026-12-16")
        assertEquals(s1, s2)
        assertNotEquals(s1, s3)
    }

    @Test
    fun cosmeticShop_unlocksAndEquipsSafely() {
        val broke = PlayerProgress(coins = 20)
        val unchanged = ProgressionEngine.unlockOrSelectAvatar(broke, AvatarBadge.FOX)
        assertEquals(AvatarBadge.SPARK, unchanged.selectedAvatar)
        assertEquals(20, unchanged.coins)

        val rich = PlayerProgress(coins = 100)
        val bought = ProgressionEngine.unlockOrSelectAvatar(rich, AvatarBadge.FOX)
        assertEquals(AvatarBadge.FOX, bought.selectedAvatar)
        assertEquals(60, bought.coins)
        assertTrue(AvatarBadge.FOX in bought.unlockedAvatars)

        val paletteBought = ProgressionEngine.unlockOrSelectPalette(bought, AccentPalette.EMERALD)
        assertEquals(AccentPalette.EMERALD, paletteBought.selectedPalette)
        assertEquals(10, paletteBought.coins)
    }

    @Test
    fun applySessionResult_updatesBestScoresAndAchievements() {
        val initial = PlayerProgress()
        val (updated, summary) = ProgressionEngine.applySessionResult(
            current = initial,
            mode = GameMode.NUMBER_POP,
            isPractice = false,
            isDaily = true,
            todayIso = "2026-12-15",
            score = 1200,
            correctCount = 15,
            wrongCount = 1,
            maxComboMultiplier = 4
        )
        assertTrue(summary.isNewPersonalBest)
        assertEquals(1200, updated.bestScores[GameMode.NUMBER_POP])
        assertTrue(AchievementId.FIRST_SPRINT in updated.unlockedAchievements)
        assertTrue(AchievementId.HIGH_SCORER in updated.unlockedAchievements)
        assertTrue(AchievementId.DAILY_HERO in updated.unlockedAchievements)

        val (afterPractice, practiceSummary) = ProgressionEngine.applySessionResult(
            current = updated,
            mode = GameMode.NUMBER_POP,
            isPractice = true,
            isDaily = false,
            todayIso = "2026-12-15",
            score = 9999,
            correctCount = 30,
            wrongCount = 0,
            maxComboMultiplier = 4
        )
        assertFalse(practiceSummary.isNewPersonalBest)
        assertEquals(1200, afterPractice.bestScores[GameMode.NUMBER_POP])
    }
}
