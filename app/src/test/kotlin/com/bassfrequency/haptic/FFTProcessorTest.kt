package com.bassfrequency.haptic

import com.bassfrequency.haptic.data.audio.FFTProcessor
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class FFTProcessorTest {

    private lateinit var processor: FFTProcessor

    @Before
    fun setup() {
        processor = FFTProcessor(bufferSize = 2048, sampleRate = 44100)
    }

    @Test
    fun `process returns array of half buffer size`() {
        val pcm = ShortArray(2048) { 0 }
        val result = processor.process(pcm)
        assertEquals(1024, result.size)
    }

    @Test
    fun `silence produces near-zero magnitudes`() {
        val pcm = ShortArray(2048) { 0 }
        val result = processor.process(pcm)
        result.forEach { magnitude ->
            assertTrue("Expected near-zero magnitude, got $magnitude", magnitude < 0.01f)
        }
    }

    @Test
    fun `440Hz sine peaks near expected bin`() {
        val sampleRate = 44100
        val bufferSize = 2048
        val frequency = 440.0

        // Generate 440 Hz sine wave at full amplitude
        val pcm = ShortArray(bufferSize) { i ->
            (Short.MAX_VALUE * sin(2.0 * PI * frequency * i / sampleRate)).toInt().toShort()
        }

        val magnitudes = processor.process(pcm)

        // Expected bin for 440 Hz: 440 * 2048 / 44100 ≈ 20
        val expectedBin = (frequency * bufferSize / sampleRate).toInt()
        val peakBin = magnitudes.indices.maxByOrNull { magnitudes[it] } ?: -1

        // Peak should be within ±3 bins of expected
        assertTrue(
            "Peak bin $peakBin should be near expected bin $expectedBin",
            kotlin.math.abs(peakBin - expectedBin) <= 3
        )
    }

    @Test
    fun `magnitudes are normalized between 0 and 1`() {
        val pcm = ShortArray(2048) { i ->
            (Short.MAX_VALUE * sin(2.0 * PI * 1000.0 * i / 44100)).toInt().toShort()
        }
        val result = processor.process(pcm)
        result.forEach { magnitude ->
            assertTrue("Magnitude $magnitude out of [0,1]", magnitude in 0f..1f)
        }
    }

    @Test
    fun `binToHz returns correct frequency`() {
        val bin20 = processor.binToHz(20)
        val expected = (20f * 44100f / 2048f)
        assertEquals(expected, bin20, 1f)
    }

    @Test
    fun `hzToBin is inverse of binToHz within rounding`() {
        val hz = 440
        val bin = processor.hzToBin(hz)
        val recovered = processor.binToHz(bin)
        // Should recover within one bin width (~21.5 Hz at 44100/2048)
        assertEquals(hz.toFloat(), recovered, 44100f / 2048f + 1f)
    }
}
