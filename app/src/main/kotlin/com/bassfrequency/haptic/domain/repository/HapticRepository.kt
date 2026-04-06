package com.bassfrequency.haptic.domain.repository

import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.model.HapticMode
import com.bassfrequency.haptic.domain.model.HapticPreset

interface HapticRepository {
    /** Returns true if the device supports amplitude-controlled vibration. */
    val isHapticSupported: Boolean

    /** Drive haptic output from a fresh set of band magnitudes. */
    fun vibrate(bands: List<FrequencyBand>, mode: HapticMode)

    /** Immediately stop all vibration. */
    fun cancel()

    /** Persist user band intensities (the preset state). */
    suspend fun savePreset(preset: HapticPreset, bands: List<FrequencyBand>)

    /** Load previously saved band intensities. */
    suspend fun loadBands(): List<FrequencyBand>

    /** Persist the selected haptic mode. */
    suspend fun saveHapticMode(mode: HapticMode)

    /** Load the selected haptic mode. */
    suspend fun loadHapticMode(): HapticMode
}
