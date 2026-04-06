package com.bassfrequency.haptic.domain.model

data class SpotifyTrack(
    val id: String,
    val uri: String,
    val name: String,
    val artists: List<String>,
    val albumName: String,
    val albumArtUrl: String?,
    val durationMs: Long,
) {
    val artistsLabel: String get() = artists.joinToString(", ")
}
