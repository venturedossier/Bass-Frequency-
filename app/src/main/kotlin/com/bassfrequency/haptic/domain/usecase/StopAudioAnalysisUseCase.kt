package com.bassfrequency.haptic.domain.usecase

import com.bassfrequency.haptic.domain.repository.AudioRepository
import javax.inject.Inject

class StopAudioAnalysisUseCase @Inject constructor(
    private val audioRepository: AudioRepository
) {
    operator fun invoke() = audioRepository.stopCapture()
}
