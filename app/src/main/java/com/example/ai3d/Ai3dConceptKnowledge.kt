package com.example.ai3d

import com.example.data.model.Ai3dLessonPlan
import com.example.data.model.Scene3DConcept

data class ConceptHotspot(
    val id: String,
    val labelGujarati: String,
    val detailGujarati: String,
    val relX: Float,
    val relY: Float
)

data class Ai3dQuickQuizQuestion(
    val index: Int,
    val questionGujarati: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationGujarati: String
)

/**
 * Provides verified textbook diagram metadata, interactive tap-to-learn 3D object hotspots,
 * and strictly chapter-grounded 3-question quick quizzes right after each 3D video ends.
 */
object Ai3dConceptKnowledge {

    fun getDiagramFormulaRibbon(concept: Scene3DConcept): Pair<String, List<String>> = when (concept) {
        Scene3DConcept.ATOM -> "અણુ = પ્રોટોન(+) + ન્યુટ્રોન + ઇલેક્ટ્રોન(-)" to listOf("કેન્દ્રક", "કક્ષા", "ઇલેક્ટ્રોન")
        Scene3DConcept.CELL -> "કોષ → પેશી → અંગ → અંગતંત્ર" to listOf("કોષપટલ", "કોષરસ", "કોષકેન્દ્ર")
        Scene3DConcept.HEART -> "શુદ્ધ રુધિર (ધમની) ⇄ અશુદ્ધ રુધિર (શિરા)" to listOf("કર્ણક", "ક્ષેપક", "પરિભ્રમણ")
        Scene3DConcept.PLANT_PHOTOSYNTHESIS -> "6CO₂ + 6H₂O + સૂર્યપ્રકાશ → ગ્લુકોઝ + O₂" to listOf("સૂર્યપ્રકાશ", "હરિતદ્રવ્ય", "ઓક્સિજન")
        Scene3DConcept.CIRCUIT_ELECTRICITY -> "ઓહ્મનો નિયમ: V = I × R" to listOf("બેટરી", "પ્રવાહ (I)", "બલ્બ/અવરોધ")
        Scene3DConcept.OPTICS_PRISM -> "શ્વેત પ્રકાશ → જાનીવાલીપીનારા (7 રંગ)" to listOf("આપાત કિરણ", "વક્રીભવન", "વર્ણપટ")
        Scene3DConcept.PYTHAGORAS_MATH -> "કર્ણ² = બાજુ₁² + બાજુ₂² (a² + b² = c²)" to listOf("પાયો (a)", "વેધ (b)", "કર્ણ (c)")
        Scene3DConcept.GEOMETRY_3D -> "ઘન = a³ • ગોલક = 4/3 πr³ • નળાકાર = πr²h" to listOf("ક્ષેત્રફળ", "ઘનફળ", "સપાટી")
        Scene3DConcept.GRAPH_ALGEBRA -> "રેખા સમીકરણ: y = mx + c" to listOf("X-અક્ષ", "Y-અક્ષ", "છેદબિંદુ")
        Scene3DConcept.EARTH_GLOBE -> "પૃથ્વી પરિભ્રમણ: 24 કલાક = 1 દિવસ" to listOf("અક્ષાંશ", "રેખાંશ", "આબોહવા")
        Scene3DConcept.MOUNTAIN_RIVER -> "બાષ્પીભવન → વાદળ → વરસાદ → નદી" to listOf("બાષ્પીભવન", "ઘનીભવન", "વરસાદ")
        Scene3DConcept.HERITAGE_MONUMENT -> "સાંસ્કૃતિક વારસો = સ્થાપત્ય + ઇતિહાસ + કલા" to listOf("સ્થાપત્ય", "ઇતિહાસ", "જતન")
        Scene3DConcept.BOOK_STORY -> "વાંચન → સમજ → અભિવ્યક્તિ" to listOf("મુખ્ય ભાવ", "પાત્રો", "બોધ")
    }

