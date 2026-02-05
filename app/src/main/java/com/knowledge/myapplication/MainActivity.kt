package com.knowledge.myapplication

import android.Manifest
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.knowledge.myapplication.ui.theme.ESimManagerTheme

class MainActivity : ComponentActivity(), ESimResultReceiver.ESimResultCallback {

    private lateinit var eSimManager: ESimManager
    private lateinit var eSimResultReceiver: ESimResultReceiver
    
    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            Toast.makeText(this, "Permissions granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                this,
                "Permissions required for eSIM operations",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            eSimManager = ESimManager(this)
            eSimResultReceiver = ESimResultReceiver(this)
            registerReceiver()
            checkPermissions()
            
            setContent {
                ESimManagerTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        ESimManagerScreen(
                            eSimManager = eSimManager,
                            onShowToast = { message -> 
                                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        } else {
            setContent {
                ESimManagerTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        VersionNotSupportedScreen()
                    }
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun registerReceiver() {
        val filter = IntentFilter().apply {
            addAction(ESimManager.ACTION_DOWNLOAD_SUBSCRIPTION)
            addAction(ESimManager.ACTION_DELETE_SUBSCRIPTION)
            addAction(ESimManager.ACTION_SWITCH_SUBSCRIPTION)
        }
        registerReceiver(eSimResultReceiver, filter, RECEIVER_NOT_EXPORTED)
    }

    private fun checkPermissions() {
        val permissionsNeeded = mutableListOf<String>()

        // Only request READ_PHONE_STATE permission
        // WRITE_EMBEDDED_SUBSCRIPTIONS is a system permission not available to third-party apps
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsNeeded.add(Manifest.permission.READ_PHONE_STATE)
        }

        if (permissionsNeeded.isNotEmpty()) {
            permissionsLauncher.launch(permissionsNeeded.toTypedArray())
        }
    }

    // eSIM Result Callbacks
    override fun onDownloadSuccess() {
        runOnUiThread {
            Toast.makeText(this, "✓ eSIM profile downloaded successfully", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDownloadError(message: String) {
        runOnUiThread {
            Toast.makeText(this, "✗ Download failed: $message", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDownloadCancelled() {
        runOnUiThread {
            Toast.makeText(this, "Download cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDeleteSuccess() {
        runOnUiThread {
            Toast.makeText(this, "✓ Profile deleted successfully", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDeleteError(message: String) {
        runOnUiThread {
            Toast.makeText(this, "✗ Delete failed: $message", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDeleteCancelled() {
        runOnUiThread {
            Toast.makeText(this, "Delete cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSwitchSuccess() {
        runOnUiThread {
            Toast.makeText(this, "✓ Switched profile successfully", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSwitchError(message: String) {
        runOnUiThread {
            Toast.makeText(this, "✗ Switch failed: $message", Toast.LENGTH_LONG).show()
        }
    }

    override fun onSwitchCancelled() {
        runOnUiThread {
            Toast.makeText(this, "Switch cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                unregisterReceiver(eSimResultReceiver)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ESimManagerScreen(
    eSimManager: ESimManager,
    onShowToast: (String) -> Unit
) {
    var eSimSupported by remember { mutableStateOf<Boolean?>(null) }
    var eSimId by remember { mutableStateOf<String?>(null) }
    var eSimInfo by remember { mutableStateOf<String?>(null) }
    var activationCode by remember { mutableStateOf("") }
    var confirmationCode by remember { mutableStateOf("") }
    var showQrDialog by remember { mutableStateOf(false) }
    var showTestDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("eSIM Manager") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Device Information Card
            DeviceInfoCard(
                eSimSupported = eSimSupported,
                eSimId = eSimId,
                eSimInfo = eSimInfo,
                onCheckSupport = {
                    val isSupported = eSimManager.isESimSupported()
                    eSimSupported = isSupported
                    
                    if (isSupported) {
                        eSimId = eSimManager.getESimId()
                        eSimInfo = "OS Version: ${eSimManager.getOsVersion() ?: "Unknown"}"
                        onShowToast("eSIM is supported on this device")
                    } else {
                        eSimId = null
                        eSimInfo = "Device does not support eSIM"
                        onShowToast("eSIM is not supported on this device")
                    }
                }
            )

            // Profile Installation Card
            ProfileInstallationCard(
                activationCode = activationCode,
                onActivationCodeChange = { activationCode = it },
                confirmationCode = confirmationCode,
                onConfirmationCodeChange = { confirmationCode = it },
                onDownload = {
                    if (activationCode.isEmpty()) {
                        onShowToast("Please enter activation code")
                        return@ProfileInstallationCard
                    }

                    if (!eSimManager.isESimSupported()) {
                        onShowToast("eSIM is not supported on this device")
                        return@ProfileInstallationCard
                    }

                    val pendingIntent = eSimManager.downloadSubscription(
                        activationCode,
                        confirmationCode.takeIf { it.isNotEmpty() }
                    )

                    if (pendingIntent != null) {
                        onShowToast("Downloading eSIM profile...")
                        activationCode = ""
                        confirmationCode = ""
                    } else {
                        onShowToast("Failed to start download")
                    }
                },
                onShowQrInfo = { showQrDialog = true },
                onUseTestCode = { 
                    activationCode = ESimUtils.SampleCodes.TEST_PROFILE
                    showTestDialog = true
                }
            )

            // Settings Card
            SettingsCard(
                onOpenSettings = {
                    eSimManager.openESimSettings()
                }
            )

            // Info Footer
            InfoFooter()
        }
    }

    // QR Code Info Dialog
    if (showQrDialog) {
        QrCodeInfoDialog(
            onDismiss = { showQrDialog = false }
        )
    }

    // Test Code Info Dialog
    if (showTestDialog) {
        TestCodeInfoDialog(
            onDismiss = { showTestDialog = false }
        )
    }
}

@Composable
fun DeviceInfoCard(
    eSimSupported: Boolean?,
    eSimId: String?,
    eSimInfo: String?,
    onCheckSupport: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Device Information",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Divider()

            InfoRow(
                label = "eSIM Supported:",
                value = when (eSimSupported) {
                    true -> "✓ Yes"
                    false -> "✗ No"
                    null -> "Unknown"
                },
                valueColor = when (eSimSupported) {
                    true -> MaterialTheme.colorScheme.primary
                    false -> MaterialTheme.colorScheme.error
                    null -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            InfoRow(
                label = "EID:",
                value = eSimId ?: "Not checked"
            )

            InfoRow(
                label = "Additional Info:",
                value = eSimInfo ?: "N/A"
            )

            Button(
                onClick = onCheckSupport,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Check eSIM Support")
            }
        }
    }
}

@Composable
fun ProfileInstallationCard(
    activationCode: String,
    onActivationCodeChange: (String) -> Unit,
    confirmationCode: String,
    onConfirmationCodeChange: (String) -> Unit,
    onDownload: () -> Unit,
    onShowQrInfo: () -> Unit,
    onUseTestCode: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Install eSIM Profile",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Divider()

            Text(
                text = "Activation Code",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = activationCode,
                onValueChange = onActivationCodeChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("LPA:1\$server\$matching_id") },
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null)
                },
                singleLine = false,
                maxLines = 3
            )

            Text(
                text = "Confirmation Code (Optional)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = confirmationCode,
                onValueChange = onConfirmationCodeChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter confirmation code if required") },
                leadingIcon = {

                },
                singleLine = true
            )

            Button(
                onClick = onDownload,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download & Install Profile")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onUseTestCode,
                    modifier = Modifier.weight(1f)
                ) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Test Code", style = MaterialTheme.typography.bodySmall)
                }

                OutlinedButton(
                    onClick = onShowQrInfo,
                    modifier = Modifier.weight(1f)
                ) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("QR Info", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun SettingsCard(onOpenSettings: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Manage Profiles",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Divider()

            Button(
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open eSIM Settings")
            }

            Text(
                text = "Use device settings to manage installed profiles, switch between carriers, or remove profiles.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun InfoFooter() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Note: eSIM requires Android 9.0+ and device support. Contact your carrier for activation codes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}

@Composable
fun QrCodeInfoDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
        },
        title = {
            Text("Scan QR Code")
        },
        text = {
            Text(
                "To scan an eSIM QR code:\n\n" +
                "1. Get the activation QR code from your carrier\n" +
                "2. Scan it using your device's camera\n" +
                "3. Or manually enter the LPA activation code\n\n" +
                "Format: LPA:1\$activation.server\$matching_id"
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}

@Composable
fun TestCodeInfoDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {

        },
        title = {
            Text("Test eSIM Code Loaded")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "A test eSIM activation code has been loaded:",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = ESimUtils.SampleCodes.TEST_PROFILE,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                
                Text(
                    "⚠️ Important Notes:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    "• This is a test code from Google's test server\n" +
                    "• It may or may not work depending on your device and carrier\n" +
                    "• Use real carrier codes for actual activation\n" +
                    "• Test codes help verify the installation flow",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got It")
            }
        }
    )
}

@Composable
fun VersionNotSupportedScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Version Not Supported",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "eSIM requires Android 9.0 (API 28) or higher",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
