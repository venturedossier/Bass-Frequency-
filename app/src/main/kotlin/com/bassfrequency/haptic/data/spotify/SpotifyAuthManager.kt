package com.bassfrequency.haptic.data.spotify

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.converter.gson.GsonConverterFactory
import com.google.gson.Gson
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages Spotify OAuth2 PKCE authentication.
 *
 * Security notes:
 *  - Uses PKCE (no client secret needed for native apps).
 *  - Access and refresh tokens stored in DataStore (app-private, not backed up).
 *  - Tokens never written to logs.
 *  - Token refresh happens transparently before API calls.
 */
@Singleton
class SpotifyAuthManager @Inject constructor(
    private val context: Context,
    private val dataStore: DataStore<Preferences>,
    private val okHttpClient: OkHttpClient,
    private val clientId: String,
    private val redirectUri: String,
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val gson = Gson()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: Flow<Boolean> = _isAuthenticated.asStateFlow()

    // PKCE code verifier stored in memory only (not persisted)
    private var codeVerifier: String = ""

    init {
        scope.launch {
            val hasToken = dataStore.data.first()[KEY_ACCESS_TOKEN]?.isNotBlank() == true
            _isAuthenticated.value = hasToken
        }
    }

    /** Launch the Spotify authorization page in the system browser. */
    fun startAuth() {
        codeVerifier = generateCodeVerifier()
        val codeChallenge = generateCodeChallenge(codeVerifier)

        val authUrl = Uri.Builder()
            .scheme("https")
            .authority("accounts.spotify.com")
            .appendPath("authorize")
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", redirectUri)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", codeChallenge)
            .appendQueryParameter("scope", SCOPES)
            .build()

        val intent = Intent(Intent.ACTION_VIEW, authUrl).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /** Called by MainActivity when the redirect URI is received. */
    fun handleAuthRedirect(uri: Uri) {
        val code = uri.getQueryParameter("code") ?: return
        scope.launch { exchangeCodeForTokens(code) }
    }

    /** Exchange the authorization code for access + refresh tokens. */
    private suspend fun exchangeCodeForTokens(code: String) {
        val requestBody = FormBody.Builder()
            .add("grant_type", "authorization_code")
            .add("code", code)
            .add("redirect_uri", redirectUri)
            .add("client_id", clientId)
            .add("code_verifier", codeVerifier)
            .build()

        val request = Request.Builder()
            .url("https://accounts.spotify.com/api/token")
            .post(requestBody)
            .build()

        runCatching {
            val response = okHttpClient.newCall(request).execute()
            val body = response.body?.string() ?: return
            val tokenResponse = gson.fromJson(body, TokenResponse::class.java)
            saveTokens(tokenResponse)
        }.onFailure {
            // Auth failed; state remains unauthenticated
        }
    }

    /**
     * Return a valid Bearer token, refreshing if necessary.
     * Returns null if the user is not authenticated.
     */
    suspend fun getValidBearerToken(): String? {
        val prefs = dataStore.data.first()
        val accessToken = prefs[KEY_ACCESS_TOKEN] ?: return null
        val expiresAt = prefs[KEY_EXPIRES_AT] ?: 0L
        val refreshToken = prefs[KEY_REFRESH_TOKEN] ?: return null

        return if (System.currentTimeMillis() < expiresAt - TOKEN_REFRESH_MARGIN_MS) {
            "Bearer $accessToken"
        } else {
            refreshAccessToken(refreshToken)
        }
    }

    private suspend fun refreshAccessToken(refreshToken: String): String? {
        val requestBody = FormBody.Builder()
            .add("grant_type", "refresh_token")
            .add("refresh_token", refreshToken)
            .add("client_id", clientId)
            .build()

        val request = Request.Builder()
            .url("https://accounts.spotify.com/api/token")
            .post(requestBody)
            .build()

        return runCatching {
            val response = okHttpClient.newCall(request).execute()
            val body = response.body?.string() ?: return@runCatching null
            val tokenResponse = gson.fromJson(body, TokenResponse::class.java)
            saveTokens(tokenResponse)
            "Bearer ${tokenResponse.accessToken}"
        }.getOrNull()
    }

    private suspend fun saveTokens(tokenResponse: TokenResponse) {
        val expiresAt = System.currentTimeMillis() + (tokenResponse.expiresIn * 1000L)
        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = tokenResponse.accessToken ?: ""
            if (tokenResponse.refreshToken != null) {
                prefs[KEY_REFRESH_TOKEN] = tokenResponse.refreshToken
            }
            prefs[KEY_EXPIRES_AT] = expiresAt
        }
        _isAuthenticated.value = tokenResponse.accessToken?.isNotBlank() == true
    }

    suspend fun logout() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_ACCESS_TOKEN)
            prefs.remove(KEY_REFRESH_TOKEN)
            prefs.remove(KEY_EXPIRES_AT)
        }
        _isAuthenticated.value = false
    }

    // --- PKCE helpers ---

    private fun generateCodeVerifier(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun generateCodeChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
    }

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("spotify_access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("spotify_refresh_token")
        private val KEY_EXPIRES_AT = longPreferencesKey("spotify_expires_at")

        private const val TOKEN_REFRESH_MARGIN_MS = 60_000L // refresh 1 min before expiry

        private const val SCOPES = "user-read-playback-state " +
                "user-modify-playback-state " +
                "user-read-currently-playing " +
                "playlist-read-private " +
                "playlist-read-collaborative " +
                "streaming"
    }
}

private data class TokenResponse(
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("refresh_token") val refreshToken: String?,
    @SerializedName("expires_in") val expiresIn: Int = 3600,
)
