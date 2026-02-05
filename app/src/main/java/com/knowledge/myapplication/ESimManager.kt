package com.knowledge.myapplication

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.euicc.DownloadableSubscription
import android.telephony.euicc.EuiccInfo
import android.telephony.euicc.EuiccManager
import androidx.annotation.RequiresApi

/**
 * eSIM Manager to handle all eSIM related operations
 * Requires Android 9.0 (API 28) or higher
 */
@RequiresApi(Build.VERSION_CODES.P)
class ESimManager(private val context: Context) {

    private val euiccManager: EuiccManager? = 
        context.getSystemService(Context.EUICC_SERVICE) as? EuiccManager

    companion object {
        const val ACTION_DOWNLOAD_SUBSCRIPTION = "com.knowledge.myapplication.DOWNLOAD_SUBSCRIPTION"
        const val ACTION_DELETE_SUBSCRIPTION = "com.knowledge.myapplication.DELETE_SUBSCRIPTION"
        const val ACTION_SWITCH_SUBSCRIPTION = "com.knowledge.myapplication.SWITCH_SUBSCRIPTION"
        
        const val REQUEST_CODE_DOWNLOAD = 1001
        const val REQUEST_CODE_DELETE = 1002
        const val REQUEST_CODE_SWITCH = 1003
    }

    /**
     * Check if the device supports eSIM
     */
    fun isESimSupported(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            euiccManager?.isEnabled == true
        } else {
            false
        }
    }

    /**
     * Get eSIM ID (EID)
     */
    fun getESimId(): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            euiccManager?.eid
        } else {
            null
        }
    }

    /**
     * Get eSIM information
     */
    fun getESimInfo(): EuiccInfo? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            euiccManager?.euiccInfo
        } else {
            null
        }
    }

    /**
     * Download and install eSIM profile using activation code
     * @param activationCode LPA activation code (e.g., LPA:1$activation.code.from.carrier$matching_id)
     * @param confirmationCode Optional confirmation code for the profile
     */
    fun downloadSubscription(
        activationCode: String,
        confirmationCode: String? = null
    ): PendingIntent? {
        if (!isESimSupported()) {
            return null
        }

        return try {
            val subscription = DownloadableSubscription.forActivationCode(activationCode)
            
            // Set confirmation code if provided
            confirmationCode?.let {
                subscription.encodedActivationCode
            }

            val intent = Intent(ACTION_DOWNLOAD_SUBSCRIPTION).apply {
                setPackage(context.packageName)
            }

            val callbackIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_DOWNLOAD,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            euiccManager?.downloadSubscription(subscription, true, callbackIntent)
            callbackIntent
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Download subscription using QR code data
     */
    fun downloadSubscriptionFromQrCode(qrCodeData: String): PendingIntent? {
        return downloadSubscription(qrCodeData)
    }

    /**
     * Delete an eSIM subscription
     * @param subscriptionId The ID of the subscription to delete
     */
    fun deleteSubscription(subscriptionId: Int): PendingIntent? {
        if (!isESimSupported()) {
            return null
        }

        return try {
            val intent = Intent(ACTION_DELETE_SUBSCRIPTION).apply {
                setPackage(context.packageName)
            }

            val callbackIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_DELETE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            euiccManager?.deleteSubscription(subscriptionId, callbackIntent)
            callbackIntent
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Switch to a different eSIM subscription
     * @param subscriptionId The ID of the subscription to switch to
     */
    fun switchSubscription(subscriptionId: Int): PendingIntent? {
        if (!isESimSupported()) {
            return null
        }

        return try {
            val intent = Intent(ACTION_SWITCH_SUBSCRIPTION).apply {
                setPackage(context.packageName)
            }

            val callbackIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_SWITCH,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            euiccManager?.switchToSubscription(subscriptionId, callbackIntent)
            callbackIntent
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Open eSIM settings
     */
    fun openESimSettings() {
        try {
            val intent = Intent("android.settings.EUICC_SETTINGS")
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Get OS version of the eUICC
     */
    fun getOsVersion(): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            euiccManager?.euiccInfo?.osVersion
        } else {
            null
        }
    }
}
