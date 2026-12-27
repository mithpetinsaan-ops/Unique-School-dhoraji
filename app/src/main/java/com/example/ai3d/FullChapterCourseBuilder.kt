package com.example.ai3d

import com.example.data.model.Ai3dLessonPlan
import com.example.data.model.Chapter
import com.example.data.model.FilmCameraShot
import com.example.data.model.GujaratiStudyMaterialRepository
import com.example.data.model.Lesson3DScene
import com.example.data.model.PaperGeneratorRepository
import com.example.data.model.Scene3DConcept
import com.example.data.model.SceneWorldTheme
import com.example.data.model.SkyMood
import com.example.data.model.StorySceneTemplate
import com.example.data.model.Subject
import com.example.data.model.TeacherExpression
import com.example.data.model.TeacherGender
import com.example.data.model.TeacherGesture
import com.example.data.model.VideoVisualStyle
import kotlin.math.ceil

enum class Ai3dCourseMode(
    val id: String,
    val gujaratiLabel: String,
    val shortHint: String,
    val badgeEmoji: String
) {
    QUICK_REEL(
        id = "quick",
        gujaratiLabel = "ઝડપી રીલ",
        shortHint = "~1 મિનિટ સારાંશ",
        badgeEmoji = "⚡"
    ),
    FULL_CHAPTER(
        id = "full",
        gujaratiLabel = "સંપૂર્ણ પાઠ",
        shortHint = "બધા મુદ્દા (15–30 મિ.)",
        badgeEmoji = "📘"
    ),
    MASTERCLASS_LONG(
        id = "master60",
        gujaratiLabel = "1 કલાક+ માસ્ટરક્લાસ",
        shortHint = "ઊંડાણપૂર્વક (45–75+ મિ.)",
        badgeEmoji = "🎓"
    )
}

data class Ai3dCourseEpisode(
    val episodeIndex: Int,
    val episodeKey: String,
    val titleGujarati: String,
    val kindLabel: String,
    val summaryGujarati: String,
    val lessonPlan: Ai3dLessonPlan
) {
    val durationSeconds: Int get() = lessonPlan.totalDurationSeconds
}

data class FullChapterCoursePlan(
    val courseKey: String,
    val standard: String,
    val subjectId: String,
    val subjectName: String,
    val chapterId: String,
    val chapterTitle: String,
    val teacherGender: TeacherGender,
    val videoStyle: VideoVisualStyle,
    val mode: Ai3dCourseMode,
    val episodes: List<Ai3dCourseEpisode>
) {
    val totalDurationSeconds: Int get() = episodes.sumOf { it.durationSeconds }
}

/**
 * Builds complete, zero-skip full-chapter multi-episode video lectures (including 1-hour+ Masterclasses)
 * strictly grounded in verified GSEB textbook topics and supplementary notes.
 *
 * Designed as modular episodes so students can start watching at 0:00 immediately without
 * waiting 30–60 minutes for a single monolithic phone-CPU video encode, while still allowing
 * safe per-episode offline MP4 export and seamless auto-play chaining.
 */
object FullChapterCourseBuilder {

    fun formatDurationGujarati(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return when {
            hours > 0 && mins > 0 -> "$hours કલાક $mins મિનિટ"
            hours > 0 -> "$hours કલાક"
            mins > 0 && secs > 0 -> "$mins મિ. $secs સે."
            mins > 0 -> "$mins મિનિટ"
            else -> "$secs સે."
        }
    }

    /**
     * Estimates realistic Gujarati narration duration (~2.1 words/sec + visual pause buffer).
     */
    private fun estimateNarrationSeconds(text: String, minSec: Int = 18, maxSec: Int = 75): Int {
        val wordCount = text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        val estimated = ceil(wordCount / 1.9).toInt() + 6
        return estimated.coerceIn(minSec, maxSec)
    }

