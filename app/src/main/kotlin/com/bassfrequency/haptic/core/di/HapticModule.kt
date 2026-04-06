package com.bassfrequency.haptic.core.di

import android.content.Context
import android.os.Vibrator
import android.os.VibratorManager
import android.os.Build
import com.bassfrequency.haptic.data.haptic.HapticEngine
import com.bassfrequency.haptic.data.haptic.HapticPatternBuilder
import com.bassfrequency.haptic.data.haptic.HapticRepositoryImpl
import com.bassfrequency.haptic.domain.repository.HapticRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HapticModule {

    @Binds
    @Singleton
    abstract fun bindHapticRepository(impl: HapticRepositoryImpl): HapticRepository

    companion object {

        @Provides
        @Singleton
        fun provideVibrator(@ApplicationContext context: Context): Vibrator {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                manager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
        }

        @Provides
        @Singleton
        fun provideHapticPatternBuilder(): HapticPatternBuilder = HapticPatternBuilder()

        @Provides
        @Singleton
        fun provideHapticEngine(
            vibrator: Vibrator,
            patternBuilder: HapticPatternBuilder
        ): HapticEngine = HapticEngine(vibrator, patternBuilder)
    }
}
