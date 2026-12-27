package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.ScheduleItem
import com.example.data.model.StudyRepository
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.*
import android.os.Build
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.ai3d.Ai3dCoursePreferences
import com.example.reminder.StudyReminderManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    selectedDay: String,
    onSelectDay: (String) -> Unit,
    scheduleItems: List<ScheduleItem>,
    onAddSchedule: (String, String, String, String) -> Unit,
    onDeleteSchedule: (Int) -> Unit,
    onToggleCompletion: (Int, Boolean) -> Unit,
    onBack: () -> Unit,
    activeStandard: String = "ધોરણ ૧૦"
) {
    var showAddDialog by remember { mutableStateOf(false) }

    val daysOfWeek = listOf("સોમવાર", "મંગળવાર", "બુધવાર", "ગુરૂવાર", "શુક્રવાર", "શનિવાર", "રવિવાર")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "દૈનિક સમયપત્રક",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "તમારું આયોજનબદ્ધ શિક્ષણ સારથી",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "પાછળ જાઓ"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(ActionButtonGradient)
                    .bouncyClickable(pressedScale = 0.88f) { showAddDialog = true }
                    .testTag("add_schedule_fab"),
                contentAlignment = Alignment.Center
            ) {
                AnimatedAppIcon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "આયોજન ઉમેરો",
                    tint = Color.White,
                    animStyle = IconAnimStyle.PULSE,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // --- Day horizontal selector ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(vertical = 12.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(16.dp))
                daysOfWeek.forEach { day ->
                    val isSelected = selectedDay == day
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onSelectDay(day) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

            // --- Daily Study Reminder Settings Card ---
            val context = LocalContext.current
            var remindersEnabled by remember { mutableStateOf(StudyReminderManager.isRemindersEnabled(context)) }
            val reminderTimePair = remember { mutableStateOf(StudyReminderManager.getReminderTime(context)) }
            
            val formattedTime = remember(reminderTimePair.value) {
                val hr = reminderTimePair.value.first
                val min = reminderTimePair.value.second
                val amPm = if (hr >= 12) "PM" else "AM"
                val displayHour = when {
                    hr == 0 -> 12
                    hr > 12 -> hr - 12
                    else -> hr
                }
                String.format("%02d:%02d %s", displayHour, min, amPm)
            }

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { isGranted ->
                    if (isGranted) {
                        StudyReminderManager.setRemindersEnabled(context, true)
                        remindersEnabled = true
                    } else {
                        StudyReminderManager.setRemindersEnabled(context, false)
                        remindersEnabled = false
                    }
                }
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedAppIcon(
                                imageVector = if (remindersEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                animStyle = IconAnimStyle.WIGGLE,
                                active = remindersEnabled
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "દૈનિક અભ્યાસ રીમાઇન્ડર",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (remindersEnabled) "રોજ સવારે $formattedTime વાગ્યે લક્ષ્યો જણાવશે ⏰" else "અભ્યાસ રીમાઇન્ડર બંધ છે",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (remindersEnabled) {
                            IconButton(
                                onClick = {
                                    val currentHour = reminderTimePair.value.first
                                    val currentMinute = reminderTimePair.value.second
                                    android.app.TimePickerDialog(
                                        context,
                                        { _, hourOfDay, minute ->
                                            StudyReminderManager.setReminderTime(context, hourOfDay, minute)
                                            reminderTimePair.value = Pair(hourOfDay, minute)
                                        },
                                        currentHour,
                                        currentMinute,
                                        false
                                    ).show()
                                },
                                modifier = Modifier.testTag("change_reminder_time_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = "સમય બદલો",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        
                        Switch(
                            checked = remindersEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val permissionStatus = ContextCompat.checkSelfPermission(
                                            context,
                                            android.Manifest.permission.POST_NOTIFICATIONS
                                        )
                                        if (permissionStatus == PackageManager.PERMISSION_GRANTED) {
                                            StudyReminderManager.setRemindersEnabled(context, true)
                                            remindersEnabled = true
                                        } else {
                                            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    } else {
                                        StudyReminderManager.setRemindersEnabled(context, true)
                                        remindersEnabled = true
                                    }
                                } else {
                                    StudyReminderManager.setRemindersEnabled(context, false)
                                    remindersEnabled = false
                                }
                            },
                            modifier = Modifier.testTag("reminder_toggle_switch")
                        )
                    }
                }
            }

            // Smart Auto-Schedule Weak Chapters Action
            val subjectsForStd = remember(activeStandard) { StudyRepository.getSubjectsForStandard(activeStandard) }
            OutlinedButton(
                onClick = {
                    val mcqScores = Ai3dCoursePreferences.loadChapterMcqBestScores(context)
                    val weakPairs = subjectsForStd.flatMap { sub ->
                        sub.chapters.map { ch -> Triple(sub.name, ch.title, mcqScores[ch.id] ?: 0) }
                    }.sortedBy { it.third }.take(2)
                    val slots = listOf("સાંજે 05:00 - 06:00", "રાત્રે 08:00 - 09:00")
                    weakPairs.forEachIndexed { idx, (subName, chTitle, score) ->
                        val note = if (score > 0) "નબળો મુદ્દો ($score%): $chTitle" else "રિવિઝન: $chTitle"
                        onAddSchedule(subName, slots.getOrElse(idx) { "સાંજે 06:00 - 07:00" }, note, selectedDay)
                    }
                    Toast.makeText(context, "$selectedDay માટે ${weakPairs.size} નબળા પ્રકરણ ઉમેરાયા 🎯", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .heightIn(min = 48.dp)
                    .testTag("schedule_auto_weak_chapters_btn")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("🎯 નબળા પ્રકરણો આપમેળે ટાઇમટેબલમાં ઉમેરો", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // --- Timetable slots list ---
            if (scheduleItems.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(scheduleItems, key = { it.id }) { item ->
                        ScheduleCard(
                            item = item,
                            onToggleCompletion = { onToggleCompletion(item.id, !item.isCompleted) },
                            onDelete = { onDeleteSchedule(item.id) }
                        )
                    }
                }
            } else {
                // Empty state
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            animStyle = IconAnimStyle.FLOAT,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "આ દિવસે કોઈ અભ્યાસ આયોજન નથી!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "નીચે આપેલા '+' બટન પર ક્લિક કરીને તમારો વિષય, સમય અને અભ્યાસનું આયોજન ઉમેરો.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    // --- Add Schedule Dialog ---
    if (showAddDialog) {
        var subjectInput by remember { mutableStateOf("") }
        var slotInput by remember { mutableStateOf("") }
        var taskInput by remember { mutableStateOf("") }
        var dayInput by remember { mutableStateOf(selectedDay) }
        var isDropdownExpanded by remember { mutableStateOf(false) }

        val subjectsList = StudyRepository.allSubjects.map { it.name }.distinct()

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = "અભ્યાસ આયોજન ઉમેરો",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Subject selection
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = subjectInput,
                            onValueChange = { subjectInput = it },
                            label = { Text("વિષય પસંદ કરો અથવા લખો") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dialog_subject_input"),
                            trailingIcon = {
                                IconButton(onClick = { isDropdownExpanded = !isDropdownExpanded }) {
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = isDropdownExpanded,
                            onDismissRequest = { isDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            subjectsList.forEach { sub ->
                                DropdownMenuItem(
                                    text = { Text(sub) },
                                    onClick = {
                                        subjectInput = sub
                                        isDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Time Slot
                    OutlinedTextField(
                        value = slotInput,
                        onValueChange = { slotInput = it },
                        label = { Text("સમયગાળો (દા.ત., 08:00 AM - 09:30 AM)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_time_input")
                    )

                    // Task description
                    OutlinedTextField(
                        value = taskInput,
                        onValueChange = { taskInput = it },
                        label = { Text("અભ્યાસ મુદ્દો (દા.ત., પ્રકરણ ૧ દાખલા ગણવા)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_task_input"),
                        minLines = 2
                    )

                    // Day of Week selection
                    Box {
                        var dayDropdownExpanded by remember { mutableStateOf(false) }
                        OutlinedTextField(
                            value = dayInput,
                            onValueChange = { },
                            readOnly = true,
                            label = { Text("દિવસ") },
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                IconButton(onClick = { dayDropdownExpanded = !dayDropdownExpanded }) {
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = dayDropdownExpanded,
                            onDismissRequest = { dayDropdownExpanded = false }
                        ) {
                            daysOfWeek.forEach { d ->
                                DropdownMenuItem(
                                    text = { Text(d) },
                                    onClick = {
                                        dayInput = d
                                        dayDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ActionButtonGradient)
                        .clickable {
                            if (subjectInput.isNotBlank() && slotInput.isNotBlank() && taskInput.isNotBlank()) {
                                onAddSchedule(subjectInput, slotInput, taskInput, dayInput)
                                showAddDialog = false
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("dialog_save_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("સાચવો (Save)", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF64748B))
                ) {
                    Text("રદ કરો (Cancel)", fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
fun ScheduleCard(
    item: ScheduleItem,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit
) {
    val animatedContainerColor by animateColorAsState(
        targetValue = if (item.isCompleted)
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.40f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(260),
        label = "schedule_card_bg"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .bouncyClickable(pressedScale = 0.97f) { onToggleCompletion() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = animatedContainerColor
        ),
        border = BorderStroke(1.dp, if (item.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isCompleted,
                onCheckedChange = { onToggleCompletion() },
                modifier = Modifier.testTag("schedule_checkbox_${item.id}")
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.subject,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (item.isCompleted)
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.primary,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.timeSlot,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.taskDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.isCompleted)
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_schedule_button_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "ડીલીટ કરો",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                )
            }
        }
    }
}
