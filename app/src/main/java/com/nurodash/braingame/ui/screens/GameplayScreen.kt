package com.nurodash.braingame.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.nurodash.braingame.ui.nameRes
import com.nurodash.braingame.ui.theme.BrandBlue
import com.nurodash.braingame.ui.theme.BrandEmerald
import com.nurodash.braingame.ui.theme.BrandGold
import com.nurodash.braingame.ui.theme.BrandRose
import com.nurodash.braingame.ui.theme.BrandViolet
import com.nurodash.braingame.ui.titleRes
import com.nurodash.braingame.ui.tr

@Composable
fun GameplayScreen(
    state: ActiveGameState,
    hapticsEnabled: Boolean,
    onMathAnswer: (Int) -> Unit,
    onColorAnswer: (ColorChoice) -> Unit,
    onOddOneOutTap: (Int) -> Unit,
    onPatternAnswer: (String) -> Unit,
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

    // Auto-pause safely whenever the app goes to background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                onPause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) {
            onFinishedNavigate()
        }
    }

    LaunchedEffect(state.feedback) {
        if (hapticsEnabled && state.feedback != AnswerFeedback.NONE) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val borderHighlight = when (state.feedback) {
        AnswerFeedback.CORRECT -> BrandEmerald
        AnswerFeedback.WRONG -> BrandRose
        AnswerFeedback.NONE -> Color.Transparent
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top HUD bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tr(state.currentSubMode.titleRes()),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (state.isDaily) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SmallBadge(tr(R.string.game_daily_badge), BrandViolet)
                        } else if (state.isPractice) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SmallBadge(tr(R.string.game_practice_badge), BrandEmerald)
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tr(R.string.game_score_fmt, state.score),
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state.comboMultiplier > 1) {
                        SmallBadge(
                            text = tr(R.string.game_combo_fmt, state.comboMultiplier),
                            bg = Color(0xFFF97316)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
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

            // Countdown Timer Bar (for Timed Modes)
            if (!state.isPractice) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val fraction = (state.timeLeftSeconds.toFloat() /
                        ProgressionEngine.STANDARD_DURATION_SECONDS.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (state.timeLeftSeconds <= 10) BrandRose else BrandBlue
                    )
                    Text(
                        text = "${state.timeLeftSeconds}s",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (state.timeLeftSeconds <= 10) BrandRose else MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Relay Switch Announcement Banner
            AnimatedVisibility(visible = state.relayBannerMode != null) {
                state.relayBannerMode?.let { switched ->
                    Surface(
                        color = BrandBlue,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tr(R.string.game_relay_switch_fmt, tr(switched.titleRes())),
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)
                        )
                    }
                }
            }

            // Active Mini-Game Arena Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                border = if (borderHighlight != Color.Transparent) BorderStroke(3.dp, borderHighlight) else null,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (state.currentSubMode) {
                        GameMode.QUICK_MATH -> QuickMathArena(state, onMathAnswer)
                        GameMode.COLOR_TRAP -> ColorTrapArena(state, onColorAnswer)
                        GameMode.ODD_ONE_OUT -> OddOneOutArena(state, onOddOneOutTap)
                        GameMode.PATTERN_MASTER -> PatternMasterArena(state, onPatternAnswer)
                        GameMode.MEMORY_FLASH -> MemoryFlashArena(state, onMemoryTap)
                        GameMode.REFLEX_RUSH -> ReflexRushArena(state, onReflexTap)
                        GameMode.MIX_RELAY -> QuickMathArena(state, onMathAnswer)
                    }
                }
            }
        }
    }

    if (state.isPaused && !state.isFinished) {
        AlertDialog(
            onDismissRequest = onResume,
            title = { Text(tr(R.string.game_paused_title)) },
            confirmButton = {
                Button(onClick = onResume) {
                    Text(tr(R.string.game_resume))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onRestart) {
                        Text(tr(R.string.game_restart))
                    }
                    TextButton(onClick = onQuitHome) {
                        Text(tr(R.string.game_quit_home))
                    }
                }
            }
        )
    }
}

