package com.nurodash.braingame.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurodash.braingame.R
import com.nurodash.braingame.domain.LungiStyle
import com.nurodash.braingame.ui.ActiveGameState
import com.nurodash.braingame.ui.components.BouncySurfaceTile
import com.nurodash.braingame.ui.components.ConfettiBurstOverlay
import com.nurodash.braingame.ui.components.FloatingComedyReaction
import com.nurodash.braingame.ui.components.drawGuardMamaChaser
import com.nurodash.braingame.ui.components.drawLungiChachaCharacter
import com.nurodash.braingame.ui.components.rememberPulseScale
import com.nurodash.braingame.ui.components.rememberWiggleDegrees
import com.nurodash.braingame.ui.theme.BrandEmerald
import com.nurodash.braingame.ui.theme.BrandGold
import com.nurodash.braingame.ui.theme.BrandOrange
import com.nurodash.braingame.ui.theme.BrandRose
import com.nurodash.braingame.ui.theme.BrandViolet
import com.nurodash.braingame.ui.tr
import kotlin.math.roundToInt

@Composable
fun FunnyPuzzleArena(
    state: ActiveGameState,
    selectedLungi: LungiStyle,
    reactionLabel: String,
    onDragPuzzle: (dxFraction: Float, dyFraction: Float) -> Unit,
    onPuzzleAction: (String) -> Unit,
    onRevealHint: () -> Unit
) {
    val lvl = state.levelSpec.levelNumber
    val questionRes = when (lvl) {
        1 -> R.string.puz_q_1
        2 -> R.string.puz_q_2
        3 -> R.string.puz_q_3
        4 -> R.string.puz_q_4
        5 -> R.string.puz_q_5
        6 -> R.string.puz_q_6
        7 -> R.string.puz_q_7
        else -> R.string.puz_q_8
    }
    val hintRes = when (lvl) {
        1 -> R.string.puz_hint_1
        2 -> R.string.puz_hint_2
        3 -> R.string.puz_hint_3
        4 -> R.string.puz_hint_4
        5 -> R.string.puz_hint_5
        6 -> R.string.puz_hint_6
        7 -> R.string.puz_hint_7
        else -> R.string.puz_hint_8
    }
    val punchlineRes = when (lvl) {
        1 -> R.string.puz_ans_1
        2 -> R.string.puz_ans_2
        3 -> R.string.puz_ans_3
        4 -> R.string.puz_ans_4
        5 -> R.string.puz_ans_5
        6 -> R.string.puz_ans_6
        7 -> R.string.puz_ans_7
        else -> R.string.puz_ans_8
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF312E81))))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header: Stage Pill + Clue Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = Color.White.copy(alpha = 0.16f), shape = RoundedCornerShape(999.dp)) {
                Text(
                    text = "🧩 ${tr(R.string.puz_stage_fmt, lvl)}",
                    color = BrandGold,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            OutlinedButton(
                onClick = onRevealHint,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Text(text = tr(R.string.puz_hint_btn), style = MaterialTheme.typography.labelLarge)
            }
        }

        // Question Banner
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = tr(questionRes),
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF0F172A),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
            )
        }

        // Optional Clue Banner
        AnimatedVisibility(visible = state.puzzleHintVisible && !state.puzzleSolved) {
            Surface(color = BrandGold, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "💡 ${tr(hintRes)}",
                    color = Color(0xFF0F172A),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }

        // Interactive Comedy Stage Box
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF0F172A).copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            val stageW = maxWidth
            val stageH = maxHeight

            when (lvl) {
                1 -> PuzzleStage1FeedCat(state, stageW.value, stageH.value, onDragPuzzle, onPuzzleAction)
                2 -> PuzzleStage2Tallest(onPuzzleAction)
                3 -> PuzzleStage3WakeGuard(state, stageW.value, stageH.value, onDragPuzzle, onPuzzleAction)
                4 -> PuzzleStage4CountMangoes(state, stageW.value, onDragPuzzle, onPuzzleAction)
                5 -> PuzzleStage5Thief(onPuzzleAction)
                6 -> PuzzleStage6ParkRickshaw(state, stageW.value, stageH.value, onDragPuzzle, onPuzzleAction)
                7 -> PuzzleStage7WeightScale(onPuzzleAction)
                else -> PuzzleStage8ChiliTrophy(state, selectedLungi, onPuzzleAction)
            }

            // Solved Punchline Banner + Confetti!
            if (state.puzzleSolved) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = BrandEmerald,
                        shape = RoundedCornerShape(22.dp),
                        shadowElevation = 8.dp,
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Text(text = "🎉😂🎉", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = tr(punchlineRes),
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    ConfettiBurstOverlay(modifier = Modifier.fillMaxSize())
                }
            }

            FloatingComedyReaction(
                text = reactionLabel,
                eventId = state.reactionEventId,
                isPositive = state.reactionPositive,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)
            )
        }
    }
}

