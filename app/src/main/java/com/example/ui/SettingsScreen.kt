package com.example.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.locale.LocalAppStrings
import com.example.ui.theme.TechBorder
import com.example.ui.theme.TechExpense
import com.example.ui.theme.TechPrimary
import com.example.ui.theme.TechText
import com.example.ui.theme.TechTextSecondary
import com.example.viewmodel.FinanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: FinanceViewModel) {
    val strings = LocalAppStrings.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val appTheme by viewModel.appTheme.collectAsStateWithLifecycle()
    val pin by viewModel.pin.collectAsStateWithLifecycle()
    val profileName by viewModel.profileName.collectAsStateWithLifecycle()
    val profilePicUri by viewModel.profilePicUri.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            viewModel.setProfilePicUri(it.toString()) 
        }
    }

    var showNameDialog by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf("") }
    
    var showPinDialog by remember { mutableStateOf(false) }
    var tempPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    
    var showExportDialog by remember { mutableStateOf(false) }
    var exportPassword by remember { mutableStateOf("") }
    var exportHint by remember { mutableStateOf("") }
    
    var showImportDialog by remember { mutableStateOf(false) }
    var importPassword by remember { mutableStateOf("") }
    var importUri by remember { mutableStateOf<Uri?>(null) }
    var importHint by remember { mutableStateOf<String?>(null) }
    
    var showImportPreviewDialog by remember { mutableStateOf(false) }
    var importTransactions by remember { mutableStateOf(true) }
    var importTasks by remember { mutableStateOf(true) }
    var importNotes by remember { mutableStateOf(true) }

    val filePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            importUri = it
            importPassword = ""
            importHint = com.example.utils.ExportImportManager.readHint(context, it)
            showImportDialog = true
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text(strings.changeName) },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text(strings.name) }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setProfileName(tempName)
                    showNameDialog = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showPinDialog) {
        val isRemoving = pin != null
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(if (isRemoving) "Remove PIN" else strings.setPin) },
            text = {
                Column {
                    if (isRemoving) {
                        Text(strings.confirmResetPin, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedTextField(
                        value = tempPin,
                        onValueChange = { 
                            if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                                tempPin = it 
                                pinError = false
                            }
                        },
                        label = { Text("4-digit PIN") },
                        isError = pinError
                    )
                    if (pinError) {
                        Text(strings.wrongPin, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (isRemoving) {
                        val hashedTempPin = com.example.data.AppSettingsRepository.hashPin(tempPin)
                        if (hashedTempPin == pin || tempPin == pin) {
                            viewModel.setPin(null)
                            showPinDialog = false
                        } else {
                            pinError = true
                        }
                    } else {
                        if (tempPin.length == 4) {
                            viewModel.setPin(tempPin)
                            showPinDialog = false
                        }
                    }
                }) { Text(if (isRemoving) strings.removePin else strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false; pinError = false }) { Text("Cancel") }
            }
        )
    }
    
    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text(strings.clearAllData, color = MaterialTheme.colorScheme.error) },
            text = { Text(strings.confirmClearDataDetails) },
            confirmButton = {
                Button(onClick = {
                    viewModel.clearAllData()
                    showClearDataDialog = false
                }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text(strings.yesDelete, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { 
                showExportDialog = false
                exportHint = ""
            },
            title = { Text("Export Encrypted Data") },
            text = {
                Column {
                    Text("Enter a password to encrypt your backup. You will need it to import later.", fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = exportPassword,
                        onValueChange = { exportPassword = it },
                        label = { Text("Password") }
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = exportHint,
                        onValueChange = { exportHint = it },
                        label = { Text("Password Hint (Optional)") }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "⚠️ ማስጠንቀቂያ: ትክክለኛውን ፓስዎርድ ፍንጩ ላይ አትፃፍ!",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (exportPassword.isNotEmpty()) {
                        viewModel.exportData(exportPassword, exportHint)
                        showExportDialog = false
                        exportHint = ""
                    }
                }) { Text("Export") }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showExportDialog = false
                    exportHint = ""
                }) { Text("Cancel") }
            }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Decrypt Backup") },
            text = {
                Column {
                    if (!importHint.isNullOrBlank()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Password Hint: $importHint",
                                modifier = Modifier.padding(16.dp),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                    Text("Enter the password used to encrypt this backup.", fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importPassword,
                        onValueChange = { importPassword = it },
                        label = { Text("Password") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (importPassword.isNotEmpty() && importUri != null) {
                        showImportDialog = false
                        showImportPreviewDialog = true
                    }
                }) { Text("Decrypt") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel") }
            }
        )
    }
    
    if (showImportPreviewDialog) {
        AlertDialog(
            onDismissRequest = { showImportPreviewDialog = false },
            title = { Text("Select Items to Import") },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = importTransactions, onCheckedChange = { importTransactions = it })
                        Text("Transactions")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = importTasks, onCheckedChange = { importTasks = it })
                        Text("Tasks")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = importNotes, onCheckedChange = { importNotes = it })
                        Text("Notes")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    importUri?.let { uri ->
                        viewModel.importData(uri, importPassword, importTransactions, importTasks, importNotes, true) // Replace
                    }
                    showImportPreviewDialog = false
                }) { Text("Replace") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        importUri?.let { uri ->
                            viewModel.importData(uri, importPassword, importTransactions, importTasks, importNotes, false) // Append
                        }
                        showImportPreviewDialog = false
                    }) { Text("Append") }
                    TextButton(onClick = { showImportPreviewDialog = false }) { Text("Cancel") }
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(strings.settings, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Profile Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { galleryLauncher.launch(arrayOf("image/*")) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (profilePicUri != null) {
                            AsyncImage(
                                model = profilePicUri,
                                contentDescription = "Profile Picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(profileName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { 
                        tempName = profileName
                        showNameDialog = true 
                    }) {
                        Text(strings.changeName)
                    }
                }
            }
        }

        // General Settings Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Theme Appearance", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val themes = listOf(
                            "white" to Color.White,
                            "black" to Color.Black,
                            "forest" to Color(0xFF059669),
                            "lavender" to Color(0xFF7C3AED),
                            "sunset" to Color(0xFFEA580C),
                            "ocean" to Color(0xFF0891B2)
                        )
                        themes.forEach { (themeName, color) ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    .clickable { viewModel.setAppTheme(themeName) }
                                    .then(
                                        if (appTheme == themeName || (appTheme == "default" && themeName == "white")) {
                                            Modifier.background(color, CircleShape)
                                                .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                            )
                        }
                    }
                    
                    HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline)
                    
                    Text(strings.language, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("አማርኛ", color = MaterialTheme.colorScheme.onSurface)
                        RadioButton(
                            selected = language == "am",
                            onClick = { viewModel.setLanguage("am") }
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("English", color = MaterialTheme.colorScheme.onSurface)
                        RadioButton(
                            selected = language == "en",
                            onClick = { viewModel.setLanguage("en") }
                        )
                    }

                    HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline)

                    Text(strings.appLock, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    if (pin == null) {
                        Button(onClick = { 
                            tempPin = ""
                            showPinDialog = true 
                        }, shape = RoundedCornerShape(12.dp)) {
                            Text(strings.setPin)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(strings.pinSet, color = MaterialTheme.colorScheme.primary)
                            OutlinedButton(onClick = { 
                                tempPin = ""
                                showPinDialog = true
                            }, shape = RoundedCornerShape(12.dp)) {
                                Text(strings.removePin)
                            }
                        }
                        Text(strings.resetPinHint, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(top=4.dp))
                    }
                }
            }
        }

        // Data Options Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(strings.dataOptions, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    
                    Button(
                        onClick = { showClearDataDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.clearAllData, color = Color.White)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { 
                            exportPassword = ""
                            showExportDialog = true 
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Export Data (Backup)")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Import Data (Restore)")
                    }
                }
            }
        }

        // About Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 80.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(strings.howItWorks, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Text("✅ ${strings.offlineFirstDesc}", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("✅ ${strings.noInternetDesc}", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("✅ ${strings.secureDataDesc}", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("✅ ${strings.alwaysExportDesc}", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                }
            }
        }
    }
}
