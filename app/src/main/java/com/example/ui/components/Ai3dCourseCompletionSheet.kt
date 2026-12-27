package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ai3d.Ai3dBookmark
import com.example.ai3d.Ai3dConceptKnowledge
import com.example.ai3d.FullChapterCourseBuilder
import com.example.ai3d.FullChapterCoursePlan
import com.example.data.model.Scene3DConcept
import com.example.ui.theme.adaptiveTint
import com.example.util.StudyMaterialPdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Celebratory Full-Chapter Course Completion Badge & Revision Summary Sheet.
 * Unlocks automatically when 100% of episodes finish (and remains accessible for revision).
 * Includes one-tap Printable PDF Summary Notes Sheet export.
 */
@Composable
fun Ai3dCourseCompletionSheet(
    course: FullChapterCoursePlan,
    completedCount: Int,
    bookmarks: List<Ai3dBookmark>,
    onStartFullMcqTest: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberSarthiHaptics()
    var isExportingPdf by remember { mutableStateOf(false) }
    val isFullyMastered = course.episodes.isNotEmpty() && completedCount >= course.episodes.size

    val summaryPoints = remember(course.courseKey) {
        val rawChecklist = course.episodes
            .flatMap { ep -> ep.lessonPlan.scenes.flatMap { it.checklistItems } }
            .map { it.trim() }
            .filter { it.length >= 5 }
            .distinct()
        val bullets = course.episodes
            .flatMap { ep -> ep.lessonPlan.scenes.map { it.boardBullet.trim() } }
            .filter { it.length >= 8 }
            .distinct()
        (rawChecklist + bullets).distinct().take(10)
    }

    val formulaList = remember(course.courseKey) {
        course.episodes
            .mapNotNull { ep ->
                Scene3DConcept.entries.firstOrNull { it.name == ep.lessonPlan.primaryConcept }
            }
            .distinct()
            .map { concept -> Ai3dConceptKnowledge.getDiagramFormulaRibbon(concept).first }
            .distinct()
            .take(5)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("ai3d_completion_sheet")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Trophy Badge Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF312E81), Color(0xFF4F46E5), Color(0xFF0F766E))
                            )
                        )
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFACC15)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFullyMastered) Icons.Default.EmojiEvents else Icons.Default.MilitaryTech,
                                contentDescription = null,
                                tint = Color(0xFF78350F),
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Text(
                            text = if (isFullyMastered) "🏆 પ્રકરણ માસ્ટરી બેજ અનલોક!" else "📘 પ્રકરણ સારાંશ શીટ",
                            color = Color(0xFFFDE047),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = course.chapterTitle,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${course.standard} • ${course.subjectName}",
                            color = Color(0xFFE0E7FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBadge(
                        value = "$completedCount/${course.episodes.size}",
                        label = "ભાગ પૂર્ણ",
                        bg = adaptiveTint(Color(0xFFEEF2FF), Color(0xFF1E1B4B)),
                        fg = adaptiveTint(Color(0xFF3730A3), Color(0xFFA5B4FC)),
                        modifier = Modifier.weight(1f)
                    )
                    StatBadge(
                        value = FullChapterCourseBuilder.formatDurationGujarati(course.totalDurationSeconds),
                        label = "કુલ લેક્ચર",
                        bg = adaptiveTint(Color(0xFFECFDF5), Color(0xFF064E3B)),
                        fg = adaptiveTint(Color(0xFF047857), Color(0xFF6EE7B7)),
                        modifier = Modifier.weight(1f)
                    )
                    StatBadge(
                        value = "${bookmarks.size}",
                        label = "બુકમાર્ક",
                        bg = adaptiveTint(Color(0xFFFFFBEB), Color(0xFF451A03)),
                        fg = adaptiveTint(Color(0xFFB45309), Color(0xFFFCD34D)),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Key Formulas Section
                if (formulaList.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = adaptiveTint(Color(0xFFEEF2FF), Color(0xFF1E1B4B)),
                        border = BorderStroke(1.dp, adaptiveTint(Color(0xFFC7D2FE), Color(0xFF4338CA))),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "🧮 મુખ્ય સૂત્રો અને નિયમો",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = adaptiveTint(Color(0xFF1E1B4B), Color(0xFFE0E7FF))
                            )
                            formulaList.forEach { f ->
                                Text(
                                    text = "• $f",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = adaptiveTint(Color(0xFF312E81), Color(0xFFC7D2FE)),
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                // Summary Takeaways
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "📌 આખા પ્રકરણનો અંતિમ સારાંશ",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        summaryPoints.forEachIndexed { idx, pt ->
                            Text(
                                text = "${idx + 1}. $pt",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }

                // Primary Action: Full MCQ Test
                Button(
                    onClick = {
                        haptics.confirmPulse()
                        onDismiss()
                        onStartFullMcqTest()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("ai3d_summary_start_mcq_btn")
                ) {
                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("સંપૂર્ણ પ્રકરણ MCQ ટેસ્ટ આપો", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                }

                // Printable PDF Summary Notes Sheet button
                FilledTonalButton(
                    onClick = {
                        if (isExportingPdf) return@FilledTonalButton
                        haptics.tapLight()
                        isExportingPdf = true
                        scope.launch {
                            val pdfFile = withContext(Dispatchers.IO) {
                                StudyMaterialPdfGenerator.generateCourseSummaryPdf(
                                    context = context,
                                    courseTitle = course.chapterTitle,
                                    standard = course.standard,
                                    subjectName = course.subjectName,
                                    completedCount = completedCount,
                                    totalEpisodes = course.episodes.size,
                                    formulas = formulaList,
                                    summaryPoints = summaryPoints,
                                    bookmarkNotes = bookmarks.map { it.noteText }
                                )
                            }
                            isExportingPdf = false
                            if (pdfFile != null) {
                                StudyMaterialPdfGenerator.sharePdf(context, pdfFile, "${course.chapterTitle} — સારાંશ શીટ")
                            } else {
                                Toast.makeText(context, "PDF સારાંશ શીટ બનાવવામાં ભૂલ આવી.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ai3d_summary_print_pdf_btn")
                ) {
                    if (isExportingPdf) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("પ્રિન્ટેબલ PDF બની રહી છે...", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    } else {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("પ્રિન્ટેબલ PDF સારાંશ નોંધ શીટ", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.tapLight()
                            val shareText = buildString {
                                appendLine("🏆 ${course.chapterTitle} — સારાંશ શીટ")
                                appendLine("${course.standard} • ${course.subjectName}")
                                appendLine("પૂર્ણ ભાગ: $completedCount/${course.episodes.size}")
                                appendLine()
                                if (formulaList.isNotEmpty()) {
                                    appendLine("મુખ્ય સૂત્રો:")
                                    formulaList.forEach { appendLine("• $it") }
                                    appendLine()
                                }
                                appendLine("યાદ રાખવાના મુદ્દા:")
                                summaryPoints.forEachIndexed { idx, pt -> appendLine("${idx + 1}. $pt") }
                                if (bookmarks.isNotEmpty()) {
                                    appendLine()
                                    appendLine("મારા બુકમાર્ક્સ:")
                                    bookmarks.forEach { appendLine("• ${it.noteText}") }
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "${course.chapterTitle} Summary Sheet")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "સારાંશ શીટ શેર કરો"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ai3d_summary_share_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("શેર કરો", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    FilledTonalButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ai3d_summary_close_btn")
                    ) {
                        Text("બંધ કરો", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    value: String,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
                color = fg,
                maxLines = 1
            )
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
