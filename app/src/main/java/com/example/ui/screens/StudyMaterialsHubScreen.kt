package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FileDownloadDone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GujaratiStudyMaterialItem
import com.example.data.model.GujaratiStudyMaterialRepository
import com.example.data.model.MaterialCategory
import com.example.data.model.SubjectMaterialInfo
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.AnimatedChevronIcon
import com.example.ui.components.GlobalRevisionSearchMatchesCard
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.InteractiveRevisionToolsSection
import com.example.ui.components.bouncyClickable
import com.example.ui.components.pressBounceScale
import com.example.ui.theme.*
import com.example.util.StudyMaterialPdfGenerator
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyMaterialsHubScreen(
    initialSubjectId: String? = null,
    selectedStandard: String = "ધોરણ ૧૦",
    onBack: () -> Unit,
    onNavigateToSubjectDetail: (String) -> Unit = {},
    onAskAi: (String) -> Unit = {},
    onNavigateToQuiz: (String) -> Unit = {},
    onBookmarkToggle: (String, String, String) -> Unit = { _, _, _ -> },
    isBookmarked: (String, String, String) -> Boolean = { _, _, _ -> false },
    downloadedTopicIds: Set<String> = emptySet(),
    onSaveToOffline: (GujaratiStudyMaterialItem) -> Unit = {},
    onOpen3dBookmark: (subjectId: String, chapterId: String, courseModeId: String, episodeIndex: Int) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val activeStandard = selectedStandard
    var selectedSubjectId by remember(initialSubjectId) { mutableStateOf(initialSubjectId ?: "all") }
    var selectedCategory by remember { mutableStateOf(MaterialCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showOnlyBookmarked by remember { mutableStateOf(false) }

    var downloadedPdfNames by remember {
        mutableStateOf(StudyMaterialPdfGenerator.listDownloadedPdfNames(context))
    }
    var generatingPdfLabel by remember { mutableStateOf<String?>(null) }
    var readyPdfDialogData by remember { mutableStateOf<Pair<String, File>?>(null) }
    var pendingSafSourceFile by remember { mutableStateOf<File?>(null) }

    val saveToDeviceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destUri ->
        val src = pendingSafSourceFile
        if (destUri != null && src != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    StudyMaterialPdfGenerator.copyPdfToUri(context, src, destUri)
                }
                Toast.makeText(
                    context,
                    if (ok) "PDF ફાઇલ ડિવાઇસમાં સેવ થઈ ગઈ! 📥✅" else "PDF સેવ કરવામાં સમસ્યા આવી.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        pendingSafSourceFile = null
    }

    fun launchItemPdf(item: GujaratiStudyMaterialItem, openActionDialog: Boolean = true) {
        scope.launch {
            generatingPdfLabel = item.title
            val file = withContext(Dispatchers.IO) {
                StudyMaterialPdfGenerator.generateItemPdf(context, item)
            }
            generatingPdfLabel = null
            if (file != null) {
                downloadedPdfNames = StudyMaterialPdfGenerator.listDownloadedPdfNames(context)
                onSaveToOffline(item)
                if (openActionDialog) {
                    readyPdfDialogData = item.title to file
                } else {
                    StudyMaterialPdfGenerator.sharePdf(context, file, item.title)
                }
            } else {
                Toast.makeText(context, "PDF બનાવવામાં ભૂલ આવી.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun launchBundlePdf(
        fileName: String,
        bundleTitle: String,
        subjectName: String,
        bundleSubtitle: String,
        items: List<GujaratiStudyMaterialItem>
    ) {
        if (items.isEmpty()) {
            Toast.makeText(context, "આ વિષયનું સાહિત્ય ઉપલબ્ધ નથી.", Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            generatingPdfLabel = bundleTitle
            val file = withContext(Dispatchers.IO) {
                StudyMaterialPdfGenerator.generateSubjectBundlePdf(
                    context = context,
                    fileName = fileName,
                    standard = activeStandard,
                    subjectName = subjectName,
                    bundleSubtitle = bundleSubtitle,
                    items = items
                )
            }
            generatingPdfLabel = null
            if (file != null) {
                downloadedPdfNames = StudyMaterialPdfGenerator.listDownloadedPdfNames(context)
                readyPdfDialogData = bundleTitle to file
            } else {
                Toast.makeText(context, "PDF તૈયાર થઈ શકી નથી.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val subjects = remember(activeStandard) {
        GujaratiStudyMaterialRepository.getSubjectsForHub(activeStandard)
    }

    // Filter items based on active standard, selected subject, category, search query, and bookmark filter
    val displayedMaterials = remember(activeStandard, selectedSubjectId, selectedCategory, searchQuery, showOnlyBookmarked) {
        val baseList = GujaratiStudyMaterialRepository.getMaterialsForStandard(
            standard = activeStandard,
            subjectId = if (selectedSubjectId == "all") null else selectedSubjectId,
            category = selectedCategory,
            query = searchQuery
        )

        if (showOnlyBookmarked) {
            baseList.filter { isBookmarked(it.subjectName, it.chapterTitle, it.title) }
        } else {
            baseList
        }
    }

    val activeSubjectInfo = remember(subjects, selectedSubjectId) {
        if (selectedSubjectId == "all") {
            null
        } else {
            val targetCat = com.example.data.model.PaperGeneratorRepository.getSubjectCategory("", selectedSubjectId)
            subjects.find {
                it.subjectId.equals(selectedSubjectId, ignoreCase = true) ||
                    com.example.data.model.PaperGeneratorRepository.getSubjectCategory(it.subjectName, it.subjectId) == targetCat
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "અભ્યાસ સામગ્રી કેન્દ્ર 📚",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (activeSubjectInfo != null) "$activeStandard • ${activeSubjectInfo.gujaratiName} પાઠ્યપુસ્તક" else "$activeStandard • GSEB પાઠ્યપુસ્તક સાહિત્ય",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("study_hub_back_btn")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "પાછળ જાઓ")
                    }
                },
                actions = {
                    // Filter Bookmarked toggle
                    IconButton(
                        onClick = { showOnlyBookmarked = !showOnlyBookmarked },
                        modifier = Modifier.testTag("study_hub_bookmark_filter_btn")
                    ) {
                        AnimatedAppIcon(
                            imageVector = if (showOnlyBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "સાચવેલા બુકમાર્ક્સ",
                            tint = if (showOnlyBookmarked) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant,
                            animStyle = if (showOnlyBookmarked) IconAnimStyle.BOUNCE_POP else IconAnimStyle.NONE
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // --- 1. Search Bar ---
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("study_hub_search_input"),
                    placeholder = {
                        Text(
                            text = "વિષય, પ્રકરણ, સૂત્ર, પ્રમેય કે IMP પ્રશ્ન શોધો...",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "શોધો", tint = Color(0xFF64748B))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "સાફ કરો", tint = Color(0xFF64748B))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }

            // --- 1b. Global Search Matches (Chapters + 3D Bookmarks) ---
            if (searchQuery.trim().length >= 2) {
                item {
                    GlobalRevisionSearchMatchesCard(
                        query = searchQuery,
                        onOpenChapter = { subId -> onNavigateToSubjectDetail(subId) },
                        onOpen3dBookmark = { bm ->
                            onOpen3dBookmark(
                                bm.subjectId.ifBlank { "math" },
                                bm.chapterId.ifBlank { "" },
                                bm.courseModeId.ifBlank { "full_chapter" },
                                bm.episodeIndex
                            )
                        }
                    )
                }
            }

            // --- 1b2. Interactive Formula Cheat-Sheets & Spaced-Repetition Flashcards ---
            item {
                InteractiveRevisionToolsSection(
                    standard = activeStandard,
                    subjectId = if (selectedSubjectId == "all") null else selectedSubjectId
                )
            }

            // --- 1c. Std 10 Quick Toolkit: Formulas PDF & Textbook PDFs (Math, Science, Social Science) ---
            if (com.example.data.model.PaperGeneratorRepository.normalizeStandard(activeStandard) == "10") {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ધોરણ ૧૦ ડાઉનલોડેબલ PDF અને સૂત્રો ટૂલકિટ 📄",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "૧ ક્લિક PDF",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4F46E5)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickToolkitPdfCard(
                                title = "ગણિત સૂત્રો PDF",
                                subtitle = "પ્રકરણ ૧ થી ૧૪ ફોર્મ્યુલા શીટ",
                                accentColor = Color(0xFFEA580C),
                                icon = Icons.Default.Functions,
                                testTag = "quick_pdf_math_formulas",
                                onClick = {
                                    val items = GujaratiStudyMaterialRepository.getMaterialsForStandard(
                                        standard = "ધોરણ ૧૦",
                                        subjectId = "math",
                                        category = MaterialCategory.FORMULAS_RULES,
                                        query = ""
                                    )
                                    launchBundlePdf(
                                        fileName = "Std10_Ganit_All_Formulas.pdf",
                                        bundleTitle = "ધોરણ ૧૦ ગણિત — સંપૂર્ણ સૂત્ર શીટ PDF",
                                        subjectName = "ગણિત (Mathematics)",
                                        bundleSubtitle = "તમામ ૧૪ પ્રકરણોના બોર્ડ IMP સૂત્રો, પ્રમેય અને નિત્યસમો",
                                        items = items
                                    )
                                }
                            )
                            QuickToolkitPdfCard(
                                title = "વિજ્ઞાન સમીકરણ PDF",
                                subtitle = "રસાયણ, પ્રકાશ & વિદ્યુત સૂત્રો",
                                accentColor = Color(0xFF059669),
                                icon = Icons.Default.Science,
                                testTag = "quick_pdf_science_formulas",
                                onClick = {
                                    val items = GujaratiStudyMaterialRepository.getMaterialsForStandard(
                                        standard = "ધોરણ ૧૦",
                                        subjectId = "science",
                                        category = MaterialCategory.FORMULAS_RULES,
                                        query = ""
                                    )
                                    launchBundlePdf(
                                        fileName = "Std10_Vigyan_Formulas_Equations.pdf",
                                        bundleTitle = "ધોરણ ૧૦ વિજ્ઞાન — સમીકરણ & સૂત્ર શીટ PDF",
                                        subjectName = "વિજ્ઞાન અને ટેકનોલોજી",
                                        bundleSubtitle = "રાસાયણિક સમીકરણો, pH મૂલ્યો, અરીસા-લેન્સ અને વિદ્યુત સૂત્રો",
                                        items = items
                                    )
                                }
                            )
                            QuickToolkitPdfCard(
                                title = "સા.વિ. ચાર્ટ & નકશા PDF",
                                subtitle = "તારીખ, UNESCO & અર્થશાસ્ત્ર",
                                accentColor = Color(0xFFD97706),
                                icon = Icons.Default.Public,
                                testTag = "quick_pdf_social_formulas",
                                onClick = {
                                    val formulas = GujaratiStudyMaterialRepository.getMaterialsForStandard(
                                        standard = "ધોરણ ૧૦",
                                        subjectId = "social_science",
                                        category = MaterialCategory.FORMULAS_RULES,
                                        query = ""
                                    )
                                    val maps = GujaratiStudyMaterialRepository.getMaterialsForStandard(
                                        standard = "ધોરણ ૧૦",
                                        subjectId = "social_science",
                                        category = MaterialCategory.DIAGRAMS_MAPS,
                                        query = ""
                                    )
                                    launchBundlePdf(
                                        fileName = "Std10_SamajikVigyan_QuickSheet_Maps.pdf",
                                        bundleTitle = "ધોરણ ૧૦ સા.વિ. — ક્વિક ચાર્ટ & નકશા PDF",
                                        subjectName = "સામાજિક વિજ્ઞાન (Social Science)",
                                        bundleSubtitle = "મહત્વની સાલ, UNESCO સ્થળો, અભયારણ્ય અને આર્થિક સૂત્રો",
                                        items = (formulas + maps).distinctBy { it.id }
                                    )
                                }
                            )
                            QuickToolkitPdfCard(
                                title = "પાઠ્યપુસ્તક PDF બ્રાઉઝ",
                                subtitle = "બધા પ્રકરણોની PDF",
                                accentColor = Color(0xFF4F46E5),
                                icon = Icons.Default.PictureAsPdf,
                                testTag = "quick_filter_textbook_pdf",
                                onClick = {
                                    selectedCategory = MaterialCategory.TEXTBOOK_PDF
                                }
                            )
                        }
                    }
                }
            }

            // --- 2. Subject Selector Horizontal Scroll ---
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "વિષય પસંદ કરો (Select Subject)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // "બધા વિષયો" Chip
                        val isAllSelected = selectedSubjectId == "all"
                        SubjectSelectorChip(
                            title = "બધા વિષયો",
                            subtitle = "ઓલ-ઇન-વન",
                            icon = Icons.Default.AllInclusive,
                            isSelected = isAllSelected,
                            accentColor = Color(0xFF4F46E5),
                            onClick = { selectedSubjectId = "all" },
                            testTag = "subject_chip_all"
                        )

                        // Subject chips dynamically loaded for activeStandard
                        subjects.forEach { sub ->
                            val isSelected = activeSubjectInfo?.subjectId == sub.subjectId
                            val cat = com.example.data.model.PaperGeneratorRepository.getSubjectCategory(sub.subjectName, sub.subjectId)
                            val accent = when (cat) {
                                "math" -> Color(0xFFEA580C)
                                "physics" -> Color(0xFF0284C7)
                                "chemistry" -> Color(0xFF0D9488)
                                "biology" -> Color(0xFF16A34A)
                                "science" -> Color(0xFF059669)
                                "evs" -> Color(0xFF15803D)
                                "social_science" -> Color(0xFFD97706)
                                "economics" -> Color(0xFF7C3AED)
                                "commerce" -> Color(0xFFB45309)
                                "gujarati" -> Color(0xFFE11D48)
                                "english" -> Color(0xFF7C3AED)
                                "sanskrit" -> Color(0xFFB45309)
                                "hindi" -> Color(0xFF2563EB)
                                else -> Color(0xFF475569)
                            }
                            val icon = when (sub.iconName) {
                                "functions" -> Icons.Default.Functions
                                "science" -> Icons.Default.Science
                                "nature" -> Icons.Default.Eco
                                "public" -> Icons.Default.Public
                                "menu_book", "book" -> Icons.Default.MenuBook
                                "translate" -> Icons.Default.Translate
                                "auto_stories" -> Icons.Default.AutoStories
                                "record_voice_over" -> Icons.Default.RecordVoiceOver
                                else -> Icons.Default.School
                            }

                            SubjectSelectorChip(
                                title = sub.gujaratiName,
                                subtitle = sub.englishName,
                                icon = icon,
                                isSelected = isSelected,
                                accentColor = accent,
                                onClick = { selectedSubjectId = sub.subjectId },
                                testTag = "subject_chip_${sub.subjectId}"
                            )
                        }
                    }
                }
            }

            // --- 3. Material Category Pills (સૂત્રો, IMP પ્રશ્નો, પ્રકરણ નોંધ, આકૃતિઓ) ---
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MaterialCategory.values().forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    text = when (cat) {
                                        MaterialCategory.ALL -> "🌟 બધા સાહિત્ય"
                                        MaterialCategory.FORMULAS_RULES -> "📐 સૂત્રો & નિયમો"
                                        MaterialCategory.TEXTBOOK_PDF -> "📖 પાઠ્યપુસ્તક PDF"
                                        MaterialCategory.THEORY_NOTES -> "📝 પ્રકરણવાર નોંધ"
                                        MaterialCategory.IMP_QUESTIONS -> "🎯 IMP પ્રશ્નોત્તરો"
                                        MaterialCategory.QUICK_REVISION -> "⚡ ક્વિક રિવિઝન"
                                        MaterialCategory.DIAGRAMS_MAPS -> "🗺️ આકૃતિ & નકશા"
                                        MaterialCategory.SWADHYAY_SOLUTIONS -> "✍️ સ્વાધ્યાય"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF4F46E5),
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) Color(0xFF4F46E5) else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier.testTag("category_chip_${cat.id}")
                        )
                    }
                }
            }

            // --- 4. Active Subject Focus Banner (Hero Banner) ---
            if (activeSubjectInfo != null) {
                item {
                    val activeCat = com.example.data.model.PaperGeneratorRepository.getSubjectCategory(activeSubjectInfo.subjectName, activeSubjectInfo.subjectId)
                    val subAccent = when (activeCat) {
                        "math" -> Color(0xFFEA580C)
                        "physics" -> Color(0xFF0284C7)
                        "chemistry" -> Color(0xFF0D9488)
                        "biology" -> Color(0xFF16A34A)
                        "science" -> Color(0xFF059669)
                        "evs" -> Color(0xFF15803D)
                        "social_science" -> Color(0xFFD97706)
                        "economics" -> Color(0xFF7C3AED)
                        "commerce" -> Color(0xFFB45309)
                        "gujarati" -> Color(0xFFE11D48)
                        "english" -> Color(0xFF7C3AED)
                        "sanskrit" -> Color(0xFFB45309)
                        "hindi" -> Color(0xFF2563EB)
                        else -> Color(0xFF4F46E5)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = subAccent.copy(alpha = 0.08f)),
                        border = BorderStroke(1.5.dp, subAccent.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(subAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedAppIcon(
                                    imageVector = when (activeSubjectInfo.iconName) {
                                        "functions" -> Icons.Default.Functions
                                        "science" -> Icons.Default.Science
                                        "public" -> Icons.Default.Public
                                        "menu_book" -> Icons.Default.MenuBook
                                        "translate" -> Icons.Default.Translate
                                        else -> Icons.Default.School
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    animStyle = IconAnimStyle.FLOAT,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeSubjectInfo.subjectName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${activeSubjectInfo.badgeText} • ${activeSubjectInfo.totalChapters} પ્રકરણોનો અભ્યાસક્રમ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = subAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Subject Actions: Download Subject PDF + Quiz
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilledTonalButton(
                                    onClick = {
                                        val subjectItems = GujaratiStudyMaterialRepository.getMaterialsForStandard(
                                            standard = activeStandard,
                                            subjectId = activeSubjectInfo.subjectId,
                                            category = if (selectedCategory == MaterialCategory.ALL) MaterialCategory.ALL else selectedCategory,
                                            query = ""
                                        ).take(12)
                                        launchBundlePdf(
                                            fileName = StudyMaterialPdfGenerator.sanitizeFileName("${activeStandard}_${activeSubjectInfo.gujaratiName}_Textbook_Notes") + ".pdf",
                                            bundleTitle = "$activeStandard ${activeSubjectInfo.gujaratiName} — સંપૂર્ણ PDF",
                                            subjectName = activeSubjectInfo.subjectName,
                                            bundleSubtitle = "${activeSubjectInfo.totalChapters} પ્રકરણો • પાઠ્યપુસ્તક નોંધ & સૂત્ર સંગ્રહ PDF",
                                            items = subjectItems
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("download_subject_pdf_${activeSubjectInfo.subjectId}")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                // Direct Quiz Button for Subject
                                FilledTonalButton(
                                    onClick = { onNavigateToQuiz(activeSubjectInfo.subjectId) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("કસોટી", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // --- 5. Header Count Label ---
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showOnlyBookmarked) "સાચવેલા બુકમાર્ક્સ (${displayedMaterials.size})"
                        else "ઉપલબ્ધ અભ્યાસ સાહિત્ય (${displayedMaterials.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )

                    if (searchQuery.isNotBlank()) {
                        Text(
                            text = "'$searchQuery' પરિણામો",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // --- 6. Study Material Cards List ---
            if (displayedMaterials.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(54.dp),
                                tint = Color(0xFF94A3B8)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (showOnlyBookmarked) "કોઈ બુકમાર્ક કરેલ સાહિત્ય મળ્યું નથી."
                                else "આ ફિલ્ટર માટે કોઈ અભ્યાસ સાહિત્ય મળ્યું નથી.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF64748B),
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedCategory = MaterialCategory.ALL
                                    showOnlyBookmarked = false
                                }
                            ) {
                                Text("બધા સાહિત્ય બતાવો (Reset Filters)")
                            }
                        }
                    }
                }
            } else {
                items(displayedMaterials, key = { it.id }) { item ->
                    val isBookmarkedItem = isBookmarked(item.subjectName, item.chapterTitle, item.title)
                    val isDownloaded = downloadedTopicIds.contains(item.id)
                    val isPdfDownloaded = downloadedPdfNames.contains(StudyMaterialPdfGenerator.getItemPdfFileName(item))

                    StudyMaterialCard(
                        item = item,
                        isBookmarked = isBookmarkedItem,
                        isDownloaded = isDownloaded,
                        isPdfDownloaded = isPdfDownloaded,
                        onBookmarkToggle = {
                            onBookmarkToggle(item.subjectName, item.chapterTitle, item.title)
                        },
                        onDownloadPdf = {
                            launchItemPdf(item, openActionDialog = true)
                        },
                        onSharePdf = {
                            launchItemPdf(item, openActionDialog = false)
                        },
                        onSaveOffline = {
                            onSaveToOffline(item)
                            Toast.makeText(context, "'${item.title}' રૂમ ડેટાબેઝમાં સાચવાયું! 💾", Toast.LENGTH_SHORT).show()
                        },
                        onAskAi = {
                            val prompt = "મને ${item.standard} ના ${item.subjectName} વિષયના '${item.chapterTitle}' ના '${item.title}' વિશે ગુજરાત બોર્ડ પાઠ્યપુસ્તક મુજબ વિસ્તૃત સમજૂતી આપો."
                            onAskAi(prompt)
                        },
                        onCopyText = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText(item.title, "${item.title}\n\n${item.content}\n\nકી-પોઈન્ટ્સ:\n${item.keyPoints.joinToString("\n• ")}")
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "નોંધ ક્લિપબોર્ડમાં કોપી થઈ ગઈ! 📋", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        // Loading indicator while generating PDF
        if (generatingPdfLabel != null) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("PDF તૈયાર થઈ રહી છે...", fontWeight = FontWeight.Bold) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = "${generatingPdfLabel ?: ""}\nગુજરાતી PDF પેજ જનરેટ થાય છે...",
                            fontSize = 13.sp
                        )
                    }
                },
                confirmButton = {}
            )
        }

        // PDF Ready Action Dialog (Open, Save to Device, Share)
        readyPdfDialogData?.let { (pdfTitle, pdfFile) ->
            AlertDialog(
                onDismissRequest = { readyPdfDialogData = null },
                icon = {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = {
                    Text(
                        text = "PDF ડાઉનલોડ માટે તૈયાર છે! ✅",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = pdfTitle,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E293B),
                            fontSize = 13.sp
                        )
                        Text(
                            text = "ફાઇલ: ${pdfFile.name} (${maxOf(1, (pdfFile.length() / 1024).toInt())} KB)",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                readyPdfDialogData = null
                                StudyMaterialPdfGenerator.openPdf(context, pdfFile, pdfTitle)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("pdf_dialog_open_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PDF ખોલો (Open & Read)", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                pendingSafSourceFile = pdfFile
                                readyPdfDialogData = null
                                saveToDeviceLauncher.launch(pdfFile.name)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("pdf_dialog_save_device_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ડિવાઇસ / Downloads માં સેવ કરો", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                readyPdfDialogData = null
                                StudyMaterialPdfGenerator.sharePdf(context, pdfFile, pdfTitle)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("pdf_dialog_share_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("WhatsApp / અન્ય એપમાં શેર કરો", fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { readyPdfDialogData = null },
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
fun QuickToolkitPdfCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(190.dp)
            .heightIn(min = 72.dp)
            .clip(RoundedCornerShape(16.dp))
            .bouncyClickable(pressedScale = 0.94f, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.09f)),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SubjectSelectorChip(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .bouncyClickable(pressedScale = 0.93f, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) accentColor.copy(alpha = 0.12f) else Color.White
        ),
        border = BorderStroke(
            1.5.dp,
            if (isSelected) accentColor else Color(0xFFE2E8F0)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) accentColor else Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                AnimatedAppIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else accentColor,
                    animStyle = IconAnimStyle.PULSE,
                    active = isSelected,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isSelected) accentColor else Color(0xFF1E293B)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

@Composable
fun StudyMaterialCard(
    item: GujaratiStudyMaterialItem,
    isBookmarked: Boolean,
    isDownloaded: Boolean,
    isPdfDownloaded: Boolean = false,
    onBookmarkToggle: () -> Unit,
    onDownloadPdf: () -> Unit = {},
    onSharePdf: () -> Unit = {},
    onSaveOffline: () -> Unit,
    onAskAi: () -> Unit,
    onCopyText: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    val (badgeBg, badgeBorder, badgeText) = when (item.category) {
        MaterialCategory.FORMULAS_RULES -> Triple(Color(0xFFFEF3C7), Color(0xFFFCD34D), Color(0xFFB45309))
        MaterialCategory.TEXTBOOK_PDF -> Triple(Color(0xFFFEE2E2), Color(0xFFFCA5A5), Color(0xFFB91C1C))
        MaterialCategory.IMP_QUESTIONS -> Triple(Color(0xFFDCFCE7), Color(0xFF86EFAC), Color(0xFF15803D))
        MaterialCategory.THEORY_NOTES -> Triple(Color(0xFFEEF2FF), Color(0xFFC7D2FE), Color(0xFF4338CA))
        MaterialCategory.QUICK_REVISION -> Triple(Color(0xFFF3E8FF), Color(0xFFD8B4FE), Color(0xFF7E22CE))
        MaterialCategory.DIAGRAMS_MAPS -> Triple(Color(0xFFE0F2FE), Color(0xFFBAE6FD), Color(0xFF0369A1))
        MaterialCategory.SWADHYAY_SOLUTIONS -> Triple(Color(0xFFFFEDD5), Color(0xFFFED7AA), Color(0xFFC2410C))
        else -> Triple(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFF475569))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .animateContentSize(spring())
            .clip(RoundedCornerShape(20.dp))
            .bouncyClickable(pressedScale = 0.98f) { isExpanded = !isExpanded }
            .testTag("material_item_${item.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (isBookmarked) Color(0xFFFCD34D) else Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Badges & Actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category & Marks Badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeBg,
                        border = BorderStroke(1.dp, badgeBorder)
                    ) {
                        Text(
                            text = item.category.gujaratiLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    // Marks Weightage Badge
                    if (item.marksWeightage != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFEF2F2),
                            border = BorderStroke(1.dp, Color(0xFFFECACA))
                        ) {
                            Text(
                                text = "${item.marksWeightage} ગુણ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDC2626),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Board IMP Star
                    if (item.isBoardExamImp) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                AnimatedAppIcon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    animStyle = IconAnimStyle.WIGGLE,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("IMP", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFF92400E))
                            }
                        }
                    }
                }

                // Bookmark & Expand Icons
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBookmarkToggle,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        AnimatedAppIcon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "બુકમાર્ક",
                            tint = if (isBookmarked) Color(0xFFD97706) else Color(0xFF94A3B8),
                            animStyle = if (isBookmarked) IconAnimStyle.BOUNCE_POP else IconAnimStyle.NONE,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedChevronIcon(
                        expanded = isExpanded,
                        contentDescription = "વિસ્તૃત કરો",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(3.dp))

            // Subtitle & Chapter
            Text(
                text = "${item.chapterTitle} • ${item.subtitle}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B),
                fontWeight = FontWeight.Medium
            )

            // Formulas Highlight Box (if present and previewable)
            if (item.keyFormulas.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Functions, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "મહત્વપૂર્ણ સૂત્રો / સમીકરણો:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        item.keyFormulas.forEach { formula ->
                            Text(
                                text = "• $formula",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E293B),
                                modifier = Modifier.padding(vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // Expanded Full Content View
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "વિસ્તૃત વિષયવસ્તુ (Detailed Content):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF1E293B),
                        lineHeight = 22.sp
                    )

                    // Key Takeaways Section
                    if (item.keyPoints.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "પરીક્ષા માટે યાદ રાખવા જેવા મુદ્દાઓ (Key Takeaways):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        item.keyPoints.forEach { point ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF16A34A),
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = point,
                                    fontSize = 12.sp,
                                    color = Color(0xFF334155),
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action Buttons Row 1: Primary PDF Download + Ask AI (>=48dp touch targets)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onDownloadPdf,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPdfDownloaded) Color(0xFF0F766E) else Color(0xFFDC2626)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .heightIn(min = 48.dp)
                                .testTag("download_pdf_${item.id}")
                        ) {
                            Icon(
                                imageVector = if (isPdfDownloaded) Icons.Default.Visibility else Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPdfDownloaded) "PDF જુઓ" else "PDF ડાઉનલોડ",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        val aiBtnInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onAskAi,
                            interactionSource = aiBtnInteraction,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .pressBounceScale(aiBtnInteraction)
                        ) {
                            AnimatedAppIcon(Icons.Default.Psychology, contentDescription = null, animStyle = IconAnimStyle.PULSE, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI થી સમજો", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Action Buttons Row 2: Room Offline Save + Share PDF + Copy Text (>=48dp touch targets)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onSaveOffline,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            AnimatedAppIcon(
                                imageVector = if (isDownloaded) Icons.Filled.CheckCircle else Icons.Outlined.FileDownloadDone,
                                contentDescription = null,
                                tint = if (isDownloaded) Color(0xFF16A34A) else Color(0xFF475569),
                                animStyle = if (isDownloaded) IconAnimStyle.HEARTBEAT else IconAnimStyle.NONE,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isDownloaded) "ઓફલાઇન સેવ્ડ છે" else "ઓફલાઇન સેવ કરો", fontSize = 11.5.sp)
                        }

                        IconButton(
                            onClick = onSharePdf,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("share_pdf_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "PDF શેર કરો",
                                tint = Color(0xFF4F46E5),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = onCopyText,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "કોપી કરો",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
