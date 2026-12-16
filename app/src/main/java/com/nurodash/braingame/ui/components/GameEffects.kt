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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurodash.braingame.domain.LungiStyle
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Custom 2D Cartoon Character: Lungi-Gamcha Chacha running in Subway-Chase style!
 * Features flapping checkered lungi, flying gamcha scarf, pumping legs, mustache, and chili jetpack VFX!
 */
fun DrawScope.drawLungiChachaCharacter(
    centerX: Float,
    baseY: Float,
    scale: Float,
    runPhase: Float,
    jumpHeightPx: Float,
    style: LungiStyle,
    isTurbo: Boolean,
    isStumbled: Boolean
) {
    val s = scale
    val y = baseY - jumpHeightPx
    val stride = sin(runPhase * 2f * Math.PI).toFloat()
    val bob = kotlin.math.abs(cos(runPhase * 2f * Math.PI).toFloat()) * 4f * s

    // Ground shadow shrinks smoothly when jumping high!
    val shadowScale = (1f - (jumpHeightPx / (120f * s)).coerceIn(0f, 0.55f))
    drawOval(
        color = Color.Black.copy(alpha = 0.34f * shadowScale),
        topLeft = Offset(centerX - 24f * s * shadowScale, baseY + 14f * s),
        size = Size(48f * s * shadowScale, 14f * s * shadowScale)
    )

    // Chili Nitro Jetpack Flame VFX behind Chacha!
    if (isTurbo) {
        val flicker = 0.85f + 0.3f * sin(runPhase * 12f * Math.PI).toFloat()
        drawOval(
            color = Color(0xFFF97316).copy(alpha = 0.85f),
            topLeft = Offset(centerX - 18f * s, y + 6f * s),
            size = Size(36f * s, 32f * s * flicker)
        )
        drawOval(
            color = Color(0xFFFACC15),
            topLeft = Offset(centerX - 10f * s, y + 8f * s),
            size = Size(20f * s, 20f * s * flicker)
        )
    }

    val tilt = if (isStumbled) stride * 24f else stride * 6f
    rotate(degrees = tilt, pivot = Offset(centerX, y)) {
        val cy = y - bob

        // Flying Red/Gold Gamcha Scarf streaming behind shoulders
        val gamchaColor = Color(style.gamchaHex)
        val scarfPath = Path().apply {
            moveTo(centerX - 10f * s, cy - 16f * s)
            quadraticTo(
                centerX - 28f * s - stride * 8f * s,
                cy - 4f * s,
                centerX - 20f * s + stride * 10f * s,
                cy + 14f * s
            )
            lineTo(centerX - 10f * s + stride * 6f * s, cy + 12f * s)
            close()
        }
        drawPath(scarfPath, color = gamchaColor)
        drawPath(scarfPath, color = Color.White.copy(alpha = 0.45f), style = Stroke(width = 2.2f * s))

        // Running Legs (animated stride)
        val skinColor = Color(0xFFD99B66)
        val leftFootY = cy + 16f * s + stride * 7f * s
        val rightFootY = cy + 16f * s - stride * 7f * s
        drawLine(skinColor, Offset(centerX - 7f * s, cy + 4f * s), Offset(centerX - 9f * s, leftFootY), strokeWidth = 6f * s, cap = StrokeCap.Round)
        drawLine(skinColor, Offset(centerX + 7f * s, cy + 4f * s), Offset(centerX + 9f * s, rightFootY), strokeWidth = 6f * s, cap = StrokeCap.Round)
        // Flip-flop sandals
        drawOval(Color(0xFF0F172A), Offset(centerX - 14f * s, leftFootY - 2f * s), Size(10f * s, 6f * s))
        drawOval(Color(0xFF0F172A), Offset(centerX + 4f * s, rightFootY - 2f * s), Size(10f * s, 6f * s))

        // Flapping Checkered Lungi (Trapezoid skirt that flares dynamically!)
        val lungiPrimary = Color(style.lungiPrimaryHex)
        val lungiStripe = Color(style.lungiStripeHex)
        val flare = 4f * s * kotlin.math.abs(stride)
        val lungiPath = Path().apply {
            moveTo(centerX - 13f * s, cy - 4f * s)
            lineTo(centerX + 13f * s, cy - 4f * s)
            lineTo(centerX + 18f * s + flare, cy + 14f * s)
            lineTo(centerX - 18f * s - flare, cy + 14f * s)
            close()
        }
        drawPath(lungiPath, color = lungiPrimary)
        // Lungi check stripes
        drawLine(lungiStripe, Offset(centerX - 15f * s, cy + 5f * s), Offset(centerX + 15f * s, cy + 5f * s), strokeWidth = 3f * s)
        drawLine(lungiStripe, Offset(centerX, cy - 4f * s), Offset(centerX, cy + 14f * s), strokeWidth = 2.5f * s)
        // Knot at waist
        drawCircle(lungiPrimary, radius = 5.5f * s, center = Offset(centerX, cy - 4f * s))

        // White Genji / Vest Torso
        drawRoundRect(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(centerX - 13f * s, cy - 22f * s),
            size = Size(26f * s, 19f * s),
            cornerRadius = CornerRadius(8f * s, 8f * s)
        )
        // Gamcha draped over shoulder
        drawLine(gamchaColor, Offset(centerX - 11f * s, cy - 21f * s), Offset(centerX + 9f * s, cy - 6f * s), strokeWidth = 5f * s, cap = StrokeCap.Round)

        // Pumping Cartoon Arms
        drawLine(skinColor, Offset(centerX - 13f * s, cy - 17f * s), Offset(centerX - 22f * s, cy - 8f * s - stride * 8f * s), strokeWidth = 5.5f * s, cap = StrokeCap.Round)
        drawLine(skinColor, Offset(centerX + 13f * s, cy - 17f * s), Offset(centerX + 22f * s, cy - 8f * s + stride * 8f * s), strokeWidth = 5.5f * s, cap = StrokeCap.Round)

        // Funny Head + Gamcha Headband + Expressive Eyes
        drawCircle(skinColor, radius = 12.5f * s, center = Offset(centerX, cy - 33f * s))
        // Hair tuft & Gamcha headband tied around head!
        drawArc(
            color = gamchaColor,
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(centerX - 12.5f * s, cy - 45.5f * s),
            size = Size(25f * s, 25f * s),
            style = Stroke(width = 5f * s)
        )
        // Cute knotted gamcha ear tails sticking out!
        drawLine(gamchaColor, Offset(centerX + 11f * s, cy - 38f * s), Offset(centerX + 19f * s, cy - 43f * s + stride * 3f * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
        // Fluffy hair bangs / funny back of head look
        drawCircle(Color(0xFF1E293B), radius = 4f * s, center = Offset(centerX - 9f * s, cy - 35f * s))
        drawCircle(Color(0xFF1E293B), radius = 4f * s, center = Offset(centerX + 9f * s, cy - 35f * s))
    }
}

/**
 * Hilarious Chasing Guard Mama (whistle-blowing comedy security guard chasing Chacha!)
 */
fun DrawScope.drawGuardMamaChaser(
    centerX: Float,
    baseY: Float,
    scale: Float,
    runPhase: Float
) {
    val s = scale
    val stride = sin(runPhase * 2.2f * Math.PI).toFloat()
    val bob = kotlin.math.abs(cos(runPhase * 2.2f * Math.PI).toFloat()) * 4f * s
    val cy = baseY - bob

    // Shadow
    drawOval(Color.Black.copy(alpha = 0.3f), Offset(centerX - 24f * s, baseY + 12f * s), Size(48f * s, 12f * s))

    // Khaki Uniform Legs
    drawLine(Color(0xFF78350F), Offset(centerX - 7f * s, cy + 4f * s), Offset(centerX - 9f * s, cy + 16f * s - stride * 7f * s), strokeWidth = 6.5f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFF78350F), Offset(centerX + 7f * s, cy + 4f * s), Offset(centerX + 9f * s, cy + 16f * s + stride * 7f * s), strokeWidth = 6.5f * s, cap = StrokeCap.Round)

    // Big Round Comedy Belly Uniform
    drawRoundRect(
        color = Color(0xFFD97706),
        topLeft = Offset(centerX - 16f * s, cy - 20f * s),
        size = Size(32f * s, 26f * s),
        cornerRadius = CornerRadius(12f * s, 12f * s)
    )
    // Belt + Gold Buckle
    drawLine(Color(0xFF1E293B), Offset(centerX - 16f * s, cy - 2f * s), Offset(centerX + 16f * s, cy - 2f * s), strokeWidth = 4f * s)
    drawRect(Color(0xFFFACC15), Offset(centerX - 4f * s, cy - 4.5f * s), Size(8f * s, 5f * s))

    // Waving Stick / Whistle Arm
    val waveY = cy - 22f * s + stride * 8f * s
    drawLine(Color(0xFFD97706), Offset(centerX + 15f * s, cy - 14f * s), Offset(centerX + 24f * s, waveY), strokeWidth = 5.5f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFF92400E), Offset(centerX + 24f * s, waveY), Offset(centerX + 30f * s, waveY - 14f * s), strokeWidth = 4f * s, cap = StrokeCap.Round)

    // Head + Guard Cap
    drawCircle(Color(0xFFD99B66), radius = 12f * s, center = Offset(centerX, cy - 31f * s))
    drawRoundRect(Color(0xFF1E3A8A), Offset(centerX - 13f * s, cy - 43f * s), Size(26f * s, 10f * s), CornerRadius(6f * s, 6f * s))
    drawCircle(Color(0xFFFACC15), radius = 2.5f * s, center = Offset(centerX, cy - 38f * s))

    // Whistle sound waves VFX!
    val ringAlpha = (0.65f * kotlin.math.abs(stride)).coerceIn(0.15f, 0.7f)
    drawCircle(Color(0xFFFACC15).copy(alpha = ringAlpha), radius = (14f + kotlin.math.abs(stride) * 10f) * s, center = Offset(centerX - 14f * s, cy - 32f * s), style = Stroke(width = 2f * s))
}

