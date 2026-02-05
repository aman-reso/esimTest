# eSIM Native Installation - Jetpack Compose Edition

A modern Android application for managing eSIM (embedded SIM) profiles built entirely with **Jetpack Compose** and Material 3 Design.

## 🎨 UI Stack

- **Jetpack Compose** - Modern declarative UI toolkit
- **Material 3** - Latest Material Design components
- **Dynamic Theming** - Supports Android 12+ dynamic colors
- **Dark Theme** - Full dark mode support

## ✨ Features

- ✅ Modern Material 3 UI with Compose
- ✅ Reactive state management
- ✅ Dynamic color theming (Android 12+)
- ✅ Device eSIM support detection
- ✅ EID display with real-time updates
- ✅ Profile download & installation
- ✅ Activation code validation
- ✅ Comprehensive error handling
- ✅ Permission management with ActivityResultContracts
- ✅ System eSIM settings integration
- ✅ Smooth animations and transitions

## 📱 Screenshots

The app features:
- **Device Information Card** - Shows eSIM support, EID, and OS version
- **Profile Installation Card** - Input for activation and confirmation codes
- **Settings Card** - Quick access to system eSIM settings
- **Info Dialog** - QR code instructions and help

## 🏗️ Architecture

### Compose UI Structure

```
MainActivity.kt
├── ESimManagerTheme (Material 3 Theme)
└── ESimManagerScreen (Main Screen)
    ├── DeviceInfoCard
    ├── ProfileInstallationCard
    ├── SettingsCard
    ├── InfoFooter
    └── QrCodeInfoDialog
```

### Key Files

```
app/src/main/java/com/knowledge/myapplication/
├── MainActivity.kt                  # Main Compose UI
├── ESimManager.kt                   # eSIM operations manager
├── ESimResultReceiver.kt            # Broadcast receiver
├── ESimUtils.kt                     # Utility functions
├── ESimViewModel.kt                 # State management
└── ui/
    └── theme/
        ├── Theme.kt                 # Material 3 theme
        └── Type.kt                  # Typography definitions
```

## 🚀 Getting Started

### 1. Build Dependencies

The project uses Jetpack Compose with Kotlin 2.0+:

```kotlin
// build.gradle.kts (app)
android {
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Compose BOM
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
}
```

### 2. Run the App

```bash
# Sync Gradle
./gradlew sync

# Build and install
./gradlew installDebug
```

### 3. Test on Device

- Requires physical device with eSIM (Android 9.0+)
- Grant required permissions
- Test with carrier activation codes

## 🎯 Compose Components

### 1. ESimManagerScreen

Main screen composable with scaffold structure:

```kotlin
@Composable
fun ESimManagerScreen(
    eSimManager: ESimManager,
    onShowToast: (String) -> Unit
)
```

Features:
- Top app bar with Material 3 colors
- Scrollable content with cards
- State hoisting for reactivity
- Dialog management

### 2. DeviceInfoCard

Displays device eSIM capabilities:

```kotlin
@Composable
fun DeviceInfoCard(
    eSimSupported: Boolean?,
    eSimId: String?,
    eSimInfo: String?,
    onCheckSupport: () -> Unit
)
```

Shows:
- eSIM support status with color coding
- Device EID
- OS version information
- Check support button

### 3. ProfileInstallationCard

Profile download interface:

```kotlin
@Composable
fun ProfileInstallationCard(
    activationCode: String,
    onActivationCodeChange: (String) -> Unit,
    confirmationCode: String,
    onConfirmationCodeChange: (String) -> Unit,
    onDownload: () -> Unit,
    onShowQrInfo: () -> Unit
)
```

Features:
- Text fields for activation codes
- Download button with icon
- QR code info button
- Input validation

### 4. SettingsCard

Quick access to system settings:

```kotlin
@Composable
fun SettingsCard(onOpenSettings: () -> Unit)
```

### 5. QrCodeInfoDialog

Information dialog with Material 3 styling:

```kotlin
@Composable
fun QrCodeInfoDialog(onDismiss: () -> Unit)
```

## 🎨 Theming

### Material 3 Theme

The app uses Material 3 with dynamic theming:

```kotlin
@Composable
fun ESimManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
)
```

**Features:**
- Dynamic colors on Android 12+
- Light and dark themes
- Custom color schemes for older devices
- System theme detection

### Color Scheme

