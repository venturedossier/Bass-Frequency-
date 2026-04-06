package com.bassfrequency.haptic.domain.model

/**
 * Represents a single frequency band in the haptic equalizer.
 *
 * @param id         Unique identifier for this band.
 * @param label      Human-readable name (e.g. "Sub-bass").
 * @param minHz      Lower bound of the frequency range.
 * @param maxHz      Upper bound of the frequency range.
 * @param intensity  User-set gain multiplier [0.0, 1.0].
 * @param magnitude  Real-time normalized FFT magnitude [0.0, 1.0]; updated by the audio pipeline.
 * @param isBass     True for sub-bass / bass / low-mid bands.
 */
data class FrequencyBand(
    val id: Int,
    val label: String,
    val minHz: Int,
    val maxHz: Int,
    val intensity: Float = 0.75f,
    val magnitude: Float = 0f,
    val isBass: Boolean,
) {
    val isTreble: Boolean get() = !isBass

    /** Effective magnitude after applying user intensity. */
    val effectiveMagnitude: Float get() = (magnitude * intensity).coerceIn(0f, 1f)

    companion object {
        /** Factory: the six default equalizer bands. */
        fun defaults(): List<FrequencyBand> = listOf(
            FrequencyBand(0, "Sub-bass",   20,    60,   isBass = true),
            FrequencyBand(1, "Bass",       60,   250,   isBass = true),
            FrequencyBand(2, "Low-mid",   250,   500,   isBass = true),
            FrequencyBand(3, "High-mid", 2000,  4000,   isBass = false),
            FrequencyBand(4, "Presence", 4000,  6000,   isBass = false),
            FrequencyBand(5, "Brilliance",6000, 20000,  isBass = false),
        )
    }
}