// PUZZLE 1: Drag Fish to Hungry Cat (bypassing fake locked cage button!)
@Composable
private fun PuzzleStage1FeedCat(
    state: ActiveGameState,
    wDp: Float,
    hDp: Float,
    onDrag: (Float, Float) -> Unit,
    onAction: (String) -> Unit
) {
    val wiggle = rememberWiggleDegrees(7f, 250)
    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Hungry Cat on Left
        Column(
            modifier = Modifier.align(Alignment.CenterStart),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (state.puzzleSolved) "😻" else "🐱",
                fontSize = 62.sp,
                modifier = Modifier.graphicsLayer { rotationZ = wiggle }
            )
            Text(text = "🍽️", fontSize = 28.sp)
        }

        // Fake "LOCKED" Wall & Fake Button in Center
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(color = BrandRose, shape = RoundedCornerShape(10.dp)) {
                Text(text = "🚧 WALL 🚧", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { onAction("cage_btn") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("🔒 OPEN", fontSize = 12.sp)
            }
        }

        // Draggable Yummy Fish on Right!
        val dxPx = (state.puzzleDragX * wDp * 2.2f).roundToInt()
        val dyPx = (state.puzzleDragY * hDp * 2.2f).roundToInt()
        Surface(
            color = Color(0xFF0EA5E9),
            shape = CircleShape,
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset { IntOffset(dxPx, dyPx) }
                .size(72.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x / (wDp * 2.5f), dragAmount.y / (hDp * 2.5f))
                    }
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = "🐟", fontSize = 42.sp)
            }
        }
    }
}

// PUZZLE 2: Which One is Tallest? (Tap the Sun in the sky!)
@Composable
private fun PuzzleStage2Tallest(onAction: (String) -> Unit) {
    val sunPulse = rememberPulseScale(0.94f, 1.08f, 700)
    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // The Sun high in the top-right sky!
        BouncySurfaceTile(
            color = BrandGold.copy(alpha = 0.25f),
            onClick = { onAction("sun") },
            cornerRadius = 999.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(78.dp)
                .graphicsLayer {
                    scaleX = sunPulse
                    scaleY = sunPulse
                }
        ) {
            Text(text = "☀️", fontSize = 48.sp)
        }

        // Ground items: Giraffe, Palm Tree, Skyscraper
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            BouncySurfaceTile(
                color = Color.White.copy(alpha = 0.14f),
                onClick = { onAction("giraffe") },
                modifier = Modifier.width(84.dp).height(130.dp)
            ) { Text(text = "🦒", fontSize = 54.sp) }

            BouncySurfaceTile(
                color = Color.White.copy(alpha = 0.14f),
                onClick = { onAction("tree") },
                modifier = Modifier.width(84.dp).height(155.dp)
            ) { Text(text = "🌴", fontSize = 58.sp) }

            BouncySurfaceTile(
                color = Color.White.copy(alpha = 0.14f),
                onClick = { onAction("tower") },
                modifier = Modifier.width(84.dp).height(185.dp)
            ) { Text(text = "🏢", fontSize = 62.sp) }
        }
    }
}

