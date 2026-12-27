package com.example.ai3d

import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.api.ThinkingConfig
import com.example.data.model.Ai3dLessonPlan
import com.example.data.model.Chapter
import com.example.data.model.GujaratiStudyMaterialRepository
import com.example.data.model.Lesson3DScene
import com.example.data.model.PaperGeneratorRepository
import com.example.data.model.Scene3DConcept
import com.example.data.model.StudyRepository
import com.example.data.model.Subject
import com.example.data.model.TeacherExpression
import com.example.data.model.TeacherGender
import com.example.data.model.TeacherGesture
import com.example.data.model.FilmCameraShot
import com.example.data.model.SkyMood
import com.example.data.model.StorySceneTemplate
import com.example.data.model.VideoVisualStyle
import com.example.data.model.SceneHeroProp
import com.example.data.model.SceneWorldTheme
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class Ai3dServerSettings(
    val ollamaBaseUrl: String = "", // e.g. "http://10.0.2.2:11434"
    val ollamaModel: String = "gemma3:4b",
    val blenderRenderServerUrl: String = "" // e.g. "http://10.0.2.2:8765"
)

object Ai3dLessonScriptEngine {

    private val moshi: Moshi by lazy {
        Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    }

    private val planAdapter by lazy { moshi.adapter(Ai3dLessonPlan::class.java) }

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    fun buildLessonKey(
        standard: String,
        subjectId: String,
        chapterId: String,
        teacherGender: TeacherGender,
        videoStyle: VideoVisualStyle = VideoVisualStyle.STORYBOOK_REEL_9_16
    ): String {
        val normStd = PaperGeneratorRepository.normalizeStandard(standard)
        return "${normStd}::${subjectId}::${chapterId}::${teacherGender.id}::${videoStyle.id}::film_v8"
    }

    fun toJson(plan: Ai3dLessonPlan): String = planAdapter.toJson(plan)

