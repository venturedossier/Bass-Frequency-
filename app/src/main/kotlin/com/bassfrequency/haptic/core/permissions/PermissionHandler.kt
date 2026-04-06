package com.bassfrequency.haptic.core.permissions

import android.Manifest
import android.os.Build
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState

/**
 * Wraps the Accompanist permission API for RECORD_AUDIO and POST_NOTIFICATIONS.
 * Returns the current grant status and a launcher callback.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun rememberAudioPermissionState(): PermissionState {
    return rememberPermissionState(Manifest.permission.RECORD_AUDIO)
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun rememberNotificationPermissionState(): PermissionState? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS)
    } else null
}

@OptIn(ExperimentalPermissionsApi::class)
val PermissionState.isGranted: Boolean
    get() = status == PermissionStatus.Granted

@OptIn(ExperimentalPermissionsApi::class)
val PermissionState.shouldShowRationale: Boolean
    get() = (status as? PermissionStatus.Denied)?.shouldShowRationale == true
