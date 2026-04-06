package com.bassfrequency.haptic.domain.repository

import com.bassfrequency.haptic.domain.model.FrequencyBand
import kotlinx.coroutines.flow.Flow

interface AudioRepository {
    /** Emits the latest list of frequency bands with updated magnitudes. */
    val bandMagnitudes: Flow<List<FrequencyBand>>

    /** Start capturing + analyzing audio from the microphone. */
    suspend fun startMicrophoneCapture()

    /** Stop capturing audio. */
    fun stopCapture()

    /** Feed raw FFT data from Spotify's Visualizer API. */
    fun onVisualizerFftData(fft: ByteArray)
}
