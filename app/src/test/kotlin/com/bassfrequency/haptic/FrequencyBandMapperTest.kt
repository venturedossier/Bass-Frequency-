package com.bassfrequency.haptic

import com.bassfrequency.haptic.data.audio.FrequencyBandMapper
import com.bassfrequency.haptic.domain.model.FrequencyBand
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FrequencyBandMapperTest {

    private lateinit var mapper: FrequencyBandMapper
    private val defaultBands = FrequencyBand.defaults()

    @Before
    fun setup() {
        mapper = FrequencyBandMapper(bufferSize = 2048, sampleRate = 44100)
    }

    @Test
    fun `returns same number of bands as input`() {
        val magnitudes = FloatArray(1024) { 0f }
        val result = mapper.map(defaultBands, magnitudes)
        assertEquals(defaultBands.size, result.size)
    }

    @Test
    fun `zero magnitudes produce zero band values`() {
        val magnitudes = FloatArray(1024) { 0f }
        val result = mapper.map(defaultBands, magnitudes)
        result.forEach { band ->
            assertEquals(0f, band.magnitude, 0.001f)
        }
    }

    @Test
    fun `band magnitudes are clamped to 0 to 1`() {
        val magnitudes = FloatArray(1024) { Float.MAX_VALUE }
        val result = mapper.map(defaultBands, magnitudes)
        result.forEach { band ->
            assertTrue("Magnitude ${band.magnitude} out of [0,1]", band.magnitude in 0f..1f)
        }
    }

    @Test
    fun `intensity values are preserved after mapping`() {
        val customBands = defaultBands.map { it.copy(intensity = 0.42f) }
        val magnitudes = FloatArray(1024) { 0.5f }
        val result = mapper.map(customBands, magnitudes)
        result.forEach { band ->
            assertEquals(0.42f, band.intensity, 0.001f)
        }
    }

    @Test
    fun `high energy in bass bins increases bass band magnitude`() {
        // Fill bass frequency range with high energy
        // Bass band (60–250 Hz) maps to approximately bins 3–12 at 44100/2048
        val magnitudes = FloatArray(1024) { bin ->
            val hz = bin.toFloat() * 44100f / 2048f
            if (hz in 60f..250f) 1.0f else 0.0f
        }
        val result = mapper.map(defaultBands, magnitudes)
        val bassBand = result.first { it.id == 1 } // "Bass" 60-250 Hz
        assertTrue("Bass band magnitude should be > 0", bassBand.magnitude > 0f)
    }
}
