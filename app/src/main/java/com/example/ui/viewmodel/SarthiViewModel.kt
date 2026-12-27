package com.example.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.BookmarkedTopic
import com.example.data.database.DoubtMessage
import com.example.data.database.DownloadedMaterial
import com.example.data.database.ParentAlertLog
import com.example.data.database.ParentSettings
import com.example.data.database.QuizResult
import com.example.data.database.ScheduleItem
import com.example.data.database.UserAccount
import com.example.data.database.ActiveSession
import com.example.data.model.Chapter
import com.example.data.model.Topic
import com.example.data.model.Quiz
import com.example.data.model.Question
import com.example.data.model.StudyRepository
import com.example.data.model.Subject
import com.example.data.repository.SarthiRepository
import com.example.util.MonthlyReportPdfGenerator
import com.example.util.ParentNotificationHelper
import com.example.util.CloudSmsGateway
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.ai3d.Ai3dLessonScriptEngine
import com.example.ai3d.Ai3dServerSettings
import com.example.ai3d.Ai3dVideoExporter
import com.example.ai3d.GujaratiTtsController
import com.example.data.database.Ai3dLessonRecord
import com.example.data.model.Ai3dLessonPlan
import com.example.data.model.TeacherGender
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface Ai3dGenerationUiState {
    data object Idle : Ai3dGenerationUiState
    data class Generating(val progress: Int, val stage: String) : Ai3dGenerationUiState
    data class Ready(
        val plan: Ai3dLessonPlan,
        val localVideoFile: File?,
        val loadedFromCache: Boolean = false
    ) : Ai3dGenerationUiState
    data class Error(
        val message: String,
        val fallbackPlan: Ai3dLessonPlan? = null
    ) : Ai3dGenerationUiState
}

class SarthiViewModel(private val repository: SarthiRepository) : ViewModel() {

    // --- State: Active Screen Day (Schedules) ---
    // Days in Gujarati: સોમવાર, મંગળવાર, બુધવાર, ગુરૂવાર, શુક્રવાર, શનિવાર, રવિવાર
    private val _selectedDay = MutableStateFlow("સોમવાર")
    val selectedDay: StateFlow<String> = _selectedDay.asStateFlow()

    // --- State: Database flows ---
    val scheduleItems: StateFlow<List<ScheduleItem>> = repository.allScheduleItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizResults: StateFlow<List<QuizResult>> = repository.allQuizResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedTopics: StateFlow<List<BookmarkedTopic>> = repository.allBookmarkedTopics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- State: Offline Downloaded Materials (Room Database Cached) ---
    val downloadedMaterials: StateFlow<List<DownloadedMaterial>> = repository.allDownloadedMaterials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedTopicIds: StateFlow<Set<String>> = repository.downloadedMaterialIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // --- State: Filtered schedules for the active day ---
    val filteredSchedules: StateFlow<List<ScheduleItem>> = combine(
        scheduleItems,
        selectedDay
    ) { items, day ->
        items.filter { it.dayOfWeek == day }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- State: Active Interactive Quiz State ---
    var selectedSubjectForQuiz by mutableStateOf<Subject?>(null)
        private set
    var currentActiveQuiz by mutableStateOf<Quiz?>(null)
        private set
    var userAnswers by mutableStateOf<Map<Int, Int>>(emptyMap()) // Question Index -> Chosen Option Index
        private set
    var quizSubmitted by mutableStateOf(false)
        private set
    var instantFeedbackEnabled by mutableStateOf(false)
        private set
    var quizTimeTakenSeconds by mutableStateOf(0)
        private set
    private var quizStartTimeMs: Long = 0L

    // --- State: Sarthi AI Chat state (Persistent Room Storage) ---
    val doubtMessages: StateFlow<List<DoubtMessage>> = repository.allDoubtMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    // Incremented after local mutations that should trigger optional debounced cloud auto-sync
    private val _cloudSyncSignal = MutableStateFlow(0)
    val cloudSyncSignal: StateFlow<Int> = _cloudSyncSignal.asStateFlow()

    private fun markCloudDataChanged() {
        _cloudSyncSignal.value = _cloudSyncSignal.value + 1
    }

    // --- State: Authentication & User Details ---
    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(true)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    // --- State: Standard Selection (Std 1 to 10) ---
    private val _selectedStandard = MutableStateFlow("ધોરણ ૧૦")
    val selectedStandard: StateFlow<String> = _selectedStandard.asStateFlow()

    // --- State: Subjects for currently selected standard ---
    val currentSubjects: StateFlow<List<Subject>> = combine(
        _selectedStandard,
        _currentUser
    ) { std, user ->
        val standardToUse = if (user != null && user.standard.isNotBlank()) user.standard else std
        StudyRepository.getSubjectsForStandard(standardToUse)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudyRepository.subjects)

    // --- State: Paper Generator ---
    private val _currentGeneratedPaper = MutableStateFlow<com.example.data.model.GeneratedExamPaper?>(null)
    val currentGeneratedPaper: StateFlow<com.example.data.model.GeneratedExamPaper?> = _currentGeneratedPaper.asStateFlow()

    fun setGeneratedPaper(paper: com.example.data.model.GeneratedExamPaper) {
        _currentGeneratedPaper.value = paper
    }

    // --- State: Parent Settings & Alert History ---
    private val _parentSettings = MutableStateFlow<ParentSettings?>(null)
    val parentSettings: StateFlow<ParentSettings?> = _parentSettings.asStateFlow()

    val parentAlertLogs: StateFlow<List<ParentAlertLog>> = repository.allParentAlertLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Session Activity Tracking (Real-time monitoring for Parents) ---
    val sessionStartTime = System.currentTimeMillis()
    val sessionViewedSubjects = mutableStateListOf<String>()
    var sessionQuizzesCount by mutableIntStateOf(0)
        private set
    var sessionDoubtsCount by mutableIntStateOf(0)
        private set
    private var hasDispatchedOpenNotification = false

    init {
        // Track the active user session and load user profile
        viewModelScope.launch {
            repository.activeSessionFlow.collect { session ->
                _isAuthLoading.value = true
                if (session != null) {
                    val user = repository.getUserAccount(session.phoneNumber)
                    _currentUser.value = user
                    if (user != null && user.standard.isNotBlank()) {
                        _selectedStandard.value = user.standard
                    }
                } else {
                    _currentUser.value = null
                }
                _isAuthLoading.value = false
            }
        }

        // Track parent settings
        viewModelScope.launch {
            repository.parentSettingsFlow.collect { settings ->
                _parentSettings.value = settings
            }
        }

        // Prepopulate database with default schedule if empty
        viewModelScope.launch {
            val currentItems = repository.allScheduleItems.first()
            if (currentItems.isEmpty()) {
                val gujDays = listOf("સોમવાર", "મંગળવાર")
                StudyRepository.defaultSchedule.forEachIndexed { index, (subjectId, slot, task) ->
                    val day = if (index < 3) "સોમવાર" else "મંગળવાર"
                    val subName = StudyRepository.subjects.find { it.id == subjectId }?.name ?: subjectId
                    repository.insertScheduleItem(
                        ScheduleItem(
                            subject = subName,
                            timeSlot = slot,
                            taskDescription = task,
                            dayOfWeek = day
                        )
                    )
                }
            }
        }
    }

    // --- Actions: Schedule ---
    fun selectDay(day: String) {
        _selectedDay.value = day
    }

    fun addScheduleItem(subject: String, slot: String, task: String, day: String) {
        viewModelScope.launch {
            repository.insertScheduleItem(
                ScheduleItem(
                    subject = subject,
                    timeSlot = slot,
                    taskDescription = task,
                    dayOfWeek = day
                )
            )
            markCloudDataChanged()
        }
    }

    fun deleteScheduleItem(id: Int) {
        viewModelScope.launch {
            repository.deleteScheduleItemById(id)
            markCloudDataChanged()
        }
    }

    fun toggleScheduleItemCompletion(id: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateCompletionStatus(id, isCompleted)
            markCloudDataChanged()
        }
    }

    // --- Actions: Bookmarks ---
    fun toggleBookmark(subject: String, chapterName: String, topicName: String) {
        viewModelScope.launch {
            val exists = repository.isBookmarked(subject, chapterName, topicName)
            if (exists) {
                repository.deleteBookmark(subject, chapterName, topicName)
            } else {
                repository.insertBookmark(
                    BookmarkedTopic(
                        subject = subject,
                        chapterName = chapterName,
                        topicName = topicName
                    )
                )
            }
            markCloudDataChanged()
        }
    }

    fun isBookmarkedSync(subject: String, chapterName: String, topicName: String): Boolean {
        // Simple client-side search over loaded state for snappy UI
        return bookmarkedTopics.value.any {
            it.subject == subject && it.chapterName == chapterName && it.topicName == topicName
        }
    }

    // --- Actions: Practice Quiz ---
    var paperNumber by mutableStateOf(1)
        private set

