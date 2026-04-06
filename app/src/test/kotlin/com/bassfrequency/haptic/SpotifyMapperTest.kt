package com.bassfrequency.haptic

import com.bassfrequency.haptic.data.spotify.dto.*
import com.bassfrequency.haptic.data.spotify.mapper.SpotifyMapper
import org.junit.Assert.*
import org.junit.Test

class SpotifyMapperTest {

    @Test
    fun `toPlaylist maps valid DTO correctly`() {
        val dto = PlaylistDto(
            id = "pl123",
            name = "My Playlist",
            description = "Desc",
            images = listOf(ImageDto("https://example.com/img.jpg", 300, 300)),
            tracks = TracksCountDto(total = 42),
            owner = OwnerDto(displayName = "Alice", id = "user1"),
        )
        val result = SpotifyMapper.toPlaylist(dto)
        assertNotNull(result)
        assertEquals("pl123", result!!.id)
        assertEquals("My Playlist", result.name)
        assertEquals("https://example.com/img.jpg", result.coverUrl)
        assertEquals(42, result.trackCount)
        assertEquals("Alice", result.ownerName)
    }

    @Test
    fun `toPlaylist returns null when id is missing`() {
        val dto = PlaylistDto(id = null, name = "X", description = null,
            images = null, tracks = null, owner = null)
        assertNull(SpotifyMapper.toPlaylist(dto))
    }

    @Test
    fun `toTrack maps valid DTO correctly`() {
        val dto = TrackDto(
            id = "tr456",
            uri = "spotify:track:tr456",
            name = "Cool Track",
            durationMs = 240000L,
            artists = listOf(ArtistDto("Artist A"), ArtistDto("Artist B")),
            album = AlbumDto("Album X", listOf(ImageDto("https://example.com/art.jpg", 640, 640))),
        )
        val result = SpotifyMapper.toTrack(dto)
        assertNotNull(result)
        assertEquals("tr456", result!!.id)
        assertEquals("spotify:track:tr456", result.uri)
        assertEquals("Cool Track", result.name)
        assertEquals(240000L, result.durationMs)
        assertEquals(listOf("Artist A", "Artist B"), result.artists)
        assertEquals("Artist A, Artist B", result.artistsLabel)
        assertEquals("https://example.com/art.jpg", result.albumArtUrl)
    }

    @Test
    fun `toTrack returns null when id is missing`() {
        val dto = TrackDto(id = null, uri = "spotify:track:x", name = "X",
            durationMs = 0, artists = null, album = null)
        assertNull(SpotifyMapper.toTrack(dto))
    }

    @Test
    fun `toTrack returns null when uri is missing`() {
        val dto = TrackDto(id = "x", uri = null, name = "X",
            durationMs = 0, artists = null, album = null)
        assertNull(SpotifyMapper.toTrack(dto))
    }

    @Test
    fun `toPlaylist handles null images gracefully`() {
        val dto = PlaylistDto(id = "p1", name = "P", description = null,
            images = null, tracks = null, owner = null)
        val result = SpotifyMapper.toPlaylist(dto)
        assertNotNull(result)
        assertNull(result!!.coverUrl)
    }
}
