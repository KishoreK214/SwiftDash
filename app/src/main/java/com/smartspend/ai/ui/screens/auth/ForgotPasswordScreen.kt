package com.smartspend.ai.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartspend.ai.viewmodel.AuthState
import com.smartspend.ai.viewmodel.AuthViewModel

@Composable
fun ForgotPasswordScreen(onNavigateBack: () -> Unit, vm: AuthViewModel = hiltViewModel()) {
    var email by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    val state by vm.state.collectAsState()

    LaunchedEffect(state) { if (state is AuthState.Idle && email.isNotBlank()) sent = true }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Reset Password") }, navigationIcon = {
            IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, null) }
        })
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (sent) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Text("Reset link sent to $email. Check your inbox!", modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
                }
            } else {
                Text("Enter your email and we'll send you a reset link.", color = Color.Gray)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Default.Email, null) }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, shape = RoundedCornerShape(12.dp))
                Button(onClick = { vm.resetPassword(email) },
                    enabled = email.isNotBlank() && state !is AuthState.Loading,
                    modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(12.dp)
                ) {
                    if (state is AuthState.Loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White)
                    else Text("Send Reset Link")
                }
            }
        }
    }
}
