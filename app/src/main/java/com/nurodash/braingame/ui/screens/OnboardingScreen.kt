package com.nurodash.braingame.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurodash.braingame.R
import com.nurodash.braingame.domain.LungiStyle
import com.nurodash.braingame.ui.components.drawLungiChachaCharacter
import com.nurodash.braingame.ui.components.rememberPulseScale
import com.nurodash.braingame.ui.tr

private data class OnboardingPage(
    val emoji: String,
    val showChacha: Boolean,
    val titleRes: Int,
    val bodyRes: Int,
    val gradStart: Color,
    val gradEnd: Color
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pages = remember {
        listOf(
            OnboardingPage("🏃", true, R.string.onboarding_title_1, R.string.onboarding_body_1, Color(0xFF2563EB), Color(0xFF0EA5E9)),
            OnboardingPage("🛺", false, R.string.onboarding_title_2, R.string.onboarding_body_2, Color(0xFFF97316), Color(0xFFEF4444)),
            OnboardingPage("🛡️", false, R.string.onboarding_title_3, R.string.onboarding_body_3, Color(0xFF059669), Color(0xFF10B981))
        )
    }
    var pageIndex by remember { mutableIntStateOf(0) }
    val pulse = rememberPulseScale(0.95f, 1.06f, 900)

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onFinish) { Text(tr(R.string.onboarding_skip)) }
            }

            AnimatedContent(
                targetState = pages[pageIndex],
                transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.9f)) togetherWith fadeOut() },
                label = "onboarding_slide"
            ) { page ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .graphicsLayer {
                                scaleX = pulse
                                scaleY = pulse
                            }
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(page.gradStart, page.gradEnd))),
                        contentAlignment = Alignment.Center
                    ) {
                        if (page.showChacha) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawLungiChachaCharacter(
                                    centerX = size.width * 0.5f,
                                    baseY = size.height * 0.68f,
                                    scale = 2.0f,
                                    runPhase = 0.25f,
                                    jumpHeightPx = 0f,
                                    style = LungiStyle.CLASSIC,
                                    isTurbo = true,
                                    isStumbled = false
                                )
                            }
                        } else {
                            Text(text = page.emoji, fontSize = 58.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(26.dp))
                    Text(text = tr(page.titleRes), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = tr(page.bodyRes),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    pages.indices.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (idx == pageIndex) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .size(width = if (idx == pageIndex) 26.dp else 8.dp, height = 8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = { if (pageIndex < pages.lastIndex) pageIndex++ else onFinish() },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (pageIndex < pages.lastIndex) tr(R.string.onboarding_next) else tr(R.string.onboarding_start),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
