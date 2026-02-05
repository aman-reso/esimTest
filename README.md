# eSIM Native Installation - Android App (Jetpack Compose)

A comprehensive Android application for managing eSIM (embedded SIM) profiles with native installation capabilities, built entirely with **Jetpack Compose** and **Material 3**.

## Features

- ✅ **Modern Jetpack Compose UI** with Material 3
- ✅ **Dynamic Theming** - Supports Android 12+ Material You
- ✅ **Dark Mode** - Full dark theme support
- ✅ Check eSIM device support with reactive UI
- ✅ Display device EID (eSIM Identifier)
- ✅ Download and install eSIM profiles
- ✅ Support for activation codes and QR codes
- ✅ Real-time operation status feedback
- ✅ Comprehensive error handling with user-friendly messages
- ✅ Access to device eSIM settings
- ✅ Modern permission management with ActivityResultContracts
- ✅ Smooth animations and transitions
- ✅ Responsive and accessible UI

## Requirements

- **Android Version**: Android 9.0 (API 28) or higher
- **Device**: Must support eSIM hardware
- **Permissions**: 
  - `READ_PHONE_STATE` (to check eSIM support and read EID)
  - `INTERNET` (for profile download)
  - ⚠️ **Note**: `WRITE_EMBEDDED_SUBSCRIPTIONS` is NOT needed - it's a system-level permission not available to third-party apps

## Project Structure

```
app/src/main/java/com/knowledge/myapplication/
├── MainActivity.kt              # Main Compose UI and activity
├── ESimManager.kt              # Core eSIM operations manager
├── ESimResultReceiver.kt       # Broadcast receiver for operation results
├── ESimUtils.kt                # Utility functions and validators
├── ESimViewModel.kt            # ViewModel for state management
└── ui/
    └── theme/
        ├── Theme.kt            # Material 3 theme configuration
        └── Type.kt             # Typography definitions
```

## Key Components

### 1. ESimManager
Main class for eSIM operations:
- Check device eSIM support
- Get EID and device information
- Download and install eSIM profiles
- Delete subscriptions
- Switch between profiles
- Open system eSIM settings

### 2. ESimResultReceiver
Handles callbacks for eSIM operations:
- Download success/error/cancellation
- Delete confirmation
- Profile switch results
- Detailed error messages

### 3. MainActivity (Jetpack Compose)
Modern declarative UI:
- Material 3 components and theming
- Reactive state management
- Display device eSIM capabilities
- Input activation codes with validation
- Trigger profile installation
- Show operation results with toasts
- Dynamic color theming support

### 4. ESimUtils
Utility functions:
- Validate activation codes
- Format display information
- Error code descriptions
- Device capability checks

## How to Use

### 1. Check eSIM Support
```kotlin
val eSimManager = ESimManager(context)
val isSupported = eSimManager.isESimSupported()
val eid = eSimManager.getESimId()
```

### 2. Download eSIM Profile
```kotlin
// Using activation code
val activationCode = "LPA:1$smdp.carrier.com$MATCHING-ID"
val pendingIntent = eSimManager.downloadSubscription(activationCode)

// With confirmation code
val pendingIntent = eSimManager.downloadSubscription(
    activationCode = activationCode,
    confirmationCode = "123456"
)
```

### 3. Handle Results
Implement `ESimResultCallback` interface:
```kotlin
override fun onDownloadSuccess() {
    // Profile installed successfully
}

override fun onDownloadError(message: String) {
    // Handle error
}
```

## Activation Code Format

eSIM activation codes follow the LPA (Local Profile Assistant) format:

```
LPA:1$SERVER_ADDRESS$MATCHING_ID
```

**Example:**
```
LPA:1$smdp.example.com$ACTIVATION-CODE-123
```

**Components:**
- `LPA:1` - Protocol version
- `SERVER_ADDRESS` - Carrier's SM-DP+ server
- `MATCHING_ID` - Unique profile identifier

## 🧪 Test Code Included!

The app includes a **built-in test eSIM code** for easy testing:

```
LPA:1$prod.smdp-plus.rsp.goog$052X-UFXS-CQIY-PNGL
```

### Quick Test
1. Open the app
2. Tap the **"Test Code"** button (🧪)
3. Tap **"Download & Install Profile"**
4. Follow system prompts

See `TEST_CODE_INFO.md` for detailed testing guide.

## Getting Activation Codes

To get an eSIM activation code:

1. **Contact Your Carrier**: Request an eSIM profile from your mobile carrier
2. **QR Code**: Most carriers provide a QR code containing the activation code
3. **Manual Entry**: You can also receive the activation code via email or SMS

