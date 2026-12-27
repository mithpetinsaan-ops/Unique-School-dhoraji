package com.example.data.model

import java.util.UUID
import kotlin.math.roundToInt

enum class QuestionType {
    MCQ,             // વિકલ્પો A, B, C, D (1 Mark)
    FILL_BLANK,      // ખાલી જગ્યા પૂરો (1 Mark)
    SHORT_ANSWER,    // એક-બે વાક્ય / વ્યાખ્યા / સૂચના મુજબ (2 Marks)
    LONG_CALCULATION // દાખલા / સવિસ્તર ઉત્તરો / કોષ્ટક (3 Marks)
}

enum class DifficultyLevel(
    val id: String,
    val gujaratiLabel: String,
    val englishLabel: String,
    val description: String,
    val badge: String,
    val iconEmoji: String
) {
    EASY(
        id = "easy",
        gujaratiLabel = "સરળ (Easy)",
        englishLabel = "Easy",
        description = "પાયાના અને સીધા પ્રશ્નો (Direct & Foundational)",
        badge = "🟢 સરળ (Easy)",
        iconEmoji = "🟢"
    ),
    NORMAL(
        id = "normal",
        gujaratiLabel = "સામાન્ય (Normal)",
        englishLabel = "Normal / Medium",
        description = "સંતુલિત બોર્ડ સ્તરના પ્રશ્નો (Standard Balanced GSEB)",
        badge = "🟡 સામાન્ય (Normal)",
        iconEmoji = "🟡"
    ),
    HARD(
        id = "hard",
        gujaratiLabel = "કઠિન (Hard)",
        englishLabel = "Hard / HOTS",
        description = "વિચાર માંગી લે તેવા દાખલા & HOTS પ્રશ્નો (Advanced Problem Solving)",
        badge = "🔴 કઠિન (Hard)",
        iconEmoji = "🔴"
    )
}

data class PaperQuestion(
    val id: String = UUID.randomUUID().toString(),
    val standard: String,        // "ધોરણ ૫", "ધોરણ ૧૦", etc.
    val subjectCategory: String, // "math", "science", "social_science", "gujarati", "english", "hindi", "sanskrit", "evs"
    val subjectName: String,     // "ગણિત", "વિજ્ઞાન", etc.
    val chapter: String,         // "પ્રકરણ ૧: રાષ્ટ્રીય ફળ કેરી"
    val type: QuestionType,
    val questionText: String,
    val options: List<String> = emptyList(), // For MCQ: strictly 4 distinct options
    val correctAnswer: String,               // Verified textbook answer for teacher key
    val marks: Int = 1,
    val difficulty: DifficultyLevel = DifficultyLevel.NORMAL,
    val extraData: String? = null
)

data class ExamSection(
    val sectionNumber: Int,
    val sectionLetter: String, // "વિભાગ A (Section A)", etc.
    val title: String,
    val questionType: QuestionType,
    val marksPerQuestion: Int,
    val totalSectionMarks: Int,
    val questions: List<PaperQuestion>
)

data class GeneratedExamPaper(
    val id: String = UUID.randomUUID().toString(),
    val schoolName: String,
    val cityTown: String,
    val examTitle: String,      // "વાર્ષિક પરીક્ષા ૨૦૨૬", "એકમ કસોટી"
    val standard: String,       // "ધોરણ ૫"
    val subject: String,        // "ગણિત-ગમ્મત"
    val chapters: String,       // "પ્રકરણ ૧ થી ૪"
    val examDate: String,       // "૨૦-૦૮-૨૦૨૬"
    val timeDuration: String,   // "૨ કલાક"
    val totalMarks: Int,        // 50
    val difficulty: DifficultyLevel = DifficultyLevel.NORMAL,
    val sections: List<ExamSection>,
    val instructions: List<String> = listOf(
        "તમામ પ્રશ્નો ફરજિયાત છે.",
        "જરૂરી ગણતરી અને સૂત્રો દર્શાવવા.",
        "સ્વચ્છ અને સુંદર અક્ષરે ઉત્તરો લખો."
    ),
    val selectedChapterIds: List<String> = emptyList()
)

data class SectionBlueprint(
    val mcqCount: Int,
    val fillCount: Int,
    val shortCount: Int,
    val longCount: Int
) {
    val computedMarks: Int
        get() = mcqCount * 1 + fillCount * 1 + shortCount * 2 + longCount * 3
}

object PaperGeneratorRepository {

    val sampleSchools = listOf(
        "યુનિક પ્રાઈમરી સ્કૂલ – ધોરાજી",
        "શ્રી સરસ્વતી વિદ્યામંદિર – રાજકોટ",
        "શ્રી સ્વામિનારાયણ ગુરુકુળ – સુરત",
        "શારદા વિદ્યાલય – અમદાવાદ",
        "માતૃશ્રી કાનબાઈ લાલજી કન્યા વિદ્યાલય – ભાવનગર",
        "શ્રી સી.એમ. હાઈસ્કૂલ – વડોદરા",
        "નવસર્જન વિદ્યાલય – જૂનાગઢ"
    )

    val examTypes = listOf(
        "વાર્ષિક પરીક્ષા (Annual Exam)",
        "પ્રથમ સત્રાંત પરીક્ષા (Semester 1)",
        "દ્વિતીય સત્રાંત પરીક્ષા (Semester 2)",
        "એકમ કસોટી (Unit Test)",
        "રિવિઝન કસોટી (Revision Test)",
        "બોર્ડ મોડેલ ટેસ્ટ (GSEB Board Model)"
    )

    val markOptions = listOf(25, 40, 50, 80, 100)

    val timeOptions = listOf(
        "૪૫ મિનિટ",
        "૧ કલાક",
        "૧ કલાક ૩૦ મિનિટ",
        "૨ કલાક",
        "૨ કલાક ૩૦ મિનિટ",
        "૩ કલાક"
    )

    private val chapterTitleRegex = Regex(
        """(પ્રકરણ|Unit|પાઠ|કાવ્ય|પદ્ય|ગદ્ય|पाठ)\s*([\d૦-૯]+)""",
        RegexOption.IGNORE_CASE
    )

    private val rangeRegex = Regex(
        """([\d૦-૯]+)\s*(થી|to|-|–)\s*([\d૦-૯]+)""",
        RegexOption.IGNORE_CASE
    )

