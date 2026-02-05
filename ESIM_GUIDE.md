# eSIM Implementation Guide

## Overview

This document provides a comprehensive guide to understanding and implementing eSIM functionality in Android applications.

## What is eSIM?

**eSIM (embedded SIM)** is a digital SIM that allows you to activate a cellular plan from your carrier without using a physical SIM card. Key features include:

- **Digital**: No physical card needed
- **Programmable**: Download multiple carrier profiles
- **Flexible**: Switch between carriers easily
- **Secure**: Uses encrypted profiles

## Technical Architecture

### 1. Hardware Layer
- **eUICC Chip**: Embedded Universal Integrated Circuit Card
- **Secure Element**: Stores carrier profiles
- **Antenna**: Connects to cellular networks

### 2. Software Layer
- **LPA (Local Profile Assistant)**: Client-side profile manager
- **SM-DP+ Server**: Carrier's profile distribution server
- **EuiccManager API**: Android's eSIM management API

### 3. Communication Flow

```
Mobile Device (LPA)
      ↓
   Internet
      ↓
Carrier SM-DP+ Server
      ↓
Profile Download
      ↓
eUICC Installation
      ↓
Network Activation
```

## Android eSIM APIs

### EuiccManager
Main class for eSIM operations (API 28+):

```kotlin
val euiccManager = context.getSystemService(Context.EUICC_SERVICE) as EuiccManager

// Check if eSIM is enabled
val isEnabled: Boolean = euiccManager.isEnabled

// Get EID
val eid: String? = euiccManager.eid

// Get eUICC info
val info: EuiccInfo? = euiccManager.euiccInfo
```

### Key Methods

#### 1. Download Subscription
```kotlin
fun downloadSubscription(
    subscription: DownloadableSubscription,
    switchAfterDownload: Boolean,
    callbackIntent: PendingIntent
)
```

#### 2. Delete Subscription
```kotlin
fun deleteSubscription(
    subscriptionId: Int,
    callbackIntent: PendingIntent
)
```

#### 3. Switch Subscription
```kotlin
fun switchToSubscription(
    subscriptionId: Int,
    callbackIntent: PendingIntent
)
```

## Implementation Steps

### Step 1: Add Permissions

```xml
<uses-permission android:name="android.permission.WRITE_EMBEDDED_SUBSCRIPTIONS" />
<uses-permission android:name="android.permission.READ_PHONE_STATE" />
<uses-permission android:name="android.permission.INTERNET" />

<uses-feature 
    android:name="android.hardware.telephony.euicc"
    android:required="false" />
```

### Step 2: Check Device Support

```kotlin
fun checkESimSupport(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        return false
    }
    
    val euiccManager = context.getSystemService(Context.EUICC_SERVICE) as? EuiccManager
    return euiccManager?.isEnabled == true
}
```

### Step 3: Create Downloadable Subscription

```kotlin
val activationCode = "LPA:1$smdp.carrier.com$MATCHING-ID"
val subscription = DownloadableSubscription.forActivationCode(activationCode)
```

### Step 4: Register Broadcast Receiver

```kotlin
class ESimReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val resultCode = resultCode
        val detailedCode = intent?.getIntExtra(
            EuiccManager.EXTRA_EMBEDDED_SUBSCRIPTION_DETAILED_CODE, 
            0
        )
        
        when (resultCode) {
            Activity.RESULT_OK -> {
                // Success
            }
            Activity.RESULT_CANCELED -> {
                // User cancelled
            }
            else -> {
                // Error occurred
            }
        }
    }
}
```

### Step 5: Initiate Download

```kotlin
val intent = Intent(ACTION_DOWNLOAD)
val pendingIntent = PendingIntent.getBroadcast(
    context,
    REQUEST_CODE,
    intent,
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
)

euiccManager.downloadSubscription(subscription, true, pendingIntent)
```

## LPA Activation Code Format

### Standard Format
```
LPA:1$SM-DP+_ADDRESS$MATCHING_ID$[CONFIRMATION_CODE]
```

### Components Breakdown

1. **Protocol Version** (`LPA:1`)
   - LPA protocol version identifier
   - Currently version 1

2. **SM-DP+ Address** 
   - Server address for profile download
   - Example: `smdp.carrier.com`

3. **Matching ID**
   - Unique identifier for the profile
   - Provided by carrier

4. **Confirmation Code** (Optional)
   - Additional security layer
   - Required by some carriers

### Real-World Examples

```
# Basic Format
LPA:1$smdp.gsma.com$ACTIVATION123

# With Confirmation Code
LPA:1$smdp.operator.com$PROFILE456$123456

# Full Example
LPA:1$prod.smdp.rsp.goog$8901240197608900001$123
```

## QR Code Integration

### QR Code Structure
eSIM QR codes contain the LPA activation code:

```
┌─────────────────────┐
│  ▄▄▄▄▄▄▄  ▄  ▄▄▄▄▄▄│
│  █ ▄▄▄ █ ▀▀  █ ▄▄▄ │
│  █ ███ █ ██  █ ███ │
│  █▄▄▄▄▄█ █▀  █▄▄▄▄▄│
│  ▄▄  ▄▄  ▄▄▄▄   ▄▄▄│
│  LPA:1$server$id    │
└─────────────────────┘
```

### Scanning QR Codes

To implement QR code scanning:

```kotlin
// Use ML Kit or ZXing library
dependencies {
    implementation 'com.google.mlkit:barcode-scanning:17.2.0'
}

// Scanner implementation
val scanner = BarcodeScanning.getClient()
scanner.process(image)
    .addOnSuccessListener { barcodes ->
        for (barcode in barcodes) {
            val activationCode = barcode.rawValue
            // Use the activation code
        }
    }
```