    fun getHotspotsForConcept(concept: Scene3DConcept): List<ConceptHotspot> = when (concept) {
        Scene3DConcept.ATOM -> listOf(
            ConceptHotspot("nuc", "કેન્દ્રક (Nucleus)", "અણુના કેન્દ્રમાં પ્રોટોન (+) અને ન્યુટ્રોન રહેલા છે.", 0.50f, 0.48f),
            ConceptHotspot("ele", "ઇલેક્ટ્રોન", "ઋણ વીજભારિત ઇલેક્ટ્રોન નિશ્ચિત કક્ષામાં ફરે છે.", 0.22f, 0.36f),
            ConceptHotspot("orb", "કક્ષા (Shell)", "જુદી જુદી ઊર્જા સ્તર ધરાવતી ગોળાકાર ભ્રમણકક્ષા.", 0.78f, 0.60f)
        )
        Scene3DConcept.CELL -> listOf(
            ConceptHotspot("mem", "કોષપટલ", "પદાર્થોની અવરજવરનું નિયંત્રણ કરતું બહારનું આવરણ.", 0.22f, 0.42f),
            ConceptHotspot("cn", "કોષકેન્દ્ર", "કોષની તમામ ક્રિયાઓનું નિયંત્રણ કેન્દ્ર.", 0.50f, 0.48f),
            ConceptHotspot("cyt", "કોષરસ", "અંગિકાઓ ધરાવતું જેલી જેવું પ્રવાહી માધ્યમ.", 0.78f, 0.58f)
        )
        Scene3DConcept.HEART -> listOf(
            ConceptHotspot("art", "ધમની", "હૃદયમાંથી શુદ્ધ રુધિર શરીરના અંગો તરફ લઈ જાય છે.", 0.25f, 0.38f),
            ConceptHotspot("cha", "કર્ણક-ક્ષેપક", "હૃદયના 4 ખંડ રુધિરને સતત પંપ કરે છે.", 0.52f, 0.50f),
            ConceptHotspot("vei", "શિરા", "અંગોમાંથી અશુદ્ધ રુધિર હૃદય તરફ પરત લાવે છે.", 0.77f, 0.44f)
        )
        Scene3DConcept.PLANT_PHOTOSYNTHESIS -> listOf(
            ConceptHotspot("sun", "સૂર્યપ્રકાશ", "પ્રકાશસંશ્લેષણ માટે મુખ્ય ઊર્જાનો સ્ત્રોત.", 0.22f, 0.32f),
            ConceptHotspot("chl", "હરિતદ્રવ્ય", "પાંદડામાં રહેલું લીલું રંજકદ્રવ્ય જે ખોરાક બનાવે છે.", 0.50f, 0.48f),
            ConceptHotspot("o2", "ઓક્સિજન (O₂)", "આ પ્રક્રિયામાં વાતાવરણમાં શુદ્ધ ઓક્સિજન મુક્ત થાય છે.", 0.78f, 0.38f)
        )
        Scene3DConcept.CIRCUIT_ELECTRICITY -> listOf(
            ConceptHotspot("bat", "બેટરી", "પરિપથમાં વિદ્યુત સ્થિતિમાનનો તફાવત પૂરો પાડે છે.", 0.22f, 0.55f),
            ConceptHotspot("sw", "કળ (Switch)", "વિદ્યુત પ્રવાહને ચાલુ કે બંધ કરવાનું સાધન.", 0.50f, 0.36f),
            ConceptHotspot("blb", "બલ્બ/અવરોધ", "વિદ્યુત ઊર્જાનું પ્રકાશ ઊર્જામાં રૂપાંતર કરે છે.", 0.78f, 0.52f)
        )
        Scene3DConcept.OPTICS_PRISM -> listOf(
            ConceptHotspot("in", "આપાત કિરણ", "પ્રિઝમની સપાટી પર પડતું શ્વેત પ્રકાશનું કિરણ.", 0.20f, 0.46f),
            ConceptHotspot("pr", "કાચનો પ્રિઝમ", "પ્રકાશના કિરણનું બે વખત વક્રીભવન કરે છે.", 0.50f, 0.48f),
            ConceptHotspot("sp", "વર્ણપટ (7 રંગ)", "શ્વેત પ્રકાશ 7 રંગો (જાનીવાલીપીનારા) માં વિભાજિત થાય છે.", 0.80f, 0.52f)
        )
        Scene3DConcept.PYTHAGORAS_MATH -> listOf(
            ConceptHotspot("a", "પાયો (a)", "કાટકોણ ત્રિકોણની આડી બાજુ.", 0.38f, 0.62f),
            ConceptHotspot("b", "વેધ (b)", "કાટખૂણે ઊભી રહેલી બાજુ.", 0.24f, 0.44f),
            ConceptHotspot("c", "કર્ણ (c)", "કાટખૂણાની સામેની સૌથી મોટી બાજુ (c² = a² + b²).", 0.68f, 0.42f)
        )
        Scene3DConcept.GEOMETRY_3D -> listOf(
            ConceptHotspot("cube", "ઘન (Cube)", "6 સમાન ચોરસ સપાટી ધરાવતો 3D આકાર (a³).", 0.24f, 0.46f),
            ConceptHotspot("sph", "ગોલક (Sphere)", "બધા બિંદુઓ કેન્દ્રથી સમાન અંતરે હોય તેવો 3D આકાર.", 0.52f, 0.42f),
            ConceptHotspot("cyl", "નળાકાર (Cylinder)", "2 વર્તુળાકાર પાયા અને વક્ર સપાટી (πr²h).", 0.78f, 0.50f)
        )
        Scene3DConcept.GRAPH_ALGEBRA -> listOf(
            ConceptHotspot("x", "X-અક્ષ", "આલેખ પરની આડી સંખ્યારેખા.", 0.76f, 0.58f),
            ConceptHotspot("y", "Y-અક્ષ", "આલેખ પરની ઊભી સંખ્યારેખા.", 0.26f, 0.36f),
            ConceptHotspot("slp", "ઢાળ (m)", "રેખા કેટલી ઢળતી છે તે દર્શાવે છે (y = mx + c).", 0.52f, 0.46f)
        )
        Scene3DConcept.EARTH_GLOBE -> listOf(
            ConceptHotspot("eq", "વિષુવવૃત્ત", "પૃથ્વીને બે સરખા ગોળાર્ધમાં વહેંચતી 0° રેખા.", 0.50f, 0.50f),
            ConceptHotspot("pol", "ધ્રુવ પ્રદેશ", "ઉત્તર અને દક્ષિણ ધ્રુવ પર સૌથી ઠંડી આબોહવા.", 0.50f, 0.32f),
            ConceptHotspot("ax", "પૃથ્વીની ધરી", "23.5° નમેલી ધરી જે ઋતુઓનું નિર્માણ કરે છે.", 0.76f, 0.40f)
        )
        Scene3DConcept.MOUNTAIN_RIVER -> listOf(
            ConceptHotspot("mt", "પર્વત", "વરસાદી વાદળોને રોકી વરસાદ લાવવામાં મદદ કરે છે.", 0.28f, 0.38f),
            ConceptHotspot("cl", "વાદળ", "બાષ્પના ઘનીભવનથી બને છે અને વરસાદ વરસાવે છે.", 0.62f, 0.32f),
            ConceptHotspot("rv", "નદી", "પર્વતમાંથી નીકળી ખેતી અને પીવા માટે પાણી આપે છે.", 0.72f, 0.60f)
        )
        Scene3DConcept.HERITAGE_MONUMENT -> listOf(
            ConceptHotspot("dm", "ગુંબજ અને કમાન", "પ્રાચીન સ્થાપત્ય કલાનું અદ્ભુત ઉદાહરણ.", 0.50f, 0.36f),
            ConceptHotspot("pl", "સ્તંભ અને કોતરણી", "ભારતીય કારીગરોની બારીક શિલ્પકલા દર્શાવે છે.", 0.24f, 0.52f),
            ConceptHotspot("pr", "વારસાનું જતન", "ઐતિહાસિક સ્થળોની સ્વચ્છતા આપણી ફરજ છે.", 0.78f, 0.54f)
        )
        Scene3DConcept.BOOK_STORY -> listOf(
            ConceptHotspot("th", "મુખ્ય વિષય", "પાઠ કે કાવ્યનો કેન્દ્રવર્તી સંદેશ.", 0.26f, 0.42f),
            ConceptHotspot("ch", "પાત્રો/કવિ", "ઘટનાને જીવંત બનાવતા મુખ્ય પાત્રો અથવા રચનાકાર.", 0.52f, 0.50f),
            ConceptHotspot("mr", "બોધપાઠ", "આપણા રોજિંદા જીવનમાં ઉતારવા જેવો મૂલ્યવાન બોધ.", 0.78f, 0.42f)
        )
    }

