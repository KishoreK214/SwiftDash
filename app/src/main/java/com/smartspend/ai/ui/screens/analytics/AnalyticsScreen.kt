package com.smartspend.ai.ui.screens.analytics

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartspend.ai.ui.theme.*
import com.smartspend.ai.util.CurrencyFormatter
import com.smartspend.ai.viewmodel.ExpenseViewModel
import kotlin.math.atan2
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(onNavigateBack: () -> Unit, vm: ExpenseViewModel = hiltViewModel()) {
    val expenses by vm.expenses.collectAsState()
    val categoryBreakdown by vm.categoryBreakdown.collectAsState()
    val monthTotal by vm.monthTotal.collectAsState()
    val topCategories = categoryBreakdown.entries.filter { it.value > 0 }.sortedByDescending { it.value }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 120.dp)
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
                            Text("Dash Analytics", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.height(32.dp))
                        Text("TOTAL MONTHLY SPENDING", color = Color.White.copy(0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(
                            CurrencyFormatter.formatFull(monthTotal),
                            color = Color.White,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-30).dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard("Transactions", "${expenses.size}", Icons.Default.BarChart, Modifier.weight(1f), MaterialTheme.colorScheme.primary)
                    StatCard("Top Category", topCategories.firstOrNull()?.key?.name ?: "N/A", Icons.Default.Insights, Modifier.weight(1f), MaterialTheme.colorScheme.secondary)
                }
            }

            item {
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Spending Distribution", 
                            fontWeight = FontWeight.Black, 
                            fontSize = 18.sp, 
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(32.dp))
                        
                        if (topCategories.isNotEmpty()) {
                            var selectedIndex by remember { mutableIntStateOf(-1) }
                            
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
                                ModernPieChart(
                                    topCategories = topCategories,
                                    selectedIndex = selectedIndex,
                                    onSliceClick = { index ->
                                        selectedIndex = if (selectedIndex == index) -1 else index
                                    }
                                )
                                
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (selectedIndex == -1) {
                                        Text("Monthly", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            CurrencyFormatter.format(monthTotal),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 22.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    } else {
                                        val entry = topCategories[selectedIndex]
                                        val style = entry.key.getStyle()
                                        Text(
                                            style.emoji + " " + entry.key.name, 
                                            color = style.color, 
                                            fontSize = 16.sp, 
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            CurrencyFormatter.format(entry.value),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 20.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            "${(entry.value / monthTotal * 100).toInt()}%",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else {
                            Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                                Text("Add some expenses to see your dash!", color = Color.Gray, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Category Breakdown", fontWeight = FontWeight.Black, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                        if (topCategories.isEmpty()) {
                            Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                Text("No data available", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            topCategories.forEach { entry ->
                                val cat = entry.key
                                val amount = entry.value
                                val pct = if (monthTotal > 0) (amount / monthTotal).toFloat() else 0f
                                val style = cat.getStyle()
                                
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                Modifier.size(32.dp).background(style.color.copy(0.1f), CircleShape), 
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(style.emoji, fontSize = 16.sp)
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Text(cat.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(CurrencyFormatter.formatFull(amount), fontWeight = FontWeight.Black, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                            Text("${(pct * 100).toInt()}%", fontSize = 11.sp, color = style.color, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { pct }, 
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), 
                                        color = style.color,
                                        trackColor = style.color.copy(0.1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModernPieChart(
    topCategories: List<Map.Entry<com.smartspend.ai.domain.model.ExpenseCategory, Double>>,
    selectedIndex: Int,
    thickness: Dp = 28.dp, // Slightly thinner for a cleaner look
    onSliceClick: (Int) -> Unit
) {
    val totalSum = topCategories.sumOf { it.value }.toFloat()
    // Add small gaps between segments
    val gapAngle = 4f 
    val effectiveTotalAngle = 360f - (topCategories.size * gapAngle)
    val proportions = topCategories.map { it.value.toFloat() * effectiveTotalAngle / totalSum }

    val animateChart by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1200, easing = LinearOutSlowInEasing),
        label = "PieChartAnimation"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(topCategories) {
                detectTapGestures { offset ->
                    val canvasWidth = size.width.toFloat()
                    val canvasHeight = size.height.toFloat()
                    val centerX = canvasWidth / 2
                    val centerY = canvasHeight / 2

                    val x = offset.x - centerX
                    val y = offset.y - centerY

                    val distance = sqrt(x * x + y * y)
                    val outerRadius = minOf(centerX, centerY)
                    val innerRadius = outerRadius - thickness.toPx()

                    if (distance in (innerRadius - 30f)..(outerRadius + 30f)) {
                        var angle = Math.toDegrees(atan2(y.toDouble(), x.toDouble())).toFloat()
                        if (angle < 0) angle += 360f

                        var normalizedAngle = (angle - 270f)
                        if (normalizedAngle < 0) normalizedAngle += 360f

                        val currentTotalAngle = 360f * animateChart
                        if (normalizedAngle <= currentTotalAngle) {
                            var cumulativeAngle = 0f
                            for (i in proportions.indices) {
                                cumulativeAngle += proportions[i] + gapAngle
                                if (normalizedAngle <= cumulativeAngle) {
                                    onSliceClick(i)
                                    break
                                }
                            }
                        }
                    } else if (distance < innerRadius) {
                        onSliceClick(-1)
                    }
                }
            }
    ) {
        var startAngle = 270f
        proportions.forEachIndexed { index, angle ->
            val isSelected = selectedIndex == index
            val style = topCategories[index].key.getStyle()
            
            drawArc(
                color = style.color,
                startAngle = startAngle,
                sweepAngle = angle * animateChart,
                useCenter = false,
                style = Stroke(
                    width = if (isSelected) (thickness + 12.dp).toPx() else thickness.toPx(), 
                    cap = StrokeCap.Round
                )
            )
            // Advance by angle + gap
            startAngle += angle + gapAngle
        }
    }
}

@Composable
fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, color: Color) {
    Card(
        modifier = modifier, 
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Box(Modifier.size(32.dp).background(color.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