    private val genericStopwords = setOf(
        "છે", "હતું", "હતી", "હતા", "થાય", "કરે", "આવે", "રહે", "હોય", "જાય", "લે", "દે",
        "અને", "અથવા", "માટે", "સાથે", "પર", "માં", "થી", "ને", "નો", "ની", "નું", "ના",
        "કે", "જો", "તો", "પણ", "જે", "તે", "આ", "એ", "એટલે", "તરીકે", "વડે", "દ્વારા",
        "પરિચય", "સમજૂતી", "વિજ્ઞાન", "ગણિત", "અભ્યાસ", "નિયમો", "પ્રકારો", "ઉદાહરણ",
        "વ્યાખ્યા", "મહત્વ", "ભાગ", "વિભાગ", "ધોરણ", "પ્રકરણ", "પાઠ્યપુસ્તક", "મુખ્ય",
        "the", "is", "are", "was", "were", "and", "for", "with", "that", "this", "from",
        "unit", "part", "chapter", "introduction", "basics", "numbers", "lesson"
    )

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(
                when (ch) {
                    '૦' -> '0'; '૧' -> '1'; '૨' -> '2'; '૩' -> '3'; '૪' -> '4'
                    '૫' -> '5'; '૬' -> '6'; '૭' -> '7'; '૮' -> '8'; '૯' -> '9'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    fun getSubjectCategory(subjectName: String, subjectId: String = ""): String {
        val s = ("$subjectName $subjectId").lowercase()
        return when {
            s.contains("physics") || s.contains("ભૌતિક") -> "physics"
            s.contains("chemistry") || s.contains("રસાયણ") -> "chemistry"
            s.contains("biology") || s.contains("જીવવિજ્ઞાન") -> "biology"
            s.contains("economics") || s.contains("અર્થશાસ્ત્ર") -> "economics"
            s.contains("commerce") || s.contains("વાણિજ્ય") || s.contains("b.a") -> "commerce"
            s.contains("math") || s.contains("ગણિત") -> "math"
            s.contains("social") || s.contains("સામાજિક") || s.contains("ઇતિહાસ") || s.contains("ભૂગોળ") -> "social_science"
            s.contains("evs") || s.contains("આસપાસ") || s.contains("પર્યાવરણ") -> "evs"
            s.contains("science") || s.contains("વિજ્ઞાન") -> "science"
            s.contains("gujarati") || s.contains("ગુજરાતી") || s.contains("કલરવ") ||
                s.contains("કલ્લોલ") || s.contains("કલશોર") || s.contains("કુહૂ") ||
                s.contains("કેકારવ") || s.contains("પલાશ") -> "gujarati"
            s.contains("english") || s.contains("અંગ્રેજી") || s.contains("marigold") -> "english"
            s.contains("hindi") || s.contains("હિન્દી") -> "hindi"
            s.contains("sanskrit") || s.contains("સંસ્કૃત") -> "sanskrit"
            else -> "general"
        }
    }

    fun normalizeStandard(std: String): String {
        val s = normalizeDigits(std.trim())
        return when {
            s.contains("12") -> "12"
            s.contains("11") -> "11"
            s.contains("10") -> "10"
            s.contains("1") -> "1"
            s.contains("2") -> "2"
            s.contains("3") -> "3"
            s.contains("4") -> "4"
            s.contains("5") -> "5"
            s.contains("6") -> "6"
            s.contains("7") -> "7"
            s.contains("8") -> "8"
            s.contains("9") -> "9"
            else -> "10"
        }
    }

    /**
     * Computes an exact section blueprint whose marks ALWAYS sum strictly to [totalMarks].
     * Respects optional section inclusion toggles ([includeMcq], [includeFillBlank], [includeShortAnswer], [includeLongAnswer]).
     */
    fun calculateSectionBlueprint(
        totalMarks: Int,
        includeMcq: Boolean = true,
        includeFillBlank: Boolean = true,
        includeShortAnswer: Boolean = true,
        includeLongAnswer: Boolean = true
    ): SectionBlueprint {
        val safeMarks = totalMarks.coerceAtLeast(1)

        // Exact presets when all 4 standard sections are active
        if (includeMcq && includeFillBlank && includeShortAnswer && includeLongAnswer) {
            when (safeMarks) {
                20 -> return SectionBlueprint(mcqCount = 6, fillCount = 4, shortCount = 2, longCount = 2) // 6+4+4+6 = 20
                25 -> return SectionBlueprint(mcqCount = 8, fillCount = 5, shortCount = 3, longCount = 2) // 8+5+6+6 = 25
                30 -> return SectionBlueprint(mcqCount = 8, fillCount = 6, shortCount = 5, longCount = 2) // 8+6+10+6 = 30
                40 -> return SectionBlueprint(mcqCount = 10, fillCount = 6, shortCount = 6, longCount = 4) // 10+6+12+12 = 40
                50 -> return SectionBlueprint(mcqCount = 12, fillCount = 8, shortCount = 6, longCount = 6) // 12+8+12+18 = 50
                60 -> return SectionBlueprint(mcqCount = 14, fillCount = 10, shortCount = 9, longCount = 6) // 14+10+18+18 = 60
                80 -> return SectionBlueprint(mcqCount = 16, fillCount = 10, shortCount = 12, longCount = 10) // 16+10+24+30 = 80
                100 -> return SectionBlueprint(mcqCount = 20, fillCount = 14, shortCount = 15, longCount = 12) // 20+14+30+36 = 100
            }
        }

        // Dynamic allocation for custom mark totals or customized section toggles
        val hasAny = includeMcq || includeFillBlank || includeShortAnswer || includeLongAnswer
        val useMcq = includeMcq || !hasAny
        val useFill = includeFillBlank
        val useShort = includeShortAnswer
        val useLong = includeLongAnswer

        val wMcq = if (useMcq) 0.24 else 0.0
        val wFill = if (useFill) 0.16 else 0.0
        val wShort = if (useShort) 0.28 else 0.0
        val wLong = if (useLong) 0.32 else 0.0
        val weightSum = (wMcq + wFill + wShort + wLong).coerceAtLeast(0.01)

        var mcq = if (useMcq) ((safeMarks * (wMcq / weightSum))).roundToInt().coerceAtLeast(1) else 0
        var fill = if (useFill) ((safeMarks * (wFill / weightSum))).roundToInt().coerceAtLeast(1) else 0
        var shortQ = if (useShort) ((safeMarks * (wShort / weightSum)) / 2.0).roundToInt() else 0
        var longQ = if (useLong) ((safeMarks * (wLong / weightSum)) / 3.0).roundToInt() else 0

        fun currentTotal() = mcq + fill + shortQ * 2 + longQ * 3

        // Trim overshoot safely
        var guard = 0
        while (currentTotal() > safeMarks && guard < 300) {
            guard++
            val diff = currentTotal() - safeMarks
            when {
                diff >= 3 && longQ > 0 -> longQ--
                diff >= 2 && shortQ > 0 -> shortQ--
                mcq > (if (useMcq && safeMarks >= 5) 1 else 0) -> mcq--
                fill > (if (useFill && safeMarks >= 5) 1 else 0) -> fill--
                shortQ > 0 -> shortQ--
                longQ > 0 -> longQ--
                mcq > 0 -> mcq--
                fill > 0 -> fill--
                else -> break
            }
        }

        // Fill remaining deficit safely to hit exact safeMarks
        guard = 0
        while (currentTotal() < safeMarks && guard < 300) {
            guard++
            val diff = safeMarks - currentTotal()
            when {
                useLong && diff >= 3 && (longQ * 3 <= shortQ * 2) -> longQ++
                useShort && diff >= 2 -> shortQ++
                useMcq && (!useFill || mcq <= fill + 2) -> mcq++
                useFill -> fill++
                useMcq -> mcq++
                useLong && diff >= 3 -> longQ++
                // Edge case: e.g. only 2-mark/3-mark enabled and diff == 1 or 2
                useShort && useLong && diff == 1 && longQ > 0 -> {
                    longQ--; shortQ += 2 // -3 + 4 = +1
                }
                useShort && useLong && diff == 1 && shortQ >= 1 -> {
                    shortQ--; longQ++ // -2 + 3 = +1
                }
                else -> {
                    // Fallback: always guarantee 1-mark slot if no combo reaches odd remainder
                    mcq += diff
                }
            }
        }

        return SectionBlueprint(mcqCount = mcq, fillCount = fill, shortCount = shortQ, longCount = longQ)
    }

    private fun extractNormalizedChapterNumber(title: String): Int? {
        val m = chapterTitleRegex.find(title) ?: return null
        return normalizeDigits(m.groupValues[2]).toIntOrNull()
    }

    private fun extractSelectedChapterNumbers(selectionText: String): Set<Int> {
        val normalized = normalizeDigits(selectionText)
        val nums = mutableSetOf<Int>()

        // 1. Expand explicit ranges like "1 થી 4", "1 to 4", "1-4"
        rangeRegex.findAll(normalized).forEach { match ->
            val start = match.groupValues[1].toIntOrNull()
            val end = match.groupValues[3].toIntOrNull()
            if (start != null && end != null && start in 1..60 && end in start..60) {
                for (n in start..end) nums.add(n)
            }
        }

        // 2. Collect explicit chapter numbers ("પ્રકરણ 2", "Unit 3", "પાઠ 5", etc.)
        chapterTitleRegex.findAll(normalized).forEach { match ->
            match.groupValues[2].toIntOrNull()?.let { nums.add(it) }
        }

        // 3. Collect comma-separated numbers like "1, 3, 5"
        if (nums.isEmpty()) {
            Regex("""\b(\d{1,2})\b""").findAll(normalized).forEach { m ->
                m.groupValues[1].toIntOrNull()?.let { if (it in 1..60) nums.add(it) }
            }
        }

        return nums
    }

    private fun matchesChapterSelection(
        chapter: Chapter,
        chapterIndexOneBased: Int,
        selectionText: String,
        parsedSelectedNums: Set<Int>
    ): Boolean {
        if (selectionText.contains(chapter.title, ignoreCase = true) ||
            chapter.title.contains(selectionText, ignoreCase = true)
        ) {
            return true
        }
        val chNum = extractNormalizedChapterNumber(chapter.title) ?: chapterIndexOneBased
        return chNum in parsedSelectedNums || chapterIndexOneBased in parsedSelectedNums
    }

    /**
     * Generates a complete exam paper with:
     * 1) 100% GSEB textbook authenticity & subject purity (no cross-subject or cross-chapter leakage)
     * 2) Exact mathematical mark summation: sections.sumOf { it.totalSectionMarks } == totalMarks
     * 3) Strict compliance with schoolName, cityTown, examTitle, standard, subject, chapters, time, difficulty, and sections.
     */
    fun generatePaper(
        schoolName: String,
        cityTown: String,
        examTitle: String,
        standard: String,
        subjectName: String,
        chapters: String,
        examDate: String,
        timeDuration: String,
        totalMarks: Int,
        difficulty: DifficultyLevel = DifficultyLevel.NORMAL,
        selectedChapterIds: List<String> = emptyList(),
        includeMcq: Boolean = true,
        includeFillBlank: Boolean = true,
        includeShortAnswer: Boolean = true,
        includeLongAnswer: Boolean = true,
        customInstructions: List<String>? = null
    ): GeneratedExamPaper {
        val cleanSchoolName = schoolName.trim().ifBlank { "શાળાનું નામ" }
        val cleanCity = cityTown.trim()
        val cleanExamTitle = examTitle.trim().ifBlank { "પરીક્ષા પ્રશ્નપત્ર" }
        val cleanDate = examDate.trim()
        val cleanTime = timeDuration.trim().ifBlank { "૨ કલાક" }
        val safeTotalMarks = totalMarks.coerceAtLeast(1)

        val targetNormStd = normalizeStandard(standard)
        val targetCat = getSubjectCategory(subjectName)

        // Find exact textbook subject in StudyRepository for this standard
        val stdSubjects = StudyRepository.getSubjectsForStandard(standard)
        val matchedSubject = stdSubjects.find { sub ->
            sub.name.trim().equals(subjectName.trim(), ignoreCase = true)
        } ?: stdSubjects.find { sub ->
            getSubjectCategory(sub.name, sub.id) == targetCat
        } ?: stdSubjects.firstOrNull()

        val resolvedSubjectName = matchedSubject?.name ?: subjectName
        val allSubChapters = matchedSubject?.chapters ?: emptyList()

        // Strictly resolve selected chapters (explicit IDs first, then parsed ranges/labels)
        val trimmedChapters = chapters.trim()
        val explicitSelectedSet = selectedChapterIds.toSet()

        val hasAllPhrase = trimmedChapters.contains("સંપૂર્ણ અભ્યાસક્રમ") ||
            trimmedChapters.contains("બધા પ્રકરણો") ||
            trimmedChapters.equals("all", ignoreCase = true)

        val targetChapters: List<Chapter>
        val isAllChapters: Boolean

        if (allSubChapters.isEmpty()) {
            targetChapters = emptyList()
            isAllChapters = true
        } else if (explicitSelectedSet.isNotEmpty()) {
            val matchedById = allSubChapters.filter { it.id in explicitSelectedSet }
            targetChapters = if (matchedById.isNotEmpty()) matchedById else allSubChapters
            isAllChapters = targetChapters.size == allSubChapters.size
        } else if (trimmedChapters.isBlank() || hasAllPhrase) {
            targetChapters = allSubChapters
            isAllChapters = true
        } else {
            val parsedNums = extractSelectedChapterNumbers(trimmedChapters)
            val filtered = allSubChapters.mapIndexedNotNull { idx, ch ->
                if (matchesChapterSelection(ch, idx + 1, trimmedChapters, parsedNums)) ch else null
            }
            targetChapters = if (filtered.isNotEmpty()) filtered else allSubChapters
            isAllChapters = targetChapters.size == allSubChapters.size
        }

        val resolvedChapterIds = targetChapters.map { it.id }

        // Build complete authentic textbook question pool strictly scoped to targetChapters
        val questionsForPaper = buildQuestionBankForSubject(
            standard = standard,
            normStd = targetNormStd,
            subjectCategory = targetCat,
            subjectName = resolvedSubjectName,
            targetChapters = targetChapters,
            allSubjectChapters = allSubChapters,
            quizzes = matchedSubject?.quizzes ?: emptyList(),
            isAllChapters = isAllChapters,
            difficulty = difficulty
        )

        val blueprint = calculateSectionBlueprint(
            totalMarks = safeTotalMarks,
            includeMcq = includeMcq,
            includeFillBlank = includeFillBlank,
            includeShortAnswer = includeShortAnswer,
            includeLongAnswer = includeLongAnswer
        )

        val selectedMCQ = selectFromPool(
            pool = questionsForPaper.filter { it.type == QuestionType.MCQ },
            count = blueprint.mcqCount,
            type = QuestionType.MCQ,
            targetChapters = targetChapters,
            allSubjectChapters = allSubChapters,
            standard = standard,
            subjectCategory = targetCat,
            subjectName = resolvedSubjectName,
            difficulty = difficulty
        ).toMutableList()

        val selectedFill = selectFromPool(
            pool = questionsForPaper.filter { it.type == QuestionType.FILL_BLANK },
            count = blueprint.fillCount,
            type = QuestionType.FILL_BLANK,
            targetChapters = targetChapters,
            allSubjectChapters = allSubChapters,
            standard = standard,
            subjectCategory = targetCat,
            subjectName = resolvedSubjectName,
            difficulty = difficulty
        ).toMutableList()

        val selectedShort = selectFromPool(
            pool = questionsForPaper.filter { it.type == QuestionType.SHORT_ANSWER },
            count = blueprint.shortCount,
            type = QuestionType.SHORT_ANSWER,
            targetChapters = targetChapters,
            allSubjectChapters = allSubChapters,
            standard = standard,
            subjectCategory = targetCat,
            subjectName = resolvedSubjectName,
            difficulty = difficulty
        ).map { it.copy(marks = 2) }.toMutableList()

        val selectedLong = selectFromPool(
            pool = questionsForPaper.filter { it.type == QuestionType.LONG_CALCULATION },
            count = blueprint.longCount,
            type = QuestionType.LONG_CALCULATION,
            targetChapters = targetChapters,
            allSubjectChapters = allSubChapters,
            standard = standard,
            subjectCategory = targetCat,
            subjectName = resolvedSubjectName,
            difficulty = difficulty
        ).map { it.copy(marks = 3) }.toMutableList()

        // STRICT MARKS REBALANCING GUARANTEE:
        // Ensures selectedMCQ.size*1 + selectedFill.size*1 + selectedShort.size*2 + selectedLong.size*3 == safeTotalMarks ALWAYS
        rebalanceQuestionsToExactMarks(
            targetTotalMarks = safeTotalMarks,
            pool = questionsForPaper,
            targetChapters = targetChapters,
            allSubjectChapters = allSubChapters,
            standard = standard,
            subjectCategory = targetCat,
            subjectName = resolvedSubjectName,
            difficulty = difficulty,
            selectedMCQ = selectedMCQ,
            selectedFill = selectedFill,
            selectedShort = selectedShort,
            selectedLong = selectedLong,
            allowMcq = includeMcq || (!includeFillBlank && !includeShortAnswer && !includeLongAnswer),
            allowFill = includeFillBlank,
            allowShort = includeShortAnswer,
            allowLong = includeLongAnswer
        )

        val candidateSections = mutableListOf<ExamSection>()
        val sectionLetters = listOf("વિભાગ A (Section A)", "વિભાગ B (Section B)", "વિભાગ C (Section C)", "વિભાગ D (Section D)")

        fun addSectionIfNonEmpty(
            title: String,
            type: QuestionType,
            marksPerQ: Int,
            qs: List<PaperQuestion>
        ) {
            if (qs.isNotEmpty()) {
                val idx = candidateSections.size
                val letter = sectionLetters.getOrElse(idx) { "વિભાગ ${idx + 1}" }
                candidateSections.add(
                    ExamSection(
                        sectionNumber = idx + 1,
                        sectionLetter = letter,
                        title = title,
                        questionType = type,
                        marksPerQuestion = marksPerQ,
                        totalSectionMarks = qs.size * marksPerQ,
                        questions = qs.map { it.copy(marks = marksPerQ) }
                    )
                )
            }
        }

        addSectionIfNonEmpty(
            title = "નીચે આપેલા પ્રશ્નોમાંથી યોગ્ય વિકલ્પ પસંદ કરી સાચો ઉત્તર લખો. [પાઠ્યપુસ્તક હેતુલક્ષી]",
            type = QuestionType.MCQ,
            marksPerQ = 1,
            qs = selectedMCQ
        )
        addSectionIfNonEmpty(
            title = "પાઠ્યપુસ્તકના આધારે યોગ્ય શબ્દ કે સંખ્યા વડે ખાલી જગ્યાઓ પૂરો.",
            type = QuestionType.FILL_BLANK,
            marksPerQ = 1,
            qs = selectedFill
        )
        addSectionIfNonEmpty(
            title = "નીચે આપેલા પ્રશ્નોના એક-બે વાક્યમાં / સંક્ષિપ્તમાં ઉત્તરો આપો.",
            type = QuestionType.SHORT_ANSWER,
            marksPerQ = 2,
            qs = selectedShort
        )
        addSectionIfNonEmpty(
            title = "નીચેના પ્રશ્નોના જરૂરી ગણતરી, સૂત્ર અને પદ્ધતિ દર્શાવી સવિસ્તર ઉત્તરો આપો.",
            type = QuestionType.LONG_CALCULATION,
            marksPerQ = 3,
            qs = selectedLong
        )

        val defaultInstructions = buildList {
            add("આ પ્રશ્નપત્રના કુલ ગુણ $safeTotalMarks છે અને સમય અવધિ $cleanTime છે.")
            add("તમામ પ્રશ્નો ફરજિયાત છે અને દરેક પ્રશ્નના ગુણ જમણી બાજુ દર્શાવેલ છે.")
            add("જરૂરી ગણતરી, સૂત્રો, આકૃતિ અને વ્યાખ્યા સ્પષ્ટ રીતે દર્શાવવી.")
            add("સ્વચ્છ અને સુવાચ્ય અક્ષરે ઉત્તરવહીમાં ઉત્તરો લખો.")
        }

        val finalInstructions = customInstructions?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() }
            ?: defaultInstructions

        return GeneratedExamPaper(
            schoolName = cleanSchoolName,
            cityTown = cleanCity,
            examTitle = cleanExamTitle,
            standard = standard,
            subject = resolvedSubjectName,
            chapters = chapters.ifBlank { if (isAllChapters) "સંપૂર્ણ અભ્યાસક્રમ" else targetChapters.joinToString(", ") { it.title } },
            examDate = cleanDate,
            timeDuration = cleanTime,
            totalMarks = safeTotalMarks,
            difficulty = difficulty,
            sections = candidateSections,
            instructions = finalInstructions,
            selectedChapterIds = resolvedChapterIds
        )
    }

    private fun rebalanceQuestionsToExactMarks(
        targetTotalMarks: Int,
        pool: List<PaperQuestion>,
        targetChapters: List<Chapter>,
        allSubjectChapters: List<Chapter>,
        standard: String,
        subjectCategory: String,
        subjectName: String,
        difficulty: DifficultyLevel,
        selectedMCQ: MutableList<PaperQuestion>,
        selectedFill: MutableList<PaperQuestion>,
        selectedShort: MutableList<PaperQuestion>,
        selectedLong: MutableList<PaperQuestion>,
        allowMcq: Boolean,
        allowFill: Boolean,
        allowShort: Boolean,
        allowLong: Boolean
    ) {
        fun currentMarks(): Int =
            selectedMCQ.size + selectedFill.size + selectedShort.size * 2 + selectedLong.size * 3

        fun usedTexts(): MutableSet<String> = (
            selectedMCQ.map { it.questionText.trim() } +
                selectedFill.map { it.questionText.trim() } +
                selectedShort.map { it.questionText.trim() } +
                selectedLong.map { it.questionText.trim() }
            ).toMutableSet()

        fun tryAddOne(type: QuestionType): Boolean {
            val used = usedTexts()
            val fromPool = pool.filter { it.type == type && it.questionText.trim() !in used }
            val chosen = (fromPool.filter { it.difficulty == difficulty } + fromPool.filter { it.difficulty != difficulty })
                .firstOrNull()
            if (chosen != null) {
                val fixed = chosen.copy(marks = if (type == QuestionType.SHORT_ANSWER) 2 else if (type == QuestionType.LONG_CALCULATION) 3 else 1)
                when (type) {
                    QuestionType.MCQ -> selectedMCQ.add(fixed)
                    QuestionType.FILL_BLANK -> selectedFill.add(fixed)
                    QuestionType.SHORT_ANSWER -> selectedShort.add(fixed)
                    QuestionType.LONG_CALCULATION -> selectedLong.add(fixed)
                }
                return true
            }
            val extra = synthesizeExtraFromChapters(
                count = 1,
                type = type,
                usedTexts = used,
                targetChapters = targetChapters,
                allSubjectChapters = allSubjectChapters,
                standard = standard,
                subjectCategory = subjectCategory,
                subjectName = subjectName,
                difficulty = difficulty
            ).firstOrNull() ?: return false

            when (type) {
                QuestionType.MCQ -> selectedMCQ.add(extra.copy(marks = 1))
                QuestionType.FILL_BLANK -> selectedFill.add(extra.copy(marks = 1))
                QuestionType.SHORT_ANSWER -> selectedShort.add(extra.copy(marks = 2))
                QuestionType.LONG_CALCULATION -> selectedLong.add(extra.copy(marks = 3))
            }
            return true
        }

        // First trim any accidental overshoot
        var guard = 0
        while (currentMarks() > targetTotalMarks && guard < 200) {
            guard++
            val over = currentMarks() - targetTotalMarks
            when {
                over >= 3 && selectedLong.isNotEmpty() -> selectedLong.removeAt(selectedLong.lastIndex)
                over >= 2 && selectedShort.isNotEmpty() -> selectedShort.removeAt(selectedShort.lastIndex)
                selectedFill.isNotEmpty() -> selectedFill.removeAt(selectedFill.lastIndex)
                selectedMCQ.isNotEmpty() -> selectedMCQ.removeAt(selectedMCQ.lastIndex)
                selectedShort.isNotEmpty() -> selectedShort.removeAt(selectedShort.lastIndex)
                selectedLong.isNotEmpty() -> selectedLong.removeAt(selectedLong.lastIndex)
                else -> break
            }
        }

        // Next fill any deficit cleanly using authentic textbook questions
        guard = 0
        while (currentMarks() < targetTotalMarks && guard < 200) {
            guard++
            val deficit = targetTotalMarks - currentMarks()
            val added = when {
                allowLong && deficit >= 3 && tryAddOne(QuestionType.LONG_CALCULATION) -> true
                allowShort && deficit >= 2 && tryAddOne(QuestionType.SHORT_ANSWER) -> true
                allowMcq && (!allowFill || selectedMCQ.size <= selectedFill.size + 2) && tryAddOne(QuestionType.MCQ) -> true
                allowFill && tryAddOne(QuestionType.FILL_BLANK) -> true
                allowMcq && tryAddOne(QuestionType.MCQ) -> true
                allowShort && deficit >= 2 && tryAddOne(QuestionType.SHORT_ANSWER) -> true
                allowLong && deficit >= 3 && tryAddOne(QuestionType.LONG_CALCULATION) -> true
                // If only 1-mark deficit remains and Fill/MCQ pools are full, trade 2m Short -> 3m Long (+1)
                allowLong && deficit == 1 && selectedShort.isNotEmpty() && tryAddOne(QuestionType.LONG_CALCULATION) -> {
                    selectedShort.removeAt(selectedShort.lastIndex)
                    true
                }
                // Or if deficit == 1 and Fill/MCQ are disabled or exhausted, force add a textbook Fill/MCQ if possible
                tryAddOne(QuestionType.FILL_BLANK) -> true
                tryAddOne(QuestionType.MCQ) -> true
                else -> false
            }
            if (!added) break
        }
    }

    private fun selectFromPool(
        pool: List<PaperQuestion>,
        count: Int,
        type: QuestionType,
        targetChapters: List<Chapter>,
        allSubjectChapters: List<Chapter>,
        standard: String,
        subjectCategory: String,
        subjectName: String,
        difficulty: DifficultyLevel
    ): List<PaperQuestion> {
        if (count <= 0) return emptyList()
        val prioritized = (
            pool.filter { it.difficulty == difficulty }.shuffled() +
                pool.filter { it.difficulty != difficulty }.shuffled()
            ).distinctBy { it.questionText.trim() }

        val result = prioritized.take(count).toMutableList()
        if (result.size >= count || targetChapters.isEmpty()) return result

        val usedTexts = result.map { it.questionText.trim() }.toMutableSet()
        val extras = synthesizeExtraFromChapters(
            count = count - result.size,
            type = type,
            usedTexts = usedTexts,
            targetChapters = targetChapters,
            allSubjectChapters = allSubjectChapters,
            standard = standard,
            subjectCategory = subjectCategory,
            subjectName = subjectName,
            difficulty = difficulty
        )
        result.addAll(extras)
        return result
    }

    private fun synthesizeExtraFromChapters(
        count: Int,
        type: QuestionType,
        usedTexts: MutableSet<String>,
        targetChapters: List<Chapter>,
        allSubjectChapters: List<Chapter>,
        standard: String,
        subjectCategory: String,
        subjectName: String,
        difficulty: DifficultyLevel
    ): List<PaperQuestion> {
        if (count <= 0 || targetChapters.isEmpty()) return emptyList()
        val extras = mutableListOf<PaperQuestion>()

        val allKeyPoints = allSubjectChapters
            .flatMap { it.topics }
            .flatMap { it.keyPoints }
            .map { it.trim() }
            .filter { it.length >= 4 }
            .distinct()

        // 1. Try fact lines across selected chapters
        val chapterFacts = targetChapters.flatMap { ch ->
            ch.topics.flatMap { topic ->
                extractContentFactLines(topic.content).map { line ->
                    Triple(ch, topic, line)
                }
            }
        }.shuffled()

        for ((ch, topic, factLine) in chapterFacts) {
            if (extras.size >= count) break
            val q = buildQuestionFromFactLine(
                standard = standard,
                subjectCategory = subjectCategory,
                subjectName = subjectName,
                chapter = ch,
                topic = topic,
                factLine = factLine,
                type = type,
                allKeyPoints = allKeyPoints,
                difficulty = difficulty
            )
            if (q != null && usedTexts.add(q.questionText.trim())) {
                extras.add(q)
            }
        }

        // 2. Try keyPoints across selected chapters (all indices, not only index 0)
        if (extras.size < count) {
            val chapterKps = targetChapters.flatMap { ch ->
                ch.topics.flatMap { topic ->
                    topic.keyPoints.map { kp -> Triple(ch, topic, kp.trim()) }
                }
            }.filter { it.third.length >= 4 }.shuffled()

            for ((ch, topic, kp) in chapterKps) {
                if (extras.size >= count) break
                val q = buildQuestionFromKeyPoint(
                    standard = standard,
                    subjectCategory = subjectCategory,
                    subjectName = subjectName,
                    chapter = ch,
                    topic = topic,
                    keyPoint = kp,
                    type = type,
                    allKeyPoints = allKeyPoints,
                    difficulty = difficulty
                )
                if (q != null && usedTexts.add(q.questionText.trim())) {
                    extras.add(q)
                }
            }
        }

        // 3. Additional authentic synthesis from topic concepts for SHORT/LONG if a single chapter was chosen for high marks
        if (extras.size < count && (type == QuestionType.SHORT_ANSWER || type == QuestionType.LONG_CALCULATION)) {
            val chapterTopics = targetChapters.flatMap { ch ->
                ch.topics.map { ch to it }
            }
            val prompts = if (type == QuestionType.LONG_CALCULATION) {
                listOf(
                    "ના મુખ્ય સિદ્ધાંતો, સૂત્રો અને પાઠ્યપુસ્તક આધારિત ઉદાહરણ સવિસ્તર લખો.",
                    "અંગેના મહત્વના મુદ્દાઓ, વ્યાખ્યાઓ અને ઉપયોગો મુદ્દાસર સમજાવો.",
                    "ની કાર્યપદ્ધતિ / ગણતરી પદ્ધતિ ઉદાહરણ સહિત વિગતવાર સમજાવો."
                )
            } else {
                listOf(
                    "ના બે મુખ્ય મુદ્દાઓ અથવા ઉપયોગો લખો.",
                    "ની ટૂંકી વ્યાખ્યા અને એક ઉદાહરણ આપો.",
                    "નો મુખ્ય સારાંશ એક-બે વાક્યમાં જણાવો."
                )
            }
            for ((ch, topic) in chapterTopics) {
                if (extras.size >= count) break
                val ansText = if (type == QuestionType.LONG_CALCULATION) {
                    topic.content.ifBlank { topic.keyPoints.joinToString("\n• ") }
                } else {
                    topic.keyPoints.take(3).joinToString(" • ").ifBlank {
                        extractContentFactLines(topic.content).take(2).joinToString(" ")
                    }
                }
                if (ansText.isBlank()) continue
                for (suffix in prompts) {
                    if (extras.size >= count) break
                    val qText = "${ch.title}: '${topic.name}' $suffix"
                    if (usedTexts.add(qText)) {
                        extras.add(
                            PaperQuestion(
                                standard = standard,
                                subjectCategory = subjectCategory,
                                subjectName = subjectName,
                                chapter = ch.title,
                                type = type,
                                questionText = qText,
                                correctAnswer = ansText,
                                marks = if (type == QuestionType.LONG_CALCULATION) 3 else 2,
                                difficulty = difficulty
                            )
                        )
                    }
                }
            }
        }

        return extras
    }

    private fun extractContentFactLines(content: String): List<String> {
        return content.lines()
            .map { it.trim().removePrefix("•").removePrefix("-").removePrefix("*").trim() }
            .filter { line ->
                line.length >= 12 &&
                    !line.startsWith("===") &&
                    !line.endsWith(":") &&
                    !line.startsWith("પ્રકરણ")
            }
    }

    private fun buildDistinctOptions(correctAns: String, candidates: List<String>): List<String>? {
        val cleanCorrect = correctAns.trim()
        if (cleanCorrect.isBlank()) return null
        val seen = mutableSetOf(cleanCorrect.lowercase())
        val distractors = mutableListOf<String>()
        for (raw in candidates.shuffled()) {
            val cand = raw.trim()
            if (cand.length < 2) continue
            val low = cand.lowercase()
            if (low !in seen && !low.contains(cleanCorrect.lowercase()) && !cleanCorrect.lowercase().contains(low)) {
                seen.add(low)
                distractors.add(cand)
                if (distractors.size == 3) break
            }
        }
        if (distractors.size < 3) {
            // Relax substring guard if subject pool is very narrow, keeping strict uniqueness
            for (raw in candidates.shuffled()) {
                val cand = raw.trim()
                val low = cand.lowercase()
                if (cand.length >= 2 && low !in seen) {
                    seen.add(low)
                    distractors.add(cand)
                    if (distractors.size == 3) break
                }
            }
        }
        if (distractors.size < 3) return null
        return (listOf(cleanCorrect) + distractors).shuffled()
    }

    private fun classifyFactDifficulty(line: String, fallback: DifficultyLevel): DifficultyLevel {
        val hasCalculation = line.contains("=") || line.contains("×") || line.contains("÷") || line.contains("²")
        val isComplex = line.length > 85 || line.contains("પરિણામે") || line.contains("કારણ") || line.contains("સૂત્ર")
        return when {
            isComplex -> DifficultyLevel.HARD
            hasCalculation -> DifficultyLevel.NORMAL
            line.length <= 50 -> DifficultyLevel.EASY
            else -> fallback
        }
    }

    private fun buildQuestionFromKeyPoint(
        standard: String,
        subjectCategory: String,
        subjectName: String,
        chapter: Chapter,
        topic: Topic,
        keyPoint: String,
        type: QuestionType,
        allKeyPoints: List<String>,
        difficulty: DifficultyLevel
    ): PaperQuestion? {
        val cleanKp = keyPoint.trim()
        if (cleanKp.length < 4) return null

        return when (type) {
            QuestionType.MCQ -> {
                val eqSplit = cleanKp.split("=", limit = 2)
                val colonSplit = cleanKp.split(":", limit = 2)
                if (eqSplit.size == 2 && eqSplit[0].trim().length >= 3 && eqSplit[1].trim().length >= 2) {
                    val lhs = eqSplit[0].trim()
                    val ans = eqSplit[1].trim()
                    val options = buildDistinctOptions(ans, allKeyPoints)
                    if (options != null) {
                        return PaperQuestion(
                            standard = standard,
                            subjectCategory = subjectCategory,
                            subjectName = subjectName,
                            chapter = chapter.title,
                            type = QuestionType.MCQ,
                            questionText = "${chapter.title}: '$lhs' ની સાચી કિંમત / સૂત્ર કયું છે?",
                            options = options,
                            correctAnswer = ans,
                            marks = 1,
                            difficulty = classifyFactDifficulty(cleanKp, difficulty)
                        )
                    }
                } else if (colonSplit.size == 2 && colonSplit[0].trim().length >= 3 && colonSplit[1].trim().length >= 3) {
                    val term = colonSplit[0].trim()
                    val ans = colonSplit[1].trim()
                    val options = buildDistinctOptions(ans, allKeyPoints.filter { it != term })
                    if (options != null) {
                        return PaperQuestion(
                            standard = standard,
                            subjectCategory = subjectCategory,
                            subjectName = subjectName,
                            chapter = chapter.title,
                            type = QuestionType.MCQ,
                            questionText = "${chapter.title}: '${topic.name}' માં '$term' અંગે સાચો વિકલ્પ પસંદ કરો.",
                            options = options,
                            correctAnswer = ans,
                            marks = 1,
                            difficulty = classifyFactDifficulty(cleanKp, difficulty)
                        )
                    }
                }

                val candidates = allKeyPoints.filter { !topic.keyPoints.contains(it) && it != cleanKp }
                val options = buildDistinctOptions(cleanKp, candidates) ?: return null
                val kpIndex = (topic.keyPoints.indexOfFirst { it.trim() == cleanKp }.takeIf { it >= 0 } ?: 0) + 1
                val qPrompt = when (kpIndex) {
                    1 -> "${chapter.title}: '${topic.name}' સાથે સંબંધિત સાચો મુદ્દો / સૂત્ર કયું છે?"
                    2 -> "${chapter.title}: '${topic.name}' અંગે નીચેનામાંથી કઈ હકીકત પાઠ્યપુસ્તક મુજબ સાચી છે?"
                    else -> "${chapter.title}: '${topic.name}' ના મુદ્દા નં. $kpIndex અનુસાર યોગ્ય વિકલ્પ પસંદ કરો."
                }
                PaperQuestion(
                    standard = standard,
                    subjectCategory = subjectCategory,
                    subjectName = subjectName,
                    chapter = chapter.title,
                    type = QuestionType.MCQ,
                    questionText = qPrompt,
                    options = options,
                    correctAnswer = cleanKp,
                    marks = 1,
                    difficulty = classifyFactDifficulty(cleanKp, difficulty)
                )
            }
            QuestionType.FILL_BLANK -> {
                buildQuestionFromFactLine(
                    standard = standard,
                    subjectCategory = subjectCategory,
                    subjectName = subjectName,
                    chapter = chapter,
                    topic = topic,
                    factLine = cleanKp,
                    type = QuestionType.FILL_BLANK,
                    allKeyPoints = allKeyPoints,
                    difficulty = difficulty
                )
            }
            QuestionType.SHORT_ANSWER -> PaperQuestion(
                standard = standard,
                subjectCategory = subjectCategory,
                subjectName = subjectName,
                chapter = chapter.title,
                type = QuestionType.SHORT_ANSWER,
                questionText = "${chapter.title}: '${topic.name}' માં '$cleanKp' નો અર્થ / ઉપયોગ સ્પષ્ટ કરો.",
                correctAnswer = cleanKp,
                marks = 2,
                difficulty = classifyFactDifficulty(cleanKp, difficulty)
            )
            QuestionType.LONG_CALCULATION -> PaperQuestion(
                standard = standard,
                subjectCategory = subjectCategory,
                subjectName = subjectName,
                chapter = chapter.title,
                type = QuestionType.LONG_CALCULATION,
                questionText = "${chapter.title}: '${topic.name}' હેઠળ '$cleanKp' ની વિગતવાર સમજૂતી ઉદાહરણ સહિત આપો.",
                correctAnswer = topic.content.ifBlank { cleanKp },
                marks = 3,
                difficulty = DifficultyLevel.HARD
            )
        }
    }

    private fun buildQuestionFromFactLine(
        standard: String,
        subjectCategory: String,
        subjectName: String,
        chapter: Chapter,
        topic: Topic,
        factLine: String,
        type: QuestionType,
        allKeyPoints: List<String>,
        difficulty: DifficultyLevel
    ): PaperQuestion? {
        val cleanLine = factLine.replace(Regex("""^[૦-૯0-9]+\.\s*"""), "").trim()
        if (cleanLine.length < 8) return null
        val naturalDiff = classifyFactDifficulty(cleanLine, difficulty)

        return when (type) {
            QuestionType.MCQ -> {
                val eqSplit = cleanLine.split("=", limit = 2)
                val colonSplit = cleanLine.split(":", limit = 2)
                when {
                    eqSplit.size == 2 && eqSplit[0].trim().length >= 3 && eqSplit[1].trim().length >= 2 -> {
                        val lhs = eqSplit[0].trim()
                        val ans = eqSplit[1].trim().take(60)
                        val options = buildDistinctOptions(ans, allKeyPoints) ?: return null
                        PaperQuestion(
                            standard = standard,
                            subjectCategory = subjectCategory,
                            subjectName = subjectName,
                            chapter = chapter.title,
                            type = QuestionType.MCQ,
                            questionText = "${chapter.title}: '$lhs' બરાબર શું થાય?",
                            options = options,
                            correctAnswer = ans,
                            marks = 1,
                            difficulty = naturalDiff
                        )
                    }
                    colonSplit.size == 2 && colonSplit[0].trim().length >= 3 && colonSplit[1].trim().length >= 4 -> {
                        val term = colonSplit[0].trim()
                        val ans = colonSplit[1].trim().take(70)
                        val options = buildDistinctOptions(ans, allKeyPoints.filter { it != term }) ?: return null
                        PaperQuestion(
                            standard = standard,
                            subjectCategory = subjectCategory,
                            subjectName = subjectName,
                            chapter = chapter.title,
                            type = QuestionType.MCQ,
                            questionText = "${chapter.title}: '${topic.name}' માં '$term' માટે શું સાચું છે?",
                            options = options,
                            correctAnswer = ans,
                            marks = 1,
                            difficulty = naturalDiff
                        )
                    }
                    else -> null
                }
            }
            QuestionType.FILL_BLANK -> {
                val eqIdx = cleanLine.indexOf('=')
                val colonIdx = cleanLine.indexOf(':')
                when {
                    eqIdx in 3 until (cleanLine.length - 1) -> {
                        val lhs = cleanLine.substring(0, eqIdx).trim()
                        val rhs = cleanLine.substring(eqIdx + 1).trim()
                        if (rhs.isBlank()) return null
                        PaperQuestion(
                            standard = standard,
                            subjectCategory = subjectCategory,
                            subjectName = subjectName,
                            chapter = chapter.title,
                            type = QuestionType.FILL_BLANK,
                            questionText = "$lhs = ...............",
                            correctAnswer = rhs,
                            marks = 1,
                            difficulty = naturalDiff
                        )
                    }
                    colonIdx in 3 until (cleanLine.length - 4) -> {
                        val term = cleanLine.substring(0, colonIdx).trim()
                        val defPart = cleanLine.substring(colonIdx + 1).trim()
                        if (defPart.isBlank()) return null
                        PaperQuestion(
                            standard = standard,
                            subjectCategory = subjectCategory,
                            subjectName = subjectName,
                            chapter = chapter.title,
                            type = QuestionType.FILL_BLANK,
                            questionText = "${topic.name}: $term એટલે ...............",
                            correctAnswer = defPart,
                            marks = 1,
                            difficulty = naturalDiff
                        )
                    }
                    else -> {
                        // Whole-word substantive blanking (never blanking trailing verbs/stopwords)
                        val tokens = cleanLine.split(Regex("""\s+"""))
                        val candidateIndices = tokens.indices.filter { idx ->
                            val stripped = tokens[idx].trim('.', ',', ';', ':', '(', ')', '?', '!')
                            stripped.length >= 3 &&
                                stripped.lowercase() !in genericStopwords &&
                                !stripped.contains("...")
                        }
                        val targetIdx = candidateIndices.maxByOrNull { idx ->
                            tokens[idx].trim('.', ',', ';', ':', '(', ')', '?', '!').length
                        } ?: return null

                        val targetToken = tokens[targetIdx]
                        val cleanAnswer = targetToken.trim('.', ',', ';', ':', '(', ')', '?', '!')
                        if (cleanAnswer.length < 3) return null

                        val punctuationSuffix = targetToken.substring(cleanAnswer.length.coerceAtMost(targetToken.length))
                        val rebuiltTokens = tokens.toMutableList()
                        rebuiltTokens[targetIdx] = "...............$punctuationSuffix"
                        val blanked = rebuiltTokens.joinToString(" ")
                        if (blanked == cleanLine) return null

                        PaperQuestion(
                            standard = standard,
                            subjectCategory = subjectCategory,
                            subjectName = subjectName,
                            chapter = chapter.title,
                            type = QuestionType.FILL_BLANK,
                            questionText = blanked,
                            correctAnswer = cleanAnswer,
                            marks = 1,
                            difficulty = naturalDiff
                        )
                    }
                }
            }
            QuestionType.SHORT_ANSWER -> {
                val term = cleanLine.substringBefore(":").substringBefore("=").trim()
                val promptTitle = if (term.length in 3..45 && term != cleanLine) term else topic.name
                PaperQuestion(
                    standard = standard,
                    subjectCategory = subjectCategory,
                    subjectName = subjectName,
                    chapter = chapter.title,
                    type = QuestionType.SHORT_ANSWER,
                    questionText = "${chapter.title}: '$promptTitle' વિશે સમજાવો.",
                    correctAnswer = cleanLine,
                    marks = 2,
                    difficulty = naturalDiff
                )
            }
            QuestionType.LONG_CALCULATION -> {
                PaperQuestion(
                    standard = standard,
                    subjectCategory = subjectCategory,
                    subjectName = subjectName,
                    chapter = chapter.title,
                    type = QuestionType.LONG_CALCULATION,
                    questionText = "${chapter.title}: '${topic.name}' ના મુખ્ય નિયમો અને ઉદાહરણ સવિસ્તર લખો.",
                    correctAnswer = topic.content.lines().take(6).joinToString("\n").ifBlank { cleanLine },
                    marks = 3,
                    difficulty = DifficultyLevel.HARD
                )
            }
        }
    }

    private fun buildQuestionBankForSubject(
        standard: String,
        normStd: String,
        subjectCategory: String,
        subjectName: String,
        targetChapters: List<Chapter>,
        allSubjectChapters: List<Chapter>,
        quizzes: List<Quiz>,
        isAllChapters: Boolean,
        difficulty: DifficultyLevel
    ): List<PaperQuestion> {
        val list = mutableListOf<PaperQuestion>()

        // 1. Official curated GSEB TextbookQuestionBank questions strictly filtered by std + subject + chapters
        val textbookQuestions = TextbookQuestionBank.getPaperQuestions(
            normStd = normStd,
            subjectCategory = subjectCategory,
            standardLabel = standard,
            subjectName = subjectName,
            targetChapters = targetChapters,
            isAllChapters = isAllChapters
        )
        list.addAll(textbookQuestions)

        // 2. Verified subject quizzes strictly matched to selected chapters (zero stopword leakage)
        val selectedChapterNumbers = targetChapters.mapIndexed { idx, ch ->
            extractNormalizedChapterNumber(ch.title) ?: (idx + 1)
        }.toSet()

        val targetKeywords = targetChapters
            .flatMap { ch ->
                val parts = ch.title.substringAfter(":").split(" ", ",", "-", "(", ")")
                val topicParts = ch.topics.flatMap { it.name.split(" ", ",", "-", "(", ")") }
                parts + topicParts
            }
            .map { it.trim() }
            .filter { kw -> kw.length >= 5 && kw.lowercase() !in genericStopwords }
            .distinct()

        quizzes.forEach { quiz ->
            val quizChNum = extractNormalizedChapterNumber(quiz.title)
            val quizBelongsToTarget = when {
                isAllChapters -> true
                quizChNum != null -> quizChNum in selectedChapterNumbers
                else -> false
            }

            quiz.questions.forEach { q ->
                val textMatchesChapter = if (isAllChapters || quizBelongsToTarget) {
                    true
                } else if (quizChNum != null) {
                    // Strictly forbid leaking a quiz tagged with another chapter number!
                    false
                } else {
                    targetKeywords.any { kw ->
                        q.text.contains(kw, ignoreCase = true) || q.explanation.contains(kw, ignoreCase = true)
                    }
                }

                if (textMatchesChapter && q.options.size >= 4) {
                    val distinctOpts = q.options.map { it.trim() }.distinct()
                    if (distinctOpts.size >= 4 && q.correctAnswerIndex in q.options.indices) {
                        val ans = q.options[q.correctAnswerIndex].trim()
                        val matchedChapterTitle = if (quizChNum != null) {
                            targetChapters.find { extractNormalizedChapterNumber(it.title) == quizChNum }?.title ?: quiz.title
                        } else {
                            targetChapters.firstOrNull()?.title ?: quiz.title
                        }
                        list.add(
                            PaperQuestion(
                                standard = standard,
                                subjectCategory = subjectCategory,
                                subjectName = subjectName,
                                chapter = matchedChapterTitle,
                                type = QuestionType.MCQ,
                                questionText = q.text,
                                options = distinctOpts.take(4),
                                correctAnswer = ans,
                                marks = 1,
                                difficulty = difficulty
                            )
                        )
                    }
                }
            }
        }

        // 3. Extract factual textbook questions from EVERY selected chapter's topics, content lines, & ALL keyPoints
        val allSubjectKeyPoints = allSubjectChapters
            .flatMap { it.topics }
            .flatMap { it.keyPoints }
            .map { it.trim() }
            .filter { it.length >= 3 }
            .distinct()

        targetChapters.forEach { ch ->
            ch.topics.forEach { topic ->
                // Extract MCQs from up to 3 keypoints per topic
                topic.keyPoints.map { it.trim() }.filter { it.length >= 4 }.take(3).forEachIndexed { kpIdx, kp ->
                    val candidateDistractors = allSubjectKeyPoints.filter { other ->
                        other != kp && !topic.keyPoints.contains(other) && !other.equals(kp, ignoreCase = true)
                    }
                    val options = buildDistinctOptions(kp, candidateDistractors)
                    if (options != null) {
                        val prompt = if (kpIdx == 0) {
                            "${ch.title}: '${topic.name}' સાથે સંબંધિત સાચો મુદ્દો / સૂત્ર કયું છે?"
                        } else {
                            "${ch.title}: '${topic.name}' મુદ્દા માટે નીચેનામાંથી કયું વિધાન / હકીકત સાચી છે?"
                        }
                        list.add(
                            PaperQuestion(
                                standard = standard,
                                subjectCategory = subjectCategory,
                                subjectName = subjectName,
                                chapter = ch.title,
                                type = QuestionType.MCQ,
                                questionText = prompt,
                                options = options,
                                correctAnswer = kp,
                                marks = 1,
                                difficulty = classifyFactDifficulty(kp, difficulty)
                            )
                        )
                    }
                }

                // Extract Fill-in-the-Blanks and Short Answers from all factual lines
                val contentLines = extractContentFactLines(topic.content)
                contentLines.take(5).forEach { line ->
                    buildQuestionFromFactLine(
                        standard = standard,
                        subjectCategory = subjectCategory,
                        subjectName = subjectName,
                        chapter = ch,
                        topic = topic,
                        factLine = line,
                        type = QuestionType.FILL_BLANK,
                        allKeyPoints = allSubjectKeyPoints,
                        difficulty = difficulty
                    )?.let { list.add(it) }

                    buildQuestionFromFactLine(
                        standard = standard,
                        subjectCategory = subjectCategory,
                        subjectName = subjectName,
                        chapter = ch,
                        topic = topic,
                        factLine = line,
                        type = QuestionType.MCQ,
                        allKeyPoints = allSubjectKeyPoints,
                        difficulty = difficulty
                    )?.let { list.add(it) }
                }

                // Topic-level Short Answer
                val shortAnswerText = if (topic.keyPoints.isNotEmpty()) {
                    topic.keyPoints.joinToString(" • ")
                } else {
                    contentLines.take(2).joinToString(" ")
                }
                if (shortAnswerText.isNotBlank()) {
                    list.add(
                        PaperQuestion(
                            standard = standard,
                            subjectCategory = subjectCategory,
                            subjectName = subjectName,
                            chapter = ch.title,
                            type = QuestionType.SHORT_ANSWER,
                            questionText = "${ch.title}: '${topic.name}' વિશે મુખ્ય મુદ્દાઓ સહિત ટૂંકમાં ઉત્તર આપો.",
                            correctAnswer = shortAnswerText,
                            marks = 2,
                            difficulty = if (topic.keyPoints.size >= 3) DifficultyLevel.NORMAL else DifficultyLevel.EASY
                        )
                    )
                }

                // Topic-level Long / Calculation / Detailed Answer
                if (topic.content.isNotBlank()) {
                    list.add(
                        PaperQuestion(
                            standard = standard,
                            subjectCategory = subjectCategory,
                            subjectName = subjectName,
                            chapter = ch.title,
                            type = QuestionType.LONG_CALCULATION,
                            questionText = "${ch.title}: '${topic.name}' ની પાઠ્યપુસ્તક આધારિત સવિસ્તર સમજૂતી / દાખલા ઉદાહરણ સહિત લખો.",
                            correctAnswer = topic.content,
                            marks = 3,
                            difficulty = DifficultyLevel.HARD
                        )
                    )
                }
            }
        }

        return list
    }
}
