package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DifficultyLevel
import com.example.data.model.GeneratedExamPaper
import com.example.data.model.PaperGeneratorRepository
import com.example.data.model.QuestionType
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.pressBounceScale
import com.example.ui.util.PaperPrintHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamPaperViewScreen(
    initialPaper: GeneratedExamPaper,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var currentPaper by remember { mutableStateOf(initialPaper) }
    var showSolutions by remember { mutableStateOf(false) }

    val initialTimerSec = remember(currentPaper.totalMarks) {
        (currentPaper.totalMarks * 2 * 60).coerceIn(10 * 60, 180 * 60)
    }
    var timerRunning by remember { mutableStateOf(false) }
    var timerRemainingSec by remember(initialTimerSec) { mutableIntStateOf(initialTimerSec) }
    LaunchedEffect(timerRunning, timerRemainingSec) {
        if (timerRunning && timerRemainingSec > 0) {
            kotlinx.coroutines.delay(1000L)
            timerRemainingSec -= 1
            if (timerRemainingSec == 0) {
                timerRunning = false
                Toast.makeText(context, "⏰ પરીક્ષાનો સમય પૂર્ણ થયો!", Toast.LENGTH_LONG).show()
            }
        }
    }
    val formattedExamTimer = remember(timerRemainingSec) {
        val h = timerRemainingSec / 3600
        val m = (timerRemainingSec % 3600) / 60
        val s = timerRemainingSec % 60
        if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
    }

    val verifiedTotalMarks = remember(currentPaper) {
        currentPaper.sections.sumOf { it.totalSectionMarks }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = currentPaper.schoolName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E1B4B),
                            maxLines = 1
                        )
                        Text(
                            text = "${currentPaper.subject} • ${currentPaper.standard} • $verifiedTotalMarks ગુણ",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4F46E5),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("paper_view_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "પાછા જાઓ",
                            tint = Color(0xFF1E1B4B)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            showSolutions = !showSolutions
                            val msg = if (showSolutions) "ઉત્તરો / Answer Key મોડ ચાલુ ✅" else "વિદ્યાર્થી પ્રશ્નપત્ર મોડ 📄"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("toggle_solution_mode_btn")
                    ) {
                        AnimatedAppIcon(
                            imageVector = if (showSolutions) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "જવાબો જુઓ/છુપાવો",
                            tint = if (showSolutions) Color(0xFF15803D) else Color(0xFF64748B),
                            animStyle = if (showSolutions) IconAnimStyle.PULSE else IconAnimStyle.NONE
                        )
                    }

                    IconButton(
                        onClick = {
                            currentPaper = PaperGeneratorRepository.generatePaper(
                                schoolName = currentPaper.schoolName,
                                cityTown = currentPaper.cityTown,
                                examTitle = currentPaper.examTitle,
                                standard = currentPaper.standard,
                                subjectName = currentPaper.subject,
                                chapters = currentPaper.chapters,
                                examDate = currentPaper.examDate,
                                timeDuration = currentPaper.timeDuration,
                                totalMarks = currentPaper.totalMarks,
                                difficulty = currentPaper.difficulty,
                                selectedChapterIds = currentPaper.selectedChapterIds,
                                includeMcq = currentPaper.sections.any { it.questionType == QuestionType.MCQ },
                                includeFillBlank = currentPaper.sections.any { it.questionType == QuestionType.FILL_BLANK },
                                includeShortAnswer = currentPaper.sections.any { it.questionType == QuestionType.SHORT_ANSWER },
                                includeLongAnswer = currentPaper.sections.any { it.questionType == QuestionType.LONG_CALCULATION },
                                customInstructions = currentPaper.instructions
                            )
                            Toast.makeText(
                                context,
                                "નવો પ્રશ્ન સેટ તૈયાર થયો! (${currentPaper.difficulty.gujaratiLabel} Set 🔄)",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.testTag("regenerate_paper_btn")
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = "નવા પ્રશ્નો લો",
                            tint = Color(0xFF4F46E5),
                            animStyle = IconAnimStyle.WIGGLE
                        )
                    }

                    IconButton(
                        onClick = {
                            PaperPrintHelper.sharePaper(context, currentPaper, showSolutions)
                        },
                        modifier = Modifier.testTag("share_paper_btn")
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "શેર કરો",
                            tint = Color(0xFF0284C7),
                            animStyle = IconAnimStyle.PULSE
                        )
                    }

                    IconButton(
                        onClick = {
                            PaperPrintHelper.printPaper(context, currentPaper, showSolutions)
                        },
                        modifier = Modifier.testTag("print_paper_btn")
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.Print,
                            contentDescription = "PDF / પ્રિન્ટ કરો",
                            tint = Color(0xFFD97706),
                            animStyle = IconAnimStyle.BOUNCE_POP
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    // Live GSEB Exam Timer Bar
                    Surface(
                        color = if (timerRunning) Color(0xFFEEF2FF) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_timer_bar")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = "પરીક્ષા ટાઈમર",
                                    tint = if (timerRemainingSec <= 300) Color(0xFFDC2626) else Color(0xFF4338CA),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "પરીક્ષા ટાઈમર: $formattedExamTimer",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (timerRemainingSec <= 300) Color(0xFFDC2626) else Color(0xFF1E1B4B)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = { timerRunning = !timerRunning },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("exam_timer_toggle_btn")
                                ) {
                                    Text(if (timerRunning) "રોકો" else "શરૂ કરો", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                TextButton(
                                    onClick = {
                                        timerRunning = false
                                        timerRemainingSec = initialTimerSec
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("exam_timer_reset_btn")
                                ) {
                                    Text("રીસેટ", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                    val shareInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = {
                            PaperPrintHelper.sharePaper(context, currentPaper, showSolutions)
                        },
                        interactionSource = shareInteraction,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .pressBounceScale(shareInteraction)
                            .testTag("bottom_share_paper_btn")
                    ) {
                        AnimatedAppIcon(Icons.Default.Share, contentDescription = null, animStyle = IconAnimStyle.PULSE, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("વોટ્સએપ શેર 💬", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    val printInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            PaperPrintHelper.printPaper(context, currentPaper, showSolutions)
                        },
                        interactionSource = printInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .pressBounceScale(printInteraction)
                            .testTag("bottom_print_pdf_btn")
                    ) {
                        AnimatedAppIcon(Icons.Default.Print, contentDescription = null, tint = Color.White, animStyle = IconAnimStyle.BOUNCE_POP, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("A4 PDF / પ્રિન્ટ 🖨️", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    }
                }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE2E8F0))
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentPadding = PaddingValues(bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Mode & Verification Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (showSolutions) Color(0xFFDCFCE7) else Color(0xFFEEF2FF),
                        border = BorderStroke(1.dp, if (showSolutions) Color(0xFF86EFAC) else Color(0xFFC7D2FE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (showSolutions) Icons.Default.CheckCircle else Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = if (showSolutions) Color(0xFF15803D) else Color(0xFF4338CA),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (showSolutions) "શિક્ષક ઉત્તરવહી મોડ (Answer Key)" else "વિદ્યાર્થી પ્રશ્નપત્ર ($verifiedTotalMarks/${currentPaper.totalMarks} ગુણ ચકાસાયેલ ✅)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (showSolutions) Color(0xFF15803D) else Color(0xFF312E81)
                                )
                            }

                            TextButton(
                                onClick = { showSolutions = !showSolutions },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = if (showSolutions) "જવાબ છુપાવો" else "જવાબ જુઓ 🔑",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (showSolutions) Color(0xFF166534) else Color(0xFF4F46E5)
                                )
                            }
                        }
                    }
                }

                // --- Authentic A4 Paper Sheet ---
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rendered_paper_card"),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "${currentPaper.schoolName} ${if (currentPaper.cityTown.isNotBlank()) "– ${currentPaper.cityTown}" else ""}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = currentPaper.examTitle,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF475569),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Metadata Grid
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(6.dp))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Subject: ${currentPaper.subject}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF1E293B),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "Standard: ${currentPaper.standard.replace("ધોરણ ", "")}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF1E293B)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Chapter: ${currentPaper.chapters}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF334155),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "તારીખ: ${currentPaper.examDate}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF334155)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "સમય: ${currentPaper.timeDuration}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF334155)
                                    )
                                    Text(
                                        text = "કુલ ગુણ: ${currentPaper.totalMarks}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "કઠિનતા સ્તર: ${currentPaper.difficulty.badge}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (currentPaper.difficulty) {
                                            DifficultyLevel.EASY -> Color(0xFF15803D)
                                            DifficultyLevel.NORMAL -> Color(0xFFB45309)
                                            DifficultyLevel.HARD -> Color(0xFFB91C1C)
                                        }
                                    )
                                    Text(
                                        text = "📘 GSEB પાઠ્યપુસ્તક (${currentPaper.standard})",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            // General Instructions Box
                            if (currentPaper.instructions.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFFFFBEB), RoundedCornerShape(6.dp))
                                        .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(6.dp))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "📌 સામાન્ય સૂચનાઓ (Instructions):",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color(0xFF92400E)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    currentPaper.instructions.forEachIndexed { idx, instr ->
                                        Text(
                                            text = "${idx + 1}. $instr",
                                            fontSize = 11.5.sp,
                                            color = Color(0xFF78350F),
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(thickness = 1.5.dp, color = Color(0xFF0F172A))
                            Spacer(modifier = Modifier.height(12.dp))

                            var globalQCounter = 1

                            currentPaper.sections.forEach { section ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${section.sectionLetter} - ${section.title}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "[${section.questions.size}×${section.marksPerQuestion} = ${section.totalSectionMarks.toString().padStart(2, '0')}]",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF0F172A)
                                    )
                                }

                                section.questions.forEach { question ->
                                    val qNum = globalQCounter.toString().padStart(2, '0')

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = "$qNum. ",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                color = Color(0xFF0F172A)
                                            )
                                            Text(
                                                text = question.questionText,
                                                fontSize = 13.5.sp,
                                                color = Color(0xFF0F172A),
                                                lineHeight = 19.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        if (question.type == QuestionType.MCQ && question.options.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            val letters = listOf("A", "B", "C", "D")
                                            val pairs = question.options.take(4).chunked(2)
                                            pairs.forEachIndexed { rowIdx, rowOpts ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(start = 24.dp, top = 2.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                                ) {
                                                    rowOpts.forEachIndexed { colIdx, optText ->
                                                        val optLetter = letters.getOrElse(rowIdx * 2 + colIdx) { "" }
                                                        Text(
                                                            text = "$optLetter.  $optText",
                                                            fontSize = 12.5.sp,
                                                            color = Color(0xFF1E293B),
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                    if (rowOpts.size == 1) {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }

                                        AnimatedVisibility(
                                            visible = showSolutions,
                                            enter = expandVertically(spring(dampingRatio = 0.78f)) + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            Column {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFFF0FDF4),
                                                    border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(start = 24.dp, top = 2.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                                                        Row(verticalAlignment = Alignment.Top) {
                                                            Text(
                                                                text = "જવાબ: ",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 11.5.sp,
                                                                color = Color(0xFF15803D)
                                                            )
                                                            Text(
                                                                text = question.correctAnswer,
                                                                fontSize = 11.5.sp,
                                                                color = Color(0xFF166534),
                                                                fontWeight = FontWeight.Medium
                                                            )
                                                        }
                                                        Text(
                                                            text = "સ્રોત: ${question.chapter} (${question.marks} ગુણ)",
                                                            fontSize = 10.sp,
                                                            color = Color(0xFF047857)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    globalQCounter++
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(thickness = 0.8.dp, color = Color(0xFFE2E8F0))
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "✨ પરીક્ષા માટે તમામ વિદ્યાર્થીઓને હાર્દિક શુભેચ્છાઓ! ✨",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Quick Copy Action
                item {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Exam Paper", PaperPrintHelper.generateShareText(currentPaper, showSolutions))
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "સંપૂર્ણ પેપર ક્લિપબોર્ડમાં કોપી થઈ ગયું! 📋", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("પેપર લખાણ કોપી કરો (Copy Paper Text)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
