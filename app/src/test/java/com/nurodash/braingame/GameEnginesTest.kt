package com.nurodash.braingame

import com.nurodash.braingame.domain.ColorTrapEngine
import com.nurodash.braingame.domain.ColorTrapRule
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.MemoryFlashEngine
import com.nurodash.braingame.domain.MixRelayCoordinator
import com.nurodash.braingame.domain.NumberPopEngine
import com.nurodash.braingame.domain.OddOneOutEngine
import com.nurodash.braingame.domain.QuickMathEngine
import com.nurodash.braingame.domain.ReflexRushEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEnginesTest {

    @Test
    fun quickMath_generatesValidUniqueEasyOptions() {
        val rng = Random(42L)
        repeat(200) { idx ->
            val puzzle = QuickMathEngine.generate((idx % 5) + 1, idx, rng)
            assertEquals(4, puzzle.options.size)
            assertEquals(4, puzzle.options.toSet().size)
            assertTrue(puzzle.correctAnswer in puzzle.options)
            assertTrue(puzzle.correctAnswer >= 0)
        }
    }

    @Test
    fun numberPop_placesExactAscendingTargetsIn3x3Grid() {
        val rng = Random(123L)
        repeat(100) { idx ->
            val puzzle = NumberPopEngine.generate((idx % 5) + 1, idx, rng)
            assertEquals(9, puzzle.gridCells.size)
            val nonNull = puzzle.gridCells.filterNotNull().sorted()
            assertEquals(puzzle.targetNumbers, nonNull)
            assertEquals(1, puzzle.targetNumbers.first())
        }
    }

    @Test
    fun oddOneOut_emojiHuntAlwaysHasExactlyOneUniqueEmoji() {
        val rng = Random(999L)
        repeat(200) { idx ->
            val puzzle = OddOneOutEngine.generate((idx % 5) + 1, idx, rng)
            assertEquals(9, puzzle.items.size)
            val oddValue = puzzle.items[puzzle.oddIndex]
            assertEquals(1, puzzle.items.count { it == oddValue })
            assertEquals(2, puzzle.items.toSet().size)
        }
    }

    @Test
    fun colorTrap_matchesRuleAccurately() {
        val rng = Random(2026L)
        repeat(100) { idx ->
            val puzzle = ColorTrapEngine.generate(idx, rng)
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
    fun memoryFlash_generatesEasyBoundedSequences() {
        val rng = Random(101L)
        for (round in 1..8) {
            val puzzle = MemoryFlashEngine.generate(round, round, rng)
            assertEquals(3, puzzle.gridSize)
            assertTrue(puzzle.sequence.size in 2..4)
            assertTrue(puzzle.sequence.all { it in 0 until 9 })
            for (i in puzzle.sequence.indices) {
                assertTrue(MemoryFlashEngine.isStepCorrect(puzzle, i, puzzle.sequence[i]))
                val wrongCell = (puzzle.sequence[i] + 1) % 9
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
        assertTrue(ReflexRushEngine.scoreForReactionMs(220L) > ReflexRushEngine.scoreForReactionMs(600L))
    }

    @Test
    fun mixRelay_switchesModeEveryThreeCorrectAnswers() {
        assertEquals(GameMode.ODD_ONE_OUT, MixRelayCoordinator.activeSubModeForCorrectCount(0))
        assertEquals(GameMode.QUICK_MATH, MixRelayCoordinator.activeSubModeForCorrectCount(3))
        assertEquals(GameMode.NUMBER_POP, MixRelayCoordinator.activeSubModeForCorrectCount(6))
        assertEquals(GameMode.COLOR_TRAP, MixRelayCoordinator.activeSubModeForCorrectCount(9))
    }
}
