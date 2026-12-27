package com.example.core

import android.content.Context
import android.content.IntentSender
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface InAppUpdateState {
    data object Idle : InAppUpdateState
    data object Checking : InAppUpdateState
    data object UpToDate : InAppUpdateState
    data class Available(
        val versionCode: Int,
        val isImmediate: Boolean,
    ) : InAppUpdateState
    data class Downloading(
        val bytesDownloaded: Long,
        val totalBytes: Long,
    ) : InAppUpdateState {
        val progress: Float
            get() = if (totalBytes > 0L) (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
    }
    data object Downloaded : InAppUpdateState
    data class Info(val message: String) : InAppUpdateState
}

/**
 * Google Play policy-compliant In-App Updates controller.
 * Uses Flexible updates by default (background download + restart banner) and
 * Immediate updates for high-priority releases (inAppUpdatePriority >= 4).
 */
class InAppUpdateController(context: Context) {
    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(context.applicationContext)

    private val _state = MutableStateFlow<InAppUpdateState>(InAppUpdateState.Idle)
    val state: StateFlow<InAppUpdateState> = _state.asStateFlow()

    private var cachedUpdateInfo: AppUpdateInfo? = null
    private var listenerRegistered = false

    private val installStateListener = InstallStateUpdatedListener { installState ->
        when (installState.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                _state.value = InAppUpdateState.Downloading(
                    bytesDownloaded = installState.bytesDownloaded(),
                    totalBytes = installState.totalBytesToDownload(),
                )
            }
            InstallStatus.DOWNLOADED -> {
                _state.value = InAppUpdateState.Downloaded
            }
            InstallStatus.INSTALLED -> {
                _state.value = InAppUpdateState.UpToDate
            }
            InstallStatus.FAILED -> {
                _state.value = InAppUpdateState.Info("Update failed to download. Please try again.")
            }
            InstallStatus.CANCELED -> {
                _state.value = InAppUpdateState.Idle
            }
            else -> Unit
        }
    }

    fun startListening() {
        if (!listenerRegistered) {
            appUpdateManager.registerListener(installStateListener)
            listenerRegistered = true
        }
    }

    fun stopListening() {
        if (listenerRegistered) {
            appUpdateManager.unregisterListener(installStateListener)
            listenerRegistered = false
        }
    }

    fun checkForUpdates(
        launcher: ActivityResultLauncher<IntentSenderRequest>? = null,
        manual: Boolean = false,
        autoStartFlow: Boolean = false,
    ) {
        if (manual) {
            _state.value = InAppUpdateState.Checking
        }
        try {
            appUpdateManager.appUpdateInfo
                .addOnSuccessListener { info ->
                    cachedUpdateInfo = info
                    when {
                        info.installStatus() == InstallStatus.DOWNLOADED -> {
                            _state.value = InAppUpdateState.Downloaded
                        }
                        info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                            if (launcher != null) {
                                launchUpdateFlow(info, AppUpdateType.IMMEDIATE, launcher)
                            }
                        }
                        info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE -> {
                            val preferImmediate = info.updatePriority() >= HIGH_PRIORITY_THRESHOLD &&
                                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                            val updateType = when {
                                preferImmediate -> AppUpdateType.IMMEDIATE
                                info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
                                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
                                else -> null
                            }
                            if (updateType != null) {
                                _state.value = InAppUpdateState.Available(
                                    versionCode = info.availableVersionCode(),
                                    isImmediate = updateType == AppUpdateType.IMMEDIATE,
                                )
                                if (autoStartFlow && launcher != null) {
                                    launchUpdateFlow(info, updateType, launcher)
                                }
                            } else {
                                _state.value = InAppUpdateState.UpToDate
                            }
                        }
                        else -> {
                            _state.value = if (manual) InAppUpdateState.UpToDate else InAppUpdateState.Idle
                        }
                    }
                }
                .addOnFailureListener { error ->
                    Log.i(TAG, "Play In-App Update check unavailable: ${error.message}")
                    if (manual) {
                        val friendly = if (
                            error.message?.contains(InstallErrorCode.ERROR_APP_NOT_OWNED.toString()) == true ||
                            error.message?.contains("APP_NOT_OWNED", ignoreCase = true) == true ||
                            error.message?.contains("API_NOT_AVAILABLE", ignoreCase = true) == true ||
                            error.message?.contains("INSTALL_ERROR", ignoreCase = true) == true
                        ) {
                            "Updates install automatically via Google Play once published."
                        } else {
                            "No update available right now. Updates deliver automatically via Google Play."
                        }
                        _state.value = InAppUpdateState.Info(friendly)
                    } else {
                        _state.value = InAppUpdateState.Idle
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to query Play In-App Updates", e)
            if (manual) {
                _state.value = InAppUpdateState.Info("Updates install automatically via Google Play.")
            }
        }
    }

    fun startAvailableUpdate(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val info = cachedUpdateInfo
        if (info == null) {
            checkForUpdates(launcher = launcher, manual = true, autoStartFlow = true)
            return
        }
        val updateType = when {
            info.updatePriority() >= HIGH_PRIORITY_THRESHOLD &&
                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
            else -> return
        }
        launchUpdateFlow(info, updateType, launcher)
    }

    private fun launchUpdateFlow(
        info: AppUpdateInfo,
        updateType: Int,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
    ) {
        try {
            val options = AppUpdateOptions.newBuilder(updateType).build()
            appUpdateManager.startUpdateFlowForResult(info, launcher, options)
        } catch (e: IntentSender.SendIntentException) {
            Log.e(TAG, "Failed to launch in-app update flow", e)
            _state.value = InAppUpdateState.Info("Could not open update prompt. Please try again.")
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected in-app update launch error", e)
            _state.value = InAppUpdateState.Info("Could not start update flow.")
        }
    }

    fun completeDownloadedUpdate() {
        try {
            appUpdateManager.completeUpdate()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to complete downloaded update", e)
            _state.value = InAppUpdateState.Info("Could not finalize update. Please restart VoxParty.")
        }
    }

    companion object {
        private const val TAG = "InAppUpdates"
        private const val HIGH_PRIORITY_THRESHOLD = 4
    }
}
