package com.nurodash.braingame.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nurodash.braingame.R
import com.nurodash.braingame.domain.ChickenCellType
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.ProgressionEngine
import com.nurodash.braingame.domain.SlapCellType
import com.nurodash.braingame.ui.ActiveGameState
import com.nurodash.braingame.ui.AnswerFeedback
import com.nurodash.braingame.ui.PandaMood
import com.nurodash.braingame.ui.components.BouncySurfaceTile
import com.nurodash.braingame.ui.components.FloatingComedyReaction
import com.nurodash.braingame.ui.components.rememberPulseScale
import com.nurodash.braingame.ui.components.rememberWiggleDegrees
import com.nurodash.braingame.ui.theme.BrandEmerald
import com.nurodash.braingame.ui.theme.BrandOrange
import com.nurodash.braingame.ui.theme.BrandRose
import com.nurodash.braingame.ui.theme.BrandViolet
import com.nurodash.braingame.ui.titleRes
import com.nurodash.braingame.ui.tr

@Composable
fun GameplayScreen(
    state: ActiveGameState,
    hapticsEnabled: Boolean,
    onTapMosquito: (Int) -> Unit,
    onTapPandaMeal: (Int) -> Unit,
    onTapChicken: (Int) -> Unit,
    onPressComedyButton: () -> Unit,
    onTapSpotter: (Int) -> Unit,
    onTapMath: (Int) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onFinishPractice: () -> Unit,
    onQuitHome: () -> Unit,
    onFinishedNavigate: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) onPause()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onFinishedNavigate()
    }

    LaunchedEffect(state.reactionEventId) {
        if (hapticsEnabled && state.reactionEventId > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val animatedScore by animateIntAsState(targetValue = state.score, animationSpec = tween(220), label = "score")
    val borderHighlight by animateColorAsState(
        targetValue = when (state.feedback) {
            AnswerFeedback.CORRECT -> BrandEmerald
            AnswerFeedback.WRONG -> BrandRose
            AnswerFeedback.NONE -> Color.Transparent
        },
        animationSpec = tween(160),
        label = "border"
    )
    val lowTimePulse = rememberPulseScale(0.95f, 1.08f, 450)

    val reactionLabel = if (state.reactionQuipRes != 0) {
        val base = tr(state.reactionQuipRes)
        if (state.reactionPositive && state.reactionPointsDelta > 0) "$base  +${state.reactionPointsDelta}" else base
    } else ""

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(state.currentSubMode.accentHex), Color(state.currentSubMode.secondaryHex))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = state.currentSubMode.emoji, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = tr(state.currentSubMode.titleRes()),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (state.isDaily) {
                                Spacer(modifier = Modifier.width(6.dp))
                                MiniChip(tr(R.string.game_daily_badge), BrandViolet)
                            } else if (state.isPractice) {
                                Spacer(modifier = Modifier.width(6.dp))
                                MiniChip(tr(R.string.game_practice_badge), BrandEmerald)
                            }
                        }
                        Text(
                            text = tr(R.string.game_score_fmt, animatedScore),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedVisibility(visible = state.comboMultiplier > 1, enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
                        MiniChip("🔥 ${tr(R.string.game_combo_fmt, state.comboMultiplier)}", BrandOrange)
                    }
                    if (state.comboMultiplier > 1) Spacer(modifier = Modifier.width(6.dp))
                    if (state.isPractice) {
                        OutlinedButton(onClick = onFinishPractice) { Text(tr(R.string.game_finish_practice)) }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    IconButton(onClick = onPause) {
                        Icon(Icons.Rounded.Pause, contentDescription = tr(R.string.game_paused_title))
                    }
                }
            }

            // Countdown Timer Bar
            if (!state.isPractice) {
                val fraction by animateFloatAsState(
                    targetValue = (state.timeLeftSeconds.toFloat() / ProgressionEngine.STANDARD_DURATION_SECONDS.toFloat()).coerceIn(0f, 1f),
                    animationSpec = tween(350),
                    label = "timer"
                )
                val isLow = state.timeLeftSeconds <= 10
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(999.dp)),
                        color = if (isLow) BrandRose else MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = if (isLow) BrandRose else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.graphicsLayer {
                            if (isLow) {
                                scaleX = lowTimePulse
                                scaleY = lowTimePulse
                            }
                        }
                    ) {
                        Text(
                            text = "${state.timeLeftSeconds}s",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLow) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Comedy Mix Relay Switch Banner
            AnimatedVisibility(
                visible = state.relayBannerMode != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut()
            ) {
                state.relayBannerMode?.let { switched ->
                    Surface(color = Color(switched.accentHex), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${switched.emoji} ${tr(R.string.game_relay_switch_fmt, tr(switched.titleRes()))}",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)
                        )
                    }
                }
            }

            // Comedy Arena Card
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(24.dp),
                border = if (borderHighlight != Color.Transparent) BorderStroke(3.dp, borderHighlight) else null,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    when (state.currentSubMode) {
                        GameMode.MOSQUITO_SLAP -> MosquitoSlapArena(state, onTapMosquito)
                        GameMode.FEED_PANDA -> FeedPandaArena(state, onTapPandaMeal)
                        GameMode.CATCH_CHICKEN -> CatchChickenArena(state, onTapChicken)
                        GameMode.DONT_PRESS -> DontPressArena(state, onPressComedyButton)
                        GameMode.SILLY_SPOTTER -> SillySpotterArena(state, onTapSpotter)
                        GameMode.SILLY_MATH -> SillyMathArena(state, onTapMath)
                        GameMode.MIX_RELAY -> MosquitoSlapArena(state, onTapMosquito)
                    }

                    // Hilarious floating reaction bubble!
                    FloatingComedyReaction(
                        text = reactionLabel,
                        eventId = state.reactionEventId,
                        isPositive = state.reactionPositive,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp)
                    )
                }
            }
        }
    }

    if (state.isPaused && !state.isFinished) {
        AlertDialog(
            onDismissRequest = onResume,
            title = { Text(tr(R.string.game_paused_title)) },
            confirmButton = { Button(onClick = onResume) { Text(tr(R.string.game_resume)) } },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = onRestart) { Text(tr(R.string.game_restart)) }
                    TextButton(onClick = onQuitHome) { Text(tr(R.string.game_quit_home)) }
                }
            }
        )
    }
}