### Popular Carriers with eSIM Support:
- AT&T
- T-Mobile
- Verizon
- Vodafone
- Orange
- And many more worldwide

## Testing on Device

### Prerequisites:
1. **Physical Device**: eSIM requires real hardware (emulators don't support eSIM)
2. **Android 9.0+**: Device must run Android Pie or higher
3. **eSIM Hardware**: Device must have eSIM chip (check device specifications)

### Devices with eSIM Support:
- Google Pixel 3 and newer
- Samsung Galaxy S20 and newer
- iPhone XS and newer (for iOS comparison)
- Many other modern smartphones

## Building the App

1. **Clone or open the project in Android Studio**

2. **Ensure Compose is enabled**:
   - Requires Android Studio Hedgehog (2023.1.1) or later
   - Kotlin 2.0+ for Compose compiler

3. **Sync Gradle**:
   ```bash
   ./gradlew sync
   ```

4. **Build the app**:
   ```bash
   ./gradlew build
   ```

5. **Install on device**:
   ```bash
   ./gradlew installDebug
   ```

## Compose UI Stack

- **Jetpack Compose** - Modern declarative UI
- **Material 3** - Latest Material Design
- **Compose BOM** - 2024.02.00
- **Activity Compose** - 1.8.2
- **Lifecycle Compose** - 2.7.0

## Permissions

The app requests these permissions:

```xml
<uses-permission android:name="android.permission.READ_PHONE_STATE" />
<uses-permission android:name="android.permission.INTERNET" />
```

### Important: Why No WRITE_EMBEDDED_SUBSCRIPTIONS?

The `WRITE_EMBEDDED_SUBSCRIPTIONS` permission is **NOT** available to third-party apps. It's a system-level permission reserved for:
- System apps signed with the platform key
- Carrier apps with special privileges
- Device manufacturer LPA apps

**Your app doesn't need it!** When you call `EuiccManager.downloadSubscription()`, the Android system handles the actual installation with its own permissions. Your app only:
1. Triggers the download
2. Receives callbacks about the result
3. The system shows UI for user confirmation

See `PERMISSIONS_INFO.md` for detailed explanation.

## Error Handling

Common errors and solutions:

| Error | Cause | Solution |
|-------|-------|----------|
| Invalid Activation Code | Malformed LPA code | Verify code format and get new code from carrier |
| Connection Error | No internet | Check network connection |
| Device Not Supported | No eSIM hardware | Use eSIM-compatible device |
| Carrier Locked | Device locked | Contact carrier to unlock device |
| Operation Busy | Another operation running | Wait for current operation to complete |

## API Reference

### ESimManager Methods

```kotlin
// Check support
fun isESimSupported(): Boolean

// Get device info
fun getESimId(): String?
fun getESimInfo(): EuiccInfo?

// Install profile
fun downloadSubscription(
    activationCode: String,
    confirmationCode: String? = null
): PendingIntent?

// Delete profile
fun deleteSubscription(subscriptionId: Int): PendingIntent?

// Switch profile
fun switchSubscription(subscriptionId: Int): PendingIntent?

// Open settings
fun openESimSettings()
```

## Security Considerations

- Activation codes should be kept secure
- Confirmation codes (when required) provide additional security
- Always download profiles over secure connections
- Validate activation codes before processing

## Troubleshooting

### App doesn't detect eSIM support
- Verify device has eSIM hardware
- Check Android version (must be 9.0+)
- Ensure all permissions are granted

### Profile download fails
- Verify activation code is correct
- Check internet connection
- Ensure no other eSIM operation is in progress
- Contact carrier if code is invalid

### Cannot access eSIM settings
- Grant required permissions
- Some OEMs may have different settings paths

## Resources

- [Android EuiccManager Documentation](https://developer.android.com/reference/android/telephony/euicc/EuiccManager)
- [GSMA eSIM Specification](https://www.gsma.com/esim/)
- [Android Developer Guide](https://developer.android.com/)

## License

This project is open source and available for educational and commercial use.

## Support

For issues, questions, or contributions:
- Create an issue in the repository
- Check Android documentation
- Contact your carrier for activation code issues

## Version History

- **v1.0.0** - Initial release
  - eSIM support detection
  - Profile download and installation
  - Error handling and callbacks
  - Modern UI implementation

## Notes

- This app provides the framework for eSIM management
- Actual eSIM profiles must be obtained from mobile carriers
- Test on real devices with eSIM support
- Some features may vary by device manufacturer

---

**Built with ❤️ using Kotlin and Android SDK**
