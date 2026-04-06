package com.bassfrequency.haptic.data.spotify

import com.bassfrequency.haptic.data.spotify.dto.PlaylistPageDto
import com.bassfrequency.haptic.data.spotify.dto.PlaylistTracksPageDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface for the Spotify Web API.
 * All endpoints require a Bearer access token in the Authorization header.
 */
interface SpotifyApiClient {

    @GET("v1/me/playlists")
    suspend fun getMyPlaylists(
        @Header("Authorization") bearerToken: String,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): PlaylistPageDto

    @GET("v1/playlists/{playlist_id}/tracks")
    suspend fun getPlaylistTracks(
        @Header("Authorization") bearerToken: String,
        @Path("playlist_id") playlistId: String,
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0,
        @Query("fields") fields: String = "items(track(id,uri,name,duration_ms,artists(name),album(name,images))),total,next",
    ): PlaylistTracksPageDto
}
