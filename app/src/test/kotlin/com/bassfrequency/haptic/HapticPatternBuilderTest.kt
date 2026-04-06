package com.bassfrequency.haptic

import com.bassfrequency.haptic.data.haptic.HapticPatternBuilder
import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.domain.model.HapticMode
import com.bassfrequency.haptic.domain.model.HapticPattern
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class HapticPatternBuilderTest {

    private lateinit var builder: HapticPatternBuilder

    @Before
    fun setup() {
        builder = HapticPatternBuilder()
    }

    @Test
    fun `empty bands returns SILENT pattern`() {
        val result = builder.build(emptyList(), HapticMode.STRONG)
        assertEquals(HapticPattern.SILENT, result)
    }

    @Test
    fun `bands with zero magnitude returns SILENT`() {
        val bands = FrequencyBand.defaults().map { it.copy(magnitude = 0f) }
        val result = builder.build(bands, HapticMode.STRONG)
        assertEquals(0, result.amplitude)
    }

    @Test
    fun `amplitude is within 0 to 255`() {
        val bands = FrequencyBand.defaults().map { it.copy(magnitude = 1.0f, intensity = 1.0f) }
        val result = builder.build(bands, HapticMode.INTENSE)
        assertTrue("Amplitude ${result.amplitude} out of range", result.amplitude in 0..255)
    }

    @Test
    fun `intense mode produces higher amplitude than subtle`() {
        val bands = FrequencyBand.defaults().map { it.copy(magnitude = 0.8f, intensity = 1.0f) }
        val intenseResult = builder.build(bands, HapticMode.INTENSE)
        val subtleResult = builder.build(bands, HapticMode.SUBTLE)
        assertTrue(
            "Intense (${intenseResult.amplitude}) should be > Subtle (${subtleResult.amplitude})",
            intenseResult.amplitude > subtleResult.amplitude
        )
    }

    @Test
    fun `bass-heavy signal produces longer duration than treble-heavy`() {
        val bassHeavy = FrequencyBand.defaults().map { band ->
            band.copy(
                magnitude = if (band.isBass) 1.0f else 0.0f,
                intensity = 1.0f,
            )
        }
        val trebleHeavy = FrequencyBand.defaults().map { band ->
            band.copy(
                magnitude = if (band.isTreble) 1.0f else 0.0f,
                intensity = 1.0f,
            )
        }
        val bassResult = builder.build(bassHeavy, HapticMode.STRONG)
        val trebleResult = builder.build(trebleHeavy, HapticMode.STRONG)
        assertTrue(
            "Bass duration (${bassResult.durationMs}) should be >= treble (${trebleResult.durationMs})",
            bassResult.durationMs >= trebleResult.durationMs
        )
    }

    @Test
    fun `duration is positive when signal is present`() {
        val bands = FrequencyBand.defaults().map { it.copy(magnitude = 0.5f, intensity = 1.0f) }
        val result = builder.build(bands, HapticMode.STRONG)
        assertTrue("Duration should be positive", result.durationMs > 0)
    }
}
