package com.example.data.repository

import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.InlineData
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.api.ThinkingConfig
import com.example.data.database.ActiveSession
import com.example.data.database.BookmarkedTopic
import com.example.data.database.DoubtMessage
import com.example.data.database.DownloadedMaterial
import com.example.data.database.ParentAlertLog
import com.example.data.database.ParentSettings
import com.example.data.database.QuizResult
import com.example.data.database.ScheduleItem
import com.example.data.database.SarthiDao
import com.example.data.database.UserAccount
import com.example.data.model.Chapter
import com.example.data.model.Subject
import com.example.data.model.Topic
import com.example.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SarthiRepository(private val sarthiDao: SarthiDao) {

    // --- Schedule Items ---
    val allScheduleItems: Flow<List<ScheduleItem>> = sarthiDao.getAllScheduleItems()

    fun getScheduleForDay(day: String): Flow<List<ScheduleItem>> = sarthiDao.getScheduleForDay(day)

    suspend fun insertScheduleItem(item: ScheduleItem) {
        sarthiDao.insertScheduleItem(item)
    }

    suspend fun updateScheduleItem(item: ScheduleItem) {
        sarthiDao.updateScheduleItem(item)
    }

    suspend fun deleteScheduleItemById(id: Int) {
        sarthiDao.deleteScheduleItemById(id)
    }

    suspend fun updateCompletionStatus(id: Int, isCompleted: Boolean) {
        sarthiDao.updateCompletionStatus(id, isCompleted)
    }

    // --- Quiz Results ---
    val allQuizResults: Flow<List<QuizResult>> = sarthiDao.getAllQuizResults()

    suspend fun insertQuizResult(result: QuizResult) {
        sarthiDao.insertQuizResult(result)
    }

    // --- Bookmarked Topics ---
    val allBookmarkedTopics: Flow<List<BookmarkedTopic>> = sarthiDao.getAllBookmarkedTopics()

    suspend fun insertBookmark(bookmark: BookmarkedTopic) {
        sarthiDao.insertBookmark(bookmark)
    }

    suspend fun deleteBookmark(subject: String, chapterName: String, topicName: String) {
        sarthiDao.deleteBookmark(subject, chapterName, topicName)
    }

    suspend fun isBookmarked(subject: String, chapterName: String, topicName: String): Boolean {
        return sarthiDao.isBookmarked(subject, chapterName, topicName)
    }

    // --- Gemini AI Doubt Solver Service (High Speed Turbo Engine) ---
    private val aiResponseCache = java.util.concurrent.ConcurrentHashMap<String, String>()

    suspend fun askSarthiAi(prompt: String, standard: String = "ધોરણ ૧૦"): String {
        val cleanPrompt = prompt.trim()
        val normStd = com.example.data.model.PaperGeneratorRepository.normalizeStandard(standard)
        val cacheKey = "$normStd::${cleanPrompt.lowercase()}"

        // 1. Instant Cache Hit (0ms latency for repeated queries)
        aiResponseCache[cacheKey]?.let { cachedAnswer ->
            return cachedAnswer
        }

        // 2. Instant Local Match with Verified GSEB Textbook Curriculum for this standard
        val lowerPrompt = cleanPrompt.lowercase()
        val queryTokens = lowerPrompt.split(" ", ",", ".", "?", "!", ":", "-", "(", ")")
            .map { it.trim() }
            .filter { it.length >= 3 }
            .distinct()

        val stdSubjects = com.example.data.model.StudyRepository.getSubjectsForStandard(standard)
        var bestSubjectName = ""
        var bestChapterTitle = ""
        var bestTopic: Topic? = null
        var bestScore = 0

        stdSubjects.forEach { subject ->
            subject.chapters.forEach { chapter ->
                chapter.topics.forEach { topic ->
                    val haystack = "${subject.name} ${chapter.title} ${topic.name} ${topic.content} ${topic.keyPoints.joinToString(" ")}".lowercase()
                    var score = 0
                    if (lowerPrompt.contains(topic.name.lowercase())) score += 5
                    if (lowerPrompt.contains(chapter.title.lowercase())) score += 3
                    queryTokens.forEach { tok ->
                        if (haystack.contains(tok)) score += 1
                    }
                    if (score > bestScore) {
                        bestScore = score
                        bestSubjectName = subject.name
                        bestChapterTitle = chapter.title
                        bestTopic = topic
                    }
                }
            }
        }

        val matchedMaterial = if (normStd == "10") {
            com.example.data.model.GujaratiStudyMaterialRepository.masterStudyMaterials.firstOrNull { item ->
                lowerPrompt.contains(item.title.lowercase()) ||
                    (lowerPrompt.contains("પાયથાગોરસ") && item.title.contains("પ્રમેય")) ||
                    (lowerPrompt.contains("ઓહ્મ") && item.id.contains("ohm")) ||
                    (lowerPrompt.contains("હૃદય") && item.id.contains("heart")) ||
                    (lowerPrompt.contains("વૈષ્ણવજન") && item.id.contains("vaishnavjan")) ||
                    (lowerPrompt.contains("સમાસ") && item.id.contains("samasa")) ||
                    (lowerPrompt.contains("અંકગણિત") && item.id.contains("reals"))
            }
        } else null

        val textbookFallback = when {
            bestTopic != null && bestScore >= 2 -> {
                val t = bestTopic!!
                val kpSection = if (t.keyPoints.isNotEmpty()) {
                    "\n\n**મહત્વના મુદ્દાઓ:**\n• " + t.keyPoints.joinToString("\n• ")
                } else ""
                "📘 **$standard ($bestSubjectName) — $bestChapterTitle**\n**${t.name}**\n\n${t.content}$kpSection"
            }
            matchedMaterial != null -> {
                "⚡ સારથી પાઠ્યપુસ્તક સહાય ($standard):\n\n**${matchedMaterial.title}** (${matchedMaterial.chapterTitle})\n\n${matchedMaterial.content}\n\n**મહત્વપૂર્ણ મુદ્દાઓ:**\n• " + matchedMaterial.keyPoints.joinToString("\n• ")
            }
            else -> null
        }

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            if (textbookFallback != null) {
                aiResponseCache[cacheKey] = textbookFallback
                return textbookFallback
            }
            return "ભૂલ: કૃપા કરીને AI Studio ના સેટીંગ્સમાં (Secrets Panel) તમારી Gemini API Key સેટ કરો, જેથી સારથી AI સક્રિય થઈ શકે."
        }

        val groundedContext = if (bestTopic != null && bestScore >= 2) {
            "\n\nRelevant GSEB Textbook Context ($standard - $bestSubjectName - $bestChapterTitle):\n" +
                "Topic: ${bestTopic!!.name}\n${bestTopic!!.content.take(700)}"
        } else if (matchedMaterial != null) {
            "\n\nRelevant GSEB Textbook Context ($standard - ${matchedMaterial.subjectName}):\n" +
                "${matchedMaterial.title}\n${matchedMaterial.content.take(700)}"
        } else {
            ""
        }

        // 3. Fast Configured Request strictly aligned to the active standard's GSEB textbook
        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = cleanPrompt)
                    )
                )
            ),
            generationConfig = GenerationConfig(
                temperature = 0.3f,
                topP = 0.85f,
                topK = 20,
                maxOutputTokens = 900,
                thinkingConfig = ThinkingConfig(thinkingLevel = "low")
            ),
            systemInstruction = Content(
                parts = listOf(
                    Part(
                        text = "You are 'સારથી AI' (Sarthi AI), an expert tutor strictly following Gujarat State School Textbook Board (GCERT / GSEB) Gujarati Medium textbooks for $standard. " +
                                "Answer directly, concisely, and accurately in simple Gujarati strictly aligned with the official GSEB textbook syllabus for $standard. " +
                                "Present formulas, core definitions, and step-by-step points immediately without filler phrases. " +
                                "Use clean bullet points and bold key terms.$groundedContext"
                    )
                )
            )
        )

        // 4. Multi-tier fast execution: Flash-Lite -> Flash-Latest -> Flash 3.5
        return try {
            val response = try {
                RetrofitClient.service.generateContentLite(apiKey, request)
            } catch (eLite: Exception) {
                try {
                    RetrofitClient.service.generateContentFlashLatest(apiKey, request)
                } catch (eFlashLatest: Exception) {
                    RetrofitClient.service.generateContent(apiKey, request)
                }
            }

            val answer = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: (textbookFallback ?: "માફ કરશો, હું આ પ્રશ્નનો ઉત્તર શોધી શક્યો નથી. કૃપા કરીને ફરીથી પૂછો.")

            aiResponseCache[cacheKey] = answer
            answer
        } catch (e: java.net.UnknownHostException) {
            textbookFallback?.let { "⚡ [ઓફલાઇન પાઠ્યપુસ્તક ઉત્તર]\n\n$it" }
                ?: "ભૂલ: કોઈ ઇન્ટરનેટ કનેક્શન નથી. કૃપા કરીને તમારું ઇન્ટરનેટ જોડાણ (Wi-Fi અથવા મોબાઇલ ડેટા) ચાલુ કરો અને ફરી પ્રયાસ કરો."
        } catch (e: java.net.SocketTimeoutException) {
            textbookFallback ?: "ભૂલ: સર્વર જોડાણ સમયસીમા સમાપ્ત થઈ ગઈ છે. કૃપા કરીને ફરીથી પ્રયાસ કરો."
        } catch (e: retrofit2.HttpException) {
            if (e.code() == 400 || e.code() == 403) {
                textbookFallback ?: "ભૂલ: અમાન્ય API કી. કૃપા કરીને AI Studio ના સેટીંગ્સમાં સાચી Gemini API Key ઉમેરો."
            } else {
                textbookFallback ?: "ભૂલ: સર્વર તરફથી ક્ષતિ મળી (કોડ: ${e.code()})."
            }
        } catch (e: Exception) {
            textbookFallback ?: "ભૂલ: નેટવર્ક જોડાણ ખોરવાયું છે: ${e.localizedMessage ?: "ઇન્ટરનેટ તપાસો."}"
        }
    }

    suspend fun askSarthiAiWithImage(
        prompt: String,
        standard: String,
        imageBase64: String,
        mimeType: String = "image/jpeg"
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "📷 ફોટો વાંચવા માટે કૃપા કરીને AI Studio ના Secrets Panel માં GEMINI_API_KEY સેટ કરો, અથવા પ્રશ્ન ટાઈપ કરીને પૂછો."
        }
        val cleanPrompt = prompt.trim().ifBlank { "આ ફોટોમાં આપેલો પ્રશ્ન સમજીને ગુજરાતીમાં સરળ સ્ટેપ-બાય-સ્ટેપ ઉકેલ આપો." }
        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = cleanPrompt),
                        Part(inlineData = InlineData(mimeType = mimeType, data = imageBase64))
                    )
                )
            ),
            generationConfig = GenerationConfig(
                temperature = 0.25f,
                topP = 0.85f,
                topK = 20,
                maxOutputTokens = 1000,
                thinkingConfig = ThinkingConfig(thinkingLevel = "low")
            ),
            systemInstruction = Content(
                parts = listOf(
                    Part(
                        text = "You are 'સારથી AI', an expert GSEB Gujarati Medium tutor for $standard. " +
                            "Read the student's question from the attached photo carefully and respond clearly in simple Gujarati with step-by-step points."
                    )
                )
            )
        )
        return try {
            val response = try {
                RetrofitClient.service.generateContentLite(apiKey, request)
            } catch (_: Exception) {
                try {
                    RetrofitClient.service.generateContentFlashLatest(apiKey, request)
                } catch (_: Exception) {
                    RetrofitClient.service.generateContent(apiKey, request)
                }
            }
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "માફ કરશો, ફોટોમાંથી પ્રશ્ન સ્પષ્ટ વાંચી શકાયો નથી. કૃપા કરીને સાફ ફોટો અપલોડ કરો."
        } catch (e: Exception) {
            "ભૂલ: ફોટો ઉકેલતી વખતે સમસ્યા આવી (${e.localizedMessage ?: "નેટવર્ક ભૂલ"}). કૃપા કરીને ફરી પ્રયાસ કરો."
        }
    }

    // --- User Account & Active Session ---
    val activeSessionFlow: Flow<ActiveSession?> = sarthiDao.getActiveSessionFlow()

    suspend fun getUserAccount(phoneNumber: String): UserAccount? = sarthiDao.getUserAccount(phoneNumber)

    suspend fun insertUserAccount(user: UserAccount) {
        sarthiDao.insertUserAccount(user)
    }

    suspend fun deleteUserAccount(phoneNumber: String) {
        sarthiDao.deleteUserAccount(phoneNumber)
    }

    suspend fun insertActiveSession(session: ActiveSession) {
        sarthiDao.insertActiveSession(session)
    }

    suspend fun clearActiveSession() {
        sarthiDao.clearActiveSession()
    }

    // --- Doubt Messages (Persistent Chat Sessions) ---
    val allDoubtMessages: Flow<List<DoubtMessage>> = sarthiDao.getAllDoubtMessages()

    suspend fun insertDoubtMessage(message: DoubtMessage): Long {
        return sarthiDao.insertDoubtMessage(message)
    }

    suspend fun clearAllDoubtMessages() {
        sarthiDao.clearAllDoubtMessages()
    }

    suspend fun deleteDoubtMessageById(id: Int) {
        sarthiDao.deleteDoubtMessageById(id)
    }

    // --- Parent Settings & Alerts ---
    val parentSettingsFlow: Flow<ParentSettings?> = sarthiDao.getParentSettingsFlow()
    val allParentAlertLogs: Flow<List<ParentAlertLog>> = sarthiDao.getAllParentAlertLogs()

    suspend fun getParentSettings(): ParentSettings? = sarthiDao.getParentSettings()

    suspend fun saveParentSettings(settings: ParentSettings) {
        sarthiDao.insertParentSettings(settings)
    }

    suspend fun insertParentAlertLog(log: ParentAlertLog): Long {
        return sarthiDao.insertParentAlertLog(log)
    }

    suspend fun clearAllParentAlertLogs() {
        sarthiDao.clearAllParentAlertLogs()
    }

    // --- Offline Study Material Caching (Room Database) ---
    val allDownloadedMaterials: Flow<List<DownloadedMaterial>> = sarthiDao.getAllDownloadedMaterials()

    val downloadedMaterialIds: Flow<Set<String>> = sarthiDao.getAllDownloadedIds().map { it.toSet() }

    fun getDownloadedMaterialsForSubject(subjectId: String): Flow<List<DownloadedMaterial>> {
        return sarthiDao.getDownloadedMaterialsForSubject(subjectId)
    }

    fun getDownloadedMaterialsForChapter(chapterId: String): Flow<List<DownloadedMaterial>> {
        return sarthiDao.getDownloadedMaterialsForChapter(chapterId)
    }

    suspend fun isMaterialDownloaded(id: String): Boolean {
        return sarthiDao.isMaterialDownloaded(id)
    }

    suspend fun cacheTopic(subject: Subject, chapter: Chapter, topic: Topic) {
        val material = DownloadedMaterial(
            id = topic.id,
            subjectId = subject.id,
            subjectName = subject.name,
            chapterId = chapter.id,
            chapterTitle = chapter.title,
            topicId = topic.id,
            topicName = topic.name,
            content = topic.content,
            keyPointsString = topic.keyPoints.joinToString("\n"),
            downloadedAt = System.currentTimeMillis(),
            sizeKb = maxOf(4, (topic.content.length + topic.keyPoints.sumOf { it.length }) / 100)
        )
        sarthiDao.insertDownloadedMaterial(material)
    }

    suspend fun cacheChapter(subject: Subject, chapter: Chapter) {
        val list = chapter.topics.map { topic ->
            DownloadedMaterial(
                id = topic.id,
                subjectId = subject.id,
                subjectName = subject.name,
                chapterId = chapter.id,
                chapterTitle = chapter.title,
                topicId = topic.id,
                topicName = topic.name,
                content = topic.content,
                keyPointsString = topic.keyPoints.joinToString("\n"),
                downloadedAt = System.currentTimeMillis(),
                sizeKb = maxOf(4, (topic.content.length + topic.keyPoints.sumOf { it.length }) / 100)
            )
        }
        sarthiDao.insertDownloadedMaterials(list)
    }

    suspend fun cacheSubject(subject: Subject) {
        val list = mutableListOf<DownloadedMaterial>()
        subject.chapters.forEach { chapter ->
            chapter.topics.forEach { topic ->
                list.add(
                    DownloadedMaterial(
                        id = topic.id,
                        subjectId = subject.id,
                        subjectName = subject.name,
                        chapterId = chapter.id,
                        chapterTitle = chapter.title,
                        topicId = topic.id,
                        topicName = topic.name,
                        content = topic.content,
                        keyPointsString = topic.keyPoints.joinToString("\n"),
                        downloadedAt = System.currentTimeMillis(),
                        sizeKb = maxOf(4, (topic.content.length + topic.keyPoints.sumOf { it.length }) / 100)
                    )
                )
            }
        }
        sarthiDao.insertDownloadedMaterials(list)
    }

    suspend fun deleteCachedTopic(id: String) {
        sarthiDao.deleteDownloadedMaterialById(id)
    }

    suspend fun deleteCachedChapter(chapterId: String) {
        sarthiDao.deleteDownloadedMaterialsByChapter(chapterId)
    }

    suspend fun deleteCachedSubject(subjectId: String) {
        sarthiDao.deleteDownloadedMaterialsBySubject(subjectId)
    }

    suspend fun cacheStudyMaterialItem(item: com.example.data.model.GujaratiStudyMaterialItem) {
        val material = DownloadedMaterial(
            id = item.id,
            subjectId = item.subjectId,
            subjectName = item.subjectName,
            chapterId = "ch_${item.chapterNumber}",
            chapterTitle = item.chapterTitle,
            topicId = item.id,
            topicName = item.title,
            content = item.content,
            keyPointsString = (item.keyFormulas + item.keyPoints).joinToString("\n"),
            downloadedAt = System.currentTimeMillis(),
            sizeKb = maxOf(4, (item.content.length + item.keyPoints.sumOf { it.length }) / 80)
        )
        sarthiDao.insertDownloadedMaterial(material)
    }

    suspend fun clearAllDownloadedMaterials() {
        sarthiDao.clearAllDownloadedMaterials()
    }

    // --- AI 3D Learning Lessons Cache & Video Management ---
    val allAi3dLessons: Flow<List<com.example.data.database.Ai3dLessonRecord>> = sarthiDao.getAllAi3dLessons()

    suspend fun getAi3dLesson(lessonKey: String): com.example.data.database.Ai3dLessonRecord? {
        return sarthiDao.getAi3dLesson(lessonKey)
    }

    suspend fun saveAi3dLesson(lesson: com.example.data.database.Ai3dLessonRecord) {
        sarthiDao.insertAi3dLesson(lesson)
    }

    suspend fun deleteAi3dLesson(lessonKey: String) {
        sarthiDao.deleteAi3dLesson(lessonKey)
    }
}
