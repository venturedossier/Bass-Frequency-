package com.bassfrequency.haptic.data.spotify.dto

import com.google.gson.annotations.SerializedName

/** Spotify Web API paged playlist response. */
data class PlaylistPageDto(
    @SerializedName("items") val items: List<PlaylistDto>?,
    @SerializedName("total") val total: Int = 0,
    @SerializedName("next") val next: String? = null,
)

data class PlaylistDto(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("images") val images: List<ImageDto>?,
    @SerializedName("tracks") val tracks: TracksCountDto?,
    @SerializedName("owner") val owner: OwnerDto?,
)

data class ImageDto(
    @SerializedName("url") val url: String?,
    @SerializedName("width") val width: Int?,
    @SerializedName("height") val height: Int?,
)

data class TracksCountDto(
    @SerializedName("total") val total: Int = 0,
)

data class OwnerDto(
    @SerializedName("display_name") val displayName: String?,
    @SerializedName("id") val id: String?,
)
