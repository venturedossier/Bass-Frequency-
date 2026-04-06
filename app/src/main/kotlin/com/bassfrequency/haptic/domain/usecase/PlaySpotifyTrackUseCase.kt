package com.bassfrequency.haptic.domain.usecase

import com.bassfrequency.haptic.domain.repository.SpotifyRepository
import javax.inject.Inject

class PlaySpotifyTrackUseCase @Inject constructor(
    private val spotifyRepository: SpotifyRepository
) {
    suspend operator fun invoke(trackUri: String) = spotifyRepository.playTrack(trackUri)
}
