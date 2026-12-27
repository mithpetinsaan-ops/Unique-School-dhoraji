package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai3d.Ai3dAudioComfortPrefs
import com.example.ai3d.Ai3dBookmark
import com.example.ai3d.Ai3dConceptKnowledge
import com.example.ai3d.Ai3dCourseMode
import com.example.ai3d.Ai3dCoursePreferences
import com.example.ai3d.Ai3dLastWatchedState
import com.example.ai3d.Ai3dLessonScriptEngine
import com.example.ai3d.Ai3dServerSettings
import com.example.ai3d.Ai3dVideoExporter
import com.example.ai3d.FullChapterCourseBuilder
import com.example.ai3d.GujaratiTtsController
import com.example.data.database.Ai3dLessonRecord
import com.example.data.model.StudyRepository
import com.example.data.model.TeacherGender
import com.example.data.model.VideoVisualStyle
import com.example.ui.components.Ai3dAudioComfortCard
import com.example.ui.components.Ai3dAudioSetupDialog
import com.example.ui.components.Ai3dBookmarksPanel
import com.example.ui.components.Ai3dCourseCompletionSheet
import com.example.ui.components.Ai3dFullCoursePanel
import com.example.ui.components.Ai3dQuickQuizCard
import com.example.ui.components.Ai3dStorageManagerDialog
import com.example.ui.components.Interactive3DClassroomStage
import com.example.ui.components.Media3LessonVideoPlayer
import com.example.ui.theme.*
import com.example.ui.viewmodel.Ai3dGenerationUiState
import com.example.ui.viewmodel.SarthiViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Ai3dLearningScreen(
    initialStandard: String,
    viewModel: SarthiViewModel,
    onBack: () -> Unit,
    initialSubjectId: String? = null,
    initialChapterId: String? = null,
    initialCourseModeId: String? = null,
    initialEpisodeIndex: Int = 0,
    initialOpenMcq: Boolean = false
) {
    val context = LocalContext.current
    val ai3dState by viewModel.ai3dUiState.collectAsStateWithLifecycle()
    val savedLessons by viewModel.savedAi3dLessons.collectAsStateWithLifecycle()
    val serverSettings by viewModel.ai3dServerSettings.collectAsStateWithLifecycle()

    var chosenStandard by remember(initialStandard) { mutableStateOf(initialStandard) }
    val subjectsForStd = remember(chosenStandard) { StudyRepository.getSubjectsForStandard(chosenStandard) }
    var chosenSubject by remember(chosenStandard, initialSubjectId) {
        val preferred = initialSubjectId?.let { id -> subjectsForStd.find { it.id == id } }
        mutableStateOf(preferred ?: subjectsForStd.first())
    }
    var chosenChapter by remember(chosenSubject, initialChapterId) {
        val preferred = initialChapterId?.let { id -> chosenSubject.chapters.find { it.id == id } }
        mutableStateOf(preferred ?: chosenSubject.chapters.first())
    }
    var chosenTeacher by remember { mutableStateOf(TeacherGender.BOY) }
    var chosenStyle by remember { mutableStateOf(VideoVisualStyle.STORYBOOK_REEL_9_16) }
    var chosenCourseMode by remember(initialCourseModeId) {
        val resolved = initialCourseModeId?.let { id -> Ai3dCourseMode.entries.find { it.id == id } }
        mutableStateOf(resolved ?: Ai3dCourseMode.QUICK_REEL)
    }

    var subtitlesEnabled by remember { mutableStateOf(true) }
    var voiceEnabled by remember { mutableStateOf(true) }
    var watchMp4Mode by remember(initialCourseModeId) {
        mutableStateOf(initialCourseModeId == null || initialCourseModeId == Ai3dCourseMode.QUICK_REEL.id)
    }
    var replayToken by remember { mutableIntStateOf(0) }
    var showServerDialog by remember { mutableStateOf(false) }
    var showAudioSetupDialog by remember { mutableStateOf(false) }
    var showStorageDialog by remember { mutableStateOf(false) }
    var mp4ScanToken by remember { mutableIntStateOf(0) }
    var showQuickQuiz by remember { mutableStateOf(false) }
    var showFullChapterMcq by remember(initialOpenMcq) { mutableStateOf(initialOpenMcq) }
    var showCompletionSheet by remember { mutableStateOf(false) }
    var showTheaterMode by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val sharedTts = remember { GujaratiTtsController(context) }
    DisposableEffect(sharedTts) {
        onDispose { sharedTts.shutdown() }
    }

    var completedEpisodeKeys by remember {
        mutableStateOf(Ai3dCoursePreferences.loadCompletedKeys(context))
    }
    var resumePositions by remember {
        mutableStateOf(Ai3dCoursePreferences.loadResumePositions(context))
    }
    var courseBookmarks by remember {
        mutableStateOf(Ai3dCoursePreferences.loadBookmarks(context))
    }
    var mcqBestScores by remember {
        mutableStateOf(Ai3dCoursePreferences.loadChapterMcqBestScores(context))
    }
    var audioComfort by remember {
        mutableStateOf(Ai3dCoursePreferences.loadAudioComfortPrefs(context))
    }
    var liveTeacherOverride by remember { mutableStateOf<TeacherGender?>(null) }
    var currentEpisodeElapsedSec by remember { mutableIntStateOf(0) }
    var seekRequestToken by remember { mutableIntStateOf(0) }
    var seekTargetSec by remember { mutableFloatStateOf(0f) }

    fun updateAudioComfort(updated: Ai3dAudioComfortPrefs) {
        audioComfort = updated
        Ai3dCoursePreferences.saveAudioComfortPrefs(context, updated)
    }

    fun markEpisodeCompleted(episodeKey: String) {
        Ai3dCoursePreferences.recordStudyActivity(context)
        if (episodeKey in completedEpisodeKeys) return
        val updated = completedEpisodeKeys + episodeKey
        completedEpisodeKeys = updated
        Ai3dCoursePreferences.saveCompletedKeys(context, updated)
        // Clear saved resume position once episode finishes
        resumePositions = Ai3dCoursePreferences.saveResumePosition(context, episodeKey, 0, resumePositions)
    }

    val fullCoursePlan = remember(chosenStandard, chosenSubject.id, chosenChapter.id, chosenTeacher, chosenStyle, chosenCourseMode) {
        if (chosenCourseMode == Ai3dCourseMode.QUICK_REEL) {
            null
        } else {
            FullChapterCourseBuilder.buildFullChapterCourse(
                standard = chosenStandard,
                subject = chosenSubject,
                chapter = chosenChapter,
                teacherGender = chosenTeacher,
                videoStyle = chosenStyle,
                mode = chosenCourseMode
            )
        }
    }
    var initialEpApplied by remember(initialSubjectId, initialChapterId, initialEpisodeIndex) { mutableStateOf(false) }
    var activeEpisodeIndex by remember(fullCoursePlan?.courseKey) {
        val startIdx = if (!initialEpApplied && fullCoursePlan != null && initialEpisodeIndex in fullCoursePlan.episodes.indices) {
            initialEpApplied = true
            initialEpisodeIndex
        } else 0
        mutableIntStateOf(startIdx)
    }
    var autoPlayNext by remember { mutableStateOf(true) }
    var exportedMp4Keys by remember(fullCoursePlan?.courseKey) { mutableStateOf(emptySet<String>()) }
    var batchExportJob by remember { mutableStateOf<Job?>(null) }
    var isBatchExporting by remember { mutableStateOf(false) }
    var batchExportLabel by remember { mutableStateOf("") }
    var batchExportPercent by remember { mutableIntStateOf(0) }

    fun cancelBatchExport() {
        batchExportJob?.cancel()
        batchExportJob = null
        isBatchExporting = false
        batchExportLabel = ""
        batchExportPercent = 0
    }

    DisposableEffect(Unit) {
        onDispose {
            batchExportJob?.cancel()
        }
    }

    LaunchedEffect(fullCoursePlan?.courseKey, mp4ScanToken) {
        val plan = fullCoursePlan ?: return@LaunchedEffect
        val found = withContext(Dispatchers.IO) {
            val dir = Ai3dVideoExporter.getVideoDirectory(context)
            plan.episodes.mapNotNull { ep ->
                val f = File(dir, Ai3dVideoExporter.sanitizeFileName(ep.episodeKey))
                if (f.exists() && f.length() > 1024L) ep.episodeKey else null
            }.toSet()
        }
        exportedMp4Keys = found
    }

    val currentCourseEpisode = fullCoursePlan?.episodes?.getOrNull(activeEpisodeIndex)
    val activeEpisodeTeacher = liveTeacherOverride ?: currentCourseEpisode?.let { TeacherGender.fromId(it.lessonPlan.teacherGender) } ?: chosenTeacher
    val currentEpisodeMp4File = remember(currentCourseEpisode?.episodeKey, exportedMp4Keys) {
        val ep = currentCourseEpisode ?: return@remember null
        val file = File(Ai3dVideoExporter.getVideoDirectory(context), Ai3dVideoExporter.sanitizeFileName(ep.episodeKey))
        if (file.exists() && file.length() > 1024L) file else null
    }
    LaunchedEffect(currentCourseEpisode?.episodeKey) {
        liveTeacherOverride = null
        val savedSec = currentCourseEpisode?.let { resumePositions[it.episodeKey] } ?: 0
        currentEpisodeElapsedSec = savedSec
        if (currentCourseEpisode != null) {
            Ai3dCoursePreferences.saveLastWatched(
                context,
                Ai3dLastWatchedState(
                    standard = chosenStandard,
                    subjectId = chosenSubject.id,
                    chapterId = chosenChapter.id,
                    chapterTitle = chosenChapter.title,
                    courseModeId = chosenCourseMode.id,
                    episodeIndex = activeEpisodeIndex,
                    positionSec = savedSec,
                    teacherId = activeEpisodeTeacher.id
                )
            )
        }
    }

    fun startCourseBatchExport(singleEpisodeOnly: Boolean = false) {
        val plan = fullCoursePlan ?: return
        if (isBatchExporting) return
        val queue = if (singleEpisodeOnly) {
            listOfNotNull(plan.episodes.getOrNull(activeEpisodeIndex))
        } else {
            plan.episodes.filter { it.episodeKey !in exportedMp4Keys }
        }
        if (queue.isEmpty()) return

        isBatchExporting = true
        batchExportPercent = 0
        batchExportLabel = "ઓફલાઇન MP4 તૈયાર થઈ રહ્યું છે..."
        batchExportJob = coroutineScope.launch {
            try {
                queue.forEachIndexed { qIdx, ep ->
                    if (!isActive) return@launch
                    val existing = File(
                        Ai3dVideoExporter.getVideoDirectory(context),
                        Ai3dVideoExporter.sanitizeFileName(ep.episodeKey)
                    )
                    if (existing.exists() && existing.length() > 1024L) {
                        exportedMp4Keys = exportedMp4Keys + ep.episodeKey
                        return@forEachIndexed
                    }
                    batchExportLabel = "ભાગ ${ep.episodeIndex + 1}/${plan.episodes.size}: ${ep.titleGujarati.take(22)}"
                    val result = Ai3dVideoExporter.exportLessonToMp4(
                        context = context,
                        plan = ep.lessonPlan,
                        ttsController = sharedTts,
                        includeSubtitlesInVideo = subtitlesEnabled,
                        includeVoiceAndMusic = voiceEnabled,
                        onProgress = { pct, stage ->
                            val overall = (((qIdx + (pct / 100f)) / queue.size) * 100f).toInt().coerceIn(0, 100)
                            batchExportPercent = overall
                            batchExportLabel = "ભાગ ${ep.episodeIndex + 1}/${plan.episodes.size} ($pct%) • ${stage.take(24)}"
                        }
                    )
                    if (result != null && result.videoFile.exists() && result.videoFile.length() > 1024L) {
                        exportedMp4Keys = exportedMp4Keys + ep.episodeKey
                    }
                }
            } finally {
                isBatchExporting = false
                batchExportJob = null
                batchExportLabel = ""
                batchExportPercent = 0
            }
        }
    }

    val matchedConcept = remember(chosenSubject.id, chosenChapter.id) {
        val sampleText = chosenChapter.topics.joinToString(" ") { "${it.name} ${it.content.take(180)}" }
        Ai3dLessonScriptEngine.selectConceptForChapter(
            subjectName = chosenSubject.name,
            subjectId = chosenSubject.id,
            chapterTitle = chosenChapter.title,
            chapterText = sampleText
        )
    }
    val matchedWorld = remember(chosenSubject.id, chosenChapter.id) {
        val sampleText = chosenChapter.topics.joinToString(" ") { "${it.name} ${it.content.take(180)}" }
        Ai3dLessonScriptEngine.selectWorldAndHeroProp(
            subjectName = chosenSubject.name,
            subjectId = chosenSubject.id,
            chapterTitle = chosenChapter.title,
            chapterText = sampleText
        ).first
    }

    LaunchedEffect(chosenStandard) {
        val list = StudyRepository.getSubjectsForStandard(chosenStandard)
        if (list.none { it.id == chosenSubject.id }) {
            chosenSubject = list.first()
        }
    }

    LaunchedEffect(chosenSubject) {
        if (chosenSubject.chapters.none { it.id == chosenChapter.id }) {
            chosenChapter = chosenSubject.chapters.first()
        }
    }

    LaunchedEffect(chosenStandard, chosenSubject.id, chosenChapter.id, chosenTeacher, chosenStyle, chosenCourseMode) {
        if (chosenCourseMode == Ai3dCourseMode.QUICK_REEL) {
            viewModel.checkCachedLessonForSelection(
                standard = chosenStandard,
                subjectId = chosenSubject.id,
                chapterId = chosenChapter.id,
                teacherGender = chosenTeacher,
                videoStyle = chosenStyle
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "🎬 AI 3D Learning",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "GSEB ધોરણ ૧–૧૨ • ૩D શિક્ષક અને એનિમેટેડ પાઠ",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF475569)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ai3d_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "પાછા જાઓ")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showStorageDialog = true },
                        modifier = Modifier.testTag("ai3d_storage_top_btn")
                    ) {
                        Icon(Icons.Default.Storage, contentDescription = "ઓફલાઇન MP4 સ્ટોરેજ", tint = Color(0xFF0F766E))
                    }
                    IconButton(
                        onClick = { showAudioSetupDialog = true },
                        modifier = Modifier.testTag("ai3d_audio_setup_top_btn")
                    ) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = "અવાજ અને TTS સેટઅપ", tint = Color(0xFF4F46E5))
                    }
                    IconButton(
                        onClick = { showServerDialog = true },
                        modifier = Modifier.testTag("ai3d_server_settings_button")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Ollama / Blender સર્વર સેટિંગ્સ")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Studio Intro Banner
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFEEF2FF), Color(0xFFE0F2FE), Color(0xFFF5F3FF))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MovieCreation, contentDescription = null, tint = Color(0xFF4338CA))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ગુજરાતી ૩D ક્લાસરૂમ સ્ટુડિયો",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1E1B4B)
                                )
                            }
                            Text(
                                text = "ધોરણ, વિષય, પ્રકરણ અને Boy/Girl 3D શિક્ષક પસંદ કરો — એપ પાઠ્યપુસ્તકના પ્રમાણિત મુદ્દાઓમાંથી ગુજરાતી અવાજ, સબટાઇટલ અને 3D મોડેલ સાથે MP4 વિડિયો બનાવે છે.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF334155),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // 2. Standard, Subject & Chapter Selectors
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("૧. ધોરણ પસંદ કરો (Standard 1–12)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(StudyRepository.allStandards) { std ->
                                val selected = std == chosenStandard
                                FilterChip(
                                    selected = selected,
                                    onClick = { chosenStandard = std },
                                    label = { Text(std, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ai3d_std_chip_$std")
                                )
                            }
                        }

                        Text("૨. વિષય પસંદ કરો (Subject)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(subjectsForStd, key = { it.id }) { sub ->
                                val selected = sub.id == chosenSubject.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { chosenSubject = sub },
                                    label = { Text(sub.name, fontWeight = FontWeight.SemiBold) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ai3d_subject_chip_${sub.id}")
                                )
                            }
                        }

                        Text("૩. પ્રકરણ પસંદ કરો (Chapter)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                        var chapterDropdownExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = chapterDropdownExpanded,
                            onExpandedChange = { chapterDropdownExpanded = !chapterDropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = chosenChapter.title,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("પ્રકરણ (${chosenSubject.chapters.size} ઉપલબ્ધ)") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = chapterDropdownExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                                    .testTag("ai3d_chapter_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = chapterDropdownExpanded,
                                onDismissRequest = { chapterDropdownExpanded = false }
                            ) {
                                chosenSubject.chapters.forEach { ch ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = ch.title,
                                                fontWeight = if (ch.id == chosenChapter.id) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            chosenChapter = ch
                                            chapterDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Verified GSEB & 3D Concept Match Badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LightMintBg,
                            border = BorderStroke(1.dp, LightMintBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ViewInAr, contentDescription = null, tint = LightMintText, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "પસંદ થયેલ 3D કોન્સેપ્ટ: ${matchedConcept.gujaratiTitle}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LightMintText
                                    )
                                    Text(
                                        text = "પ્રમાણિત પાઠ્યપુસ્તક મુદ્દાઓ: ${chosenChapter.topics.size} • થીમ: ${matchedWorld.gujaratiLabel}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF166534)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Boy Teacher / Girl Teacher Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "૪. ૩D શિક્ષક પસંદ કરો (Boy Teacher / Girl Teacher)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF0F172A)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TeacherGender.entries.forEach { gender ->
                            val selected = chosenTeacher == gender
                            val bg = if (selected) {
                                if (gender == TeacherGender.BOY) Color(0xFFE0F2FE) else Color(0xFFFCE7F3)
                            } else Color.White
                            val border = if (selected) {
                                if (gender == TeacherGender.BOY) Color(0xFF0284C7) else Color(0xFFDB2777)
                            } else Color(0xFFE2E8F0)

                            Card(
                                onClick = { chosenTeacher = gender },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = bg),
                                border = BorderStroke(if (selected) 2.dp else 1.dp, border),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 84.dp)
                                    .testTag("ai3d_teacher_${gender.id.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = gender.badgeEmoji, fontSize = 28.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = gender.gujaratiName,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = gender.roleLabel,
                                            fontSize = 11.sp,
                                            color = Color(0xFF475569)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "૫. વિડિયો સ્ટાઇલ પસંદ કરો (Video Format)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF0F172A)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VideoVisualStyle.entries.forEach { style ->
                            val selected = chosenStyle == style
                            FilterChip(
                                selected = selected,
                                onClick = { chosenStyle = style },
                                label = {
                                    Text(
                                        text = "${style.badgeEmoji} ${style.gujaratiLabel}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("ai3d_style_${style.id}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "૬. પાઠની લંબાઈ પસંદ કરો (Course Build-Up Mode)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF0F172A)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(Ai3dCourseMode.entries) { mode ->
                            val selected = chosenCourseMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (chosenCourseMode != mode) {
                                        cancelBatchExport()
                                        chosenCourseMode = mode
                                        watchMp4Mode = mode == Ai3dCourseMode.QUICK_REEL
                                    }
                                },
                                label = {
                                    Text(
                                        text = "${mode.badgeEmoji} ${mode.gujaratiLabel}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF312E81),
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ai3d_course_mode_${mode.id}")
                            )
                        }
                    }
                    if (fullCoursePlan != null) {
                        Text(
                            text = "કુલ અંદાજિત સમય: ${FullChapterCourseBuilder.formatDurationGujarati(fullCoursePlan.totalDurationSeconds)} • ${fullCoursePlan.episodes.size} ભાગ • 100% પાઠ્યપુસ્તક કવરેજ",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF3730A3)
                        )
                    }
                }
            }

            // 4. Generate Lesson / Watch 3D Video / Voice & Subtitles Toggles
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val isBusy = ai3dState is Ai3dGenerationUiState.Generating
                        val readyState = ai3dState as? Ai3dGenerationUiState.Ready

                        if (fullCoursePlan != null && currentCourseEpisode != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        showQuickQuiz = false
                                        replayToken += 1
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF312E81)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("ai3d_course_play_current_btn")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ભાગ ${currentCourseEpisode.episodeIndex + 1} ચલાવો",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1
                                    )
                                }

                                FilledTonalButton(
                                    onClick = { startCourseBatchExport(singleEpisodeOnly = true) },
                                    enabled = !isBatchExporting && currentEpisodeMp4File == null,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("ai3d_course_export_current_btn")
                                ) {
                                    Icon(
                                        imageVector = if (currentEpisodeMp4File != null) Icons.Default.CheckCircle else Icons.Default.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (currentEpisodeMp4File != null) "MP4 સેવ છે" else "આ ભાગ MP4",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.generateOrLoad3dLesson(
                                            context = context,
                                            standard = chosenStandard,
                                            subject = chosenSubject,
                                            chapter = chosenChapter,
                                            teacherGender = chosenTeacher,
                                            forceRegenerate = readyState != null,
                                            includeSubtitlesInVideo = subtitlesEnabled,
                                            includeVoiceAndMusic = voiceEnabled,
                                            prewarmedTts = sharedTts,
                                            videoStyle = chosenStyle
                                        )
                                    },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("ai3d_generate_lesson_btn")
                                ) {
                                    Icon(
                                        imageVector = if (readyState != null) Icons.Default.AutoAwesome else Icons.Default.VideoCall,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (readyState != null) "નવી 3D ફિલ્મ બનાવો" else "🎬 3D ફિલ્મ બનાવો",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                if (readyState != null) {
                                    FilledTonalButton(
                                        onClick = {
                                            watchMp4Mode = readyState.localVideoFile != null
                                            replayToken += 1
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 50.dp)
                                            .testTag("ai3d_watch_video_btn")
                                    ) {
                                        Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Watch 3D Film", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }

                        // Gujarati Subtitles ON/OFF, Voice ON/OFF, Replay Video
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = subtitlesEnabled,
                                onClick = { subtitlesEnabled = !subtitlesEnabled },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Subtitles,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (subtitlesEnabled) "સબટાઇટલ ON" else "સબટાઇટલ OFF",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("ai3d_subtitles_toggle")
                            )

                            FilterChip(
                                selected = voiceEnabled,
                                onClick = { voiceEnabled = !voiceEnabled },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (voiceEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (voiceEnabled) "અવાજ ON" else "અવાજ OFF",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("ai3d_voice_toggle")
                            )

                            OutlinedButton(
                                onClick = { replayToken += 1 },
                                enabled = readyState != null || currentCourseEpisode != null,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ai3d_replay_btn")
                            ) {
                                Icon(Icons.Default.Replay, contentDescription = "ફરી ચલાવો", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Replay", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Collapsible Audio Comfort Controls (Speed, BGM Volume, Calm Pauses, Audio-Only Mode)
                        Ai3dAudioComfortCard(
                            comfort = audioComfort,
                            onChange = { updateAudioComfort(it) }
                        )
                    }
                }
            }

            // 5. Progress / Error / Active Player Section (Course Mode vs Quick Reel)
            item {
                if (fullCoursePlan != null && currentCourseEpisode != null) {
                    val activeEpPlan = currentCourseEpisode.lessonPlan
                    val hasEpMp4 = currentEpisodeMp4File != null
                    val useEpMp4Now = watchMp4Mode && hasEpMp4

                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, Color(0xFF818CF8)),
                            modifier = Modifier.fillMaxWidth()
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "ભાગ ${currentCourseEpisode.episodeIndex + 1}/${fullCoursePlan.episodes.size}: ${currentCourseEpisode.titleGujarati}",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF0F172A),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${currentCourseEpisode.kindLabel} • ${FullChapterCourseBuilder.formatDurationGujarati(currentCourseEpisode.durationSeconds)} • ${if (hasEpMp4) "ઓફલાઇન MP4 ઉપલબ્ધ" else "Instant Live 3D"}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF3730A3),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { showTheaterMode = true },
                                            modifier = Modifier.testTag("ai3d_course_theater_btn")
                                        ) {
                                            Icon(Icons.Default.Fullscreen, contentDescription = "મોટી સ્ક્રીન થિયેટર મોડ", tint = Color(0xFF4F46E5))
                                        }
                                        if (hasEpMp4 && currentEpisodeMp4File != null) {
                                            IconButton(
                                                onClick = {
                                                    viewModel.shareAi3dVideo(context, currentEpisodeMp4File, activeEpPlan.chapterTitle)
                                                },
                                                modifier = Modifier.testTag("ai3d_course_share_mp4_btn")
                                            ) {
                                                Icon(Icons.Default.Share, contentDescription = "ભાગ MP4 શેર કરો", tint = Color(0xFF4F46E5))
                                            }
                                        }
                                    }
                                }

                                if (hasEpMp4) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilterChip(
                                            selected = useEpMp4Now,
                                            onClick = { watchMp4Mode = true },
                                            label = { Text("🎬 MP4 વિડિયો", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("ai3d_course_mode_mp4")
                                        )
                                        FilterChip(
                                            selected = !useEpMp4Now,
                                            onClick = { watchMp4Mode = false },
                                            label = { Text("🏫 Live 3D સ્ટેજ", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("ai3d_course_mode_live")
                                        )
                                    }
                                }

                                val onEpisodeFinished: () -> Unit = {
                                    markEpisodeCompleted(currentCourseEpisode.episodeKey)
                                    val allNowDone = fullCoursePlan.episodes.all {
                                        it.episodeKey == currentCourseEpisode.episodeKey || it.episodeKey in completedEpisodeKeys
                                    }
                                    if (autoPlayNext && activeEpisodeIndex + 1 < fullCoursePlan.episodes.size) {
                                        activeEpisodeIndex += 1
                                        showQuickQuiz = false
                                        showFullChapterMcq = false
                                        replayToken += 1
                                    } else if (allNowDone) {
                                        showCompletionSheet = true
                                    } else {
                                        showQuickQuiz = true
                                    }
                                }

                                val savedResumeSec = remember(currentCourseEpisode.episodeKey) {
                                    resumePositions[currentCourseEpisode.episodeKey] ?: 0
                                }
                                if (savedResumeSec > 3 && currentEpisodeElapsedSec <= savedResumeSec + 2) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFEEF2FF),
                                        border = BorderStroke(1.dp, Color(0xFFA5B4FC)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ai3d_resume_banner")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "⏱ ${Ai3dCoursePreferences.formatClock(savedResumeSec)} થી ચાલુ રાખી શકાય",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF312E81)
                                            )
                                            TextButton(
                                                onClick = {
                                                    seekTargetSec = savedResumeSec.toFloat()
                                                    seekRequestToken += 1
                                                },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("ai3d_resume_now_btn")
                                            ) {
                                                Text("ચાલુ રાખો", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }
                                }

                                val onEpProgressTick: (Float, Float) -> Unit = { elapsed, total ->
                                    val secInt = elapsed.toInt()
                                    currentEpisodeElapsedSec = secInt
                                    if (secInt > 3 && secInt % 3 == 0 && elapsed < total - 2f) {
                                        resumePositions = Ai3dCoursePreferences.saveResumePosition(
                                            context = context,
                                            episodeKey = currentCourseEpisode.episodeKey,
                                            positionSeconds = secInt,
                                            currentMap = resumePositions
                                        )
                                        Ai3dCoursePreferences.saveLastWatched(
                                            context,
                                            Ai3dLastWatchedState(
                                                standard = chosenStandard,
                                                subjectId = chosenSubject.id,
                                                chapterId = chosenChapter.id,
                                                chapterTitle = chosenChapter.title,
                                                courseModeId = chosenCourseMode.id,
                                                episodeIndex = activeEpisodeIndex,
                                                positionSec = secInt,
                                                teacherId = activeEpisodeTeacher.id
                                            )
                                        )
                                    }
                                }

                                if (!showTheaterMode) {
                                    if (useEpMp4Now && currentEpisodeMp4File != null) {
                                        Media3LessonVideoPlayer(
                                            videoFile = currentEpisodeMp4File,
                                            plan = activeEpPlan,
                                            voiceEnabled = voiceEnabled,
                                            subtitlesEnabled = subtitlesEnabled,
                                            replayToken = replayToken,
                                            sharedTtsController = sharedTts,
                                            playbackSpeed = audioComfort.playbackSpeed,
                                            bgmVolume = audioComfort.bgmVolume,
                                            initialPositionSec = savedResumeSec.toFloat(),
                                            seekRequestToken = seekRequestToken,
                                            seekTargetSec = seekTargetSec,
                                            onProgressTick = onEpProgressTick,
                                            onOpenAudioSetup = { showAudioSetupDialog = true },
                                            onLessonEnded = onEpisodeFinished
                                        )
                                    } else {
                                        Interactive3DClassroomStage(
                                            plan = activeEpPlan,
                                            teacherGender = activeEpisodeTeacher,
                                            subtitlesEnabled = subtitlesEnabled,
                                            voiceEnabled = voiceEnabled,
                                            replayToken = replayToken,
                                            sharedTtsController = sharedTts,
                                            playbackSpeed = audioComfort.playbackSpeed,
                                            bgmVolume = audioComfort.bgmVolume,
                                            calmPausesEnabled = audioComfort.calmPausesEnabled,
                                            audioOnlyMode = audioComfort.audioOnlyMode,
                                            initialPositionSec = savedResumeSec.toFloat(),
                                            seekRequestToken = seekRequestToken,
                                            seekTargetSec = seekTargetSec,
                                            onProgressTick = onEpProgressTick,
                                            onSwitchTeacherGender = { next -> liveTeacherOverride = next },
                                            onToggleAudioOnlyMode = {
                                                updateAudioComfort(audioComfort.copy(audioOnlyMode = !audioComfort.audioOnlyMode))
                                            },
                                            onOpenAudioSetup = { showAudioSetupDialog = true },
                                            onLessonEnded = onEpisodeFinished
                                        )
                                    }
                                }

                                // Prev / Next Episode Controls
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            if (activeEpisodeIndex > 0) {
                                                activeEpisodeIndex -= 1
                                                showQuickQuiz = false
                                                showFullChapterMcq = false
                                                replayToken += 1
                                            }
                                        },
                                        enabled = activeEpisodeIndex > 0,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("ai3d_course_prev_ep_btn")
                                    ) {
                                        Icon(Icons.Default.SkipPrevious, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("પાછલો ભાગ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = {
                                            markEpisodeCompleted(currentCourseEpisode.episodeKey)
                                            if (activeEpisodeIndex + 1 < fullCoursePlan.episodes.size) {
                                                activeEpisodeIndex += 1
                                                showQuickQuiz = false
                                                showFullChapterMcq = false
                                                replayToken += 1
                                            } else {
                                                showCompletionSheet = true
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("ai3d_course_next_ep_btn")
                                    ) {
                                        Text(
                                            text = if (activeEpisodeIndex + 1 < fullCoursePlan.episodes.size) "આગલો ભાગ" else "માસ્ટરી બેજ",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = if (activeEpisodeIndex + 1 < fullCoursePlan.episodes.size) Icons.Default.SkipNext else Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // Timestamped Bookmarks & Personal Notes per Episode
                                val epBookmarks = remember(courseBookmarks, currentCourseEpisode.episodeKey) {
                                    courseBookmarks
                                        .filter { it.episodeKey == currentCourseEpisode.episodeKey }
                                        .sortedBy { it.timestampSeconds }
                                }
                                Ai3dBookmarksPanel(
                                    episodeTitle = currentCourseEpisode.titleGujarati,
                                    currentTimestampSec = currentEpisodeElapsedSec,
                                    bookmarksForEpisode = epBookmarks,
                                    onAddBookmark = { ts, note ->
                                        val updated = courseBookmarks + Ai3dBookmark(
                                            episodeKey = currentCourseEpisode.episodeKey,
                                            episodeIndex = currentCourseEpisode.episodeIndex,
                                            timestampSeconds = ts,
                                            noteText = note,
                                            subjectId = chosenSubject.id,
                                            chapterId = chosenChapter.id,
                                            chapterTitle = chosenChapter.title,
                                            courseModeId = chosenCourseMode.id
                                        )
                                        courseBookmarks = updated
                                        Ai3dCoursePreferences.saveBookmarks(context, updated)
                                    },
                                    onJumpToTimestamp = { ts ->
                                        seekTargetSec = ts.toFloat()
                                        seekRequestToken += 1
                                    },
                                    onDeleteBookmark = { bmId ->
                                        val updated = courseBookmarks.filterNot { it.id == bmId }
                                        courseBookmarks = updated
                                        Ai3dCoursePreferences.saveBookmarks(context, updated)
                                    }
                                )

                                // Chapter Readiness Meter before Board Exams
                                val epDoneForCourse = remember(fullCoursePlan.episodes, completedEpisodeKeys) {
                                    fullCoursePlan.episodes.count { it.episodeKey in completedEpisodeKeys }
                                }
                                val chapterBestMcq = mcqBestScores[chosenChapter.id] ?: mcqBestScores[fullCoursePlan.courseKey] ?: 0
                                val readinessPct = Ai3dCoursePreferences.computeReadinessPercent(
                                    completedEpisodes = epDoneForCourse,
                                    totalEpisodes = fullCoursePlan.episodes.size,
                                    bestMcqPercent = chapterBestMcq
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (readinessPct >= 80) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, if (readinessPct >= 80) Color(0xFF6EE7B7) else Color(0xFFE2E8F0)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai3d_chapter_readiness_meter")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "બોર્ડ તૈયારી સ્કોર (Readiness)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1E293B)
                                            )
                                            Text(
                                                text = "$readinessPct% • MCQ શ્રેષ્ઠ: $chapterBestMcq%",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (readinessPct >= 80) Color(0xFF047857) else Color(0xFF4338CA)
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { readinessPct / 100f },
                                            color = if (readinessPct >= 80) Color(0xFF10B981) else Color(0xFF6366F1),
                                            trackColor = Color(0xFFE2E8F0),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                        )
                                    }
                                }

                                // Quick 3-Question Quiz or Full-Chapter MCQ Test
                                val epQuizQuestions = remember(activeEpPlan.lessonKey) {
                                    Ai3dConceptKnowledge.buildPostVideoQuickQuiz(activeEpPlan)
                                }
                                val chapterMcqQuestions = remember(fullCoursePlan.courseKey) {
                                    Ai3dConceptKnowledge.buildFullChapterMcqTest(fullCoursePlan)
                                }
                                if (showFullChapterMcq) {
                                    Ai3dQuickQuizCard(
                                        chapterTitle = fullCoursePlan.chapterTitle,
                                        questions = chapterMcqQuestions,
                                        titleLabel = "📝 સંપૂર્ણ પ્રકરણ MCQ ટેસ્ટ (${chapterMcqQuestions.size} પ્રશ્નો)",
                                        onQuizCompleted = { score, total ->
                                            Ai3dCoursePreferences.recordStudyActivity(context)
                                            mcqBestScores = Ai3dCoursePreferences.saveChapterMcqBestScore(context, chosenChapter.id, score, total)
                                        },
                                        onReplayVideo = {
                                            showFullChapterMcq = false
                                            replayToken += 1
                                        },
                                        onDismiss = { showFullChapterMcq = false }
                                    )
                                } else if (showQuickQuiz) {
                                    Ai3dQuickQuizCard(
                                        chapterTitle = activeEpPlan.chapterTitle,
                                        questions = epQuizQuestions,
                                        onQuizCompleted = { score, total ->
                                            Ai3dCoursePreferences.recordStudyActivity(context)
                                            mcqBestScores = Ai3dCoursePreferences.saveChapterMcqBestScore(context, chosenChapter.id, score, total)
                                        },
                                        onReplayVideo = {
                                            showQuickQuiz = false
                                            replayToken += 1
                                        },
                                        onDismiss = { showQuickQuiz = false }
                                    )
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilledTonalButton(
                                            onClick = {
                                                showFullChapterMcq = false
                                                showQuickQuiz = true
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("ai3d_course_quick_quiz_btn")
                                        ) {
                                            Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("3-પ્રશ્ન ક્વિઝ", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                        }
                                        Button(
                                            onClick = {
                                                showQuickQuiz = false
                                                showFullChapterMcq = true
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("ai3d_course_full_mcq_cta_btn")
                                        ) {
                                            Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("પ્રકરણ MCQ ટેસ્ટ", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }

                        Ai3dFullCoursePanel(
                            course = fullCoursePlan,
                            activeEpisodeIndex = activeEpisodeIndex,
                            completedEpisodeKeys = completedEpisodeKeys,
                            exportedMp4Keys = exportedMp4Keys,
                            isBatchExporting = isBatchExporting,
                            batchExportLabel = batchExportLabel,
                            batchExportPercent = batchExportPercent,
                            autoPlayNext = autoPlayNext,
                            onToggleAutoPlay = { autoPlayNext = it },
                            onSelectEpisode = { ep ->
                                activeEpisodeIndex = ep.episodeIndex
                                showQuickQuiz = false
                                showFullChapterMcq = false
                                replayToken += 1
                            },
                            onStartBatchExport = { startCourseBatchExport(singleEpisodeOnly = false) },
                            onCancelBatchExport = { cancelBatchExport() },
                            onOpenSummarySheet = { showCompletionSheet = true },
                            onOpenFullChapterMcq = {
                                showQuickQuiz = false
                                showFullChapterMcq = true
                            }
                        )
                    }
                } else when (val state = ai3dState) {
                    is Ai3dGenerationUiState.Generating -> {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = LightLavenderBg),
                            border = BorderStroke(1.dp, LightLavenderBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai3d_progress_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("૩D એનિમેશન પાઠ બની રહ્યો છે...", fontWeight = FontWeight.ExtraBold, color = LightLavenderText)
                                    Text("${state.progress}%", fontWeight = FontWeight.Black, color = Color(0xFF4338CA))
                                }
                                LinearProgressIndicator(
                                    progress = { (state.progress / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = Color(0xFF4F46E5)
                                )
                                Text(
                                    text = state.stage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF312E81)
                                )
                            }
                        }
                    }

                    is Ai3dGenerationUiState.Error -> {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = LightRoseBg),
                            border = BorderStroke(1.dp, LightRoseBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai3d_error_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = LightRoseText)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("વિડિયો બનાવવામાં અડચણ", fontWeight = FontWeight.Bold, color = LightRoseText)
                                }
                                Text(text = state.message, fontSize = 13.sp, color = Color(0xFF881337))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            viewModel.generateOrLoad3dLesson(
                                                context = context,
                                                standard = chosenStandard,
                                                subject = chosenSubject,
                                                chapter = chosenChapter,
                                                teacherGender = chosenTeacher,
                                                forceRegenerate = true,
                                                includeSubtitlesInVideo = subtitlesEnabled,
                                                includeVoiceAndMusic = voiceEnabled,
                                                prewarmedTts = sharedTts,
                                                videoStyle = chosenStyle
                                            )
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("ai3d_retry_btn")
                                    ) {
                                        Text("ફરી પ્રયાસ કરો (Retry)")
                                    }
                                    state.fallbackPlan?.let { fb ->
                                        OutlinedButton(
                                            onClick = {
                                                watchMp4Mode = false
                                                viewModel.openFallbackLivePlan(fb)
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Live 3D જુઓ")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is Ai3dGenerationUiState.Ready -> {
                        val activePlan = state.plan
                        val hasMp4 = state.localVideoFile != null && state.localVideoFile.exists()
                        val useMp4Now = watchMp4Mode && hasMp4

                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, Color(0xFFC7D2FE)),
                            modifier = Modifier.fillMaxWidth()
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = activePlan.chapterTitle,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF0F172A),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${activePlan.aiBackendUsed} • ${if (state.loadedFromCache) "ઓફલાઇન કેશ" else "નવો વિડિયો"}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF15803D),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { showTheaterMode = true },
                                            modifier = Modifier.testTag("ai3d_theater_mode_btn")
                                        ) {
                                            Icon(Icons.Default.Fullscreen, contentDescription = "મોટી સ્ક્રીન થિયેટર મોડ", tint = Color(0xFF4F46E5))
                                        }
                                        if (hasMp4 && state.localVideoFile != null) {
                                            IconButton(
                                                onClick = {
                                                    viewModel.shareAi3dVideo(context, state.localVideoFile, activePlan.chapterTitle)
                                                },
                                                modifier = Modifier.testTag("ai3d_share_mp4_btn")
                                            ) {
                                                Icon(Icons.Default.Share, contentDescription = "MP4 વિડિયો શેર કરો", tint = Color(0xFF4F46E5))
                                            }
                                        }
                                    }
                                }

                                // Player Mode Switcher (Media3 MP4 vs Interactive Live 3D Stage)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = useMp4Now,
                                        enabled = hasMp4,
                                        onClick = { watchMp4Mode = true },
                                        label = { Text("🎬 MP4 વિડિયો (Media3)", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("ai3d_mode_mp4")
                                    )
                                    FilterChip(
                                        selected = !useMp4Now,
                                        onClick = { watchMp4Mode = false },
                                        label = { Text("🏫 Live 3D સ્ટેજ (ઇન્ટરેક્ટિવ)", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("ai3d_mode_live")
                                    )
                                }

                                if (!showTheaterMode) {
                                    if (useMp4Now && state.localVideoFile != null) {
                                        Media3LessonVideoPlayer(
                                            videoFile = state.localVideoFile,
                                            plan = activePlan,
                                            voiceEnabled = voiceEnabled,
                                            subtitlesEnabled = subtitlesEnabled,
                                            replayToken = replayToken,
                                            sharedTtsController = sharedTts,
                                            onOpenAudioSetup = { showAudioSetupDialog = true },
                                            onLessonEnded = { showQuickQuiz = true }
                                        )
                                    } else {
                                        Interactive3DClassroomStage(
                                            plan = activePlan,
                                            teacherGender = TeacherGender.fromId(activePlan.teacherGender),
                                            subtitlesEnabled = subtitlesEnabled,
                                            voiceEnabled = voiceEnabled,
                                            replayToken = replayToken,
                                            sharedTtsController = sharedTts,
                                            onOpenAudioSetup = { showAudioSetupDialog = true },
                                            onLessonEnded = { showQuickQuiz = true }
                                        )
                                    }
                                }

                                // Quick 3-Question Post-Video Quiz CTA or Active Quiz Card
                                val quizQuestions = remember(activePlan.lessonKey) {
                                    Ai3dConceptKnowledge.buildPostVideoQuickQuiz(activePlan)
                                }
                                if (showQuickQuiz) {
                                    Ai3dQuickQuizCard(
                                        chapterTitle = activePlan.chapterTitle,
                                        questions = quizQuestions,
                                        onQuizCompleted = { score, total ->
                                            Ai3dCoursePreferences.recordStudyActivity(context)
                                            mcqBestScores = Ai3dCoursePreferences.saveChapterMcqBestScore(context, chosenChapter.id, score, total)
                                        },
                                        onReplayVideo = {
                                            showQuickQuiz = false
                                            replayToken += 1
                                        },
                                        onDismiss = { showQuickQuiz = false }
                                    )
                                } else {
                                    FilledTonalButton(
                                        onClick = { showQuickQuiz = true },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("ai3d_open_quick_quiz_btn")
                                    ) {
                                        Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "🎯 3-પ્રશ્ન ઝડપી ક્વિઝ આપો",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                // Verified Syllabus Scene Breakdown
                                Text(
                                    text = "પ્રમાણિત પાઠ્યપુસ્તક દ્રશ્ય સ્ક્રિપ્ટ (${activePlan.scenes.size} દ્રશ્યો)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF475569)
                                )
                                activePlan.scenes.forEach { sc ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF8FAFC),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "${sc.sceneIndex + 1}. ${sc.sceneTitle} (${sc.durationSeconds}s)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFF1E1B4B)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = sc.narrationGujarati,
                                                fontSize = 12.sp,
                                                color = Color(0xFF334155),
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Ai3dGenerationUiState.Idle -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = LightSkyBg,
                            border = BorderStroke(1.dp, LightSkyBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PlayCircleOutline, contentDescription = null, tint = LightSkyText, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "'Generate Lesson' પર ક્લિક કરો એટલે ${chosenTeacher.gujaratiName} ૩D ક્લાસરૂમમાં '${chosenChapter.title}' સમજાવશે અને MP4 વિડિયો ઓફલાઇન સેવ થશે.",
                                    fontSize = 12.5.sp,
                                    color = LightSkyText,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }

            // 6. Saved Offline 3D Videos Management List
            if (savedLessons.isNotEmpty()) {
                item {
                    Text(
                        text = "સેવ કરેલા ઓફલાઇન ૩D વિડિયો (${savedLessons.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                }

                items(savedLessons, key = { it.lessonKey }) { record ->
                    SavedAi3dLessonCard(
                        record = record,
                        onPlay = {
                            cancelBatchExport()
                            chosenCourseMode = Ai3dCourseMode.QUICK_REEL
                            watchMp4Mode = record.localVideoPath.isNotBlank()
                            viewModel.loadCachedAi3dLesson(record)
                        },
                        onDelete = { viewModel.deleteSaved3dLesson(record) }
                    )
                }
            }
        }
    }

    if (showServerDialog) {
        Ai3dServerSettingsDialog(
            current = serverSettings,
            onDismiss = { showServerDialog = false },
            onSave = { updated ->
                viewModel.updateAi3dServerSettings(updated)
                showServerDialog = false
            }
        )
    }

    if (showAudioSetupDialog) {
        Ai3dAudioSetupDialog(
            ttsController = sharedTts,
            selectedTeacher = chosenTeacher,
            onDismiss = { showAudioSetupDialog = false }
        )
    }

    if (showStorageDialog) {
        Ai3dStorageManagerDialog(
            onDismiss = { showStorageDialog = false },
            onFilesChanged = { mp4ScanToken += 1 }
        )
    }

    val activeReadyState = ai3dState as? Ai3dGenerationUiState.Ready
    val theaterPlan = currentCourseEpisode?.lessonPlan ?: activeReadyState?.plan
    val theaterMp4File = if (currentCourseEpisode != null) currentEpisodeMp4File else activeReadyState?.localVideoFile
    if (showTheaterMode && theaterPlan != null) {
        val onTheaterEnded: () -> Unit = {
            if (fullCoursePlan != null && currentCourseEpisode != null) {
                markEpisodeCompleted(currentCourseEpisode.episodeKey)
                if (autoPlayNext && activeEpisodeIndex + 1 < fullCoursePlan.episodes.size) {
                    activeEpisodeIndex += 1
                    replayToken += 1
                } else {
                    showTheaterMode = false
                    showQuickQuiz = true
                }
            } else {
                showTheaterMode = false
                showQuickQuiz = true
            }
        }
        Dialog(
            onDismissRequest = { showTheaterMode = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = Color(0xFF020617),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎬 ${theaterPlan.chapterTitle}",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showTheaterMode = false }) {
                            Icon(Icons.Default.Close, contentDescription = "થિયેટર બંધ કરો", tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (watchMp4Mode && theaterMp4File != null && theaterMp4File.exists()) {
                        Media3LessonVideoPlayer(
                            videoFile = theaterMp4File,
                            plan = theaterPlan,
                            voiceEnabled = voiceEnabled,
                            subtitlesEnabled = subtitlesEnabled,
                            replayToken = replayToken,
                            sharedTtsController = sharedTts,
                            isTheaterMode = true,
                            playbackSpeed = audioComfort.playbackSpeed,
                            bgmVolume = audioComfort.bgmVolume,
                            onOpenAudioSetup = { showAudioSetupDialog = true },
                            onLessonEnded = onTheaterEnded
                        )
                    } else {
                        Interactive3DClassroomStage(
                            plan = theaterPlan,
                            teacherGender = if (currentCourseEpisode != null) activeEpisodeTeacher else TeacherGender.fromId(theaterPlan.teacherGender),
                            subtitlesEnabled = subtitlesEnabled,
                            voiceEnabled = voiceEnabled,
                            replayToken = replayToken,
                            sharedTtsController = sharedTts,
                            isTheaterMode = true,
                            playbackSpeed = audioComfort.playbackSpeed,
                            bgmVolume = audioComfort.bgmVolume,
                            calmPausesEnabled = audioComfort.calmPausesEnabled,
                            audioOnlyMode = false,
                            onSwitchTeacherGender = { next -> liveTeacherOverride = next },
                            onOpenAudioSetup = { showAudioSetupDialog = true },
                            onLessonEnded = onTheaterEnded
                        )
                    }
                }
            }
        }
    }

    if (showCompletionSheet && fullCoursePlan != null) {
        val completedCountForCourse = remember(fullCoursePlan.episodes, completedEpisodeKeys) {
            fullCoursePlan.episodes.count { it.episodeKey in completedEpisodeKeys }
        }
        val courseOnlyBookmarks = remember(fullCoursePlan.episodes, courseBookmarks) {
            val epKeys = fullCoursePlan.episodes.map { it.episodeKey }.toSet()
            courseBookmarks.filter { it.episodeKey in epKeys }
        }
        Ai3dCourseCompletionSheet(
            course = fullCoursePlan,
            completedCount = completedCountForCourse,
            bookmarks = courseOnlyBookmarks,
            onStartFullMcqTest = {
                showQuickQuiz = false
                showFullChapterMcq = true
            },
            onDismiss = { showCompletionSheet = false }
        )
    }
}

@Composable
private fun SavedAi3dLessonCard(
    record: Ai3dLessonRecord,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val teacher = TeacherGender.fromId(record.teacherGender)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onPlay)
            .testTag("ai3d_saved_card_${record.lessonKey}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEF2FF)),
                contentAlignment = Alignment.Center
            ) {
                Text(teacher.badgeEmoji, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.chapterTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${record.standard} • ${record.subjectName} • ${teacher.gujaratiName} • ${record.durationSeconds}s",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }
            IconButton(
                onClick = onPlay,
                modifier = Modifier.testTag("ai3d_saved_play_${record.lessonKey}")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "વિડિયો જુઓ", tint = Color(0xFF4F46E5))
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("ai3d_saved_delete_${record.lessonKey}")
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "વિડિયો કાઢી નાખો", tint = Color(0xFFEF4444))
            }
        }
    }
}

