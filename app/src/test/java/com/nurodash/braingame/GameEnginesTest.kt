package com.nurodash.braingame

import com.nurodash.braingame.domain.ColorTrapEngine
import com.nurodash.braingame.domain.ColorTrapRule
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.MemoryFlashEngine
import com.nurodash.braingame.domain.MixRelayCoordinator
import com.nurodash.braingame.domain.OddOneOutEngine
import com.nurodash.braingame.domain.PatternMasterEngine
import com.nurodash.braingame.domain.QuickMathEngine
import com.nurodash.braingame.domain.ReflexRushEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEnginesTest {

    @Test
    fun quickMath_generatesValidUniqueOptionsAcross200Seeds() {
        val rng = Random(42L)
        repeat(200) { idx ->
            val tier = (idx % 5) + 1
            val puzzle = QuickMathEngine.generate(tier, rng)
            assertEquals("Must have 4 options", 4, puzzle.options.size)
            assertEquals("Options must be unique", 4, puzzle.options.toSet().size)
            assertTrue("Correct answer must be in options", puzzle.correctAnswer in puzzle.options)
            assertTrue("Correct answer must be non-negative", puzzle.correctAnswer >= 0)
        }
    }

    @Test
    fun memoryFlash_generatesValidBoundedSequences() {
        val rng = Random(101L)
        for (round in 1..10) {
            val puzzle = MemoryFlashEngine.generate(round, rng)
            assertTrue(puzzle.sequence.size in 3..7)
            assertTrue(puzzle.sequence.all { it in 0 until puzzle.totalCells })
            for (i in puzzle.sequence.indices) {
                assertTrue(MemoryFlashEngine.isStepCorrect(puzzle, i, puzzle.sequence[i]))
                val wrongCell = (puzzle.sequence[i] + 1) % puzzle.totalCells
                assertFalse(MemoryFlashEngine.isStepCorrect(puzzle, i, wrongCell))
            }
        }
    }

    @Test
    fun reflexRush_respectsDelayBoundsAndRewardsSpeed() {
        val rng = Random(77L)
        repeat(100) {
            val delay = ReflexRushEngine.nextDelayMs(rng)
            assertTrue(delay in ReflexRushEngine.MIN_DELAY_MS..ReflexRushEngine.MAX_DELAY_MS)
        }
        assertTrue(ReflexRushEngine.scoreForReactionMs(200L) > ReflexRushEngine.scoreForReactionMs(450L))
        assertTrue(ReflexRushEngine.scoreForReactionMs(450L) > ReflexRushEngine.scoreForReactionMs(900L))
    }

    @Test
    fun colorTrap_matchesRuleAccurately() {
        val rng = Random(2026L)
        repeat(100) {
            val puzzle = ColorTrapEngine.generate(rng)
            assertEquals(4, puzzle.options.size)
            assertEquals(4, puzzle.options.toSet().size)
            if (puzzle.rule == ColorTrapRule.MATCH_INK_COLOR) {
                assertEquals(puzzle.inkChoice, puzzle.correctAnswer)
            } else {
                assertEquals(puzzle.wordChoice, puzzle.correctAnswer)
            }
        }
    }

    @Test
    fun oddOneOut_alwaysHasExactlyOneUniqueAnswer() {
        val rng = Random(999L)
        repeat(200) { idx ->
            val puzzle = OddOneOutEngine.generate((idx % 5) + 1, rng)
            val expectedCount = puzzle.gridSize * puzzle.gridSize
            assertEquals(expectedCount, puzzle.items.size)
            val oddValue = puzzle.items[puzzle.oddIndex]
            val occurrencesOfOdd = puzzle.items.count { it == oddValue }
            assertEquals("Odd tile must appear exactly once", 1, occurrencesOfOdd)
            assertEquals("Grid must contain exactly 2 distinct symbols", 2, puzzle.items.toSet().size)
        }
    }

    @Test
    fun patternMaster_alwaysHas4UniqueOptionsIncludingAnswer() {
        val rng = Random(555L)
        repeat(200) { idx ->
            val puzzle = PatternMasterEngine.generate((idx % 5) + 1, rng)
            assertEquals(4, puzzle.sequence.size)
            assertEquals(4, puzzle.options.size)
            assertEquals(4, puzzle.options.toSet().size)
            assertTrue(puzzle.correctAnswer in puzzle.options)
        }
    }

    @Test
    fun mixRelay_switchesModeEveryThreeCorrectAnswers() {
        assertEquals(GameMode.QUICK_MATH, MixRelayCoordinator.activeSubModeForCorrectCount(0))
        assertEquals(GameMode.QUICK_MATH, MixRelayCoordinator.activeSubModeForCorrectCount(2))
        assertEquals(GameMode.COLOR_TRAP, MixRelayCoordinator.activeSubModeForCorrectCount(3))
        assertEquals(GameMode.ODD_ONE_OUT, MixRelayCoordinator.activeSubModeForCorrectCount(6))
        assertEquals(GameMode.PATTERN_MASTER, MixRelayCoordinator.activeSubModeForCorrectCount(9))
    }
}
