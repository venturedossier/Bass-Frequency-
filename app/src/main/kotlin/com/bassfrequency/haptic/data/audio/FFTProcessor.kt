package com.bassfrequency.haptic.data.audio

import org.jtransforms.fft.FloatFFT_1D
import kotlin.math.sqrt

/**
 * Converts a PCM audio buffer into a normalized magnitude spectrum using
 * a Hann-windowed real-valued FFT (JTransforms).
 *
 * @param bufferSize  Number of PCM samples per frame (must be a power of 2, e.g. 2048).
 * @param sampleRate  Audio sample rate in Hz (e.g. 44100).
 */
class FFTProcessor(
    private val bufferSize: Int = 2048,
    val sampleRate: Int = 44100,
) {
    private val fft = FloatFFT_1D(bufferSize.toLong())

    // Pre-computed Hann window coefficients to reduce spectral leakage
    private val hannWindow = FloatArray(bufferSize) { i ->
        (0.5f * (1.0 - Math.cos(2.0 * Math.PI * i / (bufferSize - 1)))).toFloat()
    }

    // Reusable workspace; avoids allocation on every frame
    private val workspace = FloatArray(bufferSize)

    /**
     * Process a raw PCM frame and return magnitude magnitudes for each FFT bin.
     *
     * @param pcm  Short array of [bufferSize] PCM samples (16-bit signed).
     * @return     FloatArray of length [bufferSize / 2] with normalized magnitudes [0, 1].
     */
    fun process(pcm: ShortArray): FloatArray {
        // Convert shorts to floats and apply Hann window
        val length = minOf(pcm.size, bufferSize)
        for (i in 0 until length) {
            workspace[i] = (pcm[i] / 32768f) * hannWindow[i]
        }
        // Zero-pad if the PCM buffer is smaller than the workspace
        if (length < bufferSize) {
            workspace.fill(0f, length, bufferSize)
        }

        fft.realForward(workspace)

        // Compute magnitude for each frequency bin (N/2 bins for real input)
        val halfSize = bufferSize / 2
        return FloatArray(halfSize) { bin ->
            val re = workspace[2 * bin]
            val im = if (bin == 0) 0f else workspace[2 * bin + 1]
            sqrt(re * re + im * im)
        }.also { mags ->
            normalize(mags)
        }
    }

    /**
     * Process FFT data already computed by Android's [android.media.audiofx.Visualizer].
     * The Visualizer delivers a compressed representation: value = 20 * log10(magnitude) + 128.
     */
    fun processVisualizerFft(fftData: ByteArray): FloatArray {
        val halfSize = fftData.size / 2
        return FloatArray(halfSize) { bin ->
            val raw = fftData[bin].toInt() and 0xFF
            // Reverse log compression to get linear magnitude
            val linearDb = (raw - 128).toFloat()
            val linear = Math.pow(10.0, (linearDb / 20.0)).toFloat()
            linear.coerceIn(0f, 1f)
        }.also { normalize(it) }
    }

    /** Frequency (Hz) for a given FFT bin index. */
    fun binToHz(bin: Int): Float = bin.toFloat() * sampleRate / bufferSize

    /** Closest bin index for a given frequency in Hz. */
    fun hzToBin(hz: Int): Int = (hz.toLong() * bufferSize / sampleRate).toInt()
        .coerceIn(0, bufferSize / 2 - 1)

    private fun normalize(magnitudes: FloatArray) {
        val max = magnitudes.max()
        if (max > 0f) {
            for (i in magnitudes.indices) magnitudes[i] /= max
        }
    }
}