    /**
     * Generates 3 strictly verified Gujarati quick-check questions grounded directly
     * in the scenes, board bullets, and checklist items of the played Ai3dLessonPlan.
     */
    fun buildPostVideoQuickQuiz(plan: Ai3dLessonPlan): List<Ai3dQuickQuizQuestion> {
        val primaryConcept = Scene3DConcept.entries.firstOrNull { it.name == plan.primaryConcept }
            ?: Scene3DConcept.BOOK_STORY
        val allSceneBullets = plan.scenes
            .map { it.boardBullet.trim() }
            .filter { it.length >= 6 }
            .distinct()
        val checklist = plan.scenes.lastOrNull()?.checklistItems
            ?.map { it.trim() }
            ?.filter { it.length >= 4 }
            ?.distinct()
            .orEmpty()
        val combinedFacts = (checklist + allSceneBullets).distinct()

        val questions = mutableListOf<Ai3dQuickQuizQuestion>()

        // Q1: Core textbook point from the lesson
        val q1Correct = combinedFacts.firstOrNull()
            ?: "${plan.chapterTitle} નો મુખ્ય અભ્યાસ મુદ્દો"
        val q1Distractors = listOf(
            "આ મુદ્દો પાઠ્યપુસ્તક સાથે સંબંધિત નથી",
            "આ વિષયમાં કોઈ નિયમ કે સિદ્ધાંત હોતો નથી",
            "આ પ્રકરણ ફક્ત રમતગમત માટે જ છે"
        )
        val q1Options = (listOf(q1Correct) + q1Distractors).sortedBy { it.hashCode() xor 17 }
        questions.add(
            Ai3dQuickQuizQuestion(
                index = 0,
                questionGujarati = "'${plan.chapterTitle}' પ્રકરણનો સાચો મુખ્ય મુદ્દો કયો છે?",
                options = q1Options,
                correctIndex = q1Options.indexOf(q1Correct).coerceAtLeast(0),
                explanationGujarati = "પાઠ્યપુસ્તક મુજબ: $q1Correct"
            )
        )

        // Q2: Visual 3D concept matched to this chapter
        val otherConcepts = Scene3DConcept.entries
            .filter { it != primaryConcept }
            .shuffled(kotlin.random.Random(plan.chapterId.hashCode()))
            .take(3)
            .map { it.gujaratiTitle }
        val q2Correct = primaryConcept.gujaratiTitle
        val q2Options = (listOf(q2Correct) + otherConcepts).sortedBy { it.hashCode() xor 31 }
        questions.add(
            Ai3dQuickQuizQuestion(
                index = 1,
                questionGujarati = "આ '${plan.subjectName}' પાઠ માટે કયું 3D મોડેલ સૌથી યોગ્ય છે?",
                options = q2Options,
                correctIndex = q2Options.indexOf(q2Correct).coerceAtLeast(0),
                explanationGujarati = "'${plan.chapterTitle}' માટે '${primaryConcept.gujaratiTitle}' (${primaryConcept.categoryTag}) મોડેલ વપરાયું છે."
            )
        )

        // Q3: Formula / Second verified takeaway point
        val (formula, flowSteps) = getDiagramFormulaRibbon(primaryConcept)
        val q3Correct = combinedFacts.getOrNull(1) ?: formula
        val q3DistractorFact = combinedFacts.getOrNull(2)?.let { "માત્ર અંતિમ પગલું: $it" }
        val q3Distractors = listOfNotNull(
            q3DistractorFact?.takeIf { it != q3Correct && it.length > 10 },
            "વિડિયોમાં દર્શાવેલ આ ક્રમ ઊંધો છે",
            "આ મુદ્દો ફક્ત અન્ય ધોરણ માટે છે",
            "આમાંથી કોઈ પણ નહીં"
        ).distinct().take(3)
        val q3Options = (listOf(q3Correct) + q3Distractors).sortedBy { it.hashCode() xor 53 }
        questions.add(
            Ai3dQuickQuizQuestion(
                index = 2,
                questionGujarati = "પાઠના 'યાદ રાખજો!' મુજબ કયું વિધાન સાચું છે?",
                options = q3Options,
                correctIndex = q3Options.indexOf(q3Correct).coerceAtLeast(0),
                explanationGujarati = "યાદ રાખો: ${flowSteps.joinToString(" → ")} • $formula"
            )
        )

        return questions
    }

