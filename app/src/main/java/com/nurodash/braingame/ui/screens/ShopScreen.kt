package com.nurodash.braingame.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurodash.braingame.R
import com.nurodash.braingame.domain.AccentPalette
import com.nurodash.braingame.domain.AvatarBadge
import com.nurodash.braingame.domain.PlayerProgress
import com.nurodash.braingame.ui.nameRes
import com.nurodash.braingame.ui.theme.BrandEmerald
import com.nurodash.braingame.ui.theme.BrandGold
import com.nurodash.braingame.ui.tr

@Composable
fun ShopScreen(
    progress: PlayerProgress,
    onSelectAvatar: (AvatarBadge) -> Unit,
    onSelectPalette: (AccentPalette) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = tr(R.string.shop_title), style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = tr(R.string.shop_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = BrandGold.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stars,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${progress.coins}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFD97706)
                        )
                    }
                }
            }
        }

        // Player Avatars section
        item {
            Text(text = tr(R.string.shop_avatars_header), style = MaterialTheme.typography.titleLarge)
        }

        items(AvatarBadge.entries.size) { idx ->
            val avatar = AvatarBadge.entries[idx]
            val unlocked = avatar in progress.unlockedAvatars
            val equipped = progress.selectedAvatar == avatar
            val canAfford = progress.coins >= avatar.cost

            Card(
                shape = RoundedCornerShape(16.dp),
                border = if (equipped) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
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
                            Text(text = avatar.emoji, fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = tr(avatar.nameRes()), style = MaterialTheme.typography.titleMedium)
                            if (!unlocked && !canAfford) {
                                Text(
                                    text = tr(R.string.shop_need_coins),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onSelectAvatar(avatar) },
                        enabled = !equipped && (unlocked || canAfford),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                equipped -> BrandEmerald
                                unlocked -> MaterialTheme.colorScheme.primary
                                else -> Color(0xFFD97706)
                            }
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = when {
                                equipped -> tr(R.string.shop_equipped)
                                unlocked -> tr(R.string.shop_equip)
                                else -> tr(R.string.shop_unlock_fmt, avatar.cost)
                            }
                        )
                    }
                }
            }
        }

        // Accent Palettes section
        item {
            Text(
                text = tr(R.string.shop_palettes_header),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(AccentPalette.entries.size) { idx ->
            val palette = AccentPalette.entries[idx]
            val unlocked = palette in progress.unlockedPalettes
            val equipped = progress.selectedPalette == palette
            val canAfford = progress.coins >= palette.cost

            Card(
                shape = RoundedCornerShape(16.dp),
                border = if (equipped) BorderStroke(2.dp, Color(palette.primaryHex)) else null,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(palette.primaryHex), Color(palette.secondaryHex))
                                    )
                                )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = tr(palette.nameRes()), style = MaterialTheme.typography.titleMedium)
                            if (!unlocked && !canAfford) {
                                Text(
                                    text = tr(R.string.shop_need_coins),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onSelectPalette(palette) },
                        enabled = !equipped && (unlocked || canAfford),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                equipped -> BrandEmerald
                                unlocked -> Color(palette.primaryHex)
                                else -> Color(0xFFD97706)
                            }
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = when {
                                equipped -> tr(R.string.shop_equipped)
                                unlocked -> tr(R.string.shop_equip)
                                else -> tr(R.string.shop_unlock_fmt, palette.cost)
                            }
                        )
                    }
                }
            }
        }
    }
}
