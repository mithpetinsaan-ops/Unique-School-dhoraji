package com.example

import com.example.data.model.StudyRepository
import com.example.data.model.TextbookQuestionBank
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeTestModuleUnitTest {

    @Test
    fun std10CoreSubjectsHaveAtLeast10GujaratiMcqsWithValidAnswers() {
        val coreCategories = listOf("math", "science", "social_science")
        coreCategories.forEach { category ->
            val questions = TextbookQuestionBank.getPracticeQuizQuestions("10", category)
            assertTrue(
                "Expected at least 10 MCQs for Std 10 $category, got ${questions.size}",
                questions.size >= 10
            )
            questions.forEach { q ->
                assertTrue("Question text should not be blank", q.text.isNotBlank())
                assertTrue("Options should have >= 4 choices", q.options.size >= 4)
                assertTrue(
                    "correctAnswerIndex must be valid for '${q.text}'",
                    q.correctAnswerIndex in q.options.indices
                )
                assertTrue("Explanation should not be blank", q.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun std10SubjectsIncludeMathScienceAndSocialScience() {
        val std10Subjects = StudyRepository.getSubjectsForStandard("ધોરણ ૧૦")
        val ids = std10Subjects.map { it.id }.toSet()
        assertTrue(ids.contains("math"))
        assertTrue(ids.contains("science"))
        assertTrue(ids.contains("social_science"))
    }
}
