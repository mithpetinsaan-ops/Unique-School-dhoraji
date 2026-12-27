package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.Ai3dCoursePreferences
import com.example.data.model.Quiz
import com.example.data.model.Subject
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.bouncyClickable
import com.example.ui.components.pressBounceScale
import com.example.ui.components.rememberSarthiHaptics
import com.example.ui.components.tapLight
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ReviewFilter(val label: String) {
    ALL("બધા પ્રશ્નો"),
    CORRECT("સાચા ✓"),
    WRONG("ખોટા / બાકી ✗")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeTestScreen(
    subject: Subject,
    quiz: Quiz,
    userAnswers: Map<Int, Int>,
    quizSubmitted: Boolean,
    instantFeedbackEnabled: Boolean = false,
    quizTimeTakenSeconds: Int = 0,
    onToggleInstantFeedback: () -> Unit = {},
    onSelectOption: (Int, Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onResetQuiz: () -> Unit,
    onForceNewPaper: () -> Unit,
    onBack: () -> Unit,
    onWatch3dForWeakTopic: ((subjectId: String, chapterId: String) -> Unit)? = null
) {
    val totalQuestions = quiz.questions.size.coerceAtLeast(1)
    val totalTestSeconds = totalQuestions * 60 // 1 min per MCQ (e.g. 10 min for 10 MCQs)
    var remainingSeconds by remember(quiz.id) { mutableIntStateOf(totalTestSeconds) }
    var reviewFilter by remember(quiz.id) { mutableStateOf(ReviewFilter.ALL) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val haptics = rememberSarthiHaptics()

    // Live countdown timer while test is in progress
    LaunchedEffect(quiz.id, quizSubmitted) {
        if (!quizSubmitted) {
            while (remainingSeconds > 0 && !quizSubmitted) {
                delay(1000L)
                remainingSeconds--
            }
            if (remainingSeconds == 0 && !quizSubmitted) {
                onSubmitQuiz()
            }
        }
    }

    // Auto-scroll to top result card immediately when submitted
    LaunchedEffect(quizSubmitted) {
        if (quizSubmitted) {
            reviewFilter = ReviewFilter.ALL
            listState.animateScrollToItem(0)
        }
    }

    // Scoring metrics
    var correctCount = 0
    var wrongCount = 0
    var skippedCount = 0
    quiz.questions.forEachIndexed { idx, q ->
        val chosen = userAnswers[idx]
        when {
            chosen == null -> skippedCount++
            chosen == q.correctAnswerIndex -> correctCount++
            else -> wrongCount++
        }
    }
    val accuracyPercent = (correctCount * 100) / totalQuestions
    val answeredProgress by animateFloatAsState(
        targetValue = userAnswers.size.toFloat() / totalQuestions.toFloat(),
        animationSpec = tween(durationMillis = 320),
        label = "quiz_progress"
    )
    val animatedAccuracyProgress by animateFloatAsState(
        targetValue = if (quizSubmitted) correctCount.toFloat() / totalQuestions.toFloat() else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "accuracy_progress"
    )

    val formattedTimer = remember(remainingSeconds) {
        val m = remainingSeconds / 60
        val s = remainingSeconds % 60
        String.format("%02d:%02d", m, s)
    }
    val isLowTime = remainingSeconds <= 60 && !quizSubmitted

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${subject.standard} • મહાવરા કસોટી (${quiz.questions.size} MCQ)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("practice_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "પાછળ જાઓ"
                        )
                    }
                },
                actions = {
                    // Countdown Timer Chip
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            quizSubmitted -> Color(0xFFDCFCE7)
                            isLowTime -> Color(0xFFFEE2E2)
                            else -> Color(0xFFEEF2FF)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                quizSubmitted -> Color(0xFF86EFAC)
                                isLowTime -> Color(0xFFFCA5A5)
                                else -> Color(0xFFC7D2FE)
                            }
                        ),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedAppIcon(
                                imageVector = if (quizSubmitted) Icons.Default.DoneAll else Icons.Default.Timer,
                                contentDescription = "સમય",
                                tint = when {
                                    quizSubmitted -> Color(0xFF15803D)
                                    isLowTime -> Color(0xFFDC2626)
                                    else -> Color(0xFF4F46E5)
                                },
                                animStyle = if (isLowTime) IconAnimStyle.HEARTBEAT else IconAnimStyle.PULSE,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (quizSubmitted) "પૂર્ણ" else formattedTimer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    quizSubmitted -> Color(0xFF15803D)
                                    isLowTime -> Color(0xFFDC2626)
                                    else -> Color(0xFF312E81)
                                },
                                modifier = Modifier.testTag("quiz_timer_text")
                            )
                        }
                    }

                    IconButton(
                        onClick = onForceNewPaper,
                        modifier = Modifier.testTag("top_force_new_paper_button")
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "નવું પેપર મેળવો",
                            tint = MaterialTheme.colorScheme.primary,
                            animStyle = IconAnimStyle.SPIN_SLOW
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            if (!quizSubmitted) {
                Surface(
                    shadowElevation = 10.dp,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "પૂર્ણ થયેલા પ્રશ્નો: ${userAnswers.size} / ${quiz.questions.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (instantFeedbackEnabled) {
                                Text(
                                    text = "લાઈવ સ્કોર: $correctCount / ${userAnswers.size.coerceAtLeast(0)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF15803D)
                                )
                            } else {
                                Text(
                                    text = "કુલ ગુણ: ${quiz.questions.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        val allAnswered = userAnswers.size == quiz.questions.size
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ActionButtonGradient)
                                .bouncyClickable(pressedScale = 0.96f) {
                                    onSubmitQuiz()
                                }
                                .testTag("submit_quiz_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnimatedAppIcon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    animStyle = IconAnimStyle.PULSE,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (allAnswered) {
                                        "કસોટી સબમિટ કરો (પરિણામ જુઓ) ✨"
                                    } else {
                                        "સબમિટ કરી પરિણામ જુઓ (${userAnswers.size}/${quiz.questions.size}) ✨"
                                    },
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Sticky Live Progress, Instant-Check Toggle & Question Jump Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { answeredProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (quizSubmitted) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Toggle Instant Check + New Paper row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onToggleInstantFeedback,
                            enabled = !quizSubmitted,
                            shape = RoundedCornerShape(12.dp),
                            color = if (instantFeedbackEnabled) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                            border = BorderStroke(
                                1.dp,
                                if (instantFeedbackEnabled) Color(0xFF22C55E) else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("instant_feedback_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (instantFeedbackEnabled) {
                                    PulsingLiveDot(color = Color(0xFF16A34A), size = 6.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFF475569),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = if (instantFeedbackEnabled) "ત્વરિત જવાબ: ચાલુ" else "ત્વરિત જવાબ મોડ",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (instantFeedbackEnabled) Color(0xFF15803D) else Color(0xFF334155)
                                )
                            }
                        }

                        val newPaperInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onForceNewPaper,
                            interactionSource = newPaperInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .pressBounceScale(newPaperInteraction)
                                .testTag("force_new_paper_button")
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                animStyle = IconAnimStyle.SPIN_SLOW,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("નવું પેપર", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Interactive Question Jump Rail (1..10)
                    val headerOffset = if (quizSubmitted) 2 else 1
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        itemsIndexed(quiz.questions) { qIdx, q ->
                            val chosen = userAnswers[qIdx]
                            val showOutcome = quizSubmitted || (instantFeedbackEnabled && chosen != null)
                            val pillBg = when {
                                showOutcome && chosen == q.correctAnswerIndex -> Color(0xFF10B981)
                                showOutcome && chosen != null -> Color(0xFFEF4444)
                                showOutcome -> Color(0xFFF59E0B)
                                chosen != null -> Color(0xFF4F46E5)
                                else -> Color(0xFFF8FAFC)
                            }
                            val pillText = if (chosen != null || showOutcome) Color.White else Color(0xFF475569)
                            val pillBorder = if (chosen != null || showOutcome) pillBg else Color(0xFFCBD5E1)

                            Surface(
                                shape = CircleShape,
                                color = pillBg,
                                border = BorderStroke(1.dp, pillBorder),
                                onClick = {
                                    coroutineScope.launch {
                                        reviewFilter = ReviewFilter.ALL
                                        listState.animateScrollToItem(qIdx + headerOffset)
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .testTag("question_jump_pill_$qIdx")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${qIdx + 1}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = pillText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Main Quiz Content List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Quiz Header Banner
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quiz.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (instantFeedbackEnabled)
                                    "ત્વરિત ચકાસણી ચાલુ છે • જવાબ પસંદ કરતાં તરત જ સમજૂતી મળશે ⚡"
                                else
                                    "દરેક પ્રશ્નનો સાચો વિકલ્પ પસંદ કરી નીચે 'સબમિટ' દબાવો 🎯",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Instant Result Scorecard (Shown immediately after submitQuiz)
                if (quizSubmitted) {
                    item {
                        val (gradeBadge, feedbackMsg, cardGradient) = when {
                            accuracyPercent >= 85 -> Triple(
                                "A+ • ઉત્કૃષ્ટ પ્રદર્શન! 🏆",
                                "શાબાશ! બોર્ડ પરીક્ષામાં શ્રેષ્ઠ ગુણ લાવવા માટે તમારી તૈયારી એકદમ મજબૂત છે.",
                                Brush.verticalGradient(listOf(Color(0xFFECFDF5), Color(0xFFD1FAE5)))
                            )
                            accuracyPercent >= 60 -> Triple(
                                "A • ખૂબ સરસ પ્રયત્ન! 🌟",
                                "સરસ પ્રદર્શન! ખોટા પડેલા પ્રશ્નોની સમજૂતી વાંચીને ફરી મહાવરો કરો.",
                                Brush.verticalGradient(listOf(Color(0xFFEEF2FF), Color(0xFFE0E7FF)))
                            )
                            else -> Triple(
                                "B • વધુ મહાવરાની જરૂર 💪",
                                "ચિંતા ન કરો! નીચે દરેક પ્રશ્નની વિગતવાર સમજૂતી વાંચી ફરી નવું પેપર આપો.",
                                Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)))
                            )
                        }

                        val timeStr = remember(quizTimeTakenSeconds) {
                            val m = quizTimeTakenSeconds / 60
                            val s = quizTimeTakenSeconds % 60
                            String.format("%02d:%02d", m, s)
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_result_card"),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(cardGradient)
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                ) {
                                    Text(
                                        text = gradeBadge,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    AnimatedCounterText(
                                        targetValue = correctCount,
                                        suffix = " / ${quiz.questions.size}",
                                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 42.sp),
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF1E1B4B)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    ) {
                                        Text(
                                            text = "$accuracyPercent%",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                LinearProgressIndicator(
                                    progress = { animatedAccuracyProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (accuracyPercent >= 60) Color(0xFF10B981) else Color(0xFFF59E0B),
                                    trackColor = Color.White
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // 4 Breakdown Stat Pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ResultMiniStat("સાચા", "$correctCount", Color(0xFF15803D), Color.White, Modifier.weight(1f))
                                    ResultMiniStat("ખોટા", "$wrongCount", Color(0xFFDC2626), Color.White, Modifier.weight(1f))
                                    ResultMiniStat("છોડેલ", "$skippedCount", Color(0xFFB45309), Color.White, Modifier.weight(1f))
                                    ResultMiniStat("સમય", timeStr, Color(0xFF4F46E5), Color.White, Modifier.weight(1f))
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = feedbackMsg,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1E293B),
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val changeSubInteraction = remember { MutableInteractionSource() }
                                    OutlinedButton(
                                        onClick = onBack,
                                        interactionSource = changeSubInteraction,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .pressBounceScale(changeSubInteraction)
                                    ) {
                                        Text("વિષય બદલો", fontWeight = FontWeight.Bold)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1.4f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ActionButtonGradient)
                                            .bouncyClickable(pressedScale = 0.95f) { onResetQuiz() }
                                            .testTag("retake_quiz_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            AnimatedAppIcon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = null,
                                                tint = Color.White,
                                                animStyle = IconAnimStyle.SPIN_SLOW,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("નવો ટેસ્ટ આપો", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                if (onWatch3dForWeakTopic != null) {
                                    val weakTextCombined = remember(quiz.id, userAnswers, quizSubmitted) {
                                        quiz.questions.mapIndexedNotNull { idx, q ->
                                            if (userAnswers[idx] != q.correctAnswerIndex) "${q.text} ${q.explanation}" else null
                                        }.joinToString(" ")
                                    }
                                    val recommendedChapter = remember(subject.id, weakTextCombined) {
                                        Ai3dCoursePreferences.findBestMatchingChapterForText(subject, weakTextCombined)
                                    }
                                    if (recommendedChapter != null) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        FilledTonalButton(
                                            onClick = { onWatch3dForWeakTopic(subject.id, recommendedChapter.id) },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = Color(0xFFEEF2FF),
                                                contentColor = Color(0xFF312E81)
                                            ),
                                            border = BorderStroke(1.dp, Color(0xFFA5B4FC)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("practice_result_watch_3d_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ViewInAr,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (wrongCount + skippedCount > 0)
                                                    "🎯 નબળા મુદ્દાનો 3D પાઠ: ${recommendedChapter.title.take(22)}"
                                                else
                                                    "🎬 3D રિવિઝન: ${recommendedChapter.title.take(22)}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Review Filter Tabs
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ReviewFilter.entries.forEach { filter ->
                                        val isSelectedFilter = reviewFilter == filter
                                        FilterChip(
                                            selected = isSelectedFilter,
                                            onClick = { reviewFilter = filter },
                                            label = {
                                                Text(
                                                    text = filter.label,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Questions List (filtered when reviewFilter != ALL)
                val visibleQuestions = quiz.questions.mapIndexed { idx, q -> idx to q }.filter { (idx, q) ->
                    if (!quizSubmitted) return@filter true
                    val chosen = userAnswers[idx]
                    when (reviewFilter) {
                        ReviewFilter.ALL -> true
                        ReviewFilter.CORRECT -> chosen == q.correctAnswerIndex
                        ReviewFilter.WRONG -> chosen != q.correctAnswerIndex
                    }
                }

                if (quizSubmitted && visibleQuestions.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (reviewFilter == ReviewFilter.WRONG)
                                        "અદ્ભુત! આ વિભાગમાં કોઈ ખોટો કે બાકી પ્રશ્ન નથી 🎉"
                                    else
                                        "આ વિભાગમાં કોઈ પ્રશ્ન નથી.",
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                itemsIndexed(visibleQuestions, key = { _, pair -> "${quiz.id}_${pair.first}" }) { _, (qIdx, question) ->
                    val chosenOption = userAnswers[qIdx]
                    val revealQuestionOutcome = quizSubmitted || (instantFeedbackEnabled && chosenOption != null)
                    val isQuestionCorrect = chosenOption == question.correctAnswerIndex

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.2.dp,
                            when {
                                revealQuestionOutcome && isQuestionCorrect -> Color(0xFF10B981).copy(alpha = 0.55f)
                                revealQuestionOutcome && chosenOption != null -> Color(0xFFEF4444).copy(alpha = 0.55f)
                                chosenOption != null -> Color(0xFF6366F1).copy(alpha = 0.45f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Question header + instant status pill
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    revealQuestionOutcome && isQuestionCorrect -> Color(0xFFDCFCE7)
                                                    revealQuestionOutcome && chosenOption != null -> Color(0xFFFEE2E2)
                                                    chosenOption != null -> Color(0xFFE0E7FF)
                                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${qIdx + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = when {
                                                revealQuestionOutcome && isQuestionCorrect -> Color(0xFF15803D)
                                                revealQuestionOutcome && chosenOption != null -> Color(0xFFDC2626)
                                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = question.text,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (revealQuestionOutcome) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when {
                                            chosenOption == null -> Color(0xFFFEF3C7)
                                            isQuestionCorrect -> Color(0xFFDCFCE7)
                                            else -> Color(0xFFFEE2E2)
                                        }
                                    ) {
                                        Text(
                                            text = when {
                                                chosenOption == null -> "છોડેલ"
                                                isQuestionCorrect -> "+૧ ✓"
                                                else -> "ખોટું ✗"
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = when {
                                                chosenOption == null -> Color(0xFFB45309)
                                                isQuestionCorrect -> Color(0xFF15803D)
                                                else -> Color(0xFFDC2626)
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val optionLetters = listOf("A", "B", "C", "D")

                            // Options
                            question.options.forEachIndexed { oIdx, option ->
                                val isSelected = chosenOption == oIdx
                                val isCorrectOption = oIdx == question.correctAnswerIndex
                                val targetBorderColor = when {
                                    revealQuestionOutcome && isCorrectOption -> Color(0xFF10B981)
                                    revealQuestionOutcome && isSelected && !isCorrectOption -> Color(0xFFEF4444)
                                    isSelected -> Color(0xFF4F46E5)
                                    else -> Color(0xFFE2E8F0)
                                }
                                val targetBgColor = when {
                                    revealQuestionOutcome && isCorrectOption -> Color(0xFFD1FAE5)
                                    revealQuestionOutcome && isSelected && !isCorrectOption -> Color(0xFFFEE2E2)
                                    isSelected -> Color(0xFFEEF2FF)
                                    else -> Color.White
                                }
                                val borderStrokeColor by animateColorAsState(targetValue = targetBorderColor, animationSpec = tween(220), label = "opt_border")
                                val containerBgColor by animateColorAsState(targetValue = targetBgColor, animationSpec = tween(220), label = "opt_bg")
                                val optScale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.015f else 1f,
                                    animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                                    label = "opt_scale"
                                )

                                val canTapOption = !quizSubmitted && !(instantFeedbackEnabled && chosenOption != null)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .graphicsLayer {
                                            scaleX = optScale
                                            scaleY = optScale
                                        }
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(containerBgColor)
                                        .border(1.5.dp, borderStrokeColor, RoundedCornerShape(14.dp))
                                        .bouncyClickable(enabled = canTapOption, pressedScale = 0.96f) {
                                            haptics.tapLight()
                                            onSelectOption(qIdx, oIdx)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                        .testTag("question_${qIdx}_option_${oIdx}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Option Letter Badge (A / B / C / D)
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .border(
                                                1.5.dp,
                                                if (isSelected || (revealQuestionOutcome && isCorrectOption)) borderStrokeColor else Color(0xFFCBD5E1),
                                                CircleShape
                                            )
                                            .background(
                                                when {
                                                    revealQuestionOutcome && isCorrectOption -> Color(0xFF10B981)
                                                    revealQuestionOutcome && isSelected && !isCorrectOption -> Color(0xFFEF4444)
                                                    isSelected -> Color(0xFF4F46E5)
                                                    else -> Color(0xFFF8FAFC)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = optionLetters.getOrElse(oIdx) { "${oIdx + 1}" },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected || (revealQuestionOutcome && isCorrectOption)) Color.White else Color(0xFF475569)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected || (revealQuestionOutcome && isCorrectOption)) FontWeight.Bold else FontWeight.Medium,
                                        color = Color(0xFF1E293B),
                                        modifier = Modifier.weight(1f)
                                    )

                                    AnimatedVisibility(
                                        visible = revealQuestionOutcome && (isCorrectOption || isSelected),
                                        enter = scaleIn(spring(dampingRatio = 0.5f))
                                    ) {
                                        Icon(
                                            imageVector = if (isCorrectOption) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                            contentDescription = if (isCorrectOption) "સાચો જવાબ" else "ખોટો જવાબ",
                                            tint = if (isCorrectOption) Color(0xFF10B981) else Color(0xFFEF4444),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            // Explanation revealed either after submit OR immediately in Instant Check mode
                            AnimatedVisibility(
                                visible = revealQuestionOutcome,
                                enter = expandVertically(spring(dampingRatio = 0.78f)) + fadeIn()
                            ) {
                                Column(modifier = Modifier.padding(top = 12.dp)) {
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isQuestionCorrect) Color(0xFFF0FDF4)
                                                else Color(0xFFEEF2FF)
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            AnimatedAppIcon(
                                                imageVector = Icons.Default.Lightbulb,
                                                contentDescription = null,
                                                tint = if (isQuestionCorrect) Color(0xFF15803D) else Color(0xFF4F46E5),
                                                animStyle = IconAnimStyle.PULSE,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "સમજૂતી (Explanation):",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isQuestionCorrect) Color(0xFF15803D) else Color(0xFF312E81)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = question.explanation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF334155),
                                            lineHeight = 20.sp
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

@Composable
private fun ResultMiniStat(
    label: String,
    value: String,
    accentColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = accentColor
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B)
            )
        }
    }
}
