package com.bassfrequency.haptic.ui.screens.equalizer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.model.HapticPreset
import com.bassfrequency.haptic.domain.repository.AudioRepository
import com.bassfrequency.haptic.domain.repository.HapticRepository
import com.bassfrequency.haptic.domain.usecase.UpdateFrequencyBandUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EqualizerUiState(
    val bands: List<FrequencyBand> = FrequencyBand.defaults(),
    val selectedPreset: HapticPreset = HapticPreset.CUSTOM,
    val masterIntensity: Float = 1.0f,
)

@HiltViewModel
class EqualizerViewModel @Inject constructor(
    private val audioRepository: AudioRepository,
    private val hapticRepository: HapticRepository,
    private val updateBand: UpdateFrequencyBandUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EqualizerUiState())
    val uiState: StateFlow<EqualizerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val bands = hapticRepository.loadBands()
            _uiState.update { it.copy(bands = bands) }
        }
        // Mirror real-time magnitudes into the equalizer bars
        viewModelScope.launch {
            audioRepository.bandMagnitudes.collect { liveBands ->
                _uiState.update { state ->
                    // Keep user intensity settings, only update magnitudes
                    val merged = state.bands.map { stateBand ->
                        val live = liveBands.find { it.id == stateBand.id }
                        stateBand.copy(magnitude = live?.magnitude ?: stateBand.magnitude)
                    }
                    state.copy(bands = merged)
                }
            }
        }
    }

    fun updateBandIntensity(bandId: Int, intensity: Float) {
        val updated = _uiState.value.bands.map { band ->
            if (band.id == bandId) band.copy(intensity = intensity) else band
        }
        _uiState.update { it.copy(bands = updated, selectedPreset = HapticPreset.CUSTOM) }
        viewModelScope.launch { updateBand(HapticPreset.CUSTOM, updated) }
    }

    fun applyPreset(preset: HapticPreset) {
        val updated = _uiState.value.bands.mapIndexed { index, band ->
            band.copy(intensity = preset.bandIntensities.getOrElse(index) { 0.75f })
        }
        _uiState.update { it.copy(bands = updated, selectedPreset = preset) }
        viewModelScope.launch { updateBand(preset, updated) }
    }

    fun setMasterIntensity(value: Float) {
        _uiState.update { it.copy(masterIntensity = value) }
    }

    fun resetToDefaults() {
        applyPreset(HapticPreset.CUSTOM)
    }
}
