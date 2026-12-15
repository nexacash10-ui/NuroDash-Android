package com.nurodash.braingame.domain

import kotlin.math.abs
import kotlin.random.Random

// 1. QUICK MATH
data class MathPuzzle(
    val expression: String,
    val correctAnswer: Int,
    val options: List<Int>
)

object QuickMathEngine {
    fun generate(difficultyLevel: Int, random: Random = Random.Default): MathPuzzle {
        val tier = difficultyLevel.coerceIn(1, 5)
        val opRoll = when (tier) {
            1 -> random.nextInt(2) // +, -
            2 -> random.nextInt(3) // +, -, *
            else -> random.nextInt(4) // +, -, *, /
        }

        val expression: String
        val answer: Int

        when (opRoll) {
            0 -> { // Addition
                val maxVal = 12 + tier * 10
                val a = random.nextInt(3, maxVal)
                val b = random.nextInt(3, maxVal)
                expression = "$a + $b = ?"
                answer = a + b
            }
            1 -> { // Subtraction (non-negative)
                val maxVal = 15 + tier * 12
                val a = random.nextInt(8, maxVal)
                val b = random.nextInt(2, a)
                expression = "$a − $b = ?"
                answer = a - b
            }
            2 -> { // Multiplication
                val maxA = 5 + tier * 2
                val maxB = 5 + tier * 2
                val a = random.nextInt(2, maxA)
                val b = random.nextInt(2, maxB)
                expression = "$a × $b = ?"
                answer = a * b
            }
            else -> { // Exact integer division
                val divisor = random.nextInt(2, 5 + tier * 2)
                val quotient = random.nextInt(2, 6 + tier * 2)
                val dividend = divisor * quotient
                expression = "$dividend ÷ $divisor = ?"
                answer = quotient
            }
        }

        val options = linkedSetOf(answer)
        val offsets = listOf(-10, -5, -4, -3, -2, -1, 1, 2, 3, 4, 5, 10, -6, 6, -8, 8).shuffled(random)
        for (delta in offsets) {
            if (options.size >= 4) break
            val candidate = answer + delta
            if (candidate >= 0 && candidate != answer) {
                options.add(candidate)
            }
        }
        var fallback = 1
        while (options.size < 4) {
            val candidate = answer + fallback
            if (candidate >= 0) options.add(candidate)
            fallback++
        }

        return MathPuzzle(
            expression = expression,
            correctAnswer = answer,
            options = options.toList().shuffled(random)
        )
    }
}

// 2. MEMORY FLASH
data class MemoryPuzzle(
    val gridSize: Int,
    val sequence: List<Int>
) {
    val totalCells: Int get() = gridSize * gridSize
}

object MemoryFlashEngine {
    fun generate(round: Int, random: Random = Random.Default): MemoryPuzzle {
        val gridSize = if (round >= 4) 4 else 3
        val totalCells = gridSize * gridSize
        val sequenceLength = (3 + (round / 2)).coerceIn(3, 7)
        val seq = mutableListOf<Int>()
        repeat(sequenceLength) {
            var next = random.nextInt(totalCells)
            // Avoid repeating the exact same cell back-to-back for better visual clarity
            if (seq.isNotEmpty() && next == seq.last()) {
                next = (next + 1 + random.nextInt(totalCells - 1)) % totalCells
            }
            seq.add(next)
        }
        return MemoryPuzzle(gridSize = gridSize, sequence = seq)
    }

    fun isStepCorrect(puzzle: MemoryPuzzle, stepIndex: Int, tappedCell: Int): Boolean {
        if (stepIndex !in puzzle.sequence.indices) return false
        return puzzle.sequence[stepIndex] == tappedCell
    }
}

// 3. REFLEX RUSH
object ReflexRushEngine {
    const val MIN_DELAY_MS = 700L
    const val MAX_DELAY_MS = 1900L

    fun nextDelayMs(random: Random = Random.Default): Long {
        return random.nextLong(MIN_DELAY_MS, MAX_DELAY_MS + 1)
    }

