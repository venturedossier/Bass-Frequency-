package com.bassfrequency.haptic.data.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive

/**
 * Wraps Android's [AudioRecord] and emits PCM frames as a [Flow].
 * Caller must hold the RECORD_AUDIO permission before collecting.
 *
 * @param sampleRate  Target sample rate in Hz (44100 recommended).
 * @param bufferSize  PCM read size per frame in samples (should match FFTProcessor).
 */
class MicrophoneCapture(
    private val sampleRate: Int = 44100,
    private val bufferSize: Int = 2048,
) {
    /**
     * Returns a cold [Flow] of PCM sample arrays.
     * The flow runs on [Dispatchers.IO] and auto-stops when cancelled.
     */
    fun pcmFlow(): Flow<ShortArray> = callbackFlow {
        val minBuffer = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val readBufferBytes = maxOf(minBuffer, bufferSize * 2)

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            readBufferBytes
        )

        check(recorder.state == AudioRecord.STATE_INITIALIZED) {
            "AudioRecord failed to initialize. Check RECORD_AUDIO permission."
        }

        recorder.startRecording()
        val buffer = ShortArray(bufferSize)

        try {
            while (isActive) {
                val read = recorder.read(buffer, 0, bufferSize)
                if (read > 0) {
                    trySend(buffer.copyOf(read))
                }
            }
        } finally {
            recorder.stop()
            recorder.release()
        }

        awaitClose()
    }.flowOn(Dispatchers.IO)
}
