package com.nurodash.braingame.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nurodash.braingame.audio.SoundManager
import com.nurodash.braingame.data.ProgressRepository
import com.nurodash.braingame.domain.AppLanguage
import com.nurodash.braingame.domain.AppThemeMode
import com.nurodash.braingame.domain.ColorChoice
import com.nurodash.braingame.domain.ColorTrapEngine
import com.nurodash.braingame.domain.ColorTrapPuzzle
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.GameSessionSummary
import com.nurodash.braingame.domain.MathPuzzle
import com.nurodash.braingame.domain.MemoryFlashEngine
import com.nurodash.braingame.domain.MemoryPuzzle
import com.nurodash.braingame.domain.MixRelayCoordinator
import com.nurodash.braingame.domain.OddOneOutEngine
import com.nurodash.braingame.domain.OddOneOutPuzzle
import com.nurodash.braingame.domain.PatternMasterEngine
import com.nurodash.braingame.domain.PatternPuzzle
import com.nurodash.braingame.domain.PlayerProgress
import com.nurodash.braingame.domain.ProgressionEngine
import com.nurodash.braingame.domain.QuickMathEngine
import com.nurodash.braingame.domain.ReflexRushEngine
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

enum class ReflexPhase {
    WAITING,
    READY,
    TOO_EARLY
}

enum class AnswerFeedback {
    NONE,
    CORRECT,
    WRONG
}

