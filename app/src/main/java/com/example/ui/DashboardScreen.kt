package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.locale.LocalAppStrings
import com.example.ui.theme.TechText
import com.example.ui.theme.TechTextSecondary
import com.example.viewmodel.FinanceViewModel
import java.text.NumberFormat

import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff

import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: FinanceViewModel) {
    val haptic = LocalHapticFeedback.current
    val strings = LocalAppStrings.current
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val profileName by viewModel.profileName.collectAsStateWithLifecycle()
    val profilePicUri by viewModel.profilePicUri.collectAsStateWithLifecycle()
    val isBalanceHidden by viewModel.isBalanceHidden.collectAsStateWithLifecycle()

    val income = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val expense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val balance = income - expense
    val formatter = NumberFormat.getNumberInstance().apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    
    val pendingTasksValue = tasks.count { it.status == "PENDING" }
    
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greetingText = when (hour) {
        in 0..11 -> strings.goodMorning
        in 12..17 -> strings.goodAfternoon
        else -> strings.goodEvening
    }

    val displayBalance = if (isBalanceHidden) "****" else formatter.format(balance)
    val displayIncome = if (isBalanceHidden) "****" else "+ ${formatter.format(income)}"
    val displayExpense = if (isBalanceHidden) "****" else "- ${formatter.format(expense)}"

    var incomeAmount by remember { mutableStateOf("") }
    var incomeCategory by remember { mutableStateOf("ደመወዝ") }
    var incomeNote by remember { mutableStateOf("") }

    var expenseAmount by remember { mutableStateOf("") }
    var expenseCategory by remember { mutableStateOf("ምግብ") }
    var expenseNote by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "$greetingText, $profileName", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Text(
                        text = if (pendingTasksValue > 0) "📌 You have $pendingTasksValue tasks today." else "👏 All caught up today!",
                        fontSize = 14.sp, 
                        fontWeight = FontWeight.SemiBold, 
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    var showCalculator by remember { mutableStateOf(false) }
                    IconButton(onClick = { showCalculator = true }) {
                        Icon(painterResource(android.R.drawable.ic_menu_sort_by_size), contentDescription = "Calculator", tint = MaterialTheme.colorScheme.primary)
                    }
                    if (showCalculator) {
                        CalculatorDialog(onDismiss = { showCalculator = false })
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profilePicUri != null) {
                            AsyncImage(
                                model = profilePicUri,
                                contentDescription = "Profile",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.totalBalance, color = Color(0xFFBFDBFE), fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
                        IconButton(onClick = { viewModel.toggleBalanceVisibility() }, modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = if (isBalanceHidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Balance",
                                tint = Color(0xFFBFDBFE)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("Br", color = Color(0xFFDBEAFE), fontSize = 24.sp, fontWeight = FontWeight.Light, modifier = Modifier.padding(bottom = 4.dp, end = 8.dp))
                        Text(displayBalance, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(Modifier.height(24.dp))
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(strings.income, color = Color(0xFF93C5FD), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(displayIncome, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(strings.expense, color = Color(0xFFFCA5A5), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(displayExpense, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(strings.addIncome, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = incomeAmount,
                        onValueChange = { incomeAmount = it },
                        label = { Text(strings.amount) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = incomeNote,
                        onValueChange = { incomeNote = it },
                        label = { Text(strings.note) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val amt = incomeAmount.toDoubleOrNull()
                            if (amt != null) {
                                viewModel.addIncome(amt, incomeCategory, incomeNote)
                                incomeAmount = ""
                                incomeNote = ""
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.add, color = Color.White)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(strings.addExpense, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = expenseAmount,
                        onValueChange = { expenseAmount = it },
                        label = { Text(strings.amount) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = expenseNote,
                        onValueChange = { expenseNote = it },
                        label = { Text(strings.note) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val amt = expenseAmount.toDoubleOrNull()
                            if (amt != null) {
                                viewModel.addExpense(amt, expenseCategory, expenseNote)
                                expenseAmount = ""
                                expenseNote = ""
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.add, color = Color.White)
                    }
                }
            }
        }
        
        item {
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun CalculatorDialog(onDismiss: () -> Unit) {
    var display by remember { mutableStateOf("0") }
    var operand by remember { mutableStateOf("") }
    var operator by remember { mutableStateOf("") }

    val onAction: (String) -> Unit = { action ->
        when (action) {
            "C" -> {
                display = "0"
                operand = ""
                operator = ""
            }
            "DEL" -> {
                display = if (display.length > 1) display.dropLast(1) else "0"
            }
            "+", "-", "*", "/" -> {
                operand = display
                operator = action
                display = "0"
            }
            "=" -> {
                if (operand.isNotEmpty() && operator.isNotEmpty()) {
                    val op1 = operand.toDoubleOrNull() ?: 0.0
                    val op2 = display.toDoubleOrNull() ?: 0.0
                    display = when (operator) {
                        "+" -> (op1 + op2).toString()
                        "-" -> (op1 - op2).toString()
                        "*" -> (op1 * op2).toString()
                        "/" -> if (op2 != 0.0) (op1 / op2).toString() else "Error"
                        else -> display
                    }
                    if (display.endsWith(".0")) display = display.dropLast(2)
                    operand = ""
                    operator = ""
                }
            }
            else -> {
                display = if (display == "0") action else display + action
            }
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = display,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    maxLines = 1
                )
                
                val buttons = listOf(
                    listOf("C", "DEL", "/", "*"),
                    listOf("7", "8", "9", "-"),
                    listOf("4", "5", "6", "+"),
                    listOf("1", "2", "3", "="),
                    listOf("0", ".")
                )
                
                buttons.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { btn ->
                            val isOp = btn in listOf("+", "-", "*", "/", "=")
                            val isAction = btn in listOf("C", "DEL")
                            
                            val bgColor = when {
                                isOp -> MaterialTheme.colorScheme.primary
                                isAction -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            
                            val contentColor = when {
                                isOp -> MaterialTheme.colorScheme.onPrimary
                                isAction -> MaterialTheme.colorScheme.onErrorContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Button(
                                onClick = { onAction(btn) },
                                modifier = Modifier
                                    .weight(if (btn == "=") 1f else if (btn == "0") 2.2f else 1f)
                                    .aspectRatio(if (btn == "0" || btn == "=" || btn == ".") 2.2f else 1f),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = bgColor,
                                    contentColor = contentColor
                                )
                            ) {
                                Text(btn, fontSize = 24.sp, fontWeight = if (isOp || isAction) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Close Calculator", fontSize = 16.sp)
                }
            }
        }
    }
}

