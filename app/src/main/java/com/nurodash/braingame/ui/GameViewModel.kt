package com.nurodash.braingame.ui

import android.app.Application
import android.os.SystemClock
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nurodash.braingame.R
import com.nurodash.braingame.audio.SoundManager
import com.nurodash.braingame.data.ProgressRepository
import com.nurodash.braingame.domain.AccentPalette
import com.nurodash.braingame.domain.AppLanguage
import com.nurodash.braingame.domain.AppThemeMode
import com.nurodash.braingame.domain.AvatarBadge
import com.nurodash.braingame.domain.CatchChickenEngine
import com.nurodash.braingame.domain.ChickenBoard
import com.nurodash.braingame.domain.ChickenCellType
import com.nurodash.braingame.domain.DontPressEngine
import com.nurodash.braingame.domain.DontPressRound
import com.nurodash.braingame.domain.FeedPandaEngine
import com.nurodash.braingame.domain.FeedPandaPuzzle
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.GameSessionSummary
import com.nurodash.braingame.domain.MixRelayCoordinator
import com.nurodash.braingame.domain.MosquitoBoard
import com.nurodash.braingame.domain.MosquitoSlapEngine
import com.nurodash.braingame.domain.PlayerProgress
import com.nurodash.braingame.domain.ProgressionEngine
import com.nurodash.braingame.domain.SillyMathEngine
import com.nurodash.braingame.domain.SillyMathPuzzle
import com.nurodash.braingame.domain.SillySpotterEngine
import com.nurodash.braingame.domain.SillySpotterPuzzle
import com.nurodash.braingame.domain.SlapCellType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.random.Random

enum class AnswerFeedback { NONE, CORRECT, WRONG }
enum class PandaMood { HUNGRY, HAPPY, GROSS }
enum class ComedySfxType { NORMAL, SLAP, BOING }

data class ActiveGameState(
    val rootMode: GameMode = GameMode.MIX_RELAY,
    val currentSubMode: GameMode = GameMode.MOSQUITO_SLAP,
    val isPractice: Boolean = false,
    val isDaily: Boolean = false,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val timeLeftSeconds: Int = ProgressionEngine.STANDARD_DURATION_SECONDS,
    val score: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val currentStreak: Int = 0,
    val maxComboMultiplier: Int = 1,
    val feedback: AnswerFeedback = AnswerFeedback.NONE,
    val reactionEventId: Int = 0,
    @StringRes val reactionQuipRes: Int = 0,
    val reactionPointsDelta: Int = 0,
    val reactionPositive: Boolean = true,
    val relayBannerMode: GameMode? = null,
    // 1. Mosquito Slap
    val mosquitoBoard: MosquitoBoard? = null,
    // 2. Feed Panda
    val pandaPuzzle: FeedPandaPuzzle? = null,
    val pandaMood: PandaMood = PandaMood.HUNGRY,
    // 3. Catch Chicken
    val chickenBoard: ChickenBoard? = null,
    // 4. Don't Press It!
    val dontPressRound: DontPressRound? = null,
    val dontPressProgress: Float = 1f,
    // 5. Silly Spotter
    val spotterPuzzle: SillySpotterPuzzle? = null,
    // 6. Silly Easy Math
    val mathPuzzle: SillyMathPuzzle? = null
) {
    val comboMultiplier: Int get() = ProgressionEngine.comboMultiplier(currentStreak)
}

class NuroDashViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProgressRepository(application.applicationContext)
    private val soundManager = SoundManager(application.applicationContext)

    val progress: StateFlow<PlayerProgress> = repository.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PlayerProgress()
    )

    private val _gameState = MutableStateFlow(ActiveGameState())
    val gameState: StateFlow<ActiveGameState> = _gameState.asStateFlow()

    private val _lastSummary = MutableStateFlow<GameSessionSummary?>(null)
    val lastSummary: StateFlow<GameSessionSummary?> = _lastSummary.asStateFlow()

    private var timerJob: Job? = null
    private var modeLoopJob: Job? = null
    private var feedbackJob: Job? = null
    private var sessionRandom: Random = Random.Default
    private var lastTapElapsedMs: Long = 0L
    private var puzzleCounter: Int = 0

    fun todayIso(): String = LocalDate.now().toString()

    // Settings, Onboarding & Cosmetic Shop actions
    fun completeOnboarding() = viewModelScope.launch { repository.setOnboardingCompleted() }
    fun setTheme(mode: AppThemeMode) = viewModelScope.launch { repository.setThemeMode(mode) }
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { repository.setLanguage(lang) }
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { repository.setSoundEnabled(enabled) }
    fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    fun resetProgress() = viewModelScope.launch { repository.resetGameProgressKeepSettings() }

    fun unlockOrSelectAvatar(badge: AvatarBadge) = viewModelScope.launch {
        val current = progress.value
        val updated = ProgressionEngine.unlockOrSelectAvatar(current, badge)
        if (updated != current) {
            soundManager.playCombo(current.soundEnabled)
            repository.saveProgress(updated)
        }
    }

    fun unlockOrSelectPalette(palette: AccentPalette) = viewModelScope.launch {
        val current = progress.value
        val updated = ProgressionEngine.unlockOrSelectPalette(current, palette)
        if (updated != current) {
            soundManager.playCombo(current.soundEnabled)
            repository.saveProgress(updated)
        }
    }

    fun startSession(mode: GameMode, isPractice: Boolean, isDaily: Boolean) {
        cancelAllJobs()
        puzzleCounter = 0
        val seed = if (isDaily) ProgressionEngine.dailySeedForDate(todayIso()) else System.nanoTime()
        sessionRandom = Random(seed)
        val initialSubMode = if (mode == GameMode.MIX_RELAY) {
            MixRelayCoordinator.activeSubModeForCorrectCount(0)
        } else {
            mode
        }

        _lastSummary.value = null
        _gameState.value = ActiveGameState(
            rootMode = mode,
            currentSubMode = initialSubMode,
            isPractice = isPractice,
            isDaily = isDaily,
            isPaused = false,
            isFinished = false,
            timeLeftSeconds = ProgressionEngine.STANDARD_DURATION_SECONDS
        )

        loadNextPuzzle(initialSubMode, difficultyLevel = 1)
        if (!isPractice) startCountdownTimer()
    }

    fun pauseGame() {
        val st = _gameState.value
        if (st.isFinished || st.isPaused) return
        _gameState.update { it.copy(isPaused = true) }
        timerJob?.cancel()
        modeLoopJob?.cancel()
    }

    fun resumeGame() {
        val st = _gameState.value
        if (st.isFinished || !st.isPaused) return
        _gameState.update { it.copy(isPaused = false) }
        if (!st.isPractice) startCountdownTimer()
        val difficulty = (1 + st.correctCount / 5).coerceAtMost(5)
        when (st.currentSubMode) {
            GameMode.MOSQUITO_SLAP -> scheduleMosquitoBuzz(difficulty)
            GameMode.CATCH_CHICKEN -> scheduleChickenHop(difficulty)
            GameMode.DONT_PRESS -> st.dontPressRound?.let { startDontPressTimer(it) }
            else -> Unit
        }
    }

    fun finishPracticeNow() {
        if (!_gameState.value.isFinished) completeSession()
    }

    fun abortSession() {
        cancelAllJobs()
    }

    private fun startCountdownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val st = _gameState.value
                if (st.isPaused || st.isFinished) break
                val nextSec = st.timeLeftSeconds - 1
                if (nextSec in 1..5) soundManager.playTick(progress.value.soundEnabled)
                if (nextSec <= 0) {
                    _gameState.update { it.copy(timeLeftSeconds = 0) }
                    completeSession()
                    break
                } else {
                    _gameState.update { it.copy(timeLeftSeconds = nextSec) }
                }
            }
        }
    }

    private fun canAcceptTap(minGapMs: Long = 90L): Boolean {
        val now = SystemClock.elapsedRealtime()
        if (now - lastTapElapsedMs < minGapMs) return false
        lastTapElapsedMs = now
        val st = _gameState.value
        return !st.isPaused && !st.isFinished
    }

    // --- 6 HILARIOUS MINI-GAME HANDLERS ---

    fun onTapMosquitoCell(index: Int) {
        if (!canAcceptTap()) return
        val board = _gameState.value.mosquitoBoard ?: return
        when (board.cells.getOrNull(index)) {
            SlapCellType.MOSQUITO -> {
                val quips = listOf(R.string.quip_slap_ok_1, R.string.quip_slap_ok_2, R.string.quip_slap_ok_3)
                handleOutcome(
                    isCorrect = true,
                    basePoints = 60,
                    quipRes = quips[sessionRandom.nextInt(quips.size)],
                    sfx = ComedySfxType.SLAP
                )
            }
            SlapCellType.PET -> {
                handleOutcome(
                    isCorrect = false,
                    basePoints = 0,
                    quipRes = R.string.quip_slap_pet,
                    sfx = ComedySfxType.NORMAL
                )
            }
            else -> Unit // Empty tile tap is harmless!
        }
    }

    fun onTapPandaMeal(index: Int) {
        if (!canAcceptTap()) return
        val puzzle = _gameState.value.pandaPuzzle ?: return
        val chosen = puzzle.options.getOrNull(index) ?: return
        if (chosen.isYummyFood) {
            val quips = listOf(R.string.quip_panda_ok_1, R.string.quip_panda_ok_2, R.string.quip_panda_ok_3)
            _gameState.update { it.copy(pandaMood = PandaMood.HAPPY) }
            handleOutcome(
                isCorrect = true,
                basePoints = 55,
                quipRes = quips[sessionRandom.nextInt(quips.size)],
                sfx = ComedySfxType.NORMAL
            )
        } else {
            val ewQuips = listOf(R.string.quip_panda_ew_1, R.string.quip_panda_ew_2)
            _gameState.update { it.copy(pandaMood = PandaMood.GROSS) }
            handleOutcome(
                isCorrect = false,
                basePoints = 0,
                quipRes = ewQuips[sessionRandom.nextInt(ewQuips.size)],
                sfx = ComedySfxType.NORMAL
            )
        }
    }

    fun onTapChickenCell(index: Int) {
        if (!canAcceptTap()) return
        val board = _gameState.value.chickenBoard ?: return
        when (board.cells.getOrNull(index)) {
            ChickenCellType.CHICKEN -> {
                val quips = listOf(R.string.quip_chicken_ok_1, R.string.quip_chicken_ok_2, R.string.quip_chicken_ok_3)
                handleOutcome(
                    isCorrect = true,
                    basePoints = 65,
                    quipRes = quips[sessionRandom.nextInt(quips.size)],
                    sfx = ComedySfxType.BOING
                )
            }
            ChickenCellType.CACTUS -> {
                handleOutcome(
                    isCorrect = false,
                    basePoints = 0,
                    quipRes = R.string.quip_chicken_cactus,
                    sfx = ComedySfxType.NORMAL
                )
            }
            else -> Unit
        }
    }

    fun onPressComedyButton() {
        if (!canAcceptTap()) return
        val round = _gameState.value.dontPressRound ?: return
        modeLoopJob?.cancel()
        if (round.shouldPress) {
            handleOutcome(
                isCorrect = true,
                basePoints = 65,
                quipRes = R.string.quip_btn_tap_ok,
                sfx = ComedySfxType.BOING
            )
        } else {
            handleOutcome(
                isCorrect = false,
                basePoints = 0,
                quipRes = R.string.quip_btn_fail_press,
                sfx = ComedySfxType.NORMAL
            )
        }
    }

    fun onTapSpotterCell(index: Int) {
        if (!canAcceptTap()) return
        val puzzle = _gameState.value.spotterPuzzle ?: return
        if (index == puzzle.oddIndex) {
            val quips = listOf(R.string.quip_spot_ok_1, R.string.quip_spot_ok_2)
            handleOutcome(
                isCorrect = true,
                basePoints = 55,
                quipRes = quips[sessionRandom.nextInt(quips.size)],
                sfx = ComedySfxType.NORMAL
            )
        } else {
            handleOutcome(
                isCorrect = false,
                basePoints = 0,
                quipRes = R.string.quip_spot_wrong,
                sfx = ComedySfxType.NORMAL
            )
        }
    }

    fun onTapMathAnswer(selected: Int) {
        if (!canAcceptTap()) return
        val puzzle = _gameState.value.mathPuzzle ?: return
        if (selected == puzzle.correctAnswer) {
            val quips = listOf(R.string.quip_math_ok_1, R.string.quip_math_ok_2)
            handleOutcome(
                isCorrect = true,
                basePoints = 55,
                quipRes = quips[sessionRandom.nextInt(quips.size)],
                sfx = ComedySfxType.NORMAL
            )
        } else {
            val quips = listOf(R.string.quip_math_wrong_1, R.string.quip_math_wrong_2)
            handleOutcome(
                isCorrect = false,
                basePoints = 0,
                quipRes = quips[sessionRandom.nextInt(quips.size)],
                sfx = ComedySfxType.NORMAL
            )
        }
    }

    private fun handleOutcome(
        isCorrect: Boolean,
        basePoints: Int,
        @StringRes quipRes: Int,
        sfx: ComedySfxType
    ) {
        val st = _gameState.value
        val soundOn = progress.value.soundEnabled

        if (isCorrect) {
            val prevMult = ProgressionEngine.comboMultiplier(st.currentStreak)
            val newStreak = st.currentStreak + 1
            val newMult = ProgressionEngine.comboMultiplier(newStreak)
            val gained = ProgressionEngine.calculatePoints(basePoints, st.currentStreak)
            val newCorrect = st.correctCount + 1

            if (newMult > prevMult) {
                soundManager.playCombo(soundOn)
            } else {
                when (sfx) {
                    ComedySfxType.SLAP -> soundManager.playSlap(soundOn)
                    ComedySfxType.BOING -> soundManager.playBoing(soundOn)
                    ComedySfxType.NORMAL -> soundManager.playCorrect(soundOn)
                }
            }

            val nextSubMode = if (st.rootMode == GameMode.MIX_RELAY) {
                MixRelayCoordinator.activeSubModeForCorrectCount(newCorrect)
            } else {
                st.currentSubMode
            }
            val switched = st.rootMode == GameMode.MIX_RELAY && nextSubMode != st.currentSubMode

            _gameState.update {
                it.copy(
                    score = it.score + gained,
                    correctCount = newCorrect,
                    currentStreak = newStreak,
                    maxComboMultiplier = maxOf(it.maxComboMultiplier, newMult),
                    currentSubMode = nextSubMode,
                    feedback = AnswerFeedback.CORRECT,
                    reactionEventId = it.reactionEventId + 1,
                    reactionQuipRes = quipRes,
                    reactionPointsDelta = gained,
                    reactionPositive = true,
                    relayBannerMode = if (switched) nextSubMode else null
                )
            }
            scheduleFeedbackReset()
            val difficulty = (1 + newCorrect / 5).coerceAtMost(5)
            loadNextPuzzle(nextSubMode, difficultyLevel = difficulty)
        } else {
            soundManager.playWrong(soundOn)
            _gameState.update {
                it.copy(
                    wrongCount = it.wrongCount + 1,
                    currentStreak = 0,
                    feedback = AnswerFeedback.WRONG,
                    reactionEventId = it.reactionEventId + 1,
                    reactionQuipRes = quipRes,
                    reactionPointsDelta = 0,
                    reactionPositive = false
                )
            }
            scheduleFeedbackReset()
            val difficulty = (1 + st.correctCount / 5).coerceAtMost(5)
            loadNextPuzzle(st.currentSubMode, difficultyLevel = difficulty)
        }
    }

    private fun loadNextPuzzle(subMode: GameMode, difficultyLevel: Int) {
        modeLoopJob?.cancel()
        puzzleCounter++
        val pid = puzzleCounter

        when (subMode) {
            GameMode.MOSQUITO_SLAP -> {
                val board = MosquitoSlapEngine.generate(difficultyLevel, pid, sessionRandom)
                _gameState.update { it.copy(mosquitoBoard = board) }
                scheduleMosquitoBuzz(difficultyLevel)
            }
            GameMode.FEED_PANDA -> {
                val puzzle = FeedPandaEngine.generate(pid, sessionRandom)
                _gameState.update { it.copy(pandaPuzzle = puzzle) }
            }
            GameMode.CATCH_CHICKEN -> {
                val prev = _gameState.value.chickenBoard?.chickenIndex ?: -1
                val board = CatchChickenEngine.generate(difficultyLevel, pid, prev, sessionRandom)
                _gameState.update { it.copy(chickenBoard = board) }
                scheduleChickenHop(difficultyLevel)
            }
            GameMode.DONT_PRESS -> {
                val round = DontPressEngine.generate(difficultyLevel, pid, sessionRandom)
                _gameState.update { it.copy(dontPressRound = round, dontPressProgress = 1f) }
                startDontPressTimer(round)
            }
            GameMode.SILLY_SPOTTER -> {
                val puzzle = SillySpotterEngine.generate(pid, sessionRandom)
                _gameState.update { it.copy(spotterPuzzle = puzzle) }
            }
            GameMode.SILLY_MATH -> {
                val puzzle = SillyMathEngine.generate(difficultyLevel, pid, sessionRandom)
                _gameState.update { it.copy(mathPuzzle = puzzle) }
            }
            GameMode.MIX_RELAY -> loadNextPuzzle(GameMode.MOSQUITO_SLAP, difficultyLevel)
        }
    }

    private fun scheduleMosquitoBuzz(difficultyLevel: Int) {
        modeLoopJob?.cancel()
        modeLoopJob = viewModelScope.launch {
            delay(MosquitoSlapEngine.autoMoveDelayMs(difficultyLevel))
            val st = _gameState.value
            if (!st.isPaused && !st.isFinished && st.currentSubMode == GameMode.MOSQUITO_SLAP) {
                puzzleCounter++
                val fresh = MosquitoSlapEngine.generate(difficultyLevel, puzzleCounter, sessionRandom)
                _gameState.update { it.copy(mosquitoBoard = fresh) }
                scheduleMosquitoBuzz(difficultyLevel)
            }
        }
    }

    private fun scheduleChickenHop(difficultyLevel: Int) {
        modeLoopJob?.cancel()
        modeLoopJob = viewModelScope.launch {
            delay(CatchChickenEngine.hopDelayMs(difficultyLevel))
            val st = _gameState.value
            if (!st.isPaused && !st.isFinished && st.currentSubMode == GameMode.CATCH_CHICKEN) {
                puzzleCounter++
                val prev = st.chickenBoard?.chickenIndex ?: -1
                val fresh = CatchChickenEngine.generate(difficultyLevel, puzzleCounter, prev, sessionRandom)
                _gameState.update { it.copy(chickenBoard = fresh) }
                scheduleChickenHop(difficultyLevel)
            }
        }
    }

    private fun startDontPressTimer(round: DontPressRound) {
        modeLoopJob?.cancel()
        modeLoopJob = viewModelScope.launch {
            val stepMs = 40L
            val totalSteps = (round.durationMs / stepMs).toInt().coerceAtLeast(1)
            for (step in 1..totalSteps) {
                delay(stepMs)
                val st = _gameState.value
                if (st.isPaused || st.isFinished || st.dontPressRound?.id != round.id) return@launch
                val rem = 1f - (step.toFloat() / totalSteps.toFloat())
                _gameState.update { it.copy(dontPressProgress = rem.coerceIn(0f, 1f)) }
            }
            val st = _gameState.value
            if (!st.isPaused && !st.isFinished && st.dontPressRound?.id == round.id) {
                if (!round.shouldPress) {
                    // Player successfully resisted pressing the forbidden button!
                    handleOutcome(
                        isCorrect = true,
                        basePoints = 75,
                        quipRes = R.string.quip_btn_resist_ok,
                        sfx = ComedySfxType.NORMAL
                    )
                } else {
                    // Player missed tapping when told to tap!
                    handleOutcome(
                        isCorrect = false,
                        basePoints = 0,
                        quipRes = R.string.quip_btn_fail_miss,
                        sfx = ComedySfxType.NORMAL
                    )
                }
            }
        }
    }

    private fun scheduleFeedbackReset() {
        feedbackJob?.cancel()
        feedbackJob = viewModelScope.launch {
            delay(460L)
            _gameState.update { it.copy(feedback = AnswerFeedback.NONE, pandaMood = PandaMood.HUNGRY) }
            delay(850L)
            _gameState.update { it.copy(relayBannerMode = null) }
        }
    }

    private fun completeSession() {
        cancelAllJobs()
        val st = _gameState.value
        soundManager.playFinish(progress.value.soundEnabled)
        val (updatedProgress, summary) = ProgressionEngine.applySessionResult(
            current = progress.value,
            mode = st.rootMode,
            isPractice = st.isPractice,
            isDaily = st.isDaily,
            todayIso = todayIso(),
            score = st.score,
            correctCount = st.correctCount,
            wrongCount = st.wrongCount,
            maxComboMultiplier = st.maxComboMultiplier
        )
        _lastSummary.value = summary
        _gameState.update { it.copy(isFinished = true) }
        viewModelScope.launch { repository.saveProgress(updatedProgress) }
    }

    private fun cancelAllJobs() {
        timerJob?.cancel()
        modeLoopJob?.cancel()
        feedbackJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelAllJobs()
        soundManager.release()
    }
}