/**
 * Real-Time Particle VFX Engine for Compose Canvas!
 */
data class VfxParticle(
    val xFraction: Float,   // 0..1 across road width
    val yFraction: Float,   // 0..1 down road height
    val vx: Float,
    val vy: Float,
    val life: Float,        // 1f -> 0f
    val sizeDp: Float,
    val colorHex: Long
)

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
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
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
            .clickable(interactionSource = interactionSource, indication = null, enabled = enabled, onClick = onClick),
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
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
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
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing))
    }

    val p = progress.value
    if (p < 0.99f) {
        val alpha = if (p < 0.65f) 1f else ((1f - p) / 0.35f).coerceIn(0f, 1f)
        val translateY = -p * 48f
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
        animationSpec = infiniteRepeatable(tween(durationMs, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_scale"
    )
    return scale
}

@Composable
fun rememberWiggleDegrees(amplitude: Float = 8f, durationMs: Int = 220): Float {
    val infinite = rememberInfiniteTransition(label = "wiggle_transition")
    val angle by infinite.animateFloat(
        initialValue = -amplitude,
        targetValue = amplitude,
        animationSpec = infiniteRepeatable(tween(durationMs, easing = FastOutSlowInEasing), RepeatMode.Reverse),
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
        val palette = listOf(Color(0xFFFACC15), Color(0xFF38BDF8), Color(0xFF10B981), Color(0xFFEC4899), Color(0xFFA855F7), Color(0xFFF97316))
        List(48) {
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
    LaunchedEffect(Unit) { anim.animateTo(1f, animationSpec = tween(2800, easing = LinearEasing)) }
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
                    drawRect(color = p.color.copy(alpha = alpha), topLeft = Offset(x - sz / 2f, y - sz / 3f), size = Size(sz, sz * 0.6f))
                }
            }
        }
    }
}