    fun selectSubjectForQuiz(subject: Subject?) {
        selectedSubjectForQuiz = subject
        userAnswers = emptyMap()
        quizSubmitted = false
        if (subject != null) {
            generateNewPracticePaperForSubject(subject)
        } else {
            currentActiveQuiz = null
        }
    }

    fun forceNewPracticePaper() {
        val subject = selectedSubjectForQuiz ?: return
        paperNumber++
        generateNewPracticePaperForSubject(subject)
    }

    fun toggleInstantFeedback() {
        if (!quizSubmitted) {
            instantFeedbackEnabled = !instantFeedbackEnabled
        }
    }

    private fun shuffleQuestionOptions(q: Question): Question {
        if (q.options.size < 2 || q.correctAnswerIndex !in q.options.indices) return q
        val correctText = q.options[q.correctAnswerIndex]
        val shuffled = q.options.shuffled()
        val newIdx = shuffled.indexOf(correctText).let { if (it >= 0) it else 0 }
        return q.copy(options = shuffled, correctAnswerIndex = newIdx)
    }

    fun generateNewPracticePaperForSubject(subject: Subject) {
        val normStd = com.example.data.model.PaperGeneratorRepository.normalizeStandard(subject.standard)
        val cat = com.example.data.model.PaperGeneratorRepository.getSubjectCategory(subject.name, subject.id)

        // 1. Prioritize verified GSEB TextbookQuestionBank MCQs + subject static MCQs + Std 10 problem generators
        val bankMcqs = com.example.data.model.TextbookQuestionBank.getPracticeQuizQuestions(normStd, cat)
        val staticQuestions = subject.quizzes.flatMap { it.questions }.map { shuffleQuestionOptions(it) }
        val generatedQuestions = generateDynamicQuestionsForSubject(subject).map { shuffleQuestionOptions(it) }

        val verifiedPool = (bankMcqs + generatedQuestions + staticQuestions)
            .distinctBy { it.text.trim() }
            .shuffled()
            .toMutableList()

        // 2. Only supplement from textbook chapter keyPoints if verified MCQ pool has fewer than 10 items
        if (verifiedPool.size < 10) {
            val fallbackChapterMcqs = generateKeyPointMcqs(subject)
                .filter { kp -> verifiedPool.none { it.text.trim() == kp.text.trim() } }
                .shuffled()
            verifiedPool.addAll(fallbackChapterMcqs)
        }

        val paperQuestions = verifiedPool.take(10)

        val id = "${subject.id}_dyn_${System.currentTimeMillis()}"
        val title = "${subject.name} (${subject.standard}) - પેપર #$paperNumber"

        currentActiveQuiz = Quiz(
            id = id,
            title = title,
            questions = paperQuestions
        )
        userAnswers = emptyMap()
        quizSubmitted = false
        quizTimeTakenSeconds = 0
        quizStartTimeMs = System.currentTimeMillis()
    }

    private fun generateKeyPointMcqs(subject: Subject): List<Question> {
        val list = mutableListOf<Question>()
        val allKeyPoints = subject.chapters
            .flatMap { it.topics }
            .flatMap { it.keyPoints }
            .map { it.trim() }
            .filter { it.length >= 4 }
            .distinct()

        subject.chapters.forEach { ch ->
            ch.topics.forEach { topic ->
                val primaryKp = topic.keyPoints.firstOrNull()?.trim()
                if (!primaryKp.isNullOrBlank()) {
                    val distractors = allKeyPoints
                        .filter { other -> other != primaryKp && !topic.keyPoints.contains(other) }
                        .shuffled()
                        .take(3)
                    if (distractors.size == 3) {
                        val opts = (listOf(primaryKp) + distractors).shuffled()
                        val ansIdx = opts.indexOf(primaryKp)
                        list.add(
                            Question(
                                text = "${ch.title} — '${topic.name}' માટે નીચેનામાંથી કયું વિધાન / મુદ્દો સાચો છે?",
                                options = opts,
                                correctAnswerIndex = ansIdx,
                                explanation = "${ch.title} (${topic.name}): $primaryKp."
                            )
                        )
                    }
                }
            }
        }
        return list
    }

