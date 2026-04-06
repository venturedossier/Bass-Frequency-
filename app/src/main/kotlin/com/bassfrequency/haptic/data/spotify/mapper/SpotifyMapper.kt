package com.bassfrequency.haptic.data.spotify.mapper

import com.bassfrequency.haptic.data.spotify.dto.PlaylistDto
import com.bassfrequency.haptic.data.spotify.dto.TrackDto
import com.bassfrequency.haptic.domain.model.SpotifyPlaylist
import com.bassfrequency.haptic.domain.model.SpotifyTrack

object SpotifyMapper {

    fun toPlaylist(dto: PlaylistDto): SpotifyPlaylist? {
        val id = dto.id ?: return null
        return SpotifyPlaylist(
            id = id,
            name = dto.name.orEmpty(),
            description = dto.description.orEmpty(),
            coverUrl = dto.images?.firstOrNull()?.url,
            trackCount = dto.tracks?.total ?: 0,
            ownerName = dto.owner?.displayName.orEmpty(),
        )
    }

    fun toTrack(dto: TrackDto): SpotifyTrack? {
        val id = dto.id ?: return null
        val uri = dto.uri ?: return null
        return SpotifyTrack(
            id = id,
            uri = uri,
            name = dto.name.orEmpty(),
            artists = dto.artists?.mapNotNull { it.name } ?: emptyList(),
            albumName = dto.album?.name.orEmpty(),
            albumArtUrl = dto.album?.images?.firstOrNull()?.url,
            durationMs = dto.durationMs,
        )
    }
}
