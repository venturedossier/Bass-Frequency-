package com.bassfrequency.haptic.domain.usecase

import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.model.HapticPreset
import com.bassfrequency.haptic.domain.repository.HapticRepository
import javax.inject.Inject

/**
 * Persists the updated band list and selected preset to DataStore.
 */
class UpdateFrequencyBandUseCase @Inject constructor(
    private val hapticRepository: HapticRepository
) {
    suspend operator fun invoke(preset: HapticPreset, bands: List<FrequencyBand>) {
        hapticRepository.savePreset(preset, bands)
    }
}
