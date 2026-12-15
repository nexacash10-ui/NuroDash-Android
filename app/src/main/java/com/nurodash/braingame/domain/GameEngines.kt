package com.nurodash.braingame.domain

import kotlin.random.Random

// 1. QUICK MATH (Super Easy, Friendly Sums)
data class MathPuzzle(
    val id: Int,
    val expression: String,
    val correctAnswer: Int,
    val options: List<Int>
)

object QuickMathEngine {
    fun generate(difficultyLevel: Int, puzzleId: Int = 0, random: Random = Random.Default): MathPuzzle {
        val tier = difficultyLevel.coerceIn(1, 5)
        val opRoll = when (tier) {
            1 -> 0 // Easy addition only
            2 -> random.nextInt(2) // Easy +, -
            else -> random.nextInt(4) // Easy +, -, small ×, small ÷
        }

        val expression: String
        val answer: Int

        when (opRoll) {
            0 -> {
                val maxVal = 8 + tier * 2
                val a = random.nextInt(2, maxVal)
                val b = random.nextInt(1, maxVal)
                expression = "$a + $b = ?"
                answer = a + b
            }
            1 -> {
                val maxVal = 12 + tier * 2
                val a = random.nextInt(6, maxVal)
                val b = random.nextInt(1, minOf(a, 10))
                expression = "$a − $b = ?"
                answer = a - b
            }
            2 -> {
                val a = random.nextInt(2, 6)
                val b = random.nextInt(2, 6)
                expression = "$a × $b = ?"
                answer = a * b
            }
            else -> {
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
            if (candidate >= 0 && candidate != answer) options.add(candidate)
        }
        var fallback = 1
        while (options.size < 4) {
            val candidate = answer + fallback
            if (candidate >= 0) options.add(candidate)
            fallback++
        }

        return MathPuzzle(
            id = puzzleId,
            expression = expression,
            correctAnswer = answer,
            options = options.toList().shuffled(random)
        )
    }
}

// 2. BUBBLE 1-2-3 (Super Popular Ascending Number Bubble Pop!)
data class NumberPopPuzzle(
    val id: Int,
    val gridCells: List<Int?>, // 9 slots (3x3); null = empty spacer, Int = bubble number
    val targetNumbers: List<Int> // e.g., [1, 2, 3, 4, 5, 6]
)

object NumberPopEngine {
    fun generate(difficultyLevel: Int, puzzleId: Int = 0, random: Random = Random.Default): NumberPopPuzzle {
        val count = when {
            difficultyLevel <= 1 -> 5
            difficultyLevel <= 3 -> 6
            else -> 7
        }
        val targets = (1..count).toList()
        val slots = MutableList<Int?>(9) { null }
        val positions = (0 until 9).shuffled(random).take(count)
        positions.forEachIndexed { idx, slotIndex ->
            slots[slotIndex] = targets[idx]
        }
        return NumberPopPuzzle(
            id = puzzleId,
            gridCells = slots,
            targetNumbers = targets
        )
    }
}

// 3. EMOJI HUNT (Vivid 3x3 Odd One Out — Guaranteed Exactly 1 Unique Emoji!)
data class OddOneOutPuzzle(
    val id: Int,
    val gridSize: Int,
    val items: List<String>,
    val oddIndex: Int
)

object OddOneOutEngine {
    private val emojiPairs = listOf(
        "🍎" to "🍓",
        "😀" to "😎",
        "🐶" to "🐱",
        "⚽" to "🏀",
        "🚗" to "🚕",
        "🌙" to "☀️",
        "🍕" to "🍔",
        "🦋" to "🐝",
        "🌸" to "🌻",
        "🎈" to "🎁",
        "🚀" to "✈️",
        "💎" to "👑",
        "🍉" to "🍍",
        "🐼" to "🐨",
        "⭐" to "🔥"
    )

    fun generate(difficultyLevel: Int, puzzleId: Int = 0, random: Random = Random.Default): OddOneOutPuzzle {
        val gridSize = 3
        val count = gridSize * gridSize
        val poolLimit = if (difficultyLevel <= 1) 8 else emojiPairs.size
        val pair = emojiPairs[random.nextInt(poolLimit)]
        val swap = random.nextBoolean()
        val commonEmoji = if (swap) pair.first else pair.second
        val uniqueEmoji = if (swap) pair.second else pair.first

        val oddIndex = random.nextInt(count)
        val items = List(count) { idx -> if (idx == oddIndex) uniqueEmoji else commonEmoji }
        return OddOneOutPuzzle(
            id = puzzleId,
            gridSize = gridSize,
            items = items,
            oddIndex = oddIndex
        )
    }
}

// 4. COLOR POP (Friendly Accessible Color Match + Gentle Stroop Twist)
enum class ColorTrapRule {
    MATCH_INK_COLOR,
    MATCH_WRITTEN_WORD
}

data class ColorTrapPuzzle(
    val id: Int,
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
    fun generate(puzzleId: Int = 0, random: Random = Random.Default): ColorTrapPuzzle {
        val all = ColorChoice.entries
        val word = all[random.nextInt(all.size)]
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
            id = puzzleId,
            wordChoice = word,
            inkChoice = ink,
            rule = rule,
            options = all.shuffled(random)
        )
    }
}

// 5. MEMORY GLOW (Easy 3x3 Grid, 2 to 4 Glowing Tiles)
data class MemoryPuzzle(
    val id: Int,
    val gridSize: Int,
    val sequence: List<Int>
) {
    val totalCells: Int get() = gridSize * gridSize
}

object MemoryFlashEngine {
    fun generate(round: Int, puzzleId: Int = 0, random: Random = Random.Default): MemoryPuzzle {
        val gridSize = 3
        val totalCells = gridSize * gridSize
        val sequenceLength = when {
            round <= 2 -> 2
            round <= 5 -> 3
            else -> 4
        }
        val seq = mutableListOf<Int>()
        repeat(sequenceLength) {
            var next = random.nextInt(totalCells)
            if (seq.isNotEmpty() && next == seq.last()) {
                next = (next + 1 + random.nextInt(totalCells - 1)) % totalCells
            }
            seq.add(next)
        }
        return MemoryPuzzle(id = puzzleId, gridSize = gridSize, sequence = seq)
    }

    fun isStepCorrect(puzzle: MemoryPuzzle, stepIndex: Int, tappedCell: Int): Boolean {
        if (stepIndex !in puzzle.sequence.indices) return false
        return puzzle.sequence[stepIndex] == tappedCell
    }
}

// 6. SPEED TAP (Quick Pacing & Generous Reaction Scoring)
object ReflexRushEngine {
    const val MIN_DELAY_MS = 650L
    const val MAX_DELAY_MS = 1400L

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

// 7. MIX RELAY COORDINATOR
object MixRelayCoordinator {
    val relayRotation: List<GameMode> = listOf(
        GameMode.ODD_ONE_OUT,
        GameMode.QUICK_MATH,
        GameMode.NUMBER_POP,
        GameMode.COLOR_TRAP,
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
