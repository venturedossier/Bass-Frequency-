package com.bassfrequency.haptic.data.audio

import com.bassfrequency.haptic.domain.model.FrequencyBand

/**
 * Maps a raw FFT magnitude spectrum to the six equalizer [FrequencyBand] objects.
 *
 * For each band, the average magnitude of all FFT bins within [minHz, maxHz] is computed
 * and stored in [FrequencyBand.magnitude].
 */
class FrequencyBandMapper(
    private val bufferSize: Int = 2048,
    private val sampleRate: Int = 44100,
) {
    /** Convert a frequency in Hz to the nearest FFT bin index. */
    private fun hzToBin(hz: Int): Int =
        (hz.toLong() * bufferSize / sampleRate).toInt().coerceIn(0, bufferSize / 2 - 1)

    /**
     * Apply FFT magnitudes to the given band list and return updated copies.
     *
     * @param bands      Current list of [FrequencyBand] (with user intensities).
     * @param magnitudes Normalized FFT magnitude array of length [bufferSize] / 2.
     */
    fun map(bands: List<FrequencyBand>, magnitudes: FloatArray): List<FrequencyBand> {
        return bands.map { band ->
            val lowBin = hzToBin(band.minHz).coerceAtLeast(0)
            val highBin = hzToBin(band.maxHz).coerceAtMost(magnitudes.size - 1)

            val avg = if (highBin >= lowBin && magnitudes.isNotEmpty()) {
                magnitudes.slice(lowBin..highBin).average().toFloat()
            } else 0f

            band.copy(magnitude = avg.coerceIn(0f, 1f))
        }
    }
}