    private fun generateDynamicQuestionsForSubject(subject: Subject): List<Question> {
        val list = mutableListOf<Question>()
        val random = java.util.Random()
        val normStd = com.example.data.model.PaperGeneratorRepository.normalizeStandard(subject.standard)
        val cat = com.example.data.model.PaperGeneratorRepository.getSubjectCategory(subject.name, subject.id)

        // Add randomized Std-10 problem & concept generators when standard is 10
        if (normStd == "10") {
            when (cat) {
                "math" -> {
                val triples = listOf(
                    Triple(3, 4, 5),
                    Triple(6, 8, 10),
                    Triple(5, 12, 13),
                    Triple(8, 15, 17)
                )
                val t = triples[random.nextInt(triples.size)]
                list.add(
                    Question(
                        text = "બિંદુ P(${t.first}, ${t.second}) નું ઉગમબિંદુથી અંતર શોધો.",
                        options = listOf("${t.third - 1}", "${t.third}", "${t.first + t.second}", "${t.third * t.third}"),
                        correctAnswerIndex = 1,
                        explanation = "અંતર સૂત્ર: √(x² + y²) = √(${t.first}² + ${t.second}²) = √(${t.first * t.first} + ${t.second * t.second}) = √${t.third * t.third} = ${t.third}."
                    )
                )

                val sums = listOf(3, 4, 5, 6, 7)
                val prods = listOf(2, 6, 12, 10)
                val sumVal = sums[random.nextInt(sums.size)]
                val prodVal = prods[random.nextInt(prods.size)]
                list.add(
                    Question(
                        text = "બહુપદી p(x) = x² - ${sumVal}x + $prodVal ના શૂન્યોનો સરવાળો કેટલો થાય?",
                        options = listOf("-$sumVal", "$sumVal", "$prodVal", "-$prodVal"),
                        correctAnswerIndex = 1,
                        explanation = "શૂન્યોનો સરવાળો (α + β) = -b/a = -(-$sumVal)/1 = $sumVal."
                    )
                )

                val sumVal2 = sums[random.nextInt(sums.size)]
                val prodVal2 = prods[random.nextInt(prods.size)]
                list.add(
                    Question(
                        text = "બહુપદી p(x) = x² - ${sumVal2}x + $prodVal2 ના શૂન્યોનો ગુણાકાર કેટલો થાય?",
                        options = listOf("$prodVal2", "-$prodVal2", "$sumVal2", "-$sumVal2"),
                        correctAnswerIndex = 0,
                        explanation = "શૂન્યોનો ગુણાકાર (αβ) = c/a = $prodVal2/1 = $prodVal2."
                    )
                )

                val a = random.nextInt(5) + 2
                val d = random.nextInt(4) + 2
                val n = random.nextInt(6) + 5
                val ans = a + (n - 1) * d
                list.add(
                    Question(
                        text = "જો સમાંતર શ્રેણીનું પ્રથમ પદ a = $a અને સામાન્ય તફાવત d = $d હોય, તો ${n}મું પદ કેટલું થાય?",
                        options = listOf("${ans - d}", "$ans", "${ans + d}", "${ans + a}"),
                        correctAnswerIndex = 1,
                        explanation = "સૂત્ર: t_n = a + (n-1)d = $a + ($n - 1) × $d = $a + ${n - 1} × $d = $ans."
                    )
                )

                val red = random.nextInt(3) + 3
                val black = random.nextInt(3) + 4
                val total = red + black
                list.add(
                    Question(
                        text = "એક થેલીમાં $red લાલ અને $black કાળા દડા છે. એક દડો યાદચ્છિક રીતે પસંદ કરતા તે લાલ હોય તેની સંભાવના કેટલી?",
                        options = listOf("$red/$total", "$black/$total", "1/$total", "1/2"),
                        correctAnswerIndex = 0,
                        explanation = "લાલ દડા મળવાની સંભાવના = લાલ દડાની સંખ્યા / કુલ દડાની સંખ્યા = $red / $total."
                    )
                )
                
                val gcdPairs = listOf(
                    Triple(10, 15, 5),
                    Triple(12, 18, 6),
                    Triple(8, 12, 4),
                    Triple(9, 15, 3)
                )
                val pair = gcdPairs[random.nextInt(gcdPairs.size)]
                val lcm = (pair.first * pair.second) / pair.third
                list.add(
                    Question(
                        text = "જો ગુસાઅ(${pair.first}, ${pair.second}) = ${pair.third} હોય, તો લસાઅ(${pair.first}, ${pair.second}) કેટલો થાય?",
                        options = listOf("${lcm - 10}", "$lcm", "${lcm + 10}", "${pair.first * pair.second}"),
                        correctAnswerIndex = 1,
                        explanation = "સૂત્ર: ગુસાઅ × લસાઅ = બે સંખ્યાઓનો ગુણાકાર\n${pair.third} × લસાઅ = ${pair.first} × ${pair.second}\nલસાઅ = ${pair.first * pair.second} / ${pair.third} = $lcm."
                    )
                )
            }
            "science" -> {
                list.add(
                    Question(
                        text = "નીચેનામાંથી કયો ફેરફાર રાસાયણિક ફેરફાર (Chemical Change) છે?",
                        options = listOf("લોખંડનું કટાવું (Rusting)", "બરફનું પાણીમાં પીગળવું", "પાણીનું વરાળ બનવું", "મીઠાનું પાણીમાં ઓગળવું"),
                        correctAnswerIndex = 0,
                        explanation = "લોખંડનું કટાવું એ કાયમી અને રાસાયણિક ફેરફાર છે, બાકીના ફેરફારો ભૌતિક સ્થિતિ બદલે છે."
                    )
                )
                list.add(
                    Question(
                        text = "ભીના લાલ લિટમસ પત્રને બેઇઝ દ્રાવણમાં મુકતા તે કયા રંગનું બને છે?",
                        options = listOf("ભૂરું (Blue)", "લાલ (Red)", "પીળું", "રંગવિહીન"),
                        correctAnswerIndex = 0,
                        explanation = "બેઇઝ એ લાલ લિટમસ પત્રને ભૂરું (Blue) બનાવે છે."
                    )
                )
                list.add(
                    Question(
                        text = "વાહનોમાં પાછળના વાહનો જોવા માટે (Rear view) કયા અરીસાનો ઉપયોગ થાય છે?",
                        options = listOf("બહિર્ગોળ અરીસો (Convex Mirror)", "અંતર્ગોળ અરીસો", "સમતલ અરીસો", "દ્વિનાભી અરીસો"),
                        correctAnswerIndex = 0,
                        explanation = "બહિર્ગોળ અરીસો મોટો વિસ્તાર અને સીધું પ્રતિબિંબ રજૂ કરી શકે છે."
                    )
                )
                list.add(
                    Question(
                        text = "વિદ્યુત પ્રવાહનો SI એકમ (Unit of Electric Current) કયો છે?",
                        options = listOf("એમ્પિયર (Ampere)", "વોલ્ટ", "ઓહ્મ", "જૂલ"),
                        correctAnswerIndex = 0,
                        explanation = "વિદ્યુત પ્રવાહનો SI એકમ એમ્પિયર (A) છે."
                    )
                )
                list.add(
                    Question(
                        text = "માનવ આંખમાં લઘુદ્રષ્ટિની ખામી (Myopia) નિવારવા કયો લેન્સ વપરાય છે?",
                        options = listOf("અંતર્ગોળ લેન્સ (Concave Lens)", "બહિર્ગોળ લેન્સ", "નળાકાર લેન્સ", "બાયફોકલ લેન્સ"),
                        correctAnswerIndex = 0,
                        explanation = "લઘુદ્રષ્ટિની ખામી સુધારવા અંતર્ગોળ લેન્સવાળા ચશ્મા ઉપયોગી બને છે."
                    )
                )
                list.add(
                    Question(
                        text = "પ્રકાશસંશ્લેષણ (Photosynthesis) ક્રિયામાં વનસ્પતિ કયો વાયુ મુક્ત કરે છે?",
                        options = listOf("ઓક્સિજન (Oxygen)", "કાર્બન ડાયોક્સાઇડ", "નાઇટ્રોજન", "હાઇડ્રોજન"),
                        correctAnswerIndex = 0,
                        explanation = "પ્રકાશસંશ્લેષણમાં વનસ્પતિ કાર્બન ડાયોક્સાઇડ શોષે છે અને ઓક્સિજન મુક્ત કરે છે."
                    )
                )
            }
                "social_science" -> {
                list.add(
                    Question(
                        text = "તાજમહેલ ભારતના કયા શહેરમાં આવેલો છે?",
                        options = listOf("આગ્રા (Agra)", "દિલ્હી", "જયપુર", "અમદાવાદ"),
                        correctAnswerIndex = 0,
                        explanation = "મુઘલ સમ્રાટ શાહજહાંએ આગ્રામાં યમુના કિનારે તાજમહેલ બંધાવ્યો હતો."
                    )
                )
                list.add(
                    Question(
                        text = "ભારતનું બંધારણ કઈ તારીખે દેશમાં અમલી બન્યું?",
                        options = listOf("૨૬ જાન્યુઆરી, ૧૯૫૦", "૧૫ ઓગસ્ટ, ૧૯૪૭", "૨૬ નવેમ્બર, ૧૯૪૯", "૩૦ જાન્યુઆરી, ૧૯૪૮"),
                        correctAnswerIndex = 0,
                        explanation = "૨૬ જાન્યુઆરી, ૧૯૫૦ ના રોજ ભારતનું ગૌરવશાળી બંધારણ અમલમાં આવ્યું."
                    )
                )
                list.add(
                    Question(
                        text = "કપાસના ઉત્તમ પાક માટે કયા પ્રકારની જમીન અનુકૂળ રહે છે?",
                        options = listOf("કાળી જમીન (Regur Soil)", "રાતી જમીન", "કાંપની જમીન", "પહાડી જમીન"),
                        correctAnswerIndex = 0,
                        explanation = "ભેજ ધરાવતી કાળી જમીન કપાસના પાક માટે ઉત્તમ છે, જેને રેગુર પણ કહેવાય છે."
                    )
                )
                list.add(
                    Question(
                        text = "ગુજરાતની વિધાનસભામાં કુલ કેટલી બેઠકો આવેલી છે?",
                        options = listOf("૧૮૨", "૨૫૦", "૨૬", "૧૧"),
                        correctAnswerIndex = 0,
                        explanation = "ગુજરાત વિધાનસભાની કુલ ૧૮૨ સભ્ય બેઠકો છે."
                    )
                )
                list.add(
                    Question(
                        text = "એશિયાઈ સિંહ કુદરતી રીતે ભારતમાં ક્યાં જોવા મળે છે?",
                        options = listOf("ગુજરાત (ગીર નેશનલ પાર્ક)", "આસામ (કાઝીરંગા)", "ઉત્તરાખંડ", "બંગાળ"),
                        correctAnswerIndex = 0,
                        explanation = "એશિયાઈ સિંહોનું એકમાત્ર કુદરતી આવાસ ગુજરાતનું ગીર અભયારણ્ય છે."
                    )
                )
            }
            "gujarati" -> {
                list.add(
                    Question(
                        text = "'વૈષ્ણવજન તો તેને કહીએ' પદની રચના કોણે કરી છે?",
                        options = listOf("નરસિંહ મહેતા", "મીરાંબાઈ", "અખો", "દયારામ"),
                        correctAnswerIndex = 0,
                        explanation = "આ વિશ્વપ્રસિદ્ધ ભજન આદિકવિ નરસિંહ મહેતાની અમર રચના છે."
                    )
                )
                list.add(
                    Question(
                        text = "'લોચન' શબ્દનો સાચો સમાનાર્થી શબ્દ જણાવો.",
                        options = listOf("આંખ", "હાથ", "મન", "કાન"),
                        correctAnswerIndex = 0,
                        explanation = "લોચન, નયન, નેત્ર, ચક્ષુ એ 'આંખ' ના સમાન અર્થ ધરાવતા શબ્દો છે."
                    )
                )
                list.add(
                    Question(
                        text = "'ઘોડા પૂર આવવા' રૂઢિપ્રયોગનો સાચો અર્થ શો છે?",
                        options = listOf("અતિશય વેગથી પૂર આવવું", "ઘોડા ઝડપથી દોડવા", "ઘોડા નદીમાં તણાવવા", "ખૂબ આનંદ થવો"),
                        correctAnswerIndex = 0,
                        explanation = "ઘોડા પૂર એટલે નદીમાં અચાનક ભારે પ્રવાહ કે પૂર ઉમટવું."
                    )
                )
                list.add(
                    Question(
                        text = "ગુજરાતી સાહિત્યમાં 'છપ્પા' આપવાની કલા કોના નામે જાણીતી છે?",
                        options = listOf("જ્ઞાનમાર્ગી અખો", "शામળ", "પ્રેમાનંદ", "ભાલણ"),
                        correctAnswerIndex = 0,
                        explanation = "ચોખ્ખા કટાક્ષ કરતા છ કડીના છપ્પા કવિ અખાની ઉત્તમ ભેટ છે."
                    )
                )
                list.add(
                    Question(
                        text = "नीચેનામાંથી કઈ જોડણી વ્યાકરણની દૃષ્ટિએ સાચી છે?",
                        options = listOf("નિયમિત", "નીયમીત", "નિયમીત", "નીયમિત"),
                        correctAnswerIndex = 0,
                        explanation = "શબ્દ 'નિયમિત' માં બંને 'િ' (હ્રસ્વ) આવે છે."
                    )
                )
            }
            "english" -> {
                list.add(
                    Question(
                        text = "Choose the correct conjunction: 'He is very clever ______ he is lazy.'",
                        options = listOf("but", "because", "so", "or"),
                        correctAnswerIndex = 0,
                        explanation = "We use 'but' to show a contrast between cleverness and laziness."
                    )
                )
                list.add(
                    Question(
                        text = "Select the synonym for the word 'Annihilate':",
                        options = listOf("Destroy", "Construct", "Create", "Establish"),
                        correctAnswerIndex = 0,
                        explanation = "'Annihilate' means to completely destroy or wipe out."
                    )
                )
                list.add(
                    Question(
                        text = "What is the tense of: 'The Earth revolves around the Sun'?",
                        options = listOf("Simple Present Tense", "Simple Past Tense", "Present Continuous", "Future Tense"),
                        correctAnswerIndex = 0,
                        explanation = "Universal or scientific truths are written in the Simple Present Tense."
                    )
                )
                list.add(
                    Question(
                        text = "Change the voice: 'Rama killed Ravana.'",
                        options = listOf("Ravana was killed by Rama", "Ravana is killed by Rama", "Ravana killed by Rama", "Ravana was killing Rama"),
                        correctAnswerIndex = 0,
                        explanation = "The simple past voice passive changes to 'was/were + V3'."
                    )
                )
                list.add(
                    Question(
                        text = "Fill in the blank: 'He has been living here ______ 2018.'",
                        options = listOf("since", "for", "from", "during"),
                        correctAnswerIndex = 0,
                        explanation = "We use 'since' to denote a specific starting point in time."
                    )
                )
            }
        }
        }

        return list
    }

