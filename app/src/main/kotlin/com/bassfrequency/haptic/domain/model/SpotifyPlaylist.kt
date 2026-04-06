package com.bassfrequency.haptic.domain.model

data class SpotifyPlaylist(
    val id: String,
    val name: String,
    val description: String,
    val coverUrl: String?,
    val trackCount: Int,
    val ownerName: String,
)
