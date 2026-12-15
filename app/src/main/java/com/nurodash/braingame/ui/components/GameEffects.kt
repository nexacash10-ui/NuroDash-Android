package com.nurodash.braingame.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BouncyGradientCard(
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncy_card"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(Brush.linearGradient(colors))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        content = content
    )
}

@Composable
fun BouncySurfaceTile(
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    enabled: Boolean = true,
    shadowElevation: Dp = 3.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.89f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bouncy_tile"
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(cornerRadius),
        color = color,
        shadowElevation = shadowElevation,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        Box(contentAlignment = Alignment.Center, content = content)
    }
}

/**
 * Hilarious floating comedy reaction bubble ("চটাস! মশা ভর্তা! 💥 +60")
 */
@Composable
fun FloatingComedyReaction(
    text: String,
    eventId: Int,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    if (eventId <= 0 || text.isBlank()) return
    val progress = remember(eventId) { Animatable(0f) }

    LaunchedEffect(eventId) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
        )
    }

    val p = progress.value
    if (p < 0.99f) {
        val alpha = if (p < 0.65f) 1f else ((1f - p) / 0.35f).coerceIn(0f, 1f)
        val translateY = -p * 54f
        val scale = if (p < 0.2f) 0.78f + p * 1.4f else 1.06f - (p - 0.2f) * 0.1f

        Surface(
            color = if (isPositive) Color(0xFF10B981) else Color(0xFFEF4444),
            shape = RoundedCornerShape(999.dp),
            shadowElevation = 6.dp,
            modifier = modifier.graphicsLayer {
                this.alpha = alpha
                this.translationY = translateY
                this.scaleX = scale
                this.scaleY = scale
            }
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun rememberPulseScale(minScale: Float = 0.97f, maxScale: Float = 1.04f, durationMs: Int = 950): Float {
    val infinite = rememberInfiniteTransition(label = "pulse_transition")
    val scale by infinite.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    return scale
}

@Composable
fun rememberWiggleDegrees(amplitude: Float = 7f, durationMs: Int = 260): Float {
    val infinite = rememberInfiniteTransition(label = "wiggle_transition")
    val angle by infinite.animateFloat(
        initialValue = -amplitude,
        targetValue = amplitude,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wiggle_angle"
    )
    return angle
}

private data class ConfettiPiece(
    val xFraction: Float,
    val startDelay: Float,
    val speed: Float,
    val sizeDp: Float,
    val wobbleAmp: Float,
    val wobbleFreq: Float,
    val rotationSpeed: Float,
    val color: Color
)

@Composable
fun ConfettiBurstOverlay(modifier: Modifier = Modifier) {
    val pieces = remember {
        val rng = Random(2026)
        val palette = listOf(
            Color(0xFFFACC15),
            Color(0xFF38BDF8),
            Color(0xFF10B981),
            Color(0xFFEC4899),
            Color(0xFFA855F7),
            Color(0xFFF97316)
        )
        List(44) {
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startDelay = rng.nextFloat() * 0.25f,
                speed = 0.65f + rng.nextFloat() * 0.65f,
                sizeDp = 7f + rng.nextFloat() * 7f,
                wobbleAmp = 14f + rng.nextFloat() * 24f,
                wobbleFreq = 4f + rng.nextFloat() * 6f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 540f,
                color = palette[rng.nextInt(palette.size)]
            )
        }
    }

    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        anim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2800, easing = LinearEasing)
        )
    }

    val t = anim.value
    if (t < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (p in pieces) {
                val localT = ((t - p.startDelay) / (1f - p.startDelay)).coerceIn(0f, 1f)
                if (localT <= 0f) continue
                val x = (p.xFraction * w) + sin(localT * p.wobbleFreq * Math.PI).toFloat() * p.wobbleAmp
                val y = -30f + localT * (h + 80f) * p.speed
                val alpha = (1f - localT * 0.75f).coerceIn(0f, 1f)
                val sz = p.sizeDp.dp.toPx()
                rotate(degrees = localT * p.rotationSpeed, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - sz / 2f, y - sz / 3f),
                        size = Size(sz, sz * 0.6f)
                    )
                }
            }
        }
    }
}
