package com.nurodash.braingame.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurodash.braingame.R
import com.nurodash.braingame.domain.GameMode
import com.nurodash.braingame.domain.LungiStyle
import com.nurodash.braingame.domain.PlayerProgress
import com.nurodash.braingame.ui.components.BouncyGradientCard
import com.nurodash.braingame.ui.components.drawLungiChachaCharacter
import com.nurodash.braingame.ui.components.rememberPulseScale
import com.nurodash.braingame.ui.descRes
import com.nurodash.braingame.ui.theme.BrandEmerald
import com.nurodash.braingame.ui.theme.BrandGold
import com.nurodash.braingame.ui.theme.BrandOrange
import com.nurodash.braingame.ui.theme.BrandViolet
import com.nurodash.braingame.ui.titleRes
import com.nurodash.braingame.ui.tr

@Composable
fun HomeScreen(
    progress: PlayerProgress,
    todayIso: String,
    onSelectMode: (GameMode) -> Unit,
    onStartDaily: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dailyCompleted = progress.lastDailyDate == todayIso
    val pulse = rememberPulseScale(0.985f, 1.015f, 1200)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Compact Profile Bar (Level, XP, Streak, Free Coins)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = progress.selectedRide.emoji, fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = tr(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${tr(R.string.home_level_fmt, progress.level)} • ${tr(R.string.home_xp_fmt, progress.xpInCurrentLevel, progress.xpRequiredForNextLevel)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = BrandOrange.copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
                                Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(text = "${progress.dailyStreak}", style = MaterialTheme.typography.labelLarge, color = BrandOrange)
                                }
                            }
                            Surface(color = BrandGold.copy(alpha = 0.18f), shape = RoundedCornerShape(999.dp)) {
                                Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Stars, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(text = tr(R.string.home_coins_fmt, progress.coins), style = MaterialTheme.typography.labelLarge, color = Color(0xFFD97706))
                                }
                            }
                        }
                    }

                    val xpFraction = (progress.xpInCurrentLevel.toFloat() /
                        progress.xpRequiredForNextLevel.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { xpFraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }

        // Crisp Badge Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr(R.string.home_hero_badge),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(color = BrandGold.copy(alpha = 0.2f), shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = tr(R.string.home_stars_fmt, progress.totalStarsAll, 30),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // HERO GAME 1: LUNGI CHASE (SUBWAY-STYLE CHASE WITH CUSTOM DRAWN CHACHA!)
        item {
            HeroGameBannerCard(
                mode = GameMode.LUNGI_RUN,
                selectedLungi = progress.selectedLungi,
                customEmoji = null,
                starsEarned = progress.totalStarsFor(GameMode.LUNGI_RUN),
                bestScore = progress.bestScores[GameMode.LUNGI_RUN] ?: 0,
                pulse = pulse,
                onClick = { onSelectMode(GameMode.LUNGI_RUN) }
            )
        }

        // HERO GAME 2: CRAZY TURBO RICKSHAW RACE!
        item {
            HeroGameBannerCard(
                mode = GameMode.CRAZY_RACE,
                selectedLungi = progress.selectedLungi,
                customEmoji = progress.selectedRide.emoji,
                starsEarned = progress.totalStarsFor(GameMode.CRAZY_RACE),
                bestScore = progress.bestScores[GameMode.CRAZY_RACE] ?: 0,
                pulse = 1f,
                onClick = { onSelectMode(GameMode.CRAZY_RACE) }
            )
        }

        // Compact Daily Challenge + 7-Day Streak Row
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "📅 ${tr(R.string.home_daily_title)}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = tr(R.string.home_daily_sub, todayIso),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onStartDaily,
                            colors = ButtonDefaults.buttonColors(containerColor = if (dailyCompleted) BrandEmerald else BrandViolet),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            if (dailyCompleted) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = if (dailyCompleted) tr(R.string.home_daily_done) else tr(R.string.home_daily_play),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    val activeDays = (progress.dailyStreak % 7).let { rem -> if (progress.dailyStreak > 0 && rem == 0) 7 else rem }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (day in 1..7) {
                            val lit = day <= activeDays
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (lit) BrandOrange.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 5.dp)) {
                                    Text(text = if (lit) "🔥" else "○", fontSize = 12.sp)
                                    Text(
                                        text = "D$day",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (lit) BrandOrange else MaterialTheme.colorScheme.onSurfaceVariant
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
private fun HeroGameBannerCard(
    mode: GameMode,
    selectedLungi: LungiStyle,
    customEmoji: String?,
    starsEarned: Int,
    bestScore: Int,
    pulse: Float,
    onClick: () -> Unit
) {
    BouncyGradientCard(
        colors = listOf(Color(mode.accentHex), Color(mode.secondaryHex)),
        onClick = onClick,
        cornerRadius = 22.dp,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            }
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (mode == GameMode.LUNGI_RUN) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawLungiChachaCharacter(
                                    centerX = size.width * 0.5f,
                                    baseY = size.height * 0.72f,
                                    scale = 1.05f,
                                    runPhase = 0.2f,
                                    jumpHeightPx = 0f,
                                    style = selectedLungi,
                                    isTurbo = false,
                                    isStumbled = false
                                )
                            }
                        } else {
                            Text(text = customEmoji ?: mode.emoji, fontSize = 36.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = tr(mode.titleRes()), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tr(mode.descRes()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 2
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = Color.Black.copy(alpha = 0.24f), shape = RoundedCornerShape(999.dp)) {
                        Text(
                            text = tr(R.string.home_stars_fmt, starsEarned, 15),
                            color = BrandGold,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(color = Color.Black.copy(alpha = 0.24f), shape = RoundedCornerShape(999.dp)) {
                        Text(
                            text = tr(R.string.home_best_fmt, bestScore),
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(color = Color.White, shape = RoundedCornerShape(999.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr(R.string.home_play_now),
                            color = Color(mode.accentHex),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color(mode.accentHex),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
