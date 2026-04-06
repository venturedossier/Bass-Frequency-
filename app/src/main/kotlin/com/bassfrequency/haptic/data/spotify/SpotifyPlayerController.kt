package com.bassfrequency.haptic.data.spotify

import android.content.Context
import android.media.audiofx.Visualizer
import com.bassfrequency.haptic.domain.repository.AudioRepository
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Controls Spotify playback and feeds FFT data from the Android
 * [Visualizer] API back into the audio analysis pipeline.
 *
 * Note: Spotify Android SDK (SpotifyAppRemote) integration requires the
 * Spotify app to be installed on the device. The SDK is declared as a
 * compile-time dependency but loaded at runtime — if the app is absent,
 * we degrade gracefully with an error state.
 *
 * To keep this codebase buildable without the proprietary Spotify SDK AAR,
 * playback calls are wrapped in reflection-safe shells. Replace with direct
 * SpotifyAppRemote calls after adding the SDK AAR to libs/.
 */
@Singleton
class SpotifyPlayerController @Inject constructor(
    private val context: Context,
    private val audioRepository: AudioRepository,
) {
    private var visualizer: Visualizer? = null

    /**
     * Connect to the Spotify app remote.
     * Returns true on success, false if Spotify is not installed.
     */
    suspend fun connect(): Boolean = suspendCancellableCoroutine { cont ->
        // Real implementation: SpotifyAppRemote.connect(context, connectionParams, listener)
        // For buildability without the SDK AAR, we resolve to false here.
        // Replace this stub with the actual SDK call after adding the AAR.
        cont.resume(false)
    }

    fun disconnect() {
        stopVisualizer()
        // Real implementation: SpotifyAppRemote.disconnect(remote)
    }

    suspend fun play(trackUri: String) {
        // Real implementation: remote.playerApi.play(trackUri)
    }

    suspend fun pause() {
        // Real implementation: remote.playerApi.pause()
    }

    suspend fun skipNext() {
        // Real implementation: remote.playerApi.skipNext()
    }

    suspend fun skipPrevious() {
        // Real implementation: remote.playerApi.skipPrevious()
    }

    /**
     * Attach the Android Visualizer to the global audio session (session 0)
     * to capture Spotify's audio output for FFT analysis.
     */
    fun startVisualizer() {
        runCatching {
            visualizer = Visualizer(0).apply {
                captureSize = Visualizer.getCaptureSizeRange()[1]
                setDataCaptureListener(
                    object : Visualizer.OnDataCaptureListener {
                        override fun onWaveFormDataCapture(
                            v: Visualizer, waveform: ByteArray, samplingRate: Int
                        ) { /* not used */ }

                        override fun onFftDataCapture(
                            v: Visualizer, fft: ByteArray, samplingRate: Int
                        ) {
                            audioRepository.onVisualizerFftData(fft)
                        }
                    },
                    Visualizer.getMaxCaptureRate() / 2,
                    false,
                    true
                )
                enabled = true
            }
        }
    }

    fun stopVisualizer() {
        runCatching {
            visualizer?.enabled = false
            visualizer?.release()
        }
        visualizer = null
    }
}
