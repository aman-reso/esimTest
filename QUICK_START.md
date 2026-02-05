# Quick Start Guide - eSIM App (Jetpack Compose)

Get your modern Compose-based eSIM app running in 5 minutes!

## Prerequisites

✅ Android Studio Hedgehog (2023.1.1) or later  
✅ Kotlin 2.0+ (for Compose compiler)  
✅ Physical Android device with eSIM support (Android 9.0+)  
✅ USB cable for device connection  
✅ eSIM activation code from your carrier (optional for testing)

## Step-by-Step Setup

### 1. Open Project
```bash
# Open this project in Android Studio
# File → Open → Select MyApplication9 folder
```

### 2. Sync Gradle
Click **"Sync Now"** when Android Studio prompts, or run:
```bash
./gradlew sync
```

### 3. Connect Device
- Enable **Developer Options** on your Android device
- Enable **USB Debugging**
- Connect device via USB
- Allow USB debugging when prompted

### 4. Build & Install
Click the **Run** button (▶) in Android Studio, or execute:
```bash
./gradlew installDebug
```

### 5. Grant Permissions
When the app launches:
- Allow **Phone State** permission
- Allow **Write Embedded Subscriptions** permission

## Testing the App

### Check eSIM Support
1. Open the app
2. Tap **"Check eSIM Support"**
3. View device information (EID, support status)

### Install eSIM Profile

#### Option A: Use Carrier Activation Code
1. Get activation code from your carrier (format: `LPA:1$server$id`)
2. Enter code in **"Activation Code"** field
3. Enter confirmation code if required (optional)
4. Tap **"Download & Install Profile"**
5. Wait for system dialog and confirm installation

#### Option B: Test Format (No Real Installation)
```
LPA:1$smdp.example.com$TEST-ACTIVATION-CODE-123
```
> Note: This won't install a real profile but tests code validation

### Manage Profiles
Tap **"Open eSIM Settings"** to:
- View installed profiles
- Switch between carriers
- Delete profiles
- Rename profiles

## Common Issues & Solutions

### "eSIM Not Supported"
**Cause**: Device doesn't have eSIM hardware or Android version < 9.0  
**Solution**: Use a compatible device (Pixel 3+, Galaxy S20+, etc.)

### "Permission Denied"
**Cause**: READ_PHONE_STATE permission not granted  
**Solution**: Grant permission when prompted, or go to Settings → Apps → eSIM Manager → Permissions → Enable Phone

### "Invalid Activation Code"
**Cause**: Malformed LPA code  
**Solution**: Verify format: `LPA:1$server$matching_id`

### "Connection Error"
**Cause**: No internet connection  
**Solution**: Connect to WiFi or mobile data

## Getting Activation Codes

### From Carriers:
- **AT&T**: Visit store or use app
- **T-Mobile**: Get from T-Mobile app
- **Verizon**: Use My Verizon app
- **Others**: Contact customer support

### QR Code Method:
Most carriers provide QR codes. The app will extract the activation code automatically when you scan them.

## Project Structure

```
app/src/main/
└── java/.../myapplication/
    ├── MainActivity.kt          # Main Compose UI
    ├── ESimManager.kt          # eSIM operations
    ├── ESimResultReceiver.kt   # Result handler
    ├── ESimUtils.kt            # Utilities
    ├── ESimViewModel.kt        # State management
    └── ui/theme/
        ├── Theme.kt            # Material 3 theme
        └── Type.kt             # Typography
```

## Key Features Implemented

✅ **Modern Jetpack Compose UI**  
✅ **Material 3 Design**  
✅ **Dynamic Color Theming** (Android 12+)  
✅ Device eSIM support detection  
✅ EID display with reactive updates  
✅ Profile download & installation  
✅ Activation code validation  
✅ Error handling with user-friendly messages  
✅ Permission management with ActivityResultContracts  
✅ Access to system eSIM settings  
✅ Dark theme support  

## Next Steps

1. **Test on Real Device**: Try installing an actual eSIM profile
2. **Customize Theme**: Modify colors in `ui/theme/Theme.kt`
3. **Add Composables**: Create custom UI components
4. **Add Features**: Implement profile management, QR scanning with Compose
5. **Animations**: Add Compose animations for better UX
6. **Branding**: Update app name, icon, and theme colors

## API Reference Quick Links

```kotlin
// Check support
eSimManager.isESimSupported()

// Get EID
eSimManager.getESimId()

// Download profile
eSimManager.downloadSubscription(activationCode)

// Open settings
eSimManager.openESimSettings()
```

## Testing Checklist

- [ ] App builds successfully
- [ ] Permissions granted
- [ ] eSIM support detected correctly
- [ ] EID displayed
- [ ] Activation code validation works
- [ ] Profile download initiated
- [ ] Error messages display properly
- [ ] Settings page opens

## Need Help?

📖 **Read the full guide**: See `README.md` for comprehensive documentation  
📚 **Technical details**: Check `ESIM_GUIDE.md` for implementation details  
🔧 **Troubleshooting**: Common issues covered in README  

## Production Checklist

Before releasing to production:
- [ ] Test with multiple carriers
- [ ] Handle all error cases
- [ ] Add analytics/logging
- [ ] Implement QR code scanning
- [ ] Add profile management UI
- [ ] Update app icon and branding
- [ ] Test on multiple devices
- [ ] Add user documentation
- [ ] Implement proper security
- [ ] Add crash reporting

## Support

For issues or questions:
- Check Android documentation
- Contact carrier for activation issues
- Review code comments
- Test on eSIM-compatible device

---

**Ready to build?** Run the app and start testing! 🚀

*Last Updated: February 2026*