    fun fromJson(json: String): Ai3dLessonPlan? {
        return try {
            planAdapter.fromJson(json)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Maps any GSEB chapter across Std 1-12 to the most educationally relevant 3D model animation.
     */
    fun selectConceptForChapter(
        subjectName: String,
        subjectId: String,
        chapterTitle: String,
        chapterText: String
    ): Scene3DConcept {
        val combined = "$subjectName $subjectId $chapterTitle $chapterText".lowercase()
        val cat = PaperGeneratorRepository.getSubjectCategory(subjectName, subjectId)

        return when {
            combined.containsAny("પરમાણુ", "અણુ", "તત્વ", "રાસાયણ", "ધાતુ", "અધાતુ", "કાર્બન", "આવર્ત", "એસિડ", "ક્ષાર", "atom", "molecule", "periodic", "chemical", "acid", "reaction") ->
                Scene3DConcept.ATOM

            combined.containsAny("કોષ", "સૂક્ષ્મજીવ", "જનીન", "આનુવંશિક", "ડીએનએ", "પેશી", "cell", "micro", "dna", "genetics") ->
                Scene3DConcept.CELL

            combined.containsAny("હૃદય", "શ્વસન", "પાચન", "રુધિર", "મગજ", "ચેતાતંત્ર", "આંખ", "ઉત્સર્જન", "જૈવિક ક્રિયા", "heart", "human", "eye", "nervous", "nutrition") ->
                Scene3DConcept.HEART

            combined.containsAny("વનસ્પતિ", "પ્રકાશસંશ્લેષણ", "પર્ણ", "ફૂલ", "બીજ", "ખેતી", "પાક", "જંગલ", "વૃક્ષ", "plant", "photosynthesis", "leaf", "crop", "tree") ->
                Scene3DConcept.PLANT_PHOTOSYNTHESIS

            combined.containsAny("વિદ્યુત", "ઓહ્મ", "ચુંબક", "મોટર", "જનીત્ર", "પ્રવાહ", "ઊર્જા", "બળ", "ગતિ", "ગુરુત્વાકર્ષણ", "electric", "ohm", "magnet", "current", "force", "motion") ->
                Scene3DConcept.CIRCUIT_ELECTRICITY

            combined.containsAny("પ્રકાશ", "અરીસો", "લેન્સ", "પ્રિઝમ", "વક્રીભવન", "પરાવર્તન", "મેઘધનુષ્ય", "light", "prism", "lens", "mirror", "optics") ->
                Scene3DConcept.OPTICS_PRISM

            combined.containsAny("પાયથાગોરસ", "ત્રિકોણ", "ત્રિકોણમિતિ", "પ્રમેય", "ખૂણા", "સમરૂપ", "સમાંતર", "triangle", "pythagoras", "trigonometry", "angle") ->
                Scene3DConcept.PYTHAGORAS_MATH

            combined.containsAny("ઘનફળ", "પૃષ્ઠફળ", "વર્તુળ", "ગોલક", "નળાકાર", "શંકુ", "સમઘન", "આકારો", "પરિમિતિ", "ક્ષેત્રફળ", "circle", "sphere", "cube", "cone", "cylinder", "geometry", "shape") ->
                Scene3DConcept.GEOMETRY_3D

            combined.containsAny("બહુપદી", "સમીકરણ", "શ્રેણી", "આંકડાશાસ્ત્ર", "સંભાવના", "યામ ભૂમિતિ", "સંખ્યા", "અપૂર્ણાંક", "સરવાળા", "બાદબાકી", "ગુણાકાર", "ભાગાકાર", "polynomial", "equation", "graph", "number", "algebra") ->
                Scene3DConcept.GRAPH_ALGEBRA

            combined.containsAny("વારસો", "ઇતિહાસ", "સ્મારક", "મંદિર", "કિલ્લો", "સંસ્કૃતિ", "આઝાદી", "બંધારણ", "લોકશાહી", "મહાત્મા", "ગાંધી", "મૌર્ય", "ગુપ્ત", "history", "heritage", "monument", "freedom", "constitution") ->
                Scene3DConcept.HERITAGE_MONUMENT

            combined.containsAny("નદી", "પર્વત", "જળ", "વરસાદ", "પાણી", "પર્યાવરણ", "જમીન", "જળચક્ર", "આસપાસ", "river", "mountain", "water", "environment", "rain", "forest") ->
                Scene3DConcept.MOUNTAIN_RIVER

            combined.containsAny("પૃથ્વી", "ગોળો", "અક્ષાંશ", "રેખાંશ", "નકશો", "આબોહવા", "સૌરમંડળ", "ગ્રહ", "ભારત", "ગુજરાત", "સંસાધન", "earth", "globe", "solar", "map", "climate", "geography") ->
                Scene3DConcept.EARTH_GLOBE

            cat == "physics" -> Scene3DConcept.CIRCUIT_ELECTRICITY
            cat == "chemistry" -> Scene3DConcept.ATOM
            cat == "biology" -> Scene3DConcept.CELL
            cat == "science" -> Scene3DConcept.ATOM
            cat == "evs" -> Scene3DConcept.MOUNTAIN_RIVER
            cat == "math" -> Scene3DConcept.GEOMETRY_3D
            cat == "social_science" -> Scene3DConcept.EARTH_GLOBE
            else -> Scene3DConcept.BOOK_STORY
        }
    }

    /**
     * Dynamically maps EVERY GSEB Std 1–12 subject & chapter to its OWN visual world and moving hero prop.
     * NOTE: VILLAGE_RAILWAY / TRAIN is used ONLY when a chapter actually mentions railways/trains/Taj Nagar!
     */
    fun selectWorldAndHeroProp(
        subjectName: String,
        subjectId: String,
        chapterTitle: String,
        chapterText: String
    ): Pair<SceneWorldTheme, SceneHeroProp> {
        val text = "$subjectName $subjectId $chapterTitle $chapterText".lowercase()
        val cat = PaperGeneratorRepository.getSubjectCategory(subjectName, subjectId)

        return when {
            // Specific real chapter stories (NO train anywhere else!)
            text.containsAny("taj nagar", "tracks to", "railway", "train station", "રેલવે", "ટ્રેન", "સ્ટેશન") ->
                SceneWorldTheme.VILLAGE_RAILWAY to SceneHeroProp.TRAIN

            text.containsAny("robot", "ram singh", "રોબોટ", "computer", "કોમ્પ્યુટર", "કમ્પ્યૂટર", "artificial", "software", "machine") ->
                SceneWorldTheme.ROBOTICS_CYBER_LAB to SceneHeroProp.ROBOT

            text.containsAny("firework", "pyrotechnic", "ફટાકડા", "દારૂખાનું") ->
                SceneWorldTheme.CHEMISTRY_LAB to SceneHeroProp.FIREWORKS

            text.containsAny("solar", "સૌરમંડળ", "ગ્રહ", "planet", "space", "universe", "અવકાશ", "ચંદ્ર", "સૂર્ય") ->
                SceneWorldTheme.GEOGRAPHY_EARTH_WORLD to SceneHeroProp.SOLAR_ORBIT

            text.containsAny("environmentalist", "efi", "નદી", "જળ", "વરસાદ", "પાણી", "જળચક્ર", "lake", "river", "water", "ocean", "દરિયો") ->
                SceneWorldTheme.GEOGRAPHY_EARTH_WORLD to SceneHeroProp.WATER_RIVER

            cat == "chemistry" || text.containsAny("પરમાણુ", "અણુ", "રાસાયણ", "એસિડ", "ક્ષાર", "ધાતુ", "અધાતુ", "કાર્બન", "મોલ", "atom", "chemical", "acid", "periodic") ->
                SceneWorldTheme.CHEMISTRY_LAB to SceneHeroProp.MOLECULE_FLASK

            cat == "biology" || text.containsAny("કોષ", "હૃદય", "શ્વસન", "પાચન", "રુધિર", "વનસ્પતિ", "પ્રકાશસંશ્લેષણ", "જનીન", "ડીએનએ", "dna", "cell", "plant", "heart") ->
                SceneWorldTheme.BIOLOGY_NATURE_LAB to SceneHeroProp.DNA_LEAF

            cat == "physics" || text.containsAny("વિદ્યુત", "ઓહ્મ", "ચુંબક", "પ્રકાશ", "અરીસો", "લેન્સ", "પ્રિઝમ", "ગતિ", "બળ", "ઊર્જા", "electric", "force", "motion", "optics", "wave") ->
                SceneWorldTheme.PHYSICS_TECH_STUDIO to SceneHeroProp.ELECTRIC_WAVE

            cat == "math" || text.containsAny("ગણિત", "ત્રિકોણ", "પાયથાગોરસ", "બહુપદી", "સમીકરણ", "વર્તુળ", "ઘનફળ", "ક્ષેત્રફળ", "સંખ્યા", "અપૂર્ણાંક", "સરવાળા", "ગુણાકાર", "આંકડા", "math", "algebra", "geometry") ->
                SceneWorldTheme.MATH_GEOMETRY_STUDIO to SceneHeroProp.GEOMETRY_SHAPES

            cat == "economics" || cat == "commerce" || text.containsAny("અર્થશાસ્ત્ર", "વાણિજ્ય", "આવક", "બેંક", "નાણું", "બજાર", "વ્યાપાર", "accounts", "economy", "income", "market", "trade") ->
                SceneWorldTheme.COMMERCE_CITY_ECONOMY to SceneHeroProp.RISING_CHART

            text.containsAny("વારસો", "ઇતિહાસ", "સ્મારક", "મંદિર", "કિલ્લો", "સંસ્કૃતિ", "આઝાદી", "બંધારણ", "લોકશાહી", "ગાંધી", "મૌર્ય", "ગુપ્ત", "અજંતા", "history", "heritage", "monument", "freedom") ->
                SceneWorldTheme.HISTORY_HERITAGE_PALACE to SceneHeroProp.HERITAGE_ARCH

            cat == "social_science" || cat == "evs" || text.containsAny("પૃથ્વી", "ભૂગોળ", "આબોહવા", "જમીન", "ખેતી", "નકશો", "પર્યાવરણ", "જંગલ", "geography", "climate", "soil", "earth") ->
                SceneWorldTheme.GEOGRAPHY_EARTH_WORLD to SceneHeroProp.SOLAR_ORBIT

            cat == "science" ->
                SceneWorldTheme.CHEMISTRY_LAB to SceneHeroProp.MOLECULE_FLASK

            else ->
                SceneWorldTheme.LITERATURE_LIBRARY to SceneHeroProp.OPEN_BOOK_PAGES
        }
    }

    /**
     * Collects ONLY verified textbook topics and study notes from StudyRepository & GujaratiStudyMaterialRepository.
     */
    fun collectVerifiedChapterFacts(
        standard: String,
        subject: Subject,
        chapter: Chapter
    ): String {
        val sb = StringBuilder()
        sb.appendLine("ધોરણ: $standard")
        sb.appendLine("વિષય: ${subject.name}")
        sb.appendLine("પ્રકરણ: ${chapter.title}")
        sb.appendLine()
        chapter.topics.forEachIndexed { idx, topic ->
            sb.appendLine("મુદ્દો ${idx + 1}: ${topic.name}")
            sb.appendLine(topic.content.trim())
            if (topic.keyPoints.isNotEmpty()) {
                sb.appendLine("મુખ્ય યાદ રાખવાના મુદ્દા:")
                topic.keyPoints.forEach { kp -> sb.appendLine("- $kp") }
            }
            sb.appendLine()
        }

        // Add verified supplementary notes if Std 10 matches
        if (PaperGeneratorRepository.normalizeStandard(standard) == "10") {
            val extra = GujaratiStudyMaterialRepository.masterStudyMaterials.filter { item ->
                item.subjectId.equals(subject.id, ignoreCase = true) &&
                    (item.chapterTitle.contains(chapter.title.take(12), ignoreCase = true) ||
                        chapter.title.contains(item.chapterTitle.take(12), ignoreCase = true))
            }.take(2)
            extra.forEach { m ->
                sb.appendLine("પૂરક પાઠ્યપુસ્તક નોંધ (${m.title}):")
                if (m.keyFormulas.isNotEmpty()) {
                    sb.appendLine("સૂત્રો: ${m.keyFormulas.joinToString(" | ")}")
                }
                sb.appendLine(m.content.take(450))
            }
        }
        return sb.toString().trim()
    }

    /**
     * Generates a complete multi-scene 3D lesson strictly grounded in the verified GSEB chapter content.
     * Supports:
     * 1. Optional Companion Blender+Ollama Server (returns rendered remote MP4 URL if online)
     * 2. Optional Local Ollama Server (free local AI text script generation)
     * 3. Gemini API (if BuildConfig.GEMINI_API_KEY is configured)
     * 4. Guaranteed Verified GSEB Textbook Scene Compiler (zero hallucinations, works 100% offline)
     */
    suspend fun generateLessonPlan(
        standard: String,
        subject: Subject,
        chapter: Chapter,
        teacherGender: TeacherGender,
        serverSettings: Ai3dServerSettings = Ai3dServerSettings(),
        videoStyle: VideoVisualStyle = VideoVisualStyle.STORYBOOK_REEL_9_16
    ): Ai3dLessonPlan = withContext(Dispatchers.IO) {
        val verifiedText = collectVerifiedChapterFacts(standard, subject, chapter)
        val primaryConcept = selectConceptForChapter(subject.name, subject.id, chapter.title, verifiedText)
        val (primaryWorld, primaryProp) = selectWorldAndHeroProp(subject.name, subject.id, chapter.title, verifiedText)
        val lessonKey = buildLessonKey(standard, subject.id, chapter.id, teacherGender, videoStyle)
        val sourceSummary = "${chapter.title} • પાઠ્યપુસ્તકના ${chapter.topics.size} પ્રમાણિત મુદ્દાઓ પર આધારિત"

        // Tier 1: Optional Local Companion Blender + FFmpeg Render Server
        val renderUrl = serverSettings.blenderRenderServerUrl.trim().trimEnd('/')
        if (renderUrl.isNotBlank()) {
            val remotePlan = tryCompanionRenderServer(
                serverUrl = renderUrl,
                lessonKey = lessonKey,
                standard = standard,
                subject = subject,
                chapter = chapter,
                teacherGender = teacherGender,
                primaryConcept = primaryConcept,
                primaryWorld = primaryWorld,
                primaryProp = primaryProp,
                verifiedText = verifiedText,
                sourceSummary = sourceSummary,
                videoStyle = videoStyle
            )
            if (remotePlan != null) return@withContext remotePlan
        }

        // Tier 2: Optional Free Local Ollama Server
        val ollamaUrl = serverSettings.ollamaBaseUrl.trim().trimEnd('/')
        if (ollamaUrl.isNotBlank()) {
            val ollamaPlan = tryOllamaGeneration(
                ollamaUrl = ollamaUrl,
                modelName = serverSettings.ollamaModel.ifBlank { "gemma3:4b" },
                lessonKey = lessonKey,
                standard = standard,
                subject = subject,
                chapter = chapter,
                teacherGender = teacherGender,
                primaryConcept = primaryConcept,
                primaryWorld = primaryWorld,
                primaryProp = primaryProp,
                verifiedText = verifiedText,
                sourceSummary = sourceSummary,
                videoStyle = videoStyle
            )
            if (ollamaPlan != null) return@withContext ollamaPlan
        }

        // Tier 3: Existing Gemini API if configured in Secrets Panel
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            val geminiPlan = tryGeminiGeneration(
                apiKey = apiKey,
                lessonKey = lessonKey,
                standard = standard,
                subject = subject,
                chapter = chapter,
                teacherGender = teacherGender,
                primaryConcept = primaryConcept,
                primaryWorld = primaryWorld,
                primaryProp = primaryProp,
                verifiedText = verifiedText,
                sourceSummary = sourceSummary,
                videoStyle = videoStyle
            )
            if (geminiPlan != null) return@withContext geminiPlan
        }

        // Tier 4: Deterministic Verified GSEB Textbook Scene Compiler (100% Grounded, Zero Hallucinations)
        buildVerifiedFallbackPlan(
            lessonKey = lessonKey,
            standard = standard,
            subject = subject,
            chapter = chapter,
            teacherGender = teacherGender,
            primaryConcept = primaryConcept,
            sourceSummary = sourceSummary,
            videoStyle = videoStyle
        )
    }

    private fun buildStrictJsonPrompt(
        standard: String,
        subjectName: String,
        chapterTitle: String,
        teacherGender: TeacherGender,
        primaryConcept: Scene3DConcept,
        verifiedText: String
    ): String {
        return """
You are ${teacherGender.gujaratiName}, a warm Gujarati school teacher in an interactive 3D classroom.
STRICT SYLLABUS RULE: Explain ONLY using the verified GSEB textbook facts provided below. NEVER invent facts, numbers, formulas, or dates outside this text.

Standard: $standard
Subject: $subjectName
Chapter: $chapterTitle
Primary 3D Concept: ${primaryConcept.name}

VERIFIED GSEB TEXTBOOK CONTENT:
${verifiedText.take(2800)}

Return ONLY valid JSON (no markdown fences) as an object with a "scenes" array of 4 to 5 educational scenes:
{
  "scenes": [
    {
      "sceneIndex": 0,
      "sceneTitle": "Gujarati scene title (short)",
      "narrationGujarati": "Clear spoken Gujarati teaching explanation (2-3 simple sentences grounded ONLY in textbook facts)",
      "subtitleGujarati": "Crisp Gujarati subtitle (max 14 words)",
      "boardBullet": "Key formula or textbook fact for smartboard (max 10 words)",
      "conceptType": "${primaryConcept.name}",
      "gesture": "GREETING or POINTING or EXPLAINING or WALKING or CELEBRATING",
      "expression": "HAPPY or EXPLAINING or AMAZED or ENCOURAGING",
      "cameraShot": "WIDE_ESTABLISHING or TEACHER_MEDIUM or CONCEPT_CLOSEUP or HERO_ORBIT or FINALE_CELEBRATION",
      "storyTemplate": "TITLE_INTRO or LOCATION_SETTING or MOVEMENT_JOURNEY or COMMUNITY_ACTION or BUILDING_PROGRESS or SCIENCE_MATH_DIAGRAM or CELEBRATION_FINALE or RECAP_CHECKLIST",
      "heroCallout": "Short big golden number/year/title ONLY from textbook text (max 16 chars, or empty)",
      "pillBadge": "Short topic label badge (max 24 chars)",
      "skyMood": "SUNSET or MORNING or DUSK or NIGHT_STARS or CELEBRATION",
      "checklistItems": ["Only for final RECAP_CHECKLIST scene: 3 short verified takeaways"],
      "durationSeconds": 6
    }
  ]
}
        """.trimIndent()
    }

    private fun parseScenesFromAiJson(
        rawText: String,
        defaultConcept: Scene3DConcept
    ): List<Lesson3DScene>? {
        return try {
            val cleaned = rawText
                .replace("```json", "")
                .replace("```", "")
                .trim()
            val startIdx = cleaned.indexOf('{')
            val endIdx = cleaned.lastIndexOf('}')
            if (startIdx < 0 || endIdx <= startIdx) return null
            val jsonObj = JSONObject(cleaned.substring(startIdx, endIdx + 1))
            val arr: JSONArray = jsonObj.optJSONArray("scenes") ?: return null
            val list = mutableListOf<Lesson3DScene>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val narration = o.optString("narrationGujarati").trim()
                val subtitle = o.optString("subtitleGujarati").trim().ifBlank { narration.take(90) }
                if (narration.isBlank()) continue
                val conceptStr = o.optString("conceptType", defaultConcept.name)
                val validConcept = Scene3DConcept.entries.firstOrNull { it.name == conceptStr }?.name ?: defaultConcept.name
                val gestureStr = TeacherGesture.entries.firstOrNull { it.name == o.optString("gesture") }?.name
                    ?: if (i == 0) TeacherGesture.GREETING.name else TeacherGesture.POINTING.name
                val exprStr = TeacherExpression.entries.firstOrNull { it.name == o.optString("expression") }?.name
                    ?: TeacherExpression.HAPPY.name
                val shotStr = FilmCameraShot.entries.firstOrNull { it.name == o.optString("cameraShot") }?.name
                    ?: FilmCameraShot.AUTO.name
                val defaultTemplate = when {
                    i == 0 -> StorySceneTemplate.TITLE_INTRO
                    i == arr.length() - 1 -> StorySceneTemplate.RECAP_CHECKLIST
                    i % 2 == 1 -> StorySceneTemplate.SCIENCE_MATH_DIAGRAM
                    else -> StorySceneTemplate.COMMUNITY_ACTION
                }
                val templateStr = StorySceneTemplate.entries.firstOrNull { it.name == o.optString("storyTemplate") }?.name
                    ?: defaultTemplate.name
                val skyStr = SkyMood.entries.firstOrNull { it.name == o.optString("skyMood") }?.name
                    ?: when (defaultTemplate) {
                        StorySceneTemplate.TITLE_INTRO -> SkyMood.SUNSET.name
                        StorySceneTemplate.RECAP_CHECKLIST -> SkyMood.NIGHT_STARS.name
                        else -> SkyMood.MORNING.name
                    }
                val checklistArr = o.optJSONArray("checklistItems")
                val checklist = mutableListOf<String>()
                if (checklistArr != null) {
                    for (j in 0 until checklistArr.length()) {
                        val item = checklistArr.optString(j).trim()
                        if (item.isNotBlank()) checklist.add(item.take(64))
                    }
                }
                list.add(
                    Lesson3DScene(
                        sceneIndex = i,
                        sceneTitle = o.optString("sceneTitle", "ભાગ ${i + 1}").ifBlank { "ભાગ ${i + 1}" },
                        narrationGujarati = narration,
                        subtitleGujarati = subtitle,
                        boardBullet = o.optString("boardBullet", "").ifBlank { subtitle.take(45) },
                        conceptType = validConcept,
                        gesture = gestureStr,
                        expression = exprStr,
                        cameraShot = shotStr,
                        durationSeconds = o.optInt("durationSeconds", 6).coerceIn(4, 12),
                        storyTemplate = templateStr,
                        heroCallout = o.optString("heroCallout", "").trim().take(28),
                        pillBadge = o.optString("pillBadge", "").trim().take(32),
                        skyMood = skyStr,
                        checklistItems = checklist.take(4)
                    )
                )
            }
            if (list.size >= 2) list else null
        } catch (_: Exception) {
            null
        }
    }

