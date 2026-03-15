package com.smartspend.ai.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartspend.ai.ui.theme.GradientEnd
import com.smartspend.ai.ui.theme.GradientStart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onNavigateBack: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Brush.horizontalGradient(listOf(GradientStart, GradientEnd)))
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.background(Color.White.copy(0.2f), CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(16.dp))
                    Text(
                        "Privacy Policy", 
                        color = Color.White, 
                        fontSize = 24.sp, 
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PolicySection(
                    title = "1. Information We Collect",
                    content = "SwiftDash collects transaction-related SMS data to automatically log expenses. We also collect basic profile information (name, email) when you create an account."
                )
                
                PolicySection(
                    title = "2. How We Use Data",
                    content = "Your data is used solely to provide financial insights, category-wise spending analysis, and budget tracking. SMS processing happens locally on your device to ensure maximum privacy."
                )

                PolicySection(
                    title = "3. Local Storage",
                    content = "Financial transactions are stored in a secure local database on your device. We do not sell or trade your personal spending habits to third parties."
                )

                PolicySection(
                    title = "4. Permissions",
                    content = "The app requires SMS permissions to detect bank alerts. You can toggle this feature off at any time in the Profile settings. Biometric data is used only for local device authentication."
                )

                PolicySection(
                    title = "5. Security",
                    content = "We implement industry-standard security measures to protect your data. However, no method of electronic storage is 100% secure, and we cannot guarantee absolute security."
                )

                PolicySection(
                    title = "6. Contact Us",
                    content = "If you have any questions about this Privacy Policy, please contact us at support@swiftdash.ai"
                )
                
                Spacer(Modifier.height(40.dp))
                
                Text(
                    "Last updated: March 2024",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun PolicySection(title: String, content: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 20.sp
        )
    }
}