    /**
     * Generates a chapter-end full MCQ test (up to 10 questions) tied directly to every episode,
     * topic, key point, formula, and 3D concept taught in the Full-Chapter Course.
     */
    fun buildFullChapterMcqTest(course: FullChapterCoursePlan): List<Ai3dQuickQuizQuestion> {
        val result = mutableListOf<Ai3dQuickQuizQuestion>()
        val usedCorrect = mutableSetOf<String>()

        val allPoolFacts = course.episodes
            .flatMap { ep ->
                val list = ep.lessonPlan.scenes.flatMap { sc ->
                    sc.checklistItems + listOf(sc.boardBullet)
                }
                list
            }
            .map { it.trim() }
            .filter { it.length in 8..95 }
            .distinct()

        course.episodes.forEachIndexed { eIdx, ep ->
            if (result.size >= 10) return@forEachIndexed
            val concept = Scene3DConcept.entries.firstOrNull { it.name == ep.lessonPlan.primaryConcept }
                ?: Scene3DConcept.BOOK_STORY
            val (formula, steps) = getDiagramFormulaRibbon(concept)

            val candidateCorrect = (
                ep.lessonPlan.scenes.flatMap { it.checklistItems } +
                    listOf(ep.summaryGujarati) +
                    ep.lessonPlan.scenes.map { it.boardBullet }
                )
                .map { it.trim() }
                .firstOrNull { it.length in 8..95 && it !in usedCorrect }
                ?: formula

            usedCorrect.add(candidateCorrect)
            val distractorsFromOther = allPoolFacts
                .filter { it != candidateCorrect && it !in usedCorrect && !it.contains(candidateCorrect.take(12)) }
                .shuffled(kotlin.random.Random(course.courseKey.hashCode() + eIdx * 13))
                .take(3)

            val fallbackDistractors = listOf(
                "આ મુદ્દો '${course.chapterTitle}' પ્રકરણમાં આવતો નથી",
                "આ નિયમ ફક્ત વિપરીત પરિસ્થિતિમાં જ લાગુ પડે છે",
                "આપેલમાંથી કોઈ પણ વિધાન સાચું નથી"
            )
            val distractors = (distractorsFromOther + fallbackDistractors)
                .filter { it != candidateCorrect }
                .distinct()
                .take(3)

            val options = (listOf(candidateCorrect) + distractors)
                .sortedBy { it.hashCode() xor (eIdx * 29 + 11) }

            val qText = if (eIdx == 0) {
                "'${course.chapterTitle}' પ્રકરણની પ્રસ્તાવના મુજબ સાચો મુદ્દો કયો છે?"
            } else {
                "ભાગ ${ep.episodeIndex + 1} ('${ep.titleGujarati}') મુજબ કયો મુદ્દો સાચો છે?"
            }

            result.add(
                Ai3dQuickQuizQuestion(
                    index = result.size,
                    questionGujarati = qText,
                    options = options,
                    correctIndex = options.indexOf(candidateCorrect).coerceAtLeast(0),
                    explanationGujarati = "${ep.titleGujarati}: $candidateCorrect • (${steps.joinToString(" → ")})"
                )
            )
        }

        // Always ensure at least 3 questions even on ultra-short chapters
        if (result.size < 3 && course.episodes.isNotEmpty()) {
            val extra = buildPostVideoQuickQuiz(course.episodes.first().lessonPlan)
            extra.forEach { q ->
                if (result.size < 6 && result.none { it.questionGujarati == q.questionGujarati }) {
                    result.add(q.copy(index = result.size))
                }
            }
        }
        return result
    }
}
