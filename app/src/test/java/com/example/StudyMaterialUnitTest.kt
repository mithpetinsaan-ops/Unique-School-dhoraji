package com.example

import com.example.data.model.GujaratiStudyMaterialRepository
import com.example.data.model.MaterialCategory
import com.example.util.StudyMaterialPdfGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyMaterialUnitTest {

    @Test
    fun std10CoreSubjectsHaveChapterNotesTextbookPdfsAndFormulaSheets() {
        val coreSubjectIds = listOf("math", "science", "social_science")
        coreSubjectIds.forEach { subjectId ->
            val formulas = GujaratiStudyMaterialRepository.getMaterialsForStandard(
                standard = "ધોરણ ૧૦",
                subjectId = subjectId,
                category = MaterialCategory.FORMULAS_RULES,
                query = ""
            )
            assertTrue(
                "Expected formula/reference sheets for Std 10 $subjectId",
                formulas.isNotEmpty()
            )
            assertTrue(
                "Expected non-empty formula formulas/content for Std 10 $subjectId",
                formulas.all { it.content.isNotBlank() && it.keyFormulas.isNotEmpty() }
            )

            val textbookPdfs = GujaratiStudyMaterialRepository.getMaterialsForStandard(
                standard = "ધોરણ ૧૦",
                subjectId = subjectId,
                category = MaterialCategory.TEXTBOOK_PDF,
                query = ""
            )
            assertTrue(
                "Expected downloadable textbook PDFs for Std 10 $subjectId, got ${textbookPdfs.size}",
                textbookPdfs.size >= 5
            )

            val allMaterials = GujaratiStudyMaterialRepository.getMaterialsForStandard(
                standard = "ધોરણ ૧૦",
                subjectId = subjectId,
                category = MaterialCategory.ALL,
                query = ""
            )
            assertTrue(
                "Expected rich set of chapter notes & study materials for Std 10 $subjectId",
                allMaterials.size >= 10
            )
        }
    }

    @Test
    fun searchMaterialsFiltersCorrectlyAcrossStd10Subjects() {
        val pythagorasOrTrig = GujaratiStudyMaterialRepository.getMaterialsForStandard(
            standard = "ધોરણ ૧૦",
            subjectId = "math",
            category = MaterialCategory.ALL,
            query = "ત્રિકોણમિતિ"
        )
        assertTrue(pythagorasOrTrig.isNotEmpty())

        val ohmsLaw = GujaratiStudyMaterialRepository.getMaterialsForStandard(
            standard = "ધોરણ ૧૦",
            subjectId = "science",
            category = MaterialCategory.FORMULAS_RULES,
            query = "ઓહ્મ"
        )
        assertTrue(ohmsLaw.isNotEmpty())
    }

    @Test
    fun pdfFileNameSanitizerHandlesGujaratiAndSpecialCharsCleanly() {
        val safe = StudyMaterialPdfGenerator.sanitizeFileName("પ્રકરણ ૧: વાસ્તવિક સંખ્યાઓ / PDF?")
        assertFalse(safe.contains("/"))
        assertFalse(safe.contains(":"))
        assertFalse(safe.contains("?"))
        assertTrue(safe.isNotBlank())
        assertEquals("Sarthi_Study_Material", StudyMaterialPdfGenerator.sanitizeFileName("   ///   "))
    }
}
