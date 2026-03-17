package com.smartspend.ai.ui.screens.home

import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartspend.ai.domain.model.Expense
import com.smartspend.ai.ui.theme.*
import com.smartspend.ai.util.CurrencyFormatter
import com.smartspend.ai.viewmodel.AuthViewModel
import com.smartspend.ai.viewmodel.BudgetViewModel
import com.smartspend.ai.viewmodel.ExpenseViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onNavigateToAddExpense: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToBudget: () -> Unit,
    onNavigateToInsights: () -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToProfile: () -> Unit,
    vm: ExpenseViewModel = hiltViewModel(),
    authVm: AuthViewModel = hiltViewModel(),
    budgetVm: BudgetViewModel = hiltViewModel()
) {
    val expenses by vm.expenses.collectAsState()
    val todayTotal by vm.todayTotal.collectAsState()
    val monthTotal by vm.monthTotal.collectAsState()
    val user by authVm.currentUser.collectAsState()
    val totalBudget by budgetVm.totalMonthlyBudget.collectAsState()

    var selectedDayTransactions by remember { mutableStateOf<List<Expense>?>(null) }
    var selectedDayLabel by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "fab_bounce")
    val fabScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fab_scale"
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddExpense, 
                containerColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .padding(bottom = 120.dp)
                    .scale(fabScale)
            ) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }
    ) { _ -> 
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 200.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(Brush.horizontalGradient(listOf(GradientStart, GradientEnd)))
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    Column {
                        Row(modifier = Modifier.fillMaxWidth().padding(top=14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Welcome back,", color = Color.White.copy(0.7f), fontSize = 16.sp)
                                Text(
                                    user?.name ?: "SwiftDash",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .shadow(elevation = 4.dp, shape = CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable { onNavigateToProfile() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user?.name?.firstOrNull()?.toString()?.uppercase() ?: "?",
                                    color = Primary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("MONTHLY EXPENDITURE", color = Color.White.copy(0.7f), fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(
                            CurrencyFormatter.formatFull(monthTotal), 
                            color = Color.White, 
                            fontSize = 40.sp, 
                            fontWeight = FontWeight.Black
                        )
                        
                        if (totalBudget > 0) {
                            val progress = (monthTotal / totalBudget).toFloat().coerceIn(0f, 1f)
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = Color.White,
                                    trackColor = Color.White.copy(alpha = 0.3f),
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                val remainingBudget = (totalBudget - monthTotal).coerceAtLeast(0.0)
                                val calendar = Calendar.getInstance()
                                val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                                val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
                                val daysRemaining = (daysInMonth - currentDay + 1).coerceAtLeast(1)
                                val dailySafeSpend = remainingBudget / daysRemaining
                                
                                Text(
                                    text = "Daily safe spend: ${CurrencyFormatter.format(dailySafeSpend)} to stay on track",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Text(
                                "Total spent so far this month", 
                                color = Color.White.copy(0.7f), 
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-35).dp), 
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    QuickStatCard("Today", CurrencyFormatter.format(todayTotal), Icons.Default.Today, Modifier.weight(1f), Secondary)
                    QuickStatCard("Total Trips", "${expenses.size}", Icons.Default.Receipt, Modifier.weight(1f), Tertiary)
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp).offset(y = (-15).dp)) {
                    Text("Spending Trend (Last 7 Days)", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(bottom = 12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        ExpenseBarGraph(
                            expenses = expenses, 
                            modifier = Modifier.fillMaxWidth().height(220.dp).padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 12.dp),
                            onDaySelected = { date, label ->
                                val cal = Calendar.getInstance().apply { time = date }
                                val day = cal.get(Calendar.DAY_OF_YEAR)
                                val year = cal.get(Calendar.YEAR)
                                
                                selectedDayTransactions = expenses.filter {
                                    val eCal = Calendar.getInstance().apply { time = it.date }
                                    eCal.get(Calendar.DAY_OF_YEAR) == day && eCal.get(Calendar.YEAR) == year
                                }
                                selectedDayLabel = label
                            }
                        )
                    }
                }
            }

            // Feature 3: Interactive Trends mini-list
            if (selectedDayTransactions != null) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Expenses on $selectedDayLabel", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            IconButton(onClick = { selectedDayTransactions = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                            }
                        }
                        if (selectedDayTransactions!!.isEmpty()) {
                            Text("No expenses logged for this day", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
                        } else {
                            selectedDayTransactions!!.forEach { expense ->
                                TransactionMiniItem(expense)
                            }
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp).offset(y = (-5).dp)) {
                    Text("Services", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(bottom = 12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickActionButton("Analytics", Icons.Default.BarChart, onNavigateToAnalytics, Modifier.weight(1f))
                        QuickActionButton("Budget", Icons.Default.AccountBalanceWallet, onNavigateToBudget, Modifier.weight(1f))
                        QuickActionButton("History", Icons.Default.History, onNavigateToTransactions, Modifier.weight(1f))
                        QuickActionButton("Insights", Icons.Default.Lightbulb, onNavigateToInsights, Modifier.weight(1f))
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, 
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Transactions", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
                    TextButton(onClick = onNavigateToTransactions) { 
                        Text("View All", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) 
                    }
                }
            }
            if (expenses.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📊", fontSize = 64.sp)
                            Spacer(Modifier.height(16.dp))
                            Text("Clean slate!", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Text("Your expenses will appear here", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                itemsIndexed(expenses.take(5)) { index, expense ->
                    var visible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        delay(index * 100L)
                        visible = true
                    }
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 2 }
                    ) {
                        ExpenseItem(expense)
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseBarGraph(
    expenses: List<Expense>, 
    modifier: Modifier = Modifier,
    onDaySelected: (Date, String) -> Unit = { _, _ -> }
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
    
    var animationPlayed by remember { mutableStateOf(false) }
    val animateProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, delayMillis = 200, easing = FastOutSlowInEasing),
        label = "graph_animation"
    )

    LaunchedEffect(Unit) { animationPlayed = true }

    val graphData = remember(expenses) {
        val last7Days = (0..6).reversed().map {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -it)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.time
        }
        
        last7Days.map { date ->
            val nextDay = Calendar.getInstance().apply { time = date; add(Calendar.DAY_OF_YEAR, 1) }.time
            val amount = expenses.filter { it.date.after(date) && it.date.before(nextDay) }.sumOf { it.amount }
            val label = SimpleDateFormat("EEE", Locale.getDefault()).format(date)
            val isToday = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) == Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_YEAR)
            Triple(label, amount, isToday)
        }
    }

    val last7Dates = remember(expenses) {
        (0..6).reversed().map {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -it)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.time
        }
    }

    val maxAmount = remember(graphData) { (graphData.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0) }

    Canvas(modifier = modifier.pointerInput(Unit) {
        detectTapGestures { offset ->
            val barSpacing = size.width / graphData.size
            val index = (offset.x / barSpacing).toInt().coerceIn(0, graphData.size - 1)
            onDaySelected(last7Dates[index], graphData[index].first)
        }
    }) {
        val canvasWidth = size.width
        val canvasHeight = size.height - 40.dp.toPx()
        val barCount = graphData.size
        val barWidth = (canvasWidth / barCount) * 0.7f
        val barSpacing = (canvasWidth / barCount)
        
        for (i in 0..4) {
            val yGrid = canvasHeight - (i * canvasHeight / 4)
            drawLine(
                color = gridColor,
                start = Offset(0f, yGrid),
                end = Offset(canvasWidth, yGrid),
                strokeWidth = 0.5.dp.toPx()
            )
        }

        graphData.forEachIndexed { index, data ->
            val xCenter = index * barSpacing + (barSpacing / 2)
            val fullBarHeight = (data.second.toFloat() / maxAmount.toFloat() * canvasHeight).coerceAtLeast(4.dp.toPx())
            val animatedBarHeight = fullBarHeight * animateProgress
            val xStart = xCenter - (barWidth / 2)
            val yStart = canvasHeight - animatedBarHeight

            val colors = if (data.third) {
                listOf(secondaryColor, secondaryColor.copy(alpha = 0.7f))
            } else {
                listOf(primaryColor, primaryColor.copy(alpha = 0.7f))
            }

            drawRoundRect(
                brush = Brush.verticalGradient(colors = colors),
                topLeft = Offset(xStart, yStart),
                size = Size(barWidth, animatedBarHeight),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )

            drawContext.canvas.nativeCanvas.drawText(
                data.first,
                xCenter,
                canvasHeight + 25.dp.toPx(),
                android.graphics.Paint().apply {
                    color = if (data.third) secondaryColor.toArgb() else labelColor.toArgb()
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 12.sp.toPx()
                    isAntiAlias = true
                    if (data.third) typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            )

            if (data.second > 0 && animateProgress > 0.8f) {
                drawContext.canvas.nativeCanvas.drawText(
                    "₹${data.second.toInt()}",
                    xCenter,
                    yStart - 10.dp.toPx(),
                    android.graphics.Paint().apply {
                        color = (if (data.third) secondaryColor else primaryColor).toArgb()
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 10.sp.toPx()
                        isAntiAlias = true
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        alpha = ((animateProgress - 0.8f) * 5 * 255).toInt()
                    }
                )
            }
        }
    }
}

@Composable
fun TransactionMiniItem(expense: Expense) {
    val style = expense.category.getStyle()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(style.color.copy(0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = style.emoji, fontSize = 16.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = expense.title.ifEmpty { expense.merchant.ifEmpty { expense.category.name } },
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }
        Text(
            text = "-${CurrencyFormatter.format(expense.amount)}",
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun QuickStatCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier, iconColor: Color = Primary) {
    Card(
        modifier = modifier, 
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                Modifier
                    .size(36.dp)
                    .background(iconColor.copy(0.15f), CircleShape), 
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun QuickActionButton(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable(onClick = onClick), 
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(), 
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(8.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun ExpenseItem(expense: Expense) {
    val fmt = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
    val style = expense.category.getStyle()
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
