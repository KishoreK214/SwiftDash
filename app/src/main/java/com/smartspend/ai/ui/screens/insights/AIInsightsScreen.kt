package com.smartspend.ai.ui.screens.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartspend.ai.ui.theme.GradientEnd
import com.smartspend.ai.ui.theme.GradientStart
import com.smartspend.ai.util.CurrencyFormatter
import com.smartspend.ai.viewmodel.ExpenseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIInsightsScreen(onNavigateBack: () -> Unit, vm: ExpenseViewModel = hiltViewModel()) {
    val expenses by vm.expenses.collectAsState()
    val monthTotal by vm.monthTotal.collectAsState()
    val categoryBreakdown by vm.categoryBreakdown.collectAsState()
    val topCategory = categoryBreakdown.entries.maxByOrNull { it.value }

    val insights = buildList {
        if (monthTotal > 0) add("💰 Swift Analysis: You've dashed through ${CurrencyFormatter.formatFull(monthTotal)} this month.")
        topCategory?.let { (cat, amt) -> if (amt > 0) add("📈 Trend Alert: Your biggest spend is on ${cat.name} (${CurrencyFormatter.formatFull(amt)}).") }
        if (expenses.size > 10) add("🎯 Consistency: ${expenses.size} transactions logged. You're maintaining a great Dash habit!")
        add("💡 Smart Tip: Setting a total monthly budget in the Budget tab helps SwiftDash keep you on track.")
        add("⚡ Speed Up: Enable SMS auto-detection in Profile to log expenses instantly.")
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp) // Ensures all insights are visible above the floating nav bar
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
                            Text("Swift Insights", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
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
                            "Excellent — Your Dash is looking Swift!", 
                            color = MaterialTheme.colorScheme.onSurfaceVariant, 
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            item { 
                Text(
                    "Dash Recommendations",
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
                            Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary.copy(0.08f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Lightbulb, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        Text(
                            insight, 
                            color = MaterialTheme.colorScheme.onSurface, 
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}
