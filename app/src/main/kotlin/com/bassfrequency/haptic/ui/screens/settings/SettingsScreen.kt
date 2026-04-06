package com.bassfrequency.haptic.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bassfrequency.haptic.BuildConfig
import com.bassfrequency.haptic.R
import com.bassfrequency.haptic.domain.model.HapticMode

@Composable
fun SettingsScreen(
    onNavigateToSubscription: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        Spacer(Modifier.height(24.dp))

        // ── Haptic Mode ─────────────────────────────────────────────────────
        SettingsSection(title = stringResource(R.string.settings_haptic_mode)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HapticMode.entries.forEach { mode ->
                    FilterChip(
                        selected = uiState.hapticMode == mode,
                        onClick = { viewModel.setHapticMode(mode) },
                        label = { Text(mode.label) },
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── App Theme ────────────────────────────────────────────────────────
        SettingsSection(title = stringResource(R.string.settings_theme)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTheme.entries.forEach { theme ->
                    FilterChip(
                        selected = uiState.appTheme == theme,
                        onClick = { viewModel.setTheme(theme) },
                        label = { Text(theme.label) },
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Subscription ──────────────────────────────────────────────────────
        SettingsSection(title = stringResource(R.string.settings_subscription)) {
            if (uiState.isPremium) {
                SettingsRow(
                    icon = Icons.Default.Star,
                    label = stringResource(R.string.settings_premium_active),
                    onClick = null,
                )
            } else {
                Button(
                    onClick = onNavigateToSubscription,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Default.Star, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_upgrade))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── About ─────────────────────────────────────────────────────────────
        SettingsSection(title = stringResource(R.string.settings_about)) {
            SettingsRow(Icons.Default.Info, "${stringResource(R.string.settings_version)} ${BuildConfig.VERSION_NAME}", null)
            SettingsRow(Icons.Default.PrivacyTip, stringResource(R.string.settings_privacy), onClick = {})
            SettingsRow(Icons.Default.Description, stringResource(R.string.settings_terms), onClick = {})
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = androidx.compose.ui.unit.TextUnit(2f, androidx.compose.ui.unit.TextUnitType.Sp),
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, label: String, onClick: (() -> Unit)?) {
    val modifier = if (onClick != null) Modifier.fillMaxWidth() else Modifier.fillMaxWidth()
    Row(
        modifier = modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f))
        if (onClick != null) {
            Icon(Icons.Default.ChevronRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
