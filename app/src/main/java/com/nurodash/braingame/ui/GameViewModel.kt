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
import com.nurodash.braingame.domain.FunnyPuzzleValidator
import com.nurodash.braingame.domain.FunnyRide
import com.nurodash.braingame.domain.GameLevelSpec
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.GameSessionSummary
import com.nurodash.braingame.domain.LevelCatalog
import com.nurodash.braingame.domain.LungiStyle
import com.nurodash.braingame.domain.PlayerProgress
import com.nurodash.braingame.domain.ProgressionEngine
import com.nurodash.braingame.domain.TrackEntity
import com.nurodash.braingame.domain.TrackItemType
import com.nurodash.braingame.domain.TrackWaveEngine
import com.nurodash.braingame.ui.components.VfxParticle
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
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class AnswerFeedback { NONE, CORRECT, WRONG }

data class ActiveGameState(
    val mode: GameMode = GameMode.LUNGI_RUN,
    val levelSpec: GameLevelSpec = LevelCatalog.runLevels.first(),
    val isPractice: Boolean = false,
    val isDaily: Boolean = false,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val levelCleared: Boolean = false,
    val score: Int = 0,
    val distanceMeters: Float = 0f,
    val hitsTaken: Int = 0,
    val maxHitsAllowed: Int = 3,
    val currentStreak: Int = 0,
    val maxComboMultiplier: Int = 1,
    val feedback: AnswerFeedback = AnswerFeedback.NONE,
    val reactionEventId: Int = 0,
    @StringRes val reactionQuipRes: Int = 0,
    val reactionPointsDelta: Int = 0,
    val reactionPositive: Boolean = true,
    // Action Runner / Racer physics
    val playerLane: Int = 1,
    val roadScrollOffset: Float = 0f,
    val runAnimPhase: Float = 0f,
    val jumpProgress: Float = 0f,
    val guardDistanceFactor: Float = 0f,
    val turboTicksLeft: Int = 0,
    val shakeTicksLeft: Int = 0,
    val hornWaveTicksLeft: Int = 0,
    val entities: List<TrackEntity> = emptyList(),
    val particles: List<VfxParticle> = emptyList(),
    // Interactive Visual Funny Puzzle state
    val puzzleHintVisible: Boolean = false,
    val puzzleSolved: Boolean = false,
    val puzzleDragX: Float = 0f,
    val puzzleDragY: Float = 0f,
    val puzzleActionDone: Boolean = false
) {
    val comboMultiplier: Int get() = ProgressionEngine.comboMultiplier(currentStreak)
    val isTurboActive: Boolean get() = turboTicksLeft > 0
    val isJumping: Boolean get() = jumpProgress > 0.01f
    val livesRemaining: Int get() = (maxHitsAllowed - hitsTaken).coerceAtLeast(0)
    val distanceInt: Int get() = distanceMeters.toInt()
    val goalProgress: Float
        get() = (distanceMeters / levelSpec.targetDistanceMeters.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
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

    private var physicsJob: Job? = null
    private var feedbackJob: Job? = null
    private var sessionRandom: Random = Random.Default
    private var lastActionMs: Long = 0L
    private var entityCounter: Int = 0
    private var waveCounter: Int = 0
    private var tickCounter: Int = 0

    fun todayIso(): String = LocalDate.now().toString()

    fun completeOnboarding() = viewModelScope.launch { repository.setOnboardingCompleted() }
    fun setTheme(mode: AppThemeMode) = viewModelScope.launch { repository.setThemeMode(mode) }
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { repository.setLanguage(lang) }
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { repository.setSoundEnabled(enabled) }
    fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    fun resetProgress() = viewModelScope.launch { repository.resetGameProgressKeepSettings() }

    fun unlockOrSelectLungi(style: LungiStyle) = viewModelScope.launch {
        val current = progress.value
        val updated = ProgressionEngine.unlockOrSelectLungi(current, style)
        if (updated != current) {
            soundManager.playJump(current.soundEnabled)
            repository.saveProgress(updated)
        }
    }

    fun unlockOrSelectRide(ride: FunnyRide) = viewModelScope.launch {
        val current = progress.value
        val updated = ProgressionEngine.unlockOrSelectRide(current, ride)
        if (updated != current) {
            soundManager.playHorn(current.soundEnabled)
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

    fun startLevel(mode: GameMode, levelNumber: Int, isPractice: Boolean, isDaily: Boolean) {
        cancelAllJobs()
        entityCounter = 0
        waveCounter = 0
        tickCounter = 0

        val spec = LevelCatalog.getLevel(mode, levelNumber)
        val seed = if (isDaily) ProgressionEngine.dailySeedForDate(todayIso()) else System.nanoTime()
        sessionRandom = Random(seed)

        _lastSummary.value = null
        _gameState.value = ActiveGameState(
            mode = mode,
            levelSpec = spec,
            isPractice = isPractice,
            isDaily = isDaily,
            isPaused = false,
            isFinished = false,
            levelCleared = false,
            playerLane = 1,
            guardDistanceFactor = if (mode == GameMode.LUNGI_RUN) 0.55f else 0f
        )

        if (mode == GameMode.FUNNY_PUZZLE) {
            soundManager.playTick(progress.value.soundEnabled)
        } else {
            if (mode == GameMode.LUNGI_RUN) soundManager.playWhistle(progress.value.soundEnabled)
            else soundManager.playHorn(progress.value.soundEnabled)
            spawnNextWave()
            startPhysicsLoop()
        }
    }

    fun pauseGame() {
        val st = _gameState.value
        if (st.isFinished || st.isPaused) return
        _gameState.update { it.copy(isPaused = true) }
        physicsJob?.cancel()
    }

    fun resumeGame() {
        val st = _gameState.value
        if (st.isFinished || !st.isPaused) return
        _gameState.update { it.copy(isPaused = false) }
        if (st.mode != GameMode.FUNNY_PUZZLE) startPhysicsLoop()
    }

    fun finishPracticeNow() {
        if (!_gameState.value.isFinished) completeSession(levelCleared = false)
    }

    fun abortSession() {
        cancelAllJobs()
    }

    // ==========================================================================
    // INTERACTIVE VISUAL FUNNY PUZZLE ACTIONS (8 LEVELS)
    // ==========================================================================

    fun revealPuzzleHint() {
        soundManager.playTick(progress.value.soundEnabled)
        _gameState.update { it.copy(puzzleHintVisible = true) }
    }

    fun updatePuzzleDrag(dxFraction: Float, dyFraction: Float) {
        val st = _gameState.value
        if (st.isPaused || st.isFinished || st.puzzleSolved || st.mode != GameMode.FUNNY_PUZZLE) return
        val nx = (st.puzzleDragX + dxFraction).coerceIn(-0.75f, 0.75f)
        val ny = (st.puzzleDragY + dyFraction).coerceIn(-0.65f, 0.65f)
        _gameState.update { it.copy(puzzleDragX = nx, puzzleDragY = ny) }

        val lvl = st.levelSpec.levelNumber
        when (lvl) {
            1 -> if (FunnyPuzzleValidator.isFishCloseEnoughToCat(nx, ny)) solveCurrentPuzzle()
            3 -> if (FunnyPuzzleValidator.isCloudMovedOffSun(nx, ny)) solveCurrentPuzzle()
            4 -> if (!st.puzzleActionDone && FunnyPuzzleValidator.areLeavesMovedAside(nx)) {
                soundManager.playJump(progress.value.soundEnabled)
                _gameState.update { it.copy(puzzleActionDone = true) }
            }
            6 -> if (!st.puzzleActionDone && FunnyPuzzleValidator.isConeClearedFromParking(nx, ny)) {
                soundManager.playJump(progress.value.soundEnabled)
                _gameState.update { it.copy(puzzleActionDone = true) }
            }
        }
    }

    fun triggerPuzzleAction(actionId: String) {
        val st = _gameState.value
        if (st.isPaused || st.isFinished || st.puzzleSolved || st.mode != GameMode.FUNNY_PUZZLE) return
        val lvl = st.levelSpec.levelNumber

        when (lvl) {
            1 -> if (actionId == "cage_btn") teaseWrongPuzzleTap(R.string.puz_tease_cage)
            2 -> if (actionId == "sun") solveCurrentPuzzle() else teaseWrongPuzzleTap(R.string.puz_tease_tall)
            3 -> if (actionId == "guard") teaseWrongPuzzleTap(R.string.puz_tease_snore)
            4 -> when (actionId) {
                "leaves" -> {
                    soundManager.playJump(progress.value.soundEnabled)
                    _gameState.update { it.copy(puzzleActionDone = true, puzzleDragX = 0.35f) }
                }
                "ans_6" -> solveCurrentPuzzle()
                else -> teaseWrongPuzzleTap(R.string.puz_tease_count)
            }
            5 -> if (actionId == "monkey") solveCurrentPuzzle() else teaseWrongPuzzleTap(R.string.puz_tease_innocent)
            6 -> when (actionId) {
                "cone" -> {
                    soundManager.playJump(progress.value.soundEnabled)
                    _gameState.update { it.copy(puzzleActionDone = true, puzzleDragX = 0.45f) }
                }
                "park" -> if (st.puzzleActionDone) solveCurrentPuzzle() else teaseWrongPuzzleTap(R.string.puz_tease_blocked)
            }
            7 -> if (actionId == "equal") solveCurrentPuzzle() else teaseWrongPuzzleTap(R.string.puz_tease_weight)
            8 -> when (actionId) {
                "chili" -> {
                    soundManager.playTurbo(progress.value.soundEnabled)
                    _gameState.update { it.copy(puzzleActionDone = true) }
                }
                "trophy" -> if (st.puzzleActionDone) solveCurrentPuzzle() else teaseWrongPuzzleTap(R.string.puz_tease_heavy)
            }
        }
    }

    private fun teaseWrongPuzzleTap(@StringRes teaseRes: Int) {
        soundManager.playWrong(progress.value.soundEnabled)
        _gameState.update {
            it.copy(
                hitsTaken = it.hitsTaken + 1,
                currentStreak = 0,
                feedback = AnswerFeedback.WRONG,
                reactionEventId = it.reactionEventId + 1,
                reactionQuipRes = teaseRes,
                reactionPointsDelta = 0,
                reactionPositive = false
            )
        }
        scheduleFeedbackReset()
    }

    private fun solveCurrentPuzzle() {
        val st = _gameState.value
        if (st.puzzleSolved) return
        val pts = when (st.hitsTaken) {
            0 -> 450
            1 -> 300
            else -> 180
        }
        soundManager.playCombo(progress.value.soundEnabled)
        _gameState.update {
            it.copy(
                puzzleSolved = true,
                score = pts,
                distanceMeters = 100f,
                currentStreak = if (st.hitsTaken == 0) 3 else 1,
                maxComboMultiplier = if (st.hitsTaken == 0) 2 else 1,
                feedback = AnswerFeedback.CORRECT
            )
        }
        viewModelScope.launch {
            delay(1350L)
            if (!_gameState.value.isFinished) {
                completeSession(levelCleared = true)
            }
        }
    }

    // ==========================================================================
    // ACTION RUNNER & CRAZY RACER CONTROLS + PHYSICS LOOP
    // ==========================================================================

    fun steerToLane(lane: Int) {
        val st = _gameState.value
        if (st.isPaused || st.isFinished || st.mode == GameMode.FUNNY_PUZZLE) return
        val clamped = lane.coerceIn(0, TrackWaveEngine.LANE_COUNT - 1)
        if (clamped != st.playerLane) {
            soundManager.playTick(progress.value.soundEnabled)
            val laneX = (clamped + 0.5f) / 3f
            spawnBurstParticles(laneX, 0.80f, 6, 0xFFCBD5E1)
            _gameState.update { it.copy(playerLane = clamped) }
        }
    }

    fun steerLeft() = steerToLane(_gameState.value.playerLane - 1)
    fun steerRight() = steerToLane(_gameState.value.playerLane + 1)

    fun triggerJump() {
        val st = _gameState.value
        if (st.isPaused || st.isFinished || st.mode != GameMode.LUNGI_RUN || st.isJumping) return
        soundManager.playJump(progress.value.soundEnabled)
        val laneX = (st.playerLane + 0.5f) / 3f
        spawnBurstParticles(laneX, 0.82f, 10, 0xFF38BDF8)
        _gameState.update { it.copy(jumpProgress = 0.02f) }
    }

    fun triggerHorn() {
        val st = _gameState.value
        if (st.isPaused || st.isFinished || st.mode != GameMode.CRAZY_RACE) return
        val now = SystemClock.elapsedRealtime()
        if (now - lastActionMs < 240L) return
        lastActionMs = now

        soundManager.playHorn(progress.value.soundEnabled)
        var scaredAnyCow = false
        val updatedEntities = st.entities.map { entity ->
            if (!entity.resolved && entity.type.scaredByHorn && entity.progressY in 0.12f..0.78f) {
                scaredAnyCow = true
                entity.copy(resolved = true, scaredOffsetX = if (entity.lane <= 1) -1.2f else 1.2f)
            } else {
                entity
            }
        }

        _gameState.update {
            it.copy(entities = updatedEntities, hornWaveTicksLeft = 14)
        }

        val laneX = (st.playerLane + 0.5f) / 3f
        spawnBurstParticles(laneX, 0.72f, 10, 0xFFFACC15)

        if (scaredAnyCow) {
            awardPositivePoints(basePoints = 75, quipRes = R.string.quip_race_horn_scare, playCoinSfx = false)
        } else {
            _gameState.update {
                it.copy(
                    reactionEventId = it.reactionEventId + 1,
                    reactionQuipRes = R.string.quip_race_horn,
                    reactionPointsDelta = 0,
                    reactionPositive = true
                )
            }
            scheduleFeedbackReset()
        }
    }

    private fun spawnNextWave() {
        waveCounter++
        val st = _gameState.value
        val wave = TrackWaveEngine.spawnWave(
            mode = st.mode,
            waveIndex = waveCounter,
            nextIdStart = entityCounter + 1,
            levelNumber = st.levelSpec.levelNumber,
            random = sessionRandom
        )
        entityCounter += wave.size + 1
        _gameState.update { it.copy(entities = it.entities + wave) }
    }

    private fun spawnBurstParticles(xFrac: Float, yFrac: Float, count: Int, colorHex: Long) {
        val newParticles = List(count) {
            val angle = sessionRandom.nextFloat() * 2f * Math.PI.toFloat()
            val speed = 0.008f + sessionRandom.nextFloat() * 0.018f
            VfxParticle(
                xFraction = xFrac,
                yFraction = yFrac,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed,
                life = 1f,
                sizeDp = 5f + sessionRandom.nextFloat() * 5f,
                colorHex = colorHex
            )
        }
        _gameState.update {
            it.copy(particles = (it.particles + newParticles).takeLast(45))
        }
    }

    private fun startPhysicsLoop() {
        physicsJob?.cancel()
        physicsJob = viewModelScope.launch {
            while (true) {
                delay(33L)
                val st = _gameState.value
                if (st.isPaused || st.isFinished || st.mode == GameMode.FUNNY_PUZZLE) break
                tickCounter++

                val speed = TrackWaveEngine.stepSpeed(st.levelSpec.baseSpeed, st.isTurboActive)
                val nextScroll = (st.roadScrollOffset + speed) % 1f
                val nextRunPhase = (st.runAnimPhase + (if (st.isTurboActive) 0.13f else 0.085f)) % 1f
                val nextDist = st.distanceMeters + (speed * 22.5f)
                val nextTurbo = (st.turboTicksLeft - 1).coerceAtLeast(0)
                val nextShake = (st.shakeTicksLeft - 1).coerceAtLeast(0)
                val nextHorn = (st.hornWaveTicksLeft - 1).coerceAtLeast(0)

                val nextJump = if (st.jumpProgress > 0f) {
                    val j = st.jumpProgress + 0.062f
                    if (j >= 1f) 0f else j
                } else 0f

                val nextGuard = if (st.mode == GameMode.LUNGI_RUN) {
                    val baseTarget = when (st.hitsTaken) {
                        0 -> 0.12f
                        1 -> 0.55f
                        else -> 0.85f
                    }
                    val target = if (st.isTurboActive) 0.02f else baseTarget
                    st.guardDistanceFactor + (target - st.guardDistanceFactor) * 0.06f
                } else 0f

                val trailParticles = mutableListOf<VfxParticle>()
                if (tickCounter % 3 == 0 && !st.isJumping) {
                    val px = (st.playerLane + 0.5f) / 3f + (sessionRandom.nextFloat() - 0.5f) * 0.05f
                    trailParticles.add(
                        VfxParticle(
                            xFraction = px,
                            yFraction = 0.84f,
                            vx = (sessionRandom.nextFloat() - 0.5f) * 0.004f,
                            vy = 0.015f,
                            life = 0.75f,
                            sizeDp = if (st.isTurboActive) 8f else 5f,
                            colorHex = if (st.isTurboActive) 0xFFF97316 else 0xFFCBD5E1
                        )
                    )
                }

                val aliveParticles = (st.particles + trailParticles).mapNotNull { p ->
                    val nl = p.life - 0.065f
                    if (nl <= 0f) null else p.copy(
                        xFraction = p.xFraction + p.vx,
                        yFraction = p.yFraction + p.vy,
                        life = nl
                    )
                }.takeLast(45)

                val updatedEntities = mutableListOf<TrackEntity>()
                var hitHazard: TrackItemType? = null
                var collectedBonus: TrackItemType? = null
                var jumpedOverHazard = false
                var dodgedHazard = false

                val airborneSafe = nextJump in 0.12f..0.88f

                for (e in st.entities) {
                    val ny = e.progressY + speed
                    if (ny > 1.08f) continue
                    val nextScaredX = if (e.scaredOffsetX != 0f) e.scaredOffsetX * 1.15f else 0f
                    var resolved = e.resolved

                    if (!resolved && ny in TrackWaveEngine.PLAYER_HIT_MIN_Y..TrackWaveEngine.PLAYER_HIT_MAX_Y && e.lane == st.playerLane) {
                        if (!e.type.isHazard) {
                            resolved = true
                            collectedBonus = e.type
                        } else if (e.type.canJumpOver && airborneSafe) {
                            resolved = true
                            jumpedOverHazard = true
                        } else if (st.isTurboActive) {
                            resolved = true
                            dodgedHazard = true
                        } else {
                            resolved = true
                            hitHazard = e.type
                        }
                    } else if (!resolved && ny > TrackWaveEngine.PLAYER_HIT_MAX_Y && e.type.isHazard) {
                        resolved = true
                        dodgedHazard = true
                    }

                    updatedEntities.add(e.copy(progressY = ny, resolved = resolved, scaredOffsetX = nextScaredX))
                }

                _gameState.update {
                    it.copy(
                        roadScrollOffset = nextScroll,
                        runAnimPhase = nextRunPhase,
                        distanceMeters = nextDist,
                        jumpProgress = nextJump,
                        guardDistanceFactor = nextGuard,
                        turboTicksLeft = nextTurbo,
                        shakeTicksLeft = nextShake,
                        hornWaveTicksLeft = nextHorn,
                        entities = updatedEntities,
                        particles = aliveParticles
                    )
                }

                val minExistingY = updatedEntities.minOfOrNull { it.progressY } ?: 1f
                if (minExistingY >= 0.43f) spawnNextWave()

                if (!st.isPractice && nextDist >= st.levelSpec.targetDistanceMeters) {
                    completeSession(levelCleared = true)
                    break
                }

                val soundOn = progress.value.soundEnabled
                val px = (st.playerLane + 0.5f) / 3f

                when {
                    collectedBonus != null -> {
                        when (collectedBonus) {
                            TrackItemType.CHILI -> {
                                soundManager.playTurbo(soundOn)
                                spawnBurstParticles(px, 0.78f, 16, 0xFFF97316)
                                _gameState.update { it.copy(turboTicksLeft = 72) }
                                val q = if (st.mode == GameMode.LUNGI_RUN) R.string.quip_run_chili else R.string.quip_race_chili
                                awardPositivePoints(90, q, playCoinSfx = false)
                            }
                            TrackItemType.SWEET -> {
                                spawnBurstParticles(px, 0.78f, 12, 0xFFF472B6)
                                awardPositivePoints(65, R.string.quip_run_sweet, playCoinSfx = true)
                            }
                            else -> {
                                spawnBurstParticles(px, 0.78f, 12, 0xFFFACC15)
                                val q = if (st.mode == GameMode.LUNGI_RUN) R.string.quip_run_coin else R.string.quip_race_coin
                                awardPositivePoints(50, q, playCoinSfx = true)
                            }
                        }
                    }
                    hitHazard != null -> {
                        val newHits = st.hitsTaken + 1
                        val caughtOut = !st.isPractice && newHits >= st.maxHitsAllowed
                        if (st.mode == GameMode.LUNGI_RUN) soundManager.playWhistle(soundOn)
                        soundManager.playWrong(soundOn)
                        spawnBurstParticles(px, 0.78f, 18, 0xFFEF4444)

                        val crashQuip = when {
                            st.mode == GameMode.LUNGI_RUN && caughtOut -> R.string.quip_run_caught
                            st.mode == GameMode.LUNGI_RUN -> R.string.quip_run_bump
                            hitHazard == TrackItemType.BANANA -> R.string.quip_race_banana
                            hitHazard == TrackItemType.COW -> R.string.quip_race_cow
                            else -> R.string.quip_race_cone
                        }

                        _gameState.update {
                            it.copy(
                                hitsTaken = newHits,
                                currentStreak = 0,
                                turboTicksLeft = 0,
                                shakeTicksLeft = 14,
                                guardDistanceFactor = if (st.mode == GameMode.LUNGI_RUN) 0.95f else 0f,
                                feedback = AnswerFeedback.WRONG,
                                reactionEventId = it.reactionEventId + 1,
                                reactionQuipRes = crashQuip,
                                reactionPointsDelta = 0,
                                reactionPositive = false
                            )
                        }
                        scheduleFeedbackReset()

                        if (caughtOut) {
                            delay(420L)
                            completeSession(levelCleared = false)
                            break
                        }
                    }
                    jumpedOverHazard -> {
                        spawnBurstParticles(px, 0.76f, 10, 0xFF38BDF8)
                        awardPositivePoints(70, R.string.quip_run_jump, playCoinSfx = true)
                    }
                    dodgedHazard -> {
                        val q = if (st.mode == GameMode.LUNGI_RUN) R.string.quip_run_jump else R.string.quip_race_dodge
                        awardPositivePoints(35, q, playCoinSfx = false)
                    }
                }
            }
        }
    }

    private fun awardPositivePoints(basePoints: Int, @StringRes quipRes: Int, playCoinSfx: Boolean) {
        val st = _gameState.value
        val prevMult = ProgressionEngine.comboMultiplier(st.currentStreak)
        val newStreak = st.currentStreak + 1
        val newMult = ProgressionEngine.comboMultiplier(newStreak)
        val gained = ProgressionEngine.calculatePoints(basePoints, st.currentStreak)

        if (newMult > prevMult) soundManager.playCombo(progress.value.soundEnabled)
        else if (playCoinSfx) soundManager.playCorrect(progress.value.soundEnabled)

        _gameState.update {
            it.copy(
                score = it.score + gained,
                currentStreak = newStreak,
                maxComboMultiplier = maxOf(it.maxComboMultiplier, newMult),
                feedback = AnswerFeedback.CORRECT,
                reactionEventId = it.reactionEventId + 1,
                reactionQuipRes = quipRes,
                reactionPointsDelta = gained,
                reactionPositive = true
            )
        }
        scheduleFeedbackReset()
    }

    private fun scheduleFeedbackReset() {
        feedbackJob?.cancel()
        feedbackJob = viewModelScope.launch {
            delay(450L)
            _gameState.update { it.copy(feedback = AnswerFeedback.NONE) }
        }
    }

    private fun completeSession(levelCleared: Boolean) {
        cancelAllJobs()
        val st = _gameState.value
        if (levelCleared) soundManager.playFinish(progress.value.soundEnabled)
        val (updatedProgress, summary) = ProgressionEngine.applySessionResult(
            current = progress.value,
            mode = st.mode,
            levelNumber = st.levelSpec.levelNumber,
            isPractice = st.isPractice,
            isDaily = st.isDaily,
            levelCleared = levelCleared,
            todayIso = todayIso(),
            score = st.score,
            distanceMeters = st.distanceInt,
            hitsTaken = st.hitsTaken,
            maxComboMultiplier = st.maxComboMultiplier
        )
        _lastSummary.value = summary
        _gameState.update { it.copy(isFinished = true, levelCleared = levelCleared) }
        viewModelScope.launch { repository.saveProgress(updatedProgress) }
    }

    private fun cancelAllJobs() {
        physicsJob?.cancel()
        feedbackJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelAllJobs()
        soundManager.release()
    }
}
