package com.bassfrequency.haptic.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.bassfrequency.haptic.BuildConfig
import com.bassfrequency.haptic.data.spotify.SpotifyApiClient
import com.bassfrequency.haptic.data.spotify.SpotifyAuthManager
import com.bassfrequency.haptic.data.spotify.SpotifyRepositoryImpl
import com.bassfrequency.haptic.domain.repository.SpotifyRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SpotifyModule {

    @Binds
    @Singleton
    abstract fun bindSpotifyRepository(impl: SpotifyRepositoryImpl): SpotifyRepository

    companion object {

        @Provides
        @Singleton
        fun provideOkHttpClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                // Only log in debug builds — never log auth headers in production
                .apply {
                    if (BuildConfig.DEBUG) {
                        addInterceptor(HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BASIC
                        })
                    }
                }
                .build()
        }

        @Provides
        @Singleton
        fun provideSpotifyApiClient(okHttpClient: OkHttpClient): SpotifyApiClient {
            return Retrofit.Builder()
                .baseUrl("https://api.spotify.com/")
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(SpotifyApiClient::class.java)
        }

        @Provides
        @Singleton
        fun provideSpotifyAuthManager(
            @ApplicationContext context: Context,
            dataStore: DataStore<Preferences>,
            okHttpClient: OkHttpClient
        ): SpotifyAuthManager {
            return SpotifyAuthManager(
                context = context,
                dataStore = dataStore,
                okHttpClient = okHttpClient,
                clientId = BuildConfig.SPOTIFY_CLIENT_ID,
                redirectUri = BuildConfig.SPOTIFY_REDIRECT_URI
            )
        }
    }
}
