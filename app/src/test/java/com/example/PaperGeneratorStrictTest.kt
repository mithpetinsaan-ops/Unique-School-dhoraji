package com.example

import com.example.data.model.DifficultyLevel
import com.example.data.model.PaperGeneratorRepository
import com.example.data.model.QuestionType
import com.example.data.model.StudyRepository
import com.example.ui.util.PaperPrintHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaperGeneratorStrictTest {

    @Test
    fun `exact marks summation holds across all preset and custom marks`() {
        val markTargets = listOf(20, 25, 30, 40, 50, 60, 75, 80, 100)
        for (target in markTargets) {
            val paper = PaperGeneratorRepository.generatePaper(
                schoolName = "શ્રી સરસ્વતી વિદ્યામંદિર",
                cityTown = "રાજકોટ",
                examTitle = "વાર્ષિક પરીક્ષા",
                standard = "ધોરણ ૧૦",
                subjectName = "વિજ્ઞાન",
                chapters = "પ્રકરણ ૧ થી ૧૩ (સંપૂર્ણ અભ્યાસક્રમ)",
                examDate = "16-12-2026",
                timeDuration = "૩ કલાક",
                totalMarks = target,
                difficulty = DifficultyLevel.NORMAL
            )
            val actualSum = paper.sections.sumOf { it.totalSectionMarks }
            assertEquals("Total marks mismatch for target=$target", target, actualSum)
            paper.sections.forEach { sec ->
                assertEquals(
                    "Section ${sec.sectionLetter} marks formula mismatch",
                    sec.questions.size * sec.marksPerQuestion,
                    sec.totalSectionMarks
                )
                sec.questions.forEach { q ->
                    assertEquals(sec.marksPerQuestion, q.marks)
                }
            }
        }
    }

    @Test
    fun `single chapter high marks paper rebalances strictly to exact total without dummy questions`() {
        val std10Science = StudyRepository.getSubjectsForStandard("ધોરણ ૧૦")
            .first { it.name.contains("વિજ્ઞાન") }
        val singleChapter = std10Science.chapters.first()

        val paper = PaperGeneratorRepository.generatePaper(
            schoolName = "નવસર્જન વિદ્યાલય",
            cityTown = "જૂનાગઢ",
            examTitle = "એકમ કસોટી",
            standard = "ધોરણ ૧૦",
            subjectName = std10Science.name,
            chapters = singleChapter.title,
            examDate = "16-12-2026",
            timeDuration = "૧ કલાક",
            totalMarks = 50,
            difficulty = DifficultyLevel.HARD,
            selectedChapterIds = listOf(singleChapter.id)
        )

        assertEquals(50, paper.sections.sumOf { it.totalSectionMarks })
        assertEquals(listOf(singleChapter.id), paper.selectedChapterIds)

        val allQuestions = paper.sections.flatMap { it.questions }
        assertTrue(allQuestions.isNotEmpty())
        allQuestions.forEach { q ->
            assertFalse("Dummy text found: ${q.questionText}", q.questionText.contains("વિધાન A"))
            assertFalse("Dummy text found: ${q.questionText}", q.questionText.contains("અસંગત"))
            assertTrue("Blank answer for ${q.questionText}", q.correctAnswer.isNotBlank())
        }
    }

    @Test
    fun `explicit range selection strictly enforces chosen chapters across subjects`() {
        val paper = PaperGeneratorRepository.generatePaper(
            schoolName = "શારદા વિદ્યાલય",
            cityTown = "અમદાવાદ",
            examTitle = "પ્રથમ સત્રાંત પરીક્ષા",
            standard = "ધોરણ ૫",
            subjectName = "ગણિત ગમ્મત",
            chapters = "પ્રકરણ ૧ થી ૩",
            examDate = "16-12-2026",
            timeDuration = "૧ કલાક ૩૦ મિનિટ",
            totalMarks = 40,
            difficulty = DifficultyLevel.EASY
        )

        assertEquals(40, paper.sections.sumOf { it.totalSectionMarks })
        assertEquals(3, paper.selectedChapterIds.size)

        val allSubjects = StudyRepository.getSubjectsForStandard("ધોરણ ૫")
        val mathChapters = allSubjects.first { it.name.contains("ગણિત") }.chapters
        val forbiddenChapters = mathChapters.drop(3).map { it.title }

        paper.sections.flatMap { it.questions }.forEach { q ->
            forbiddenChapters.forEach { forbidden ->
                assertFalse(
                    "Leaked unselected chapter '$forbidden' into question '${q.questionText}' (ch='${q.chapter}')",
                    q.chapter == forbidden || q.questionText.contains(forbidden)
                )
            }
        }
    }

    @Test
    fun `all mcqs have 4 distinct options containing the verified correct answer`() {
        val samples = listOf(
            "ધોરણ ૧" to "ગણિત ગમ્મત",
            "ધોરણ ૫" to "આસપાસ",
            "ધોરણ ૮" to "સામાજિક વિજ્ઞાન",
            "ધોરણ ૧૦" to "ગણિત",
            "ધોરણ ૧૨" to "ભૌતિક વિજ્ઞાન (Physics)"
        )

        for ((std, subj) in samples) {
            val resolvedSubj = StudyRepository.getSubjectsForStandard(std)
                .firstOrNull { it.name == subj || it.name.contains(subj.substringBefore(" ")) }
                ?: StudyRepository.getSubjectsForStandard(std).first()

            val paper = PaperGeneratorRepository.generatePaper(
                schoolName = "ટેસ્ટ સ્કૂલ",
                cityTown = "સુરત",
                examTitle = "મોડેલ પેપર",
                standard = std,
                subjectName = resolvedSubj.name,
                chapters = "સંપૂર્ણ અભ્યાસક્રમ",
                examDate = "16-12-2026",
                timeDuration = "૨ કલાક",
                totalMarks = 50,
                difficulty = DifficultyLevel.NORMAL
            )

            assertEquals(50, paper.sections.sumOf { it.totalSectionMarks })
            val mcqs = paper.sections.filter { it.questionType == QuestionType.MCQ }.flatMap { it.questions }
            mcqs.forEach { mcq ->
                assertEquals("MCQ options count must be 4 for: ${mcq.questionText}", 4, mcq.options.size)
                assertEquals(
                    "MCQ options must be distinct for: ${mcq.questionText}",
                    4,
                    mcq.options.map { it.trim().lowercase() }.distinct().size
                )
                assertTrue(
                    "Correct answer '${mcq.correctAnswer}' missing in options ${mcq.options}",
                    mcq.options.any { it.trim() == mcq.correctAnswer.trim() }
                )
            }
        }
    }

    @Test
    fun `section toggles and custom instructions are strictly respected`() {
        val customInstr = listOf("માત્ર કાળી અથવા વાદળી પેન વાપરવી.", "કેલ્ક્યુલેટરની મંજૂરી નથી.")
        val paper = PaperGeneratorRepository.generatePaper(
            schoolName = "જ્ઞાનદીપ સ્કૂલ",
            cityTown = "ભાવનગર",
            examTitle = "MCQ + ટૂંકા પ્રશ્નો ટેસ્ટ",
            standard = "ધોરણ ૯",
            subjectName = "ગણિત",
            chapters = "સંપૂર્ણ અભ્યાસક્રમ",
            examDate = "16-12-2026",
            timeDuration = "૧ કલાક",
            totalMarks = 30,
            difficulty = DifficultyLevel.NORMAL,
            includeMcq = true,
            includeFillBlank = false,
            includeShortAnswer = true,
            includeLongAnswer = false,
            customInstructions = customInstr
        )

        assertEquals(30, paper.sections.sumOf { it.totalSectionMarks })
        assertTrue(paper.sections.none { it.questionType == QuestionType.FILL_BLANK })
        assertTrue(paper.sections.none { it.questionType == QuestionType.LONG_CALCULATION })
        assertEquals(customInstr, paper.instructions)
    }

    @Test
    fun `html print helper escapes special math and science operators safely`() {
        val escaped = PaperPrintHelper.escapeHtml("x < 5 & pH > 7 \"test\"")
        assertEquals("x &lt; 5 &amp; pH &gt; 7 &quot;test&quot;", escaped)
    }
}