    fun scoreForReactionMs(reactionMs: Long): Int {
        val clamped = reactionMs.coerceAtLeast(1L)
        return when {
            clamped <= 250L -> 120
            clamped <= 360L -> 95
            clamped <= 500L -> 70
            clamped <= 750L -> 45
            else -> 25
        }
    }
}

// 4. COLOR TRAP (Accessible Stroop)
enum class ColorTrapRule {
    MATCH_INK_COLOR,
    MATCH_WRITTEN_WORD
}

data class ColorTrapPuzzle(
    val wordChoice: ColorChoice,
    val inkChoice: ColorChoice,
    val rule: ColorTrapRule,
    val options: List<ColorChoice>
) {
    val correctAnswer: ColorChoice
        get() = when (rule) {
            ColorTrapRule.MATCH_INK_COLOR -> inkChoice
            ColorTrapRule.MATCH_WRITTEN_WORD -> wordChoice
        }
}

object ColorTrapEngine {
    fun generate(random: Random = Random.Default): ColorTrapPuzzle {
        val all = ColorChoice.entries
        val word = all[random.nextInt(all.size)]
        // 75% chance of incongruent Stroop trap for genuine challenge
        val ink = if (random.nextFloat() < 0.75f) {
            val others = all.filter { it != word }
            others[random.nextInt(others.size)]
        } else {
            word
        }
        val rule = if (random.nextBoolean()) {
            ColorTrapRule.MATCH_INK_COLOR
        } else {
            ColorTrapRule.MATCH_WRITTEN_WORD
        }
        return ColorTrapPuzzle(
            wordChoice = word,
            inkChoice = ink,
            rule = rule,
            options = all.shuffled(random)
        )
    }
}

// 5. ODD ONE OUT (Mathematically guaranteed EXACTLY 1 unique tile)
data class OddOneOutPuzzle(
    val gridSize: Int,
    val items: List<String>,
    val oddIndex: Int
)

object OddOneOutEngine {
    private val symbolPairs = listOf(
        "◆" to "◇",
        "●" to "○",
        "■" to "□",
        "▲" to "△",
        "★" to "☆",
        "♠" to "♣",
        "☀" to "★",
        "♦" to "♥",
        "⊕" to "⊗",
        "⬟" to "⬡",
        "8" to "B",
        "O" to "Q",
        "M" to "W",
        "6" to "9",
        "E" to "F"
    )

    fun generate(difficultyLevel: Int, random: Random = Random.Default): OddOneOutPuzzle {
        val gridSize = if (difficultyLevel >= 3) 4 else 3
        val count = gridSize * gridSize
        val pair = symbolPairs[random.nextInt(symbolPairs.size)]
        val swap = random.nextBoolean()
        val commonSymbol = if (swap) pair.first else pair.second
        val uniqueSymbol = if (swap) pair.second else pair.first

        val oddIndex = random.nextInt(count)
        val items = List(count) { idx ->
            if (idx == oddIndex) uniqueSymbol else commonSymbol
        }
        return OddOneOutPuzzle(gridSize = gridSize, items = items, oddIndex = oddIndex)
    }
}

// 6. PATTERN MASTER (Unambiguous sequence + 3 unique distractors)
data class PatternPuzzle(
    val sequence: List<String>,
    val correctAnswer: String,
    val options: List<String>
)

object PatternMasterEngine {
    private val symbolCycles = listOf(
        listOf("●", "▲", "■"),
        listOf("★", "◆", "●"),
        listOf("▲", "■", "◆", "●"),
        listOf("○", "●", "◇", "◆")
    )

    fun generate(difficultyLevel: Int, random: Random = Random.Default): PatternPuzzle {
        val tier = difficultyLevel.coerceIn(1, 5)
        val type = random.nextInt(4)
        return when (type) {
            0 -> generateArithmetic(tier, random)
            1 -> generateGrowingStep(tier, random)
            2 -> generateSymbolCycle(random)
            else -> generateDoublingOrSquares(tier, random)
        }
    }