## Error Handling

### Common Error Codes

| Code | Constant | Description | Solution |
|------|----------|-------------|----------|
| 1 | ERROR_INVALID_ACTIVATION_CODE | Invalid LPA code | Verify code format |
| 2 | ERROR_CONNECTION_ERROR | Network issue | Check connectivity |
| 3 | ERROR_NO_PROFILES_AVAILABLE | No profiles found | Contact carrier |
| 4 | ERROR_OPERATION_BUSY | Another operation active | Wait and retry |
| 5 | ERROR_CARRIER_LOCKED | Device locked | Unlock device |
| 6 | ERROR_UNSUPPORTED_VERSION | eUICC version mismatch | Update firmware |
| 7 | ERROR_TIME_OUT | Operation timeout | Retry operation |

### Error Handling Best Practices

```kotlin
fun handleESimError(errorCode: Int, detailedCode: Int): String {
    return when (errorCode) {
        EuiccManager.EMBEDDED_SUBSCRIPTION_RESULT_ERROR -> {
            when (detailedCode) {
                EuiccManager.ERROR_INVALID_ACTIVATION_CODE -> {
                    "Please check your activation code and try again"
                }
                EuiccManager.ERROR_CONNECTION_ERROR -> {
                    "Connection failed. Please check your internet connection"
                }
                // Handle other error codes
                else -> "An error occurred: $detailedCode"
            }
        }
        EuiccManager.EMBEDDED_SUBSCRIPTION_RESULT_RESOLVABLE_ERROR -> {
            "Please follow the on-screen instructions"
        }
        else -> "Unknown error occurred"
    }
}
```

## Testing

### Test Environment Setup

1. **Device Requirements**
   - Physical device with eSIM support
   - Android 9.0 or higher
   - Active internet connection

2. **Test Carrier Profiles**
   - Use test profiles from carriers
   - Some carriers provide sandbox environments
   - Test with various activation codes

3. **Test Scenarios**
   ```
   ✓ Check device support
   ✓ Display EID
   ✓ Download valid profile
   ✓ Handle invalid activation code
   ✓ Test without internet
   ✓ Cancel operation
   ✓ Switch between profiles
   ✓ Delete profile
   ```

### Debugging Tips

```kotlin
// Enable verbose logging
Log.d("eSIM", "EID: ${euiccManager.eid}")
Log.d("eSIM", "OS Version: ${euiccManager.euiccInfo?.osVersion}")
Log.d("eSIM", "Is Enabled: ${euiccManager.isEnabled}")

// Test with ADB
adb logcat | grep -i euicc
```

## Best Practices

### 1. User Experience
- Clear error messages
- Show progress indicators
- Provide help documentation
- Allow operation cancellation

### 2. Security
- Validate activation codes
- Use HTTPS for downloads
- Don't log sensitive data
- Handle permissions properly

### 3. Error Recovery
- Implement retry logic
- Provide fallback options
- Handle network failures
- Save operation state

### 4. Performance
- Run operations asynchronously
- Show loading indicators
- Cache device information
- Avoid UI blocking

## Advanced Features

### 1. Multiple Profiles
```kotlin
// List all subscriptions
val subscriptionManager = context.getSystemService(
    Context.TELEPHONY_SUBSCRIPTION_SERVICE
) as SubscriptionManager

val subscriptions = subscriptionManager.availableSubscriptionInfoList
```

### 2. Profile Switching
```kotlin
// Switch to specific subscription
euiccManager.switchToSubscription(
    subscriptionId,
    callbackIntent
)
```

### 3. Profile Management
```kotlin
// Enable/Disable profiles
// Delete unused profiles
// Update profile information
```

## Carrier Integration

### Working with Carriers

1. **Registration**
   - Register your app with carriers
   - Obtain test credentials
   - Set up SM-DP+ access

2. **Profile Distribution**
   - Receive activation codes
   - Handle QR code generation
   - Manage profile inventory

3. **Support**
   - Provide carrier contact info
   - Handle activation issues
   - Guide users through setup

## Platform Differences

### iOS vs Android

| Feature | Android | iOS |
|---------|---------|-----|
| API | EuiccManager | CoreTelephony |
| Min Version | Android 9 | iOS 12.1 |
| QR Support | Yes | Yes |
| Multiple Profiles | Yes | Yes |

## Future Considerations

- **5G Support**: Enhanced eSIM for 5G networks
- **IoT Devices**: eSIM for connected devices
- **Wearables**: Standalone eSIM on smartwatches
- **Remote SIM Provisioning**: Enhanced remote management

## Resources

### Official Documentation
- [Android EuiccManager](https://developer.android.com/reference/android/telephony/euicc/EuiccManager)
- [GSMA eSIM Specification](https://www.gsma.com/esim/)

### Libraries
- [Google ML Kit](https://developers.google.com/ml-kit) - QR scanning
- [ZXing](https://github.com/zxing/zxing) - Barcode processing

### Tools
- [eSIM Profile Manager](https://www.gsma.com/esim/esim-profile-manager/)
- Android Studio Device Explorer

## Conclusion

eSIM technology is transforming mobile connectivity. This implementation provides a solid foundation for building eSIM-enabled Android applications. Remember to:

- Test on real devices
- Handle errors gracefully
- Provide clear user guidance
- Follow security best practices
- Stay updated with carrier requirements

---

**Document Version**: 1.0  
**Last Updated**: February 2026  
**Target Android API**: 28+
