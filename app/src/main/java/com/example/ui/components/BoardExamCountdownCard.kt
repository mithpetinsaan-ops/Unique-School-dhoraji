package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.reminder.StudyReminderManager
import com.example.ui.theme.DisplayPreferences

/**
 * Compact Home card displaying days remaining until the editable GSEB Board Exam date,
 * paired with a real daily study reminder toggle powered by StudyReminderManager.
 */
@Composable
fun BoardExamCountdownCard(
    targetDateIso: String,
    onUpdateTargetDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showDateDialog by remember { mutableStateOf(false) }
    var dateInput by remember(targetDateIso) { mutableStateOf(targetDateIso) }
    var remindersEnabled by remember { mutableStateOf(StudyReminderManager.isRemindersEnabled(context)) }

    val daysLeft = remember(targetDateIso) { DisplayPreferences.daysUntilBoardExam(targetDateIso) }
    val displayDate = remember(targetDateIso) { DisplayPreferences.formatDisplayDateGujarati(targetDateIso) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            StudyReminderManager.setRemindersEnabled(context, true)
            remindersEnabled = true
            Toast.makeText(context, "દૈનિક અભ્યાસ રીમાઇન્ડર ચાલુ થયું! ⏰", Toast.LENGTH_SHORT).show()
        } else {
            StudyReminderManager.setRemindersEnabled(context, false)
            remindersEnabled = false
            Toast.makeText(context, "નોટિફિકેશન પરવાનગી આપવામાં આવી નથી.", Toast.LENGTH_SHORT).show()
        }
    }

    val startBg = com.example.ui.theme.adaptiveTint(Color(0xFFFEF3C7), Color(0xFF2B2110))
    val endBg = com.example.ui.theme.adaptiveTint(Color(0xFFFFEDD5), Color(0xFF331D0F))
    val labelFg = com.example.ui.theme.adaptiveTint(Color(0xFF92400E), Color(0xFFFCD34D))
    val titleFg = com.example.ui.theme.adaptiveTint(Color(0xFF451A03), Color(0xFFFEF3C7))
    val subFg = com.example.ui.theme.adaptiveTint(Color(0xFF78350F), Color(0xFFFDE68A))
    val editTint = com.example.ui.theme.adaptiveTint(Color(0xFFB45309), Color(0xFFFBBF24))
    val reminderOnTint = com.example.ui.theme.adaptiveTint(Color(0xFF047857), Color(0xFF34D399))

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_board_countdown_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(startBg, endBg)))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🎯 બોર્ડ પરીક્ષા કાઉન્ટડાઉન",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = labelFg
                )
                Text(
                    text = if (daysLeft > 0) "બાકી $daysLeft દિવસ" else "પરીક્ષાનો સમય આવી ગયો!",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = titleFg
                )
                Text(
                    text = "લક્ષ્ય તારીખ: $displayDate",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = subFg
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        dateInput = targetDateIso
                        showDateDialog = true
                    },
                    modifier = Modifier.testTag("board_countdown_edit_date_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.EditCalendar,
                        contentDescription = "પરીક્ષા તારીખ બદલો",
                        tint = editTint
                    )
                }
                IconButton(
                    onClick = {
                        if (remindersEnabled) {
                            StudyReminderManager.setRemindersEnabled(context, false)
                            remindersEnabled = false
                            Toast.makeText(context, "રીમાઇન્ડર બંધ કર્યું", Toast.LENGTH_SHORT).show()
                        } else {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                StudyReminderManager.setRemindersEnabled(context, true)
                                remindersEnabled = true
                                Toast.makeText(context, "દૈનિક અભ્યાસ રીમાઇન્ડર ચાલુ થયું! ⏰", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.testTag("board_countdown_reminder_btn")
                ) {
                    Icon(
                        imageVector = if (remindersEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                        contentDescription = "દૈનિક રીમાઇન્ડર ચાલુ/બંધ",
                        tint = if (remindersEnabled) reminderOnTint else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showDateDialog) {
        AlertDialog(
            onDismissRequest = { showDateDialog = false },
            title = { Text("બોર્ડ પરીક્ષાની તારીખ સેટ કરો", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = dateInput,
                    onValueChange = { dateInput = it },
                    label = { Text("YYYY-MM-DD (દા.ત. 2027-03-11)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("board_countdown_date_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleaned = dateInput.trim()
                        if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(cleaned)) {
                            onUpdateTargetDate(cleaned)
                            showDateDialog = false
                        } else {
                            Toast.makeText(context, "કૃપા કરીને YYYY-MM-DD ફોર્મેટમાં તારીખ લખો.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("board_countdown_save_date_btn")
                ) {
                    Text("સેવ કરો", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateDialog = false }) { Text("રદ કરો") }
            }
        )
    }
}
