package com.knowledge.myapplication

import android.os.Build
import androidx.annotation.RequiresApi

/**
 * Utility class for eSIM operations and validation
 */
object ESimUtils {

    /**
     * Validate LPA activation code format
     * Format: LPA:1$activation.server.com$matching_id
     */
    fun isValidActivationCode(code: String): Boolean {
        if (code.isEmpty()) return false
        
        // Basic LPA format validation
        if (!code.startsWith("LPA:", ignoreCase = true)) {
            return false
        }
        
        val parts = code.split("$")
        return parts.size >= 2
    }

    /**
     * Extract server address from activation code
     */
    fun extractServerFromCode(code: String): String? {
        if (!isValidActivationCode(code)) return null
        
        val parts = code.split("$")
        return if (parts.size >= 2) parts[1] else null
    }

    /**
     * Extract matching ID from activation code
     */
    fun extractMatchingIdFromCode(code: String): String? {
        if (!isValidActivationCode(code)) return null
        
        val parts = code.split("$")
        return if (parts.size >= 3) parts[2] else null
    }

    /**
     * Format activation code for display
     */
    fun formatActivationCodeForDisplay(code: String): String {
        if (!isValidActivationCode(code)) return code
        
        val parts = code.split("$")
        return buildString {
            appendLine("LPA Version: ${parts[0]}")
            if (parts.size > 1) appendLine("Server: ${parts[1]}")
            if (parts.size > 2) appendLine("Matching ID: ${parts[2]}")
        }
    }

    /**
     * Check minimum Android version for eSIM
     */
    fun meetsMinimumVersion(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
    }

    /**
     * Get readable Android version name
     */
    fun getAndroidVersionName(): String {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> "Android 14+"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> "Android 13"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> "Android 12"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> "Android 11"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> "Android 10"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> "Android 9"
            else -> "Android ${Build.VERSION.SDK_INT}"
        }
    }

    /**
     * eSIM error codes and descriptions
     */
    @RequiresApi(Build.VERSION_CODES.P)
    object ErrorCodes {
        const val ERROR_INVALID_ACTIVATION_CODE = 1
        const val ERROR_CONNECTION_ERROR = 2
        const val ERROR_NO_PROFILES_AVAILABLE = 3
        const val ERROR_OPERATION_BUSY = 4
        const val ERROR_CARRIER_LOCKED = 5
        const val ERROR_UNSUPPORTED_VERSION = 6
        const val ERROR_TIME_OUT = 7
        
        fun getErrorDescription(errorCode: Int): String {
            return when (errorCode) {
                ERROR_INVALID_ACTIVATION_CODE -> 
                    "The activation code provided is invalid or malformed"
                ERROR_CONNECTION_ERROR -> 
                    "Cannot connect to the carrier's server. Check internet connection"
                ERROR_NO_PROFILES_AVAILABLE -> 
                    "No eSIM profiles are available for download"
                ERROR_OPERATION_BUSY -> 
                    "Another eSIM operation is in progress. Please wait"
                ERROR_CARRIER_LOCKED -> 
                    "Device is locked to a specific carrier"
                ERROR_UNSUPPORTED_VERSION -> 
                    "eSIM version not supported by this device"
                ERROR_TIME_OUT -> 
                    "Operation timed out. Please try again"
                else -> 
                    "Unknown error code: $errorCode"
            }
        }
    }

    /**
     * Common activation code examples for testing
     */
    object SampleCodes {
        // Test eSIM profile (Google's test server)
        const val TEST_PROFILE = "LPA:1\$prod.smdp-plus.rsp.goog\$052X-UFXS-CQIY-PNGL"
        
        const val EXAMPLE_FORMAT = "LPA:1\$smdp.example.com\$ACTIVATION-CODE-123"
        
        fun getExampleDescription(): String {
            return """
                eSIM Activation Code Format:
                
                LPA:1${'$'}SERVER_ADDRESS${'$'}MATCHING_ID
                
                Components:
                • LPA:1 - LPA protocol version
                • SERVER_ADDRESS - Carrier's SM-DP+ server
                • MATCHING_ID - Unique profile identifier
                
                Example:
                $EXAMPLE_FORMAT
                
                Test Code:
                $TEST_PROFILE
                
                Note: Get actual codes from your mobile carrier
            """.trimIndent()
        }
    }

    /**
     * eSIM profile status
     */
    enum class ProfileStatus {
        ACTIVE,
        INACTIVE,
        DOWNLOADING,
        ERROR,
        UNKNOWN
    }

    /**
     * Device capability check
     */
    data class ESimCapability(
        val isSupported: Boolean,
        val androidVersion: String,
        val apiLevel: Int,
        val meetsRequirement: Boolean,
        val message: String
    )

    /**
     * Get comprehensive eSIM capability information
     */
    fun getDeviceCapability(): ESimCapability {
        val apiLevel = Build.VERSION.SDK_INT
        val meetsRequirement = meetsMinimumVersion()
        
        return ESimCapability(
            isSupported = meetsRequirement,
            androidVersion = getAndroidVersionName(),
            apiLevel = apiLevel,
            meetsRequirement = meetsRequirement,
            message = if (meetsRequirement) {
                "Device supports eSIM (Android 9.0+)"
            } else {
                "Device requires Android 9.0 (API 28) or higher for eSIM support"
            }
        )
    }
}