    fun buildFullChapterCourse(
        standard: String,
        subject: Subject,
        chapter: Chapter,
        teacherGender: TeacherGender,
        videoStyle: VideoVisualStyle = VideoVisualStyle.STORYBOOK_REEL_9_16,
        mode: Ai3dCourseMode = Ai3dCourseMode.MASTERCLASS_LONG
    ): FullChapterCoursePlan {
        val normStd = PaperGeneratorRepository.normalizeStandard(standard)
        val baseKey = "${normStd}::${subject.id}::${chapter.id}::${teacherGender.id}::${videoStyle.id}::${mode.id}"
        val fullText = Ai3dLessonScriptEngine.collectVerifiedChapterFacts(standard, subject, chapter)
        val primaryConcept = Ai3dLessonScriptEngine.selectConceptForChapter(subject.name, subject.id, chapter.title, fullText)
        val (primaryWorld, primaryProp) = Ai3dLessonScriptEngine.selectWorldAndHeroProp(subject.name, subject.id, chapter.title, fullText)
        val (formulaRibbon, flowSteps) = Ai3dConceptKnowledge.getDiagramFormulaRibbon(primaryConcept)
        val isMaster = mode == Ai3dCourseMode.MASTERCLASS_LONG

        val episodes = mutableListOf<Ai3dCourseEpisode>()

        fun addEpisode(
            title: String,
            kindLabel: String,
            summary: String,
            concept: Scene3DConcept,
            world: SceneWorldTheme,
            scenes: List<Lesson3DScene>
        ) {
            val idx = episodes.size
            val epKey = "${baseKey}::ep${idx + 1}_v1"
            val indexedScenes = scenes.mapIndexed { sIdx, sc -> sc.copy(sceneIndex = sIdx) }
            val plan = Ai3dLessonPlan(
                lessonKey = epKey,
                standard = standard,
                subjectId = subject.id,
                subjectName = subject.name,
                chapterId = chapter.id,
                chapterTitle = "${chapter.title} • ભાગ ${idx + 1}: $title",
                teacherGender = teacherGender.id,
                primaryConcept = concept.name,
                verifiedSourceSummary = "${chapter.title} • ભાગ ${idx + 1} (${kindLabel})",
                scenes = indexedScenes,
                aiBackendUsed = "GSEB Full-Chapter Studio (${mode.gujaratiLabel})",
                hasBakedVoice = false,
                videoStyle = videoStyle.name,
                worldTheme = world.name
            )
            episodes.add(
                Ai3dCourseEpisode(
                    episodeIndex = idx,
                    episodeKey = epKey,
                    titleGujarati = title,
                    kindLabel = kindLabel,
                    summaryGujarati = summary,
                    lessonPlan = plan
                )
            )
        }

        // Episode 1: Full Chapter Roadmap & Introduction
        val topicListNames = chapter.topics.mapIndexed { i, t -> "${i + 1}. ${t.name}" }
        val introScenes = mutableListOf(
            Lesson3DScene(
                sceneIndex = 0,
                sceneTitle = "પ્રકરણ પરિચય",
                narrationGujarati = "નમસ્તે વિદ્યાર્થી મિત્રો! હું ${teacherGender.gujaratiName} છું. આજે આપણે $standard ${subject.name} નું સંપૂર્ણ પ્રકરણ '${chapter.title}' વિગતવાર અને સરળ ભાષામાં શીખીશું. આખા લેક્ચરમાં આપણે કુલ ${chapter.topics.size} મુખ્ય મુદ્દાઓ, 3D આકૃતિઓ, સૂત્રો અને પરીક્ષાના મહત્વના પ્રશ્નો સમજીશું.",
                subtitleGujarati = "સંપૂર્ણ પ્રકરણ: '${chapter.title}' (${chapter.topics.size} મુદ્દાઓ)",
                boardBullet = chapter.title,
                conceptType = primaryConcept.name,
                gesture = TeacherGesture.GREETING.name,
                expression = TeacherExpression.HAPPY.name,
                cameraShot = FilmCameraShot.WIDE_ESTABLISHING.name,
                durationSeconds = if (isMaster) 55 else 24,
                storyTemplate = StorySceneTemplate.TITLE_INTRO.name,
                heroCallout = chapter.title.take(30),
                pillBadge = "ભાગ ૧ • પ્રસ્તાવના",
                skyMood = SkyMood.MORNING.name,
                worldTheme = primaryWorld.name,
                heroProp = primaryProp.name
            ),
            Lesson3DScene(
                sceneIndex = 1,
                sceneTitle = "આપણે શું શીખીશું?",
                narrationGujarati = "ચાલો આખા પ્રકરણનો રોડમેપ જોઈએ. આ પ્રકરણમાં આપણે આ મુદ્દાઓ ક્રમશઃ શીખીશું: ${topicListNames.joinToString(", ")}. શાંતિથી નોટબુક અને પેન સાથે રાખો અને દરેક મુદ્દાને સમજીને નોંધતા જાઓ.",
                subtitleGujarati = topicListNames.take(3).joinToString(" • ").ifBlank { chapter.title },
                boardBullet = topicListNames.take(2).joinToString(" | ").ifBlank { chapter.title },
                conceptType = primaryConcept.name,
                gesture = TeacherGesture.EXPLAINING.name,
                expression = TeacherExpression.ENCOURAGING.name,
                cameraShot = FilmCameraShot.TEACHER_MEDIUM.name,
                durationSeconds = if (isMaster) 60 else 28,
                storyTemplate = StorySceneTemplate.RECAP_CHECKLIST.name,
                heroCallout = "અભ્યાસ નકશો",
                pillBadge = "Roadmap",
                skyMood = SkyMood.NIGHT_STARS.name,
                checklistItems = topicListNames.take(4),
                worldTheme = primaryWorld.name,
                heroProp = primaryProp.name
            )
        )
        if (isMaster) {
            introScenes.add(
                Lesson3DScene(
                    sceneIndex = 2,
                    sceneTitle = "મુખ્ય સિદ્ધાંત અને સૂત્ર",
                    narrationGujarati = "શરૂ કરતા પહેલા આ પ્રકરણનો પાયાનો સિદ્ધાંત યાદ રાખો: $formulaRibbon. તેના ત્રણ મુખ્ય પગલાં છે: ${flowSteps.joinToString(", પછી ")}. આગળના દરેક ભાગમાં આપણે આ સિદ્ધાંતને ઉદાહરણ સાથે ઊંડાણથી જોઈશું.",
                    subtitleGujarati = formulaRibbon,
                    boardBullet = flowSteps.joinToString(" → "),
                    conceptType = primaryConcept.name,
                    gesture = TeacherGesture.POINTING.name,
                    expression = TeacherExpression.AMAZED.name,
                    cameraShot = FilmCameraShot.HERO_ORBIT.name,
                    durationSeconds = 55,
                    storyTemplate = StorySceneTemplate.SCIENCE_MATH_DIAGRAM.name,
                    heroCallout = "મુખ્ય સિદ્ધાંત",
                    pillBadge = primaryConcept.categoryTag,
                    skyMood = SkyMood.SUNSET.name,
                    worldTheme = primaryWorld.name,
                    heroProp = primaryProp.name
                )
            )
        }
        addEpisode(
            title = "પ્રસ્તાવના અને અભ્યાસ નકશો",
            kindLabel = "પ્રસ્તાવના",
            summary = "આખા પ્રકરણની ઝલક અને ${chapter.topics.size} મુદ્દાઓનો રોડમેપ",
            concept = primaryConcept,
            world = primaryWorld,
            scenes = introScenes
        )

        // Episodes 2..N: EVERY SINGLE TOPIC in chapter.topics — zero skipped content!
        val skyCycle = listOf(SkyMood.MORNING, SkyMood.SUNSET, SkyMood.DUSK)
        chapter.topics.forEachIndexed { tIdx, topic ->
            val topicConcept = Ai3dLessonScriptEngine.selectConceptForChapter(subject.name, subject.id, "${chapter.title} ${topic.name}", topic.content)
            val (topicWorld, topicProp) = Ai3dLessonScriptEngine.selectWorldAndHeroProp(subject.name, subject.id, "${chapter.title} ${topic.name}", topic.content)
            val (tFormula, tSteps) = Ai3dConceptKnowledge.getDiagramFormulaRibbon(topicConcept)

            val paragraphs = topic.content
                .split(Regex("\\n+"))
                .map { it.trim() }
                .filter { it.isNotBlank() }

            val topicScenes = mutableListOf<Lesson3DScene>()

            // Scene A: Topic Opening
            topicScenes.add(
                Lesson3DScene(
                    sceneIndex = 0,
                    sceneTitle = "${topic.name} — સમજૂતી",
                    narrationGujarati = "હવે આપણે મુદ્દો ${tIdx + 1}: '${topic.name}' વિગતવાર સમજીશું. આ મુદ્દો '${chapter.title}' પ્રકરણમાં ખૂબ જ મહત્વનો છે. ચાલો તેને સરળ શબ્દોમાં અને 3D ઉદાહરણ દ્વારા જોઈએ.",
                    subtitleGujarati = "મુદ્દો ${tIdx + 1}: ${topic.name}",
                    boardBullet = topic.name,
                    conceptType = topicConcept.name,
                    gesture = TeacherGesture.POINTING.name,
                    expression = TeacherExpression.HAPPY.name,
                    cameraShot = FilmCameraShot.WIDE_ESTABLISHING.name,
                    durationSeconds = if (isMaster) 40 else 18,
                    storyTemplate = StorySceneTemplate.LOCATION_SETTING.name,
                    heroCallout = topic.name.take(24),
                    pillBadge = "મુદ્દો ${tIdx + 1}/${chapter.topics.size}",
                    skyMood = skyCycle[tIdx % skyCycle.size].name,
                    worldTheme = topicWorld.name,
                    heroProp = topicProp.name
                )
            )

            // Scene B+: Every single paragraph from textbook content!
            val safeParas = if (paragraphs.isNotEmpty()) paragraphs else listOf(topic.name)
            safeParas.forEachIndexed { pIdx, para ->
                val cleanText = para.replace(Regex("\\s+"), " ").trim()
                val narDur = estimateNarrationSeconds(
                    cleanText,
                    minSec = if (isMaster) 48 else 22,
                    maxSec = if (isMaster) 110 else 48
                )
                val tpl = when {
                    pIdx % 3 == 0 -> StorySceneTemplate.SCIENCE_MATH_DIAGRAM
                    pIdx % 3 == 1 -> StorySceneTemplate.BUILDING_PROGRESS
                    else -> StorySceneTemplate.LOCATION_SETTING
                }
                topicScenes.add(
                    Lesson3DScene(
                        sceneIndex = topicScenes.size,
                        sceneTitle = "${topic.name} • ભાગ ${pIdx + 1}",
                        narrationGujarati = cleanText + if (isMaster) " આ વાતને તમારી નોટબુકમાં એકવાર ધ્યાનથી લખીને સમજી લેજો." else "",
                        subtitleGujarati = cleanText.take(105),
                        boardBullet = cleanText.take(68),
                        conceptType = topicConcept.name,
                        gesture = if (pIdx % 2 == 0) TeacherGesture.EXPLAINING.name else TeacherGesture.POINTING.name,
                        expression = TeacherExpression.EXPLAINING.name,
                        cameraShot = if (pIdx % 2 == 0) FilmCameraShot.CONCEPT_CLOSEUP.name else FilmCameraShot.TEACHER_MEDIUM.name,
                        durationSeconds = narDur,
                        storyTemplate = tpl.name,
                        heroCallout = tSteps.getOrNull(pIdx % tSteps.size) ?: topic.name.take(20),
                        pillBadge = "${topic.name.take(20)} • ${pIdx + 1}",
                        skyMood = skyCycle[(tIdx + pIdx) % skyCycle.size].name,
                        worldTheme = topicWorld.name,
                        heroProp = topicProp.name
                    )
                )
            }

            // Key Points Deep-Dive Scene(s)
            if (topic.keyPoints.isNotEmpty()) {
                val kpNarration = "આ મુદ્દાના સૌથી અગત્યના યાદ રાખવાના મુદ્દા આ છે: " +
                    topic.keyPoints.mapIndexed { k, v -> "${k + 1}. $v" }.joinToString(". ") +
                    if (isMaster) ". પરીક્ષામાં આ મુદ્દામાંથી સીધા પ્રશ્નો પૂછાઈ શકે છે, એટલે દરેક શબ્દ ધ્યાનથી યાદ રાખજો." else ""
                topicScenes.add(
                    Lesson3DScene(
                        sceneIndex = topicScenes.size,
                        sceneTitle = "મહત્વના મુદ્દા",
                        narrationGujarati = kpNarration,
                        subtitleGujarati = topic.keyPoints.first(),
                        boardBullet = topic.keyPoints.take(2).joinToString(" • ").take(72),
                        conceptType = topicConcept.name,
                        gesture = TeacherGesture.POINTING.name,
                        expression = TeacherExpression.ENCOURAGING.name,
                        cameraShot = FilmCameraShot.HERO_ORBIT.name,
                        durationSeconds = estimateNarrationSeconds(kpNarration, minSec = if (isMaster) 55 else 24, maxSec = 95),
                        storyTemplate = StorySceneTemplate.RECAP_CHECKLIST.name,
                        heroCallout = "યાદ રાખજો!",
                        pillBadge = "મુખ્ય મુદ્દા",
                        skyMood = SkyMood.NIGHT_STARS.name,
                        checklistItems = topic.keyPoints.take(4),
                        worldTheme = topicWorld.name,
                        heroProp = topicProp.name
                    )
                )
            }

            // Masterclass extra: Deep Application + Common Exam Mistake Scene
            if (isMaster) {
                topicScenes.add(
                    Lesson3DScene(
                        sceneIndex = topicScenes.size,
                        sceneTitle = "સૂત્ર, ઉપયોગ અને પરીક્ષા ટિપ",
                        narrationGujarati = "ચાલો '${topic.name}' ને પરીક્ષાની દ્રષ્ટિએ પાક્કું કરીએ. યાદ રાખો: $tFormula. જ્યારે પણ ઉત્તર લખો ત્યારે આ ક્રમ જાળવો: ${tSteps.joinToString(", ત્યારબાદ ")}. ઘણા વિદ્યાર્થીઓ ઉતાવળમાં એકમ કે મુખ્ય પગલું લખવાનું ભૂલી જાય છે, તમે એવી ભૂલ ન કરશો!",
                        subtitleGujarati = "પરીક્ષા ટિપ: $tFormula",
                        boardBullet = "${tSteps.joinToString(" → ")} • $tFormula".take(72),
                        conceptType = topicConcept.name,
                        gesture = TeacherGesture.EXPLAINING.name,
                        expression = TeacherExpression.AMAZED.name,
                        cameraShot = FilmCameraShot.CONCEPT_CLOSEUP.name,
                        durationSeconds = 68,
                        storyTemplate = StorySceneTemplate.SCIENCE_MATH_DIAGRAM.name,
                        heroCallout = "પરીક્ષા ટિપ",
                        pillBadge = "3D સમજૂતી",
                        skyMood = SkyMood.MORNING.name,
                        worldTheme = topicWorld.name,
                        heroProp = topicProp.name
                    )
                )
                // Extra practice reflection pause scene so learners actually absorb the topic
                topicScenes.add(
                    Lesson3DScene(
                        sceneIndex = topicScenes.size,
                        sceneTitle = "સ્વ-મહાવરો અને વિચાર",
                        narrationGujarati = "હવે 30 સેકન્ડ માટે મનમાં '${topic.name}' નું પુનરાવર્તન કરો. શું તમે તમારા પોતાના શબ્દોમાં સમજાવી શકો છો કે ${topic.keyPoints.firstOrNull() ?: topic.name}? જો હા, તો શાબાશ! ચાલો આગળના ભાગ તરફ જઈએ.",
                        subtitleGujarati = "સ્વ-મહાવરો: ${topic.name} મનમાં દોહરાવો!",
                        boardBullet = "પુનરાવર્તન: ${topic.name}",
                        conceptType = topicConcept.name,
                        gesture = TeacherGesture.CELEBRATING.name,
                        expression = TeacherExpression.HAPPY.name,
                        cameraShot = FilmCameraShot.FINALE_CELEBRATION.name,
                        durationSeconds = 48,
                        storyTemplate = StorySceneTemplate.COMMUNITY_ACTION.name,
                        heroCallout = "મહાવરો કરો",
                        pillBadge = "Active Recall",
                        skyMood = SkyMood.SUNSET.name,
                        worldTheme = topicWorld.name,
                        heroProp = topicProp.name
                    )
                )
            }

            addEpisode(
                title = topic.name,
                kindLabel = "મુદ્દો ${tIdx + 1}",
                summary = topic.keyPoints.firstOrNull() ?: safeParas.first().take(70),
                concept = topicConcept,
                world = topicWorld,
                scenes = topicScenes
            )
        }

        // Supplementary Master Study Notes Episode(s) when available (e.g., Std 10 formulas & notes)
        if (PaperGeneratorRepository.normalizeStandard(standard) == "10") {
            val extraNotes = GujaratiStudyMaterialRepository.masterStudyMaterials.filter { item ->
                item.subjectId.equals(subject.id, ignoreCase = true) &&
                    (item.chapterTitle.contains(chapter.title.take(10), ignoreCase = true) ||
                        chapter.title.contains(item.chapterTitle.take(10), ignoreCase = true))
            }.take(if (isMaster) 4 else 2)

            extraNotes.forEach { note ->
                val noteScenes = mutableListOf<Lesson3DScene>()
                val formulaLine = if (note.keyFormulas.isNotEmpty()) {
                    "ખાસ સૂત્રો: " + note.keyFormulas.joinToString(", ")
                } else ""
                val body = note.content.replace(Regex("\\s+"), " ").trim()
                noteScenes.add(
                    Lesson3DScene(
                        sceneIndex = 0,
                        sceneTitle = note.title,
                        narrationGujarati = "પૂરક નોંધ: ${note.title}. $formulaLine. ${body.take(450)}",
                        subtitleGujarati = note.keyFormulas.firstOrNull() ?: note.title,
                        boardBullet = note.keyFormulas.firstOrNull()?.take(68) ?: note.title.take(68),
                        conceptType = primaryConcept.name,
                        gesture = TeacherGesture.POINTING.name,
                        expression = TeacherExpression.EXPLAINING.name,
                        cameraShot = FilmCameraShot.CONCEPT_CLOSEUP.name,
                        durationSeconds = if (isMaster) 90 else 40,
                        storyTemplate = StorySceneTemplate.SCIENCE_MATH_DIAGRAM.name,
                        heroCallout = "ખાસ નોંધ",
                        pillBadge = note.category.gujaratiLabel.ifBlank { "પૂરક નોંધ" }.take(24),
                        skyMood = SkyMood.MORNING.name,
                        worldTheme = primaryWorld.name,
                        heroProp = primaryProp.name
                    )
                )
                if (note.content.length > 450 && isMaster) {
                    val rest = body.drop(450).take(500)
                    noteScenes.add(
                        Lesson3DScene(
                            sceneIndex = 1,
                            sceneTitle = "${note.title} • વધુ સમજૂતી",
                            narrationGujarati = rest,
                            subtitleGujarati = rest.take(98),
                            boardBullet = note.title.take(65),
                            conceptType = primaryConcept.name,
                            gesture = TeacherGesture.EXPLAINING.name,
                            expression = TeacherExpression.HAPPY.name,
                            cameraShot = FilmCameraShot.TEACHER_MEDIUM.name,
                            durationSeconds = 75,
                            storyTemplate = StorySceneTemplate.BUILDING_PROGRESS.name,
                            heroCallout = "વિગતવાર નોંધ",
                            pillBadge = "બોર્ડ તૈયારી",
                            skyMood = SkyMood.DUSK.name,
                            worldTheme = primaryWorld.name,
                            heroProp = primaryProp.name
                        )
                    )
                }
                addEpisode(
                    title = "વિશેષ નોંધ: ${note.title.take(26)}",
                    kindLabel = "સૂત્રો / નોંધ",
                    summary = formulaLine.ifBlank { body.take(65) },
                    concept = primaryConcept,
                    world = primaryWorld,
                    scenes = noteScenes
                )
            }
        }

        // Masterclass: Dedicated Full-Chapter Formula & Key-Terms Marathon Revision Episode
        val checklist = chapter.topics.flatMap { it.keyPoints }.ifEmpty { chapter.topics.map { it.name } }
        if (isMaster) {
            val chunkedFacts = checklist.chunked(4).take(4)
            val revScenes = mutableListOf<Lesson3DScene>()
            chunkedFacts.forEachIndexed { cIdx, group ->
                val text = "રિવિઝન રાઉન્ડ ${cIdx + 1}: " + group.joinToString(". ")
                revScenes.add(
                    Lesson3DScene(
                        sceneIndex = revScenes.size,
                        sceneTitle = "મહાવરો રાઉન્ડ ${cIdx + 1}",
                        narrationGujarati = text,
                        subtitleGujarati = group.firstOrNull() ?: chapter.title,
                        boardBullet = group.take(2).joinToString(" • ").take(72),
                        conceptType = primaryConcept.name,
                        gesture = TeacherGesture.POINTING.name,
                        expression = TeacherExpression.ENCOURAGING.name,
                        cameraShot = FilmCameraShot.HERO_ORBIT.name,
                        durationSeconds = 65,
                        storyTemplate = StorySceneTemplate.RECAP_CHECKLIST.name,
                        heroCallout = "રિવિઝન ${cIdx + 1}",
                        pillBadge = "Master Recap",
                        skyMood = SkyMood.NIGHT_STARS.name,
                        checklistItems = group,
                        worldTheme = primaryWorld.name,
                        heroProp = primaryProp.name
                    )
                )
            }
            if (revScenes.isNotEmpty()) {
                addEpisode(
                    title = "સંપૂર્ણ સૂત્ર અને મુદ્દા રિવિઝન",
                    kindLabel = "રિવિઝન",
                    summary = "આખા પ્રકરણના બધા જ મુખ્ય મુદ્દાઓનું એકસાથે ઝડપી પુનરાવર્તન",
                    concept = primaryConcept,
                    world = primaryWorld,
                    scenes = revScenes
                )
            }
        }

        // Final Episode: Celebration + Master Checklist + Quiz Readiness
        val finaleScenes = listOf(
            Lesson3DScene(
                sceneIndex = 0,
                sceneTitle = "શાબાશ! પ્રકરણ પૂર્ણ",
                narrationGujarati = "ખૂબ ખૂબ અભિનંદન! તમે '${chapter.title}' નું સંપૂર્ણ લેક્ચર સફળતાપૂર્વક પૂર્ણ કર્યું છે. હવે તમે દરેક પ્રશ્નનો આત્મવિશ્વાસથી જવાબ આપી શકો છો.",
                subtitleGujarati = "શાબાશ! '${chapter.title}' પૂર્ણ થયું!",
                boardBullet = chapter.title,
                conceptType = primaryConcept.name,
                gesture = TeacherGesture.CELEBRATING.name,
                expression = TeacherExpression.HAPPY.name,
                cameraShot = FilmCameraShot.FINALE_CELEBRATION.name,
                durationSeconds = if (isMaster) 45 else 20,
                storyTemplate = StorySceneTemplate.CELEBRATION_FINALE.name,
                heroCallout = "શાબાશ!",
                pillBadge = "સંપૂર્ણ પાઠ પૂર્ણ",
                skyMood = SkyMood.CELEBRATION.name,
                worldTheme = primaryWorld.name,
                heroProp = primaryProp.name
            ),
            Lesson3DScene(
                sceneIndex = 1,
                sceneTitle = "યાદ રાખજો! • અંતિમ સારાંશ",
                narrationGujarati = "છેલ્લી વાર મુખ્ય મુદ્દા યાદ કરી લઈએ: ${checklist.take(4).joinToString(", ")}. હવે નીચેની 3-પ્રશ્ન ઝડપી ક્વિઝ આપીને તમારું જ્ઞાન તરત ચકાસો!",
                subtitleGujarati = "હવે 3-પ્રશ્ન ક્વિઝ આપીને તૈયારી ચકાસો!",
                boardBullet = formulaRibbon.take(70),
                conceptType = primaryConcept.name,
                gesture = TeacherGesture.CELEBRATING.name,
                expression = TeacherExpression.ENCOURAGING.name,
                cameraShot = FilmCameraShot.FINALE_CELEBRATION.name,
                durationSeconds = if (isMaster) 55 else 24,
                storyTemplate = StorySceneTemplate.RECAP_CHECKLIST.name,
                heroCallout = "યાદ રાખજો!",
                pillBadge = "અંતિમ સારાંશ",
                skyMood = SkyMood.NIGHT_STARS.name,
                checklistItems = checklist.take(4),
                worldTheme = primaryWorld.name,
                heroProp = primaryProp.name
            )
        )
        addEpisode(
            title = "અંતિમ સારાંશ અને ક્વિઝ તૈયારી",
            kindLabel = "સમાપન",
            summary = "યાદ રાખવાના મુખ્ય મુદ્દા + 3-પ્રશ્ન ઝડપી ક્વિઝ",
            concept = primaryConcept,
            world = primaryWorld,
            scenes = finaleScenes
        )

        return FullChapterCoursePlan(
            courseKey = baseKey,
            standard = standard,
            subjectId = subject.id,
            subjectName = subject.name,
            chapterId = chapter.id,
            chapterTitle = chapter.title,
            teacherGender = teacherGender,
            videoStyle = videoStyle,
            mode = mode,
            episodes = episodes
        )
    }

