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
fun AddExpenseScreen(onNavigateBack: () -> Unit, vm: ExpenseViewModel = hiltViewModel()) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.OTHER) }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.UPI) }
    var note by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: return@ExtendedFloatingActionButton
                    vm.addExpense(Expense(title = title, amount = amt, category = selectedCategory,
                        paymentMethod = selectedPayment, date = Date(), note = note))
                    onNavigateBack()
                },
                expanded = amount.isNotBlank() && amount.toDoubleOrNull() != null,
                icon = { Icon(Icons.Default.Save, null) },
                text = { Text("Save Expense", fontWeight = FontWeight.Bold) },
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
            // Header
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
                        Text("Add Expense", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(24.dp))
                    Text("ENTER AMOUNT", color = Color.White.copy(0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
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
                        Text("Details", fontWeight = FontWeight.Black, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        
                        // Quick amount presets
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("100", "500", "1000", "5000").forEach { preset ->
                                FilterChip(
                                    selected = amount == preset, 
                                    onClick = { amount = preset }, 
                                    label = { Text("₹$preset") },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = title, 
                            onValueChange = { title = it }, 
                            label = { Text("Title (e.g. Lunch)") },
                            modifier = Modifier.fillMaxWidth(), 
                            singleLine = true, 
                            shape = RoundedCornerShape(16.dp)
                        )

                        Text("Category", fontWeight = FontWeight.Bold, fontSize = 14.sp)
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

                        Text("Payment Method", fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
                            label = { Text("Note (optional)") },
                            modifier = Modifier.fillMaxWidth(), 
                            maxLines = 3, 
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
                
                Spacer(Modifier.height(200.dp)) // Increased spacer to ensure visibility above nav bar
            }
        }
    }
}
