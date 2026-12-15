package com.nurodash.braingame.domain

import kotlin.random.Random

// 1. MOSQUITO SLAP! (3x3 Grid: 1 Mosquito + 1-2 Sleeping Pet Decoys)
enum class SlapCellType { EMPTY, MOSQUITO, PET }

data class MosquitoBoard(
    val id: Int,
    val cells: List<SlapCellType>,
    val cellEmojis: List<String>,
    val mosquitoIndex: Int
)

object MosquitoSlapEngine {
    private val cutePets = listOf("🐱", "🐶", "🐰", "🐹")

    fun generate(difficultyLevel: Int, boardId: Int = 0, random: Random = Random.Default): MosquitoBoard {
        val types = MutableList(9) { SlapCellType.EMPTY }
        val emojis = MutableList(9) { "" }
        val positions = (0 until 9).shuffled(random)

        val mosquitoIdx = positions[0]
        types[mosquitoIdx] = SlapCellType.MOSQUITO
        emojis[mosquitoIdx] = "🦟"

        val petCount = if (difficultyLevel >= 3) 2 else 1
        for (i in 1..petCount) {
            val idx = positions[i]
            types[idx] = SlapCellType.PET
            emojis[idx] = cutePets[random.nextInt(cutePets.size)]
        }

        return MosquitoBoard(
            id = boardId,
            cells = types,
            cellEmojis = emojis,
            mosquitoIndex = mosquitoIdx
        )
    }

    fun autoMoveDelayMs(difficultyLevel: Int): Long = (1950L - difficultyLevel * 120L).coerceAtLeast(1300L)
}

// 2. FEED THE PANDA! (1 Yummy Food vs 3 Silly Inedible Objects)
data class PandaMealOption(
    val emoji: String,
    val isYummyFood: Boolean
)

data class FeedPandaPuzzle(
    val id: Int,
    val options: List<PandaMealOption>,
    val foodIndex: Int
)

object FeedPandaEngine {
    private val yummyFoods = listOf("🍕", "🍔", "🍩", "🍉", "🍰", "🍜", "🍟", "🍓", "🌮", "🍪", "🥭", "🍦")
    private val sillyObjects = listOf("👟", "🧦", "🌵", "🧻", "🧱", "🔧", "🪨", "🦴", "🧯", "🧲", "🪣", "🥾")

    fun generate(puzzleId: Int = 0, random: Random = Random.Default): FeedPandaPuzzle {
        val food = yummyFoods[random.nextInt(yummyFoods.size)]
        val badOnes = sillyObjects.shuffled(random).take(3)
        val list = (listOf(PandaMealOption(food, true)) + badOnes.map { PandaMealOption(it, false) })
            .shuffled(random)
        val foodIdx = list.indexOfFirst { it.isYummyFood }
        return FeedPandaPuzzle(id = puzzleId, options = list, foodIndex = foodIdx)
    }
}

// 3. CATCH THE CHICKEN! (3x3 Grid: 1 Runaway Chicken + 1-2 Prickly Cacti)
enum class ChickenCellType { EMPTY, CHICKEN, CACTUS }

data class ChickenBoard(
    val id: Int,
    val cells: List<ChickenCellType>,
    val chickenIndex: Int
)

object CatchChickenEngine {
    fun generate(difficultyLevel: Int, boardId: Int = 0, previousIndex: Int = -1, random: Random = Random.Default): ChickenBoard {
        val types = MutableList(9) { ChickenCellType.EMPTY }
        val candidates = (0 until 9).filter { it != previousIndex }.shuffled(random)
        val chickenIdx = candidates.first()
        types[chickenIdx] = ChickenCellType.CHICKEN

        val cactusCount = if (difficultyLevel >= 2) 2 else 1
        val remaining = (0 until 9).filter { it != chickenIdx }.shuffled(random).take(cactusCount)
        for (cIdx in remaining) {
            types[cIdx] = ChickenCellType.CACTUS
        }

        return ChickenBoard(id = boardId, cells = types, chickenIndex = chickenIdx)
    }

    fun hopDelayMs(difficultyLevel: Int): Long = (1700L - difficultyLevel * 110L).coerceAtLeast(1150L)
}

// 4. DON'T PRESS IT! (Giant Hilarious Comedy Button Challenge)
data class DontPressRound(
    val id: Int,
    val shouldPress: Boolean,
    val durationMs: Long
)