    fun selectOption(questionIndex: Int, optionIndex: Int) {
        if (!quizSubmitted) {
            // In Instant Check mode, lock each question's first selection so the user can't game the immediate reveal
            if (instantFeedbackEnabled && userAnswers.containsKey(questionIndex)) return
            val updated = userAnswers.toMutableMap()
            updated[questionIndex] = optionIndex
            userAnswers = updated
        }
    }

    fun submitQuiz() {
        val quiz = currentActiveQuiz ?: return
        if (quizSubmitted) return

        var correctCount = 0
        quiz.questions.forEachIndexed { idx, q ->
            if (userAnswers[idx] == q.correctAnswerIndex) {
                correctCount++
            }
        }

        val elapsed = ((System.currentTimeMillis() - quizStartTimeMs) / 1000L).toInt().coerceAtLeast(1)
        quizTimeTakenSeconds = elapsed
        quizSubmitted = true
        sessionQuizzesCount++

        // Save result in DB
        viewModelScope.launch {
            repository.insertQuizResult(
                QuizResult(
                    subject = selectedSubjectForQuiz?.name ?: "અજ્ઞાત",
                    quizTitle = quiz.title,
                    score = correctCount,
                    totalQuestions = quiz.questions.size
                )
            )
            markCloudDataChanged()
        }
    }

    fun resetQuiz() {
        userAnswers = emptyMap()
        quizSubmitted = false
        quizTimeTakenSeconds = 0
        val subject = selectedSubjectForQuiz
        if (subject != null) {
            paperNumber++
            generateNewPracticePaperForSubject(subject)
        }
    }

    // --- Actions: Sarthi AI Chat (Persistent Room Storage) ---
    fun askSarthiDoubt(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank() || _isGenerating.value) return

        sessionDoubtsCount++
        _isGenerating.value = true

