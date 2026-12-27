package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.Ai3dQuickQuizQuestion

/**
 * Interactive 3-question quick check quiz shown automatically right after a 3D video finishes
 * (or toggled manually) to reinforce the exact chapter concepts learned.
 */
@Composable
fun Ai3dQuickQuizCard(
    chapterTitle: String,
    questions: List<Ai3dQuickQuizQuestion>,
    onReplayVideo: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    titleLabel: String = "ઝડપી 3-પ્રશ્ન ક્વિઝ",
    onQuizCompleted: ((score: Int, total: Int) -> Unit)? = null
) {
    if (questions.isEmpty()) return

    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var selectedOption by remember(questions, currentIndex) { mutableStateOf<Int?>(null) }
    var score by remember(questions) { mutableIntStateOf(0) }
    var finished by remember(questions) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = BorderStroke(1.5.dp, Color(0xFF6366F1)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai3d_quick_quiz_card")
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
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.Default.Quiz,
                        contentDescription = null,
                        tint = Color(0xFF4F46E5),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = titleLabel,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Color(0xFF1E1B4B)
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("ai3d_quiz_close_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "ક્વિઝ બંધ કરો", tint = Color(0xFF475569))
                }
            }

            if (finished) {
                val passThreshold = ((questions.size * 0.6f).toInt()).coerceAtLeast(1)
                val passMsg = when (score) {
                    questions.size -> "વાહ! સંપૂર્ણ ${score}/${questions.size} સાચા જવાબ! 🌟"
                    0 -> "વાંધો નહીં! વિડિયો ફરી જોઈને પ્રયાસ કરો 💪"
                    else -> "શાબાશ! ${score}/${questions.size} સાચા જવાબ! 👏"
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (score >= passThreshold) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, if (score >= passThreshold) Color(0xFF4ADE80) else Color(0xFFFBBF24)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (score >= passThreshold) "🏆" else "📖",
                            fontSize = 28.sp
                        )
                        Text(
                            text = passMsg,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = chapterTitle,
                            fontSize = 12.sp,
                            color = Color(0xFF334155)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            currentIndex = 0
                            selectedOption = null
                            score = 0
                            finished = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ai3d_quiz_retry_btn")
                    ) {
                        Text("ફરી ક્વિઝ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onReplayVideo()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ai3d_quiz_replay_video_btn")
                    ) {
                        Text("વિડિયો ફરી જુઓ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            } else {
                val q = questions[currentIndex]
                Text(
                    text = "પ્રશ્ન ${currentIndex + 1} / ${questions.size}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4F46E5)
                )
                Text(
                    text = q.questionGujarati,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    lineHeight = 19.sp
                )

                q.options.forEachIndexed { idx, optText ->
                    val answered = selectedOption != null
                    val isSelected = selectedOption == idx
                    val isCorrect = idx == q.correctIndex

                    val bg = when {
                        !answered -> Color.White
                        isCorrect -> Color(0xFFDCFCE7)
                        isSelected -> Color(0xFFFEE2E2)
                        else -> Color(0xFFF1F5F9)
                    }
                    val borderColor = when {
                        !answered -> Color(0xFFCBD5E1)
                        isCorrect -> Color(0xFF16A34A)
                        isSelected -> Color(0xFFDC2626)
                        else -> Color(0xFFE2E8F0)
                    }

                    Surface(
                        onClick = {
                            if (selectedOption == null) {
                                selectedOption = idx
                                if (idx == q.correctIndex) score++
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        border = BorderStroke(if (isSelected || (answered && isCorrect)) 1.8.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("ai3d_quiz_opt_${currentIndex}_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" } + ".",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = Color(0xFF334155)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = optText,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A),
                                lineHeight = 17.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (answered && isCorrect) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "સાચો", tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                            } else if (answered && isSelected) {
                                Icon(Icons.Default.Cancel, contentDescription = "ખોટો", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                if (selectedOption != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFEEF2FF),
                        border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "💡 ${q.explanationGujarati}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E1B4B),
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Button(
                        onClick = {
                            if (currentIndex + 1 < questions.size) {
                                currentIndex++
                                selectedOption = null
                            } else {
                                finished = true
                                onQuizCompleted?.invoke(score, questions.size)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("ai3d_quiz_next_btn")
                    ) {
                        Text(
                            text = if (currentIndex + 1 < questions.size) "આગળનો પ્રશ્ન →" else "પરિણામ જુઓ 🏆",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
