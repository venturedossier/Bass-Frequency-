package com.bassfrequency.haptic.domain.model

/** Where the app reads its audio from for frequency analysis. */
enum class AudioSource(val label: String) {
    MICROPHONE("Microphone"),
    SPOTIFY("Spotify"),
}
