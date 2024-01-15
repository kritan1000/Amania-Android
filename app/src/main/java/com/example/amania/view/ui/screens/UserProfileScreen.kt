package com.example.amania.view.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.amania.model.User
import com.example.amania.viewmodel.AuthViewModel
import com.example.amania.viewmodel.ProfileUpdateState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val profileUpdateState by authViewModel.profileUpdateState.collectAsState()
    
    var isEditing by remember { mutableStateOf(false) }
    var editedName by remember { mutableStateOf(currentUser?.name ?: "") }
    var editedEmail by remember { mutableStateOf(currentUser?.email ?: "") }
    
    // Update edited values when currentUser changes
    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            editedName = user.name
            editedEmail = user.email
        }
    }
    
    var showSuccessMessage by remember { mutableStateOf(false) }
    
    // Handle profile update state
    LaunchedEffect(profileUpdateState) {
        when (profileUpdateState) {
            is ProfileUpdateState.Success -> {
                isEditing = false
                showSuccessMessage = true
                authViewModel.clearProfileUpdateState()
            }
            is ProfileUpdateState.Error -> {
                authViewModel.clearProfileUpdateState()
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("User Profile") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Logout button
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Avatar
            Card(
                modifier = Modifier
                    .size(120.dp)
                    .padding(bottom = 24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            // User Information
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Profile Information",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { 
                                isEditing = !isEditing
                                if (isEditing) {
                                    showSuccessMessage = false
                                }
                            },
                            enabled = profileUpdateState !is ProfileUpdateState.Loading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = if (isEditing) "Save" else "Edit"
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (isEditing) {
                        // Edit Mode
                        OutlinedTextField(
                            value = editedName,
                            onValueChange = { editedName = it },
                            label = { Text("Full Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            isError = profileUpdateState is ProfileUpdateState.Error
                        )
                        
                        // Show error message if profile update failed
                        if (profileUpdateState is ProfileUpdateState.Error) {
                            Text(
                                text = (profileUpdateState as ProfileUpdateState.Error).message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        
                        // Show success message if profile update succeeded
                        if (showSuccessMessage) {
                            Text(
                                text = "Profile updated successfully!",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        OutlinedTextField(
                            value = editedEmail,
                            onValueChange = { editedEmail = it },
                            label = { Text("Email") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = false // Email cannot be edited
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (editedName.isNotBlank()) {
                                        authViewModel.updateProfile(editedName)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                enabled = profileUpdateState !is ProfileUpdateState.Loading && editedName.isNotBlank()
                            ) {
                                if (profileUpdateState is ProfileUpdateState.Loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Text("Save")
                                }
                            }
                            
                            OutlinedButton(
                                onClick = {
                                    // Reset to original values
                                    currentUser?.let { user ->
                                        editedName = user.name
                                        editedEmail = user.email
                                    }
                                    isEditing = false
                                    authViewModel.clearProfileUpdateState()
                                },
                                modifier = Modifier.weight(1f),
                                enabled = profileUpdateState !is ProfileUpdateState.Loading
                            ) {
                                Text("Cancel")
                            }
                        }
                    } else {
                        // View Mode
                        ProfileInfoRow("Name", currentUser?.name ?: "Not available")
                        ProfileInfoRow("Email", currentUser?.email ?: "Not available")
                        ProfileInfoRow("Role", currentUser?.role?.name ?: "User")
                        ProfileInfoRow("Member Since", currentUser?.createdAt?.let { 
                            java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
                                .format(java.util.Date(it))
                        } ?: "Not available")
                    }
                }
            }
            
            // Account Actions card removed as requested
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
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
            fontWeight = FontWeight.Medium
        )
    }
} 