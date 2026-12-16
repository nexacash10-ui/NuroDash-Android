package com.nurodash.braingame

import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.LevelCatalog
import com.nurodash.braingame.domain.TrackWaveEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEnginesTest {

    @Test
    fun levelCatalog_hasFiveIncreasingLevelsForBothGames() {
        for (mode in GameMode.entries) {
            val levels = LevelCatalog.levelsFor(mode)
            assertEquals(5, levels.size)
            for (i in 1 until levels.size) {
                assertTrue(levels[i].targetDistanceMeters > levels[i - 1].targetDistanceMeters)
                assertTrue(levels[i].baseSpeed >= levels[i - 1].baseSpeed)
            }
        }
    }

    @Test
    fun trackWaveEngine_alwaysLeavesAtLeastOneSafeLaneAcrossBothGames() {
        val rng = Random(2026L)
        for (mode in GameMode.entries) {
            repeat(200) { waveIdx ->
                val entities = TrackWaveEngine.spawnWave(mode, waveIdx, waveIdx * 10, (waveIdx % 5) + 1, rng)
                assertTrue(entities.all { it.lane in 0 until TrackWaveEngine.LANE_COUNT })
                val hazardLanes = entities.filter { it.type.isHazard }.map { it.lane }.toSet()
                assertTrue("Must leave >= 1 safe lane!", hazardLanes.size < TrackWaveEngine.LANE_COUNT)
            }
        }
    }

    @Test
    fun turboSpeed_isStrictlyFasterThanBaseSpeed() {
        val base = 0.025f
        assertTrue(TrackWaveEngine.stepSpeed(base, true) > TrackWaveEngine.stepSpeed(base, false))
    }
}