@Composable
private fun MiniChip(text: String, bg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(999.dp)) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

// 1. MOSQUITO SLAP ARENA
@Composable
private fun MosquitoSlapArena(state: ActiveGameState, onTapCell: (Int) -> Unit) {
    val board = state.mosquitoBoard ?: return
    val buzzWiggle = rememberWiggleDegrees(10f, 160)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = Color(0xFFEF4444).copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
            Text(
                text = tr(R.string.mosquito_prompt),
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFEF4444),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Column(modifier = Modifier.fillMaxWidth(0.92f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (r in 0 until 3) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val cellType = board.cells[idx]
                        val emoji = board.cellEmojis[idx]
                        val bg = when (cellType) {
                            SlapCellType.MOSQUITO -> Color(0xFFFEE2E2)
                            SlapCellType.PET -> Color(0xFFFEF3C7)
                            SlapCellType.EMPTY -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        }
                        BouncySurfaceTile(
                            color = bg,
                            onClick = { onTapCell(idx) },
                            cornerRadius = 20.dp,
                            shadowElevation = if (cellType == SlapCellType.EMPTY) 0.dp else 4.dp,
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        ) {
                            if (emoji.isNotEmpty()) {
                                Text(
                                    text = emoji,
                                    fontSize = 44.sp,
                                    modifier = Modifier.graphicsLayer {
                                        if (cellType == SlapCellType.MOSQUITO) rotationZ = buzzWiggle
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 2. FEED THE PANDA ARENA
@Composable
private fun FeedPandaArena(state: ActiveGameState, onTapOption: (Int) -> Unit) {
    val puzzle = state.pandaPuzzle ?: return
    val pandaPulse = rememberPulseScale(0.96f, 1.06f, 700)
    val pandaFace = when (state.pandaMood) {
        PandaMood.HUNGRY -> "🐼"
        PandaMood.HAPPY -> "😋"
        PandaMood.GROSS -> "🤢"
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = BrandEmerald.copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
            Text(
                text = tr(R.string.panda_prompt),
                style = MaterialTheme.typography.titleMedium,
                color = BrandEmerald,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // Expressive Animated Panda!
        Box(
            modifier = Modifier
                .size(116.dp)
                .graphicsLayer {
                    scaleX = pandaPulse
                    scaleY = pandaPulse
                }
                .clip(CircleShape)
                .background(
                    when (state.pandaMood) {
                        PandaMood.HUNGRY -> MaterialTheme.colorScheme.primaryContainer
                        PandaMood.HAPPY -> BrandEmerald.copy(alpha = 0.25f)
                        PandaMood.GROSS -> BrandRose.copy(alpha = 0.25f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = pandaFace, fontSize = 64.sp)
        }

        AnimatedContent(
            targetState = puzzle,
            transitionSpec = { (fadeIn(tween(150)) + scaleIn(initialScale = 0.92f)) togetherWith fadeOut(tween(100)) },
            label = "panda_meals"
        ) { p ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                p.options.chunked(2).forEachIndexed { rIdx, row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEachIndexed { cIdx, opt ->
                            val idx = rIdx * 2 + cIdx
                            BouncySurfaceTile(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                onClick = { onTapOption(idx) },
                                cornerRadius = 20.dp,
                                modifier = Modifier.weight(1f).height(84.dp)
                            ) {
                                Text(text = opt.emoji, fontSize = 44.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. CATCH THE CHICKEN ARENA
@Composable
private fun CatchChickenArena(state: ActiveGameState, onTapCell: (Int) -> Unit) {
    val board = state.chickenBoard ?: return
    val chickenWiggle = rememberWiggleDegrees(12f, 190)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = Color(0xFFF59E0B).copy(alpha = 0.16f), shape = RoundedCornerShape(999.dp)) {
            Text(
                text = tr(R.string.chicken_prompt),
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFD97706),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Column(modifier = Modifier.fillMaxWidth(0.92f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (r in 0 until 3) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val cellType = board.cells[idx]
                        val bg = when (cellType) {
                            ChickenCellType.CHICKEN -> Color(0xFFFEF3C7)
                            ChickenCellType.CACTUS -> Color(0xFFDCFCE7)
                            ChickenCellType.EMPTY -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        }
                        BouncySurfaceTile(
                            color = bg,
                            onClick = { onTapCell(idx) },
                            cornerRadius = 20.dp,
                            shadowElevation = if (cellType == ChickenCellType.EMPTY) 0.dp else 4.dp,
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        ) {
                            when (cellType) {
                                ChickenCellType.CHICKEN -> Text(
                                    text = "🐔",
                                    fontSize = 46.sp,
                                    modifier = Modifier.graphicsLayer { rotationZ = chickenWiggle }
                                )
                                ChickenCellType.CACTUS -> Text(text = "🌵", fontSize = 42.sp)
                                ChickenCellType.EMPTY -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}

// 4. DON'T PRESS IT! (GIANT TEMPTING COMEDY BUTTON)
@Composable
private fun DontPressArena(state: ActiveGameState, onPress: () -> Unit) {
    val round = state.dontPressRound ?: return
    val isTapAllowed = round.shouldPress
    val btnColor by animateColorAsState(
        targetValue = if (isTapAllowed) BrandEmerald else BrandRose,
        animationSpec = tween(130),
        label = "btn_color"
    )
    val pulse = rememberPulseScale(0.95f, 1.06f, 480)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = btnColor.copy(alpha = 0.16f), shape = RoundedCornerShape(999.dp)) {
            Text(
                text = if (isTapAllowed) tr(R.string.dont_press_tap_cmd) else tr(R.string.dont_press_stop_cmd),
                style = MaterialTheme.typography.titleLarge,
                color = btnColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(248.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = btnColor.copy(alpha = 0.22f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 10.dp.toPx())
                )
                drawArc(
                    color = btnColor,
                    startAngle = -90f,
                    sweepAngle = 360f * state.dontPressProgress,
                    useCenter = false,
                    style = Stroke(width = 10.dp.toPx())
                )
            }

            BouncySurfaceTile(
                color = btnColor,
                onClick = onPress,
                cornerRadius = 999.dp,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .size(204.dp)
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                    }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(14.dp)) {
                    Text(text = if (isTapAllowed) "👇" else "🚫", fontSize = 44.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isTapAllowed) tr(R.string.dont_press_btn_tap) else tr(R.string.dont_press_btn_stop),
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// 5. SILLY SPOTTER ARENA
@Composable
private fun SillySpotterArena(state: ActiveGameState, onTap: (Int) -> Unit) {
    val puzzle = state.spotterPuzzle ?: return
    AnimatedContent(
        targetState = puzzle,
        transitionSpec = { (fadeIn(tween(150)) + scaleIn(initialScale = 0.92f)) togetherWith fadeOut(tween(100)) },
        label = "spotter"
    ) { p ->
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(999.dp)) {
                Text(
                    text = "🤡 ${tr(R.string.spotter_prompt)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
            Column(modifier = Modifier.fillMaxWidth(0.92f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (r in 0 until p.gridSize) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (c in 0 until p.gridSize) {
                            val idx = r * p.gridSize + c
                            BouncySurfaceTile(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                onClick = { onTap(idx) },
                                cornerRadius = 20.dp,
                                modifier = Modifier.weight(1f).aspectRatio(1f)
                            ) {
                                Text(text = p.items[idx], fontSize = 42.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 6. SILLY EASY MATH ARENA
@Composable
private fun SillyMathArena(state: ActiveGameState, onAnswer: (Int) -> Unit) {
    val puzzle = state.mathPuzzle ?: return
    val tileColors = listOf(Color(0xFF2563EB), Color(0xFF7C3AED), Color(0xFF0EA5E9), Color(0xFF10B981))

    AnimatedContent(
        targetState = puzzle,
        transitionSpec = { (fadeIn(tween(160)) + scaleIn(initialScale = 0.92f)) togetherWith fadeOut(tween(100)) },
        label = "silly_math"
    ) { p ->
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(999.dp)) {
                Text(
                    text = "🧠 ${tr(R.string.math_prompt)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = p.expression,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(vertical = 24.dp, horizontal = 14.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                p.options.chunked(2).forEachIndexed { rIdx, row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEachIndexed { cIdx, opt ->
                            val bg = tileColors[(rIdx * 2 + cIdx) % tileColors.size]
                            BouncySurfaceTile(
                                color = bg,
                                onClick = { onAnswer(opt) },
                                cornerRadius = 18.dp,
                                modifier = Modifier.weight(1f).height(72.dp)
                            ) {
                                Text(text = opt.toString(), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
