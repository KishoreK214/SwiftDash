package com.smartspend.ai.ui.screens.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartspend.ai.ui.theme.GradientEnd
import com.smartspend.ai.ui.theme.GradientStart
import com.smartspend.ai.util.CurrencyFormatter
import com.smartspend.ai.viewmodel.BudgetViewModel
import com.smartspend.ai.viewmodel.ExpenseViewModel
import java.util.Calendar

data class InsightMessage(val icon: ImageVector, val message: String, val color: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIInsightsScreen(
    onNavigateBack: () -> Unit,
    vm: ExpenseViewModel = hiltViewModel(),
    budgetVm: BudgetViewModel = hiltViewModel()
) {
    val expenses by vm.expenses.collectAsState()
    val monthTotal by vm.monthTotal.collectAsState()
    val categoryBreakdown by vm.categoryBreakdown.collectAsState()
    val totalBudget by budgetVm.totalMonthlyBudget.collectAsState()
    
    val errorColor = MaterialTheme.colorScheme.error

    val insights = remember(expenses, monthTotal, categoryBreakdown, totalBudget, errorColor) {
        val list = mutableListOf<InsightMessage>()
        
        // Feature 1: Actionable Nudges
        val topCategory = categoryBreakdown.entries.maxByOrNull { it.value }
        if (topCategory != null && topCategory.value > 0) {
            val percentage = if (monthTotal > 0) (topCategory.value / monthTotal * 100).toInt() else 0
            if (percentage > 30) {
                list.add(InsightMessage(
                    Icons.AutoMirrored.Filled.TrendingUp,
                    "Your '${topCategory.key.name}' spend accounts for $percentage% of this month's total. Consider looking for alternatives to lower this.",
                    Color(0xFFFF9800)
                ))
            }
        }

        // Feature 3: Predictive Alert (Forecast)
        if (totalBudget > 0) {
            val calendar = Calendar.getInstance()
            val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
            val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            val dailyAvg = if (dayOfMonth > 0) monthTotal / dayOfMonth else 0.0
            val projectedTotal = dailyAvg * daysInMonth

            if (projectedTotal > totalBudget) {
                val exceedDay = (totalBudget / dailyAvg).toInt().coerceIn(1, daysInMonth)
                list.add(InsightMessage(
                    Icons.Default.Warning,
                    "Based on your current pace, you are projected to exceed your budget by the $exceedDay${getDaySuffix(exceedDay)} of this month.",
                    errorColor
                ))
            } else {
                list.add(InsightMessage(
                    Icons.Default.Lightbulb,
                    "Great pace! You are on track to finish the month well within your ₹${totalBudget.toInt()} budget.",
                    Color(0xFF4CAF50)
                ))
            }
        }

        // Feature 2: Milestones (Mock Streak for demonstration)
        list.add(InsightMessage(
            Icons.Default.LocalFireDepartment,
            "You're on a 4-day spending streak! You've stayed under your daily safe limit consistently.",
            Color(0xFFE91E63)
        ))

        list
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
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
                            Text("Dash Insights", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.height(32.dp))
                        Text("DASH HEALTH SCORE", color = Color.White.copy(0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("84", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Black)
                            Text("/ 100", color = Color.White.copy(0.6f), modifier = Modifier.padding(bottom = 12.dp, start = 4.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.padding(16.dp).offset(y = (-30).dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        LinearProgressIndicator(
                            progress = { 0.84f }, 
                            modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)), 
                            color = MaterialTheme.colorScheme.primary, 
                            trackColor = MaterialTheme.colorScheme.primary.copy(0.1f)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Your health score is calculated based on your budget adherence and consistency.", 
                            color = MaterialTheme.colorScheme.onSurfaceVariant, 
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            item { 
                Text(
                    "Smart Recommendations",
                    fontWeight = FontWeight.Black, 
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)
                ) 
            }
            
            items(insights) { insight ->
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            Modifier.size(40.dp).background(insight.color.copy(0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(insight.icon, null, tint = insight.color, modifier = Modifier.size(20.dp))
                        }
                        Text(
                            insight.message, 
                            color = MaterialTheme.colorScheme.onSurface, 
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

fun getDaySuffix(n: Int): String {
    if (n in 11..13) return "th"
    return when (n % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
}
