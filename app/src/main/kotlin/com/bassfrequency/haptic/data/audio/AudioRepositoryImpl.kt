package com.bassfrequency.haptic.data.audio

import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.repository.AudioRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRepositoryImpl @Inject constructor(
    private val microphoneCapture: MicrophoneCapture,
    private val fftProcessor: FFTProcessor,
    private val bandMapper: FrequencyBandMapper,
) : AudioRepository {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val _bandMagnitudes = MutableStateFlow(FrequencyBand.defaults())
    override val bandMagnitudes: Flow<List<FrequencyBand>> = _bandMagnitudes.asStateFlow()

    private var captureJob: kotlinx.coroutines.Job? = null

    override suspend fun startMicrophoneCapture() {
        captureJob?.cancel()
        captureJob = scope.launch {
            microphoneCapture.pcmFlow().collect { pcm ->
                val magnitudes = fftProcessor.process(pcm)
                val updated = bandMapper.map(_bandMagnitudes.value, magnitudes)
                _bandMagnitudes.value = updated
            }
        }
    }

    override fun stopCapture() {
        captureJob?.cancel()
        captureJob = null
        // Reset band magnitudes to zero when stopped
        _bandMagnitudes.value = _bandMagnitudes.value.map { it.copy(magnitude = 0f) }
    }

    override fun onVisualizerFftData(fft: ByteArray) {
        val magnitudes = fftProcessor.processVisualizerFft(fft)
        _bandMagnitudes.value = bandMapper.map(_bandMagnitudes.value, magnitudes)
    }
}