// PUZZLE 3: Drag Dark Cloud off the Sun to wake sleepy Guard Mama!
@Composable
private fun PuzzleStage3WakeGuard(
    state: ActiveGameState,
    wDp: Float,
    hDp: Float,
    onDrag: (Float, Float) -> Unit,
    onAction: (String) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Bright Sun behind the cloud
        Box(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp).size(84.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "☀️", fontSize = 58.sp)
        }

        // Draggable Dark Cloud covering the Sun
        val dxPx = (state.puzzleDragX * wDp * 2.4f).roundToInt()
        val dyPx = (state.puzzleDragY * hDp * 2.4f).roundToInt()
        Surface(
            color = Color(0xFF475569),
            shape = CircleShape,
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
                .offset { IntOffset(dxPx, dyPx) }
                .size(92.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x / (wDp * 2.4f), dragAmount.y / (hDp * 2.4f))
                    }
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = "🌧️", fontSize = 54.sp)
            }
        }

        // Snoring Guard Mama at the bottom
        BouncySurfaceTile(
            color = Color.White.copy(alpha = 0.12f),
            onClick = { onAction("guard") },
            modifier = Modifier.align(Alignment.BottomCenter).size(120.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = if (state.puzzleSolved) "😲" else "😴", fontSize = 54.sp)
                Text(text = if (state.puzzleSolved) "☀️!" else "💤 Zzz", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// PUZZLE 4: Move Leaves to reveal 2 hidden mangoes (Total = 6!)
@Composable
private fun PuzzleStage4CountMangoes(
    state: ActiveGameState,
    wDp: Float,
    onDrag: (Float, Float) -> Unit,
    onAction: (String) -> Unit
) {
    val leafShift by animateFloatAsState(
        targetValue = if (state.puzzleActionDone) 110f else (state.puzzleDragX * wDp * 2f),
        animationSpec = tween(250),
        label = "leaf_slide"
    )
    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF14532D)),
            contentAlignment = Alignment.Center
        ) {
            // 4 Visible Mangoes + 2 Hidden Mangoes behind leaves
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Text("🥭", fontSize = 36.sp)
                    Text("🥭", fontSize = 36.sp)
                    Text("🥭", fontSize = 36.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Text("🥭", fontSize = 36.sp)
                    Text("🥭", fontSize = 36.sp)
                    Text("🥭", fontSize = 36.sp)
                }
            }

            // Movable Bush Leaves covering the 2 right mangoes
            Surface(
                color = Color(0xFF16A34A),
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 6.dp,
                onClick = { onAction("leaves") },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 24.dp)
                    .offset { IntOffset(leafShift.roundToInt(), 0) }
                    .size(width = 115.dp, height = 115.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x / (wDp * 2f), 0f)
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "🌿🍃", fontSize = 42.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("4" to "ans_4", "5" to "ans_5", "6" to "ans_6", "7" to "ans_7").forEach { (label, code) ->
                BouncySurfaceTile(
                    color = BrandViolet,
                    onClick = { onAction(code) },
                    modifier = Modifier.weight(1f).height(54.dp)
                ) {
                    Text(text = label, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

// PUZZLE 5: Catch the Rosogolla Thief (Monkey has white sweet crumbs on cheek!)
@Composable
private fun PuzzleStage5Thief(onAction: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "🍽️ (Empty Sweet Plate!)", color = BrandGold, style = MaterialTheme.typography.titleMedium)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BouncySurfaceTile(
                color = Color.White.copy(alpha = 0.14f),
                onClick = { onAction("puppy") },
                modifier = Modifier.weight(1f).height(140.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🐶", fontSize = 54.sp)
                    Text("😇", fontSize = 20.sp)
                }
            }

            BouncySurfaceTile(
                color = Color.White.copy(alpha = 0.14f),
                onClick = { onAction("monkey") },
                modifier = Modifier.weight(1f).height(140.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🐒", fontSize = 54.sp)
                    // White Rosogolla sweet crumbs drawn on cheek!
                    Canvas(modifier = Modifier.size(64.dp)) {
                        drawCircle(Color.White, radius = 4.dp.toPx(), center = Offset(size.width * 0.68f, size.height * 0.62f))
                        drawCircle(Color.White, radius = 3.dp.toPx(), center = Offset(size.width * 0.76f, size.height * 0.56f))
                    }
                }
            }

            BouncySurfaceTile(
                color = Color.White.copy(alpha = 0.14f),
                onClick = { onAction("robot") },
                modifier = Modifier.weight(1f).height(140.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🤖", fontSize = 54.sp)
                    Text("🔩", fontSize = 20.sp)
                }
            }
        }
    }
}

