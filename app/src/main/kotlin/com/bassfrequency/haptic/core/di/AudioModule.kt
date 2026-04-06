package com.bassfrequency.haptic.core.di

import com.bassfrequency.haptic.data.audio.AudioRepositoryImpl
import com.bassfrequency.haptic.data.audio.FFTProcessor
import com.bassfrequency.haptic.data.audio.FrequencyBandMapper
import com.bassfrequency.haptic.data.audio.MicrophoneCapture
import com.bassfrequency.haptic.domain.repository.AudioRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AudioModule {

    @Binds
    @Singleton
    abstract fun bindAudioRepository(impl: AudioRepositoryImpl): AudioRepository

    companion object {

        @Provides
        @Singleton
        fun provideFFTProcessor(): FFTProcessor = FFTProcessor(bufferSize = 2048, sampleRate = 44100)

        @Provides
        @Singleton
        fun provideFrequencyBandMapper(): FrequencyBandMapper =
            FrequencyBandMapper(bufferSize = 2048, sampleRate = 44100)

        @Provides
        @Singleton
        fun provideMicrophoneCapture(): MicrophoneCapture = MicrophoneCapture(sampleRate = 44100)
    }
}
