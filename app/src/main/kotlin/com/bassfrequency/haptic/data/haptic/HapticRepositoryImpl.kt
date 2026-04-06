package com.bassfrequency.haptic.data.haptic

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.model.HapticMode
import com.bassfrequency.haptic.domain.model.HapticPreset
import com.bassfrequency.haptic.domain.repository.HapticRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HapticRepositoryImpl @Inject constructor(
    private val hapticEngine: HapticEngine,
    private val dataStore: DataStore<Preferences>,
) : HapticRepository {

    override val isHapticSupported: Boolean get() = hapticEngine.isSupported

    override fun vibrate(bands: List<FrequencyBand>, mode: HapticMode) {
        hapticEngine.vibrate(bands, mode)
    }

    override fun cancel() {
        hapticEngine.cancel()
    }

    override suspend fun savePreset(preset: HapticPreset, bands: List<FrequencyBand>) {
        dataStore.edit { prefs ->
            prefs[KEY_PRESET] = preset.name
            bands.forEach { band ->
                prefs[bandKey(band.id)] = band.intensity
            }
        }
    }

    override suspend fun loadBands(): List<FrequencyBand> {
        val prefs = dataStore.data.first()
        return FrequencyBand.defaults().map { band ->
            val saved = prefs[bandKey(band.id)]
            if (saved != null) band.copy(intensity = saved) else band
        }
    }

    override suspend fun saveHapticMode(mode: HapticMode) {
        dataStore.edit { it[KEY_HAPTIC_MODE] = mode.name }
    }

    override suspend fun loadHapticMode(): HapticMode {
        val prefs = dataStore.data.first()
        val modeName = prefs[KEY_HAPTIC_MODE] ?: HapticMode.STRONG.name
        return runCatching { HapticMode.valueOf(modeName) }.getOrDefault(HapticMode.STRONG)
    }

    companion object {
        private val KEY_PRESET = stringPreferencesKey("haptic_preset")
        private val KEY_HAPTIC_MODE = stringPreferencesKey("haptic_mode")
        private fun bandKey(bandId: Int) = floatPreferencesKey("band_intensity_$bandId")
    }
}
