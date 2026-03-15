package com.smartspend.ai.ui.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartspend.ai.ui.theme.*
import com.smartspend.ai.util.CurrencyFormatter
import com.smartspend.ai.viewmodel.BudgetViewModel
import com.smartspend.ai.viewmodel.CategorySpending

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(onNavigateBack: () -> Unit, vm: BudgetViewModel = hiltViewModel()) {
    val categorySpending by vm.categorySpending.collectAsState()
    val totalMonthlyBudget by vm.totalMonthlyBudget.collectAsState()
    
    var showTotalBudgetDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(Brush.horizontalGradient(listOf(GradientStart, GradientEnd)))
                        .padding(24.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier.background(Color.White.copy(0.2f), CircleShape)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                            }
                            Spacer(Modifier.width(16.dp))
                            Text("Budgeting", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.weight(1f))
                            IconButton(
                                onClick = { showTotalBudgetDialog = true },
                                modifier = Modifier.background(Color.White.copy(0.2f), CircleShape)
                            ) {
                                Icon(Icons.Default.Edit, "Edit Total Budget", tint = Color.White)
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        Text("TOTAL MONTHLY BUDGET", color = Color.White.copy(0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(
                            CurrencyFormatter.formatFull(totalMonthlyBudget),
                            color = Color.White,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black
                        )
                        val totalSpent = categorySpending.sumOf { it.spent }
                        val totalRemaining = (totalMonthlyBudget - totalSpent).coerceAtLeast(0.0)
                        Text(
                            "Remaining: ${CurrencyFormatter.formatFull(totalRemaining)}",
                            color = Color.White.copy(0.8f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            
            item {
                Text(
                    "Automatic Category Spending",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
                )
            }
            
            if (categorySpending.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📊", fontSize = 64.sp)
                            Spacer(Modifier.height(16.dp))
                            Text("No spending detected", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Text("Your category breakdown will appear here", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                items(categorySpending) { spending ->
                    SpendingCard(spending)
                }
            }
        }
    }

    if (showTotalBudgetDialog) {
        var tempTotal by remember { mutableStateOf(totalMonthlyBudget.toString()) }
        AlertDialog(
            onDismissRequest = { showTotalBudgetDialog = false },
            title = { Text("Set Monthly Budget", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempTotal,
                    onValueChange = { tempTotal = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = { 
                        tempTotal.toDoubleOrNull()?.let { vm.setTotalBudget(it) }
                        showTotalBudgetDialog = false 
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showTotalBudgetDialog = false }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(28.dp)
        )
    }
}

@Composable
fun SpendingCard(spending: CategorySpending) {
    val style = spending.category.getStyle()
    Card(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .background(style.color.copy(0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = style.emoji,
                            fontSize = 20.sp
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(spending.category.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text("${(spending.percentageOfTotal * 100).toInt()}% of monthly budget", fontSize = 11.sp, color = style.color, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    CurrencyFormatter.formatFull(spending.spent),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            }
            
            LinearProgressIndicator(
                progress = { spending.percentageOfTotal.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = if (spending.percentageOfTotal > 1f) MaterialTheme.colorScheme.error else style.color,
                trackColor = style.color.copy(0.1f)
            )
            
            if (spending.percentageOfTotal > 1f) {
                Text(
                    "⚠️ Exceeds total budget!",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
