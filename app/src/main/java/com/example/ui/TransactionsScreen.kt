package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.locale.LocalAppStrings
import com.example.viewmodel.FinanceViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TransactionsScreen(viewModel: FinanceViewModel) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val formatter = NumberFormat.getNumberInstance().apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    var txToDelete by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }

    if (txToDelete != null) {
        AlertDialog(
            onDismissRequest = { txToDelete = null },
            title = { Text("Delete Transaction") },
            text = { Text(strings.deleteWarning) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTransaction(txToDelete!!)
                    txToDelete = null
                }) { Text(strings.yesDelete, color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { txToDelete = null }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.recentTransactions, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
        }

        if (transactions.isEmpty()) {
            EmptyStateView(
                emoji = "💸",
                title = "ምንም ግብይት የለም",
                subtitle = "ገቢ እና ወጪዎን ለመጀመር\nዳሽቦርዱ ላይ + ይጫኑ"
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                LazyColumn() {
                    items(transactions.size) { index ->
                        val tx = transactions[index]
                        
                        var visible by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                        androidx.compose.runtime.LaunchedEffect(Unit) {
                            kotlinx.coroutines.delay(index * 60L)
                            visible = true
                        }
                        androidx.compose.animation.AnimatedVisibility(
                            visible = visible,
                            enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(300)) + androidx.compose.animation.slideInVertically(
                                animationSpec = androidx.compose.animation.core.tween(300, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                                initialOffsetY = { it / 3 }
                            )
                        ) {
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) {
                                        txToDelete = tx.id
                                        true
                                    } else false
                                },
                                positionalThreshold = { it * 0.4f }
                            )

                            androidx.compose.runtime.LaunchedEffect(txToDelete) {
                                if (txToDelete == null) {
                                    dismissState.reset()
                                }
                            }

                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                enableDismissFromEndToStart = true,
                                backgroundContent = {
                                    val color by animateColorAsState(
                                        targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart)
                                            Color(0xFFEF4444) else Color(0xFFFFCDD2),
                                        label = "swipe_bg"
                                    )
                                    val scale by animateFloatAsState(
                                        targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart)
                                            1f else 0.75f,
                                        label = "swipe_icon_scale"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(color)
                                            .padding(end = 20.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color.White,
                                            modifier = Modifier.scale(scale).size(24.dp)
                                        )
                                    }
                                }
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surface)
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val style = getCategoryStyle(tx.category, tx.type)
                                        
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(style.bgColor, RoundedCornerShape(14.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(style.emoji, fontSize = 20.sp)
                                        }
                                        
                                        Spacer(Modifier.width(16.dp))
                                        
                                        Column(Modifier.weight(1f)) {
                                            Text(tx.category, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                            Spacer(Modifier.height(4.dp))
                                            val sdf = SimpleDateFormat("MMM dd • hh:mm a", Locale.getDefault())
                                            Text(sdf.format(Date(tx.date)), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (tx.note.isNotBlank()) {
                                                Text(tx.note, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                                            }
                                        }
                                        
                                        Column(horizontalAlignment = Alignment.End) {
                                            val color = if (tx.type == "INCOME") Color(0xFF10B981) else MaterialTheme.colorScheme.error
                                            val sign = if (tx.type == "INCOME") "+" else "-"
                                            Text(
                                                text = "$sign${formatter.format(tx.amount)}", 
                                                fontSize = 14.sp, 
                                                fontWeight = FontWeight.Bold, 
                                                color = color,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                    
                                    if (index < transactions.size - 1) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class CategoryStyle(val emoji: String, val bgColor: Color, val iconColor: Color)

fun getCategoryStyle(category: String, type: String): CategoryStyle {
    return when (category) {
        // EXPENSE categories
        "ምግብ"        -> CategoryStyle("🍽️", Color(0xFFFFF3E0), Color(0xFFE65100))
        "ትራንስፖርት"   -> CategoryStyle("🚗", Color(0xFFE3F2FD), Color(0xFF1565C0))
        "ጤና"         -> CategoryStyle("🏥", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        "ትምህርት"      -> CategoryStyle("📚", Color(0xFFF3E5F5), Color(0xFF6A1B9A))
        "መዝናኛ"       -> CategoryStyle("🎮", Color(0xFFFCE4EC), Color(0xFFC62828))
        "ቤት"         -> CategoryStyle("🏠", Color(0xFFE0F2F1), Color(0xFF00695C))
        "ልብስ"        -> CategoryStyle("👗", Color(0xFFFFF8E1), Color(0xFFF57F17))
        // INCOME categories  
        "ደመወዝ"       -> CategoryStyle("💼", Color(0xFFE3F2FD), Color(0xFF1565C0))
        "ንግድ"        -> CategoryStyle("📈", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        "ስጦታ"        -> CategoryStyle("🎁", Color(0xFFFCE4EC), Color(0xFFC62828))
        "ኢንቨስትመንት"  -> CategoryStyle("💹", Color(0xFFE0F7FA), Color(0xFF00838F))
        // default
        else -> if (type == "INCOME")
                    CategoryStyle("💰", Color(0xFFE8F5E9), Color(0xFF2E7D32))
                else
                    CategoryStyle("💸", Color(0xFFFFF3E0), Color(0xFFE65100))
    }
}