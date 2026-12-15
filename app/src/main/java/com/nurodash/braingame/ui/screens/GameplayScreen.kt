package com.nurodash.braingame.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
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
import com.nurodash.braingame.domain.ColorChoice
import com.nurodash.braingame.domain.ColorTrapRule
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.ProgressionEngine
import com.nurodash.braingame.ui.ActiveGameState
import com.nurodash.braingame.ui.AnswerFeedback
import com.nurodash.braingame.ui.ReflexPhase
import com.nurodash.braingame.ui.components.BouncySurfaceTile
import com.nurodash.braingame.ui.components.FloatingScorePopup
import com.nurodash.braingame.ui.components.rememberPulseScale
import com.nurodash.braingame.ui.nameRes
import com.nurodash.braingame.ui.theme.BrandEmerald
import com.nurodash.braingame.ui.theme.BrandGold
import com.nurodash.braingame.ui.theme.BrandOrange
import com.nurodash.braingame.ui.theme.BrandRose
import com.nurodash.braingame.ui.theme.BrandViolet
import com.nurodash.braingame.ui.titleRes
import com.nurodash.braingame.ui.tr

@Composable
fun GameplayScreen(
    state: ActiveGameState,
    hapticsEnabled: Boolean,
    onMathAnswer: (Int) -> Unit,
    onNumberBubbleTap: (Int) -> Unit,
    onOddOneOutTap: (Int) -> Unit,
    onColorAnswer: (ColorChoice) -> Unit,
    onMemoryTap: (Int) -> Unit,
    onReflexTap: () -> Unit,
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

    LaunchedEffect(state.popupEventId) {
        if (hapticsEnabled && state.popupEventId > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val animatedScore by animateIntAsState(
        targetValue = state.score,
        animationSpec = tween(240),
        label = "arcade_score"
    )

    val borderHighlight by animateColorAsState(
        targetValue = when (state.feedback) {
            AnswerFeedback.CORRECT -> BrandEmerald
            AnswerFeedback.WRONG -> BrandRose
            AnswerFeedback.NONE -> Color.Transparent
        },
        animationSpec = tween(180),
        label = "arena_border"
    )

    val lowTimePulse = rememberPulseScale(0.95f, 1.08f, 450)

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact Animated HUD Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(state.currentSubMode.accentHex),
                                        Color(state.currentSubMode.secondaryHex)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = state.currentSubMode.emoji, fontSize = 18.sp)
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
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedVisibility(
                        visible = state.comboMultiplier > 1,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut()
                    ) {
                        MiniChip(
                            text = "🔥 ${tr(R.string.game_combo_fmt, state.comboMultiplier)}",
                            bg = BrandOrange
                        )
                    }
                    if (state.comboMultiplier > 1) Spacer(modifier = Modifier.width(6.dp))
                    if (state.isPractice) {
                        OutlinedButton(onClick = onFinishPractice) {
                            Text(tr(R.string.game_finish_practice))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    IconButton(onClick = onPause) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = tr(R.string.game_paused_title)
                        )
                    }
                }
            }

            // Animated Countdown Bar
            if (!state.isPractice) {
                val fraction by animateFloatAsState(
                    targetValue = (state.timeLeftSeconds.toFloat() /
                        ProgressionEngine.STANDARD_DURATION_SECONDS.toFloat()).coerceIn(0f, 1f),
                    animationSpec = tween(400),
                    label = "timer_progress"
                )
                val isLow = state.timeLeftSeconds <= 10
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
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

            // Mix Relay Transition Banner
            AnimatedVisibility(
                visible = state.relayBannerMode != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut()
            ) {
                state.relayBannerMode?.let { switched ->
                    Surface(
                        color = Color(switched.accentHex),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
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

            // Interactive Game Arena + Floating Score Popup Overlay
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                border = if (borderHighlight != Color.Transparent) BorderStroke(3.dp, borderHighlight) else null,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (state.currentSubMode) {
                        GameMode.QUICK_MATH -> QuickMathArena(state, onMathAnswer)
                        GameMode.NUMBER_POP -> NumberPopArena(state, onNumberBubbleTap)
                        GameMode.ODD_ONE_OUT -> OddOneOutArena(state, onOddOneOutTap)
                        GameMode.COLOR_TRAP -> ColorTrapArena(state, onColorAnswer)
                        GameMode.MEMORY_FLASH -> MemoryFlashArena(state, onMemoryTap)
                        GameMode.REFLEX_RUSH -> ReflexRushArena(state, onReflexTap)
                        GameMode.MIX_RELAY -> OddOneOutArena(state, onOddOneOutTap)
                    }

                    // Rising Floating Score Popup
                    FloatingScorePopup(
                        text = state.popupText,
                        eventId = state.popupEventId,
                        isPositive = state.popupPositive,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                    )
                }
            }
        }
    }

    if (state.isPaused && !state.isFinished) {
        AlertDialog(
            onDismissRequest = onResume,
            title = { Text(tr(R.string.game_paused_title)) },
            confirmButton = {
                Button(onClick = onResume) { Text(tr(R.string.game_resume)) }
            },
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

@Composable
private fun QuickMathArena(state: ActiveGameState, onAnswer: (Int) -> Unit) {
    val puzzle = state.mathPuzzle ?: return
    val tileColors = listOf(Color(0xFF2563EB), Color(0xFF7C3AED), Color(0xFF0EA5E9), Color(0xFF10B981))

    AnimatedContent(
        targetState = puzzle,
        transitionSpec = { (fadeIn(tween(170)) + scaleIn(initialScale = 0.92f)) togetherWith fadeOut(tween(110)) },
        label = "math_puzzle"
    ) { p ->
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = p.expression,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(vertical = 26.dp, horizontal = 14.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                p.options.chunked(2).forEachIndexed { rIdx, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEachIndexed { cIdx, opt ->
                            val bg = tileColors[(rIdx * 2 + cIdx) % tileColors.size]
                            BouncySurfaceTile(
                                color = bg,
                                onClick = { onAnswer(opt) },
                                cornerRadius = 18.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(72.dp)
                            ) {
                                Text(
                                    text = opt.toString(),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberPopArena(state: ActiveGameState, onTapBubble: (Int) -> Unit) {
    val puzzle = state.numberPopPuzzle ?: return
    val nextNumber = puzzle.targetNumbers.getOrNull(state.numberPopNextIndex) ?: 1
    val bubbleColors = listOf(
        Color(0xFF0EA5E9),
        Color(0xFF8B5CF6),
        Color(0xFFEC4899),
        Color(0xFFF59E0B),
        Color(0xFF10B981),
        Color(0xFF3B82F6),
        Color(0xFFF97316)
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(999.dp)
        ) {
            Text(
                text = "🫧 ${tr(R.string.bubble_prompt_fmt, nextNumber)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(0.92f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val num = puzzle.gridCells.getOrNull(idx)
                        val popped = num != null && num in state.numberPopPopped
                        val scale by animateFloatAsState(
                            targetValue = if (num == null || popped) 0f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "bubble_pop_$idx"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (num != null && scale > 0.05f) {
                                val bg = bubbleColors[(num - 1) % bubbleColors.size]
                                BouncySurfaceTile(
                                    color = bg,
                                    onClick = { onTapBubble(num) },
                                    cornerRadius = 999.dp,
                                    shadowElevation = 5.dp,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                            alpha = scale.coerceIn(0f, 1f)
                                        }
                                ) {
                                    Text(
                                        text = num.toString(),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OddOneOutArena(state: ActiveGameState, onTap: (Int) -> Unit) {
    val puzzle = state.oddOneOutPuzzle ?: return
    AnimatedContent(
        targetState = puzzle,
        transitionSpec = { (fadeIn(tween(160)) + scaleIn(initialScale = 0.93f)) togetherWith fadeOut(tween(100)) },
        label = "emoji_hunt"
    ) { p ->
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "👀 ${tr(R.string.odd_prompt)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(0.92f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (r in 0 until p.gridSize) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (c in 0 until p.gridSize) {
                            val idx = r * p.gridSize + c
                            BouncySurfaceTile(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                onClick = { onTap(idx) },
                                cornerRadius = 20.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            ) {
                                Text(text = p.items[idx], fontSize = 40.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorTrapArena(state: ActiveGameState, onAnswer: (ColorChoice) -> Unit) {
    val puzzle = state.colorTrapPuzzle ?: return
    AnimatedContent(
        targetState = puzzle,
        transitionSpec = { (fadeIn(tween(160)) + scaleIn(initialScale = 0.92f)) togetherWith fadeOut(tween(100)) },
        label = "color_pop"
    ) { p ->
        val ruleRes = if (p.rule == ColorTrapRule.MATCH_INK_COLOR) R.string.color_rule_ink else R.string.color_rule_word
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "🎨 ${tr(ruleRes)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(p.inkChoice.colorHex).copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth(0.85f)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 22.dp, horizontal = 14.dp)
                ) {
                    Text(
                        text = tr(p.wordChoice.nameRes()),
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(p.inkChoice.colorHex)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = p.inkChoice.symbol,
                        fontSize = 24.sp,
                        color = Color(p.inkChoice.colorHex)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                p.options.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { choice ->
                            BouncySurfaceTile(
                                color = Color(choice.colorHex),
                                onClick = { onAnswer(choice) },
                                cornerRadius = 18.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(66.dp)
                            ) {
                                Text(
                                    text = "${choice.symbol} ${tr(choice.nameRes())}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryFlashArena(state: ActiveGameState, onTapCell: (Int) -> Unit) {
    val puzzle = state.memoryPuzzle ?: return
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                color = if (state.memoryIsShowing) BrandViolet.copy(alpha = 0.16f) else BrandEmerald.copy(alpha = 0.16f),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = if (state.memoryIsShowing) "👀 ${tr(R.string.memory_watch)}" else "👆 ${tr(R.string.memory_your_turn)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (state.memoryIsShowing) BrandViolet else BrandEmerald,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = tr(R.string.memory_progress_fmt, state.memoryInputStep, puzzle.sequence.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(0.9f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (r in 0 until puzzle.gridSize) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (c in 0 until puzzle.gridSize) {
                        val idx = r * puzzle.gridSize + c
                        val isLit = state.memoryHighlightedCell == idx
                        val wasTapped = !state.memoryIsShowing && idx in state.memoryTappedCells
                        val tileColor by animateColorAsState(
                            targetValue = when {
                                isLit -> BrandGold
                                wasTapped -> BrandEmerald.copy(alpha = 0.85f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            animationSpec = tween(140),
                            label = "mem_color_$idx"
                        )
                        val litScale by animateFloatAsState(
                            targetValue = if (isLit) 1.08f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "mem_scale_$idx"
                        )

                        BouncySurfaceTile(
                            color = tileColor,
                            onClick = { onTapCell(idx) },
                            enabled = !state.memoryIsShowing,
                            cornerRadius = 20.dp,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .graphicsLayer {
                                    scaleX = litScale
                                    scaleY = litScale
                                }
                        ) {
                            when {
                                isLit -> Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(38.dp)
                                )
                                wasTapped -> Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReflexRushArena(state: ActiveGameState, onTap: () -> Unit) {
    val circleColor by animateColorAsState(
        targetValue = when (state.reflexPhase) {
            ReflexPhase.WAITING -> Color(0xFF334155)
            ReflexPhase.READY -> BrandEmerald
            ReflexPhase.TOO_EARLY -> BrandRose
        },
        animationSpec = tween(120),
        label = "reflex_color"
    )
    val labelRes = when (state.reflexPhase) {
        ReflexPhase.WAITING -> R.string.reflex_wait
        ReflexPhase.READY -> R.string.reflex_tap_now
        ReflexPhase.TOO_EARLY -> R.string.reflex_too_early
    }
    val pulse = rememberPulseScale(0.95f, 1.07f, if (state.reflexPhase == ReflexPhase.READY) 380 else 1000)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        state.reflexLastReactionMs?.let { ms ->
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "⚡ ${tr(R.string.reflex_last_ms_fmt, ms)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(264.dp)) {
            // Animated neon outer ring
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                    }
            ) {
                drawCircle(
                    color = circleColor.copy(alpha = if (state.reflexPhase == ReflexPhase.READY) 0.45f else 0.18f),
                    radius = size.minDimension / 2f - 4.dp.toPx(),
                    style = Stroke(width = 6.dp.toPx())
                )
            }

            BouncySurfaceTile(
                color = circleColor,
                onClick = onTap,
                cornerRadius = 999.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.size(220.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(18.dp)
                ) {
                    if (state.reflexPhase == ReflexPhase.READY) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = BrandGold,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = tr(labelRes),
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
