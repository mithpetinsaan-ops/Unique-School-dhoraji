package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownloadDone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai3d.Ai3dCoursePreferences
import com.example.data.model.Chapter
import com.example.data.model.Subject
import com.example.data.model.Topic
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.AnimatedChevronIcon
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.*
import com.example.util.StudyMaterialPdfGenerator
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyMaterialScreen(
    subject: Subject,
    onBack: () -> Unit,
    onBookmarkToggle: (String, String, String) -> Unit,
    isBookmarked: (String, String, String) -> Boolean,
    onAskAi: (String) -> Unit,
    downloadedTopicIds: Set<String> = emptySet(),
    onDownloadTopic: (Subject, Chapter, Topic) -> Unit = { _, _, _ -> },
    onDeleteDownloadedTopic: (String) -> Unit = {},
    onDownloadChapter: (Subject, Chapter) -> Unit = { _, _ -> },
    onDeleteDownloadedChapter: (String) -> Unit = {},
    onOpenStudyHub: ((String) -> Unit)? = null,
    onWatch3dLecture: ((Subject, Chapter, Int) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedChapterIndex by remember { mutableStateOf(0) }
    var filterOnlyOffline by remember { mutableStateOf(false) }
    var isGeneratingPdf by remember { mutableStateOf(false) }
    var readyChapterPdf by remember { mutableStateOf<Pair<String, File>?>(null) }
    var pendingSafPdfFile by remember { mutableStateOf<File?>(null) }

    val saveChapterPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destUri ->
        val src = pendingSafPdfFile
        if (destUri != null && src != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    StudyMaterialPdfGenerator.copyPdfToUri(context, src, destUri)
                }
                Toast.makeText(
                    context,
                    if (ok) "પ્રકરણ PDF ડિવાઇસમાં સેવ થઈ ગઈ! 📥✅" else "PDF સેવ કરવામાં સમસ્યા આવી.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        pendingSafPdfFile = null
    }

    val chapters = subject.chapters
    val activeChapter = chapters.getOrNull(selectedChapterIndex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "અભ્યાસ સામગ્રી • ઓફલાઇન રૂમ કેશ (Room DB)",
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
                actions = {
                    if (onOpenStudyHub != null) {
                        IconButton(
                            onClick = { onOpenStudyHub(subject.id) },
                            modifier = Modifier.testTag("study_screen_hub_shortcut_btn")
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "સૂત્રો & IMP સાહિત્ય",
                                tint = MaterialTheme.colorScheme.primary,
                                animStyle = IconAnimStyle.FLOAT
                            )
                        }
                    }
                    if (activeChapter != null) {
                        val allDownloaded = activeChapter.topics.all { downloadedTopicIds.contains(it.id) }
                        IconButton(
                            onClick = {
                                if (allDownloaded) {
                                    onDeleteDownloadedChapter(activeChapter.id)
                                    Toast.makeText(context, "પ્રકરણ '${activeChapter.title}' ની ઓફલાઇન કેશ દૂર કરી.", Toast.LENGTH_SHORT).show()
                                } else {
                                    onDownloadChapter(subject, activeChapter)
                                    Toast.makeText(context, "પ્રકરણ '${activeChapter.title}' ના તમામ મુદ્દાઓ Room ડેટાબેઝમાં સાચવવામાં આવ્યા! 💾✅", Toast.LENGTH_LONG).show()
                                }
                            }
                        ) {
                            AnimatedAppIcon(
                                imageVector = if (allDownloaded) Icons.Filled.CloudDone else Icons.Outlined.CloudDownload,
                                contentDescription = "પ્રકરણ ડાઉનલોડ",
                                tint = if (allDownloaded) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary,
                                animStyle = IconAnimStyle.PULSE
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // --- Chapter selection tabs ---
            val subCat = remember(subject) {
                com.example.data.model.PaperGeneratorRepository.getSubjectCategory(subject.name, subject.id)
            }
            val (subBg, subBorder, subText) = when (subCat) {
                "math" -> Triple(LightSkyBg, LightSkyBorder, LightSkyText)
                "science", "physics", "chemistry", "biology", "evs" -> Triple(LightMintBg, LightMintBorder, LightMintText)
                "social_science", "commerce" -> Triple(LightAmberBg, LightAmberBorder, LightAmberText)
                "gujarati" -> Triple(LightRoseBg, LightRoseBorder, LightRoseText)
                "english", "economics" -> Triple(LightLavenderBg, LightLavenderBorder, LightLavenderText)
                "sanskrit" -> Triple(Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFD97706))
                "hindi" -> Triple(Color(0xFFDCFCE7), Color(0xFFBBF7D0), Color(0xFF16A34A))
                else -> Triple(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFF475569))
            }

            if (chapters.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(vertical = 10.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(16.dp))
                    chapters.forEachIndexed { index, chapter ->
                        val isSelected = selectedChapterIndex == index
                        val chapterDownloadedCount = chapter.topics.count { downloadedTopicIds.contains(it.id) }
                        val isFullyDownloaded = chapter.topics.isNotEmpty() && chapterDownloadedCount == chapter.topics.size

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isSelected) subBg
                                    else Color(0xFFF8FAFC)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) subBorder
                                    else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedChapterIndex = index }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = chapter.title.replace("પ્રકરણ ", "પ્ર. "),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) subText
                                        else Color(0xFF475569)
                                    )
                                )
                                if (isFullyDownloaded) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "ઓફલાઇન ઉપલબ્ધ",
                                        tint = Color(0xFF16A34A),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                }
                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            }

            // --- Filter & Chapter Quick Header ---
            if (activeChapter != null) {
                val downloadedCount = activeChapter.topics.count { downloadedTopicIds.contains(it.id) }
                val isChapterFullDownloaded = activeChapter.topics.isNotEmpty() && downloadedCount == activeChapter.topics.size
                val chapterSwadhyay = remember(subject, activeChapter, subCat) {
                    com.example.data.model.TextbookQuestionBank.getSwadhyayForChapter(
                        normStd = com.example.data.model.PaperGeneratorRepository.normalizeStandard(subject.standard),
                        subjectCategory = subCat,
                        chapterTitle = activeChapter.title
                    )
                }

                Surface(
                    color = Color(0xFFF8FAFC),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Color(0xFFEEF2F6))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Offline Filter toggle
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = !filterOnlyOffline,
                                    onClick = { filterOnlyOffline = false },
                                    label = { Text("બધા (${activeChapter.topics.size})", fontSize = 12.sp) },
                                    shape = RoundedCornerShape(12.dp)
                                )
                                FilterChip(
                                    selected = filterOnlyOffline,
                                    onClick = { filterOnlyOffline = true },
                                    label = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.DownloadDone, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("ઓફલાઇન ($downloadedCount)", fontSize = 12.sp)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }

                            // One-tap Chapter Cache Button
                            TextButton(
                                onClick = {
                                    if (isChapterFullDownloaded) {
                                        onDeleteDownloadedChapter(activeChapter.id)
                                        Toast.makeText(context, "પ્રકરણ ની કેશ કાઢી નાખી", Toast.LENGTH_SHORT).show()
                                    } else {
                                        onDownloadChapter(subject, activeChapter)
                                        Toast.makeText(context, "આખું પ્રકરણ ઓફલાઇન સેવ થઈ ગયું! 💾", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isChapterFullDownloaded) Icons.Outlined.DeleteOutline else Icons.Outlined.FileDownloadDone,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isChapterFullDownloaded) Color(0xFFEF4444) else subText
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isChapterFullDownloaded) "કેશ હટાવો" else "ઓફલાઇન સેવ",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isChapterFullDownloaded) Color(0xFFEF4444) else subText
                                )
                            }
                        }

                        // Real Chapter PDF Download Button
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isGeneratingPdf = true
                                    val pdf = withContext(Dispatchers.IO) {
                                        StudyMaterialPdfGenerator.generateChapterPdf(
                                            context = context,
                                            subject = subject,
                                            chapter = activeChapter,
                                            swadhyayList = chapterSwadhyay
                                        )
                                    }
                                    isGeneratingPdf = false
                                    if (pdf != null) {
                                        onDownloadChapter(subject, activeChapter)
                                        readyChapterPdf = activeChapter.title to pdf
                                    } else {
                                        Toast.makeText(context, "પ્રકરણ PDF તૈયાર કરવામાં ભૂલ આવી.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, subBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .heightIn(min = 48.dp)
                                .testTag("download_chapter_pdf_${activeChapter.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "આ પ્રકરણની PDF ડાઉનલોડ કરો (નોંધ + સ્વાધ્યાય)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }

                        if (onWatch3dLecture != null) {
                            Button(
                                onClick = { onWatch3dLecture(subject, activeChapter, 0) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF312E81)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .heightIn(min = 48.dp)
                                    .testTag("study_watch_3d_lecture_${activeChapter.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ViewInAr,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "🎬 આ પ્રકરણનો 3D લેક્ચર જુઓ (Full Chapter)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // --- Topics list ---
            if (activeChapter != null) {
                val chapter3dBookmarks = remember(activeChapter.id, activeChapter.title) {
                    Ai3dCoursePreferences.loadBookmarks(context).filter { bm ->
                        (bm.chapterId.isNotBlank() && bm.chapterId == activeChapter.id) ||
                            (bm.chapterTitle.isNotBlank() && bm.chapterTitle == activeChapter.title) ||
                            bm.episodeKey.contains(activeChapter.id)
                    }
                }
                val displayedTopics = if (filterOnlyOffline) {
                    activeChapter.topics.filter { downloadedTopicIds.contains(it.id) }
                } else {
                    activeChapter.topics
                }

                if (displayedTopics.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AnimatedAppIcon(
                                imageVector = Icons.Outlined.CloudDownload,
                                contentDescription = null,
                                animStyle = IconAnimStyle.FLOAT,
                                modifier = Modifier.size(54.dp),
                                tint = Color(0xFF94A3B8)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "આ પ્રકરણમાં કોઈ ઓફલાઇન ટોપિક ડાઉનલોડ કરેલ નથી.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF64748B),
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    onDownloadChapter(subject, activeChapter)
                                    Toast.makeText(context, "પ્રકરણ સાચવવામાં આવ્યું! 💾", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("આ પ્રકરણ ડાઉનલોડ કરો 📥")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Text(
                                text = activeChapter.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = subText,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }

                        // Saved 3D Lecture Bookmarks linked to this chapter
                        if (chapter3dBookmarks.isNotEmpty()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                                    border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("study_chapter_3d_bookmarks_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Bookmark,
                                                contentDescription = null,
                                                tint = Color(0xFFD97706),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "સાચવેલા 3D લેક્ચર બુકમાર્ક (${chapter3dBookmarks.size})",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF78350F)
                                            )
                                        }
                                        chapter3dBookmarks.forEach { bm ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color.White,
                                                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .clickable(enabled = onWatch3dLecture != null) {
                                                        onWatch3dLecture?.invoke(subject, activeChapter, bm.episodeIndex)
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "ભાગ ${bm.episodeIndex + 1} • ${Ai3dCoursePreferences.formatClock(bm.timestampSeconds)}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color(0xFFB45309)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = bm.noteText,
                                                        fontSize = 12.sp,
                                                        color = Color(0xFF1E293B),
                                                        fontWeight = FontWeight.Medium,
                                                        maxLines = 2,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (onWatch3dLecture != null) {
                                                        Icon(
                                                            imageVector = Icons.Default.PlayArrow,
                                                            contentDescription = "3D માં ખોલો",
                                                            tint = Color(0xFF4338CA),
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

                        items(displayedTopics) { topic ->
                            val isDownloaded = downloadedTopicIds.contains(topic.id)
                            TopicCard(
                                topic = topic,
                                chapterTitle = activeChapter.title,
                                subjectName = subject.name,
                                accentColor = subText,
                                isBookmarked = isBookmarked(subject.name, activeChapter.title, topic.name),
                                onBookmarkToggle = {
                                    onBookmarkToggle(subject.name, activeChapter.title, topic.name)
                                },
                                isDownloaded = isDownloaded,
                                onDownloadToggle = {
                                    if (isDownloaded) {
                                        onDeleteDownloadedTopic(topic.id)
                                        Toast.makeText(context, "'${topic.name}' ની ઓફલાઇન કેશ દૂર કરી.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        onDownloadTopic(subject, activeChapter, topic)
                                        Toast.makeText(context, "'${topic.name}' Room ડેટાબેઝમાં ઓફલાઇન સેવ થઈ ગયું! 💾✅", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onAskAi = {
                                    val aiPrompt = "મને ${subject.standard} ના ${subject.name} વિષયના '${activeChapter.title}' ના ટોપિક '${topic.name}' વિશે પાઠ્યપુસ્તક મુજબ સરળ રીતે સમજાવો."
                                    onAskAi(aiPrompt)
                                }
                            )
                        }

                        // Official GSEB Textbook Swadhyay Q&A section for this chapter
                        val swadhyayList = com.example.data.model.TextbookQuestionBank.getSwadhyayForChapter(
                            normStd = com.example.data.model.PaperGeneratorRepository.normalizeStandard(subject.standard),
                            subjectCategory = subCat,
                            chapterTitle = activeChapter.title
                        )
                        if (swadhyayList.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("study_chapter_swadhyay_card"),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                                    border = BorderStroke(1.dp, Color(0xFFFCD34D))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.MenuBook,
                                                contentDescription = null,
                                                tint = Color(0xFFB45309),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "પાઠ્યપુસ્તક સ્વાધ્યાય પ્રશ્નોત્તર (${swadhyayList.size})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF78350F)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        swadhyayList.forEachIndexed { idx, (qText, aText) ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = Color.White,
                                                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Text(
                                                        text = "પ્રશ્ન ${idx + 1}: $qText",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = Color(0xFF0F172A)
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = "ઉત્તર: $aText",
                                                        fontSize = 12.5.sp,
                                                        color = Color(0xFF15803D),
                                                        fontWeight = FontWeight.SemiBold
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
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "કોઈ પ્રકરણ ઉપલબ્ધ નથી.")
                }
            }
        }

        if (isGeneratingPdf) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("પ્રકરણ PDF બની રહી છે...", fontWeight = FontWeight.Bold) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("ગુજરાતી નોંધ અને સ્વાધ્યાયની PDF તૈયાર થાય છે...", fontSize = 13.sp)
                    }
                },
                confirmButton = {}
            )
        }

        readyChapterPdf?.let { (chTitle, pdfFile) ->
            AlertDialog(
                onDismissRequest = { readyChapterPdf = null },
                icon = {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(34.dp)
                    )
                },
                title = { Text("પ્રકરણ PDF તૈયાર છે! ✅", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = chTitle, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            text = "${pdfFile.name} (${maxOf(1, (pdfFile.length() / 1024).toInt())} KB)",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                        Button(
                            onClick = {
                                readyChapterPdf = null
                                StudyMaterialPdfGenerator.openPdf(context, pdfFile, chTitle)
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PDF ખોલો", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                pendingSafPdfFile = pdfFile
                                readyChapterPdf = null
                                saveChapterPdfLauncher.launch(pdfFile.name)
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ડિવાઇસ / Downloads માં સેવ કરો")
                        }
                        OutlinedButton(
                            onClick = {
                                readyChapterPdf = null
                                StudyMaterialPdfGenerator.sharePdf(context, pdfFile, chTitle)
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("શેર કરો")
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { readyChapterPdf = null },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("બંધ કરો")
                    }
                }
            )
        }
    }
}

@Composable
fun TopicCard(
    topic: Topic,
    chapterTitle: String,
    subjectName: String,
    accentColor: Color = Color(0xFF4F46E5),
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit,
    isDownloaded: Boolean,
    onDownloadToggle: () -> Unit,
    onAskAi: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .bouncyClickable(pressedScale = 0.98f) { isExpanded = !isExpanded },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isDownloaded) Color(0xFF86EFAC) else Color(0xFFE2E8F0)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Title & Actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topic.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.weight(1f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Offline Room Download Action Button
                    IconButton(
                        onClick = onDownloadToggle,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("download_button_${topic.id}")
                    ) {
                        AnimatedAppIcon(
                            imageVector = if (isDownloaded) Icons.Filled.CheckCircle else Icons.Outlined.CloudDownload,
                            contentDescription = if (isDownloaded) "ઓફલાઇન સેવ્ડ છે" else "ઓફલાઇન સેવ કરો",
                            tint = if (isDownloaded) Color(0xFF16A34A) else Color(0xFF94A3B8),
                            animStyle = if (isDownloaded) IconAnimStyle.HEARTBEAT else IconAnimStyle.NONE,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Bookmark Action Button
                    IconButton(
                        onClick = onBookmarkToggle,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("bookmark_button_${topic.id}")
                    ) {
                        AnimatedAppIcon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "બુકમાર્ક કરો",
                            tint = if (isBookmarked) accentColor else Color(0xFF94A3B8),
                            animStyle = if (isBookmarked) IconAnimStyle.BOUNCE_POP else IconAnimStyle.NONE,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedChevronIcon(
                        expanded = isExpanded,
                        contentDescription = "વિગતો",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Offline Saved Pill Badge if downloaded
            if (isDownloaded) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFDCFCE7))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.OfflinePin,
                        contentDescription = null,
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ઓફલાઇન ઉપલબ્ધ (Room DB Cached) • ઇન્ટરનેટ વિના પણ વાંચી શકાય",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF15803D)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Short preview
            Text(
                text = topic.content.take(120) + if (topic.content.length > 120) "..." else "",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF64748B),
                maxLines = if (isExpanded) Int.MAX_VALUE else 2
            )

            // Expanded detail section
            AnimatedVisibility(
                visible = isExpanded,
                enter = androidx.compose.animation.expandVertically(animationSpec = spring()),
                exit = androidx.compose.animation.shrinkVertically(animationSpec = spring())
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Full content
                    Text(
                        text = topic.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF334155),
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "મુદ્દાઓ (Key Points):",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    topic.keyPoints.forEach { point ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF475569)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Offline Download Toggle Button in Details
                    OutlinedButton(
                        onClick = onDownloadToggle,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isDownloaded) Color(0xFFF0FDF4) else Color(0xFFF8FAFC)
                        ),
                        border = BorderStroke(1.dp, if (isDownloaded) Color(0xFF86EFAC) else Color(0xFFCBD5E1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Filled.CheckCircle else Icons.Outlined.CloudDownload,
                            contentDescription = null,
                            tint = if (isDownloaded) Color(0xFF16A34A) else Color(0xFF475569),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isDownloaded) "ઓફલાઇન સેવ્ડ છે (કેશ દૂર કરવા ક્લિક કરો)" else "ઇન્ટરનેટ વગર વાંચવા ડાઉનલોડ કરો (Room DB)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDownloaded) Color(0xFF16A34A) else Color(0xFF475569)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sarthi AI Quick Help Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ActionButtonGradient)
                            .bouncyClickable(pressedScale = 0.95f) { onAskAi() }
                            .testTag("ask_ai_for_${topic.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                animStyle = IconAnimStyle.PULSE,
                                modifier = Modifier.size(20.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "સારથી AI ને પૂછો (શંકા નિવારણ)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
