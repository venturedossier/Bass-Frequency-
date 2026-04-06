package com.bassfrequency.haptic.ui.screens.equalizer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bassfrequency.haptic.R
import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.model.HapticPreset
import com.bassfrequency.haptic.ui.components.FrequencyBandCard
import com.bassfrequency.haptic.ui.components.FrequencyVisualizer
import com.bassfrequency.haptic.ui.components.MasterIntensitySlider

@Composable
fun EqualizerScreen(
    viewModel: EqualizerViewModel = hiltViewModel(),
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
        // Title row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.eq_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            IconButton(onClick = { viewModel.resetToDefaults() }) {
                Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.eq_reset))
            }
        }

        Spacer(Modifier.height(12.dp))

        // Live visualizer
        FrequencyVisualizer(
            bands = uiState.bands,
            modifier = Modifier.fillMaxWidth().height(100.dp),
        )

        Spacer(Modifier.height(20.dp))

        // Master intensity
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(Modifier.padding(16.dp)) {
                MasterIntensitySlider(
                    value = uiState.masterIntensity,
                    onValueChange = viewModel::setMasterIntensity,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Preset chips
        PresetRow(selected = uiState.selectedPreset, onSelect = viewModel::applyPreset)

        Spacer(Modifier.height(20.dp))

        // Bass section
        SectionHeader(stringResource(R.string.eq_bass_section))
        Spacer(Modifier.height(8.dp))
        uiState.bands.filter { it.isBass }.forEach { band ->
            FrequencyBandCard(
                band = band,
                onIntensityChange = { viewModel.updateBandIntensity(band.id, it) },
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        Spacer(Modifier.height(12.dp))

        // Treble section
        SectionHeader(stringResource(R.string.eq_treble_section))
        Spacer(Modifier.height(8.dp))
        uiState.bands.filter { it.isTreble }.forEach { band ->
            FrequencyBandCard(
                band = band,
                onIntensityChange = { viewModel.updateBandIntensity(band.id, it) },
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        letterSpacing = androidx.compose.ui.unit.TextUnit(2f, androidx.compose.ui.unit.TextUnitType.Sp),
    )
}

@Composable
private fun PresetRow(selected: HapticPreset, onSelect: (HapticPreset) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HapticPreset.entries.forEach { preset ->
            FilterChip(
                selected = selected == preset,
                onClick = { onSelect(preset) },
                label = { Text(preset.label, style = MaterialTheme.typography.labelMedium) },
            )
        }
    }
}
