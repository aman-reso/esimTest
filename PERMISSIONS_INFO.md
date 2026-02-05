# eSIM Permissions Guide

## Important: WRITE_EMBEDDED_SUBSCRIPTIONS

The `WRITE_EMBEDDED_SUBSCRIPTIONS` permission is **NOT** available to regular third-party apps. This is a **system-level permission** that can only be granted to:

1. **System Apps** - Pre-installed apps signed with the platform key
2. **Carrier Apps** - Apps from mobile carriers with special privileges
3. **LPA Apps** - Local Profile Assistant apps provided by device manufacturers

## How eSIM Actually Works for Third-Party Apps

### The System Handles Everything

When your app calls `EuiccManager.downloadSubscription()`, the Android system:

1. ✅ Takes over the process
2. ✅ Shows system UI for user confirmation
3. ✅ Handles the actual download and installation
4. ✅ Manages all security and permissions internally
5. ✅ Returns the result to your app via PendingIntent

**You don't need special permissions** - the system does the heavy lifting!

## Permissions Actually Required

### 1. READ_PHONE_STATE ✅ Available to All Apps

```xml
<uses-permission android:name="android.permission.READ_PHONE_STATE" />
```

**Purpose:**
- Read device EID (eSIM Identifier)
- Check eSIM support status
- Get eUICC information

**How to Request:**
```kotlin
if (ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_PHONE_STATE
    ) != PackageManager.PERMISSION_GRANTED
) {
    // Request permission
    requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), REQUEST_CODE)
}
```

### 2. INTERNET ✅ Available to All Apps

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

**Purpose:**
- Download eSIM profiles from carrier servers
- Communicate with SM-DP+ servers

**Note:** This permission doesn't require runtime request (granted at install time)

## Permission Architecture

```
┌─────────────────────────────────────────┐
│         Your Third-Party App            │
│  (No WRITE_EMBEDDED_SUBSCRIPTIONS)      │
└────────────────┬────────────────────────┘
                 │
                 │ Calls EuiccManager API
                 ▼
┌─────────────────────────────────────────┐
│         Android System                   │
│  (Has all necessary permissions)         │
│  - Downloads profile                     │
│  - Installs to eUICC                    │
│  - Manages security                      │
└─────────────────────────────────────────┘
```

## Updated AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- Required permissions for eSIM operations -->
    <uses-permission android:name="android.permission.READ_PHONE_STATE" />
    <uses-permission android:name="android.permission.INTERNET" />
    
    <!-- eSIM feature declaration -->
    <uses-feature 
        android:name="android.hardware.telephony.euicc"
        android:required="false" />

    <application ...>
        <!-- Your app content -->
    </application>
