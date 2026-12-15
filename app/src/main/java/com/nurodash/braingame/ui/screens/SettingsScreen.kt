package com.nurodash.braingame.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nurodash.braingame.R
import com.nurodash.braingame.domain.AppLanguage
import com.nurodash.braingame.domain.AppThemeMode
import com.nurodash.braingame.domain.PlayerProgress
import com.nurodash.braingame.ui.theme.BrandRose
import com.nurodash.braingame.ui.tr

@Composable
fun SettingsScreen(
    progress: PlayerProgress,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onConfirmReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = tr(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium
            )
        }

        // Theme selection
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = tr(R.string.settings_theme), style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = progress.themeMode == AppThemeMode.SYSTEM,
                            onClick = { onSelectTheme(AppThemeMode.SYSTEM) },
                            label = { Text(tr(R.string.theme_system)) }
                        )
                        FilterChip(
                            selected = progress.themeMode == AppThemeMode.LIGHT,
                            onClick = { onSelectTheme(AppThemeMode.LIGHT) },
                            label = { Text(tr(R.string.theme_light)) }
                        )
                        FilterChip(
                            selected = progress.themeMode == AppThemeMode.DARK,
                            onClick = { onSelectTheme(AppThemeMode.DARK) },
                            label = { Text(tr(R.string.theme_dark)) }
                        )
                    }
                }
            }
        }

        // Language selection (instant EN / BN toggle)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = tr(R.string.settings_language), style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = progress.language == AppLanguage.ENGLISH,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            label = { Text(tr(R.string.lang_en)) }
                        )
                        FilterChip(
                            selected = progress.language == AppLanguage.BENGALI,
                            onClick = { onSelectLanguage(AppLanguage.BENGALI) },
                            label = { Text(tr(R.string.lang_bn)) }
                        )
                    }
                }
            }
        }

        // Sound & Haptics switches
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingSwitchRow(
                        title = tr(R.string.settings_sound),
                        subtitle = tr(R.string.settings_sound_sub),
                        checked = progress.soundEnabled,
                        onCheckedChange = onToggleSound
                    )
                    SettingSwitchRow(
                        title = tr(R.string.settings_haptics),
                        subtitle = tr(R.string.settings_haptics_sub),
                        checked = progress.hapticsEnabled,
                        onCheckedChange = onToggleHaptics
                    )
                }
            }
        }

        // Privacy info card
        item {
            Card(
                onClick = { showPrivacyDialog = true },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(text = tr(R.string.settings_privacy_title), style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tr(R.string.settings_privacy_sub),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Reset progress card
        item {
            Card(
                onClick = { showResetDialog = true },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandRose.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = tr(R.string.settings_reset),
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandRose
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tr(R.string.settings_reset_sub),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(tr(R.string.privacy_dialog_title)) },
            text = { Text(tr(R.string.privacy_dialog_body)) },
            confirmButton = {
                Button(onClick = { showPrivacyDialog = false }) {
                    Text(tr(R.string.dialog_ok))
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(tr(R.string.reset_dialog_title)) },
            text = { Text(tr(R.string.reset_dialog_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onConfirmReset()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandRose)
                ) {
                    Text(tr(R.string.dialog_confirm_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(tr(R.string.dialog_cancel))
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
