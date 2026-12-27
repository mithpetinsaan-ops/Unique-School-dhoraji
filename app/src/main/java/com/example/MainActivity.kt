package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.AnimatedAppIcon
import com.example.ui.components.IconAnimStyle
import com.example.ui.components.SarthiFloatingBottomBar
import com.example.ui.components.SarthiNavigationRail
import com.example.data.database.SarthiDatabase
import com.example.data.model.StudyRepository
import com.example.data.repository.SarthiRepository
import com.example.ui.screens.AiDoubtSolverScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PracticeTestScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.StudyMaterialScreen
import com.example.ui.screens.StudyMaterialsHubScreen
import com.example.ui.screens.TestSubjectSelectionScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.PaperGeneratorScreen
import com.example.ui.screens.ExamPaperViewScreen
import com.example.ui.screens.Ai3dLearningScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.SarthiViewModel
import com.example.ui.viewmodel.SarthiViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: SarthiViewModel by viewModels {
        val database = SarthiDatabase.getDatabase(applicationContext)
        val repository = SarthiRepository(database.sarthiDao())
        SarthiViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = android.media.AudioManager.STREAM_MUSIC
        enableEdgeToEdge()

        // Initialize daily study reminders if enabled (enabled by default)
        if (com.example.reminder.StudyReminderManager.isRemindersEnabled(applicationContext)) {
            com.example.reminder.StudyReminderManager.scheduleDailyReminder(applicationContext)
        }

        setContent {
            var displaySettings by remember {
                mutableStateOf(com.example.ui.theme.DisplayPreferences.load(applicationContext))
            }
            MyApplicationTheme(
                darkTheme = displaySettings.darkModeEnabled,
                dynamicColor = false,
                fontScaleMultiplier = displaySettings.fontScale
            ) {
                SarthiApp(
                    viewModel = viewModel,
                    displaySettings = displaySettings,
                    onUpdateDisplaySettings = { updated ->
                        displaySettings = updated
                        com.example.ui.theme.DisplayPreferences.save(applicationContext, updated)
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onAppOpened(applicationContext)
    }

    override fun onStop() {
        super.onStop()
        viewModel.onAppClosed(applicationContext)
    }
}

@Composable
fun SarthiApp(
    viewModel: SarthiViewModel,
    displaySettings: com.example.ui.theme.AppDisplaySettings = com.example.ui.theme.AppDisplaySettings(),
    onUpdateDisplaySettings: (com.example.ui.theme.AppDisplaySettings) -> Unit = {}
) {
    val navController = rememberNavController()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()

    val authStage = when {
        isAuthLoading -> 0
        currentUser == null -> 1
        else -> 2
    }

    AnimatedContent(
        targetState = authStage,
        transitionSpec = {
            (fadeIn(animationSpec = tween(320)) + scaleIn(initialScale = 0.96f, animationSpec = tween(320)))
                .togetherWith(fadeOut(animationSpec = tween(220)))
        },
        label = "sarthi_app_stage"
    ) { stage ->
        when (stage) {
            0 -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEEF2FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedAppIcon(
                                imageVector = Icons.Default.School,
                                contentDescription = "સારથી લોડ થઈ રહ્યું છે",
                                tint = Color(0xFF4F46E5),
                                animStyle = IconAnimStyle.FLOAT,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        CircularProgressIndicator(color = Color(0xFF4F46E5))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "સારથી તૈયાર થઈ રહ્યું છે...",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4338CA)
                        )
                    }
                }
            }
            1 -> {
                AuthScreen(
                    viewModel = viewModel,
                    onAuthSuccess = {
                        // State-driven transition: SarthiViewModel updates 'currentUser' which triggers recomposition
                    }
                )
            }
            else -> {
                val user = currentUser ?: return@AnimatedContent
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val showFloatingNav = currentRoute == "dashboard" ||
                    currentRoute == "study_hub" ||
                    currentRoute?.startsWith("study_hub/") == true ||
                    currentRoute == "paper_generator" ||
                    currentRoute == "test_selection" ||
                    currentRoute == "account"

                fun handleTabSelect(tab: com.example.ui.components.SarthiNavTab) {
                    val isAlreadyOnTab = if (tab.route == "study_hub") {
                        currentRoute == "study_hub" || currentRoute?.startsWith("study_hub/") == true
                    } else {
                        currentRoute == tab.route
                    }
                    if (!isAlreadyOnTab) {
                        navController.navigate(tab.route) {
                            popUpTo("dashboard") {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 600.dp && showFloatingNav
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavRail) {
                            SarthiNavigationRail(
                                currentRoute = currentRoute,
                                onSelectTab = ::handleTabSelect
                            )
                        }
                        Scaffold(
                            modifier = Modifier.weight(1f),
                            bottomBar = {
                                AnimatedVisibility(
                                    visible = showFloatingNav && !useNavRail,
                                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(220)),
                                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(180))
                                ) {
                                    SarthiFloatingBottomBar(
                                        currentRoute = currentRoute,
                                        onSelectTab = ::handleTabSelect
                                    )
                                }
                            }
                        ) { innerPadding ->
                    var ai3dSubjectArg by remember { mutableStateOf<String?>(null) }
                    var ai3dChapterArg by remember { mutableStateOf<String?>(null) }
                    var ai3dModeArg by remember { mutableStateOf<String?>(null) }
                    var ai3dEpisodeArg by remember { mutableIntStateOf(0) }
                    var ai3dOpenMcqArg by remember { mutableStateOf(false) }

                    fun openAi3dTarget(
                        subjectId: String? = null,
                        chapterId: String? = null,
                        courseModeId: String? = null,
                        episodeIndex: Int = 0,
                        openMcq: Boolean = false
                    ) {
                        ai3dSubjectArg = subjectId
                        ai3dChapterArg = chapterId
                        ai3dModeArg = courseModeId
                        ai3dEpisodeArg = episodeIndex
                        ai3dOpenMcqArg = openMcq
                        navController.navigate("ai_3d_learning")
                    }

                    val cloudSyncSignal by viewModel.cloudSyncSignal.collectAsStateWithLifecycle()
                    val scheduleItemsForSync by viewModel.scheduleItems.collectAsStateWithLifecycle()
                    val quizResultsForSync by viewModel.quizResults.collectAsStateWithLifecycle()
                    val bookmarksForSync by viewModel.bookmarkedTopics.collectAsStateWithLifecycle()
                    val doubtsForSync by viewModel.doubtMessages.collectAsStateWithLifecycle()
                    val mainContext = androidx.compose.ui.platform.LocalContext.current

                    LaunchedEffect(cloudSyncSignal, displaySettings.autoSyncEnabled, user.phoneNumber) {
                        if (cloudSyncSignal <= 0 || !displaySettings.autoSyncEnabled) return@LaunchedEffect
                        val fbUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                            ?: return@LaunchedEffect
                        if (!com.example.util.NetworkMonitor.isCurrentlyOnline(mainContext)) return@LaunchedEffect
                        kotlinx.coroutines.delay(3000L)
                        val repo = com.example.data.firebase.SarthiCloudRepository(mainContext.applicationContext)
                        val lectures = com.example.data.firebase.SarthiCloudRepository.collectLocalLectureProgress(mainContext)
                        repo.syncAllUserData(
                            userId = fbUser.uid,
                            account = user,
                            email = fbUser.email,
                            bookmarks = bookmarksForSync,
                            quizResults = quizResultsForSync,
                            schedules = scheduleItemsForSync,
                            lectureProgress = lectures,
                            doubtMessages = doubtsForSync
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        com.example.util.OfflineModeBanner(
                            autoSyncEnabled = displaySettings.autoSyncEnabled
                        )

                        NavHost(
                            navController = navController,
                            startDestination = "dashboard",
                            modifier = Modifier.weight(1f),
                        enterTransition = {
                            slideInHorizontally(
                                initialOffsetX = { fullWidth -> fullWidth / 4 },
                                animationSpec = spring(
                                    dampingRatio = 0.85f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) + fadeIn(animationSpec = tween(260, easing = FastOutSlowInEasing))
                        },
                        exitTransition = {
                            slideOutHorizontally(
                                targetOffsetX = { fullWidth -> -fullWidth / 6 },
                                animationSpec = tween(240, easing = FastOutSlowInEasing)
                            ) + fadeOut(animationSpec = tween(200))
                        },
                        popEnterTransition = {
                            slideInHorizontally(
                                initialOffsetX = { fullWidth -> -fullWidth / 6 },
                                animationSpec = spring(
                                    dampingRatio = 0.85f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) + fadeIn(animationSpec = tween(260, easing = FastOutSlowInEasing))
                        },
                        popExitTransition = {
                            slideOutHorizontally(
                                targetOffsetX = { fullWidth -> fullWidth / 4 },
                                animationSpec = tween(240, easing = FastOutSlowInEasing)
                            ) + fadeOut(animationSpec = tween(220))
                        }
                    ) {
                // --- Dashboard Screen ---
                composable("dashboard") {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val scheduleItems by viewModel.scheduleItems.collectAsStateWithLifecycle()
                    val quizResults by viewModel.quizResults.collectAsStateWithLifecycle()
                    val bookmarkedTopics by viewModel.bookmarkedTopics.collectAsStateWithLifecycle()
                    val downloadedMaterials by viewModel.downloadedMaterials.collectAsStateWithLifecycle()
                    val parentSettings by viewModel.parentSettings.collectAsStateWithLifecycle()
                    val currentSubjects by viewModel.currentSubjects.collectAsStateWithLifecycle()
                    val selectedStandard by viewModel.selectedStandard.collectAsStateWithLifecycle()

                    DashboardScreen(
                        onNavigateToSchedule = { navController.navigate("schedule") },
                        onNavigateToStudy = { subject -> navController.navigate("study/${subject.id}") },
                        onNavigateToQuiz = { subject -> navController.navigate("quiz/${subject.id}") },
                        onNavigateToTestSelection = { navController.navigate("test_selection") },
                        onNavigateToPaperGenerator = { navController.navigate("paper_generator") },
                        onNavigateToStudyHub = { subId ->
                            val route = if (subId != null) "study_hub/$subId" else "study_hub"
                            navController.navigate(route)
                        },
                        onNavigateToAi3dLearning = {
                            openAi3dTarget()
                        },
                        onOpenAi3dDeepLink = { subId, chId, modeId, epIdx, openMcq ->
                            openAi3dTarget(subId, chId, modeId, epIdx, openMcq)
                        },
                        onNavigateToAiSolver = { prompt ->
                            val route = if (prompt != null) "ai_solver?initialPrompt=$prompt" else "ai_solver"
                            navController.navigate(route)
                        },
                        onNavigateToAccount = { navController.navigate("account") },
                        scheduleItems = scheduleItems,
                        quizResults = quizResults,
                        bookmarkedTopics = bookmarkedTopics,
                        downloadedMaterialsCount = downloadedMaterials.size,
                        parentSettings = parentSettings,
                        onSaveParentPhone = { phone ->
                            viewModel.saveParentSettings(
                                context = context,
                                parentPhone = phone,
                                parentName = "વાલી (મમ્મી / પપ્પા)",
                                enableOpen = true,
                                enableClose = true,
                                enableMonthlyPdf = true,
                                onSuccess = { smsSent ->
                                    if (smsSent) {
                                        android.widget.Toast.makeText(context, "વાલી નંબર (+91 $phone) સેવ થયો અને વાલીને SMS મોકલાઈ ગયો! 📨🎉", android.widget.Toast.LENGTH_LONG).show()
                                    } else {
                                        android.widget.Toast.makeText(context, "વાલી નંબર (+91 $phone) સેવ થઈ ગયો! વાલી એલર્ટ સક્રિય છે. ✅", android.widget.Toast.LENGTH_LONG).show()
                                    }
                                }
                            )
                        },
                        onSendTestAlert = {
                            viewModel.testSendParentAlert(context) { sent ->
                                if (sent) {
                                    android.widget.Toast.makeText(context, "ટેસ્ટ SMS વાલીના નંબર પર મોકલાઈ ગયો! 📨", android.widget.Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.openParentSmsApp(context)
                                }
                            }
                        },
                        onOpenWhatsApp = {
                            viewModel.sendParentWhatsAppProgressSummary(context)
                        },
                        userName = user.name,
                        userStandardAndMedium = "$selectedStandard • ${user.medium}",
                        selectedStandard = selectedStandard,
                        subjects = currentSubjects
                    )
                }

                // --- Account Screen ---
                composable("account") {
                    AccountScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onLogout = {
                            // State-driven transition: SarthiViewModel clears active session, setting 'currentUser' to null
                        },
                        displaySettings = displaySettings,
                        onUpdateDisplaySettings = onUpdateDisplaySettings
                    )
                }

                // --- Schedule Screen ---
                composable("schedule") {
                    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
                    val scheduleItems by viewModel.filteredSchedules.collectAsStateWithLifecycle()
                    val selectedStandard by viewModel.selectedStandard.collectAsStateWithLifecycle()

                    ScheduleScreen(
                        selectedDay = selectedDay,
                        onSelectDay = { viewModel.selectDay(it) },
                        scheduleItems = scheduleItems,
                        onAddSchedule = { subject, slot, task, day ->
                            viewModel.addScheduleItem(subject, slot, task, day)
                        },
                        onDeleteSchedule = { id -> viewModel.deleteScheduleItem(id) },
                        onToggleCompletion = { id, isCompleted ->
                            viewModel.toggleScheduleItemCompletion(id, isCompleted)
                        },
                        onBack = { navController.popBackStack() },
                        activeStandard = selectedStandard
                    )
                }

                // --- Study Material Screen ---
                composable(
                    route = "study/{subjectId}",
                    arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val subjectId = backStackEntry.arguments?.getString("subjectId") ?: "math"
                    val subject = StudyRepository.getSubjectById(subjectId)
                        ?: StudyRepository.subjects.first()

                    // State observing bookmarks and Room offline downloads
                    val bookmarkedTopics by viewModel.bookmarkedTopics.collectAsStateWithLifecycle()
                    val downloadedTopicIds by viewModel.downloadedTopicIds.collectAsStateWithLifecycle()

                    LaunchedEffect(subjectId) {
                        viewModel.trackSubjectViewed(subject.name)
                    }

                    StudyMaterialScreen(
                        subject = subject,
                        onBack = { navController.popBackStack() },
                        onBookmarkToggle = { subName, chTitle, topicName ->
                            viewModel.toggleBookmark(subName, chTitle, topicName)
                        },
                        isBookmarked = { subName, chTitle, topicName ->
                            viewModel.isBookmarkedSync(subName, chTitle, topicName)
                        },
                        downloadedTopicIds = downloadedTopicIds,
                        onDownloadTopic = { sub, ch, topic ->
                            viewModel.downloadTopic(sub, ch, topic)
                        },
                        onDeleteDownloadedTopic = { topicId ->
                            viewModel.deleteDownloadedTopic(topicId)
                        },
                        onDownloadChapter = { sub, ch ->
                            viewModel.downloadChapter(sub, ch)
                        },
                        onDeleteDownloadedChapter = { chId ->
                            viewModel.deleteDownloadedChapter(chId)
                        },
                        onAskAi = { prompt ->
                            navController.navigate("ai_solver?initialPrompt=$prompt")
                        },
                        onOpenStudyHub = { subId ->
                            navController.navigate("study_hub/$subId")
                        },
                        onWatch3dLecture = { sub, ch, epIdx ->
                            openAi3dTarget(
                                subjectId = sub.id,
                                chapterId = ch.id,
                                courseModeId = "full_chapter",
                                episodeIndex = epIdx,
                                openMcq = false
                            )
                        }
                    )
                }

                // --- Comprehensive Gujarati Medium Study Materials Hub ---
                composable("study_hub") {
                    val downloadedTopicIds by viewModel.downloadedTopicIds.collectAsStateWithLifecycle()
                    val selectedStandard by viewModel.selectedStandard.collectAsStateWithLifecycle()
                    val currentSubjects by viewModel.currentSubjects.collectAsStateWithLifecycle()
                    StudyMaterialsHubScreen(
                        initialSubjectId = null,
                        selectedStandard = selectedStandard,
                        onBack = { navController.popBackStack() },
                        onNavigateToSubjectDetail = { subId -> navController.navigate("study/$subId") },
                        onAskAi = { prompt -> navController.navigate("ai_solver?initialPrompt=$prompt") },
                        onNavigateToQuiz = { subId ->
                            val sub = currentSubjects.find { it.id == subId } ?: StudyRepository.getSubjectById(subId)
                            if (sub != null) {
                                viewModel.selectSubjectForQuiz(sub)
                                navController.navigate("quiz/${sub.id}")
                            } else {
                                navController.navigate("test_selection")
                            }
                        },
                        onBookmarkToggle = { subName, chTitle, topicName ->
                            viewModel.toggleBookmark(subName, chTitle, topicName)
                        },
                        isBookmarked = { subName, chTitle, topicName ->
                            viewModel.isBookmarkedSync(subName, chTitle, topicName)
                        },
                        downloadedTopicIds = downloadedTopicIds,
                        onSaveToOffline = { materialItem ->
                            viewModel.downloadStudyMaterialItem(materialItem)
                        },
                        onOpen3dBookmark = { subId, chId, modeId, epIdx ->
                            openAi3dTarget(subId, chId.ifBlank { null }, modeId, epIdx, false)
                        }
                    )
                }

                composable(
                    route = "study_hub/{subjectId}",
                    arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val subjectId = backStackEntry.arguments?.getString("subjectId")
                    val downloadedTopicIds by viewModel.downloadedTopicIds.collectAsStateWithLifecycle()
                    val selectedStandard by viewModel.selectedStandard.collectAsStateWithLifecycle()
                    val currentSubjects by viewModel.currentSubjects.collectAsStateWithLifecycle()
                    StudyMaterialsHubScreen(
                        initialSubjectId = subjectId,
                        selectedStandard = selectedStandard,
                        onBack = { navController.popBackStack() },
                        onNavigateToSubjectDetail = { subId -> navController.navigate("study/$subId") },
                        onAskAi = { prompt -> navController.navigate("ai_solver?initialPrompt=$prompt") },
                        onNavigateToQuiz = { subId ->
                            val sub = currentSubjects.find { it.id == subId } ?: StudyRepository.getSubjectById(subId)
                            if (sub != null) {
                                viewModel.selectSubjectForQuiz(sub)
                                navController.navigate("quiz/${sub.id}")
                            } else {
                                navController.navigate("test_selection")
                            }
                        },
                        onBookmarkToggle = { subName, chTitle, topicName ->
                            viewModel.toggleBookmark(subName, chTitle, topicName)
                        },
                        isBookmarked = { subName, chTitle, topicName ->
                            viewModel.isBookmarkedSync(subName, chTitle, topicName)
                        },
                        downloadedTopicIds = downloadedTopicIds,
                        onSaveToOffline = { materialItem ->
                            viewModel.downloadStudyMaterialItem(materialItem)
                        },
                        onOpen3dBookmark = { subId, chId, modeId, epIdx ->
                            openAi3dTarget(subId, chId.ifBlank { null }, modeId, epIdx, false)
                        }
                    )
                }

                // --- Practice Test Subject Selection Screen ---
                composable("test_selection") {
                    val quizResults by viewModel.quizResults.collectAsStateWithLifecycle()
                    val currentSubjects by viewModel.currentSubjects.collectAsStateWithLifecycle()
                    val selectedStandard by viewModel.selectedStandard.collectAsStateWithLifecycle()
                    TestSubjectSelectionScreen(
                        quizResults = quizResults,
                        subjects = currentSubjects,
                        selectedStandard = selectedStandard,
                        onSelectSubject = { subject ->
                            navController.navigate("quiz/${subject.id}")
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                // --- Practice Test Screen ---
                composable(
                    route = "quiz/{subjectId}",
                    arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val subjectId = backStackEntry.arguments?.getString("subjectId") ?: "math"
                    val subject = StudyRepository.getSubjectById(subjectId)
                        ?: StudyRepository.subjects.first()

                    // Sync current active subject with quiz state on start
                    LaunchedEffect(subjectId) {
                        viewModel.selectSubjectForQuiz(subject)
                        viewModel.trackSubjectViewed(subject.name)
                    }

                    val currentActiveQuiz = viewModel.currentActiveQuiz
                    val userAnswers = viewModel.userAnswers
                    val quizSubmitted = viewModel.quizSubmitted
                    val instantFeedbackEnabled = viewModel.instantFeedbackEnabled
                    val quizTimeTakenSeconds = viewModel.quizTimeTakenSeconds

                    if (currentActiveQuiz != null) {
                        PracticeTestScreen(
                            subject = subject,
                            quiz = currentActiveQuiz,
                            userAnswers = userAnswers,
                            quizSubmitted = quizSubmitted,
                            instantFeedbackEnabled = instantFeedbackEnabled,
                            quizTimeTakenSeconds = quizTimeTakenSeconds,
                            onToggleInstantFeedback = { viewModel.toggleInstantFeedback() },
                            onSelectOption = { qIdx, oIdx -> viewModel.selectOption(qIdx, oIdx) },
                            onSubmitQuiz = { viewModel.submitQuiz() },
                            onResetQuiz = { viewModel.resetQuiz() },
                            onForceNewPaper = { viewModel.forceNewPracticePaper() },
                            onBack = { navController.popBackStack() },
                            onWatch3dForWeakTopic = { subId, chId ->
                                openAi3dTarget(
                                    subjectId = subId,
                                    chapterId = chId,
                                    courseModeId = "full_chapter",
                                    episodeIndex = 0,
                                    openMcq = false
                                )
                            }
                        )
                    }
                }

                // --- AI Doubt Solver Screen ---
                composable(
                    route = "ai_solver?initialPrompt={initialPrompt}",
                    arguments = listOf(navArgument("initialPrompt") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { backStackEntry ->
                    val initialPrompt = backStackEntry.arguments?.getString("initialPrompt")
                    val doubtMessages by viewModel.doubtMessages.collectAsStateWithLifecycle()
                    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
                    val selectedStandard by viewModel.selectedStandard.collectAsStateWithLifecycle()

                    AiDoubtSolverScreen(
                        initialPrompt = initialPrompt,
                        doubtMessages = doubtMessages,
                        isGenerating = isGenerating,
                        onAskDoubt = { question -> viewModel.askSarthiDoubt(question) },
                        onClearChat = { viewModel.clearChat() },
                        onDeleteMessage = { id -> viewModel.deleteDoubtMessage(id) },
                        onBack = { navController.popBackStack() },
                        selectedStandard = selectedStandard,
                        onAskDoubtWithImage = { q, b64, mime ->
                            viewModel.askSarthiDoubtWithImage(q, b64, mime)
                        },
                        onOpen3dLessonForMatch = { subId, chId ->
                            openAi3dTarget(
                                subjectId = subId,
                                chapterId = chId,
                                courseModeId = "full_chapter",
                                episodeIndex = 0,
                                openMcq = false
                            )
                        }
                    )
                }

                // --- School Paper Generator Screen ---
                composable("paper_generator") {
                    val selectedStandard by viewModel.selectedStandard.collectAsStateWithLifecycle()
                    PaperGeneratorScreen(
                        currentStandard = selectedStandard,
                        onPaperGenerated = { generatedPaper ->
                            viewModel.setGeneratedPaper(generatedPaper)
                            navController.navigate("exam_paper_view")
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                // --- Exam Paper View & Print/Share Screen ---
                composable("exam_paper_view") {
                    val currentPaper by viewModel.currentGeneratedPaper.collectAsStateWithLifecycle()
                    if (currentPaper != null) {
                        ExamPaperViewScreen(
                            initialPaper = currentPaper!!,
                            onBack = { navController.popBackStack() }
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            navController.popBackStack()
                        }
                    }
                }

                // --- AI 3D Learning Studio Screen (Std 1-12) ---
                composable("ai_3d_learning") {
                    val selectedStandard by viewModel.selectedStandard.collectAsStateWithLifecycle()
                    Ai3dLearningScreen(
                        initialStandard = selectedStandard,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        initialSubjectId = ai3dSubjectArg,
                        initialChapterId = ai3dChapterArg,
                        initialCourseModeId = ai3dModeArg,
                        initialEpisodeIndex = ai3dEpisodeArg,
                        initialOpenMcq = ai3dOpenMcqArg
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
