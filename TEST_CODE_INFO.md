# Test eSIM Code - Quick Testing Guide

## 🧪 Test Code Included

The app now includes a **built-in test eSIM activation code** for easy testing!

### Test Code Details

```
LPA:1$prod.smdp-plus.rsp.goog$052X-UFXS-CQIY-PNGL
```

**Server**: `prod.smdp-plus.rsp.goog` (Google's test server)  
**Profile ID**: `052X-UFXS-CQIY-PNGL`

## 🚀 How to Use the Test Code

### Method 1: Using the "Test Code" Button

1. Open the app
2. Scroll to **"Install eSIM Profile"** card
3. Tap the **"Test Code"** button (with science flask icon)
4. The test code will automatically populate the activation field
5. Read the info dialog that appears
6. Tap **"Download & Install Profile"**
7. Follow the system prompts

### Method 2: Manual Entry

If you prefer to type it manually:

```
LPA:1$prod.smdp-plus.rsp.goog$052X-UFXS-CQIY-PNGL
```

## 📱 UI Features Added

### New "Test Code" Button
- Located next to "QR Info" button
- Science flask icon (🧪)
- One-tap to load test code
- Shows informational dialog

### Test Dialog
- Displays the full test code
- Explains what the code is for
- Warns about compatibility
- Professional Material 3 design

## ⚠️ Important Notes

### What This Test Code Does

✅ **Validates** your eSIM implementation  
✅ **Tests** the download flow  
✅ **Verifies** system integration  
✅ **Demonstrates** UI behavior  

### What It Doesn't Guarantee

❌ **May not work** on all devices  
❌ **May not work** with all carriers  
❌ **Not a real** production profile  
❌ **Device/carrier dependent**  

### Expected Behavior

When you use this test code:

1. **App validates** the format ✅
2. **System dialog** appears asking for confirmation
3. One of three things happens:
   - **Success**: Profile downloads and installs
   - **Error**: Carrier/device incompatibility
   - **Cancel**: User cancels the operation

## 🔍 Testing Scenarios

### Scenario 1: Successful Test
```
User taps "Test Code" → 
Code loads → 
Taps "Download & Install" → 
System dialog appears → 
User confirms → 
Profile downloads → 
Success toast
```

### Scenario 2: Device Incompatibility
```
User taps "Test Code" → 
Code loads → 
Taps "Download & Install" → 
System dialog appears → 
Error message → 
"Connection error" or "Not available"
```

### Scenario 3: User Cancellation
```
User taps "Test Code" → 
Code loads → 
Taps "Download & Install" → 
System dialog appears → 
User cancels → 
"Download cancelled" message
```

## 🎯 What to Test

### ✅ UI Testing
- [ ] Test Code button appears
- [ ] Button is properly styled
- [ ] Icon renders correctly
- [ ] Dialog shows on tap
- [ ] Code populates field

### ✅ Functionality Testing
- [ ] Code format is valid
- [ ] Download process starts
- [ ] System dialog appears
- [ ] Error handling works
- [ ] Toast messages display

### ✅ Flow Testing
- [ ] Can load test code multiple times
- [ ] Can edit loaded code
- [ ] Can clear and reload
- [ ] Cancel button works
- [ ] Retry after error works

## 📋 Code Location

The test code is defined in:

```kotlin
// ESimUtils.kt
object SampleCodes {
    const val TEST_PROFILE = "LPA:1$prod.smdp-plus.rsp.goog$052X-UFXS-CQIY-PNGL"
}
```

### Easy to Update

Want to use a different test code? Simply change it in `ESimUtils.kt`:

```kotlin
object SampleCodes {
    const val TEST_PROFILE = "LPA:1$your.server$your-code"
}
```

## 🌟 Why This Feature is Useful

### For Developers
- **Quick testing** without typing long codes
- **Consistent** test data across runs
- **Easy debugging** with known inputs
- **Demo-ready** for presentations

### For Users
- **Try before buy** - test the flow
- **Understand process** - see how it works
- **Build confidence** - practice installation
- **Educational** - learn about eSIM

## 🔧 Customization

### Add More Test Codes

You can extend the feature to include multiple test codes:

```kotlin
object SampleCodes {
    const val TEST_PROFILE_GOOGLE = "LPA:1$prod.smdp-plus.rsp.goog$052X-UFXS-CQIY-PNGL"
    const val TEST_PROFILE_CARRIER_A = "LPA:1$carrier-a.com$TEST-123"
    const val TEST_PROFILE_CARRIER_B = "LPA:1$carrier-b.com$TEST-456"
    
    fun getAllTestCodes(): List<Pair<String, String>> {
        return listOf(
            "Google Test" to TEST_PROFILE_GOOGLE,
            "Carrier A Test" to TEST_PROFILE_CARRIER_A,
            "Carrier B Test" to TEST_PROFILE_CARRIER_B
        )
    }
}
```

### Add Test Code Picker

Create a dropdown or dialog to select from multiple test codes:

```kotlin
@Composable
fun TestCodePickerDialog(
    onCodeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Test Code") },
        text = {
            Column {
                ESimUtils.SampleCodes.getAllTestCodes().forEach { (name, code) ->
                    TextButton(onClick = { 
                        onCodeSelected(code)
                        onDismiss()
                    }) {
                        Text(name)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
```

## 📱 Real-World Usage

### Getting Real Carrier Codes

For actual eSIM activation, contact:

1. **Your Mobile Carrier**
   - Visit carrier website
   - Call customer support
   - Visit retail store

2. **Common Carriers**
   - AT&T: att.com/esim
   - T-Mobile: t-mobile.com/esim
   - Verizon: verizon.com/esim
   - Vodafone: vodafone.com/esim

3. **eSIM Providers**
   - Airalo (travel eSIM)
   - Truphone (international)
   - GigSky (data plans)

### Code Format

All carrier codes follow the same format:
```
LPA:1$carrier.server.com$UNIQUE-PROFILE-ID
```

## 🎨 UI Implementation

### Button Style
```kotlin
OutlinedButton(
    onClick = onUseTestCode,
    modifier = Modifier.weight(1f)
) {
    Icon(
        imageVector = Icons.Outlined.Science,
        contentDescription = null,
        modifier = Modifier.size(18.dp)
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text("Test Code", style = MaterialTheme.typography.bodySmall)
}
```

### Dialog Implementation
```kotlin
AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
        Icon(
            imageVector = Icons.Outlined.Science,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
    },
    title = { Text("Test eSIM Code Loaded") },
    text = { /* Code display and info */ },
    confirmButton = {
        TextButton(onClick = onDismiss) {
            Text("Got It")
        }
    }
)
```

## 🚀 Quick Test Workflow

### 1-Minute Test
1. Build and install app
2. Open app
3. Tap "Check eSIM Support"
4. Tap "Test Code" button
5. Tap "Download & Install Profile"
6. Observe system behavior

### Full Test Cycle
1. Clean install
2. Grant permissions
3. Check eSIM support
4. Load test code
5. Attempt download
6. Verify error handling
7. Test cancellation
8. Retry with modifications
9. Check settings integration
10. Document results

## 📊 Test Results Template

```markdown
## Test Run: [Date]

**Device**: [Model]
**Android**: [Version]
**Carrier**: [Name]

### Results
- [ ] Test code loaded successfully
- [ ] System dialog appeared
- [ ] Profile download: [Success/Failed/Cancelled]
- [ ] Error message: [If any]
- [ ] UI behavior: [Normal/Issues]

### Notes
[Any observations]
```

## 🎓 Learning Opportunity

This test feature demonstrates:
- ✅ Constants management in Kotlin
- ✅ Dialog implementation in Compose
- ✅ User flow design
- ✅ Error handling patterns
- ✅ Material 3 UI components

## 🔗 Related Files

- `ESimUtils.kt` - Contains test code constant
- `MainActivity.kt` - Test button and dialog UI
- `ESimManager.kt` - Download functionality
- `ESimResultReceiver.kt` - Result handling

---

**Test Code Added**: February 2026  
**Purpose**: Development and Testing  
**Status**: ✅ Ready to Use  
**Source**: Google RSP Test Server

**Happy Testing! 🧪**
