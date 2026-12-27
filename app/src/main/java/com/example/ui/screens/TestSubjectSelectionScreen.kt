package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.QuizResult
import com.example.data.model.PaperGeneratorRepository
import com.example.data.model.StudyRepository
import com.example.data.model.Subject
import com.example.data.model.TextbookQuestionBank
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.bouncyClickable
import com.example.ui.components.pressBounceScale
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestSubjectSelectionScreen(
    quizResults: List<QuizResult> = emptyList(),
    subjects: List<Subject> = StudyRepository.subjects,
    selectedStandard: String = "ધોરણ ૧૦",
    onSelectSubject: (Subject) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "મહાવરા કસોટી (Practice Test)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "વિષય પસંદ કરો અને ટેસ્ટ શરૂ કરો 🎯",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("test_selection_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "પાછળ જાઓ")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Hero Banner ---
            item {
                AnimatedEntrance(index = 0) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFEEF2FF)
                        ),
                        border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFFEEF2FF), Color(0xFFE0E7FF))
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4F46E5)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AnimatedAppIcon(
                                        imageVector = Icons.Default.Quiz,
                                        contentDescription = null,
                                        tint = Color.White,
                                        animStyle = IconAnimStyle.BOUNCE_POP,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ઓનલાઇન MCQ મોક ટેસ્ટ 📝",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF312E81)
                                    )
                                    Text(
                                        text = "$selectedStandard • GSEB પાઠ્યપુસ્તક કસોટી મહાવરો",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF4338CA),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "નીચે આપેલ કોઈપણ વિષય પર ક્લિક કરો. દરેક વિષયમાં ૧૦ પ્રશ્નોની ઓનલાઇન કસોટી તુરંત શરૂ થશે અને અંતે પરિણામ તથા વિગતવાર સમજૂતી જોવા મળશે.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF374151),
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.8f),
                                    border = BorderStroke(1.dp, Color(0xFFC7D2FE))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AnimatedAppIcon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFF4F46E5), animStyle = IconAnimStyle.PULSE, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("૧૦ મિનિટ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF312E81))
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.8f),
                                    border = BorderStroke(1.dp, Color(0xFFC7D2FE))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AnimatedAppIcon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFEAB308), animStyle = IconAnimStyle.WIGGLE, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("૧૦ ગુણ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF312E81))
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFDCFCE7),
                                    border = BorderStroke(1.dp, Color(0xFF86EFAC))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AnimatedAppIcon(Icons.Default.Autorenew, contentDescription = null, tint = Color(0xFF15803D), animStyle = IconAnimStyle.SPIN_SLOW, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("નવા પ્રશ્નો", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Quick Performance Summary ---
            if (quizResults.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (quizResults.isNotEmpty()) {
                            val totalScored = quizResults.sumOf { it.score }
                            val totalPossible = quizResults.sumOf { it.totalQuestions }.coerceAtLeast(1)
                            val avgPct = (totalScored * 100) / totalPossible
                            val bestResultPct = quizResults.maxOf { (it.score * 100) / it.totalQuestions.coerceAtLeast(1) }

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        AnimatedCounterText(
                                            targetValue = quizResults.size,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF4F46E5)
                                        )
                                        Text("કુલ ટેસ્ટ", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        AnimatedCounterText(
                                            targetValue = avgPct,
                                            suffix = "%",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF059669)
                                        )
                                        Text("સરેરાશ સ્કોર", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        AnimatedCounterText(
                                            targetValue = bestResultPct,
                                            suffix = "%",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFD97706)
                                        )
                                        Text("શ્રેષ્ઠ દેખાવ", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Section Title ---
            item {
                Text(
                    text = "કસોટી આપવા માટે વિષય પસંદ કરો:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // --- Subject Cards List ---
            items(subjects) { subject ->
                val cat = PaperGeneratorRepository.getSubjectCategory(subject.name, subject.id)
                val normStd = PaperGeneratorRepository.normalizeStandard(subject.standard)
                val (cardBg, cardBorder, accentColor, subjectThemeBadge) = when (cat) {
                    "math" -> Quadruple(LightSkyBg, LightSkyBorder, LightSkyText, "ગણિત • સૂત્રો & દાખલા")
                    "physics" -> Quadruple(LightSkyBg, LightSkyBorder, Color(0xFF0284C7), "ભૌતિકવિજ્ઞાન • નિયમો & દાખલા")
                    "chemistry" -> Quadruple(LightMintBg, LightMintBorder, Color(0xFF0D9488), "રસાયણવિજ્ઞાન • પ્રક્રિયાઓ & સૂત્રો")
                    "biology" -> Quadruple(LightMintBg, LightMintBorder, Color(0xFF16A34A), "જીવવિજ્ઞાન • આકૃતિ & સંકલ્પના")
                    "science" -> Quadruple(LightMintBg, LightMintBorder, LightMintText, "વિજ્ઞાન • પ્રયોગો & સિદ્ધાંતો")
                    "evs" -> Quadruple(LightMintBg, LightMintBorder, LightMintText, "પર્યાવરણ • આપણી આસપાસ")
                    "social_science" -> Quadruple(LightAmberBg, LightAmberBorder, LightAmberText, "સા.વિ. • ઇતિહાસ & ભૂગોળ")
                    "economics" -> Quadruple(LightLavenderBg, LightLavenderBorder, LightLavenderText, "અર્થશાસ્ત્ર • સિદ્ધાંતો & આલેખ")
                    "commerce" -> Quadruple(LightAmberBg, LightAmberBorder, Color(0xFFB45309), "વાણિજ્ય વ્યવસ્થા • સંચાલન")
                    "gujarati" -> Quadruple(LightRoseBg, LightRoseBorder, LightRoseText, "ગુજરાતી • વ્યાકરણ & સાહિત્ય")
                    "english" -> Quadruple(LightLavenderBg, LightLavenderBorder, LightLavenderText, "English • Grammar & Prose")
                    "sanskrit" -> Quadruple(Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFD97706), "સંસ્કૃત • શ્લોક & વ્યાકરણ")
                    "hindi" -> Quadruple(Color(0xFFDCFCE7), Color(0xFFBBF7D0), Color(0xFF16A34A), "હિન્દી • વ્યાકરણ & કહાની")
                    else -> Quadruple(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFF475569), "વિષય • સંપૂર્ણ અભ્યાસક્રમ")
                }

                // Check if user has past result for this subject
                val pastResult = quizResults.find {
                    it.subject.contains(subject.name.take(4), ignoreCase = true) ||
                    it.quizTitle.contains(subject.name.take(4), ignoreCase = true)
                }
                val bankPoolSize = TextbookQuestionBank.getPracticeQuizQuestions(normStd, cat).size +
                    subject.quizzes.sumOf { it.questions.size }
                val questionCount = if (bankPoolSize >= 10 || normStd == "10") 10 else maxOf(bankPoolSize, 5)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .bouncyClickable(pressedScale = 0.96f) { onSelectSubject(subject) }
                        .testTag("test_subject_card_${subject.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.5.dp, cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedAppIcon(
                                    imageVector = when {
                                        subject.iconName == "functions" || subject.id.contains("math") || subject.id.contains("ganit") -> Icons.Default.Functions
                                        subject.iconName == "science" || subject.id.contains("sci") -> Icons.Default.Science
                                        subject.iconName == "nature" || subject.id.contains("paryavaran") || subject.id.contains("aaspas") -> Icons.Default.Eco
                                        subject.iconName == "public" || subject.id.contains("soc") -> Icons.Default.Public
                                        subject.iconName == "translate" || subject.id.contains("eng") -> Icons.Default.Translate
                                        subject.iconName == "menu_book" || subject.iconName == "book" || subject.id.contains("guj") -> Icons.Default.MenuBook
                                        subject.iconName == "auto_stories" || subject.id.contains("sans") -> Icons.Default.AutoStories
                                        subject.iconName == "record_voice_over" || subject.id.contains("hindi") -> Icons.Default.RecordVoiceOver
                                        else -> Icons.Default.School
                                    },
                                    contentDescription = subject.name,
                                    tint = accentColor,
                                    animStyle = IconAnimStyle.FLOAT,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subject.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = subjectThemeBadge,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF475569)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Stats and details row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.9f),
                                    border = BorderStroke(1.dp, cardBorder)
                                ) {
                                    Text(
                                        text = "$questionCount પ્રશ્નો (MCQ)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E293B),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                if (pastResult != null) {
                                    val pct = (pastResult.score * 100) / pastResult.totalQuestions
                                    val scoreColor = if (pct >= 70) Color(0xFF15803D) else Color(0xFFB45309)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (pct >= 70) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                                        border = BorderStroke(1.dp, if (pct >= 70) Color(0xFF86EFAC) else Color(0xFFFCD34D))
                                    ) {
                                        Text(
                                            text = "સ્કોર: ${pastResult.score}/${pastResult.totalQuestions} ⭐",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = scoreColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // Start Test Button (48.dp touch target)
                            val startBtnInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = { onSelectSubject(subject) },
                                interactionSource = startBtnInteraction,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .pressBounceScale(startBtnInteraction)
                                    .testTag("start_test_button_${subject.id}")
                            ) {
                                Text(
                                    text = "ટેસ્ટ શરૂ કરો ▶️",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
