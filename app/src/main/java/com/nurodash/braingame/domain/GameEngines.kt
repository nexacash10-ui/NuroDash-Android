package com.nurodash.braingame.domain

import kotlin.random.Random

// 1. QUICK MATH (Super Easy & Friendly)
data class MathPuzzle(
    val expression: String,
    val correctAnswer: Int,
    val options: List<Int>
)

object QuickMathEngine {
    fun generate(difficultyLevel: Int, random: Random = Random.Default): MathPuzzle {
        val tier = difficultyLevel.coerceIn(1, 5)
        val opRoll = when (tier) {
            1 -> 0 // Easy addition only
            2 -> random.nextInt(2) // Easy +, -
            else -> random.nextInt(4) // Easy +, -, small ×, small ÷
        }

        val expression: String
        val answer: Int

        when (opRoll) {
            0 -> { // Simple Addition (e.g., 4 + 5)
                val maxVal = 8 + tier * 2
                val a = random.nextInt(2, maxVal)
                val b = random.nextInt(1, maxVal)
                expression = "$a + $b = ?"
                answer = a + b
            }
            1 -> { // Simple Subtraction (positive, easy)
                val maxVal = 12 + tier * 2
                val a = random.nextInt(6, maxVal)
                val b = random.nextInt(1, minOf(a, 10))
                expression = "$a − $b = ?"
                answer = a - b
            }
            2 -> { // Tiny Multiplication (2..5 tables only)
                val a = random.nextInt(2, 6)
                val b = random.nextInt(2, 6)
                expression = "$a × $b = ?"
                answer = a * b
            }
            else -> { // Tiny Exact Division (2..5 tables only)
                val divisor = random.nextInt(2, 6)
                val quotient = random.nextInt(2, 6)
                val dividend = divisor * quotient
                expression = "$dividend ÷ $divisor = ?"
                answer = quotient
            }
        }

        val options = linkedSetOf(answer)
        val offsets = listOf(-3, -2, -1, 1, 2, 3, 4, 5, -4, -5).shuffled(random)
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

// 2. MEMORY FLASH (Always 3x3 Big Tiles, Short 3-5 Step Sequences)
data class MemoryPuzzle(
    val gridSize: Int,
    val sequence: List<Int>
) {
    val totalCells: Int get() = gridSize * gridSize
}

object MemoryFlashEngine {
    fun generate(round: Int, random: Random = Random.Default): MemoryPuzzle {
        val gridSize = 3
        val totalCells = gridSize * gridSize
        val sequenceLength = when {
            round <= 3 -> 3
            round <= 6 -> 4
            else -> 5
        }
        val seq = mutableListOf<Int>()
        repeat(sequenceLength) {
            var next = random.nextInt(totalCells)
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

// 3. REFLEX RUSH (Quick Pacing & Generous Scoring)
object ReflexRushEngine {
    const val MIN_DELAY_MS = 650L
    const val MAX_DELAY_MS = 1450L

    fun nextDelayMs(random: Random = Random.Default): Long {
        return random.nextLong(MIN_DELAY_MS, MAX_DELAY_MS + 1)
    }

    fun scoreForReactionMs(reactionMs: Long): Int {
        val clamped = reactionMs.coerceAtLeast(1L)
        return when {
            clamped <= 350L -> 120
            clamped <= 550L -> 95
            clamped <= 800L -> 70
            clamped <= 1100L -> 45
            else -> 25
        }
    }
}

// 4. COLOR TRAP (Gentle Accessible Stroop)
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
        // Gentle mix: 55% matching color & word, 45% classic Stroop trap
        val ink = if (random.nextFloat() < 0.45f) {
            val others = all.filter { it != word }
            others[random.nextInt(others.size)]
        } else {
            word
        }
        val rule = if (random.nextFloat() < 0.65f) {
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

// 5. ODD ONE OUT (Always 3x3 & Crystal-Clear Visual Pairs)
data class OddOneOutPuzzle(
    val gridSize: Int,
    val items: List<String>,
    val oddIndex: Int
)

object OddOneOutEngine {
    private val symbolPairs = listOf(
        "★" to "●",
        "▲" to "■",
        "♥" to "◆",
        "X" to "O",
        "☀" to "●",
        "★" to "■",
        "▲" to "●",
        "♥" to "★",
        "◆" to "○",
        "A" to "O",
        "1" to "8",
        "+" to "●"
    )

    fun generate(difficultyLevel: Int, random: Random = Random.Default): OddOneOutPuzzle {
        val gridSize = 3
        val count = gridSize * gridSize
        val poolSize = if (difficultyLevel <= 1) 6 else symbolPairs.size
        val pair = symbolPairs[random.nextInt(poolSize)]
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

// 6. PATTERN MASTER (Super Easy Counting & Obvious Symbol Patterns)
data class PatternPuzzle(
    val sequence: List<String>,
    val correctAnswer: String,
    val options: List<String>
)

object PatternMasterEngine {
    private val twoSymbolCycles = listOf(
        listOf("●", "▲"),
        listOf("★", "◆"),
        listOf("♥", "●"),
        listOf("▲", "■")
    )

    private val threeSymbolCycles = listOf(
        listOf("●", "▲", "■"),
        listOf("★", "◆", "●")
    )

    fun generate(difficultyLevel: Int, random: Random = Random.Default): PatternPuzzle {
        val tier = difficultyLevel.coerceIn(1, 5)
        val type = if (tier == 1) {
            if (random.nextBoolean()) 0 else 2
        } else {
            random.nextInt(4)
        }
        return when (type) {
            0 -> generateEasyAdd(tier, random)
            1 -> generateEasySubtract(random)
            2 -> generateSymbolCycle(twoSymbolCycles, random)
            else -> generateSymbolCycle(threeSymbolCycles, random)
        }
    }

    private fun generateEasyAdd(tier: Int, random: Random): PatternPuzzle {
        val steps = if (tier == 1) listOf(1, 2, 5) else listOf(1, 2, 3, 5, 10)
        val step = steps[random.nextInt(steps.size)]
        val start = random.nextInt(1, 15)
        val nums = List(5) { i -> start + i * step }
        return buildNumericPuzzle(nums.dropLast(1), nums.last(), step, random)
    }

    private fun generateEasySubtract(random: Random): PatternPuzzle {
        val steps = listOf(1, 2, 5)
        val step = steps[random.nextInt(steps.size)]
        val start = random.nextInt(step * 4 + 2, step * 4 + 16)
        val nums = List(5) { i -> start - i * step }
        return buildNumericPuzzle(nums.dropLast(1), nums.last(), step, random)
    }

    private fun generateSymbolCycle(cycles: List<List<String>>, random: Random): PatternPuzzle {
        val cycle = cycles[random.nextInt(cycles.size)]
        val offset = random.nextInt(cycle.size)
        val full = List(5) { i -> cycle[(offset + i) % cycle.size] }
        val answer = full.last()
        val optionPool = linkedSetOf(answer)
        for (sym in listOf("●", "▲", "■", "★", "◆", "♥").shuffled(random)) {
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
        val step = scale.coerceAtLeast(1)
        val candidates = listOf(
            answer + 1, answer - 1, answer + 2, answer - 2,
            answer + step, answer - step, answer + 3, answer + 5
        ).shuffled(random)
        for (c in candidates) {
            if (opts.size >= 4) break
            if (c >= 0 && c != answer) opts.add(c)
        }
        var extra = 1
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
