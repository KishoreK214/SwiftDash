package com.smartspend.ai.ui.screens.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartspend.ai.domain.model.Expense
import com.smartspend.ai.domain.model.ExpenseCategory
import com.smartspend.ai.domain.model.PaymentMethod
import com.smartspend.ai.ui.theme.*
import com.smartspend.ai.viewmodel.ExpenseViewModel
import java.util.Date

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    onNavigateBack: () -> Unit,
    expenseToEdit: Expense? = null,
    vm: ExpenseViewModel = hiltViewModel()
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.OTHER) }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.UPI) }
    var note by remember { mutableStateOf("") }

    // Populate fields when expenseToEdit is loaded
    LaunchedEffect(expenseToEdit) {
        expenseToEdit?.let {
            title = it.title.ifEmpty { it.merchant }
            amount = it.amount.toInt().toString() // Show as integer if possible for cleaner look
            selectedCategory = it.category
            selectedPayment = it.paymentMethod
            note = it.note
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: return@ExtendedFloatingActionButton
                    if (expenseToEdit != null) {
                        vm.updateExpense(expenseToEdit.copy(
                            title = title,
                            amount = amt,
                            category = selectedCategory,
                            paymentMethod = selectedPayment,
                            note = note
                        ))
                    } else {
                        vm.addExpense(Expense(
                            title = title,
                            amount = amt,
                            category = selectedCategory,
                            paymentMethod = selectedPayment,
                            date = Date(),
                            note = note
                        ))
                    }
                    onNavigateBack()
                },
                expanded = amount.isNotBlank() && amount.toDoubleOrNull() != null,
                icon = { Icon(Icons.Default.Save, null) },
                text = { Text(if (expenseToEdit != null) "Update Changes" else "Save Expense", fontWeight = FontWeight.Bold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 100.dp)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Header with Dynamic Title
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Brush.horizontalGradient(listOf(GradientStart, GradientEnd)))
                    .padding(24.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.background(Color.White.copy(0.2f), CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                        }
                        Spacer(Modifier.width(16.dp))
                        Text(
                            text = if (expenseToEdit != null) "Modify Transaction" else "Add Expense",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    Text("TRANSACTION AMOUNT", color = Color.White.copy(0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("₹", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.width(8.dp))
                        BasicTextField(
                            value = amount,
                            onValueChange = { input -> 
                                if (input.all { char -> char.isDigit() || char == '.' }) amount = input 
                            },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White,
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Black
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            cursorBrush = SolidColor(Color.White)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .offset(y = (-20).dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Basic Info", fontWeight = FontWeight.Black, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        
                        OutlinedTextField(
                            value = title, 
                            onValueChange = { title = it }, 
                            label = { Text("Title / Merchant Name") },
                            modifier = Modifier.fillMaxWidth(), 
                            singleLine = true, 
                            shape = RoundedCornerShape(16.dp)
                        )

                        Text("Classification", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExpenseCategory.entries.forEach { cat ->
                                val style = cat.getStyle()
                                FilterChip(
                                    selected = selectedCategory == cat, 
                                    onClick = { selectedCategory = cat }, 
                                    label = { Text("${style.emoji} ${cat.name}") },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        Text("Payment Source", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PaymentMethod.entries.forEach { method ->
                                FilterChip(
                                    selected = selectedPayment == method, 
                                    onClick = { selectedPayment = method }, 
                                    label = { Text(method.name) },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = note, 
                            onValueChange = { note = it }, 
                            label = { Text("Additional Notes") },
                            modifier = Modifier.fillMaxWidth(), 
                            maxLines = 3, 
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }

                // Reference Section for Auto-Detected Items
                if (expenseToEdit != null && (expenseToEdit.isAutoDetected || expenseToEdit.merchant.isNotEmpty())) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text("Original Details", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(8.dp))
                            if (expenseToEdit.merchant.isNotEmpty()) {
                                Text("Merchant: ${expenseToEdit.merchant}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                            if (expenseToEdit.isAutoDetected) {
                                Spacer(Modifier.height(4.dp))
                                Text("Detection Source: SMS Alert", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                
                Spacer(Modifier.height(120.dp))
            }
        }
    }
}
