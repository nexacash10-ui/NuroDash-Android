package com.nurodash.braingame.ui.screens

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Favorite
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nurodash.braingame.R
import com.nurodash.braingame.domain.FunnyRide
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.LungiStyle
import com.nurodash.braingame.domain.TrackWaveEngine
import com.nurodash.braingame.ui.ActiveGameState
import com.nurodash.braingame.ui.AnswerFeedback
import com.nurodash.braingame.ui.components.BouncySurfaceTile
import com.nurodash.braingame.ui.components.FloatingComedyReaction
import com.nurodash.braingame.ui.components.drawGuardMamaChaser
import com.nurodash.braingame.ui.components.drawLungiChachaCharacter
import com.nurodash.braingame.ui.components.rememberWiggleDegrees
import com.nurodash.braingame.ui.levelNameRes
import com.nurodash.braingame.ui.theme.BrandEmerald
import com.nurodash.braingame.ui.theme.BrandOrange
import com.nurodash.braingame.ui.theme.BrandRose
import com.nurodash.braingame.ui.theme.BrandViolet
import com.nurodash.braingame.ui.tr
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun GameplayScreen(
    state: ActiveGameState,
    selectedLungi: LungiStyle,
    selectedRide: FunnyRide,
    hapticsEnabled: Boolean,
    onSteerLane: (Int) -> Unit,
    onSteerLeft: () -> Unit,
    onSteerRight: () -> Unit,
    onJump: () -> Unit,
    onHorn: () -> Unit,
    onDragPuzzle: (Float, Float) -> Unit,
    onPuzzleAction: (String) -> Unit,
    onRevealPuzzleHint: () -> Unit,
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

    val animatedScore by animateIntAsState(targetValue = state.score, animationSpec = tween(200), label = "score")
    val borderHighlight by animateColorAsState(
        targetValue = when {
            state.feedback == AnswerFeedback.WRONG -> BrandRose
            state.isTurboActive -> BrandOrange
            state.feedback == AnswerFeedback.CORRECT -> BrandEmerald
            else -> Color.Transparent
        },
        animationSpec = tween(150),
        label = "border"
    )
    val shakeOffset = if (state.shakeTicksLeft > 0) {
        (if (state.shakeTicksLeft % 2 == 0) 7f else -7f) * (state.shakeTicksLeft / 14f)
    } else 0f

    val reactionLabel = if (state.reactionQuipRes != 0) {
        val base = tr(state.reactionQuipRes)
        if (state.reactionPositive && state.reactionPointsDelta > 0) "$base  +${state.reactionPointsDelta}" else base
    } else ""

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .graphicsLayer { translationX = shakeOffset },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Compact HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Lv.${state.levelSpec.levelNumber} ${tr(levelNameRes(state.mode, state.levelSpec.levelNumber))}",
                            style = MaterialTheme.typography.labelLarge,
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.mode != GameMode.FUNNY_PUZZLE) {
                            Text(
                                text = tr(R.string.game_score_fmt, animatedScore),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (!state.isPractice) {
                                Spacer(modifier = Modifier.width(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    for (h in 1..state.maxHitsAllowed) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            tint = if (h <= state.livesRemaining) BrandRose else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = tr(levelNameRes(state.mode, state.levelSpec.levelNumber)),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedVisibility(visible = state.comboMultiplier > 1 && state.mode != GameMode.FUNNY_PUZZLE, enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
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

            // Route between FUNNY PUZZLE Arena vs ACTION RUNNER / RACER Track!
            if (state.mode == GameMode.FUNNY_PUZZLE) {
                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(22.dp),
                    border = if (borderHighlight != Color.Transparent) BorderStroke(3.dp, borderHighlight) else null,
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    FunnyPuzzleArena(
                        state = state,
                        selectedLungi = selectedLungi,
                        reactionLabel = reactionLabel,
                        onDragPuzzle = onDragPuzzle,
                        onPuzzleAction = onPuzzleAction,
                        onRevealHint = onRevealPuzzleHint
                    )
                }
            } else {
                // Distance Goal Progress Bar
                if (!state.isPractice) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { state.goalProgress },
                            modifier = Modifier.weight(1f).height(9.dp).clip(RoundedCornerShape(999.dp)),
                            color = if (state.isTurboActive) BrandOrange else BrandEmerald
                        )
                        Text(
                            text = "🏁 ${tr(R.string.game_dist_fmt, state.distanceInt, state.levelSpec.targetDistanceMeters)}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Prompt Banner
                Surface(
                    color = if (state.isTurboActive) BrandOrange else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val promptRes = when {
                        state.isTurboActive && state.mode == GameMode.LUNGI_RUN -> R.string.run_turbo_badge
                        state.isTurboActive -> R.string.race_turbo_badge
                        state.mode == GameMode.LUNGI_RUN -> R.string.run_prompt
                        else -> R.string.race_prompt
                    }
                    Text(
                        text = tr(promptRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (state.isTurboActive) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Main Action Track Card
                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(22.dp),
                    border = if (borderHighlight != Color.Transparent) BorderStroke(3.dp, borderHighlight) else null,
                    colors = CardDefaults.cardColors(containerColor = Color(state.levelSpec.roadBgHex)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    TrackArenaContent(
                        state = state,
                        selectedLungi = selectedLungi,
                        selectedRide = selectedRide,
                        reactionLabel = reactionLabel,
                        onSteerLane = onSteerLane,
                        onSteerLeft = onSteerLeft,
                        onSteerRight = onSteerRight,
                        onJump = onJump
                    )
                }

                // Bottom Controls: LEFT | JUMP or HORN | RIGHT
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BouncySurfaceTile(
                        color = MaterialTheme.colorScheme.primary,
                        onClick = onSteerLeft,
                        cornerRadius = 16.dp,
                        modifier = Modifier.weight(1.1f).height(58.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(tr(R.string.run_left), color = Color.White, style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    if (state.mode == GameMode.LUNGI_RUN) {
                        Button(
                            onClick = onJump,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(58.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr(R.string.run_jump), color = Color.White, style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        Button(
                            onClick = onHorn,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(58.dp)
                        ) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr(R.string.race_horn), color = Color.White, style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    BouncySurfaceTile(
                        color = MaterialTheme.colorScheme.primary,
                        onClick = onSteerRight,
                        cornerRadius = 16.dp,
                        modifier = Modifier.weight(1.1f).height(58.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(R.string.run_right), color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White)
                        }
                    }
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
private fun TrackArenaContent(
    state: ActiveGameState,
    selectedLungi: LungiStyle,
    selectedRide: FunnyRide,
    reactionLabel: String,
    onSteerLane: (Int) -> Unit,
    onSteerLeft: () -> Unit,
    onSteerRight: () -> Unit,
    onJump: () -> Unit
) {
    val animatedLane by animateFloatAsState(
        targetValue = state.playerLane.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "lane_x"
    )
    val vehicleWiggle = rememberWiggleDegrees(if (state.shakeTicksLeft > 0) 24f else 3.5f, if (state.shakeTicksLeft > 0) 90 else 250)

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(if (state.isTurboActive) Color(0xFF1E1B4B) else Color(state.levelSpec.roadBgHex))
            .pointerInput(state.mode) {
                detectDragGestures(
                    onDragStart = {
                        dragX = 0f
                        dragY = 0f
                    },
                    onDragEnd = {
                        if (abs(dragX) > abs(dragY) && abs(dragX) > 42f) {
                            if (dragX < 0) onSteerLeft() else onSteerRight()
                        } else if (dragY < -42f && state.mode == GameMode.LUNGI_RUN) {
                            onJump()
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragX += dragAmount.x
                        dragY += dragAmount.y
                    }
                )
            }
    ) {
        val roadW = maxWidth
        val roadH = maxHeight
        val laneW = roadW / TrackWaveEngine.LANE_COUNT

        Canvas(modifier = Modifier.fillMaxSize()) {
            val shoulderW = 12.dp.toPx()
            val shoulderColor = Color(state.levelSpec.shoulderHex)
            drawRect(shoulderColor, size = Size(shoulderW, size.height))
            drawRect(shoulderColor, topLeft = Offset(size.width - shoulderW, 0f), size = Size(shoulderW, size.height))

            if (state.levelSpec.isRailTheme) {
                val tieSpacing = 40.dp.toPx()
                val offsetPx = (state.roadScrollOffset * tieSpacing * 4f) % tieSpacing
                var y = offsetPx - tieSpacing
                while (y < size.height) {
                    drawRect(
                        color = Color(0xFF57534E).copy(alpha = 0.45f),
                        topLeft = Offset(shoulderW + 4.dp.toPx(), y),
                        size = Size(size.width - shoulderW * 2f - 8.dp.toPx(), 7.dp.toPx())
                    )
                    y += tieSpacing
                }
            }

            val dashLen = 28.dp.toPx()
            val gapLen = 24.dp.toPx()
            val period = dashLen + gapLen
            val phase = (state.roadScrollOffset * period * 4f) % period
            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLen, gapLen), phase)
            val stripeCol = if (state.isTurboActive) Color(0xFFFACC15) else Color(state.levelSpec.stripeHex).copy(alpha = 0.5f)
            for (lineIdx in 1..2) {
                val x = (size.width / 3f) * lineIdx
                drawLine(stripeCol, Offset(x, 0f), Offset(x, size.height), strokeWidth = 4.dp.toPx(), pathEffect = pathEffect)
            }

            if (!state.isPractice && state.goalProgress >= 0.88f) {
                val finishT = ((state.goalProgress - 0.88f) / 0.12f).coerceIn(0f, 1f)
                val fy = finishT * size.height * 0.78f
                val cols = 12
                val sqW = (size.width - shoulderW * 2f) / cols
                for (r in 0..1) {
                    for (c in 0 until cols) {
                        val isWhite = (r + c) % 2 == 0
                        drawRect(
                            color = if (isWhite) Color.White else Color.Black,
                            topLeft = Offset(shoulderW + c * sqW, fy + r * 10.dp.toPx()),
                            size = Size(sqW, 10.dp.toPx())
                        )
                    }
                }
            }

            if (state.isTurboActive) {
                for (i in 0..7) {
                    val sx = if (i % 2 == 0) shoulderW + (i * 5).dp.toPx() else size.width - shoulderW - (i * 5).dp.toPx()
                    val sy = ((state.roadScrollOffset * 4f + i * 0.23f) % 1f) * size.height
                    drawLine(
                        color = Color(0xFFFACC15).copy(alpha = 0.45f),
                        start = Offset(sx, sy),
                        end = Offset(sx, sy + 52.dp.toPx()),
                        strokeWidth = 3.dp.toPx()
                    )
                }
            }

            if (state.levelSpec.isRainTheme) {
                for (i in 0..14) {
                    val rx = ((i * 73) % 100) / 100f * size.width
                    val ry = ((state.roadScrollOffset * 3.5f + i * 0.17f) % 1f) * size.height
                    drawLine(
                        color = Color(0xFFBAE6FD).copy(alpha = 0.35f),
                        start = Offset(rx, ry),
                        end = Offset(rx - 4.dp.toPx(), ry + 18.dp.toPx()),
                        strokeWidth = 1.8.dp.toPx()
                    )
                }
            }

            if (state.hornWaveTicksLeft > 0) {
                val p = 1f - (state.hornWaveTicksLeft / 14f)
                val cx = ((animatedLane + 0.5f) / 3f) * size.width
                val cy = size.height * 0.77f
                drawCircle(
                    color = Color(0xFFFACC15).copy(alpha = (1f - p) * 0.75f),
                    radius = (30f + p * 180f).dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 5.dp.toPx())
                )
            }

            for (pt in state.particles) {
                drawCircle(
                    color = Color(pt.colorHex).copy(alpha = pt.life.coerceIn(0f, 1f)),
                    radius = (pt.sizeDp * pt.life).dp.toPx(),
                    center = Offset(pt.xFraction * size.width, pt.yFraction * size.height)
                )
            }

            if (state.mode == GameMode.LUNGI_RUN) {
                val playerCenterX = ((animatedLane + 0.5f) / 3f) * size.width
                val playerBaseY = size.height * 0.78f
                val jumpArcPx = sin(state.jumpProgress * Math.PI).toFloat() * 76.dp.toPx()
                val charScale = (size.width / 320.dp.toPx()).coerceIn(0.85f, 1.35f)

                drawLungiChachaCharacter(
                    centerX = playerCenterX,
                    baseY = playerBaseY,
                    scale = charScale,
                    runPhase = state.runAnimPhase,
                    jumpHeightPx = jumpArcPx,
                    style = selectedLungi,
                    isTurbo = state.isTurboActive,
                    isStumbled = state.shakeTicksLeft > 0
                )

                if (state.guardDistanceFactor > 0.06f) {
                    val guardY = size.height * (1.06f - state.guardDistanceFactor * 0.16f)
                    drawGuardMamaChaser(
                        centerX = playerCenterX,
                        baseY = guardY,
                        scale = charScale * 0.96f,
                        runPhase = state.runAnimPhase
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            for (lane in 0 until TrackWaveEngine.LANE_COUNT) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSteerLane(lane) }
                )
            }
        }

        for (entity in state.entities) {
            if (entity.resolved && entity.scaredOffsetX == 0f) continue
            val itemSize = 48.dp
            val laneCenterOffset = laneW * entity.lane + (laneW - itemSize) / 2
            val scaredShift = laneW * entity.scaredOffsetX
            val yOffset = (roadH - itemSize) * entity.progressY.coerceIn(-0.1f, 1.05f)
            Box(
                modifier = Modifier
                    .offset(x = laneCenterOffset + scaredShift, y = yOffset)
                    .size(itemSize),
                contentAlignment = Alignment.Center
            ) {
                Text(text = entity.type.emoji, fontSize = 36.sp)
            }
        }

        if (state.mode == GameMode.CRAZY_RACE) {
            val racerSize = 68.dp
            val playerX = laneW * animatedLane + (laneW - racerSize) / 2
            val playerY = roadH * 0.74f
            Box(
                modifier = Modifier
                    .offset(x = playerX, y = playerY)
                    .size(racerSize)
                    .graphicsLayer { rotationZ = vehicleWiggle },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = selectedRide.emoji, fontSize = 46.sp)
                    if (state.isTurboActive) Text(text = "🔥🔥", fontSize = 14.sp)
                }
            }
        }

        FloatingComedyReaction(
            text = reactionLabel,
            eventId = state.reactionEventId,
            isPositive = state.reactionPositive,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)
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
