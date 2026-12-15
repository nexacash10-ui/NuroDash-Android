package com.nurodash.braingame

import com.nurodash.braingame.domain.CatchChickenEngine
import com.nurodash.braingame.domain.ChickenCellType
import com.nurodash.braingame.domain.DontPressEngine
import com.nurodash.braingame.domain.FeedPandaEngine
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.MixRelayCoordinator
import com.nurodash.braingame.domain.MosquitoSlapEngine
import com.nurodash.braingame.domain.SillyMathEngine
import com.nurodash.braingame.domain.SillySpotterEngine
import com.nurodash.braingame.domain.SlapCellType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEnginesTest {

    @Test
    fun mosquitoSlap_hasExactlyOneMosquitoAndValidPets() {
        val rng = Random(42L)
        repeat(150) { idx ->
            val board = MosquitoSlapEngine.generate((idx % 5) + 1, idx, rng)
            assertEquals(9, board.cells.size)
            assertEquals(1, board.cells.count { it == SlapCellType.MOSQUITO })
            assertEquals(SlapCellType.MOSQUITO, board.cells[board.mosquitoIndex])
            assertTrue(board.cells.count { it == SlapCellType.PET } in 1..2)
        }
    }

    @Test
    fun feedPanda_hasExactlyOneYummyFoodAndThreeSillyObjects() {
        val rng = Random(101L)
        repeat(150) { idx ->
            val puzzle = FeedPandaEngine.generate(idx, rng)
            assertEquals(4, puzzle.options.size)
            assertEquals(1, puzzle.options.count { it.isYummyFood })
            assertTrue(puzzle.options[puzzle.foodIndex].isYummyFood)
        }
    }

    @Test
    fun catchChicken_movesToNewTileAndPlacesCacti() {
        val rng = Random(2026L)
        var prev = -1
        repeat(100) { idx ->
            val board = CatchChickenEngine.generate((idx % 5) + 1, idx, prev, rng)
            assertEquals(9, board.cells.size)
            assertEquals(1, board.cells.count { it == ChickenCellType.CHICKEN })
            assertNotEquals(prev, board.chickenIndex)
            assertTrue(board.cells.count { it == ChickenCellType.CACTUS } in 1..2)
            prev = board.chickenIndex
        }
    }

    @Test
    fun dontPress_generatesBothCommandsWithValidDurations() {
        val rng = Random(77L)
        var sawTap = false
        var sawStop = false
        repeat(100) { idx ->
            val round = DontPressEngine.generate((idx % 5) + 1, idx, rng)
            if (round.shouldPress) sawTap = true else sawStop = true
            assertTrue(round.durationMs in 1000L..2500L)
        }
        assertTrue(sawTap && sawStop)
    }

    @Test
    fun sillySpotter_alwaysHasExactlyOneUniqueEmoji() {
        val rng = Random(555L)
        repeat(150) { idx ->
            val puzzle = SillySpotterEngine.generate(idx, rng)
            assertEquals(9, puzzle.items.size)
            val odd = puzzle.items[puzzle.oddIndex]
            assertEquals(1, puzzle.items.count { it == odd })
            assertEquals(2, puzzle.items.toSet().size)
        }
    }

    @Test
    fun sillyMath_generatesUniqueNonNegativeOptions() {
        val rng = Random(999L)
        repeat(150) { idx ->
            val puzzle = SillyMathEngine.generate((idx % 5) + 1, idx, rng)
            assertEquals(4, puzzle.options.size)
            assertEquals(4, puzzle.options.toSet().size)
            assertTrue(puzzle.correctAnswer in puzzle.options)
            assertTrue(puzzle.correctAnswer >= 0)
        }
    }

    @Test
    fun mixRelay_switchesComedyGamesEveryThreePoints() {
        assertEquals(GameMode.MOSQUITO_SLAP, MixRelayCoordinator.activeSubModeForCorrectCount(0))
        assertEquals(GameMode.FEED_PANDA, MixRelayCoordinator.activeSubModeForCorrectCount(3))
        assertEquals(GameMode.CATCH_CHICKEN, MixRelayCoordinator.activeSubModeForCorrectCount(6))
        assertEquals(GameMode.DONT_PRESS, MixRelayCoordinator.activeSubModeForCorrectCount(9))
    }
}
