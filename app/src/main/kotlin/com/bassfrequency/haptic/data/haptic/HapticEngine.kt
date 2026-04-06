package com.bassfrequency.haptic.data.haptic

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.model.HapticMode
import javax.inject.Inject

/**
 * Drives the device [Vibrator] using [VibrationEffect] (Android 8+).
 * Amplitude-controlled vibration requires [Vibrator.hasAmplitudeControl].
 */
class HapticEngine @Inject constructor(
    private val vibrator: Vibrator,
    private val patternBuilder: HapticPatternBuilder,
) {
    /** True when the device supports per-amplitude haptic feedback. */
    val isSupported: Boolean get() = vibrator.hasVibrator() &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || vibrator.hasAmplitudeControl())

    /**
     * Fire a single haptic event based on the current band state.
     * This is called on the audio processing thread; must not block.
     */
    fun vibrate(bands: List<FrequencyBand>, mode: HapticMode) {
        if (!vibrator.hasVibrator()) return

        val pattern = patternBuilder.build(bands, mode)
        if (pattern.amplitude == 0 || pattern.durationMs == 0L) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (vibrator.hasAmplitudeControl()) {
                VibrationEffect.createOneShot(pattern.durationMs, pattern.amplitude)
            } else {
                // Fallback: default intensity
                VibrationEffect.createOneShot(pattern.durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern.durationMs)
        }
    }

    /** Cancel any in-progress vibration. */
    fun cancel() {
        if (vibrator.hasVibrator()) vibrator.cancel()
    }
}
