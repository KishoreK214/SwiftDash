package com.smartspend.ai.ui.screens.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartspend.ai.domain.model.Expense
import com.smartspend.ai.ui.theme.*
import com.smartspend.ai.util.CurrencyFormatter
import com.smartspend.ai.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    onNavigateBack: () -> Unit,
    onEditExpense: (Expense) -> Unit,
    vm: ExpenseViewModel = hiltViewModel()
) {
    val expenses by vm.expenses.collectAsState()
    var query by remember { mutableStateOf("") }
    val filtered = expenses.filter {
        query.isBlank() || it.title.contains(query, true) || it.category.name.contains(query, true) || it.merchant.contains(query, true)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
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
                        Text("Transactions History", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(24.dp))
                    
                    // Search Bar inside Header
                    OutlinedTextField(
                        value = query, 
                        onValueChange = { query = it }, 
                        placeholder = { Text("Search merchant or category...", color = Color.White.copy(0.6f)) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.White) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true, 
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(0.15f),
                            unfocusedContainerColor = Color.White.copy(0.1f),
                            focusedBorderColor = Color.White.copy(0.3f),
                            unfocusedBorderColor = Color.White.copy(0.1f),
                            cursorColor = Color.White,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (query.isBlank()) "🧾" else "🔍", fontSize = 64.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            if (query.isBlank()) "No transactions yet" else "No results for \"$query\"", 
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text("Your spending history will appear here", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(top = 8.dp),
                    contentPadding = PaddingValues(bottom = 200.dp)
                ) {
                    items(filtered, key = { it.id }) { expense ->
                        SwipeableExpenseItem(
                            expense = expense,
                            onDelete = { vm.deleteExpense(expense) },
                            onEdit = { onEditExpense(expense) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableExpenseItem(
    expense: Expense,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val swipeState = rememberSwipeToDismissBoxState()
    
    LaunchedEffect(swipeState.currentValue) {
        when (swipeState.currentValue) {
            SwipeToDismissBoxValue.EndToStart -> {
                onDelete()
                swipeState.reset()
            }
            SwipeToDismissBoxValue.StartToEnd -> {
                onEdit()
                swipeState.reset()
            }
            else -> {}
        }
    }

    SwipeToDismissBox(
        state = swipeState,
        backgroundContent = {
            val direction = swipeState.dismissDirection
            val color = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Color(0xFF4CAF50) // Green for Edit
                SwipeToDismissBoxValue.EndToStart -> Color(0xFFF44336) // Red for Delete
                else -> Color.Transparent
            }
            val alignment = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                else -> Alignment.Center
            }
            val icon = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Edit
                SwipeToDismissBoxValue.EndToStart -> Icons.Default.Delete
                else -> null
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color)
                    .padding(horizontal = 24.dp),
                contentAlignment = alignment
            ) {
                if (icon != null) {
                    Icon(icon, null, tint = Color.White)
                }
            }
        },
        content = {
            TransactionExpenseItem(expense)
        }
    )
}

@Composable
fun TransactionExpenseItem(expense: Expense) {
    val fmt = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
    val style = expense.category.getStyle()
    Surface(
        color = MaterialTheme.colorScheme.background
    ) {
        Column {
            ListItem(
                modifier = Modifier.padding(horizontal = 8.dp),
                headlineContent = { Text(expense.title.ifEmpty { expense.merchant.ifEmpty { expense.category.name } }, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
                supportingContent = { Text("${expense.category.name} • ${fmt.format(expense.date)}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp) },
                trailingContent = { 
                    Text(
                        "-${CurrencyFormatter.formatFull(expense.amount)}", 
                        fontWeight = FontWeight.Black, 
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.error 
                    ) 
                },
                leadingContent = {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(style.color.copy(0.1f)), 
                        contentAlignment = Alignment.Center) {
                        Text(
                            text = style.emoji,
                            fontSize = 24.sp
                        )
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(0.3f))
        }
    }
}