@Composable
private fun Ai3dServerSettingsDialog(
    current: Ai3dServerSettings,
    onDismiss: () -> Unit,
    onSave: (Ai3dServerSettings) -> Unit
) {
    var ollamaUrl by remember { mutableStateOf(current.ollamaBaseUrl) }
    var ollamaModel by remember { mutableStateOf(current.ollamaModel) }
    var renderUrl by remember { mutableStateOf(current.blenderRenderServerUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("મફત Local AI અને Blender સર્વર (વૈકલ્પિક)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "નોંધ: Android ફોનમાં સીધા Blender/Ollama ચાલી શકતા નથી. જો ખાલી રાખશો તો એપનું Built-in On-Device 3D Engine + MediaCodec MP4 + Gujarati TTS ૧૦૦% ઓફલાઇન કામ કરશે. PC પર Ollama/Blender ચલાવતા હો તો અહીં URL આપો:",
                    fontSize = 12.sp,
                    color = Color(0xFF475569),
                    lineHeight = 17.sp
                )
                OutlinedTextField(
                    value = ollamaUrl,
                    onValueChange = { ollamaUrl = it },
                    label = { Text("Local Ollama URL (દા.ત. http://10.0.2.2:11434)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ollamaModel,
                    onValueChange = { ollamaModel = it },
                    label = { Text("Ollama મોડેલ (દા.ત. gemma3:4b)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = renderUrl,
                    onValueChange = { renderUrl = it },
                    label = { Text("Blender + FFmpeg Render URL (દા.ત. http://10.0.2.2:8765)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Ai3dServerSettings(
                            ollamaBaseUrl = ollamaUrl.trim(),
                            ollamaModel = ollamaModel.trim().ifBlank { "gemma3:4b" },
                            blenderRenderServerUrl = renderUrl.trim()
                        )
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("સેવ કરો")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("રદ કરો")
            }
        }
    )
}
