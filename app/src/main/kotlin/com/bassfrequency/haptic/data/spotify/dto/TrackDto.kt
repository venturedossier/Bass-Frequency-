package com.bassfrequency.haptic.data.spotify.dto

import com.google.gson.annotations.SerializedName

/** Spotify Web API paged track response for a playlist. */
data class PlaylistTracksPageDto(
    @SerializedName("items") val items: List<PlaylistTrackDto>?,
    @SerializedName("total") val total: Int = 0,
    @SerializedName("next") val next: String? = null,
)

data class PlaylistTrackDto(
    @SerializedName("track") val track: TrackDto?,
)

data class TrackDto(
    @SerializedName("id") val id: String?,
    @SerializedName("uri") val uri: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("duration_ms") val durationMs: Long = 0L,
    @SerializedName("artists") val artists: List<ArtistDto>?,
    @SerializedName("album") val album: AlbumDto?,
)

data class ArtistDto(
    @SerializedName("name") val name: String?,
)

data class AlbumDto(
    @SerializedName("name") val name: String?,
    @SerializedName("images") val images: List<ImageDto>?,
)
