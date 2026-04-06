package com.bassfrequency.haptic.domain.usecase

import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.model.HapticMode
import com.bassfrequency.haptic.domain.repository.HapticRepository
import javax.inject.Inject

/**
 * Drives the haptic engine with the latest frequency analysis results.
 */
class MapFrequencyToHapticUseCase @Inject constructor(
    private val hapticRepository: HapticRepository
) {
    operator fun invoke(bands: List<FrequencyBand>, mode: HapticMode) {
        hapticRepository.vibrate(bands, mode)
    }
}
