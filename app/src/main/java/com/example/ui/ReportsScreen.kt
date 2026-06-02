package com.example.ui

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.locale.LocalAppStrings
import com.example.viewmodel.FinanceViewModel
import java.text.NumberFormat

fun filterByPeriod(transactions: List<com.example.data.TransactionEntity>, period: String): List<com.example.data.TransactionEntity> {
    val now = System.currentTimeMillis()
    val cutoff = when (period) {
        "week"   -> now - 7L * 24 * 60 * 60 * 1000
        "month"  -> now - 30L * 24 * 60 * 60 * 1000
        "3month" -> now - 90L * 24 * 60 * 60 * 1000
        "year"   -> now - 365L * 24 * 60 * 60 * 1000
        else     -> 0L
    }
    return transactions.filter { it.date >= cutoff }
}

@Composable
fun ReportsScreen(viewModel: FinanceViewModel) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    
    var selectedPeriod by remember { androidx.compose.runtime.mutableStateOf("month") }
    val filtered = filterByPeriod(transactions, selectedPeriod)
    
    val expenses = filtered.filter { it.type == "EXPENSE" }
    val avgExpense = if (expenses.isNotEmpty()) expenses.sumOf { it.amount } / expenses.size else 0.0
    
    val categoryCount = expenses.map { it.category }.distinct().size
    val totalExpense = expenses.sumOf { it.amount }
    val formatter = NumberFormat.getNumberInstance().apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(strings.reports, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(16.dp))
            
            val periods = listOf(
                "week"   to "ይህ ሳምንት",
                "month"  to "ይህ ወር",
                "3month" to "3 ወር",
                "year"   to "ይህ ዓመት",
                "all"    to "ሁሉም"
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                periods.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedPeriod == key,
                        onClick = { selectedPeriod = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Box(Modifier.width(4.dp).height(24.dp).background(MaterialTheme.colorScheme.error))
                        Spacer(Modifier.height(8.dp))
                        Text(strings.avgExpense, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("${formatter.format(avgExpense)}", color = MaterialTheme.colorScheme.error, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
                
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Box(Modifier.width(4.dp).height(24.dp).background(MaterialTheme.colorScheme.primary))
                        Spacer(Modifier.height(8.dp))
                        Text(strings.categoryCount, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("$categoryCount", color = MaterialTheme.colorScheme.primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(strings.expenseBreakdown, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(24.dp))
                    
                    if (expenses.isEmpty()) {
                        EmptyStateView(
                            emoji = "📊",
                            title = "ምንም ወጪ አልተመዘገበም",
                            subtitle = "ወጪ ሲጨምር\nዝርዝር ሪፖርት ይታያል"
                        )
                    } else {
                        val grouped = expenses.groupBy { it.category }.mapValues { it.value.sumOf { tx -> tx.amount } }
                        DonutChart(data = grouped)
                    }
                }
            }
        }
    }
}

@Composable
fun DonutChart(
    data: Map<String, Double>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return
    
    val total = data.values.sum()
    val colors = listOf(
        Color(0xFF2563EB), Color(0xFF22C55E), Color(0xFFEA580C),
        Color(0xFF7C3AED), Color(0xFF0891B2), Color(0xFFEF4444),
        Color(0xFFF59E0B), Color(0xFF10B981)
    )
    
    var animProgress by remember { androidx.compose.runtime.mutableStateOf(0f) }
    androidx.compose.runtime.LaunchedEffect(data) {
        animProgress = 0f
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(1000, easing = FastOutSlowInEasing)
        ) { value, _ -> animProgress = value }
    }
    
    Column {
        Canvas(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val diameter = size.minDimension * 0.75f
            val topLeft = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )
            val strokeWidth = diameter * 0.22f
            var startAngle = -90f
            
            data.entries.forEachIndexed { index, (_, value) ->
                val sweep = ((value / total) * 360f * animProgress).toFloat()
                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                startAngle += sweep
            }
        }
        
        // Legend below the donut
        data.entries.forEachIndexed { index, (category, value) ->
            val percentage = ((value / total) * 100).toInt()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(colors[index % colors.size], CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Text(category, modifier = Modifier.weight(1f),
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("$percentage%", fontSize = 13.sp, 
                    fontWeight = FontWeight.Bold,
                    color = colors[index % colors.size])
            }
        }
    }
}
