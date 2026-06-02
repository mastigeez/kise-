package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.locale.LocalAppStrings
import com.example.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import java.util.Calendar

@Composable
fun TasksScreen(viewModel: FinanceViewModel) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableStateOf<Long?>(null) }
    val selectedDays = remember { mutableStateListOf<Int>() }
    var taskToDelete by remember { mutableStateOf<String?>(null) }
    
    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    if (taskToDelete != null) {
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Delete Task") },
            text = { Text(strings.deleteWarning) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTask(taskToDelete!!)
                    taskToDelete = null
                }) { Text(strings.yesDelete, color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(strings.addTask, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.title) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(strings.description) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                
                // Date & Time Picker
                OutlinedTextField(
                    value = selectedDateTime?.let { timeFormat.format(Date(it)) } ?: "Set Alarm Time",
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    label = { Text("Alarm Time") },
                    modifier = Modifier.fillMaxWidth().clickable {
                        val calendar = Calendar.getInstance()
                        TimePickerDialog(context, { _, hour, minute ->
                            calendar.set(Calendar.HOUR_OF_DAY, hour)
                            calendar.set(Calendar.MINUTE, minute)
                            calendar.set(Calendar.SECOND, 0)
                            selectedDateTime = calendar.timeInMillis
                        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                
                if (selectedDateTime != null) {
                    Spacer(Modifier.height(8.dp))
                    Text("Repeat Days", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysOfWeek.forEachIndexed { index, day ->
                            val isSelected = selectedDays.contains(index)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    )
                                    .clickable {
                                        if (isSelected) selectedDays.remove(index) else selectedDays.add(index)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.take(1),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                Row(
                   modifier = Modifier.fillMaxWidth(),
                   horizontalArrangement = Arrangement.SpaceBetween,
                   verticalAlignment = Alignment.CenterVertically
                ) {
                   if (selectedDateTime != null) {
                       TextButton(onClick = { 
                           selectedDateTime = null
                           selectedDays.clear()
                       }) {
                           Text("Clear Alarm", color = MaterialTheme.colorScheme.error)
                       }
                   } else {
                       Spacer(Modifier.weight(1f))
                   }
                   Button(
                       onClick = {
                           if (title.isNotBlank()) {
                               val repeats = if (selectedDays.isEmpty()) null else selectedDays.sorted().joinToString(",")
                               viewModel.addTask(title, description, selectedDateTime, repeats)
                               title = ""
                               description = ""
                               selectedDateTime = null
                               selectedDays.clear()
                               haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                           }
                       },
                       colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                       shape = RoundedCornerShape(12.dp)
                   ) {
                       Text(strings.add, color = Color.White)
                   }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.todaysTasks, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
            val pendingCount = tasks.count { it.status == "PENDING" }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = "$pendingCount ${strings.remaining}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        if (tasks.isEmpty()) {
            EmptyStateView(
                emoji = "✅",
                title = "ሁሉም ስራ ተጠናቋል!",
                subtitle = "አዲስ እቅድ ለመጨምር\nከላይ ያለውን ፎርም ይጠቀሙ"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(tasks) { index, task ->
                    val isCompleted = task.status == "COMPLETED"
                    
                    val cardContainerColor = if (isCompleted) MaterialTheme.colorScheme.surface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface
                    val borderColor = if (isCompleted) MaterialTheme.colorScheme.outline.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline
                    val textColor = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    val subTextColor = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.5f) else MaterialTheme.colorScheme.onSurfaceVariant
                    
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
                        val isOverdue = task.dueDate != null && task.status == "PENDING" && task.dueDate < System.currentTimeMillis()
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                if (value == SwipeToDismissBoxValue.EndToStart) {
                                    taskToDelete = task.id
                                    true
                                } else false
                            },
                            positionalThreshold = { it * 0.4f }
                        )

                        androidx.compose.runtime.LaunchedEffect(taskToDelete) {
                            if (taskToDelete == null) {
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
                                        .background(color, RoundedCornerShape(20.dp))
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
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = if (isOverdue) 2.dp else 1.dp,
                                    color = if (isOverdue) Color(0xFFEF4444) else borderColor
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = { 
                                            viewModel.toggleTaskStatus(task)
                                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Transparent,
                                        border = androidx.compose.foundation.BorderStroke(2.dp, if (isCompleted) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        if (isCompleted) {
                                            Icon(Icons.Default.Check, contentDescription = "Completed", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(2.dp))
                                        } else {
                                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                Box(modifier = Modifier.size(12.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp)))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = task.title,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textColor,
                                                textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                            )
                                        }
                                        if (task.description.isNotBlank()) {
                                            Text(
                                                text = task.description,
                                                fontSize = 10.sp,
                                                color = subTextColor,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                        if (task.dueDate != null) {
                                            val daysStr = task.repeatDays?.let { it.split(",").mapNotNull { d -> d.toIntOrNull()?.let { daysOfWeek[it].take(3) } }.joinToString(", ") }
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                                Text(
                                                    text = "⏰ " + timeFormat.format(Date(task.dueDate)) + if (daysStr != null) " ($daysStr)" else "",
                                                    fontSize = 10.sp,
                                                    color = if (isOverdue) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (isOverdue) {
                                                    Surface(
                                                        color = Color(0xFFEF4444),
                                                        shape = RoundedCornerShape(6.dp),
                                                        modifier = Modifier.padding(start = 8.dp)
                                                    ) {
                                                        Text(
                                                            text = "Overdue",
                                                            color = Color.White,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
                }
            }
        }
    }
}
