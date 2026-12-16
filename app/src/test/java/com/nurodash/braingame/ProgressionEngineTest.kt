package com.nurodash.braingame

import com.nurodash.braingame.domain.AccentPalette
import com.nurodash.braingame.domain.AchievementId
import com.nurodash.braingame.domain.FunnyRide
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.LungiStyle
import com.nurodash.braingame.domain.PlayerProgress
import com.nurodash.braingame.domain.ProgressionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionEngineTest {

    @Test
    fun starCalculation_rewardsFlawlessRunsWithThreeStars() {
        assertEquals(3, ProgressionEngine.calculateStarsForLevelClear(hitsTaken = 0, levelCleared = true))
        assertEquals(2, ProgressionEngine.calculateStarsForLevelClear(hitsTaken = 1, levelCleared = true))
        assertEquals(1, ProgressionEngine.calculateStarsForLevelClear(hitsTaken = 2, levelCleared = true))
        assertEquals(0, ProgressionEngine.calculateStarsForLevelClear(hitsTaken = 0, levelCleared = false))
    }

    @Test
    fun dailySeed_isDeterministicForSameDate() {
        assertEquals(
            ProgressionEngine.dailySeedForDate("2026-12-16"),
            ProgressionEngine.dailySeedForDate("2026-12-16")
        )
        assertNotEquals(
            ProgressionEngine.dailySeedForDate("2026-12-16"),
            ProgressionEngine.dailySeedForDate("2026-12-17")
        )
    }

    @Test
    fun wardrobeAndGarage_unlocksSafelyWithFreeCoins() {
        val start = PlayerProgress(coins = 200)
        val afterLungi = ProgressionEngine.unlockOrSelectLungi(start, LungiStyle.ROYAL)
        assertEquals(LungiStyle.ROYAL, afterLungi.selectedLungi)
        assertEquals(150, afterLungi.coins)

        val afterRide = ProgressionEngine.unlockOrSelectRide(afterLungi, FunnyRide.TORTOISE)
        assertEquals(FunnyRide.TORTOISE, afterRide.selectedRide)
        assertEquals(110, afterRide.coins)

        val afterPalette = ProgressionEngine.unlockOrSelectPalette(afterRide, AccentPalette.EMERALD)
        assertEquals(AccentPalette.EMERALD, afterPalette.selectedPalette)
        assertEquals(60, afterPalette.coins)
    }

    @Test
    fun levelClear_unlocksNextLevelAndGrantsThreeStars() {
        val initial = PlayerProgress()
        assertTrue(initial.isLevelUnlocked(GameMode.LUNGI_RUN, 1))
        assertFalse(initial.isLevelUnlocked(GameMode.LUNGI_RUN, 2))

        val (updated, summary) = ProgressionEngine.applySessionResult(
            current = initial,
            mode = GameMode.LUNGI_RUN,
            levelNumber = 1,
            isPractice = false,
            isDaily = true,
            levelCleared = true,
            todayIso = "2026-12-16",
            score = 1150,
            distanceMeters = 220,
            hitsTaken = 0,
            maxComboMultiplier = 4
        )
        assertEquals(3, summary.starsEarned)
        assertTrue(updated.isLevelUnlocked(GameMode.LUNGI_RUN, 2))
        assertTrue(AchievementId.FIRST_SPRINT in updated.unlockedAchievements)
        assertTrue(AchievementId.STAR_HUNTER in updated.unlockedAchievements)
        assertTrue(AchievementId.HIGH_SCORER in updated.unlockedAchievements)
    }
}
