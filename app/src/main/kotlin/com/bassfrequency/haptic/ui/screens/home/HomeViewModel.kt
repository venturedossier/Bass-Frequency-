package com.bassfrequency.haptic.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bassfrequency.haptic.domain.model.AudioSource
import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.model.HapticMode
import com.bassfrequency.haptic.domain.usecase.MapFrequencyToHapticUseCase
import com.bassfrequency.haptic.domain.usecase.StartAudioAnalysisUseCase
import com.bassfrequency.haptic.domain.usecase.StopAudioAnalysisUseCase
import com.bassfrequency.haptic.domain.repository.AudioRepository
import com.bassfrequency.haptic.domain.repository.HapticRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val bands: List<FrequencyBand> = FrequencyBand.defaults(),
    val isHapticEnabled: Boolean = false,
    val audioSource: AudioSource = AudioSource.MICROPHONE,
    val hapticMode: HapticMode = HapticMode.STRONG,
    val isHapticSupported: Boolean = true,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val audioRepository: AudioRepository,
    private val hapticRepository: HapticRepository,
    private val startAudio: StartAudioAnalysisUseCase,
    private val stopAudio: StopAudioAnalysisUseCase,
    private val mapToHaptic: MapFrequencyToHapticUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(
        isHapticSupported = hapticRepository.isHapticSupported
    ))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Forward real-time band updates to UI
        viewModelScope.launch {
            audioRepository.bandMagnitudes.collect { bands ->
                _uiState.update { it.copy(bands = bands) }
                if (_uiState.value.isHapticEnabled) {
                    mapToHaptic(bands, _uiState.value.hapticMode)
                }
            }
        }
        // Load persisted haptic mode
        viewModelScope.launch {
            val mode = hapticRepository.loadHapticMode()
            val bands = hapticRepository.loadBands()
            _uiState.update { it.copy(hapticMode = mode, bands = bands) }
        }
    }

    fun toggleHaptic() {
        val enabled = !_uiState.value.isHapticEnabled
        _uiState.update { it.copy(isHapticEnabled = enabled) }
        if (!enabled) hapticRepository.cancel()
    }

    fun setAudioSource(source: AudioSource) {
        if (_uiState.value.audioSource == source) return
        _uiState.update { it.copy(audioSource = source) }
        if (source == AudioSource.MICROPHONE) startMicCapture()
        else stopAudio()
    }

    fun startMicCapture() {
        viewModelScope.launch { startAudio() }
    }

    fun stopCapture() {
        stopAudio()
        hapticRepository.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        stopCapture()
    }
}