        viewModelScope.launch {
            // 1. Save student question to persistent Room database
            repository.insertDoubtMessage(
                DoubtMessage(
                    sender = "User",
                    message = trimmed,
                    userPhone = _currentUser.value?.phoneNumber
                )
            )

            // 2. Fetch answer from Gemini AI grounded in the active GSEB textbook standard
            val activeStandard = _currentUser.value?.standard?.takeIf { it.isNotBlank() } ?: _selectedStandard.value
            val answer = repository.askSarthiAi(trimmed, activeStandard)

            // 3. Save AI answer to persistent Room database
            repository.insertDoubtMessage(
                DoubtMessage(
                    sender = "AI",
                    message = answer,
                    userPhone = _currentUser.value?.phoneNumber
                )
            )

            _isGenerating.value = false
            markCloudDataChanged()
        }
    }

    fun askSarthiDoubtWithImage(question: String, imageBase64: String, mimeType: String = "image/jpeg") {
        if (_isGenerating.value) return
        val displayQuestion = question.trim().ifBlank { "📷 ફોટો પ્રશ્ન ઉકેલો" }
        sessionDoubtsCount++
        _isGenerating.value = true

        viewModelScope.launch {
            repository.insertDoubtMessage(
                DoubtMessage(
                    sender = "User",
                    message = if (displayQuestion.startsWith("📷")) displayQuestion else "📷 $displayQuestion",
                    userPhone = _currentUser.value?.phoneNumber
                )
            )
            val activeStandard = _currentUser.value?.standard?.takeIf { it.isNotBlank() } ?: _selectedStandard.value
            val answer = repository.askSarthiAiWithImage(displayQuestion, activeStandard, imageBase64, mimeType)
            repository.insertDoubtMessage(
                DoubtMessage(
                    sender = "AI",
                    message = answer,
                    userPhone = _currentUser.value?.phoneNumber
                )
            )
            _isGenerating.value = false
            markCloudDataChanged()
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearAllDoubtMessages()
        }
    }

    fun deleteDoubtMessage(id: Int) {
        viewModelScope.launch {
            repository.deleteDoubtMessageById(id)
        }
    }

    // --- Actions: Authentication & Account Management ---
    fun checkUserExists(phoneNumber: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserAccount(phoneNumber)
            onResult(user != null)
        }
    }

    fun loginWithPhone(
        phoneNumber: String,
        selectedStandard: String? = null,
        onSuccess: () -> Unit,
        onFailure: () -> Unit
    ) {
        viewModelScope.launch {
            val user = repository.getUserAccount(phoneNumber)
            if (user != null) {
                val finalUser = if (!selectedStandard.isNullOrBlank() && user.standard != selectedStandard) {
                    user.copy(standard = selectedStandard).also { updated ->
                        repository.insertUserAccount(updated)
                    }
                } else {
                    user
                }
                _selectedStandard.value = finalUser.standard
                _currentUser.value = finalUser
                repository.insertActiveSession(ActiveSession(phoneNumber = phoneNumber))
                onSuccess()
            } else {
                onFailure()
            }
        }
    }

    fun registerNewUser(phoneNumber: String, name: String, medium: String, standard: String, profileIconSeed: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val newUser = UserAccount(
                phoneNumber = phoneNumber,
                name = name,
                medium = medium,
                standard = standard,
                profileIconSeed = profileIconSeed
            )
            repository.insertUserAccount(newUser)
            _selectedStandard.value = standard
            _currentUser.value = newUser
            repository.insertActiveSession(ActiveSession(phoneNumber = phoneNumber))
            onSuccess()
        }
    }

    fun selectStandard(standard: String) {
        _selectedStandard.value = standard
        val current = _currentUser.value
        if (current != null && current.standard != standard) {
            viewModelScope.launch {
                val updated = current.copy(standard = standard)
                repository.insertUserAccount(updated)
                _currentUser.value = updated
            }
        }
    }

    fun updateProfile(name: String, medium: String, standard: String, profileIconSeed: Int, onSuccess: () -> Unit) {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = current.copy(
                name = name,
                medium = medium,
                standard = standard,
                profileIconSeed = profileIconSeed
            )
            repository.insertUserAccount(updated)
            _currentUser.value = updated
            onSuccess()
        }
    }

    fun loginWithGoogle(
        uid: String,
        displayName: String?,
        selectedStandard: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val accountKey = "g_${uid.take(10)}"
            val existing = repository.getUserAccount(accountKey)
            val finalUser = if (existing != null) {
                if (existing.standard != selectedStandard && selectedStandard.isNotBlank()) {
                    existing.copy(standard = selectedStandard).also {
                        repository.insertUserAccount(it)
                    }
                } else {
                    existing
                }
            } else {
                UserAccount(
                    phoneNumber = accountKey,
                    name = displayName?.trim()?.ifBlank { null } ?: "વિદ્યાર્થી",
                    medium = "ગુજરાતી માધ્યમ",
                    standard = selectedStandard.ifBlank { "ધોરણ ૧૦" },
                    profileIconSeed = 1
                ).also {
                    repository.insertUserAccount(it)
                }
            }
            _selectedStandard.value = finalUser.standard
            _currentUser.value = finalUser
            repository.insertActiveSession(ActiveSession(phoneNumber = accountKey))
            onSuccess()
        }
    }

    fun restoreFromCloud(
        bundle: com.example.data.firebase.CloudRestoreBundle,
        context: Context,
        onDone: (Int) -> Unit
    ) {
        viewModelScope.launch {
            var imported = 0
            val existingBmKeys = bookmarkedTopics.value.map {
                "${it.subject}|${it.chapterName}|${it.topicName}"
            }.toSet()
            for (bm in bundle.bookmarks) {
                val key = "${bm.subject}|${bm.chapterName}|${bm.topicName}"
                if (key !in existingBmKeys) {
                    repository.insertBookmark(
                        BookmarkedTopic(
                            subject = bm.subject,
                            chapterName = bm.chapterName,
                            topicName = bm.topicName,
                            timestamp = bm.timestampMs
                        )
                    )
                    imported += 1
                }
            }

            val existingQuizKeys = quizResults.value.map {
                "${it.subject}|${it.quizTitle}|${it.score}|${it.totalQuestions}|${it.timestamp}"
            }.toSet()
            for (qz in bundle.quizResults) {
                val total = qz.totalQuestions.toInt().coerceAtLeast(1)
                val score = qz.score.toInt().coerceIn(0, total)
                val key = "${qz.subject}|${qz.quizTitle}|$score|$total|${qz.timestampMs}"
                if (key !in existingQuizKeys) {
                    repository.insertQuizResult(
                        QuizResult(
                            subject = qz.subject,
                            quizTitle = qz.quizTitle,
                            score = score,
                            totalQuestions = total,
                            timestamp = qz.timestampMs
                        )
                    )
                    imported += 1
                }
            }

            val existingSchKeys = scheduleItems.value.map {
                "${it.dayOfWeek}|${it.subject}|${it.timeSlot}|${it.taskDescription}"
            }.toSet()
            for (sch in bundle.schedules) {
                val key = "${sch.dayOfWeek}|${sch.subject}|${sch.timeSlot}|${sch.taskDescription}"
                if (key !in existingSchKeys) {
                    repository.insertScheduleItem(
                        ScheduleItem(
                            subject = sch.subject,
                            timeSlot = sch.timeSlot,
                            taskDescription = sch.taskDescription,
                            isCompleted = sch.completed,
                            dayOfWeek = sch.dayOfWeek
                        )
                    )
                    imported += 1
                }
            }

            val existingDoubtKeys = doubtMessages.value.map {
                "${it.sender}|${it.timestamp}|${it.message.trim()}"
            }.toSet()
            for (dm in bundle.doubtMessages.sortedBy { it.timestampMs }) {
                val msg = dm.message.trim()
                if (msg.isEmpty()) continue
                val key = "${dm.sender}|${dm.timestampMs}|$msg"
                if (key !in existingDoubtKeys) {
                    repository.insertDoubtMessage(
                        DoubtMessage(
                            sender = if (dm.sender == "AI") "AI" else "User",
                            message = msg,
                            timestamp = dm.timestampMs,
                            userPhone = _currentUser.value?.phoneNumber
                        )
                    )
                    imported += 1
                }
            }

            if (bundle.lectureProgress.isNotEmpty()) {
                val appCtx = context.applicationContext
                val localBookmarks = com.example.ai3d.Ai3dCoursePreferences.loadBookmarks(appCtx).toMutableList()
                val existingIds = localBookmarks.map { it.id }.toMutableSet()
                val completedKeys = com.example.ai3d.Ai3dCoursePreferences.loadCompletedKeys(appCtx).toMutableSet()
                var resumeMap = com.example.ai3d.Ai3dCoursePreferences.loadResumePositions(appCtx)

                for (lp in bundle.lectureProgress) {
                    val epKey = "cloud::${lp.subjectId}::${lp.chapterId}::${lp.courseModeId}::${lp.episodeIndex}"
                    if (lp.completed && epKey !in completedKeys) {
                        completedKeys.add(epKey)
                        imported += 1
                    }
                    if (lp.positionSec > 2L) {
                        val currentPos = resumeMap[epKey] ?: 0
                        if (lp.positionSec.toInt() > currentPos) {
                            resumeMap = com.example.ai3d.Ai3dCoursePreferences.saveResumePosition(
                                appCtx,
                                epKey,
                                lp.positionSec.toInt(),
                                resumeMap
                            )
                        }
                    }
                    if (lp.noteText.isNotBlank() && lp.id !in existingIds) {
                        localBookmarks.add(
                            com.example.ai3d.Ai3dBookmark(
                                id = lp.id,
                                episodeKey = epKey,
                                episodeIndex = lp.episodeIndex.toInt(),
                                timestampSeconds = lp.positionSec.toInt(),
                                noteText = lp.noteText,
                                subjectId = lp.subjectId,
                                chapterId = lp.chapterId,
                                chapterTitle = lp.chapterTitle,
                                courseModeId = lp.courseModeId
                            )
                        )
                        existingIds.add(lp.id)
                        imported += 1
                    }
                }
                com.example.ai3d.Ai3dCoursePreferences.saveBookmarks(appCtx, localBookmarks)
                com.example.ai3d.Ai3dCoursePreferences.saveCompletedKeys(appCtx, completedKeys)
            }

            onDone(imported)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.clearActiveSession()
        }
    }

    fun deleteAccount() {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            repository.deleteUserAccount(current.phoneNumber)
            repository.clearActiveSession()
        }
    }

    // --- Actions: Parental Controls & Activity Monitoring ---
    fun trackSubjectViewed(subjectName: String) {
        if (!sessionViewedSubjects.contains(subjectName)) {
            sessionViewedSubjects.add(subjectName)
        }
    }

    // --- Parent OTP Verification State ---
    private val _pendingParentOtpCode = MutableStateFlow<String?>(null)
    val pendingParentOtpCode: StateFlow<String?> = _pendingParentOtpCode.asStateFlow()

    private val _pendingParentPhone = MutableStateFlow<String?>(null)
    val pendingParentPhone: StateFlow<String?> = _pendingParentPhone.asStateFlow()

    /**
     * Generates and sends a 6-digit OTP to parent's mobile phone number
     */
    fun sendParentPhoneOtp(
        context: Context,
        phone: String,
        onSuccess: (cleanPhone: String) -> Unit,
        onError: (String) -> Unit
    ) {
        val digits = phone.filter { it.isDigit() }
        val clean = when {
            digits.startsWith("91") && digits.length > 10 -> digits.substring(2).take(10)
            digits.startsWith("0") && digits.length > 10 -> digits.substring(1).take(10)
            digits.length >= 10 -> digits.takeLast(10)
            else -> digits
        }

        if (clean.length != 10) {
            onError("કૃપા કરીને ૧૦ આંકડાનો સાચો મોબાઈલ નંબર દાખલ કરો.")
            return
        }

        val otp = (100000..999999).random().toString()
        _pendingParentOtpCode.value = otp
        _pendingParentPhone.value = clean

        val studentName = _currentUser.value?.name ?: "વિદ્યાર્થી"

        // 1. Send OTP directly via Cloud SMS Gateway REST API over internet
        viewModelScope.launch {
            try {
                CloudSmsGateway.sendOtpSmsViaCloud(
                    parentPhone = clean,
                    otp = otp,
                    studentName = studentName
                )
            } catch (e: Exception) {
                Log.e("SarthiVM", "Cloud SMS delivery error: ${e.localizedMessage}")
            }
        }

        // 2. Also attempt local device SMS Manager if SIM/permission available
        ParentNotificationHelper.sendDirectParentOtpSms(
            context = context,
            parentPhone = clean,
            otp = otp,
            studentName = studentName
        )

        onSuccess(clean)
    }

    /**
     * Dispatches the pending OTP directly to the parent's WhatsApp chat
     */
    fun sendPendingOtpViaWhatsApp(context: Context) {
        val phone = _pendingParentPhone.value ?: return
        val otp = _pendingParentOtpCode.value ?: return
        val studentName = _currentUser.value?.name ?: "વિદ્યાર્થી"
        val otpMessage = "સારથી વાલી ચકાસણી ઓટીપી (OTP): $otp\nનમસ્તે વાલીશ્રી, સારથી સ્માર્ટ સ્ટડી એપમાં $studentName ના અભ્યાસ મોનિટરિંગ માટે વાલી નંબર વેરિફાઈ કરવાનો સુરક્ષા OTP: $otp છે."
        ParentNotificationHelper.openWhatsAppMessage(context, phone, otpMessage)
    }

    /**
     * Dispatches the pending OTP directly via device's SMS app
     */
    fun sendPendingOtpViaSmsApp(context: Context) {
        val phone = _pendingParentPhone.value ?: return
        val otp = _pendingParentOtpCode.value ?: return
        val studentName = _currentUser.value?.name ?: "વિદ્યાર્થી"
        val otpMessage = "સારથી વાલી ચકાસણી ઓટીપી (OTP): $otp\nનમસ્તે વાલીશ્રી, સારથી સ્માર્ટ સ્ટડી એપમાં $studentName ના અભ્યાસ મોનિટરિંગ માટે વાલી નંબર વેરિફાઈ કરવાનો સુરક્ષા OTP: $otp છે."
        ParentNotificationHelper.openSmsComposer(context, phone, otpMessage)
    }

    /**
     * Verifies the OTP entered by parent, and if correct, saves parent settings.
     */
    fun verifyParentOtpAndSave(
        context: Context,
        enteredOtp: String,
        parentName: String = "વાલી (મમ્મી / પપ્પા)",
        parentPin: String = "",
        isParentLockActive: Boolean = false,
        enableOpen: Boolean = true,
        enableClose: Boolean = true,
        enableWhatsAppAlert: Boolean = true,
        enableMonthlyPdf: Boolean = true,
        onSuccess: (Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        val expectedOtp = _pendingParentOtpCode.value
        val pendingPhone = _pendingParentPhone.value

        if (expectedOtp == null || pendingPhone == null) {
            onError("કોઈ સક્રિય OTP મળ્યો નથી. કૃપા કરીને ફરી OTP મોકલો.")
            return
        }

        if (enteredOtp.trim() != expectedOtp) {
            onError("ખોટો OTP દાખલ કર્યો છે! કૃપા કરીને SMS માં આવેલ સાચો ૬-અંકનો OTP દાખલ કરો.")
            return
        }

        // OTP matched! Save parent settings now
        saveParentSettings(
            context = context,
            parentPhone = pendingPhone,
            parentName = parentName,
            parentPin = parentPin,
            isParentLockActive = isParentLockActive,
            enableOpen = enableOpen,
            enableClose = enableClose,
            enableWhatsAppAlert = enableWhatsAppAlert,
            enableMonthlyPdf = enableMonthlyPdf,
            onSuccess = { smsSent ->
                _pendingParentOtpCode.value = null
                _pendingParentPhone.value = null
                onSuccess(smsSent)
            }
        )
    }

    fun saveParentSettings(
        context: Context,
        parentPhone: String,
        parentName: String,
        parentPin: String = "",
        isParentLockActive: Boolean = true,
        enableOpen: Boolean = true,
        enableClose: Boolean = true,
        enableWhatsAppAlert: Boolean = true,
        enableMonthlyPdf: Boolean = true,
        onSuccess: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val cleanPhone = parentPhone.trim().replace("[^0-9+]".toRegex(), "")
            val settings = ParentSettings(
                id = 1,
                parentPhone = cleanPhone,
                parentName = if (parentName.isBlank()) "વાલી (મમ્મી / પપ્પા)" else parentName.trim(),
                parentPin = parentPin.trim(),
                isParentLockActive = if (parentPin.isNotBlank()) isParentLockActive else false,
                enableOpenAlert = enableOpen,
                enableCloseAlert = enableClose,
                enableWhatsAppAlert = enableWhatsAppAlert,
                enableMonthlyPdf = enableMonthlyPdf,
                lastUpdated = System.currentTimeMillis()
            )
            _parentSettings.value = settings
            repository.saveParentSettings(settings)

            // Instantly send activation message to parent via SMS and WhatsApp
            val studentName = _currentUser.value?.name ?: "વિદ્યાર્થી"
            val studentStd = _currentUser.value?.standard?.takeIf { it.isNotBlank() } ?: _selectedStandard.value
            val timeFormatter = SimpleDateFormat("hh:mm a, dd/MM/yyyy", Locale.forLanguageTag("gu-IN"))
            val formattedTime = timeFormatter.format(Date())

            val activationMessage = buildString {
                append("સારથી સુરક્ષા એલર્ટ: {મોબાઈલ નંબર સેવ થયો}\n")
                append("નમસ્તે વાલીશ્રી, સારથી સ્માર્ટ સ્ટડી એપમાં તમારો મોબાઈલ નંબર સુરક્ષા અને પ્રગતિ મોનિટરિંગ માટે સફળતાપૂર્વક સાચવી લેવાયો છે.\n")
                append("• વિદ્યાર્થી: $studentName ($studentStd)\n")
                append("• વાલી સુરક્ષા લૉક: ${if (parentPin.isNotBlank()) "સક્રિય (PIN પ્રોટેક્ટેડ 🔒)" else "સામાન્ય"}\n")
                append("• WhatsApp ઓટો એલર્ટ: ${if (enableWhatsAppAlert) "ચાલુ 💬" else "બંધ"}\n")
                append("• ઓપન એપ એલર્ટ: ${if (enableOpen) "ચાલુ" else "બંધ"}\n")
                append("• ક્લોઝ અભ્યાસ સારાંશ: ${if (enableClose) "ચાલુ" else "બંધ"}\n")
                append("• માસિક PDF રિપોર્ટ: ${if (enableMonthlyPdf) "ચાલુ" else "બંધ"}\n")
                append("સમય: $formattedTime\n")
                append("હવે બાળકના અભ્યાસની તમામ માહિતી આપના WhatsApp/SMS પર મળતી રહેશે. 👍")
            }

            val smsDispatched = ParentNotificationHelper.dispatchParentMessage(
                context = context,
                parentPhone = cleanPhone,
                messageText = activationMessage,
                title = "સારથી સુરક્ષા: વાલી નંબર સેવ થયો",
                autoLaunchWhatsApp = false
            )

            repository.insertParentAlertLog(
                ParentAlertLog(
                    alertType = "ACTIVATION",
                    message = activationMessage,
                    recipientPhone = cleanPhone
                )
            )

            onSuccess(smsDispatched)
        }
    }

    /**
     * Verifies parent PIN before allowing edits or deletion
     */
    fun verifyParentPin(pin: String): Boolean {
        val currentSettings = _parentSettings.value ?: return true
        if (currentSettings.parentPin.isBlank()) return true
        return currentSettings.parentPin == pin.trim()
    }

    /**
     * Safely remove parent settings only if PIN is verified
     */
    fun removeParentNumber(
        enteredPin: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val settings = repository.getParentSettings()
            if (settings == null || settings.parentPhone.isBlank()) {
                onResult(true, "કોઈ વાલી નંબર સેટ નથી.")
                return@launch
            }

            if (settings.parentPin.isNotBlank() && settings.parentPin != enteredPin.trim()) {
                onResult(false, "ખોટો વાલી સુરક્ષા પિન (PIN) છે! બાળક વાલી નંબર હટાવી શકશે નહીં.")
                return@launch
            }

            // PIN verified or no PIN was set -> Clear settings
            val cleared = ParentSettings(
                id = 1,
                parentPhone = "",
                parentName = "વાલી (મમ્મી / પપ્પા)",
                parentPin = "",
                isParentLockActive = false,
                enableOpenAlert = true,
                enableCloseAlert = true,
                enableWhatsAppAlert = true,
                enableMonthlyPdf = true,
                lastUpdated = System.currentTimeMillis()
            )
            _parentSettings.value = cleared
            repository.saveParentSettings(cleared)
            onResult(true, "વાલી નંબર સફળતાપૂર્વક હટાવી લેવાયો.")
        }
    }

    fun openParentWhatsApp(context: Context, customMsg: String? = null) {
        viewModelScope.launch {
            val settings = repository.getParentSettings() ?: return@launch
            if (settings.parentPhone.isBlank()) return@launch

            val studentName = _currentUser.value?.name ?: "વિદ્યાર્થી"
            val defaultMsg = "નમસ્તે વાલીશ્રી, સારથી સ્માર્ટ સ્ટડી એપમાં $studentName નો સુરક્ષા નંબર સેટ કરેલ છે. આ નંબર પર નિયમિત અભ્યાસ અપડેટ્સ મળતા રહેશે."
            ParentNotificationHelper.openWhatsAppMessage(
                context = context,
                parentPhone = settings.parentPhone,
                messageText = customMsg ?: defaultMsg
            )
        }
    }

    fun openParentSmsApp(context: Context, customMsg: String? = null) {
        viewModelScope.launch {
            val settings = repository.getParentSettings() ?: return@launch
            if (settings.parentPhone.isBlank()) return@launch

            val studentName = _currentUser.value?.name ?: "વિદ્યાર્થી"
            val defaultMsg = "નમસ્તે વાલીશ્રી, સારથી સ્માર્ટ સ્ટડી એપમાં $studentName નો સુરક્ષા નંબર સેટ કરેલ છે."
            ParentNotificationHelper.openSmsComposer(
                context = context,
                parentPhone = settings.parentPhone,
                messageText = customMsg ?: defaultMsg
            )
        }
    }

    /**
     * Dispatched when child opens the app - automatic WhatsApp and SMS dispatch
     */
    fun onAppOpened(context: Context) {
        if (hasDispatchedOpenNotification) return
        hasDispatchedOpenNotification = true

        viewModelScope.launch {
            val settings = repository.getParentSettings() ?: return@launch
            if (settings.parentPhone.isBlank() || !settings.enableOpenAlert) return@launch

            val studentName = _currentUser.value?.name ?: "તમારું બાળક"
            val studentStd = _currentUser.value?.standard?.takeIf { it.isNotBlank() } ?: _selectedStandard.value
            val timeFormatter = SimpleDateFormat("hh:mm a, dd/MM/yyyy", Locale.forLanguageTag("gu-IN"))
            val formattedTime = timeFormatter.format(Date())

            val message = "સારથી એલર્ટ: {open app}\nનમસ્તે વાલીશ્રી, તમારા બાળક $studentName એ સારથી સ્માર્ટ સ્ટડી એપમાં $studentStd નો અભ્યાસ શરૂ કર્યો છે.\nતારીખ & સમય: $formattedTime"

            ParentNotificationHelper.dispatchParentMessage(
                context = context,
                parentPhone = settings.parentPhone,
                messageText = message,
                title = "સારથી એલર્ટ: એપ શરૂ થઈ {open app}",
                autoLaunchWhatsApp = false
            )

            repository.insertParentAlertLog(
                ParentAlertLog(
                    alertType = "OPEN",
                    message = message,
                    recipientPhone = settings.parentPhone
                )
            )
        }
    }

    /**
     * Dispatched when child closes/leaves the app with full session summary in Gujarati
     */
    fun onAppClosed(context: Context) {
        viewModelScope.launch {
            val settings = repository.getParentSettings() ?: return@launch
            if (settings.parentPhone.isBlank() || !settings.enableCloseAlert) return@launch

            val studentName = _currentUser.value?.name ?: "બાળક"
            val studentStd = _currentUser.value?.standard?.takeIf { it.isNotBlank() } ?: _selectedStandard.value
            val durationMinutes = maxOf(1, ((System.currentTimeMillis() - sessionStartTime) / 60000).toInt())
            val subjectsSummary = if (sessionViewedSubjects.isNotEmpty()) {
                sessionViewedSubjects.joinToString(", ")
            } else {
                "સામાન્ય પુનરાવર્તન"
            }

            val message = buildString {
                append("સારથી એલર્ટ: {close app}\n")
                append("વિદ્યાર્થી: $studentName ($studentStd)\n")
                append("• અભ્યાસ સમય: $durationMinutes મિનિટ\n")
                append("• વાંચેલા વિષયો: $subjectsSummary\n")
                append("• આપેલી કસોટી: $sessionQuizzesCount\n")
                append("• પૂછેલી AI શંકાઓ: $sessionDoubtsCount\n")
                append("બાળકે આજનું અભ્યાસ સત્ર સફળતાપૂર્વક પૂર્ણ કર્યું છે. 👍")
            }

            ParentNotificationHelper.dispatchParentMessage(
                context = context,
                parentPhone = settings.parentPhone,
                messageText = message,
                title = "સારથી એલર્ટ: અભ્યાસ સત્ર સારાંશ {close app}",
                autoLaunchWhatsApp = false
            )

            repository.insertParentAlertLog(
                ParentAlertLog(
                    alertType = "CLOSE",
                    message = message,
                    recipientPhone = settings.parentPhone
                )
            )
        }
    }

    /**
     * Test notification sender for parents
     */
    fun testSendParentAlert(context: Context, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val settings = repository.getParentSettings()
            val phone = settings?.parentPhone ?: ""
            if (phone.isBlank()) {
                onResult(false)
                return@launch
            }

            val studentName = _currentUser.value?.name ?: "વિદ્યાર્થી"
            val testMsg = "સારથી વાલી ટેસ્ટ મેસેજ: {test connection}\nનમસ્તે, સારથી સ્માર્ટ સ્ટડી એપમાં વાલી સુરક્ષા એલર્ટ સફળતાપૂર્વક સેટ થઈ ગયું છે. હવે $studentName ના અભ્યાસની તમામ માહિતી તમને મળતી રહેશે."

            val sent = ParentNotificationHelper.dispatchParentMessage(
                context = context,
                parentPhone = phone,
                messageText = testMsg,
                title = "સારથી વાલી ટેસ્ટ એલર્ટ"
            )

            repository.insertParentAlertLog(
                ParentAlertLog(
                    alertType = "MANUAL",
                    message = testMsg,
                    recipientPhone = phone
                )
            )
            onResult(sent)
        }
    }

    /**
     * One-tap WhatsApp progress summary including streak, 3D mastery, quiz avg & weak topics.
     */
    fun sendParentWhatsAppProgressSummary(context: Context) {
        viewModelScope.launch {
            val settings = repository.getParentSettings() ?: return@launch
            if (settings.parentPhone.isBlank()) return@launch
            val studentName = _currentUser.value?.name ?: "વિદ્યાર્થી"
            val studentStd = _currentUser.value?.standard?.takeIf { it.isNotBlank() } ?: _selectedStandard.value
            val summary3d = com.example.ai3d.Ai3dCoursePreferences.loadProgressSummary(context)
            val mcqScores = com.example.ai3d.Ai3dCoursePreferences.loadChapterMcqBestScores(context)
            val weakTopics = mcqScores.entries
                .filter { it.value < 70 }
                .map { it.key.substringAfterLast('_').replace('-', ' ') }
            val msg = MonthlyReportPdfGenerator.buildParentWhatsAppProgressSummary(
                studentName = studentName,
                standard = studentStd,
                quizResults = quizResults.value,
                scheduleItems = scheduleItems.value,
                doubtMessages = doubtMessages.value,
                progressSummary = summary3d,
                weakTopics = weakTopics
            )
            ParentNotificationHelper.openWhatsAppMessage(
                context = context,
                parentPhone = settings.parentPhone,
                messageText = msg
            )
        }
    }

    /**
     * Generates and triggers Android Share Sheet for 1-Month PDF Progress Report
     * including 3D mastery badges, daily streak, and weak topics.
     */
    fun generateAndShareMonthlyProgressPdf(context: Context) {
        viewModelScope.launch {
            val currentSettings = repository.getParentSettings()
            val user = _currentUser.value
            val quizzes = quizResults.value
            val schedules = scheduleItems.value
            val doubts = doubtMessages.value
            val bookmarks = bookmarkedTopics.value
            val summary3d = com.example.ai3d.Ai3dCoursePreferences.loadProgressSummary(context)
            val mcqScores = com.example.ai3d.Ai3dCoursePreferences.loadChapterMcqBestScores(context)
            val weakTopics = mcqScores.entries
                .filter { it.value < 70 }
                .map { it.key.substringAfterLast('_').replace('-', ' ') }

            val pdfFile = MonthlyReportPdfGenerator.generateMonthlyProgressPdf(
                context = context,
                user = user,
                parentPhone = currentSettings?.parentPhone ?: "",
                quizResults = quizzes,
                scheduleItems = schedules,
                doubtMessages = doubts,
                bookmarkedTopics = bookmarks,
                progressSummary = summary3d,
                weakTopics = weakTopics
            )

            if (pdfFile != null) {
                MonthlyReportPdfGenerator.sharePdfReport(
                    context = context,
                    pdfFile = pdfFile,
                    studentName = user?.name ?: "વિદ્યાર્થી"
                )

                if (currentSettings?.parentPhone?.isNotBlank() == true) {
                    repository.insertParentAlertLog(
                        ParentAlertLog(
                            alertType = "MONTHLY_PDF",
                            message = "માસિક વિદ્યાર્થી પ્રગતિ અહેવાલ (PDF + 3D માસ્ટરી) તૈયાર કરી વાલી સાથે શેર કરવામાં આવ્યો.",
                            recipientPhone = currentSettings.parentPhone
                        )
                    )
                }
            }
        }
    }

    fun clearParentAlertLogs() {
        viewModelScope.launch {
            repository.clearAllParentAlertLogs()
        }
    }

    // --- Offline Material Download & Room Caching Actions ---

    fun downloadTopic(subject: Subject, chapter: Chapter, topic: Topic, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.cacheTopic(subject, chapter, topic)
            onComplete?.invoke()
        }
    }

    fun downloadChapter(subject: Subject, chapter: Chapter, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.cacheChapter(subject, chapter)
            onComplete?.invoke()
        }
    }

    fun downloadSubject(subject: Subject, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.cacheSubject(subject)
            onComplete?.invoke()
        }
    }

    fun deleteDownloadedTopic(topicId: String) {
        viewModelScope.launch {
            repository.deleteCachedTopic(topicId)
        }
    }

    fun deleteDownloadedChapter(chapterId: String) {
        viewModelScope.launch {
            repository.deleteCachedChapter(chapterId)
        }
    }

    fun downloadStudyMaterialItem(item: com.example.data.model.GujaratiStudyMaterialItem, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.cacheStudyMaterialItem(item)
            onComplete?.invoke()
        }
    }

    fun clearAllDownloadedMaterials() {
        viewModelScope.launch {
            repository.clearAllDownloadedMaterials()
        }
    }

    // --- AI 3D Animated Learning Studio (Std 1-12) ---

    val savedAi3dLessons: StateFlow<List<Ai3dLessonRecord>> = repository.allAi3dLessons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _ai3dUiState = MutableStateFlow<Ai3dGenerationUiState>(Ai3dGenerationUiState.Idle)
    val ai3dUiState: StateFlow<Ai3dGenerationUiState> = _ai3dUiState.asStateFlow()

    private val _ai3dServerSettings = MutableStateFlow(Ai3dServerSettings())
    val ai3dServerSettings: StateFlow<Ai3dServerSettings> = _ai3dServerSettings.asStateFlow()

    fun updateAi3dServerSettings(settings: Ai3dServerSettings) {
        _ai3dServerSettings.value = settings
    }

    fun resetAi3dUiState() {
        _ai3dUiState.value = Ai3dGenerationUiState.Idle
    }

    fun openFallbackLivePlan(plan: Ai3dLessonPlan) {
        _ai3dUiState.value = Ai3dGenerationUiState.Ready(
            plan = plan,
            localVideoFile = null,
            loadedFromCache = false
        )
    }

    fun checkCachedLessonForSelection(
        standard: String,
        subjectId: String,
        chapterId: String,
        teacherGender: TeacherGender,
        videoStyle: com.example.data.model.VideoVisualStyle = com.example.data.model.VideoVisualStyle.STORYBOOK_REEL_9_16
    ) {
        if (_ai3dUiState.value is Ai3dGenerationUiState.Generating) return
        viewModelScope.launch {
            val key = Ai3dLessonScriptEngine.buildLessonKey(standard, subjectId, chapterId, teacherGender, videoStyle)
            val cached = repository.getAi3dLesson(key)
            if (cached != null) {
                val parsed = Ai3dLessonScriptEngine.fromJson(cached.scriptJson)
                val file = cached.localVideoPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() && it.length() > 1024L }
                if (parsed != null) {
                    _ai3dUiState.value = Ai3dGenerationUiState.Ready(
                        plan = parsed,
                        localVideoFile = file,
                        loadedFromCache = true
                    )
                    return@launch
                }
            }
            val currentReady = _ai3dUiState.value as? Ai3dGenerationUiState.Ready
            if (currentReady != null && currentReady.plan.lessonKey != key) {
                _ai3dUiState.value = Ai3dGenerationUiState.Idle
            }
        }
    }

    fun loadCachedAi3dLesson(record: Ai3dLessonRecord) {
        val parsed = Ai3dLessonScriptEngine.fromJson(record.scriptJson)
        if (parsed == null) {
            _ai3dUiState.value = Ai3dGenerationUiState.Error("સેવ કરેલા પાઠનો ડેટા વાંચી શકાયો નહીં. કૃપા કરીને ફરી જનરેટ કરો.")
            return
        }
        val file = record.localVideoPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() && it.length() > 1024L }
        _ai3dUiState.value = Ai3dGenerationUiState.Ready(
            plan = parsed,
            localVideoFile = file,
            loadedFromCache = true
        )
    }

    fun generateOrLoad3dLesson(
        context: Context,
        standard: String,
        subject: Subject,
        chapter: Chapter,
        teacherGender: TeacherGender,
        forceRegenerate: Boolean = false,
        includeSubtitlesInVideo: Boolean = true,
        includeVoiceAndMusic: Boolean = true,
        prewarmedTts: GujaratiTtsController? = null,
        videoStyle: com.example.data.model.VideoVisualStyle = com.example.data.model.VideoVisualStyle.STORYBOOK_REEL_9_16
    ) {
        if (_ai3dUiState.value is Ai3dGenerationUiState.Generating) return

        viewModelScope.launch {
            val lessonKey = Ai3dLessonScriptEngine.buildLessonKey(
                standard = standard,
                subjectId = subject.id,
                chapterId = chapter.id,
                teacherGender = teacherGender,
                videoStyle = videoStyle
            )

            if (!forceRegenerate) {
                val cached = repository.getAi3dLesson(lessonKey)
                if (cached != null) {
                    val parsed = Ai3dLessonScriptEngine.fromJson(cached.scriptJson)
                    val cachedFile = cached.localVideoPath.takeIf { it.isNotBlank() }
                        ?.let { File(it) }
                        ?.takeIf { it.exists() && it.length() > 1024L }
                    if (parsed != null && cachedFile != null) {
                        _ai3dUiState.value = Ai3dGenerationUiState.Ready(
                            plan = parsed,
                            localVideoFile = cachedFile,
                            loadedFromCache = true
                        )
                        return@launch
                    }
                }
            }

            var temporaryTts: GujaratiTtsController? = null
            try {
                _ai3dUiState.value = Ai3dGenerationUiState.Generating(
                    progress = 8,
                    stage = "GSEB પાઠ્યપુસ્તક (${chapter.title}) ના પ્રમાણિત મુદ્દાઓ વંચાઈ રહ્યા છે..."
                )

                val plan = Ai3dLessonScriptEngine.generateLessonPlan(
                    standard = standard,
                    subject = subject,
                    chapter = chapter,
                    teacherGender = teacherGender,
                    serverSettings = _ai3dServerSettings.value,
                    videoStyle = videoStyle
                )

                _ai3dUiState.value = Ai3dGenerationUiState.Generating(
                    progress = 20,
                    stage = "${plan.scenes.size} દ્રશ્યો તૈયાર (${plan.aiBackendUsed}) • ૩D સ્ટુડિયો શરૂ થઈ રહ્યો છે..."
                )

                val exportResult: Pair<File?, Boolean> = if (plan.remoteVideoUrl.isNotBlank()) {
                    _ai3dUiState.value = Ai3dGenerationUiState.Generating(
                        progress = 45,
                        stage = "Blender + Ollama સર્વર પરથી ૩D MP4 વિડિયો ડાઉનલોડ થઈ રહ્યો છે..."
                    )
                    Ai3dVideoExporter.downloadRemoteMp4(context, plan.remoteVideoUrl, plan.lessonKey) to true
                } else {
                    if (includeVoiceAndMusic) {
                        temporaryTts = prewarmedTts ?: GujaratiTtsController(context)
                    }
                    val exported = Ai3dVideoExporter.exportLessonToMp4(
                        context = context,
                        plan = plan,
                        ttsController = temporaryTts,
                        includeSubtitlesInVideo = includeSubtitlesInVideo,
                        includeVoiceAndMusic = includeVoiceAndMusic,
                        onProgress = { pct, stageLabel ->
                            _ai3dUiState.value = Ai3dGenerationUiState.Generating(pct, stageLabel)
                        }
                    )
                    exported?.videoFile to (exported?.hasBakedVoice ?: false)
                }

                val finalVideoFile = exportResult.first
                val updatedPlan = plan.copy(hasBakedVoice = exportResult.second)

                if (finalVideoFile != null && finalVideoFile.exists() && finalVideoFile.length() > 1024L) {
                    val record = Ai3dLessonRecord(
                        lessonKey = updatedPlan.lessonKey,
                        standard = updatedPlan.standard,
                        subjectId = updatedPlan.subjectId,
                        subjectName = updatedPlan.subjectName,
                        chapterId = updatedPlan.chapterId,
                        chapterTitle = updatedPlan.chapterTitle,
                        teacherGender = updatedPlan.teacherGender,
                        conceptType = updatedPlan.primaryConcept,
                        scriptJson = Ai3dLessonScriptEngine.toJson(updatedPlan),
                        localVideoPath = finalVideoFile.absolutePath,
                        remoteVideoUrl = updatedPlan.remoteVideoUrl,
                        durationSeconds = updatedPlan.totalDurationSeconds,
                        aiBackendUsed = updatedPlan.aiBackendUsed,
                        generatedAt = System.currentTimeMillis()
                    )
                    repository.saveAi3dLesson(record)
                    _ai3dUiState.value = Ai3dGenerationUiState.Ready(
                        plan = updatedPlan,
                        localVideoFile = finalVideoFile,
                        loadedFromCache = false
                    )
                } else {
                    _ai3dUiState.value = Ai3dGenerationUiState.Error(
                        message = "ઓફલાઇન MP4 ફાઇલ એન્કોડ કરવામાં મુશ્કેલી આવી. તમે ફરી પ્રયાસ (Retry) કરી શકો છો અથવા સીધો Live 3D સ્ટેજ પાઠ જોઈ શકો છો.",
                        fallbackPlan = updatedPlan
                    )
                }
            } catch (e: Exception) {
                Log.e("SarthiAi3d", "Failed to generate 3D lesson", e)
                _ai3dUiState.value = Ai3dGenerationUiState.Error(
                    message = "૩D પાઠ બનાવવામાં ક્ષતિ આવી: ${e.localizedMessage ?: "અજાણી ભૂલ"}. કૃપા કરીને ફરી પ્રયાસ કરો."
                )
            } finally {
                if (prewarmedTts == null) {
                    temporaryTts?.shutdown()
                }
            }
        }
    }

    fun deleteSaved3dLesson(record: Ai3dLessonRecord) {
        viewModelScope.launch {
            try {
                if (record.localVideoPath.isNotBlank()) {
                    val f = File(record.localVideoPath)
                    if (f.exists()) f.delete()
                }
            } catch (_: Exception) {
            }
            repository.deleteAi3dLesson(record.lessonKey)
            val currentReady = _ai3dUiState.value as? Ai3dGenerationUiState.Ready
            if (currentReady?.plan?.lessonKey == record.lessonKey) {
                _ai3dUiState.value = Ai3dGenerationUiState.Idle
            }
        }
    }

    fun shareAi3dVideo(context: Context, videoFile: File, chapterTitle: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                videoFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "GSEB 3D પાઠ: $chapterTitle")
                putExtra(Intent.EXTRA_TEXT, "સારથી GSEB AI 3D Learning દ્વારા બનાવેલો '$chapterTitle' નો વિડિયો જુઓ!")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "૩D વિડિયો શેર કરો"))
        } catch (_: Exception) {
        }
    }
}

// --- Factory ---

class SarthiViewModelFactory(private val repository: SarthiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SarthiViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SarthiViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
