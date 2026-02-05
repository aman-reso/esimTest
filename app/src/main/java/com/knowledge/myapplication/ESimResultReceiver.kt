package com.knowledge.myapplication

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.euicc.EuiccManager
import android.util.Log
import androidx.annotation.RequiresApi

/**
 * Broadcast receiver to handle eSIM operation results
 */
@RequiresApi(Build.VERSION_CODES.P)
class ESimResultReceiver(private val callback: ESimResultCallback) : BroadcastReceiver() {

    companion object {
        private const val TAG = "ESimResultReceiver"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent == null || context == null) return

        val resultCode = resultCode
        val detailedCode = intent.getIntExtra(
            EuiccManager.EXTRA_EMBEDDED_SUBSCRIPTION_DETAILED_CODE,
            0
        )

        Log.d(TAG, "Received result - Code: $resultCode, Detailed: $detailedCode, Action: ${intent.action}")

        when (intent.action) {
            ESimManager.ACTION_DOWNLOAD_SUBSCRIPTION -> {
                handleDownloadResult(resultCode, detailedCode)
            }
            ESimManager.ACTION_DELETE_SUBSCRIPTION -> {
                handleDeleteResult(resultCode, detailedCode)
            }
            ESimManager.ACTION_SWITCH_SUBSCRIPTION -> {
                handleSwitchResult(resultCode, detailedCode)
            }
        }
    }

    private fun handleDownloadResult(resultCode: Int, detailedCode: Int) {
        when (resultCode) {
            Activity.RESULT_OK -> {
                callback.onDownloadSuccess()
            }
            Activity.RESULT_CANCELED -> {
                callback.onDownloadCancelled()
            }
            else -> {
                val errorMessage = getErrorMessage(resultCode, detailedCode)
                callback.onDownloadError(errorMessage)
            }
        }
    }

    private fun handleDeleteResult(resultCode: Int, detailedCode: Int) {
        when (resultCode) {
            Activity.RESULT_OK -> {
                callback.onDeleteSuccess()
            }
            Activity.RESULT_CANCELED -> {
                callback.onDeleteCancelled()
            }
            else -> {
                val errorMessage = getErrorMessage(resultCode, detailedCode)
                callback.onDeleteError(errorMessage)
            }
        }
    }

    private fun handleSwitchResult(resultCode: Int, detailedCode: Int) {
        when (resultCode) {
            Activity.RESULT_OK -> {
                callback.onSwitchSuccess()
            }
            Activity.RESULT_CANCELED -> {
                callback.onSwitchCancelled()
            }
            else -> {
                val errorMessage = getErrorMessage(resultCode, detailedCode)
                callback.onSwitchError(errorMessage)
            }
        }
    }

    private fun getErrorMessage(resultCode: Int, detailedCode: Int): String {
        return when (resultCode) {
            EuiccManager.EMBEDDED_SUBSCRIPTION_RESULT_ERROR -> {
                when (detailedCode) {
                    EuiccManager.ERROR_INVALID_ACTIVATION_CODE -> 
                        "Invalid activation code"
                    EuiccManager.ERROR_CONNECTION_ERROR -> 
                        "Connection error. Please check your internet connection"
                    EuiccManager.ERROR_NO_PROFILES_AVAILABLE -> 
                        "No profiles available"
                    EuiccManager.ERROR_OPERATION_BUSY -> 
                        "Operation busy. Please try again later"
                    EuiccManager.ERROR_CARRIER_LOCKED -> 
                        "Device is carrier locked"
                    EuiccManager.ERROR_UNSUPPORTED_VERSION -> 
                        "Unsupported version"
                    EuiccManager.ERROR_TIME_OUT -> 
                        "Operation timed out"
                    else -> 
                        "Error occurred: Code $detailedCode"
                }
            }
            EuiccManager.EMBEDDED_SUBSCRIPTION_RESULT_RESOLVABLE_ERROR -> 
                "Resolvable error occurred"
            else -> 
                "Unknown error: Result code $resultCode"
        }
    }

    interface ESimResultCallback {
        // Download callbacks
        fun onDownloadSuccess()
        fun onDownloadError(message: String)
        fun onDownloadCancelled()

        // Delete callbacks
        fun onDeleteSuccess()
        fun onDeleteError(message: String)
        fun onDeleteCancelled()

        // Switch callbacks
        fun onSwitchSuccess()
        fun onSwitchError(message: String)
        fun onSwitchCancelled()
    }
}
