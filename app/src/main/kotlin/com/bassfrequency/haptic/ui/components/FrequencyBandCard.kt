package com.bassfrequency.haptic.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.ui.theme.*

/** Returns the accent color for a given band index. */
fun bandAccentColor(bandId: Int): Color = when (bandId) {
    0 -> SubBassColor
    1 -> BassColor
    2 -> LowMidColor
    3 -> HighMidColor
    4 -> PresenceColor
    5 -> BrillianceColor
    else -> CyanAccent
}

/**
 * A card containing the slider for one equalizer band.
 */
@Composable
fun FrequencyBandCard(
    band: FrequencyBand,
    onIntensityChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = bandAccentColor(band.id)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "${band.minHz} – ${band.maxHz} Hz",
                style = MaterialTheme.typography.labelSmall,
                color = accent.copy(alpha = 0.8f),
            )
            HapticIntensitySlider(
                label = band.label,
                value = band.intensity,
                accentColor = accent,
                onValueChange = onIntensityChange,
            )
        }
    }
}
