package com.smartspend.ai.ui.screens.profile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartspend.ai.domain.model.Expense
import com.smartspend.ai.domain.model.User
import com.smartspend.ai.ui.theme.*
import com.smartspend.ai.viewmodel.AuthViewModel
import com.smartspend.ai.viewmodel.ExpenseViewModel
import com.smartspend.ai.viewmodel.ThemeViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit, 
    onSignOut: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    authVm: AuthViewModel = hiltViewModel(), 
    themeVm: ThemeViewModel = hiltViewModel(),
    expenseVm: ExpenseViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val user by authVm.currentUser.collectAsState()
    val expenses by expenseVm.expenses.collectAsState()
    
    val savedDarkTheme by themeVm.isDarkTheme.collectAsState()
    val followSystem by themeVm.followSystemTheme.collectAsState()
    val isSmsEnabled by themeVm.isSmsEnabled.collectAsState()
    
    val isDark = if (followSystem) isSystemInDarkTheme() else (savedDarkTheme ?: isSystemInDarkTheme())

    var showSignOutDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.all { it }
        if (granted) {
            themeVm.toggleSms(true)
        } else {
            Toast.makeText(context, "SMS permissions are required for auto-detection", Toast.LENGTH_SHORT).show()
            themeVm.toggleSms(false)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Brush.horizontalGradient(listOf(GradientStart, GradientEnd)))
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.background(Color.White.copy(0.2f), CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                        }
                        Spacer(Modifier.width(16.dp))
                        Text("Profile", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.weight(1f))
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.background(Color.White.copy(0.2f), CircleShape)
                        ) {
                            Icon(Icons.Default.Edit, "Edit Profile", tint = Color.White)
                        }
                    }
                    
                    Spacer(Modifier.height(20.dp))
                    
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(0.2f))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                user?.name?.firstOrNull()?.toString()?.uppercase() ?: "?", 
                                color = Primary, 
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    
                    Spacer(Modifier.height(12.dp))
                    Text(
                        user?.name ?: "User", 
                        color = Color.White,
                        fontWeight = FontWeight.Bold, 
                        fontSize = 22.sp
                    )
                    Text(
                        user?.email ?: "email@example.com", 
                        color = Color.White.copy(0.8f),
                        fontSize = 14.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .offset(y = (-20).dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            "Preferences", 
                            fontWeight = FontWeight.Black, 
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(16.dp)
                        )
                        
                        SettingToggleRow(
                            icon = Icons.Default.SettingsSuggest, 
                            label = "Follow System Theme", 
                            checked = followSystem, 
                            onCheckedChange = { themeVm.setFollowSystemTheme(it) }
                        )

                        SettingToggleRow(
                            icon = Icons.Default.DarkMode, 
                            label = "Dark Mode", 
                            checked = isDark, 
                            onCheckedChange = { themeVm.toggleTheme(it) }
                        )
                        
                        SettingRow(icon = Icons.Default.Notifications, label = "Notifications")

                        Column {
                            SettingToggleRow(
                                icon = Icons.Default.Sms, 
                                label = "SMS Auto-Detection", 
                                checked = isSmsEnabled, 
                                onCheckedChange = { 
                                    if (it) {
                                        smsPermissionLauncher.launch(arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS))
                                    } else {
                                        themeVm.toggleSms(false)
                                    }
                                }
                            )
                            // Feature Implementation: Shield Icon + Transparency Note
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Shield, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "On-device processing: Personal messages are never read or stored externally.",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    lineHeight = 14.sp
                                )
                            }
                        }
                        SettingRow(icon = Icons.Default.Fingerprint, label = "Biometric Lock")
                    }
                }

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            "Data Management", 
                            fontWeight = FontWeight.Black, 
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(16.dp)
                        )
                        SettingRow(
                            icon = Icons.Default.FileDownload, 
                            label = "Export Data (CSV)",
                            onClick = { 
                                exportExpensesToCsv(context, expenses)
                            }
                        )
                        SettingRow(
                            icon = Icons.Default.PrivacyTip, 
                            label = "Privacy Policy",
                            onClick = onNavigateToPrivacyPolicy
                        )
                        SettingRow(icon = Icons.Default.Info, label = "App Version 1.0.0")
                    }
                }

//                Spacer(Modifier.height(2.dp))
                
                Button(
                    onClick = { showSignOutDialog = true }, 
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(0.1f), contentColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(16.dp),
                    elevation = null
                ) { 
                    Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.ExtraBold) 
                }
                
                Spacer(Modifier.height(64.dp))
            }
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign Out", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to sign out of your account?") },
            shape = RoundedCornerShape(28.dp),
            confirmButton = { 
                Button(
                    onClick = { authVm.signOut(); onSignOut() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Sign Out") } 
            },
            dismissButton = { 
                TextButton(onClick = { showSignOutDialog = false }) { Text("Cancel", fontWeight = FontWeight.Bold) } 
            }
        )
    }

    if (showEditDialog) {
        EditProfileDialog(
            user = user,
            onDismiss = { showEditDialog = false },
            onSave = { name, email ->
                authVm.updateProfile(name, email)
                showEditDialog = false
            }
        )
    }
}

fun exportExpensesToCsv(context: Context, expenses: List<Expense>) {
    if (expenses.isEmpty()) {
        Toast.makeText(context, "No data to export", Toast.LENGTH_SHORT).show()
        return
    }

    val fileName = "SwiftDash_Expenses_${System.currentTimeMillis()}.csv"
    val csvHeader = "Date,Title,Merchant,Amount,Category,Payment Method,Note\n"
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    try {
        val file = File(context.cacheDir, fileName)
        file.writeText(csvHeader)
        expenses.forEach { expense ->
            val line = "${sdf.format(expense.date)}," +
                    "\"${expense.title.replace("\"", "\"\"")}\"," +
                    "\"${expense.merchant.replace("\"", "\"\"")}\"," +
                    "${expense.amount}," +
                    "${expense.category.name}," +
                    "${expense.paymentMethod.name}," +
                    "\"${expense.note.replace("\"", "\"\"")}\"\n"
            file.appendText(line)
        }

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "com.smartspend.ai.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "SwiftDash Expense Export")
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(Intent.createChooser(intent, "Export Data"))
    } catch (e: Exception) {
        Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun EditProfileDialog(
    user: User?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(user?.name ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Text(
                    "Note: Changing email will require verification.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, email) },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(28.dp)
    )
}

@Composable
fun SettingRow(icon: ImageVector, label: String, onClick: () -> Unit = {}) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = { 
            Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.primary.copy(0.08f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) 
            }
        }, 
        headlineContent = { Text(label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface) }, 
        trailingContent = { Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f), modifier = Modifier.size(20.dp)) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Composable
fun SettingToggleRow(icon: ImageVector, label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    ListItem(
        leadingContent = { 
            Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.primary.copy(0.08f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) 
            }
        }, 
        headlineContent = { Text(label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface) }, 
        trailingContent = { 
            Switch(
                checked = checked, 
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
            ) 
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}
