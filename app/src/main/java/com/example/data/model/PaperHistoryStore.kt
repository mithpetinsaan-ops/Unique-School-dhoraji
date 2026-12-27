package com.example.data.model

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class SavedPaperEntry(
    val paper: GeneratedExamPaper,
    val savedAtMillis: Long = System.currentTimeMillis()
)

/**
 * Lightweight persistent store for generated exam papers (keeps last 15 papers).
 * Supports full offline reopen and deletion from PaperGeneratorScreen.
 */
object PaperHistoryStore {
    private const val PREFS_NAME = "sarthi_paper_history_prefs"
    private const val KEY_PAPERS = "saved_papers_json"
    private const val MAX_HISTORY = 15

    fun loadHistory(context: Context): List<SavedPaperEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PAPERS, null) ?: return emptyList()
        return deserializeHistoryJson(raw)
    }

    fun savePaper(context: Context, paper: GeneratedExamPaper, nowMillis: Long = System.currentTimeMillis()): List<SavedPaperEntry> {
        val current = loadHistory(context).filterNot { it.paper.id == paper.id }
        val updated = (listOf(SavedPaperEntry(paper, nowMillis)) + current).take(MAX_HISTORY)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PAPERS, serializeHistoryJson(updated))
            .apply()
        return updated
    }

    fun deletePaper(context: Context, paperId: String): List<SavedPaperEntry> {
        val updated = loadHistory(context).filterNot { it.paper.id == paperId }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PAPERS, serializeHistoryJson(updated))
            .apply()
        return updated
    }

    fun serializeHistoryJson(entries: List<SavedPaperEntry>): String {
        val arr = JSONArray()
        entries.forEach { entry ->
            val p = entry.paper
            val obj = JSONObject().apply {
                put("savedAtMillis", entry.savedAtMillis)
                put("id", p.id)
                put("schoolName", p.schoolName)
                put("cityTown", p.cityTown)
                put("examTitle", p.examTitle)
                put("standard", p.standard)
                put("subject", p.subject)
                put("chapters", p.chapters)
                put("examDate", p.examDate)
                put("timeDuration", p.timeDuration)
                put("totalMarks", p.totalMarks)
                put("difficulty", p.difficulty.name)
                put("instructions", JSONArray(p.instructions))
                put("selectedChapterIds", JSONArray(p.selectedChapterIds))
                val sectionsArr = JSONArray()
                p.sections.forEach { sec ->
                    val sObj = JSONObject().apply {
                        put("sectionNumber", sec.sectionNumber)
                        put("sectionLetter", sec.sectionLetter)
                        put("title", sec.title)
                        put("questionType", sec.questionType.name)
                        put("marksPerQuestion", sec.marksPerQuestion)
                        put("totalSectionMarks", sec.totalSectionMarks)
                        val qArr = JSONArray()
                        sec.questions.forEach { q ->
                            qArr.put(
                                JSONObject().apply {
                                    put("id", q.id)
                                    put("standard", q.standard)
                                    put("subjectCategory", q.subjectCategory)
                                    put("subjectName", q.subjectName)
                                    put("chapter", q.chapter)
                                    put("type", q.type.name)
                                    put("questionText", q.questionText)
                                    put("options", JSONArray(q.options))
                                    put("correctAnswer", q.correctAnswer)
                                    put("marks", q.marks)
                                    put("difficulty", q.difficulty.name)
                                    if (q.extraData != null) put("extraData", q.extraData)
                                }
                            )
                        }
                        put("questions", qArr)
                    }
                    sectionsArr.put(sObj)
                }
                put("sections", sectionsArr)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun deserializeHistoryJson(raw: String): List<SavedPaperEntry> {
        return try {
            val arr = JSONArray(raw)
            val result = mutableListOf<SavedPaperEntry>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val diff = DifficultyLevel.entries.find { it.name == o.optString("difficulty") } ?: DifficultyLevel.NORMAL
                val instrArr = o.optJSONArray("instructions")
                val instrList = mutableListOf<String>()
                if (instrArr != null) {
                    for (j in 0 until instrArr.length()) instrList.add(instrArr.optString(j))
                }
                val chIdsArr = o.optJSONArray("selectedChapterIds")
                val chIds = mutableListOf<String>()
                if (chIdsArr != null) {
                    for (j in 0 until chIdsArr.length()) chIds.add(chIdsArr.optString(j))
                }
                val secArr = o.optJSONArray("sections") ?: JSONArray()
                val sections = mutableListOf<ExamSection>()
                for (s in 0 until secArr.length()) {
                    val so = secArr.optJSONObject(s) ?: continue
                    val qType = QuestionType.entries.find { it.name == so.optString("questionType") } ?: QuestionType.MCQ
                    val qArr = so.optJSONArray("questions") ?: JSONArray()
                    val questions = mutableListOf<PaperQuestion>()
                    for (qi in 0 until qArr.length()) {
                        val qo = qArr.optJSONObject(qi) ?: continue
                        val optsArr = qo.optJSONArray("options")
                        val opts = mutableListOf<String>()
                        if (optsArr != null) {
                            for (oi in 0 until optsArr.length()) opts.add(optsArr.optString(oi))
                        }
                        questions.add(
                            PaperQuestion(
                                id = qo.optString("id", UUID.randomUUID().toString()),
                                standard = qo.optString("standard", ""),
                                subjectCategory = qo.optString("subjectCategory", ""),
                                subjectName = qo.optString("subjectName", ""),
                                chapter = qo.optString("chapter", ""),
                                type = QuestionType.entries.find { it.name == qo.optString("type") } ?: qType,
                                questionText = qo.optString("questionText", ""),
                                options = opts,
                                correctAnswer = qo.optString("correctAnswer", ""),
                                marks = qo.optInt("marks", 1),
                                difficulty = DifficultyLevel.entries.find { it.name == qo.optString("difficulty") } ?: diff,
                                extraData = if (qo.has("extraData")) qo.optString("extraData") else null
                            )
                        )
                    }
                    sections.add(
                        ExamSection(
                            sectionNumber = so.optInt("sectionNumber", s + 1),
                            sectionLetter = so.optString("sectionLetter", ""),
                            title = so.optString("title", ""),
                            questionType = qType,
                            marksPerQuestion = so.optInt("marksPerQuestion", 1),
                            totalSectionMarks = so.optInt("totalSectionMarks", 0),
                            questions = questions
                        )
                    )
                }
                result.add(
                    SavedPaperEntry(
                        paper = GeneratedExamPaper(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            schoolName = o.optString("schoolName", ""),
                            cityTown = o.optString("cityTown", ""),
                            examTitle = o.optString("examTitle", ""),
                            standard = o.optString("standard", ""),
                            subject = o.optString("subject", ""),
                            chapters = o.optString("chapters", ""),
                            examDate = o.optString("examDate", ""),
                            timeDuration = o.optString("timeDuration", ""),
                            totalMarks = o.optInt("totalMarks", 50),
                            difficulty = diff,
                            sections = sections,
                            instructions = instrList.ifEmpty { listOf("તમામ પ્રશ્નો ફરજિયાત છે.") },
                            selectedChapterIds = chIds
                        ),
                        savedAtMillis = o.optLong("savedAtMillis", 0L)
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }
}
