package com.knowledge.myapplication

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * ViewModel for managing eSIM state in Compose UI
 */
@RequiresApi(Build.VERSION_CODES.P)
class ESimViewModel(context: Context) : ViewModel() {
    
    private val eSimManager = ESimManager(context)
    
    var uiState by mutableStateOf(ESimUiState())
        private set

    fun checkESimSupport() {
        val isSupported = eSimManager.isESimSupported()
        
        uiState = uiState.copy(
            isSupported = isSupported,
            eid = if (isSupported) eSimManager.getESimId() else null,
            osVersion = if (isSupported) eSimManager.getOsVersion() else null,
            isChecked = true
        )
    }

    fun updateActivationCode(code: String) {
        uiState = uiState.copy(activationCode = code)
    }

    fun updateConfirmationCode(code: String) {
        uiState = uiState.copy(confirmationCode = code)
    }

    fun downloadProfile(): Boolean {
        if (uiState.activationCode.isEmpty()) {
            return false
        }

        if (!eSimManager.isESimSupported()) {
            return false
        }

        val confirmationCode = uiState.confirmationCode.takeIf { it.isNotEmpty() }
        val pendingIntent = eSimManager.downloadSubscription(
            uiState.activationCode,
            confirmationCode
        )

        if (pendingIntent != null) {
            clearCodes()
            return true
        }
        
        return false
    }

    fun openESimSettings() {
        eSimManager.openESimSettings()
    }

    private fun clearCodes() {
        uiState = uiState.copy(
            activationCode = "",
            confirmationCode = ""
        )
    }

    fun getESimManager(): ESimManager = eSimManager
}

/**
 * UI state for eSIM screen
 */
data class ESimUiState(
    val isSupported: Boolean? = null,
    val eid: String? = null,
    val osVersion: String? = null,
    val isChecked: Boolean = false,
    val activationCode: String = "",
    val confirmationCode: String = "",
    val showQrDialog: Boolean = false
)