    private fun generateArithmetic(tier: Int, random: Random): PatternPuzzle {
        val step = random.nextInt(2, 5 + tier * 2) * if (random.nextBoolean()) 1 else -1
        val start = if (step > 0) random.nextInt(2, 20) else random.nextInt(30, 60)
        val nums = List(5) { i -> start + i * step }
        val answer = nums.last()
        return buildNumericPuzzle(nums.dropLast(1), answer, abs(step), random)
    }

    private fun generateGrowingStep(tier: Int, random: Random): PatternPuzzle {
        val start = random.nextInt(1, 10 + tier * 2)
        val baseDiff = random.nextInt(1, 4)
        val increment = random.nextInt(1, 3)
        val nums = mutableListOf(start)
        var diff = baseDiff
        repeat(4) {
            nums.add(nums.last() + diff)
            diff += increment
        }
        val answer = nums.last()
        return buildNumericPuzzle(nums.dropLast(1), answer, diff, random)
    }

    private fun generateDoublingOrSquares(tier: Int, random: Random): PatternPuzzle {
        return if (random.nextBoolean()) {
            // Perfect squares starting from n
            val startN = random.nextInt(1, 4 + tier)
            val nums = List(5) { i -> (startN + i) * (startN + i) }
            buildNumericPuzzle(nums.dropLast(1), nums.last(), 4, random)
        } else {
            // Multiples / doubling
            val start = random.nextInt(1, 5)
            val nums = List(5) { i -> start * (1 shl i) }
            buildNumericPuzzle(nums.dropLast(1), nums.last(), start * 2, random)
        }
    }

    private fun generateSymbolCycle(random: Random): PatternPuzzle {
        val cycle = symbolCycles[random.nextInt(symbolCycles.size)]
        val offset = random.nextInt(cycle.size)
        val full = List(5) { i -> cycle[(offset + i) % cycle.size] }
        val answer = full.last()
        val optionPool = linkedSetOf(answer)
        for (sym in listOf("●", "▲", "■", "★", "◆", "○", "◇").shuffled(random)) {
            if (optionPool.size >= 4) break
            optionPool.add(sym)
        }
        return PatternPuzzle(
            sequence = full.dropLast(1),
            correctAnswer = answer,
            options = optionPool.toList().shuffled(random)
        )
    }

    private fun buildNumericPuzzle(
        visible: List<Int>,
        answer: Int,
        scale: Int,
        random: Random
    ): PatternPuzzle {
        val opts = linkedSetOf(answer)
        val step = scale.coerceAtLeast(2)
        val candidates = listOf(
            answer + 1, answer - 1, answer + 2, answer - 2,
            answer + step, answer - step, answer + step + 1, answer - step - 1
        ).shuffled(random)
        for (c in candidates) {
            if (opts.size >= 4) break
            if (c != answer) opts.add(c)
        }
        var extra = 3
        while (opts.size < 4) {
            opts.add(answer + extra)
            extra++
        }
        return PatternPuzzle(
            sequence = visible.map { it.toString() },
            correctAnswer = answer.toString(),
            options = opts.map { it.toString() }.shuffled(random)
        )
    }
}

// 7. MIX RELAY COORDINATOR
object MixRelayCoordinator {
    val relayRotation: List<GameMode> = listOf(
        GameMode.QUICK_MATH,
        GameMode.COLOR_TRAP,
        GameMode.ODD_ONE_OUT,
        GameMode.PATTERN_MASTER,
        GameMode.REFLEX_RUSH,
        GameMode.MEMORY_FLASH
    )

    const val ANSWERS_PER_SEGMENT = 3

    fun activeSubModeForCorrectCount(correctCount: Int, seedOffset: Int = 0): GameMode {
        val segment = (correctCount.coerceAtLeast(0)) / ANSWERS_PER_SEGMENT
        val index = (segment + seedOffset.coerceAtLeast(0)) % relayRotation.size
        return relayRotation[index]
    }
}
