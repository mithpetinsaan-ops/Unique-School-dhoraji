package com.example.data.model

data class Subject(
    val id: String,
    val name: String, // e.g. "ગણિત (Mathematics)"
    val iconName: String,
    val colorHex: String,
    val standard: String = "ધોરણ ૧૦",
    val chapters: List<Chapter>,
    val quizzes: List<Quiz>
)

data class Chapter(
    val id: String,
    val title: String,
    val topics: List<Topic>
)

data class Topic(
    val id: String,
    val name: String,
    val content: String, // Rich summaries in Gujarati
    val keyPoints: List<String>
)

data class Quiz(
    val id: String,
    val title: String,
    val questions: List<Question>
)

data class Question(
    val text: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String // Explanation in Gujarati
)

object StudyRepository {
    val allStandards = listOf(
        "ધોરણ ૧",
        "ધોરણ ૨",
        "ધોરણ ૩",
        "ધોરણ ૪",
        "ધોરણ ૫",
        "ધોરણ ૬",
        "ધોરણ ૭",
        "ધોરણ ૮",
        "ધોરણ ૯",
        "ધોરણ ૧૦",
        "ધોરણ ૧૧",
        "ધોરણ ૧૨"
    )

    private val std5All by lazy { Std4To6Data.std5Subjects + GsebTextbookSupplementData.std5ExtraSubjects }
    private val std6All by lazy { Std4To6Data.std6Subjects + GsebTextbookSupplementData.std6ExtraSubjects }
    private val std7All by lazy { Std7To9Data.std7Subjects + GsebTextbookSupplementData.std7ExtraSubjects }
    private val std8All by lazy { Std7To9Data.std8Subjects + GsebTextbookSupplementData.std8ExtraSubjects }
    private val std9All by lazy { Std7To9Data.std9Subjects + GsebTextbookSupplementData.std9ExtraSubjects }

    fun getSubjectsForStandard(standard: String): List<Subject> {
        val s = standard.trim()
        return when {
            s.contains("૧૨") || s.contains("12") -> Std11To12Data.std12Subjects
            s.contains("૧૧") || s.contains("11") -> Std11To12Data.std11Subjects
            s.contains("૧૦") || s.contains("10") -> Std10Data.subjects
            s.contains("૧") || s.contains("1") -> Std1To3Data.std1Subjects
            s.contains("૨") || s.contains("2") -> Std1To3Data.std2Subjects
            s.contains("૩") || s.contains("3") -> Std1To3Data.std3Subjects
            s.contains("૪") || s.contains("4") -> Std4To6Data.std4Subjects
            s.contains("૫") || s.contains("5") -> std5All
            s.contains("૬") || s.contains("6") -> std6All
            s.contains("૭") || s.contains("7") -> std7All
            s.contains("૮") || s.contains("8") -> std8All
            s.contains("૯") || s.contains("9") -> std9All
            else -> Std10Data.subjects
        }
    }

    val allSubjects: List<Subject> by lazy {
        Std1To3Data.std1Subjects +
        Std1To3Data.std2Subjects +
        Std1To3Data.std3Subjects +
        Std4To6Data.std4Subjects +
        std5All +
        std6All +
        std7All +
        std8All +
        std9All +
        Std10Data.subjects +
        Std11To12Data.std11Subjects +
        Std11To12Data.std12Subjects
    }

    // Default list (Std 10) for backward compatibility
    val subjects: List<Subject>
        get() = Std10Data.subjects

    fun getSubjectById(subjectId: String): Subject? {
        return allSubjects.find { it.id == subjectId } ?: subjects.find { it.id == subjectId }
    }

    // Default schedules to pre-populate the DB on first launch
    val defaultSchedule = listOf(
        // Monday (સોમ)
        Triple("math", "08:00 AM - 09:30 AM", "પ્રકરણ ૧: અંકગણિતનું મૂળભૂત પ્રમેય દાખલાઓ ગણવા"),
        Triple("science", "10:00 AM - 11:30 AM", "પ્રકરણ ૧: રાસાયણિક પ્રક્રિયાઓના પ્રકારો વાંચવા અને મોઢે કરવા"),
        Triple("social_science", "04:00 PM - 05:30 PM", "પ્રકરણ ૧: ભારત અને ગુજરાતનો વારસો ટૂંકા પ્રશ્નો યાદ રાખવા"),
        // Tuesday (મંગળ)
        Triple("math", "08:00 AM - 09:30 AM", "બહુપદીના શૂન્યો અને સહગુણક સંબંધ સ્વાધ્યાય ૨.૨"),
        Triple("english", "10:00 AM - 11:30 AM", "Unit 1 Tracks to Taj Nagar સ્પેલિંગ અને પ્રશ્નોત્તરી"),
        Triple("gujarati", "04:00 PM - 05:00 PM", "કાવ્ય ૧ વૈષ્ણવજન પંક્તિઓ મોઢે લખવી")
    )
}
