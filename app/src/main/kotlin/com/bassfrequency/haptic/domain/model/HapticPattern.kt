package com.bassfrequency.haptic.domain.model

/**
 * Describes a single haptic event derived from the current frequency analysis.
 *
 * @param durationMs  How long the vibration lasts in milliseconds.
 * @param amplitude   Vibration strength [1, 255]. 0 means no vibration.
 */
data class HapticPattern(
    val durationMs: Long,
    val amplitude: Int,
) {
    companion object {
        val SILENT = HapticPattern(durationMs = 0L, amplitude = 0)
    }
}

/**
 * Named presets that pre-configure all six band intensities.
 */
enum class HapticPreset(
    val label: String,
    /** Band intensities in order: sub-bass, bass, low-mid, high-mid, presence, brilliance */
    val bandIntensities: List<Float>
) {
    CLUB(
        label = "Club",
        bandIntensities = listOf(1.0f, 0.9f, 0.7f, 0.4f, 0.3f, 0.2f)
    ),
    CONCERT(
        label = "Concert",
        bandIntensities = listOf(0.9f, 0.9f, 0.8f, 0.7f, 0.6f, 0.5f)
    ),
    CHILL(
        label = "Chill",
        bandIntensities = listOf(0.5f, 0.6f, 0.5f, 0.4f, 0.3f, 0.2f)
    ),
    CUSTOM(
        label = "Custom",
        bandIntensities = listOf(0.75f, 0.75f, 0.75f, 0.75f, 0.75f, 0.75f)
    );
}

/**
 * Broad haptic mode that scales the master output amplitude.
 */
enum class HapticMode(val label: String, val amplitudeScale: Float) {
    SUBTLE("Subtle", 0.4f),
    STRONG("Strong", 0.75f),
    INTENSE("Intense", 1.0f),
}