@Composable
private fun SmallBadge(text: String, bg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(999.dp)) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun QuickMathArena(state: ActiveGameState, onAnswer: (Int) -> Unit) {
    val puzzle = state.mathPuzzle ?: return
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = puzzle.expression,
            fontSize = 38.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            puzzle.options.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { opt ->
                        Button(
                            onClick = { onAnswer(opt) },
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(text = opt.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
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
    val ruleRes = if (puzzle.rule == ColorTrapRule.MATCH_INK_COLOR) {
        R.string.color_rule_ink
    } else {
        R.string.color_rule_word
    }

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
                text = tr(ruleRes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
            )
        }

        // Word displayed in Ink Color + accessible Ink shape badge
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = tr(puzzle.wordChoice.nameRes()),
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(puzzle.inkChoice.colorHex)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = puzzle.inkChoice.symbol,
                fontSize = 24.sp,
                color = Color(puzzle.inkChoice.colorHex)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            puzzle.options.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { choice ->
                        Button(
                            onClick = { onAnswer(choice) },
                            modifier = Modifier
                                .weight(1f)
                                .height(62.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(choice.colorHex))
                        ) {
                            Text(
                                text = "${choice.symbol} ${tr(choice.nameRes())}",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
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
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = tr(R.string.odd_prompt),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Column(
            modifier = Modifier.fillMaxWidth(0.92f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until puzzle.gridSize) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until puzzle.gridSize) {
                        val idx = r * puzzle.gridSize + c
                        Surface(
                            onClick = { onTap(idx) },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = puzzle.items[idx],
                                    fontSize = if (puzzle.gridSize == 3) 34.sp else 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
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
private fun PatternMasterArena(state: ActiveGameState, onAnswer: (String) -> Unit) {
    val puzzle = state.patternPuzzle ?: return
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = tr(R.string.pattern_prompt),
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            puzzle.sequence.forEach { token ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = token,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BrandBlue
            ) {
                Text(
                    text = "?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            puzzle.options.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { opt ->
                        Button(
                            onClick = { onAnswer(opt) },
                            modifier = Modifier
                                .weight(1f)
                                .height(62.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(text = opt, fontSize = 24.sp, fontWeight = FontWeight.Bold)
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
            Text(
                text = if (state.memoryIsShowing) tr(R.string.memory_watch) else tr(R.string.memory_your_turn),
                style = MaterialTheme.typography.titleMedium,
                color = if (state.memoryIsShowing) BrandViolet else BrandEmerald,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tr(R.string.memory_progress_fmt, state.memoryInputStep, puzzle.sequence.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(0.9f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until puzzle.gridSize) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until puzzle.gridSize) {
                        val idx = r * puzzle.gridSize + c
                        val isLit = state.memoryHighlightedCell == idx
                        Surface(
                            onClick = { onTapCell(idx) },
                            enabled = !state.memoryIsShowing,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isLit) BrandGold else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isLit) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(34.dp)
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
private fun ReflexRushArena(state: ActiveGameState, onTap: () -> Unit) {
    val circleColor = when (state.reflexPhase) {
        ReflexPhase.WAITING -> Color(0xFF334155)
        ReflexPhase.READY -> BrandEmerald
        ReflexPhase.TOO_EARLY -> BrandRose
    }
    val labelRes = when (state.reflexPhase) {
        ReflexPhase.WAITING -> R.string.reflex_wait
        ReflexPhase.READY -> R.string.reflex_tap_now
        ReflexPhase.TOO_EARLY -> R.string.reflex_too_early
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        state.reflexLastReactionMs?.let { ms ->
            Text(
                text = tr(R.string.reflex_last_ms_fmt, ms),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Surface(
            onClick = onTap,
            shape = CircleShape,
            color = circleColor,
            modifier = Modifier.size(230.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (state.reflexPhase == ReflexPhase.READY) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = BrandGold,
                            modifier = Modifier.size(48.dp)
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