    /**
     * Generates a clean, complete lecture script (JSON-like readable text) that can be shared
     * to a PC running Ollama + Blender + FFmpeg to render a single 1080p 1-hour+ MP4 file.
     */
    fun buildShareableFullScriptText(course: FullChapterCoursePlan): String {
        val sb = StringBuilder()
        sb.appendLine("=== GSEB FULL CHAPTER 3D LECTURE SCRIPT ===")
        sb.appendLine("Standard: ${course.standard}")
        sb.appendLine("Subject: ${course.subjectName}")
        sb.appendLine("Chapter: ${course.chapterTitle}")
        sb.appendLine("Teacher: ${course.teacherGender.gujaratiName} (${course.teacherGender.roleLabel})")
        sb.appendLine("Mode: ${course.mode.gujaratiLabel}")
        sb.appendLine("Total Episodes: ${course.episodes.size}")
        sb.appendLine("Total Duration: ${formatDurationGujarati(course.totalDurationSeconds)} (${course.totalDurationSeconds} sec)")
        sb.appendLine()
        course.episodes.forEach { ep ->
            sb.appendLine("--- PART ${ep.episodeIndex + 1}: ${ep.titleGujarati} (${formatDurationGujarati(ep.durationSeconds)}) ---")
            ep.lessonPlan.scenes.forEach { sc ->
                sb.appendLine("[${sc.durationSeconds}s | ${sc.storyTemplate} | ${sc.conceptType}] ${sc.sceneTitle}")
                sb.appendLine("Narration: ${sc.narrationGujarati}")
                sb.appendLine("Board: ${sc.boardBullet}")
                sb.appendLine()
            }
        }
        return sb.toString()
    }
}
