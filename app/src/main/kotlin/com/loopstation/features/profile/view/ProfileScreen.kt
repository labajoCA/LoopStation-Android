package com.loopstation.features.profile.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.request.ImageRequest
import com.loopstation.features.profile.presenter.UserPresenter
import com.loopstation.features.profile.presenter.UserUIState
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(
    presenter: UserPresenter,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val uiState by presenter.uiState.collectAsState()
    val currentUser by presenter.currentUser.collectAsState()
    
    var editMode by remember { mutableStateOf(false) }
    var editedUsername by remember { mutableStateOf("") }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Sync editedUsername with currentUser data
    LaunchedEffect(currentUser) {
        if (!editMode) {
            editedUsername = currentUser?.username ?: ""
        }
    }

    // Refresh profile on entry to ensure we have latest DB data
    LaunchedEffect(Unit) {
        presenter.refreshUserProfile()
    }

    // Image Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val file = createTmpFileFromUri(context, it, "avatar_${System.currentTimeMillis()}.jpg")
            file?.let { imageFile -> presenter.uploadAvatar(imageFile) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Profile",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )

            IconButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.background(Color(0xFF1A1A1A), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = Color(0xFFDC2626))
            }
        }

        // Status Feedback
        Box(modifier = Modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.Center) {
            when (val state = uiState) {
                is UserUIState.Error -> {
                    StatusMessage(message = state.message, backgroundColor = Color(0xFFDC2626))
                }
                is UserUIState.Success -> {
                    StatusMessage(message = state.message, backgroundColor = Color(0xFF16A34A))
                }
                UserUIState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color(0xFFDC2626), strokeWidth = 2.dp)
                }
                else -> {}
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Avatar Section
        Box(
            modifier = Modifier
                .size(150.dp)
                .clickable { imagePickerLauncher.launch("image/*") },
            contentAlignment = Alignment.BottomEnd
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFF0F0F0F))
                    .border(3.dp, Color(0xFFDC2626), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                var isImageLoading by remember { mutableStateOf(false) }

                if (!currentUser?.avatarUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(currentUser?.avatarUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Avatar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        onState = { state ->
                            isImageLoading = state is AsyncImagePainter.State.Loading
                        }
                    )
                }

                // Show default icon if no URL OR if the image is still loading
                if (currentUser?.avatarUrl.isNullOrEmpty() || isImageLoading) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = Color(0xFFDC2626).copy(alpha = 0.3f)
                    )
                }
                
                // Show loading spinner for uploads
                if (uiState is UserUIState.Loading && !isImageLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp), color = Color(0xFFDC2626), strokeWidth = 2.dp)
                    }
                }
            }
            
            Surface(
                color = Color(0xFFDC2626),
                shape = CircleShape,
                modifier = Modifier.size(42.dp).border(3.dp, Color.Black, CircleShape)
            ) {
                Icon(
                    Icons.Filled.CameraAlt,
                    contentDescription = "Change Photo",
                    tint = Color.White,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Role Indicator
        if (currentUser != null) {
            Surface(
                color = if (currentUser?.isAdmin == true) Color(0xFFDC2626).copy(alpha = 0.2f) else Color.DarkGray.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp),
                border = if (currentUser?.isAdmin == true) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.5f)) else null
            ) {
                Text(
                    text = if (currentUser?.isAdmin == true) "ADMINISTRATOR" else "MEMBER",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    color = if (currentUser?.isAdmin == true) Color(0xFFDC2626) else Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Profile Information Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0A0A)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1A1A1A))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                InfoRow(
                    label = "ACCOUNT EMAIL",
                    value = currentUser?.email ?: "...",
                    icon = Icons.Filled.Email
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp), color = Color(0xFF1A1A1A))

                // Username Row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    if (!editMode) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("USERNAME", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (currentUser?.username.isNullOrEmpty()) "Not set" else currentUser!!.username!!, 
                                color = if (currentUser?.username.isNullOrEmpty()) Color.DarkGray else Color.White, 
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { 
                            editedUsername = currentUser?.username ?: ""
                            editMode = true 
                        }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = Color.Gray, modifier = Modifier.size(20.dp))
                        }
                    } else {
                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = editedUsername,
                                onValueChange = { editedUsername = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFDC2626),
                                    unfocusedBorderColor = Color(0xFF1A1A1A),
                                    cursorColor = Color(0xFFDC2626),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                        }
                        Row {
                            IconButton(onClick = {
                                presenter.updateProfile(editedUsername)
                                editMode = false
                            }) {
                                Icon(Icons.Filled.Check, contentDescription = "Save", tint = Color(0xFF16A34A))
                            }
                            IconButton(onClick = { editMode = false }) {
                                Icon(Icons.Filled.Close, contentDescription = "Cancel", tint = Color.Gray)
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp), color = Color(0xFF1A1A1A))

                InfoRow(
                    label = "ACCOUNT ID",
                    value = currentUser?.id?.toString() ?: "...",
                    icon = Icons.Filled.Fingerprint
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp), color = Color(0xFF1A1A1A))

                InfoRow(
                    label = "MEMBER SINCE",
                    value = formatJoinDate(currentUser?.createdAt),
                    icon = Icons.Filled.CalendarToday
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Action Buttons
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ProfileActionButton(
                text = "Secure Password Update",
                icon = Icons.Filled.Lock,
                onClick = { showPasswordDialog = true }
            )
            
            ProfileActionButton(
                text = "Terminate Session",
                icon = Icons.AutoMirrored.Filled.Logout,
                color = Color(0xFFDC2626),
                onClick = { showLogoutDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(100.dp))
    }

    // Dialogs
    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onConfirm = { old, new -> presenter.changePassword(old, new) }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Color(0xFF121212),
            title = { Text("Log Out?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to end your current session?", color = Color.Gray) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    presenter.logout()
                    onLogout()
                }) {
                    Text("LOGOUT", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("CANCEL", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
private fun StatusMessage(message: String, backgroundColor: Color) {
    Surface(
        color = backgroundColor.copy(alpha = 0.15f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(12.dp),
            color = backgroundColor,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ProfileActionButton(
    text: String, 
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    color: Color = Color.White,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color(0xFF0A0A0A),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1A1A1A))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon, 
                contentDescription = null, 
                tint = if (color == Color.White) Color(0xFFDC2626) else color, 
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
        title = { Text("Update Security", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (error != null) {
                    Text(error!!, color = Color.Red, fontSize = 12.sp)
                }
                
                PasswordField(value = oldPass, label = "Current Password", onValueChange = { oldPass = it })
                PasswordField(value = newPass, label = "New Password", onValueChange = { newPass = it })
                PasswordField(value = confirmPass, label = "Confirm New Password", onValueChange = { confirmPass = it })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (newPass != confirmPass) {
                    error = "Passwords do not match"
                } else if (newPass.length < 6) {
                    error = "Password must be at least 6 characters"
                } else {
                    onConfirm(oldPass, newPass)
                    onDismiss()
                }
            }) {
                Text("UPDATE", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = Color.Gray)
            }
        }
    )
}

@Composable
private fun PasswordField(value: String, label: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFFDC2626),
            unfocusedBorderColor = Color.DarkGray
        )
    )
}

private fun formatJoinDate(dateStr: String?): String {
    if (dateStr.isNullOrEmpty()) return "Unknown"
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateStr)
        if (date != null) outputFormat.format(date) else dateStr.split("T")[0]
    } catch (e: Exception) {
        dateStr.split("T")[0]
    }
}

private fun createTmpFileFromUri(context: android.content.Context, uri: Uri, name: String): File? {
    return try {
        val stream = context.contentResolver.openInputStream(uri)
        val file = File(context.cacheDir, name)
        val output = FileOutputStream(file)
        stream?.copyTo(output)
        stream?.close()
        output.close()
        file
    } catch (e: Exception) {
        null
    }
}
