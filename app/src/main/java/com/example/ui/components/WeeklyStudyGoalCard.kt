package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.adaptiveTint

/**
 * Real-data Weekly Study Goal Tracker Card for the Home screen.
 * Tracks quiz count, completed timetable tasks, and current streak against editable weekly targets.
 */
@Composable
fun WeeklyStudyGoalCard(
    quizzesCompleted: Int,
    weeklyQuizGoal: Int,
    tasksCompleted: Int,
    weeklyTaskGoal: Int,
    streakDays: Int,
    onUpdateGoals: (quizGoal: Int, taskGoal: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberSarthiHaptics()
    var showEditDialog by remember { mutableStateOf(false) }

    val quizProgress = (quizzesCompleted.toFloat() / weeklyQuizGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val taskProgress = (tasksCompleted.toFloat() / weeklyTaskGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val overallPct = (((quizProgress + taskProgress) / 2f) * 100f).toInt().coerceIn(0, 100)

    val cardBg = adaptiveTint(Color(0xFFF0FDF4), Color(0xFF0F2922))
    val cardBorder = adaptiveTint(Color(0xFF86EFAC), Color(0xFF14532D))
    val accent = adaptiveTint(Color(0xFF047857), Color(0xFF34D399))

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_weekly_goal_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "સાપ્તાહિક અભ્યાસ લક્ષ્ય (Weekly Goal)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "સળંગ $streakDays દિવસ સ્ટ્રીક • કુલ $overallPct% પૂર્ણ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = {
                        haptics.tapLight()
                        showEditDialog = true
                    },
                    modifier = Modifier.testTag("weekly_goal_edit_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "લક્ષ્ય બદલો",
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                GoalProgressRow(
                    label = "MCQ ક્વિઝ",
                    valueText = "$quizzesCompleted / $weeklyQuizGoal",
                    progress = quizProgress,
                    barColor = accent
                )
                GoalProgressRow(
                    label = "ટાઇમટેબલ કાર્યો",
                    valueText = "$tasksCompleted / $weeklyTaskGoal",
                    progress = taskProgress,
                    barColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    if (showEditDialog) {
        var tempQuizGoal by remember { mutableIntStateOf(weeklyQuizGoal) }
        var tempTaskGoal by remember { mutableIntStateOf(weeklyTaskGoal) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("સાપ્તાહિક લક્ષ્ય સેટ કરો", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    GoalStepperRow(
                        title = "અઠવાડિયાની ક્વિઝ",
                        value = tempQuizGoal,
                        onDecrement = { if (tempQuizGoal > 1) tempQuizGoal-- },
                        onIncrement = { if (tempQuizGoal < 30) tempQuizGoal++ },
                        minusTag = "weekly_goal_quiz_minus",
                        plusTag = "weekly_goal_quiz_plus"
                    )
                    GoalStepperRow(
                        title = "ટાઇમટેબલ કાર્યો",
                        value = tempTaskGoal,
                        onDecrement = { if (tempTaskGoal > 1) tempTaskGoal-- },
                        onIncrement = { if (tempTaskGoal < 50) tempTaskGoal++ },
                        minusTag = "weekly_goal_task_minus",
                        plusTag = "weekly_goal_task_plus"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        haptics.confirmPulse()
                        onUpdateGoals(tempQuizGoal, tempTaskGoal)
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("weekly_goal_save_btn")
                ) {
                    Text("સાચવો")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("રદ કરો")
                }
            }
        )
    }
}

@Composable
private fun GoalProgressRow(
    label: String,
    valueText: String,
    progress: Float,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueText,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = barColor
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(6.dp))
        )
    }
}

@Composable
private fun GoalStepperRow(
    title: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    minusTag: String,
    plusTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
                onClick = onDecrement,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag(minusTag)
            ) {
                Text("−", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
            Text("$value", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            FilledTonalButton(
                onClick = onIncrement,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag(plusTag)
            ) {
                Text("+", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
        }
    }
}
