package com.nurodash.braingame

import com.nurodash.braingame.domain.FunnyPuzzleValidator
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.LevelCatalog
import com.nurodash.braingame.domain.TrackWaveEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEnginesTest {

    @Test
    fun levelCatalog_hasConfiguredLevelsForAllThreeGames() {
        assertEquals(5, LevelCatalog.levelsFor(GameMode.LUNGI_RUN).size)
        assertEquals(8, LevelCatalog.levelsFor(GameMode.FUNNY_PUZZLE).size)
        assertEquals(5, LevelCatalog.levelsFor(GameMode.CRAZY_RACE).size)
        assertEquals(54, GameMode.totalMaxStarsAll)
    }

    @Test
    fun trackWaveEngine_alwaysLeavesAtLeastOneSafeLane() {
        val rng = Random(2026L)
        for (mode in listOf(GameMode.LUNGI_RUN, GameMode.CRAZY_RACE)) {
            repeat(200) { waveIdx ->
                val entities = TrackWaveEngine.spawnWave(mode, waveIdx, waveIdx * 10, (waveIdx % 5) + 1, rng)
                assertTrue(entities.all { it.lane in 0 until TrackWaveEngine.LANE_COUNT })
                val hazardLanes = entities.filter { it.type.isHazard }.map { it.lane }.toSet()
                assertTrue("Must leave >= 1 safe lane!", hazardLanes.size < TrackWaveEngine.LANE_COUNT)
            }
        }
    }

    @Test
    fun funnyPuzzleValidator_validatesInteractiveDragThresholds() {
        assertFalse(FunnyPuzzleValidator.isFishCloseEnoughToCat(-0.10f, 0f))
        assertTrue(FunnyPuzzleValidator.isFishCloseEnoughToCat(-0.50f, 0.05f))

        assertFalse(FunnyPuzzleValidator.isCloudMovedOffSun(0.05f, 0.05f))
        assertTrue(FunnyPuzzleValidator.isCloudMovedOffSun(0.35f, 0.10f))

        assertFalse(FunnyPuzzleValidator.areLeavesMovedAside(0.10f))
        assertTrue(FunnyPuzzleValidator.areLeavesMovedAside(0.32f))

        assertFalse(FunnyPuzzleValidator.isConeClearedFromParking(0.05f, 0.05f))
        assertTrue(FunnyPuzzleValidator.isConeClearedFromParking(-0.35f, 0.10f))
    }
}