**Light Theme:**
- Primary: Purple (#6200EE)
- Secondary: Teal (#03DAC6)
- Tertiary: Dark Teal (#018786)

**Dark Theme:**
- Primary: Light Purple (#BB86FC)
- Secondary: Teal (#03DAC6)
- Background: Near Black (#121212)

### Typography

Uses Material 3 typography scale:
- Display (57sp, 45sp, 36sp)
- Headline (32sp, 28sp, 24sp)
- Title (22sp, 16sp, 14sp)
- Body (16sp, 14sp, 12sp)
- Label (14sp, 12sp, 11sp)

## 🔧 State Management

### Compose State

Using `remember` and `mutableStateOf` for reactive UI:

```kotlin
var eSimSupported by remember { mutableStateOf<Boolean?>(null) }
var eSimId by remember { mutableStateOf<String?>(null) }
var activationCode by remember { mutableStateOf("") }
```

### ViewModel (Optional)

`ESimViewModel` provides structured state management:

```kotlin
@RequiresApi(Build.VERSION_CODES.P)
class ESimViewModel(context: Context) : ViewModel() {
    var uiState by mutableStateOf(ESimUiState())
        private set
    
    fun checkESimSupport() { ... }
    fun downloadProfile(): Boolean { ... }
}
```

## 🎭 Material 3 Components Used

### Cards
```kotlin
Card(
    modifier = Modifier.fillMaxWidth(),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
) { ... }
```

### Buttons
```kotlin
Button(onClick = { ... }) {
    Icon(imageVector = Icons.Default.Download, ...)
    Text("Download Profile")
}

OutlinedButton(onClick = { ... }) {
    Text("QR Code Info")
}
```

### Text Fields
```kotlin
OutlinedTextField(
    value = activationCode,
    onValueChange = { ... },
    placeholder = { Text("LPA:1$...") },
    leadingIcon = { Icon(Icons.Default.Lock, ...) }
)
```

### Dialogs
```kotlin
AlertDialog(
    onDismissRequest = { ... },
    icon = { Icon(Icons.Default.QrCode, ...) },
    title = { Text("Scan QR Code") },
    text = { Text("Instructions...") },
    confirmButton = { TextButton(...) }
)
```

### Icons
Uses Material Icons Extended:
- Info, Search, Add, Download
- Lock, Key, QrCode, Settings
- OpenInNew, Error

## 📊 Compose Benefits

### 1. Less Code
- ~50% less code compared to XML
- No findViewById or view binding
- Declarative UI updates

### 2. Better Performance
- Efficient recomposition
- Optimized rendering
- Smart invalidation

### 3. Modern Architecture
- State hoisting
- Unidirectional data flow
- Separation of concerns

### 4. Easy Testing
- Composable previews
- UI testing with Compose Test
- Isolated component testing

## 🧪 Testing Compose UI

### Preview
Add `@Preview` annotations:

```kotlin
@Preview(showBackground = true)
@Composable
fun PreviewDeviceInfoCard() {
    ESimManagerTheme {
        DeviceInfoCard(
            eSimSupported = true,
            eSimId = "12345678901234567890123456789012",
            eSimInfo = "OS Version: 2.5.0",
            onCheckSupport = {}
        )
    }
}
```

### UI Tests
```kotlin
@Test
fun testESimSupportDisplay() {
    composeTestRule.setContent {
        ESimManagerScreen(...)
    }
    
    composeTestRule
        .onNodeWithText("Check eSIM Support")
        .assertIsDisplayed()
}
```

## 🎨 Customization

### Change Theme Colors

Edit `ui/theme/Theme.kt`:

```kotlin
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6200EE),
    secondary = Color(0xFF03DAC6),
    // ... customize colors
)
```

### Modify Typography

Edit `ui/theme/Type.kt`:

```kotlin
val Typography = Typography(
    titleLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        // ... customize typography
    )
)
```

### Add Custom Composables

Create reusable components:

```kotlin
@Composable
fun CustomCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(...) {
        Column {
            Text(title)
            content()
        }
    }
}
```

## 🔍 Compose Best Practices

1. **State Hoisting** - Lift state to parent composables
2. **Recomposition** - Keep composables lightweight
3. **Keys** - Use keys for lists and dynamic content
4. **Side Effects** - Use LaunchedEffect for one-time operations
5. **Modifiers** - Apply in consistent order
6. **Preview** - Add previews for all composables

## 📦 Dependencies

```kotlin
// Compose BOM
implementation(platform("androidx.compose:compose-bom:2024.02.00"))

// Compose UI
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.ui:ui-graphics")
implementation("androidx.compose.ui:ui-tooling-preview")

// Material 3
implementation("androidx.compose.material3:material3")

// Integration
implementation("androidx.activity:activity-compose:1.8.2")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

// Debug
debugImplementation("androidx.compose.ui:ui-tooling")
debugImplementation("androidx.compose.ui:ui-test-manifest")
```

## 🚧 Migration from XML

If migrating from XML views:

1. ✅ Replace XML layouts with Composables
2. ✅ Convert ViewBinding to State
3. ✅ Use ActivityResultContracts for permissions
4. ✅ Replace Fragments with Navigation Compose (if needed)
5. ✅ Update themes to Material 3

## 📚 Resources

- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Material 3 for Compose](https://developer.android.com/jetpack/compose/designsystems/material3)
- [Compose Samples](https://github.com/android/compose-samples)

## 🎯 Next Steps

1. **Add Navigation** - Implement multi-screen navigation
2. **QR Scanner** - Integrate ML Kit for QR scanning
3. **Profile List** - Show installed eSIM profiles
4. **Animations** - Add enter/exit animations
5. **Accessibility** - Enhance screen reader support

## ⚡ Performance Tips

- Use `derivedStateOf` for computed values
- Avoid creating lambdas in composables
- Use `remember` for expensive calculations
- Implement `LazyColumn` for long lists
- Profile with Layout Inspector

## 🎉 Conclusion

This Compose-based eSIM app demonstrates:
- Modern Android UI development
- Material 3 Design implementation
- Reactive state management
- Clean architecture principles
- Best practices for Compose

**Built with ❤️ using Jetpack Compose and Kotlin**

---

*Version: 1.0.0*  
*Compose BOM: 2024.02.00*  
*Material 3: Latest*  
*Target: Android 9.0+ (API 28)*