data class ActiveGameState(
    val rootMode: GameMode = GameMode.MIX_RELAY,
    val currentSubMode: GameMode = GameMode.QUICK_MATH,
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
    val relayBannerMode: GameMode? = null,
    // Puzzles
    val mathPuzzle: MathPuzzle? = null,
    val colorTrapPuzzle: ColorTrapPuzzle? = null,
    val oddOneOutPuzzle: OddOneOutPuzzle? = null,
    val patternPuzzle: PatternPuzzle? = null,
    // Memory Flash state
    val memoryPuzzle: MemoryPuzzle? = null,
    val memoryHighlightedCell: Int? = null,
    val memoryIsShowing: Boolean = false,
    val memoryInputStep: Int = 0,
    val memoryRound: Int = 1,
    // Reflex Rush state
    val reflexPhase: ReflexPhase = ReflexPhase.WAITING,
    val reflexReadyTimestampMs: Long = 0L,
    val reflexLastReactionMs: Long? = null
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
    private var modeEffectJob: Job? = null
    private var feedbackJob: Job? = null
    private var sessionRandom: Random = Random.Default
    private var lastTapElapsedMs: Long = 0L

    fun todayIso(): String = LocalDate.now().toString()

    // Settings & Onboarding actions
    fun completeOnboarding() = viewModelScope.launch { repository.setOnboardingCompleted() }
    fun setTheme(mode: AppThemeMode) = viewModelScope.launch { repository.setThemeMode(mode) }
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { repository.setLanguage(lang) }
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { repository.setSoundEnabled(enabled) }
    fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    fun resetProgress() = viewModelScope.launch { repository.resetGameProgressKeepSettings() }

    fun startSession(mode: GameMode, isPractice: Boolean, isDaily: Boolean) {
        cancelAllJobs()
        val seed = if (isDaily) {
            ProgressionEngine.dailySeedForDate(todayIso())
        } else {
            System.nanoTime()
        }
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

        loadNextPuzzle(initialSubMode, difficultyLevel = 1, memoryRound = 1)
        if (!isPractice) {
            startCountdownTimer()
        }
    }

    fun pauseGame() {
        val st = _gameState.value
        if (st.isFinished || st.isPaused) return
        _gameState.update { it.copy(isPaused = true) }
        timerJob?.cancel()
        modeEffectJob?.cancel()
    }

    fun resumeGame() {
        val st = _gameState.value
        if (st.isFinished || !st.isPaused) return
        _gameState.update { it.copy(isPaused = false) }
        if (!st.isPractice) {
            startCountdownTimer()
        }
        when (st.currentSubMode) {
            GameMode.MEMORY_FLASH -> st.memoryPuzzle?.let { playMemorySequence(it) }
            GameMode.REFLEX_RUSH -> scheduleReflexTrigger()
            else -> Unit
        }
    }

    fun finishPracticeNow() {
        val st = _gameState.value
        if (!st.isFinished) {
            completeSession()
        }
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
                if (nextSec in 1..5) {
                    soundManager.playTick(progress.value.soundEnabled)
                }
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

    private fun canAcceptTap(): Boolean {
        val now = SystemClock.elapsedRealtime()
        if (now - lastTapElapsedMs < 110L) return false
        lastTapElapsedMs = now
        val st = _gameState.value
        return !st.isPaused && !st.isFinished
    }

    // --- ANSWER HANDLERS ---

    fun submitMathAnswer(selected: Int) {
        if (!canAcceptTap()) return
        val puzzle = _gameState.value.mathPuzzle ?: return
        handleAnswerOutcome(selected == puzzle.correctAnswer, basePoints = 50)
    }

    fun submitColorTrapAnswer(selected: ColorChoice) {
        if (!canAcceptTap()) return
        val puzzle = _gameState.value.colorTrapPuzzle ?: return
        handleAnswerOutcome(selected == puzzle.correctAnswer, basePoints = 55)
    }

    fun submitOddOneOutTap(index: Int) {
        if (!canAcceptTap()) return
        val puzzle = _gameState.value.oddOneOutPuzzle ?: return
        handleAnswerOutcome(index == puzzle.oddIndex, basePoints = 60)
    }

    fun submitPatternAnswer(selected: String) {
        if (!canAcceptTap()) return
        val puzzle = _gameState.value.patternPuzzle ?: return
        handleAnswerOutcome(selected == puzzle.correctAnswer, basePoints = 65)
    }

    fun submitMemoryCellTap(cellIndex: Int) {
        val st = _gameState.value
        if (st.isPaused || st.isFinished || st.memoryIsShowing) return
        val puzzle = st.memoryPuzzle ?: return
        val isStepRight = MemoryFlashEngine.isStepCorrect(puzzle, st.memoryInputStep, cellIndex)
        if (!isStepRight) {
            handleAnswerOutcome(isCorrect = false, basePoints = 75)
            return
        }
        val nextStep = st.memoryInputStep + 1
        if (nextStep >= puzzle.sequence.size) {
            // Whole sequence reproduced!
            _gameState.update { it.copy(memoryRound = it.memoryRound + 1) }
            handleAnswerOutcome(isCorrect = true, basePoints = 85)
        } else {
            soundManager.playTick(progress.value.soundEnabled)
            _gameState.update { it.copy(memoryInputStep = nextStep) }
        }
    }

    fun submitReflexTap() {
        val st = _gameState.value
        if (st.isPaused || st.isFinished) return
        when (st.reflexPhase) {
            ReflexPhase.WAITING -> {
                // Premature tap penalty
                modeEffectJob?.cancel()
                soundManager.playWrong(progress.value.soundEnabled)
                _gameState.update {
                    it.copy(
                        wrongCount = it.wrongCount + 1,
                        currentStreak = 0,
                        reflexPhase = ReflexPhase.TOO_EARLY,
                        feedback = AnswerFeedback.WRONG
                    )
                }
                scheduleFeedbackReset()
                modeEffectJob = viewModelScope.launch {
                    delay(750L)
                    if (!_gameState.value.isPaused && !_gameState.value.isFinished) {
                        scheduleReflexTrigger()
                    }
                }
            }
            ReflexPhase.READY -> {
                val reactionMs = (SystemClock.elapsedRealtime() - st.reflexReadyTimestampMs).coerceAtLeast(1L)
                val basePts = ReflexRushEngine.scoreForReactionMs(reactionMs)
                _gameState.update { it.copy(reflexLastReactionMs = reactionMs) }
                handleAnswerOutcome(isCorrect = true, basePoints = basePts)
            }
            ReflexPhase.TOO_EARLY -> Unit
        }
    }

    private fun handleAnswerOutcome(isCorrect: Boolean, basePoints: Int) {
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
                soundManager.playCorrect(soundOn)
            }

            val nextSubMode = if (st.rootMode == GameMode.MIX_RELAY) {
                MixRelayCoordinator.activeSubModeForCorrectCount(newCorrect)
            } else {
                st.currentSubMode
            }
            val switchedMode = st.rootMode == GameMode.MIX_RELAY && nextSubMode != st.currentSubMode

            _gameState.update {
                it.copy(
                    score = it.score + gained,
                    correctCount = newCorrect,
                    currentStreak = newStreak,
                    maxComboMultiplier = maxOf(it.maxComboMultiplier, newMult),
                    currentSubMode = nextSubMode,
                    feedback = AnswerFeedback.CORRECT,
                    relayBannerMode = if (switchedMode) nextSubMode else null
                )
            }
            scheduleFeedbackReset()
            val difficulty = (1 + newCorrect / 4).coerceAtMost(5)
            loadNextPuzzle(nextSubMode, difficultyLevel = difficulty, memoryRound = _gameState.value.memoryRound)
        } else {
            soundManager.playWrong(soundOn)
            _gameState.update {
                it.copy(
                    wrongCount = it.wrongCount + 1,
                    currentStreak = 0,
                    feedback = AnswerFeedback.WRONG
                )
            }
            scheduleFeedbackReset()
            val difficulty = (1 + st.correctCount / 4).coerceAtMost(5)
            loadNextPuzzle(st.currentSubMode, difficultyLevel = difficulty, memoryRound = st.memoryRound)
        }
    }

    private fun loadNextPuzzle(subMode: GameMode, difficultyLevel: Int, memoryRound: Int) {
        modeEffectJob?.cancel()
        when (subMode) {
            GameMode.QUICK_MATH -> {
                val p = QuickMathEngine.generate(difficultyLevel, sessionRandom)
                _gameState.update { it.copy(mathPuzzle = p) }
            }
            GameMode.COLOR_TRAP -> {
                val p = ColorTrapEngine.generate(sessionRandom)
                _gameState.update { it.copy(colorTrapPuzzle = p) }
            }
            GameMode.ODD_ONE_OUT -> {
                val p = OddOneOutEngine.generate(difficultyLevel, sessionRandom)
                _gameState.update { it.copy(oddOneOutPuzzle = p) }
            }
            GameMode.PATTERN_MASTER -> {
                val p = PatternMasterEngine.generate(difficultyLevel, sessionRandom)
                _gameState.update { it.copy(patternPuzzle = p) }
            }
            GameMode.MEMORY_FLASH -> {
                val p = MemoryFlashEngine.generate(memoryRound, sessionRandom)
                _gameState.update {
                    it.copy(
                        memoryPuzzle = p,
                        memoryInputStep = 0,
                        memoryIsShowing = true,
                        memoryHighlightedCell = null
                    )
                }
                playMemorySequence(p)
            }
            GameMode.REFLEX_RUSH -> {
                scheduleReflexTrigger()
            }
            GameMode.MIX_RELAY -> {
                loadNextPuzzle(GameMode.QUICK_MATH, difficultyLevel, memoryRound)
            }
        }
    }

    private fun playMemorySequence(puzzle: MemoryPuzzle) {
        modeEffectJob?.cancel()
        modeEffectJob = viewModelScope.launch {
            _gameState.update { it.copy(memoryIsShowing = true, memoryHighlightedCell = null, memoryInputStep = 0) }
            delay(350L)
            for (cell in puzzle.sequence) {
                if (_gameState.value.isPaused || _gameState.value.isFinished) return@launch
                _gameState.update { it.copy(memoryHighlightedCell = cell) }
                delay(420L)
                _gameState.update { it.copy(memoryHighlightedCell = null) }
                delay(160L)
            }
            _gameState.update { it.copy(memoryIsShowing = false, memoryHighlightedCell = null) }
        }
    }

    private fun scheduleReflexTrigger() {
        modeEffectJob?.cancel()
        _gameState.update { it.copy(reflexPhase = ReflexPhase.WAITING) }
        val waitMs = ReflexRushEngine.nextDelayMs(sessionRandom)
        modeEffectJob = viewModelScope.launch {
            delay(waitMs)
            if (!_gameState.value.isPaused && !_gameState.value.isFinished) {
                _gameState.update {
                    it.copy(
                        reflexPhase = ReflexPhase.READY,
                        reflexReadyTimestampMs = SystemClock.elapsedRealtime()
                    )
                }
            }
        }
    }

    private fun scheduleFeedbackReset() {
        feedbackJob?.cancel()
        feedbackJob = viewModelScope.launch {
            delay(450L)
            _gameState.update { it.copy(feedback = AnswerFeedback.NONE) }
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
        viewModelScope.launch {
            repository.saveProgress(updatedProgress)
        }
    }

    private fun cancelAllJobs() {
        timerJob?.cancel()
        modeEffectJob?.cancel()
        feedbackJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelAllJobs()
        soundManager.release()
    }
}