object DontPressEngine {
    fun generate(difficultyLevel: Int, roundId: Int = 0, random: Random = Random.Default): DontPressRound {
        val shouldPress = random.nextFloat() < 0.55f
        val duration = if (shouldPress) {
            (2150L - difficultyLevel * 90L).coerceAtLeast(1650L)
        } else {
            (1550L - difficultyLevel * 50L).coerceAtLeast(1250L)
        }
        return DontPressRound(id = roundId, shouldPress = shouldPress, durationMs = duration)
    }
}

// 5. SILLY SPOTTER (3x3 Hilarious Emoji Odd-One-Out — Guaranteed Exactly 1 Unique Emoji)
data class SillySpotterPuzzle(
    val id: Int,
    val gridSize: Int,
    val items: List<String>,
    val oddIndex: Int
)

object SillySpotterEngine {
    private val comedyPairs = listOf(
        "🤡" to "🧻",
        "👻" to "🕶️",
        "🐸" to "👑",
        "🐒" to "🍌",
        "🦖" to "🐣",
        "👽" to "🍕",
        "🤖" to "🦆",
        "😎" to "🤓",
        "🐧" to "🔥",
        "🐮" to "🦄",
        "😴" to "🥳",
        "🎃" to "🍉",
        "🐙" to "🍩",
        "🐔" to "🥚"
    )

    fun generate(puzzleId: Int = 0, random: Random = Random.Default): SillySpotterPuzzle {
        val pair = comedyPairs[random.nextInt(comedyPairs.size)]
        val swap = random.nextBoolean()
        val common = if (swap) pair.first else pair.second
        val odd = if (swap) pair.second else pair.first
        val oddIndex = random.nextInt(9)
        val items = List(9) { idx -> if (idx == oddIndex) odd else common }
        return SillySpotterPuzzle(id = puzzleId, gridSize = 3, items = items, oddIndex = oddIndex)
    }
}

// 6. SILLY EASY MATH (Ridiculously Easy Sums for Laughs!)
data class SillyMathPuzzle(
    val id: Int,
    val expression: String,
    val correctAnswer: Int,
    val options: List<Int>
)

object SillyMathEngine {
    fun generate(difficultyLevel: Int, puzzleId: Int = 0, random: Random = Random.Default): SillyMathPuzzle {
        val tier = difficultyLevel.coerceIn(1, 5)
        val isSub = tier >= 2 && random.nextBoolean()
        val expression: String
        val answer: Int

        if (!isSub) {
            val maxV = 6 + tier * 2
            val a = random.nextInt(1, maxV)
            val b = random.nextInt(1, maxV)
            expression = "$a + $b = ?"
            answer = a + b
        } else {
            val a = random.nextInt(5, 10 + tier * 2)
            val b = random.nextInt(1, minOf(a, 8))
            expression = "$a − $b = ?"
            answer = a - b
        }

        val options = linkedSetOf(answer)
        val deltas = listOf(-2, -1, 1, 2, 3, -3, 4, 5).shuffled(random)
        for (d in deltas) {
            if (options.size >= 4) break
            val c = answer + d
            if (c >= 0 && c != answer) options.add(c)
        }
        var extra = 1
        while (options.size < 4) {
            options.add(answer + extra)
            extra++
        }

        return SillyMathPuzzle(
            id = puzzleId,
            expression = expression,
            correctAnswer = answer,
            options = options.toList().shuffled(random)
        )
    }
}

// 7. COMEDY MIX RELAY COORDINATOR
object MixRelayCoordinator {
    val relayRotation: List<GameMode> = listOf(
        GameMode.MOSQUITO_SLAP,
        GameMode.FEED_PANDA,
        GameMode.CATCH_CHICKEN,
        GameMode.DONT_PRESS,
        GameMode.SILLY_SPOTTER,
        GameMode.SILLY_MATH
    )

    const val ANSWERS_PER_SEGMENT = 3

    fun activeSubModeForCorrectCount(correctCount: Int, seedOffset: Int = 0): GameMode {
        val segment = (correctCount.coerceAtLeast(0)) / ANSWERS_PER_SEGMENT
        val index = (segment + seedOffset.coerceAtLeast(0)) % relayRotation.size
        return relayRotation[index]
    }
}
