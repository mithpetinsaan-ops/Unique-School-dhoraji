package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Sarthi: Std 10", appName)
  }

  @Test
  fun `test paper generator produces sections and questions`() {
    val paper = com.example.data.model.PaperGeneratorRepository.generatePaper(
        schoolName = "યુનિક પ્રાઈમરી સ્કૂલ",
        cityTown = "ધોરાજી",
        examTitle = "વાર્ષિક પરીક્ષા ૨૦૨૬",
        standard = "ધોરણ ૫",
        subjectName = "ગણિત-ગમ્મત",
        chapters = "પ્રકરણ ૧ થી ૪",
        examDate = "20-08-2026",
        timeDuration = "૨ કલાક",
        totalMarks = 50,
        difficulty = com.example.data.model.DifficultyLevel.HARD
    )
    assertEquals("યુનિક પ્રાઈમરી સ્કૂલ", paper.schoolName)
    assertEquals(50, paper.totalMarks)
    assertEquals(4, paper.sections.size)
    assertEquals(com.example.data.model.DifficultyLevel.HARD, paper.difficulty)
  }
}