// PUZZLE 6: Drag Traffic Cone out of [ P ] Parking Spot, then tap [ P ]!
@Composable
private fun PuzzleStage6ParkRickshaw(
    state: ActiveGameState,
    wDp: Float,
    hDp: Float,
    onDrag: (Float, Float) -> Unit,
    onAction: (String) -> Unit
) {
    val coneX by animateFloatAsState(
        targetValue = if (state.puzzleActionDone) -125f else (state.puzzleDragX * wDp * 2.2f),
        animationSpec = tween(250),
        label = "cone_x"
    )
    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Parking Box [ P ] on Right
        BouncySurfaceTile(
            color = if (state.puzzleActionDone) BrandEmerald.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.14f),
            onClick = { onAction("park") },
            modifier = Modifier.align(Alignment.CenterEnd).size(112.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = if (state.puzzleSolved) "🛺" else "🅿️", fontSize = 46.sp)
                Text(text = "PARK HERE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Traffic Cone blocking the spot (can be dragged or tapped away!)
        if (!state.puzzleActionDone) {
            Surface(
                color = BrandOrange,
                shape = CircleShape,
                shadowElevation = 6.dp,
                onClick = { onAction("cone") },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 22.dp)
                    .offset { IntOffset(coneX.roundToInt(), (state.puzzleDragY * hDp * 2f).roundToInt()) }
                    .size(72.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x / (wDp * 2.2f), dragAmount.y / (hDp * 2.2f))
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) { Text("🚧", fontSize = 40.sp) }
            }
        }

        // Waiting Rickshaw on Left
        Column(modifier = Modifier.align(Alignment.CenterStart), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = if (state.puzzleSolved) "😎" else "🛺", fontSize = 58.sp)
        }
    }
}

// PUZZLE 7: 100kg Iron vs 100kg Cotton -> Tap EQUAL (=)!
@Composable
private fun PuzzleStage7WeightScale(onAction: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BouncySurfaceTile(
                color = Color(0xFF475569),
                onClick = { onAction("iron") },
                modifier = Modifier.width(105.dp).height(115.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏋️", fontSize = 40.sp)
                    Text("100 kg Iron", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            BouncySurfaceTile(
                color = BrandEmerald,
                onClick = { onAction("equal") },
                cornerRadius = 999.dp,
                modifier = Modifier.size(68.dp)
            ) {
                Text("=", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
            }

            BouncySurfaceTile(
                color = Color(0xFF0EA5E9),
                onClick = { onAction("cotton") },
                modifier = Modifier.width(105.dp).height(115.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("☁️", fontSize = 40.sp)
                    Text("100 kg Cotton", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// PUZZLE 8: Tap Spicy Chili so Guard Mama rockets off the Trophy!
@Composable
private fun PuzzleStage8ChiliTrophy(
    state: ActiveGameState,
    selectedLungi: LungiStyle,
    onAction: (String) -> Unit
) {
    val guardFlyY by animateFloatAsState(
        targetValue = if (state.puzzleActionDone) -420f else 0f,
        animationSpec = tween(550),
        label = "guard_rocket"
    )
    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Lungi Chacha cheering on Left
        Canvas(modifier = Modifier.align(Alignment.BottomStart).size(90.dp, 120.dp)) {
            drawLungiChachaCharacter(
                centerX = size.width * 0.5f,
                baseY = size.height * 0.78f,
                scale = 1.25f,
                runPhase = 0.25f,
                jumpHeightPx = if (state.puzzleSolved) 24f else 0f,
                style = selectedLungi,
                isTurbo = state.puzzleSolved,
                isStumbled = false
            )
        }

        // Golden Trophy in Center
        BouncySurfaceTile(
            color = BrandGold.copy(alpha = 0.25f),
            onClick = { onAction("trophy") },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp).size(104.dp)
        ) {
            Text(text = "🏆", fontSize = 62.sp)
        }

        // Guard Mama sitting on Trophy until he eats the Chili!
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp)
                .offset { IntOffset(0, guardFlyY.roundToInt()) }
                .size(100.dp, 120.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawGuardMamaChaser(
                    centerX = size.width * 0.5f,
                    baseY = size.height * 0.78f,
                    scale = 1.2f,
                    runPhase = 0.3f
                )
            }
            if (state.puzzleActionDone) {
                Text(text = "🔥🚀", fontSize = 32.sp, modifier = Modifier.align(Alignment.BottomCenter))
            }
        }

        // Spicy Red Chili on Right!
        if (!state.puzzleActionDone) {
            BouncySurfaceTile(
                color = BrandRose,
                onClick = { onAction("chili") },
                cornerRadius = 999.dp,
                modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 16.dp).size(74.dp)
            ) {
                Text(text = "🌶️", fontSize = 42.sp)
            }
        }
    }
}
