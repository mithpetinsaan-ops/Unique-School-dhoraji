package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.Ai3dCoursePreferences
import com.example.data.model.DifficultyLevel
import com.example.data.model.GeneratedExamPaper
import com.example.data.model.PaperGeneratorRepository
import com.example.data.model.PaperHistoryStore
import com.example.data.model.StudyRepository
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.pressBounceScale
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperGeneratorScreen(
    currentStandard: String = "ધોરણ ૫",
    onPaperGenerated: (GeneratedExamPaper) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var savedHistory by remember { mutableStateOf(PaperHistoryStore.loadHistory(context)) }
    val mcqBestScores = remember { Ai3dCoursePreferences.loadChapterMcqBestScores(context) }

    var schoolName by remember { mutableStateOf("યુનિક પ્રાઈમરી સ્કૂલ") }
    var cityTown by remember { mutableStateOf("ધોરાજી") }
    val selectedStandard = currentStandard

    val availableSubjects = remember(selectedStandard) {
        StudyRepository.getSubjectsForStandard(selectedStandard)
    }

    var selectedSubjectName by remember(selectedStandard) {
        mutableStateOf(availableSubjects.firstOrNull()?.name ?: "ગણિત ગમ્મત")
    }

    val currentSubject = remember(availableSubjects, selectedSubjectName) {
        availableSubjects.find { it.name == selectedSubjectName } ?: availableSubjects.firstOrNull()
    }

    val subjectChapters = remember(currentSubject) {
        currentSubject?.chapters ?: emptyList()
    }

    val selectedChapterIds = remember(currentSubject) {
        mutableStateListOf<String>().apply {
            addAll(subjectChapters.map { it.id })
        }
    }

    fun formatChapterSummary(selectedIds: List<String>): String {
        if (subjectChapters.isEmpty()) return "સંપૂર્ણ અભ્યાસક્રમ"
        if (selectedIds.size == subjectChapters.size) {
            return if (subjectChapters.size > 1) "પ્રકરણ ૧ થી ${subjectChapters.size} (સંપૂર્ણ અભ્યાસક્રમ)" else "સંપૂર્ણ અભ્યાસક્રમ"
        }
        if (selectedIds.isEmpty()) return "કોઈ પ્રકરણ પસંદ નથી"
        val selected = subjectChapters.filter { selectedIds.contains(it.id) }
        val shortLabels = selected.map { ch ->
            val numMatch = Regex("""(પ્રકરણ\s*[\d૦-૯]+|Unit\s*[\d]+|પાઠ\s*[\d૦-૯]+|કાવ્ય\s*[\d૦-૯]+|पाठ\s*[\d૦-૯]+)""", RegexOption.IGNORE_CASE).find(ch.title)
            numMatch?.value ?: ch.title.split(":").firstOrNull()?.trim() ?: ch.title
        }
        return shortLabels.joinToString(", ")
    }

    var selectedExamType by remember { mutableStateOf("વાર્ષિક પરીક્ષા ૨૦૨૬") }
    var chapters by remember { mutableStateOf(formatChapterSummary(subjectChapters.map { it.id })) }
    var isManualChaptersOverride by remember { mutableStateOf(false) }
    var selectedDifficulty by remember { mutableStateOf(DifficultyLevel.NORMAL) }

    LaunchedEffect(currentSubject) {
        selectedChapterIds.clear()
        selectedChapterIds.addAll(subjectChapters.map { it.id })
        isManualChaptersOverride = false
        chapters = formatChapterSummary(selectedChapterIds)
    }

    val todayDateFormatted = remember {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        sdf.format(Date())
    }
    var examDate by remember { mutableStateOf(todayDateFormatted) }
    var timeDuration by remember { mutableStateOf("૨ કલાક") }
    var totalMarks by remember { mutableIntStateOf(50) }
    var isCustomMarks by remember { mutableStateOf(false) }
    var customMarksInput by remember { mutableStateOf("30") }

    // Strict section format toggles
    var includeMcq by remember { mutableStateOf(true) }
    var includeFillBlank by remember { mutableStateOf(true) }
    var includeShortAnswer by remember { mutableStateOf(true) }
    var includeLongAnswer by remember { mutableStateOf(true) }

    // Optional strict instructions editor
    var useCustomInstructions by remember { mutableStateOf(false) }
    var customInstructionsText by remember {
        mutableStateOf("તમામ પ્રશ્નો ફરજિયાત છે.\nજરૂરી ગણતરી અને સૂત્રો સ્પષ્ટ દર્શાવવા.\nસ્વચ્છ અને સુંદર અક્ષરે ઉત્તરો લખો.")
    }

    var validationError by remember { mutableStateOf<String?>(null) }

    val effectiveTotalMarks = remember(isCustomMarks, customMarksInput, totalMarks) {
        if (isCustomMarks) {
            customMarksInput.trim().toIntOrNull() ?: 0
        } else {
            totalMarks
        }
    }

    val previewBlueprint = remember(
        effectiveTotalMarks,
        includeMcq,
        includeFillBlank,
        includeShortAnswer,
        includeLongAnswer
    ) {
        if (effectiveTotalMarks >= 5) {
            PaperGeneratorRepository.calculateSectionBlueprint(
                totalMarks = effectiveTotalMarks,
                includeMcq = includeMcq,
                includeFillBlank = includeFillBlank,
                includeShortAnswer = includeShortAnswer,
                includeLongAnswer = includeLongAnswer
            )
        } else {
            null
        }
    }

    fun toggleSectionGuard(current: Boolean, setter: (Boolean) -> Unit) {
        val activeCount = listOf(includeMcq, includeFillBlank, includeShortAnswer, includeLongAnswer).count { it }
        if (current && activeCount <= 1) {
            Toast.makeText(context, "ઓછામાં ઓછો ૧ વિભાગ ચાલુ રાખવો જરૂરી છે.", Toast.LENGTH_SHORT).show()
        } else {
            setter(!current)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "સ્કૂલ પેપર જનરેટર 📄",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1E1B4B)
                        )
                        Text(
                            text = "ધોરણ ૧ થી ૧૨ (GSEB પાઠ્યપુસ્તક • Strict Blueprint)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF6366F1),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("paper_gen_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "પાછા જાઓ",
                            tint = Color(0xFF1E1B4B)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // --- Hero Banner ---
                item {
                    AnimatedEntrance(index = 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2FF)),
                            border = BorderStroke(1.5.dp, Color(0xFFC7D2FE))
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4F46E5)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AnimatedAppIcon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = Color.White,
                                        animStyle = IconAnimStyle.PULSE,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "૧૦૦% ભૂલ-રહિત & નિયમબદ્ધ પેપર 📘",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color(0xFF312E81)
                                    )
                                    Text(
                                        text = "દરેક વિભાગના ગુણ, પસંદ કરેલા પ્રકરણો, કઠિનતા સ્તર અને પાઠ્યપુસ્તક પ્રશ્નોનું ૧૦૦% કડક પાલન 🖨️",
                                        fontSize = 12.sp,
                                        color = Color(0xFF4338CA),
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // --- 0. Quick GSEB Blueprint Presets & Weak-Chapter Revision Paper ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "⚡ ઝડપી GSEB બ્લુપ્રિન્ટ પ્રીસેટ્સ",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val presets = listOf(
                                    Triple("એકમ કસોટી (25 ગુણ)", 25, "૧ કલાક"),
                                    Triple("સત્રાંત પરીક્ષા (50 ગુણ)", 50, "૨ કલાક"),
                                    Triple("બોર્ડ મોડેલ (80 ગુણ)", 80, "૩ કલાક")
                                )
                                items(presets) { (label, marks, duration) ->
                                    FilterChip(
                                        selected = !isCustomMarks && totalMarks == marks,
                                        onClick = {
                                            isCustomMarks = false
                                            totalMarks = marks
                                            timeDuration = duration
                                            selectedExamType = label.substringBefore(" (")
                                            includeMcq = true
                                            includeFillBlank = true
                                            includeShortAnswer = true
                                            includeLongAnswer = marks >= 40
                                            Toast.makeText(context, "$label પ્રીસેટ લાગુ થયો ✓", Toast.LENGTH_SHORT).show()
                                        },
                                        label = { Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("paper_preset_$marks")
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = {
                                    val weakChapters = subjectChapters.sortedBy { ch -> mcqBestScores[ch.id] ?: 0 }.take(2)
                                    if (weakChapters.isNotEmpty()) {
                                        selectedChapterIds.clear()
                                        selectedChapterIds.addAll(weakChapters.map { it.id })
                                        isManualChaptersOverride = false
                                        chapters = formatChapterSummary(selectedChapterIds)
                                        isCustomMarks = false
                                        totalMarks = 25
                                        timeDuration = "૧ કલાક"
                                        selectedDifficulty = DifficultyLevel.NORMAL
                                        selectedExamType = "નબળા પ્રકરણ રિવિઝન ટેસ્ટ"
                                        val paper = PaperGeneratorRepository.generatePaper(
                                            schoolName = schoolName.ifBlank { "સારથી સ્માર્ટ સ્ટડી" },
                                            cityTown = cityTown,
                                            examTitle = selectedExamType,
                                            standard = selectedStandard,
                                            subjectName = selectedSubjectName,
                                            chapters = chapters,
                                            examDate = examDate,
                                            timeDuration = timeDuration,
                                            totalMarks = 25,
                                            difficulty = selectedDifficulty,
                                            selectedChapterIds = weakChapters.map { it.id },
                                            includeMcq = true,
                                            includeFillBlank = true,
                                            includeShortAnswer = true,
                                            includeLongAnswer = false
                                        )
                                        savedHistory = PaperHistoryStore.savePaper(context, paper)
                                        onPaperGenerated(paper)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("paper_gen_weak_revision_btn")
                            ) {
                                Icon(Icons.Default.TrackChanges, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("🎯 નબળા પ્રકરણોનું ઓટો-રિવિઝન પેપર (25 ગુણ)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // --- 1. School Information Card ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnimatedAppIcon(Icons.Default.School, contentDescription = null, tint = Color(0xFF4F46E5), animStyle = IconAnimStyle.FLOAT, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "૧. શાળાનું નામ & શહેર (School Details)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = schoolName,
                                onValueChange = {
                                    schoolName = it
                                    validationError = null
                                },
                                label = { Text("શાળાનું નામ (School Name) *") },
                                placeholder = { Text("દા.ત. યુનિક પ્રાઈમરી સ્કૂલ") },
                                isError = schoolName.isBlank() && validationError != null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("paper_gen_school_name_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = cityTown,
                                onValueChange = { cityTown = it },
                                label = { Text("શહેર / ગામનું નામ (City / Town)") },
                                placeholder = { Text("દા.ત. ધોરાજી, રાજકોટ, અમદાવાદ") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("paper_gen_city_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "ઝડપી પસંદગી માટે સૂચનો:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PaperGeneratorRepository.sampleSchools) { sample ->
                                    Surface(
                                        onClick = {
                                            val parts = sample.split("–")
                                            schoolName = parts[0].trim()
                                            if (parts.size > 1) cityTown = parts[1].trim()
                                            validationError = null
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFF1F5F9),
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = sample,
                                            fontSize = 11.sp,
                                            color = Color(0xFF334155),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // --- 2. Logged-in Standard Display (Read-Only) ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Class, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "૨. ધોરણ (લોગીન મુજબ)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E293B)
                                    )
                                    Text(
                                        text = "લોગીન પેજ પર પસંદ કરેલ ધોરણ મુજબ પેપર બનશે",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFE0F2FE),
                                border = BorderStroke(1.dp, Color(0xFFBAE6FD))
                            ) {
                                Text(
                                    text = selectedStandard,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0369A1),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // --- 3. Subject Selection ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "૩. વિષય પસંદ કરો (Subject)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(availableSubjects) { sub ->
                                    val isSel = selectedSubjectName == sub.name
                                    Surface(
                                        onClick = {
                                            selectedSubjectName = sub.name
                                            validationError = null
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSel) Color(0xFFDCFCE7) else Color(0xFFF8FAFC),
                                        border = BorderStroke(
                                            width = if (isSel) 1.5.dp else 1.dp,
                                            color = if (isSel) Color(0xFF16A34A) else Color(0xFFCBD5E1)
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = sub.name,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSel) Color(0xFF15803D) else Color(0xFF334155),
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // --- 4. Chapter Selection (Dedicated Strict Selector) ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LibraryBooks,
                                        contentDescription = null,
                                        tint = Color(0xFF7C3AED),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "૪. પ્રકરણ પસંદ કરો (Strict Filter)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E293B)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selectedChapterIds.isNotEmpty() || isManualChaptersOverride) Color(0xFFF3E8FF) else Color(0xFFFEE2E2),
                                    border = BorderStroke(1.dp, if (selectedChapterIds.isNotEmpty() || isManualChaptersOverride) Color(0xFFDDD6FE) else Color(0xFFFCA5A5))
                                ) {
                                    Text(
                                        text = if (isManualChaptersOverride) "કસ્ટમ રેન્જ" else "${selectedChapterIds.size}/${subjectChapters.size} પસંદ",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedChapterIds.isNotEmpty() || isManualChaptersOverride) Color(0xFF7C3AED) else Color(0xFFB91C1C),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "ઝડપી પસંદગી (Quick Presets):",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    val isAll = !isManualChaptersOverride && selectedChapterIds.size == subjectChapters.size && subjectChapters.isNotEmpty()
                                    FilterChip(
                                        selected = isAll,
                                        onClick = {
                                            isManualChaptersOverride = false
                                            selectedChapterIds.clear()
                                            selectedChapterIds.addAll(subjectChapters.map { it.id })
                                            chapters = formatChapterSummary(selectedChapterIds)
                                            validationError = null
                                        },
                                        label = { Text("✅ બધા પ્રકરણો (All)", fontSize = 12.sp, fontWeight = if (isAll) FontWeight.Bold else FontWeight.Normal) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFF7C3AED),
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }

                                if (subjectChapters.size >= 4) {
                                    item {
                                        val first4Ids = subjectChapters.take(4).map { it.id }
                                        val isFirst4 = !isManualChaptersOverride && selectedChapterIds.size == 4 && selectedChapterIds.containsAll(first4Ids)
                                        FilterChip(
                                            selected = isFirst4,
                                            onClick = {
                                                isManualChaptersOverride = false
                                                selectedChapterIds.clear()
                                                selectedChapterIds.addAll(first4Ids)
                                                chapters = formatChapterSummary(selectedChapterIds)
                                                validationError = null
                                            },
                                            label = { Text("📖 ૧ થી ૪", fontSize = 12.sp) }
                                        )
                                    }
                                }

                                if (subjectChapters.size >= 2) {
                                    val halfCount = Math.ceil(subjectChapters.size / 2.0).toInt()
                                    val sem1Ids = subjectChapters.take(halfCount).map { it.id }
                                    val isSem1 = !isManualChaptersOverride && selectedChapterIds.size == sem1Ids.size && selectedChapterIds.containsAll(sem1Ids)
                                    item {
                                        FilterChip(
                                            selected = isSem1,
                                            onClick = {
                                                isManualChaptersOverride = false
                                                selectedChapterIds.clear()
                                                selectedChapterIds.addAll(sem1Ids)
                                                chapters = formatChapterSummary(selectedChapterIds)
                                                validationError = null
                                            },
                                            label = { Text("🎯 સત્ર ૧ (૧-$halfCount)", fontSize = 12.sp) }
                                        )
                                    }

                                    val sem2Ids = subjectChapters.drop(halfCount).map { it.id }
                                    val isSem2 = !isManualChaptersOverride && selectedChapterIds.size == sem2Ids.size && selectedChapterIds.containsAll(sem2Ids)
                                    item {
                                        FilterChip(
                                            selected = isSem2,
                                            onClick = {
                                                isManualChaptersOverride = false
                                                selectedChapterIds.clear()
                                                selectedChapterIds.addAll(sem2Ids)
                                                chapters = formatChapterSummary(selectedChapterIds)
                                                validationError = null
                                            },
                                            label = { Text("📚 સત્ર ૨ (${halfCount + 1}-${subjectChapters.size})", fontSize = 12.sp) }
                                        )
                                    }
                                }

                                item {
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            isManualChaptersOverride = false
                                            selectedChapterIds.clear()
                                            chapters = "કોઈ પ્રકરણ પસંદ નથી"
                                        },
                                        label = { Text("❌ સાફ કરો", fontSize = 12.sp) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (subjectChapters.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    subjectChapters.forEachIndexed { index, chapterItem ->
                                        val isSelected = selectedChapterIds.contains(chapterItem.id)
                                        val chNumber = (index + 1).toString()

                                        Surface(
                                            onClick = {
                                                isManualChaptersOverride = false
                                                if (isSelected) {
                                                    selectedChapterIds.remove(chapterItem.id)
                                                } else {
                                                    selectedChapterIds.add(chapterItem.id)
                                                }
                                                chapters = formatChapterSummary(selectedChapterIds)
                                                validationError = null
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) Color(0xFFFAF5FF) else Color(0xFFF8FAFC),
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) Color(0xFFA855F7) else Color(0xFFE2E8F0)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSelected) Color(0xFF7C3AED) else Color(0xFFE2E8F0)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = chNumber,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = if (isSelected) Color.White else Color(0xFF475569)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = chapterItem.title,
                                                        fontSize = 13.5.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) Color(0xFF581C87) else Color(0xFF1E293B)
                                                    )
                                                    if (chapterItem.topics.isNotEmpty()) {
                                                        Text(
                                                            text = "${chapterItem.topics.size} મુખ્ય મુદ્દાઓ",
                                                            fontSize = 11.sp,
                                                            color = Color(0xFF64748B),
                                                            maxLines = 1
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(8.dp))

                                                Checkbox(
                                                    checked = isSelected,
                                                    onCheckedChange = { checked ->
                                                        isManualChaptersOverride = false
                                                        if (checked) {
                                                            if (!selectedChapterIds.contains(chapterItem.id)) {
                                                                selectedChapterIds.add(chapterItem.id)
                                                            }
                                                        } else {
                                                            selectedChapterIds.remove(chapterItem.id)
                                                        }
                                                        chapters = formatChapterSummary(selectedChapterIds)
                                                        validationError = null
                                                    },
                                                    colors = CheckboxDefaults.colors(
                                                        checkedColor = Color(0xFF7C3AED),
                                                        checkmarkColor = Color.White
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF1F5F9),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "આ વિષય માટે સંપૂર્ણ અભ્યાસક્રમ લાગુ રહેશે.",
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = chapters,
                                onValueChange = {
                                    chapters = it
                                    isManualChaptersOverride = true
                                    validationError = null
                                },
                                label = { Text("પેપર પર દર્શાવવાનું લખાણ / રેન્જ (Chapters Text)") },
                                placeholder = { Text("દા.ત. પ્રકરણ ૧ થી ૪") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("paper_gen_chapters_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                supportingText = {
                                    Text(
                                        text = "💡 ઉપરથી પ્રકરણો ટીક કરો અથવા 'પ્રકરણ ૧ થી ૩' લખો — માત્ર તે જ પ્રકરણના પ્રશ્નો આવશે.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            )
                        }
                    }
                }

                // --- 5. Difficulty Level Selection ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AnimatedAppIcon(
                                        Icons.Default.Speed,
                                        contentDescription = null,
                                        tint = when (selectedDifficulty) {
                                            DifficultyLevel.EASY -> Color(0xFF16A34A)
                                            DifficultyLevel.NORMAL -> Color(0xFFD97706)
                                            DifficultyLevel.HARD -> Color(0xFFDC2626)
                                        },
                                        animStyle = IconAnimStyle.WIGGLE,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "૫. કઠિનતા સ્તર (Difficulty Level)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E293B)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when (selectedDifficulty) {
                                        DifficultyLevel.EASY -> Color(0xFFDCFCE7)
                                        DifficultyLevel.NORMAL -> Color(0xFFFEF3C7)
                                        DifficultyLevel.HARD -> Color(0xFFFEE2E2)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        when (selectedDifficulty) {
                                            DifficultyLevel.EASY -> Color(0xFF86EFAC)
                                            DifficultyLevel.NORMAL -> Color(0xFFFCD34D)
                                            DifficultyLevel.HARD -> Color(0xFFFCA5A5)
                                        }
                                    )
                                ) {
                                    Text(
                                        text = selectedDifficulty.badge,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (selectedDifficulty) {
                                            DifficultyLevel.EASY -> Color(0xFF15803D)
                                            DifficultyLevel.NORMAL -> Color(0xFFB45309)
                                            DifficultyLevel.HARD -> Color(0xFFB91C1C)
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                DifficultyLevel.values().forEach { level ->
                                    val isSelected = selectedDifficulty == level
                                    val activeBorderColor = when (level) {
                                        DifficultyLevel.EASY -> Color(0xFF16A34A)
                                        DifficultyLevel.NORMAL -> Color(0xFFD97706)
                                        DifficultyLevel.HARD -> Color(0xFFDC2626)
                                    }
                                    val activeBgColor = when (level) {
                                        DifficultyLevel.EASY -> Color(0xFFF0FDF4)
                                        DifficultyLevel.NORMAL -> Color(0xFFFFFBEB)
                                        DifficultyLevel.HARD -> Color(0xFFFEF2F2)
                                    }

                                    Surface(
                                        onClick = { selectedDifficulty = level },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) activeBgColor else Color(0xFFF8FAFC),
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) activeBorderColor else Color(0xFFE2E8F0)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = level.iconEmoji,
                                                fontSize = 20.sp,
                                                modifier = Modifier.padding(end = 10.dp)
                                            )

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = level.gujaratiLabel,
                                                        fontSize = 14.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                        color = if (isSelected) Color(0xFF0F172A) else Color(0xFF334155)
                                                    )
                                                    if (isSelected) {
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = activeBorderColor
                                                        ) {
                                                            Text(
                                                                text = "પસંદ કરેલ",
                                                                fontSize = 9.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = level.description,
                                                    fontSize = 11.5.sp,
                                                    color = Color(0xFF64748B)
                                                )
                                            }

                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { selectedDifficulty = level },
                                                colors = RadioButtonDefaults.colors(
                                                    selectedColor = activeBorderColor
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // --- 6. Exam Parameters (Marks, Custom Marks, Sections, Time, Type, Instructions) ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Tune, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "૬. પેપર પરિમાણો & વિભાગ નિયમો",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "કુલ ગુણ (Total Marks):",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PaperGeneratorRepository.markOptions) { mark ->
                                    val isSel = !isCustomMarks && totalMarks == mark
                                    Surface(
                                        onClick = {
                                            isCustomMarks = false
                                            totalMarks = mark
                                            validationError = null
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSel) Color(0xFF4F46E5) else Color(0xFFF1F5F9),
                                        border = BorderStroke(
                                            width = if (isSel) 1.5.dp else 1.dp,
                                            color = if (isSel) Color(0xFF4338CA) else Color(0xFFCBD5E1)
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$mark ગુણ",
                                                fontSize = 12.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSel) Color.White else Color(0xFF334155)
                                            )
                                        }
                                    }
                                }
                                item {
                                    Surface(
                                        onClick = {
                                            isCustomMarks = true
                                            validationError = null
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isCustomMarks) Color(0xFF4F46E5) else Color(0xFFF1F5F9),
                                        border = BorderStroke(
                                            width = if (isCustomMarks) 1.5.dp else 1.dp,
                                            color = if (isCustomMarks) Color(0xFF4338CA) else Color(0xFFCBD5E1)
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "✏️ અન્ય ગુણ",
                                                fontSize = 12.sp,
                                                fontWeight = if (isCustomMarks) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isCustomMarks) Color.White else Color(0xFF334155)
                                            )
                                        }
                                    }
                                }
                            }

                            if (isCustomMarks) {
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = customMarksInput,
                                    onValueChange = { raw ->
                                        if (raw.length <= 3 && raw.all { it.isDigit() }) {
                                            customMarksInput = raw
                                            validationError = null
                                        }
                                    },
                                    label = { Text("કસ્ટમ કુલ ગુણ લખો (૧૦ થી ૨૦૦)") },
                                    placeholder = { Text("દા.ત. 20, 30, 60") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("paper_gen_custom_marks_input"),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "પેપરમાં સામેલ કરવાના વિભાગો (Sections Format):",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = includeMcq,
                                        onClick = { toggleSectionGuard(includeMcq) { includeMcq = it } },
                                        label = { Text("MCQ (૧ ગુણ)", fontSize = 12.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = includeFillBlank,
                                        onClick = { toggleSectionGuard(includeFillBlank) { includeFillBlank = it } },
                                        label = { Text("ખાલી જગ્યા (૧ ગુણ)", fontSize = 12.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = includeShortAnswer,
                                        onClick = { toggleSectionGuard(includeShortAnswer) { includeShortAnswer = it } },
                                        label = { Text("ટૂંકા પ્રશ્નો (૨ ગુણ)", fontSize = 12.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = includeLongAnswer,
                                        onClick = { toggleSectionGuard(includeLongAnswer) { includeLongAnswer = it } },
                                        label = { Text("સવિસ્તર / દાખલા (૩ ગુણ)", fontSize = 12.sp) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "સમય અવધિ (Time Duration):",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PaperGeneratorRepository.timeOptions) { t ->
                                    val isSel = timeDuration == t
                                    Surface(
                                        onClick = { timeDuration = t },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSel) Color(0xFFF59E0B) else Color(0xFFFFFBEB),
                                        border = BorderStroke(
                                            width = if (isSel) 1.5.dp else 1.dp,
                                            color = if (isSel) Color(0xFFD97706) else Color(0xFFFDE68A)
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = t,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSel) Color.White else Color(0xFF92400E),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = selectedExamType,
                                onValueChange = {
                                    selectedExamType = it
                                    validationError = null
                                },
                                label = { Text("પરીક્ષાનું નામ / પ્રકાર (Exam Type) *") },
                                placeholder = { Text("દા.ત. વાર્ષિક પરીક્ષા, એકમ કસોટી") },
                                isError = selectedExamType.isBlank() && validationError != null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("paper_gen_exam_type_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = examDate,
                                onValueChange = { examDate = it },
                                label = { Text("તારીખ (Date)") },
                                placeholder = { Text("dd-mm-yyyy") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("paper_gen_date_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "કસ્ટમ પરીક્ષા સૂચનાઓ ઉમેરો",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF334155)
                                )
                                Switch(
                                    checked = useCustomInstructions,
                                    onCheckedChange = { useCustomInstructions = it }
                                )
                            }

                            if (useCustomInstructions) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = customInstructionsText,
                                    onValueChange = { customInstructionsText = it },
                                    label = { Text("દરેક લાઇનમાં એક સૂચના લખો") },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 3,
                                    maxLines = 5,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }
                }

                // --- 7. Live Strict Blueprint Preview Card ---
                if (previewBlueprint != null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                            border = BorderStroke(1.5.dp, Color(0xFF86EFAC))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "✅ લાઇવ પેપર બ્લુપ્રિન્ટ ચકાસણી",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        color = Color(0xFF166534)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF16A34A)
                                    ) {
                                        Text(
                                            text = "કુલ: ${previewBlueprint.computedMarks} ગુણ",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "$selectedStandard • $selectedSubjectName • ${selectedDifficulty.gujaratiLabel}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF15803D)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val parts = buildList {
                                    if (previewBlueprint.mcqCount > 0) add("MCQ: ${previewBlueprint.mcqCount}×1=${previewBlueprint.mcqCount}")
                                    if (previewBlueprint.fillCount > 0) add("ખાલી જગ્યા: ${previewBlueprint.fillCount}×1=${previewBlueprint.fillCount}")
                                    if (previewBlueprint.shortCount > 0) add("ટૂંકા: ${previewBlueprint.shortCount}×2=${previewBlueprint.shortCount * 2}")
                                    if (previewBlueprint.longCount > 0) add("સવિસ્તર: ${previewBlueprint.longCount}×3=${previewBlueprint.longCount * 3}")
                                }
                                Text(
                                    text = parts.joinToString("  |  "),
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF166534),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }

                // --- Inline Validation Error Banner ---
                if (validationError != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFEF2F2),
                            border = BorderStroke(1.5.dp, Color(0xFFFCA5A5)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFDC2626))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = validationError.orEmpty(),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF991B1B)
                                )
                            }
                        }
                    }
                }

                // --- Generate Action Button ---
                item {
                    val genInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            val hasValidChapters = if (isManualChaptersOverride) {
                                chapters.isNotBlank() && chapters.trim() != "કોઈ પ્રકરણ પસંદ નથી"
                            } else {
                                subjectChapters.isEmpty() || selectedChapterIds.isNotEmpty()
                            }

                            val errMsg = when {
                                schoolName.isBlank() -> "કૃપા કરીને શાળાનું નામ દાખલ કરો."
                                selectedExamType.isBlank() -> "કૃપા કરીને પરીક્ષાનું નામ / પ્રકાર દાખલ કરો."
                                !hasValidChapters -> "કૃપા કરીને ઓછામાં ઓછું ૧ પ્રકરણ પસંદ કરો."
                                effectiveTotalMarks !in 10..200 -> "કૃપા કરીને કુલ ગુણ ૧૦ થી ૨૦૦ ની વચ્ચે પસંદ કરો."
                                else -> null
                            }

                            if (errMsg != null) {
                                validationError = errMsg
                                Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val customInstrList = if (useCustomInstructions) {
                                customInstructionsText.lines().map { it.trim() }.filter { it.isNotBlank() }
                            } else {
                                null
                            }

                            val paper = PaperGeneratorRepository.generatePaper(
                                schoolName = schoolName,
                                cityTown = cityTown,
                                examTitle = selectedExamType,
                                standard = selectedStandard,
                                subjectName = selectedSubjectName,
                                chapters = chapters,
                                examDate = examDate,
                                timeDuration = timeDuration,
                                totalMarks = effectiveTotalMarks,
                                difficulty = selectedDifficulty,
                                selectedChapterIds = if (isManualChaptersOverride) emptyList() else selectedChapterIds.toList(),
                                includeMcq = includeMcq,
                                includeFillBlank = includeFillBlank,
                                includeShortAnswer = includeShortAnswer,
                                includeLongAnswer = includeLongAnswer,
                                customInstructions = customInstrList
                            )
                            savedHistory = PaperHistoryStore.savePaper(context, paper)
                            onPaperGenerated(paper)
                        },
                        interactionSource = genInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .pressBounceScale(genInteraction)
                            .testTag("generate_paper_action_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4F46E5)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        AnimatedAppIcon(
                            imageVector = Icons.Default.AutoFixHigh,
                            contentDescription = null,
                            tint = Color.White,
                            animStyle = IconAnimStyle.WIGGLE,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "પ્રશ્નપત્ર તૈયાર કરો (Generate Paper) 📄✨",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // --- 8. Saved Papers History ---
                if (savedHistory.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("paper_history_card"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "🗂 સાચવેલા પ્રશ્નપત્રોનો ઇતિહાસ (${savedHistory.size})",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                savedHistory.forEach { entry ->
                                    val p = entry.paper
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${p.examTitle} • ${p.subject}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = "${p.standard} • ${p.totalMarks} ગુણ • ${p.examDate}",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            TextButton(
                                                onClick = { onPaperGenerated(p) },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("paper_history_open_${p.id}")
                                            ) {
                                                Text("ખોલો", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                            IconButton(
                                                onClick = { savedHistory = PaperHistoryStore.deletePaper(context, p.id) },
                                                modifier = Modifier.testTag("paper_history_del_${p.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "પેપર કાઢો",
                                                    tint = Color(0xFFDC2626),
                                                    modifier = Modifier.size(18.dp)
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