</manifest>
```

## What Each Permission Does

### READ_PHONE_STATE

**Allows:**
- `euiccManager.eid` - Get device EID
- `euiccManager.isEnabled` - Check eSIM support
- `euiccManager.euiccInfo` - Get eUICC information

**Doesn't Allow:**
- Direct profile installation (handled by system)
- Profile deletion (handled by system)
- Profile switching (handled by system)

### INTERNET

**Allows:**
- Connection to carrier SM-DP+ servers
- Download profile metadata
- Communication during installation

**Note:** Actual download is performed by the system, not your app

## Runtime Permission Handling

### Correct Implementation

```kotlin
class MainActivity : ComponentActivity() {
    
    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            // Proceed with eSIM operations
            Toast.makeText(this, "Permissions granted", Toast.LENGTH_SHORT).show()
        } else {
            // Explain why permission is needed
            Toast.makeText(
                this,
                "Phone State permission is required to read device eSIM information",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun checkPermissions() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Request only READ_PHONE_STATE
            permissionsLauncher.launch(arrayOf(Manifest.permission.READ_PHONE_STATE))
        }
    }
}
```

## Common Misconceptions

### ❌ Misconception 1
"I need WRITE_EMBEDDED_SUBSCRIPTIONS to install eSIM profiles"

**✅ Reality:**
The system handles installation. Your app only triggers it via `EuiccManager.downloadSubscription()`.

### ❌ Misconception 2
"My app directly writes to the eUICC chip"

**✅ Reality:**
Only the Android system and carrier apps can write to eUICC. Your app makes API calls that the system fulfills.

### ❌ Misconception 3
"I can silently install eSIM profiles"

**✅ Reality:**
The system always shows UI for user confirmation. No silent installation is possible for security reasons.

## Security Model

### Why This Design?

1. **Security** - Prevents malicious apps from installing unauthorized profiles
2. **User Control** - Users must explicitly confirm all eSIM operations
3. **Privacy** - Carrier information is protected
4. **Compliance** - Meets regulatory requirements

### Permission Levels

| Permission Level | Who Has It | What They Can Do |
|-----------------|------------|------------------|
| **System** | Android OS | Everything |
| **Signature/Privileged** | Carrier apps, LPA | Direct eUICC access |
| **Normal** | Third-party apps | Trigger system operations |

## eSIM Operations Flow

### 1. Check Support
```kotlin
// ✅ No special permission needed beyond READ_PHONE_STATE
val isSupported = euiccManager.isEnabled
val eid = euiccManager.eid
```

### 2. Download Profile
```kotlin
// ✅ System takes over after this call
val subscription = DownloadableSubscription.forActivationCode(code)
euiccManager.downloadSubscription(subscription, true, callbackIntent)
```

### 3. System Shows UI
```
┌─────────────────────────┐
│   System Dialog         │
│                         │
│  Add mobile plan?       │
│  Carrier: Example Inc   │
│                         │
│  [Cancel]  [Add]        │
└─────────────────────────┘
```

### 4. Result Callback
```kotlin
// ✅ Your app receives result
override fun onReceive(context: Context?, intent: Intent?) {
    when (resultCode) {
        Activity.RESULT_OK -> // Success
        Activity.RESULT_CANCELED -> // User cancelled
        else -> // Error occurred
    }
}
```

## Testing Without Special Permissions

### What You Can Test

✅ Device eSIM support detection  
✅ EID display  
✅ Triggering download (system takes over)  
✅ Receiving callbacks  
✅ Error handling  
✅ User cancellation  

### What You Cannot Test

❌ Silent profile installation  
❌ Bypassing system UI  
❌ Direct eUICC access  
❌ Profile management without user consent  

## Alternative Approaches

### If You Need More Control

1. **Become a Carrier App**
   - Partner with mobile carriers
   - Get carrier privileges
   - Sign with carrier certificate

2. **Build System App**
   - Work with device manufacturers
   - Get signed with platform key
   - Include in system image

3. **Use Existing System Settings**
   - Direct users to system settings
   - Less control, better security
   - Recommended for most apps

## Recommended Permission Strategy

### For Most Apps (Recommended)

```kotlin
// Only request READ_PHONE_STATE
private fun requestMinimalPermissions() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.READ_PHONE_STATE),
                REQUEST_CODE
            )
        }
    }
}
```

### Explain to Users

```kotlin
AlertDialog.Builder(this)
    .setTitle("Permission Required")
    .setMessage(
        "This app needs Phone State permission to:\n\n" +
        "• Check if your device supports eSIM\n" +
        "• Read your device's eSIM ID (EID)\n" +
        "• Initiate eSIM profile installation\n\n" +
        "Note: Actual installation is handled securely by Android."
    )
    .setPositiveButton("Grant") { _, _ ->
        requestMinimalPermissions()
    }
    .show()
```

## Summary

| Aspect | Details |
|--------|---------|
| **Permission Needed** | `READ_PHONE_STATE` only |
| **Installation Method** | System-handled via `EuiccManager` |
| **User Confirmation** | Always required (system UI) |
| **Security** | Android system enforces all security |
| **Your App's Role** | Trigger and receive callbacks |

## Additional Resources

- [EuiccManager Documentation](https://developer.android.com/reference/android/telephony/euicc/EuiccManager)
- [Android Permissions Guide](https://developer.android.com/guide/topics/permissions/overview)
- [GSMA eSIM Specification](https://www.gsma.com/esim/)

---

**Key Takeaway:** Your app doesn't need `WRITE_EMBEDDED_SUBSCRIPTIONS`. The Android system handles all eSIM operations securely, and your app simply triggers and observes these operations with minimal permissions.
