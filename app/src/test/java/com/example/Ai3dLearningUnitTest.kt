package com.example

import com.example.ai3d.Ai3dLessonScriptEngine
import com.example.data.model.PaperGeneratorRepository
import com.example.data.model.Scene3DConcept
import com.example.data.model.StudyRepository
import com.example.data.model.TeacherGender
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Ai3dLearningUnitTest {

    @Test
    fun allStandards1To12HaveVerifiedSubjectsAndChapters() {
        assertEquals(12, StudyRepository.allStandards.size)
        for (std in StudyRepository.allStandards) {
            val subjects = StudyRepository.getSubjectsForStandard(std)
            assertTrue("Expected subjects for $std", subjects.isNotEmpty())
            for (sub in subjects) {
                assertTrue("Expected chapters for $std / ${sub.name}", sub.chapters.isNotEmpty())
            }
        }
    }

    @Test
    fun verifiedChapterFactsGroundStrictlyInTextbookTopics() {
        val subjects = StudyRepository.getSubjectsForStandard("ધોરણ ૧૦")
        val science = subjects.first { it.id.contains("science") || it.name.contains("વિજ્ઞાન") }
        val chapter = science.chapters.first()
        val facts = Ai3dLessonScriptEngine.collectVerifiedChapterFacts("ધોરણ ૧૦", science, chapter)

        assertTrue(facts.contains(chapter.title))
        assertTrue(facts.contains(chapter.topics.first().name))
    }

    @Test
    fun conceptSelectionMapsAcrossSubjectsAccurately() {
        assertEquals(
            Scene3DConcept.ATOM,
            Ai3dLessonScriptEngine.selectConceptForChapter("વિજ્ઞાન", "sci", "રાસાયણિક પ્રક્રિયાઓ અને સમીકરણો", "")
        )
        assertEquals(
            Scene3DConcept.PYTHAGORAS_MATH,
            Ai3dLessonScriptEngine.selectConceptForChapter("ગણિત", "math", "ત્રિકોણ અને પાયથાગોરસ પ્રમેય", "")
        )
        assertEquals(
            Scene3DConcept.OPTICS_PRISM,
            Ai3dLessonScriptEngine.selectConceptForChapter("ભૌતિક વિજ્ઞાન", "phy", "પ્રકાશ - પરાવર્તન અને પ્રિઝમ", "")
        )
        assertEquals(
            Scene3DConcept.HERITAGE_MONUMENT,
            Ai3dLessonScriptEngine.selectConceptForChapter("સામાજિક વિજ્ઞાન", "soc", "ભારતનો સાંસ્કૃતિક વારસો", "")
        )
        assertEquals(
            Scene3DConcept.EARTH_GLOBE,
            Ai3dLessonScriptEngine.selectConceptForChapter("ભૂગોળ", "geo", "પૃથ્વી અને સૌરમંડળ", "")
        )
    }

    @Test
    fun deterministicPlanAndMoshiRoundtripWorkForBothTeachers() = runBlocking {
        val std = "ધોરણ ૧૦"
        val subjects = StudyRepository.getSubjectsForStandard(std)
        val math = subjects.first { PaperGeneratorRepository.getSubjectCategory(it.name, it.id) == "math" }
        val chapter = math.chapters.first()

        for (gender in TeacherGender.entries) {
            val plan = Ai3dLessonScriptEngine.generateLessonPlan(
                standard = std,
                subject = math,
                chapter = chapter,
                teacherGender = gender
            )
            assertTrue(plan.scenes.size >= 3)
            assertEquals(gender.id, plan.teacherGender)
            assertTrue(plan.scenes.first().narrationGujarati.contains(gender.gujaratiName))

            val json = Ai3dLessonScriptEngine.toJson(plan)
            val parsed = Ai3dLessonScriptEngine.fromJson(json)
            assertNotNull(parsed)
            assertEquals(plan.lessonKey, parsed?.lessonKey)
            assertEquals(plan.scenes.size, parsed?.scenes?.size)

            val distinctShots = plan.scenes.map { it.resolvedCameraShot() }.distinct()
            assertTrue("Expected multi-shot cinematography for 3D film", distinctShots.size >= 3)
        }
    }

    @Test
    fun generatedBgmPcmIsAudibleAndNormalized() {
        val pcm = com.example.ai3d.Ai3dVideoExporter.generateAmbientBgmPcm(sampleRate = 22050, durationSec = 4)
        assertEquals(22050 * 4, pcm.size)
        val peak = pcm.maxOf { kotlin.math.abs(it.toInt()) }
        assertTrue("BGM peak amplitude should be clearly audible (> 1500), was $peak", peak > 1500)
    }

    @Test
    fun storybookReelGeneratesChecklistAndVariedTemplates() = runBlocking {
        val std = "ધોરણ ૧૦"
        val subjects = StudyRepository.getSubjectsForStandard(std)
        val social = subjects.first { PaperGeneratorRepository.getSubjectCategory(it.name, it.id) == "social_science" }
        val chapter = social.chapters.first()

        val plan = Ai3dLessonScriptEngine.generateLessonPlan(
            standard = std,
            subject = social,
            chapter = chapter,
            teacherGender = TeacherGender.GIRL,
            videoStyle = com.example.data.model.VideoVisualStyle.STORYBOOK_REEL_9_16
        )

        assertEquals(
            com.example.data.model.VideoVisualStyle.STORYBOOK_REEL_9_16,
            plan.resolvedVideoStyle()
        )
        assertTrue(plan.lessonKey.contains("story916"))
        assertEquals(
            com.example.data.model.StorySceneTemplate.TITLE_INTRO,
            plan.scenes.first().resolvedStoryTemplate()
        )
        assertEquals(
            com.example.data.model.StorySceneTemplate.RECAP_CHECKLIST,
            plan.scenes.last().resolvedStoryTemplate()
        )
        assertEquals(
            com.example.data.model.SkyMood.NIGHT_STARS,
            plan.scenes.last().resolvedSkyMood()
        )
        assertTrue(plan.scenes.last().checklistItems.isNotEmpty())
        assertTrue(plan.scenes.map { it.resolvedStoryTemplate() }.distinct().size >= 3)
        assertTrue(plan.scenes.map { it.resolvedSkyMood() }.distinct().size >= 2)

        val roundtrip = Ai3dLessonScriptEngine.fromJson(Ai3dLessonScriptEngine.toJson(plan))
        assertNotNull(roundtrip)
        assertEquals(plan.videoStyle, roundtrip?.videoStyle)
        assertEquals(plan.scenes.last().checklistItems, roundtrip?.scenes?.last()?.checklistItems)
    }

    @Test
    fun generatedUpbeatStorybookBgmPcmIsAudible() {
        val pcm = com.example.ai3d.Ai3dVideoExporter.generateAmbientBgmPcm(sampleRate = 22050, durationSec = 4, upbeat = true)
        assertEquals(22050 * 4, pcm.size)
        val peak = pcm.maxOf { kotlin.math.abs(it.toInt()) }
        assertTrue("Upbeat BGM peak should be clearly audible (> 1500), was $peak", peak > 1500)
    }

    @Test
    fun eachSubjectGetsUniqueWorldAndNoTrainLeakage() {
        val mathPair = Ai3dLessonScriptEngine.selectWorldAndHeroProp("ગણિત", "math", "પાયથાગોરસ પ્રમેય", "ત્રિકોણ")
        assertEquals(com.example.data.model.SceneWorldTheme.MATH_GEOMETRY_STUDIO, mathPair.first)
        assertEquals(com.example.data.model.SceneHeroProp.GEOMETRY_SHAPES, mathPair.second)

        val chemPair = Ai3dLessonScriptEngine.selectWorldAndHeroProp("રસાયણવિજ્ઞાન", "chem", "એસિડ, બેઇઝ અને ક્ષાર", "રાસાયણિક પ્રક્રિયા")
        assertEquals(com.example.data.model.SceneWorldTheme.CHEMISTRY_LAB, chemPair.first)
        assertEquals(com.example.data.model.SceneHeroProp.MOLECULE_FLASK, chemPair.second)

        val bioPair = Ai3dLessonScriptEngine.selectWorldAndHeroProp("જીવવિજ્ઞાન", "bio", "કોષ અને જનીન", "DNA")
        assertEquals(com.example.data.model.SceneWorldTheme.BIOLOGY_NATURE_LAB, bioPair.first)
        assertEquals(com.example.data.model.SceneHeroProp.DNA_LEAF, bioPair.second)

        val phyPair = Ai3dLessonScriptEngine.selectWorldAndHeroProp("ભૌતિકવિજ્ઞાન", "phy", "વિદ્યુત પ્રવાહ", "ઓહ્મનો નિયમ")
        assertEquals(com.example.data.model.SceneWorldTheme.PHYSICS_TECH_STUDIO, phyPair.first)
        assertEquals(com.example.data.model.SceneHeroProp.ELECTRIC_WAVE, phyPair.second)

        val histPair = Ai3dLessonScriptEngine.selectWorldAndHeroProp("સામાજિક વિજ્ઞાન", "soc", "ભારતનો સાંસ્કૃતિક વારસો", "સ્મારક")
        assertEquals(com.example.data.model.SceneWorldTheme.HISTORY_HERITAGE_PALACE, histPair.first)
        assertEquals(com.example.data.model.SceneHeroProp.HERITAGE_ARCH, histPair.second)

        val econPair = Ai3dLessonScriptEngine.selectWorldAndHeroProp("અર્થશાસ્ત્ર", "eco", "રાષ્ટ્રીય આવક", "બજાર")
        assertEquals(com.example.data.model.SceneWorldTheme.COMMERCE_CITY_ECONOMY, econPair.first)
        assertEquals(com.example.data.model.SceneHeroProp.RISING_CHART, econPair.second)

        val robotPair = Ai3dLessonScriptEngine.selectWorldAndHeroProp("English", "eng", "The Human Robot", "Ram Singh-070")
        assertEquals(com.example.data.model.SceneWorldTheme.ROBOTICS_CYBER_LAB, robotPair.first)
        assertEquals(com.example.data.model.SceneHeroProp.ROBOT, robotPair.second)

        val litPair = Ai3dLessonScriptEngine.selectWorldAndHeroProp("ગુજરાતી", "guj", "વૈષ્ણવજન", "કાવ્ય")
        assertEquals(com.example.data.model.SceneWorldTheme.LITERATURE_LIBRARY, litPair.first)
        assertEquals(com.example.data.model.SceneHeroProp.OPEN_BOOK_PAGES, litPair.second)

        // Train should ONLY be selected for railway / Taj Nagar chapters!
        val railPair = Ai3dLessonScriptEngine.selectWorldAndHeroProp("English", "eng", "Against the Odds", "Tracks to Taj Nagar railway station")
        assertEquals(com.example.data.model.SceneWorldTheme.VILLAGE_RAILWAY, railPair.first)
        assertEquals(com.example.data.model.SceneHeroProp.TRAIN, railPair.second)

        // Verify ALL 8 non-rail topics have zero train leakage
        listOf(mathPair, chemPair, bioPair, phyPair, histPair, econPair, robotPair, litPair).forEach { (w, p) ->
            assertTrue("Non-rail chapter leaked TRAIN prop: $w", p != com.example.data.model.SceneHeroProp.TRAIN)
            assertTrue("Non-rail chapter leaked VILLAGE_RAILWAY world: $w", w != com.example.data.model.SceneWorldTheme.VILLAGE_RAILWAY)
        }
    }

    @Test
    fun conceptKnowledgeProvidesHotspotsAndFormulasForAll13Concepts() {
        for (concept in Scene3DConcept.entries) {
            val (formula, steps) = com.example.ai3d.Ai3dConceptKnowledge.getDiagramFormulaRibbon(concept)
            assertTrue("Formula blank for $concept", formula.isNotBlank())
            assertEquals("Expected 3 flow steps for $concept", 3, steps.size)

            val hotspots = com.example.ai3d.Ai3dConceptKnowledge.getHotspotsForConcept(concept)
            assertEquals("Expected 3 tap-to-learn hotspots for $concept", 3, hotspots.size)
            hotspots.forEach {
                assertTrue(it.labelGujarati.isNotBlank())
                assertTrue(it.detailGujarati.isNotBlank())
            }
        }
    }

    @Test
    fun postVideoQuickQuizBuilds3GroundedQuestions() = runBlocking {
        val std = "ધોરણ ૧૦"
        val subjects = StudyRepository.getSubjectsForStandard(std)
        val sci = subjects.first { PaperGeneratorRepository.getSubjectCategory(it.name, it.id) == "science" }
        val chapter = sci.chapters.first()
        val plan = Ai3dLessonScriptEngine.generateLessonPlan(std, sci, chapter, TeacherGender.BOY)

        val quiz = com.example.ai3d.Ai3dConceptKnowledge.buildPostVideoQuickQuiz(plan)
        assertEquals(3, quiz.size)
        quiz.forEach { q ->
            assertTrue(q.questionGujarati.isNotBlank())
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in 0..3)
            assertTrue(q.explanationGujarati.isNotBlank())
        }
    }

    @Test
    fun fullChapterMasterclassCoversEveryTopicAndFormatsDuration() {
        val std = "ધોરણ ૧૦"
        val subjects = StudyRepository.getSubjectsForStandard(std)
        val sci = subjects.first { PaperGeneratorRepository.getSubjectCategory(it.name, it.id) == "science" }
        val chapter = sci.chapters.first()

        val fullCourse = com.example.ai3d.FullChapterCourseBuilder.buildFullChapterCourse(
            standard = std,
            subject = sci,
            chapter = chapter,
            teacherGender = TeacherGender.BOY,
            mode = com.example.ai3d.Ai3dCourseMode.FULL_CHAPTER
        )
        val masterCourse = com.example.ai3d.FullChapterCourseBuilder.buildFullChapterCourse(
            standard = std,
            subject = sci,
            chapter = chapter,
            teacherGender = TeacherGender.GIRL,
            mode = com.example.ai3d.Ai3dCourseMode.MASTERCLASS_LONG
        )

        assertTrue("Expected multiple episodes for full chapter", fullCourse.episodes.size >= chapter.topics.size + 2)
        assertTrue("Expected masterclass duration >= full chapter duration", masterCourse.totalDurationSeconds >= fullCourse.totalDurationSeconds)
        assertTrue("Expected full chapter duration > 120s", fullCourse.totalDurationSeconds > 120)

        chapter.topics.forEach { topic ->
            val covered = fullCourse.episodes.any { it.titleGujarati == topic.name }
            assertTrue("Missing topic episode for '${topic.name}'", covered)
        }

        assertEquals(
            "1 કલાક 5 મિનિટ",
            com.example.ai3d.FullChapterCourseBuilder.formatDurationGujarati(3900)
        )
        assertEquals(
            "2 કલાક",
            com.example.ai3d.FullChapterCourseBuilder.formatDurationGujarati(7200)
        )

        val script = com.example.ai3d.FullChapterCourseBuilder.buildShareableFullScriptText(masterCourse)
        assertTrue(script.contains("=== GSEB FULL CHAPTER 3D LECTURE SCRIPT ==="))
        assertTrue(script.contains(chapter.title))
        assertTrue(script.contains("PART 1:"))
    }

    @Test
    fun fullChapterMcqTestAndClockFormatterWork() {
        val std = "ધોરણ ૧૦"
        val subjects = StudyRepository.getSubjectsForStandard(std)
        val sci = subjects.first { PaperGeneratorRepository.getSubjectCategory(it.name, it.id) == "science" }
        val chapter = sci.chapters.first()
        val course = com.example.ai3d.FullChapterCourseBuilder.buildFullChapterCourse(
            standard = std,
            subject = sci,
            chapter = chapter,
            teacherGender = TeacherGender.BOY,
            mode = com.example.ai3d.Ai3dCourseMode.FULL_CHAPTER
        )

        val mcqs = com.example.ai3d.Ai3dConceptKnowledge.buildFullChapterMcqTest(course)
        assertTrue("Expected at least 3 MCQs for full chapter test", mcqs.size >= 3)
        assertTrue("Expected at most 10 MCQs for full chapter test", mcqs.size <= 10)
        mcqs.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in 0..3)
            assertTrue(q.questionGujarati.isNotBlank())
            assertTrue(q.explanationGujarati.isNotBlank())
        }

        assertEquals("0:00", com.example.ai3d.Ai3dCoursePreferences.formatClock(0))
        assertEquals("1:05", com.example.ai3d.Ai3dCoursePreferences.formatClock(65))
        assertEquals("62:30", com.example.ai3d.Ai3dCoursePreferences.formatClock(3750))
    }

    @Test
    fun progressAndLinkingHelpersWork() {
        val prefs = com.example.ai3d.Ai3dCoursePreferences
        // Readiness meter: 60% watch + 40% MCQ
        assertEquals(0, prefs.computeReadinessPercent(0, 5, 0))
        assertEquals(60, prefs.computeReadinessPercent(5, 5, 0))
        assertEquals(100, prefs.computeReadinessPercent(5, 5, 100))
        assertEquals(62, prefs.computeReadinessPercent(2, 4, 80))

        // Byte formatting for offline MP4 storage screen
        assertEquals("512 B", prefs.formatBytesReadable(512L))
        assertEquals("2 KB", prefs.formatBytesReadable(2048L))
        assertEquals("1.5 MB", prefs.formatBytesReadable((1.5 * 1024 * 1024).toLong()))

        // Daily streak math (API-24 safe)
        assertEquals(1, prefs.computeUpdatedStreak(null, 0, "2026-12-24", "2026-12-23"))
        assertEquals(4, prefs.computeUpdatedStreak("2026-12-24", 4, "2026-12-24", "2026-12-23"))
        assertEquals(5, prefs.computeUpdatedStreak("2026-12-23", 4, "2026-12-24", "2026-12-23"))
        assertEquals(1, prefs.computeUpdatedStreak("2026-12-20", 4, "2026-12-24", "2026-12-23"))

        // Weak topic chapter matching
        val subjects = StudyRepository.getSubjectsForStandard("ધોરણ ૧૦")
        val sci = subjects.first { PaperGeneratorRepository.getSubjectCategory(it.name, it.id) == "science" }
        val targetCh = sci.chapters.last()
        val matched = prefs.findBestMatchingChapterForText(sci, "${targetCh.title} ${targetCh.topics.first().name}")
        assertEquals(targetCh.id, matched?.id)
    }

    @Test
    fun boardExamCountdownMathWorks() {
        val dec24 = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 24, 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        assertEquals(0, com.example.ui.theme.DisplayPreferences.daysUntilBoardExam("2026-12-24", dec24))
        assertEquals(7, com.example.ui.theme.DisplayPreferences.daysUntilBoardExam("2026-12-31", dec24))
        assertEquals(0, com.example.ui.theme.DisplayPreferences.daysUntilBoardExam("2026-12-01", dec24))
        assertEquals(0, com.example.ui.theme.DisplayPreferences.daysUntilBoardExam("invalid-date", dec24))
        assertEquals("11 Mar 2027", com.example.ui.theme.DisplayPreferences.formatDisplayDateGujarati("2027-03-11"))
    }

    @Test
    fun parentWhatsAppSummaryIncludes3dMasteryAndWeakTopics() {
        val summary = com.example.ai3d.Ai3dProgressSummary(
            streakDays = 6,
            completedEpisodesCount = 8,
            masteredCoursesCount = 2,
            bestMcqPercent = 90,
            totalBookmarks = 3
        )
        val msg = com.example.util.MonthlyReportPdfGenerator.buildParentWhatsAppProgressSummary(
            studentName = "આર્યન",
            standard = "ધોરણ ૧૦",
            quizResults = emptyList(),
            scheduleItems = emptyList(),
            doubtMessages = emptyList(),
            progressSummary = summary,
            weakTopics = listOf("વિદ્યુત", "ત્રિકોણમિતિ")
        )
        assertTrue(msg.contains("આર્યન"))
        assertTrue(msg.contains("6 દિવસ"))
        assertTrue(msg.contains("2 પ્રકરણો"))
        assertTrue(msg.contains("90%"))
        assertTrue(msg.contains("વિદ્યુત"))
    }
}