    private fun tryOllamaGeneration(
        ollamaUrl: String,
        modelName: String,
        lessonKey: String,
        standard: String,
        subject: Subject,
        chapter: Chapter,
        teacherGender: TeacherGender,
        primaryConcept: Scene3DConcept,
        primaryWorld: SceneWorldTheme,
        primaryProp: SceneHeroProp,
        verifiedText: String,
        sourceSummary: String,
        videoStyle: VideoVisualStyle
    ): Ai3dLessonPlan? {
        return try {
            val prompt = buildStrictJsonPrompt(standard, subject.name, chapter.title, teacherGender, primaryConcept, verifiedText)
            val bodyJson = JSONObject().apply {
                put("model", modelName)
                put("prompt", prompt)
                put("stream", false)
                put("format", "json")
            }
            val request = Request.Builder()
                .url("$ollamaUrl/api/generate")
                .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                .build()
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val respBody = resp.body?.string() ?: return null
                val respObj = JSONObject(respBody)
                val generated = respObj.optString("response")
                val scenes = parseScenesFromAiJson(generated, primaryConcept) ?: return null
                Ai3dLessonPlan(
                    lessonKey = lessonKey,
                    standard = standard,
                    subjectId = subject.id,
                    subjectName = subject.name,
                    chapterId = chapter.id,
                    chapterTitle = chapter.title,
                    teacherGender = teacherGender.id,
                    primaryConcept = primaryConcept.name,
                    verifiedSourceSummary = sourceSummary,
                    scenes = ensureRecapChecklistScene(scenes, chapter, primaryConcept, primaryWorld, primaryProp),
                    aiBackendUsed = "Ollama Local ($modelName)",
                    videoStyle = videoStyle.name,
                    worldTheme = primaryWorld.name
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun tryCompanionRenderServer(
        serverUrl: String,
        lessonKey: String,
        standard: String,
        subject: Subject,
        chapter: Chapter,
        teacherGender: TeacherGender,
        primaryConcept: Scene3DConcept,
        primaryWorld: SceneWorldTheme,
        primaryProp: SceneHeroProp,
        verifiedText: String,
        sourceSummary: String,
        videoStyle: VideoVisualStyle
    ): Ai3dLessonPlan? {
        return try {
            val payload = JSONObject().apply {
                put("standard", standard)
                put("subjectId", subject.id)
                put("subjectName", subject.name)
                put("chapterId", chapter.id)
                put("chapterTitle", chapter.title)
                put("teacherGender", teacherGender.id)
                put("conceptType", primaryConcept.name)
                put("worldTheme", primaryWorld.name)
                put("heroProp", primaryProp.name)
                put("videoStyle", videoStyle.name)
                put("verifiedContent", verifiedText)
            }
            val request = Request.Builder()
                .url("$serverUrl/api/render-lesson")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val raw = resp.body?.string() ?: return null
                val obj = JSONObject(raw)
                val remoteVideoUrl = obj.optString("videoUrl", "")
                val scenes = parseScenesFromAiJson(raw, primaryConcept)
                    ?: buildVerifiedScenes(standard, subject, chapter, teacherGender, primaryConcept, primaryWorld, primaryProp)
                Ai3dLessonPlan(
                    lessonKey = lessonKey,
                    standard = standard,
                    subjectId = subject.id,
                    subjectName = subject.name,
                    chapterId = chapter.id,
                    chapterTitle = chapter.title,
                    teacherGender = teacherGender.id,
                    primaryConcept = primaryConcept.name,
                    verifiedSourceSummary = sourceSummary,
                    scenes = ensureRecapChecklistScene(scenes, chapter, primaryConcept, primaryWorld, primaryProp),
                    aiBackendUsed = "Ollama + Blender 3D Server",
                    remoteVideoUrl = remoteVideoUrl,
                    videoStyle = videoStyle.name,
                    worldTheme = primaryWorld.name
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun tryGeminiGeneration(
        apiKey: String,
        lessonKey: String,
        standard: String,
        subject: Subject,
        chapter: Chapter,
        teacherGender: TeacherGender,
        primaryConcept: Scene3DConcept,
        primaryWorld: SceneWorldTheme,
        primaryProp: SceneHeroProp,
        verifiedText: String,
        sourceSummary: String,
        videoStyle: VideoVisualStyle
    ): Ai3dLessonPlan? {
        return try {
            val prompt = buildStrictJsonPrompt(standard, subject.name, chapter.title, teacherGender, primaryConcept, verifiedText)
            val req = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(
                    temperature = 0.25f,
                    maxOutputTokens = 1600,
                    thinkingConfig = ThinkingConfig(thinkingLevel = "low")
                )
            )
            val resp = try {
                RetrofitClient.service.generateContentLite(apiKey, req)
            } catch (_: Exception) {
                RetrofitClient.service.generateContentFlashLatest(apiKey, req)
            }
            val text = resp.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: return null
            val scenes = parseScenesFromAiJson(text, primaryConcept) ?: return null
            Ai3dLessonPlan(
                lessonKey = lessonKey,
                standard = standard,
                subjectId = subject.id,
                subjectName = subject.name,
                chapterId = chapter.id,
                chapterTitle = chapter.title,
                teacherGender = teacherGender.id,
                primaryConcept = primaryConcept.name,
                verifiedSourceSummary = sourceSummary,
                scenes = ensureRecapChecklistScene(scenes, chapter, primaryConcept, primaryWorld, primaryProp),
                aiBackendUsed = "Gemini AI (GSEB Verified)",
                videoStyle = videoStyle.name,
                worldTheme = primaryWorld.name
            )
        } catch (_: Exception) {
            null
        }
    }

    fun buildVerifiedFallbackPlan(
        lessonKey: String,
        standard: String,
        subject: Subject,
        chapter: Chapter,
        teacherGender: TeacherGender,
        primaryConcept: Scene3DConcept,
        sourceSummary: String,
        videoStyle: VideoVisualStyle = VideoVisualStyle.STORYBOOK_REEL_9_16
    ): Ai3dLessonPlan {
        val (primaryWorld, primaryProp) = selectWorldAndHeroProp(
            subject.name, subject.id, chapter.title,
            chapter.topics.joinToString(" ") { "${it.name} ${it.content.take(200)}" }
        )
        val scenes = buildVerifiedScenes(standard, subject, chapter, teacherGender, primaryConcept, primaryWorld, primaryProp)
        return Ai3dLessonPlan(
            lessonKey = lessonKey,
            standard = standard,
            subjectId = subject.id,
            subjectName = subject.name,
            chapterId = chapter.id,
            chapterTitle = chapter.title,
            teacherGender = teacherGender.id,
            primaryConcept = primaryConcept.name,
            verifiedSourceSummary = sourceSummary,
            scenes = scenes,
            aiBackendUsed = "GSEB Verified Storybook Engine",
            videoStyle = videoStyle.name,
            worldTheme = primaryWorld.name
        )
    }

    /**
     * Extracts genuine numeric/year/formula highlights strictly from verified textbook prose.
     * Returns empty string if no numeric highlight exists so we NEVER fabricate textbook facts.
     */
    private fun extractVerifiedCallout(text: String): String {
        val yearMatch = Regex("\\b(1[0-9]{3}|20[0-9]{2})\\b").find(text)
        if (yearMatch != null) return yearMatch.value
        val gujYear = Regex("[૧૨][૦-૯]{3}").find(text)
        if (gujYear != null) return gujYear.value
        val unitMatch = Regex("[0-9૦-૯]+(?:\\.[0-9૦-૯]+)?\\s?(?:%|કિમી|km|મી|cm|m|°C|kg|g|W|V|Ω|₹)").find(text)
        if (unitMatch != null) return unitMatch.value.trim()
        val formulaMatch = Regex("[A-Za-z][A-Za-z0-9²³]*\\s?=\\s?[A-Za-z0-9²³+\\-*/()\\s]{1,12}").find(text)
        if (formulaMatch != null) return formulaMatch.value.trim().take(18)
        return ""
    }

    private fun extractVerifiedChecklist(chapter: Chapter): List<String> {
        val keyPts = chapter.topics.flatMap { it.keyPoints }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(4)
            .map { it.take(64) }
        if (keyPts.isNotEmpty()) return keyPts
        return chapter.topics.map { it.name.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(4)
            .map { it.take(64) }
    }

    private fun ensureRecapChecklistScene(
        scenes: List<Lesson3DScene>,
        chapter: Chapter,
        primaryConcept: Scene3DConcept,
        defaultWorld: SceneWorldTheme = SceneWorldTheme.LITERATURE_LIBRARY,
        defaultProp: SceneHeroProp = SceneHeroProp.OPEN_BOOK_PAGES
    ): List<Lesson3DScene> {
        if (scenes.isEmpty()) return scenes
        val withWorlds = scenes.map { sc ->
            sc.copy(
                worldTheme = if (sc.worldTheme == SceneWorldTheme.LITERATURE_LIBRARY.name && defaultWorld != SceneWorldTheme.LITERATURE_LIBRARY) {
                    defaultWorld.name
                } else sc.worldTheme,
                heroProp = if (sc.heroProp == SceneHeroProp.OPEN_BOOK_PAGES.name && defaultProp != SceneHeroProp.OPEN_BOOK_PAGES) {
                    defaultProp.name
                } else sc.heroProp
            )
        }
        val last = withWorlds.last()
        if (last.resolvedStoryTemplate() == StorySceneTemplate.RECAP_CHECKLIST && last.checklistItems.isNotEmpty()) {
            return withWorlds
        }
        val checklist = extractVerifiedChecklist(chapter)
        if (checklist.isEmpty()) return withWorlds
        val updatedLast = last.copy(
            storyTemplate = StorySceneTemplate.RECAP_CHECKLIST.name,
            skyMood = SkyMood.NIGHT_STARS.name,
            heroCallout = last.heroCallout.ifBlank { "યાદ રાખજો!" },
            checklistItems = checklist
        )
        return withWorlds.dropLast(1) + updatedLast
    }

    private fun buildVerifiedScenes(
        standard: String,
        subject: Subject,
        chapter: Chapter,
        teacherGender: TeacherGender,
        primaryConcept: Scene3DConcept,
        primaryWorld: SceneWorldTheme? = null,
        primaryProp: SceneHeroProp? = null
    ): List<Lesson3DScene> {
        val (world, heroProp) = if (primaryWorld != null && primaryProp != null) {
            primaryWorld to primaryProp
        } else {
            selectWorldAndHeroProp(
                subject.name, subject.id, chapter.title,
                chapter.topics.joinToString(" ") { "${it.name} ${it.content.take(200)}" }
            )
        }
        val scenes = mutableListOf<Lesson3DScene>()
        val isStem = PaperGeneratorRepository.getSubjectCategory(subject.name, subject.id) in setOf("math", "science", "physics", "chemistry", "biology")

        // Scene 0: Chapter-matched Opening Title Intro (unique world & prop per chapter!)
        scenes.add(
            Lesson3DScene(
                sceneIndex = 0,
                sceneTitle = "પ્રસ્તાવના • ${chapter.title}",
                narrationGujarati = "નમસ્તે વિદ્યાર્થી મિત્રો! હું ${teacherGender.gujaratiName} છું. આજે આપણે $standard ${subject.name} માં '${chapter.title}' નો એનિમેટેડ સ્ટોરીબુક વિડિયો દ્વારા અભ્યાસ કરીશું.",
                subtitleGujarati = "નમસ્તે! આજે આપણે '${chapter.title}' સરળ રીતે શીખીશું.",
                boardBullet = chapter.title,
                conceptType = primaryConcept.name,
                gesture = TeacherGesture.GREETING.name,
                expression = TeacherExpression.HAPPY.name,
                cameraShot = FilmCameraShot.WIDE_ESTABLISHING.name,
                durationSeconds = 5,
                storyTemplate = StorySceneTemplate.TITLE_INTRO.name,
                heroCallout = chapter.title.take(32),
                pillBadge = "$standard • ${subject.name}",
                skyMood = if (world == SceneWorldTheme.MATH_GEOMETRY_STUDIO || world == SceneWorldTheme.PHYSICS_TECH_STUDIO || world == SceneWorldTheme.ROBOTICS_CYBER_LAB) SkyMood.MORNING.name else SkyMood.SUNSET.name,
                worldTheme = world.name,
                heroProp = heroProp.name
            )
        )

        // Scenes 1..N: Rich varied Storybook Templates directly from verified textbook Topics
        val shotCycle = listOf(
            FilmCameraShot.CONCEPT_CLOSEUP,
            FilmCameraShot.TEACHER_MEDIUM,
            FilmCameraShot.HERO_ORBIT,
            FilmCameraShot.CONCEPT_CLOSEUP
        )
        val storyCycle = if (isStem) {
            listOf(
                StorySceneTemplate.SCIENCE_MATH_DIAGRAM,
                StorySceneTemplate.BUILDING_PROGRESS,
                StorySceneTemplate.LOCATION_SETTING,
                StorySceneTemplate.SCIENCE_MATH_DIAGRAM
            )
        } else {
            listOf(
                StorySceneTemplate.LOCATION_SETTING,
                StorySceneTemplate.MOVEMENT_JOURNEY,
                StorySceneTemplate.COMMUNITY_ACTION,
                StorySceneTemplate.BUILDING_PROGRESS
            )
        }
        val skyCycle = listOf(SkyMood.MORNING, SkyMood.SUNSET, SkyMood.DUSK, SkyMood.MORNING)

        chapter.topics.take(4).forEachIndexed { idx, topic ->
            val cleanLines = topic.content
                .split("\n")
                .map { it.trim() }
                .filter { it.isNotBlank() }
            val narrationSnippet = cleanLines.take(3).joinToString(" ").take(260)
            val keyFact = topic.keyPoints.firstOrNull() ?: cleanLines.firstOrNull()?.take(55) ?: topic.name
            val topicConcept = selectConceptForChapter(subject.name, subject.id, "${chapter.title} ${topic.name}", topic.content)
            val (topicWorld, topicProp) = selectWorldAndHeroProp(subject.name, subject.id, "${chapter.title} ${topic.name}", topic.content)
            val verifiedCallout = extractVerifiedCallout("${topic.name} ${topic.content}")
            val template = storyCycle[idx % storyCycle.size]

            scenes.add(
                Lesson3DScene(
                    sceneIndex = scenes.size,
                    sceneTitle = topic.name,
                    narrationGujarati = "${topic.name}. $narrationSnippet",
                    subtitleGujarati = "${topic.name} — $keyFact".take(95),
                    boardBullet = keyFact.take(65),
                    conceptType = topicConcept.name,
                    gesture = if (idx % 2 == 0) TeacherGesture.POINTING.name else TeacherGesture.EXPLAINING.name,
                    expression = if (idx % 2 == 0) TeacherExpression.EXPLAINING.name else TeacherExpression.AMAZED.name,
                    cameraShot = shotCycle[idx % shotCycle.size].name,
                    durationSeconds = 6,
                    storyTemplate = template.name,
                    heroCallout = verifiedCallout,
                    pillBadge = topic.name.take(28),
                    skyMood = skyCycle[idx % skyCycle.size].name,
                    worldTheme = topicWorld.name,
                    heroProp = topicProp.name
                )
            )
        }

        // Celebration bridge scene when chapter has rich topics
        if (chapter.topics.size >= 2) {
            scenes.add(
                Lesson3DScene(
                    sceneIndex = scenes.size,
                    sceneTitle = "શાબાશ! મુખ્ય સમજૂતી પૂર્ણ",
                    narrationGujarati = "ખૂબ સરસ! આપણે '${chapter.title}' ના બધા મુખ્ય મુદ્દાઓ રસપ્રદ એનિમેશન દ્વારા સમજી લીધા.",
                    subtitleGujarati = "શાબાશ! '${chapter.title}' નો અભ્યાસ પૂર્ણ થયો!",
                    boardBullet = chapter.title,
                    conceptType = primaryConcept.name,
                    gesture = TeacherGesture.CELEBRATING.name,
                    expression = TeacherExpression.HAPPY.name,
                    cameraShot = FilmCameraShot.FINALE_CELEBRATION.name,
                    durationSeconds = 4,
                    storyTemplate = StorySceneTemplate.CELEBRATION_FINALE.name,
                    heroCallout = "શાબાશ!",
                    pillBadge = "અભ્યાસ પૂર્ણ • ${subject.name}",
                    skyMood = SkyMood.CELEBRATION.name,
                    worldTheme = world.name,
                    heroProp = heroProp.name
                )
            )
        }

        // Final Scene: Signature "યાદ રાખજો!" Starry Night Checklist Recap
        val checklist = extractVerifiedChecklist(chapter)
        val summarySpeech = if (checklist.isNotEmpty()) {
            "યાદ રાખજો! આ પ્રકરણમાં આપણે શીખ્યા: " + checklist.take(3).joinToString(", ") + ". આ મુદ્દાઓ પરીક્ષા માટે ખાસ યાદ રાખજો!"
        } else {
            "યાદ રાખજો! આજે આપણે ${chapter.title} ના મુખ્ય મુદ્દાઓ સમજ્યા. હવે મહાવરા કસોટી આપીને તમારી તૈયારી ચકાસો!"
        }

        scenes.add(
            Lesson3DScene(
                sceneIndex = scenes.size,
                sceneTitle = "યાદ રાખજો! • ઝડપી રિવિઝન",
                narrationGujarati = summarySpeech,
                subtitleGujarati = checklist.firstOrNull()?.let { "યાદ રાખજો: $it" } ?: "અભ્યાસ પૂર્ણ! મહાવરો ચાલુ રાખો.",
                boardBullet = checklist.joinToString(" • ").take(75).ifBlank { "સારાંશ • સતત મહાવરો" },
                conceptType = primaryConcept.name,
                gesture = TeacherGesture.CELEBRATING.name,
                expression = TeacherExpression.ENCOURAGING.name,
                cameraShot = FilmCameraShot.FINALE_CELEBRATION.name,
                durationSeconds = 6,
                storyTemplate = StorySceneTemplate.RECAP_CHECKLIST.name,
                heroCallout = "યાદ રાખજો!",
                pillBadge = "ઝડપી રિવિઝન",
                skyMood = SkyMood.NIGHT_STARS.name,
                checklistItems = checklist,
                worldTheme = world.name,
                heroProp = heroProp.name
            )
        )

        return scenes
    }

    private fun String.containsAny(vararg keywords: String): Boolean {
        return keywords.any { this.contains(it, ignoreCase = true) }
    }
}
