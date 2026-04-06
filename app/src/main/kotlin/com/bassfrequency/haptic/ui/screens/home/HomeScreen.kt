package com.bassfrequency.haptic.ui.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.bassfrequency.haptic.R
import com.bassfrequency.haptic.domain.model.AudioSource
import com.bassfrequency.haptic.ui.components.AudioPermissionRationale
import com.bassfrequency.haptic.ui.components.FrequencyVisualizer
import com.bassfrequency.haptic.ui.theme.CyanAccent
import com.bassfrequency.haptic.ui.theme.DeepPurple
import com.bassfrequency.haptic.core.permissions.rememberAudioPermissionState
import com.bassfrequency.haptic.core.permissions.isGranted
import com.bassfrequency.haptic.core.permissions.shouldShowRationale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val audioPermission = rememberAudioPermissionState()
    var showRationale by remember { mutableStateOf(false) }

    // Auto-start mic capture when permission is granted
    LaunchedEffect(audioPermission.isGranted, uiState.audioSource) {
        if (audioPermission.isGranted && uiState.audioSource == AudioSource.MICROPHONE) {
            viewModel.startMicCapture()
        }
    }

    if (showRationale) {
        AudioPermissionRationale(
            onGrant = { audioPermission.launchPermissionRequest(); showRationale = false },
            onDismiss = { showRationale = false },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))

        // Header
        Text(
            text = stringResource(R.string.app_name).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 4.sp,
        )

        Spacer(Modifier.height(24.dp))

        // Source selector pill
        SourceToggle(
            selected = uiState.audioSource,
            onSelect = { source ->
                if (source == AudioSource.MICROPHONE) {
                    if (!audioPermission.isGranted) {
                        if (audioPermission.shouldShowRationale) showRationale = true
                        else audioPermission.launchPermissionRequest()
                    } else {
                        viewModel.setAudioSource(source)
                    }
                } else {
                    viewModel.setAudioSource(source)
                }
            }
        )

        Spacer(Modifier.height(32.dp))

        // Real-time frequency visualizer
        FrequencyVisualizer(
            bands = uiState.bands,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
        )

        Spacer(Modifier.height(40.dp))

        // Central haptic toggle button with pulsing ring
        HapticToggleButton(
            enabled = uiState.isHapticEnabled,
            onClick = { viewModel.toggleHaptic() },
        )

        Spacer(Modifier.height(24.dp))

        if (!uiState.isHapticSupported) {
            Text(
                text = stringResource(R.string.error_vibrator_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }

        if (!audioPermission.isGranted && uiState.audioSource == AudioSource.MICROPHONE) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { audioPermission.launchPermissionRequest() }) {
                Icon(Icons.Default.Mic, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.perm_grant))
            }
        }
    }
}

@Composable
private fun HapticToggleButton(enabled: Boolean, onClick: () -> Unit) {
    val pulseAnim = rememberInfiniteTransition(label = "pulse")
    val pulseScale by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = if (enabled) 1.12f else 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "pulse_scale",
    )

    val buttonColor by animateColorAsState(
        targetValue = if (enabled) DeepPurple else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(400),
        label = "btn_color",
    )
    val textColor by animateColorAsState(
        targetValue = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(400),
        label = "text_color",
    )

    Box(contentAlignment = Alignment.Center) {
        // Outer glow ring when active
        if (enabled) {
            Box(
                modifier = Modifier
                    .size(168.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(DeepPurple.copy(alpha = 0.35f), Color.Transparent)
                        )
                    )
            )
        }

        // Main toggle circle
        Box(
            modifier = Modifier
                .size(148.dp)
                .clip(CircleShape)
                .background(buttonColor)
                .border(
                    width = if (enabled) 0.dp else 2.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = CircleShape,
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (enabled) "ON" else "OFF",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                letterSpacing = 4.sp,
            )
        }
    }
}

@Composable
private fun SourceToggle(
    selected: AudioSource,
    onSelect: (AudioSource) -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
    ) {
        AudioSource.entries.forEach { source ->
            val isSelected = selected == source
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                label = "pill_bg",
            )
            val fgColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                label = "pill_fg",
            )
            Row(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(bgColor)
                    .clickable { onSelect(source) }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (source == AudioSource.MICROPHONE) Icons.Default.Mic else Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(18.dp),
                )
                Text(source.label, color = fgColor, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
