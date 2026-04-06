package com.bassfrequency.haptic.data.haptic

import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.model.HapticMode
import com.bassfrequency.haptic.domain.model.HapticPattern

/**
 * Converts real-time frequency band magnitudes into a [HapticPattern].
 *
 * Strategy:
 *  - Bass energy (sub-bass + bass + low-mid) drives amplitude.
 *  - Treble energy (high-mid + presence + brilliance) shortens pulse duration for a "crisp" feel.
 *  - The [HapticMode] scales the final amplitude.
 */
class HapticPatternBuilder {

    fun build(bands: List<FrequencyBand>, mode: HapticMode): HapticPattern {
        if (bands.isEmpty()) return HapticPattern.SILENT

        val bassBands = bands.filter { it.isBass }
        val trebleBands = bands.filter { it.isTreble }

        val bassEnergy = if (bassBands.isEmpty()) 0f
        else bassBands.sumOf { it.effectiveMagnitude.toDouble() }.toFloat() / bassBands.size

        val trebleEnergy = if (trebleBands.isEmpty()) 0f
        else trebleBands.sumOf { it.effectiveMagnitude.toDouble() }.toFloat() / trebleBands.size

        // Combined energy: bass is weighted more heavily for haptic impact
        val combinedEnergy = (bassEnergy * 0.70f + trebleEnergy * 0.30f)
            .coerceIn(0f, 1f)

        // Below threshold → no vibration (avoids constant low-level buzz)
        if (combinedEnergy < ENERGY_THRESHOLD) return HapticPattern.SILENT

        // Amplitude: 0..255 scaled by mode
        val rawAmplitude = (combinedEnergy * 255f * mode.amplitudeScale).toInt()
            .coerceIn(1, 255)

        // Duration: bass-dominant = long pulse; treble-dominant = short crisp tap
        val dominanceRatio = if (bassEnergy + trebleEnergy > 0f)
            bassEnergy / (bassEnergy + trebleEnergy) else 0.5f
        val durationMs = lerp(MIN_DURATION_MS, MAX_DURATION_MS, dominanceRatio)

        return HapticPattern(durationMs = durationMs, amplitude = rawAmplitude)
    }

    private fun lerp(min: Long, max: Long, t: Float): Long =
        (min + (max - min) * t.coerceIn(0f, 1f)).toLong()

    companion object {
        private const val ENERGY_THRESHOLD = 0.05f
        private const val MIN_DURATION_MS = 20L   // treble-dominant short tap
        private const val MAX_DURATION_MS = 100L  // bass-dominant long pulse
    }
}
