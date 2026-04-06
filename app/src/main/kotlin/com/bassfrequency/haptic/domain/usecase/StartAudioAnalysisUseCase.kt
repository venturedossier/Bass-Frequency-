package com.bassfrequency.haptic.domain.usecase

import com.bassfrequency.haptic.domain.repository.AudioRepository
import javax.inject.Inject

class StartAudioAnalysisUseCase @Inject constructor(
    private val audioRepository: AudioRepository
) {
    suspend operator fun invoke() = audioRepository.startMicrophoneCapture()
}
