package com.example.data.model

/**
 * Data models and repository for Gujarati Medium Study Materials.
 * Categorized by subject: Maths, Science, Social Science, Gujarati, English, Sanskrit, Hindi, etc.
 */

enum class MaterialCategory(
    val id: String,
    val gujaratiLabel: String,
    val iconName: String,
    val description: String
) {
    ALL("all", "બધા સાહિત્ય", "menu_book", "તમામ સામગ્રી"),
    FORMULAS_RULES("formulas", "સૂત્રો & નિયમો", "functions", "ગણિતના સૂત્રો, વિજ્ઞાનના સમીકરણો અને મહત્વની તારીખો-નિયમો"),
    TEXTBOOK_PDF("textbook_pdf", "પાઠ્યપુસ્તક PDF", "picture_as_pdf", "પ્રકરણવાર GSEB પાઠ્યપુસ્તક PDF અને સંપૂર્ણ સારાંશ"),
    THEORY_NOTES("theory", "પ્રકરણવાર નોંધ", "description", "વિષયવસ્તુની સરળ અને સંક્ષિપ્ત સમજૂતી"),
    IMP_QUESTIONS("imp_questions", "IMP પ્રશ્નોત્તરો", "star", "બોર્ડ & વાર્ષિક પરીક્ષા માટેના મહત્વપૂર્ણ પ્રશ્નોત્તર"),
    QUICK_REVISION("quick_revision", "ક્વિક રિવિઝન", "bolt", "પરીક્ષાના આગળના દિવસે પુનરાવર્તન માટેના પોઈન્ટ્સ"),
    DIAGRAMS_MAPS("diagrams_maps", "આકૃતિઓ & નકશા", "map", "વિજ્ઞાનની નામનિર્દેશિત આકૃતિઓ અને સા.વિ.ના નકશા"),
    SWADHYAY_SOLUTIONS("swadhyay", "સ્વાધ્યાય સોલ્યુશન", "task_alt", "પાઠ્યપુસ્તકના સ્વાધ્યાયના આદર્શ જવાબો")
}

enum class MaterialDifficulty(val label: String, val colorHex: String) {
    EASY("સરળ", "#16A34A"),
    MEDIUM("સામાન્ય", "#D97706"),
    HARD("કઠિન", "#DC2626")
}

data class GujaratiStudyMaterialItem(
    val id: String,
    val subjectId: String,
    val subjectName: String,
    val standard: String = "ધોરણ ૧૦",
    val category: MaterialCategory,
    val chapterNumber: Int,
    val chapterTitle: String,
    val title: String,
    val subtitle: String,
    val content: String,
    val keyFormulas: List<String> = emptyList(),
    val keyPoints: List<String> = emptyList(),
    val marksWeightage: Int? = null,
    val tags: List<String> = emptyList(),
    val difficulty: MaterialDifficulty = MaterialDifficulty.MEDIUM,
    val readTimeMinutes: Int = 3,
    val isBoardExamImp: Boolean = true
)

data class SubjectMaterialInfo(
    val subjectId: String,
    val subjectName: String,
    val gujaratiName: String,
    val englishName: String,
    val iconName: String,
    val colorHex: String,
    val badgeText: String,
    val totalChapters: Int
)

object GujaratiStudyMaterialRepository {

    val availableSubjects = listOf(
        SubjectMaterialInfo(
            subjectId = "math",
            subjectName = "ગણિત (Mathematics)",
            gujaratiName = "ગણિત",
            englishName = "Mathematics",
            iconName = "functions",
            colorHex = "#FF5722",
            badgeText = "સૂત્રો & પ્રમેય 📐",
            totalChapters = 14
        ),
        SubjectMaterialInfo(
            subjectId = "science",
            subjectName = "વિજ્ઞાન અને ટેકનોલોજી",
            gujaratiName = "વિજ્ઞાન",
            englishName = "Science",
            iconName = "science",
            colorHex = "#059669",
            badgeText = "આકૃતિ & પ્રયોગો 🔬",
            totalChapters = 13
        ),
        SubjectMaterialInfo(
            subjectId = "social_science",
            subjectName = "સામાજિક વિજ્ઞાન (Social Science)",
            gujaratiName = "સામાજિક વિજ્ઞાન",
            englishName = "Social Science",
            iconName = "public",
            colorHex = "#D97706",
            badgeText = "નકશા & વારસો 🗺️",
            totalChapters = 16
        ),
        SubjectMaterialInfo(
            subjectId = "gujarati",
            subjectName = "ગુજરાતી (પ્રથમ ભાષા)",
            gujaratiName = "ગુજરાતી",
            englishName = "Gujarati",
            iconName = "menu_book",
            colorHex = "#E11D48",
            badgeText = "વ્યાકરણ & સાહિત્ય 📖",
            totalChapters = 16
        ),
        SubjectMaterialInfo(
            subjectId = "english",
            subjectName = "અંગ્રેજી (Second Language)",
            gujaratiName = "અંગ્રેજી",
            englishName = "English",
            iconName = "translate",
            colorHex = "#7C3AED",
            badgeText = "Grammar & Essays ✍️",
            totalChapters = 10
        ),
        SubjectMaterialInfo(
            subjectId = "sanskrit",
            subjectName = "સંસ્કૃત (Sanskrit)",
            gujaratiName = "સંસ્કૃત",
            englishName = "Sanskrit",
            iconName = "auto_stories",
            colorHex = "#CA8A04",
            badgeText = "શ્લોક & વિભક્તિ 🕉️",
            totalChapters = 12
        ),
        SubjectMaterialInfo(
            subjectId = "hindi",
            subjectName = "હિન્દી (દ્વિતીય ભાષા)",
            gujaratiName = "હિન્દી",
            englishName = "Hindi",
            iconName = "record_voice_over",
            colorHex = "#2563EB",
            badgeText = "મુહાવરે & વ્યાકરણ 🇮🇳",
            totalChapters = 12
        )
    )

    val masterStudyMaterials: List<GujaratiStudyMaterialItem> = listOf(
        // ==========================================
        // ગણિત (MATHEMATICS) STUDY MATERIALS
        // ==========================================
        GujaratiStudyMaterialItem(
            id = "mat_01_formula_reals",
            subjectId = "math",
            subjectName = "ગણિત (Mathematics)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.FORMULAS_RULES,
            chapterNumber = 1,
            chapterTitle = "પ્રકરણ ૧: વાસ્તવિક સંખ્યાઓ",
            title = "અંકગણિતનું મૂળભૂત પ્રમેય અને લસાઅ-ગુસાઅ સંબંધ",
            subtitle = "પ્રકરણ ૧ • મહત્વપૂર્ણ સૂત્રો અને દાખલા માટેની ચાવી",
            content = """દરેક વિભાજ્ય સંખ્યાને તેના અવિભાજ્ય અવયવોના ગુણાકાર તરીકે અનન્ય રીતે દર્શાવી શકાય છે.

મહત્વનું સૂત્ર:
કોઈપણ બે ધન પૂર્ણાંકો a અને b માટે:
ગુસાઅ(a, b) × લસાઅ(a, b) = a × b

આ સૂત્ર પરથી:
૧. લસાઅ(a, b) = (a × b) / ગુસાઅ(a, b)
૨. ગુસાઅ(a, b) = (a × b) / લસાઅ(a, b)

અસંમેયતાની શરતો:
- જો p અવિભાજ્ય સંખ્યા હોય, તો √p હંમેશા અસંમેય સંખ્યા બને (જેમ કે √૨, √૩, √૫).
- સંમેય સંખ્યા + અસંમેય સંખ્યા = અસંમેય સંખ્યા (દા.ત. ૫ - √૩ અસંમેય છે).""",
            keyFormulas = listOf(
                "ગુસાઅ(a, b) × લસાઅ(a, b) = a × b",
                "લસાઅ(a, b) = (a × b) ÷ ગુસાઅ(a, b)",
                "p અવિભાજ્ય ⟹ √p અસંમેય સંખ્યા"
            ),
            keyPoints = listOf(
                "અવિભાજ્ય અવયવ પદ્ધતિથી ગુસાઅ = સામાન્ય અવિભાજ્ય અવયવોની નાનામાં નાની ઘાતનો ગુણાકાર",
                "લસાઅ = તમામ અવિભાજ્ય અવયવોની મોટામાં મોટી ઘાતનો ગુણાકાર",
                "ત્રણ સંખ્યાઓ (a, b, c) માટે ગુસાઅ × લસાઅ = a × b × c નિયમ લાગુ પડતો નથી"
            ),
            marksWeightage = 2,
            tags = listOf("સૂત્ર સંગ્રહ", "બોર્ડ ૨૦૨૬", "૨ ગુણ", "મોસ્ટ IMP"),
            difficulty = MaterialDifficulty.EASY,
            readTimeMinutes = 3,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "mat_02_imp_poly_zeros",
            subjectId = "math",
            subjectName = "ગણિત (Mathematics)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.IMP_QUESTIONS,
            chapterNumber = 2,
            chapterTitle = "પ્રકરણ ૨: બહુપદીઓ",
            title = "દ્વિઘાત બહુપદીના શૂન્યો અને સહગુણકો વચ્ચેનો સંબંધ",
            subtitle = "પ્રકરણ ૨ • વારંવાર પૂછાતો ૨ થી ૩ ગુણનો પ્રશ્ન",
            content = """પ્રશ્ન: દ્વિઘાત બહુપદી p(x) = ax² + bx + c (a ≠ 0) ના શૂન્યો α અને β હોય, તો શૂન્યો અને સહગુણકો વચ્ચેનો સંબંધ તારવો અને ચકાસો.

ઉકેલ અને નિયમ:
જો α અને β બહુપદી p(x) ના શૂન્યો હોય, તો:
૧. શૂન્યોનો સરવાળો (α + β) = -b/a = -(x નો સહગુણક) / (x² નો સહગુણક)
૨. શૂન્યોનો ગુણાકાર (α × β) = c/a = અચળ પદ / (x² નો સહગુણક)

ઉદાહરણ: p(x) = x² + 7x + 10 ના શૂન્યો શોધો અને સંબંધ ચકાસો.
x² + 5x + 2x + 10 = 0
x(x + 5) + 2(x + 5) = 0
(x + 5)(x + 2) = 0 ⟹ શૂન્યો: α = -5, β = -2
સરવાળો: α + β = (-5) + (-2) = -7 = -(7)/1 = -b/a (સત્ય છે)
ગુણાકાર: α × β = (-5) × (-2) = 10 = 10/1 = c/a (સત્ય છે)""",
            keyFormulas = listOf(
                "α + β = -b/a",
                "α × β = c/a",
                "દ્વિઘાત બહુપદી: k [x² - (α + β)x + αβ]"
            ),
            keyPoints = listOf(
                "સુરેખ બહુપદીને વધુમાં વધુ ૧ શૂન્ય હોય",
                "દ્વિઘાત બહુપદીને વધુમાં વધુ ૨ શૂન્યો હોય",
                "ત્રિઘાત બહુપદીને વધુમાં વધુ ૩ શૂન્યો હોય",
                "આલેખ x-અક્ષને જેટલા બિંદુમાં છેદે તેટલા શૂન્યો મળે"
            ),
            marksWeightage = 3,
            tags = listOf("બોર્ડ IMP", "૩ ગુણ", "બહુપદી", "દાખલા"),
            difficulty = MaterialDifficulty.MEDIUM,
            readTimeMinutes = 4,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "mat_03_theorems_triangles",
            subjectId = "math",
            subjectName = "ગણિત (Mathematics)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.IMP_QUESTIONS,
            chapterNumber = 6,
            chapterTitle = "પ્રકરણ ૬: ત્રિકોણ",
            title = "સમપ્રમાણતાનું મૂળભૂત પ્રમેય (થેલ્સનું પ્રમેય) - પ્રમેય ૬.૧",
            subtitle = "પ્રકરણ ૬ • વિભાગ D માં ૧૦૦% પૂછાવાની શક્યતા ધરાવતો ૪ ગુણનો પ્રમેય",
            content = """પ્રતિજ્ઞા:
જો ત્રિકોણની કોઈ એક બાજુને સમાંતર દોરેલી રેખા બાકીની બે બાજુઓને ભિન્ન બિંદુઓમાં છેદે, તો તે બાજુઓ પર કપાતા રેખાખંડો તે બાજુઓનું સમપ્રમાણમાં વિભાજન કરે છે.

પક્ષ:
ΔABC માં બાજુ BC ને સમાંતર રેખા બાકીની બે બાજુઓ AB અને AC ને અનુક્રમે D અને E માં છેદે છે.

સાધ્ય:
AD / DB = AE / EC

સાબિતી:
૧. B અને E ને જોડો તથા C અને D ને જોડો.
૨. DM ⊥ AC અને EN ⊥ AB દોરો.
૩. ત્રિકોણનું ક્ષેત્રફળ = ૧/૨ × પાયો × વેધ
   ક્ષેત્રફળ(ΔADE) = ૧/૨ × AD × EN
   ક્ષેત્રફળ(ΔBDE) = ૧/૨ × DB × EN
   તેથી, ક્ષેત્રફળ(ΔADE) / ક્ષેત્રફળ(ΔBDE) = AD / DB  --- (૧)
૪. તેવી જ રીતે:
   ક્ષેત્રફળ(ΔADE) = ૧/૨ × AE × DM
   ક્ષેત્રફળ(ΔDEC) = ૧/૨ × EC × DM
   તેથી, ક્ષેત્રફળ(ΔADE) / ક્ષેત્રફળ(ΔDEC) = AE / EC  --- (૨)
૫. ΔBDE અને ΔDEC એક જ પાયા DE પર અને સમાંતર રેખાઓ BC અને DE વચ્ચે આવેલા હોવાથી:
   ક્ષેત્રફળ(ΔBDE) = ક્ષેત્રફળ(ΔDEC) --- (૩)
૬. પરિણામ (૧), (૨) અને (૩) પરથી:
   AD / DB = AE / EC (સાબિત થાય છે).""",
            keyFormulas = listOf(
                "AD / DB = AE / EC (થેલ્સનું પ્રમેય)",
                "ત્રિકોણનું ક્ષેત્રફળ = ૧/૨ × પાયો × વેધ",
                "પાયથાગોરસ પ્રમેય: AC² = AB² + BC²"
            ),
            keyPoints = listOf(
                "આકૃતિ પેન્સિલ અને ફૂટપટ્ટી વડે ચોક્કસ નામનિર્દેશન સાથે દોરવી",
                "પક્ષ, સાધ્ય અને સાબિતીના મુદ્દા સ્પષ્ટ અલગ પાડવા",
                "એક જ પાયા પર આવેલા બે ત્રિકોણના ક્ષેત્રફળ સમાન હોય છે તે કારણ દર્શાવવું ફરજિયાત છે"
            ),
            marksWeightage = 4,
            tags = listOf("પ્રમેય", "૪ ગુણ", "મોસ્ટ IMP", "બોર્ડ ૧૦૦%"),
            difficulty = MaterialDifficulty.HARD,
            readTimeMinutes = 5,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "mat_04_formula_trig",
            subjectId = "math",
            subjectName = "ગણિત (Mathematics)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.FORMULAS_RULES,
            chapterNumber = 8,
            chapterTitle = "પ્રકરણ ૮: ત્રિકોણમિતિનો પરિચય",
            title = "ત્રિકોણમિતિય ગુણોત્તરો, વિશિષ્ટ મૂલ્યો અને નિત્યસમો",
            subtitle = "પ્રકરણ ૮ • હેતુલક્ષી અને દાખલા ગણવા માટેનું સંપૂર્ણ ચાર્ટ",
            content = """કાટકોણ ત્રિકોણ ABC (∠B = 90°) માટે ત્રિકોણમિતિય ગુણોત્તરો:
- sin A = સામેની બાજુ / કર્ણ = BC / AC
- cos A = પાસેની બાજુ / કર્ણ = AB / AC
- tan A = સામેની બાજુ / પાસેની બાજુ = sin A / cos A = BC / AB
- cot A = 1 / tan A = પાસેની બાજુ / સામેની બાજુ
- sec A = 1 / cos A = કર્ણ / પાસેની બાજુ
- cosec A = 1 / sin A = કર્ણ / સામેની બાજુ

ત્રણ સુવર્ણ નિત્યસમો:
૧. sin²θ + cos²θ = 1 ⟹ sin²θ = 1 - cos²θ અને cos²θ = 1 - sin²θ
૨. 1 + tan²θ = sec²θ ⟹ sec²θ - tan²θ = 1
૩. 1 + cot²θ = cosec²θ ⟹ cosec²θ - cot²θ = 1

મૂલ્યોનું કોષ્ટક (૦°, ૩૦°, ૪૫°, ૬૦°, ૯૦°):
- sin: 0, 1/2, 1/√2, √3/2, 1
- cos: 1, √3/2, 1/√2, 1/2, 0
- tan: 0, 1/√3, 1, √3, અવ્યાખ્યાયિત""",
            keyFormulas = listOf(
                "sin²θ + cos²θ = 1",
                "1 + tan²θ = sec²θ",
                "1 + cot²θ = cosec²θ",
                "tan θ = sin θ / cos θ"
            ),
            keyPoints = listOf(
                "sin 45° = cos 45° = 1/√2",
                "tan 45° = cot 45° = 1",
                "sin અને cos ની કિંમત ક્યારેય ૧ થી મોટી હોતી નથી",
                "sec²θ - tan²θ = 1 નો ઉપયોગ સાબિતીમાં વારંવાર થાય છે"
            ),
            marksWeightage = 3,
            tags = listOf("સૂત્ર સંગ્રહ", "ત્રિકોણમિતિ", "બોર્ડ ૨૦૨૬", "IMP"),
            difficulty = MaterialDifficulty.MEDIUM,
            readTimeMinutes = 4,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "mat_05_imp_stats_formulas",
            subjectId = "math",
            subjectName = "ગણિત (Mathematics)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.FORMULAS_RULES,
            chapterNumber = 13,
            chapterTitle = "પ્રકરણ ૧૩: આંકડાશાસ્ત્ર",
            title = "મધ્યક, મધ્યસ્થ અને બહુલક ગણવાના સુવર્ણ સૂત્રો",
            subtitle = "પ્રકરણ ૧૩ • વિભાગ D માં ૪ ગુણ મેળવવા માટેનું અનિવાર્ય સાહિત્ય",
            content = """૧. મધ્યક (Mean - x̄) ના સૂત્રો:
- પ્રત્યક્ષ રીત: x̄ = Σ(fi × xi) / Σfi
- ધારેલા મધ્યકની રીત: x̄ = a + [Σ(fi × di) / Σfi]  (જ્યાં di = xi - a)
- પદ વિચલનની રીત (સૌથી સરળ): x̄ = a + [Σ(fi × ui) / Σfi] × h  (જ્યાં ui = (xi - a) / h)

૨. બહુલક (Mode - Z) નું સૂત્ર:
Z = l + [ (f1 - f0) / (2f1 - f0 - f2) ] × h
જ્યાં:
- l = બહુલકીય વર્ગની અધઃસીમા
- f1 = બહુલકીય વર્ગની આવૃત્તિ (સૌથી મોટી)
- f0 = બહુલકીય વર્ગના આગળના વર્ગની આવૃત્તિ
- f2 = બહુલકીય વર્ગના પાછળના વર્ગની આવૃત્તિ
- h = વર્ગલંબાઈ

૩. મધ્યસ્થ (Median - M) નું સૂત્ર:
M = l + [ (n/2 - cf) / f ] × h
જ્યાં cf = મધ્યસ્થ વર્ગના આગળના વર્ગની સંચયી આવૃત્તિ

૪. અનુભાવિક સંબંધ:
Z = 3M - 2x̄  (બહુલક = ૩ × મધ્યસ્થ - ૨ × મધ્યક)""",
            keyFormulas = listOf(
                "x̄ = a + (Σfi ui / Σfi) × h",
                "Z = l + [(f1 - f0) / (2f1 - f0 - f2)] × h",
                "M = l + [(n/2 - cf) / f] × h",
                "Z = 3M - 2x̄ (અનુભાવિક સૂત્ર)"
            ),
            keyPoints = listOf(
                "પદ વિચલનની રીતમાં ગુણાકાર ખૂબ નાનો થઈ જાય છે, ભૂલ થવાની શક્યતા ઘટે છે",
                "cf શોધતી વખતે ઉપરથી નીચે ક્રમિક સરવાળો કરવો",
                "Z = 3M - 2x̄ માંથી બે મૂલ્યો આપેલા હોય તો ત્રીજું ૧ ગુણના વિકલ્પમાં પૂછાય છે"
            ),
            marksWeightage = 4,
            tags = listOf("૪ ગુણ", "આંકડાશાસ્ત્ર", "મોસ્ટ IMP", "સૂત્રો"),
            difficulty = MaterialDifficulty.EASY,
            readTimeMinutes = 4,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "mat_06_complete_formula_sheet",
            subjectId = "math",
            subjectName = "ગણિત (Mathematics)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.FORMULAS_RULES,
            chapterNumber = 0,
            chapterTitle = "પ્રકરણ ૧ થી ૧૪ — સંપૂર્ણ સૂત્ર શીટ",
            title = "ધોરણ ૧૦ ગણિત: તમામ ૧૪ પ્રકરણોના મહત્વપૂર્ણ સૂત્રો (Master Formula Sheet)",
            subtitle = "પ્રકરણ ૧ થી ૧૪ • બોર્ડ પરીક્ષા પહેલાં રિવિઝન અને PDF ડાઉનલોડ માટે",
            content = """ધોરણ ૧૦ ગણિત (GSEB) સંપૂર્ણ સૂત્ર સંગ્રહ:

૧. વાસ્તવિક સંખ્યાઓ:
- ગુસાઅ(a, b) × લસાઅ(a, b) = a × b

૨. બહુપદીઓ (ax² + bx + c = 0):
- શૂન્યોનો સરવાળો: α + β = -b/a
- શૂન્યોનો ગુણાકાર: αβ = c/a
- દ્વિઘાત બહુપદી: k[x² - (α+β)x + αβ]

૩. દ્વિચલ સુરેખ સમીકરણ:
- a₁/a₂ ≠ b₁/b₂ ⟹ અનન્ય ઉકેલ (છેદતી રેખા)
- a₁/a₂ = b₁/b₂ = c₁/c₂ ⟹ અનંત ઉકેલ (સંપાતી રેખા)
- a₁/a₂ = b₁/b₂ ≠ c₁/c₂ ⟹ ઉકેલ નથી (સમાંતર રેખા)

૪. દ્વિઘાત સમીકરણ:
- વિવેચક D = b² - 4ac
- શ્રીધર આચાર્ય સૂત્ર: x = (-b ± √D) / 2a

૫. સમાંતર શ્રેણી:
- an = a + (n - 1)d
- Sn = n/2 [2a + (n - 1)d] = n/2 [a + l]

૬. યામ ભૂમિતિ:
- અંતરસૂત્ર = √[(x₂ - x₁)² + (y₂ - y₁)²]
- મધ્યબિંદુ = ((x₁+x₂)/2, (y₁+y₂)/2)
- વિભાજન બિંદુ = ((m₁x₂+m₂x₁)/(m₁+m₂), (m₁y₂+m₂y₁)/(m₁+m₂))

૭. ત્રિકોણમિતિ:
- sin²θ + cos²θ = 1 | sec²θ - tan²θ = 1 | cosec²θ - cot²θ = 1
- tan θ = sin θ / cos θ

૮. વર્તુળ સંબંધિત ક્ષેત્રફળ:
- લઘુવૃત્તાંશનું ક્ષેત્રફળ = (θ/360°) × πr²
- લઘુચાપની લંબાઈ l = (θ/360°) × 2πr

૯. પૃષ્ઠફળ અને ઘનફળ:
- નળાકાર: વક્રસપાટી = 2πrh, ઘનફળ = πr²h
- શંકુ: વક્રસપાટી = πrl, ઘનફળ = ⅓πr²h (l² = r²+h²)
- ગોલક: પૃષ્ઠફળ = 4πr², ઘનફળ = (4/3)πr³
- અર્ધગોલક: કુલ પૃષ્ઠફળ = 3πr², ઘનફળ = (2/3)πr³

૧૦. આંકડાશાસ્ત્ર & સંભાવના:
- Z = 3M - 2x̄
- સંભાવના: 0 ≤ P(E) ≤ 1 અને P(E) + P(Ē) = 1""",
            keyFormulas = listOf(
                "D = b² - 4ac | x = (-b ± √D)/2a",
                "an = a + (n-1)d | Sn = n/2(a + l)",
                "PQ = √[(x₂-x₁)² + (y₂-y₁)²]",
                "sin²θ + cos²θ = 1 | Z = 3M - 2x̄"
            ),
            keyPoints = listOf(
                "ધોરણ ૧૦ ગણિતના બેઝિક અને સ્ટાન્ડર્ડ બંને પેપર માટે ઉપયોગી",
                "હેતુલક્ષી ૨૪ ગુણના પ્રશ્નો સીધા સૂત્રો પર આધારિત હોય છે",
                "નીચેના બટનથી સંપૂર્ણ સૂત્ર શીટ PDF તરીકે ડાઉનલોડ કરી પ્રિન્ટ કાઢી શકાય છે"
            ),
            marksWeightage = 24,
            tags = listOf("ફોર્મ્યુલા શીટ", "ગણિત", "PDF ડાઉનલોડ", "બોર્ડ ૨૦૨૬"),
            difficulty = MaterialDifficulty.EASY,
            readTimeMinutes = 6,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "mat_07_notes_quad_ap",
            subjectId = "math",
            subjectName = "ગણિત (Mathematics)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.THEORY_NOTES,
            chapterNumber = 5,
            chapterTitle = "પ્રકરણ ૪ & ૫: દ્વિઘાત સમીકરણ અને સમાંતર શ્રેણી",
            title = "પ્રકરણ ૪ & ૫: બીજ ગણિતની સંપૂર્ણ પ્રકરણ નોંધ અને ઉકેલ રીતો",
            subtitle = "પ્રકરણ ૪-૫ • અવયવીકરણ, વિવેચક અને શ્રેણીના વ્યવહારુ કોયડા",
            content = """૧. દ્વિઘાત સમીકરણ ax² + bx + c = 0 (a ≠ 0):
- અવયવીકરણની રીત: મધ્યમ પદ bx ના એવા બે ભાગ પાડો કે જેમનો સરવાળો b અને ગુણાકાર (a × c) થાય.
- બીજનું સ્વરૂપ (વિવેચક D = b² - 4ac પરથી):
  • D > 0 ⟹ બે ભિન્ન વાસ્તવિક બીજ મળે.
  • D = 0 ⟹ બે સમાન વાસ્તવિક બીજ (-b/2a) મળે.
  • D < 0 ⟹ વાસ્તવિક બીજ ન મળે.

૨. સમાંતર શ્રેણી (A.P.):
- જો ક્રમિક બે પદો વચ્ચેનો તફાવત d = a_{k+1} - a_k અચળ રહે, તો તે સમાંતર શ્રેણી કહેવાય.
- પદ શોધવું: an = a + (n - 1)d.
- છેલ્લેથી n-મું પદ: l - (n - 1)d.
- પ્રથમ n ધન પૂર્ણાંકોનો સરવાળો: Sn = n(n + 1) / 2.""",
            keyFormulas = listOf(
                "D = b² - 4ac",
                "an = a + (n - 1)d",
                "Sn = n(n + 1)/2 (પ્રથમ n પ્રાકૃતિક સંખ્યા)"
            ),
            keyPoints = listOf(
                "વિવેચક D = 0 હોય ત્યારે સમીકરણ પૂર્ણવર્ગ ત્રિપદી હોય છે",
                "સમાંતર શ્રેણીમાં પદોની સંખ્યા n હંમેશા ધન પૂર્ણાંક જ હોય",
                "ત્રણ ક્રમિક પદો ધારવા માટે (a-d), a, (a+d) લેવાથી ગણતરી સરળ બને"
            ),
            marksWeightage = 6,
            tags = listOf("પ્રકરણ નોંધ", "ગણિત", "દ્વિઘાત", "સમાંતર શ્રેણી"),
            difficulty = MaterialDifficulty.MEDIUM,
            readTimeMinutes = 5,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "mat_08_textbook_pdf_complete",
            subjectId = "math",
            subjectName = "ગણિત (Mathematics)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.TEXTBOOK_PDF,
            chapterNumber = 1,
            chapterTitle = "GSEB ધોરણ ૧૦ ગણિત પાઠ્યપુસ્તક (પ્રકરણ ૧ થી ૧૪)",
            title = "ધોરણ ૧૦ ગણિત પાઠ્યપુસ્તક — સંપૂર્ણ પ્રકરણ સારાંશ & સ્વાધ્યાય PDF",
            subtitle = "પાઠ્યપુસ્તક PDF • તમામ ૧૪ પ્રકરણો, પ્રમેય અને બોર્ડ બ્લુપ્રિન્ટ મુજબ",
            content = """ગુજરાત રાજ્ય શાળા પાઠ્યપુસ્તક મંડળ (GSEB) ધોરણ ૧૦ ગણિત:
ભાગ-૧ (બીજગણિત અને સંખ્યા પદ્ધતિ):
• પ્રકરણ ૧: વાસ્તવિક સંખ્યાઓ — અંકગણિતનું મૂળભૂત પ્રમેય, √2, √3, √5 ની અસંમેયતા.
• પ્રકરણ ૨: બહુપદીઓ — શૂન્યોનો ભૌમિતિક અર્થ અને સહગુણક સંબંધ.
• પ્રકરણ ૩: દ્વિચલ સુરેખ સમીકરણયુગ્મ — આદેશ, લોપની રીત અને સંગતતા.
• પ્રકરણ ૪: દ્વિઘાત સમીકરણ — અવયવીકરણ, વિવેચક અને વ્યવહારુ પ્રશ્નો.
• પ્રકરણ ૫: સમાંતર શ્રેણી — n-મું પદ અને Sn ના દાખલા.

ભાગ-૨ (ભૂમિતિ અને ત્રિકોણમિતિ):
• પ્રકરણ ૬: ત્રિકોણ — થેલ્સ પ્રમેય (૬.૧) અને સમરૂપતા શરતો.
• પ્રકરણ ૭: યામ ભૂમિતિ — અંતરસૂત્ર, મધ્યબિંદુ અને વિભાજન સૂત્ર.
• પ્રકરણ ૮ & ૯: ત્રિકોણમિતિનો પરિચય અને ઉપયોગો (ઊંચાઈ-અંતર).
• પ્રકરણ ૧૦: વર્તુળ — પ્રમેય ૧૦.૧ અને ૧૦.૨ (સ્પર્શકોની સમાનતા).

ભાગ-૩ (ક્ષેત્રમિતિ અને આંકડાશાસ્ત્ર):
• પ્રકરણ ૧૧ & ૧૨: વૃત્તાંશ-વૃત્તખંડ અને નળાકાર-શંકુ-ગોલકના પૃષ્ઠફળ-ઘનફળ.
• પ્રકરણ ૧૩ & ૧૪: મધ્યક, મધ્યસ્થ, બહુલક અને સૈદ્ધાંતિક સંભાવના.""",
            keyFormulas = listOf(
                "કુલ પ્રકરણો: ૧૪ (GSEB નવો અભ્યાસક્રમ)",
                "કુલ ગુણ: ૮૦ (બોર્ડ પેપર) + ૨૦ (આંતરિક)",
                "પ્રમેય ૬.૧, ૬.૨, ૧૦.૧ અને ૧૦.૨ મોસ્ટ IMP"
            ),
            keyPoints = listOf(
                "બોર્ડના સ્ટાન્ડર્ડ અને બેઝિક ગણિત માટે પાઠ્યપુસ્તકના ઉદાહરણો ફરજિયાત ગણવા",
                "આ કાર્ડ પરથી સંપૂર્ણ પાઠ્યપુસ્તક સારાંશ PDF ડાઉનલોડ કરી ઓફલાઇન વાંચો"
            ),
            marksWeightage = 80,
            tags = listOf("પાઠ્યપુસ્તક PDF", "ગણિત", "GSEB", "ધોરણ ૧૦"),
            difficulty = MaterialDifficulty.MEDIUM,
            readTimeMinutes = 8,
            isBoardExamImp = true
        ),

        // ==========================================
        // વિજ્ઞાન (SCIENCE) STUDY MATERIALS
        // ==========================================
        GujaratiStudyMaterialItem(
            id = "sci_01_chem_reactions",
            subjectId = "science",
            subjectName = "વિજ્ઞાન અને ટેકનોલોજી",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.THEORY_NOTES,
            chapterNumber = 1,
            chapterTitle = "પ્રકરણ ૧: રાસાયણિક પ્રક્રિયાઓ અને સમીકરણો",
            title = "રાસાયણિક પ્રક્રિયાઓના ૪ મુખ્ય પ્રકારો અને સમીકરણ સંતુલન",
            subtitle = "પ્રકરણ ૧ • સંયોગીકરણ, વિઘટન, વિસ્થાપન અને રેડોક્ષ પ્રક્રિયાઓ",
            content = """૧. સંયોગીકરણ પ્રક્રિયા:
જે પ્રક્રિયામાં બે કે તેથી વધુ પ્રક્રિયકો જોડાઈને એક જ નીપજ બનાવે.
ઉદાહરણ: કળીચૂનાની પાણી સાથેની પ્રક્રિયા:
CaO(s) + H₂O(l) → Ca(OH)₂(aq) + ઉષ્મા (ફોડેલો ચૂનો)

૨. વિઘટન પ્રક્રિયા:
જે પ્રક્રિયામાં એક જ પ્રક્રિયક તૂટીને બે કે તેથી વધુ સરળ નીપજો આપે.
ઉદાહરણ: ચૂનાના પથ્થરનું ઉષ્મીય વિઘટન:
CaCO₃(s) + ઉષ્મા → CaO(s) + CO₂(g)

૩. વિસ્થાપન પ્રક્રિયા:
વધુ સક્રિય ધાતુ ઓછી સક્રિય ધાતુને તેના ક્ષારના દ્રાવણમાંથી દૂર કરે.
Fe(s) + CuSO₄(aq) (વાદળી) → FeSO₄(aq) (આછો લીલો) + Cu(s)

૪. રેડોક્ષ પ્રક્રિયા (ઓક્સિડેશન-રિડક્શન):
- ઓક્સિડેશન: ઓક્સિજન ઉમેરાય અથવા હાઇડ્રોજન દૂર થાય.
- રિડક્શન: ઓક્સિજન દૂર થાય અથવા હાઇડ્રોજન ઉમેરાય.
CuO + H₂ + ઉષ્મા → Cu + H₂O
(અહીં CuO નું Cu માં રિડક્શન અને H₂ નું H₂O માં ઓક્સિડેશન થાય છે).""",
            keyFormulas = listOf(
                "CaO + H₂O → Ca(OH)₂ + ઉષ્મા",
                "CaCO₃ → CaO + CO₂",
                "Fe + CuSO₄ → FeSO₄ + Cu",
                "CuO + H₂ → Cu + H₂O"
            ),
            keyPoints = listOf(
                "કળીચૂનાની પાણી સાથેની પ્રક્રિયા ઉષ્માક્ષેપક પ્રક્રિયા છે",
                "કોલસાનું દહન સંયોગીકરણ પ્રક્રિયાનું ઉદાહરણ છે",
                "ખોરાપણું અટકાવવા બટાકાની ચિપ્સમાં નાઇટ્રોજન વાયુ ભરવામાં આવે છે"
            ),
            marksWeightage = 3,
            tags = listOf("રાસાયણિક સમીકરણ", "૩ ગુણ", "બોર્ડ ૨૦૨૬", "વિજ્ઞાન"),
            difficulty = MaterialDifficulty.MEDIUM,
            readTimeMinutes = 4,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "sci_02_heart_circulation",
            subjectId = "science",
            subjectName = "વિજ્ઞાન અને ટેકનોલોજી",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.DIAGRAMS_MAPS,
            chapterNumber = 5,
            chapterTitle = "પ્રકરણ ૫: જૈવિક ક્રિયાઓ",
            title = "માનવ હૃદયની અંતઃસ્થ રચના અને રુધિરાભિસરણ તંત્ર",
            subtitle = "પ્રકરણ ૫ • નામનિર્દેશિત આકૃતિ સાથે ૪ ગુણનો પ્રશ્ન",
            content = """માનવ હૃદય એક સ્નાયુલ અંગ છે, જે આપણી મુઠ્ઠી જેટલા કદનું હોય છે. ઓક્સિજનયુક્ત અને ઓક્સિજનવિહીન રુધિર ભેગું ન થાય તે માટે હૃદય ૪ ખંડોમાં વહેંચાયેલું છે.

હૃદયના ૪ ખંડો:
૧. ડાબું કર્ણક (ઉપરનો ડાબો ખંડ)
૨. ડાબું ક્ષેપક (નીચેનો ડાબો ખંડ)
૩. જમણું કર્ણક (ઉપરનો જમણો ખંડ)
૪. જમણું ક્ષેપક (નીચેનો જમણો ખંડ)

રુધિર વહનનો માર્ગ (બેવડું પરિવહન):
૧. ફેફસાંમાંથી ઓક્સિજનયુક્ત શુદ્ધ રુધિર ફુપ્ફુસ શિરા દ્વારા 'ડાબા કર્ણક' માં આવે છે.
૨. ડાબું કર્ણક સંકોચાતાં રુધિર દ્વિદલ વાલ્વ મારફતે 'ડાબા ક્ષેપક' માં જાય છે.
૩. ડાબું ક્ષેપક સંકોચાતાં મહાધમની દ્વારા શુદ્ધ રુધિર સમગ્ર શરીરના અંગો તરફ પમ્પ થાય છે.
૪. શરીરના વિવિધ અંગોમાંથી CO₂ યુક્ત અશુદ્ધ રુધિર મહાશિરા દ્વારા 'જમણા કર્ણક' માં પ્રવેશે છે.
૫. જમણું કર્ણક સંકોચાતાં ત્રિદલ વાલ્વ મારફતે રુધિર 'જમણા ક્ષેપક' માં પહોંચે છે.
૬. જમણું ક્ષેપક રુધિરને શુદ્ધિકરણ માટે ફુપ્ફુસ ધમની દ્વારા 'ફેફસાં' માં મોકલે છે.""",
            keyFormulas = listOf(
                "ફેફસાં ➔ ફુપ્ફુસ શિરા ➔ ડાબું કર્ણક ➔ ડાબું ક્ષેપક ➔ મહાધમની ➔ શરીર",
                "શરીર ➔ મહાશિરા ➔ જમણું કર્ણક ➔ જમણું ક્ષેપક ➔ ફુપ્ફુસ ધમની ➔ ફેફસાં"
            ),
            keyPoints = listOf(
                "ક્ષેપકની દીવાલ કર્ણકની દીવાલ કરતાં વધુ જાડી અને સ્નાયુમય હોય છે કારણ કે તેણે સમગ્ર શરીરમાં રુધિર પમ્પ કરવાનું હોય છે",
                "વાલ્વ રુધિરને પાછું વહેતું અટકાવે છે (એકમાર્ગી પ્રવાહ)",
                "માનવમાં એક ચક્ર દરમિયાન રુધિર હૃદયમાંથી બે વાર પસાર થાય છે, તેથી તેને 'બેવડું પરિવહન' કહે છે"
            ),
            marksWeightage = 4,
            tags = listOf("આકૃતિ", "૪ ગુણ", "જૈવિક ક્રિયાઓ", "મોસ્ટ IMP"),
            difficulty = MaterialDifficulty.HARD,
            readTimeMinutes = 5,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "sci_03_ohms_law",
            subjectId = "science",
            subjectName = "વિજ્ઞાન અને ટેકનોલોજી",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.FORMULAS_RULES,
            chapterNumber = 11,
            chapterTitle = "પ્રકરણ ૧૧: વિદ્યુત",
            title = "ઓહ્મનો નિયમ, અવરોધ અને પરિપથના સૂત્રો",
            subtitle = "પ્રકરણ ૧૧ • વારંવાર પૂછાતો નિયમ અને દાખલાના સૂત્રો",
            content = """ઓહ્મનો નિયમ (જ્યોર્જ સાયમન ઓહ્મ - ૧૮૨૭):
અચળ તાપમાને વાહક તારમાંથી વહેતો વિદ્યુતપ્રવાહ (I) તે વાહકના બે છેડા વચ્ચેના વિદ્યુતસ્થિતિમાનના તફાવત (V) ના સમપ્રમાણમાં હોય છે.

ગાણિતિક સ્વરૂપ:
V ∝ I
V = I × R  (અથવા R = V / I)

જ્યાં:
- V = વિદ્યુતસ્થિતિમાનનો તફાવત (એકમ: વોલ્ટ - V)
- I = વિદ્યુતપ્રવાહ (એકમ: એમ્પિયર - A)
- R = વાહકનો અવરોધ (એકમ: ઓહ્મ - Ω)

અવરોધોનું શ્રેણી અને સમાંતર જોડાણ:
૧. શ્રેણી જોડાણ: Rs = R₁ + R₂ + R₃
   - પ્રવાહ I સમાન રહે, વોલ્ટેજ V વહેંચાય.
૨. સમાંતર જોડાણ: 1/Rp = 1/R₁ + 1/R₂ + 1/R₃
   - વોલ્ટેજ V સમાન રહે, પ્રવાહ I વહેંચાય.""",
            keyFormulas = listOf(
                "V = I × R (ઓહ્મનો નિયમ)",
                "Rs = R₁ + R₂ + R₃ (શ્રેણી જોડાણ)",
                "1/Rp = 1/R₁ + 1/R₂ + 1/R₃ (સમાંતર જોડાણ)",
                "જૂલનો ઉષ્મીય નિયમ: H = I²Rt"
            ),
            keyPoints = listOf(
                "V વિરુદ્ધ I નો આલેખ ઉદગમબિંદુમાંથી પસાર થતી સીધી સુરેખા મળે છે",
                "ઘરગથ્થુ જોડાણમાં હંમેશા સમાંતર જોડાણ વપરાય છે",
                "અવરોધકતાનો એકમ ઓહ્મ-મીટર (Ω·m) છે"
            ),
            marksWeightage = 3,
            tags = listOf("ઓહ્મનો નિયમ", "સૂત્રો", "૩ ગુણ", "દાખલા"),
            difficulty = MaterialDifficulty.MEDIUM,
            readTimeMinutes = 4,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "sci_04_complete_formula_equation_sheet",
            subjectId = "science",
            subjectName = "વિજ્ઞાન અને ટેકનોલોજી",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.FORMULAS_RULES,
            chapterNumber = 0,
            chapterTitle = "રસાયણશાસ્ત્ર & ભૌતિકશાસ્ત્ર — સંપૂર્ણ સમીકરણ & સૂત્ર શીટ",
            title = "ધોરણ ૧૦ વિજ્ઞાન: તમામ રાસાયણિક સમીકરણો & ભૌતિકશાસ્ત્ર સૂત્રો (Formula Sheet)",
            subtitle = "પ્રકરણ ૧ થી ૧૩ • અરીસા, લેન્સ, વિદ્યુત, pH અને રાસાયણિક સૂત્રોની PDF શીટ",
            content = """૧. રસાયણશાસ્ત્રના મહત્વપૂર્ણ રાસાયણિક સૂત્રો:
- કળીચૂનો: CaO | ફોડેલો ચૂનો: Ca(OH)₂ | ચૂનાનો પથ્થર: CaCO₃
- પ્લાસ્ટર ઓફ પેરિસ (POP): CaSO₄ · ½H₂O | જિપ્સમ: CaSO₄ · 2H₂O
- ખાવાનો સોડા: NaHCO₃ | ધોવાનો સોડા: Na₂CO₃ · 10H₂O | વિરંજન પાઉડર: CaOCl₂
- ક્લોર-આલ્કલી પ્રક્રિયા: 2NaCl + 2H₂O → 2NaOH + Cl₂ + H₂
- ઇથેનોલ: C₂H₅OH | ઇથેનોઇક એસિડ (વિનેગર): CH₃COOH

૨. pH મૂલ્યો (તાત્કાલિક યાદ રાખો):
- શુદ્ધ પાણી: 7.0 | માનવ રુધિર: 7.35 - 7.45 | જઠર રસ: 1.2
- મોંમાં દાંતનો સડો શરૂ થાય: pH < 5.5 | એસિડ વર્ષા: pH < 5.6

૩. પ્રકાશશાસ્ત્ર (પ્રકરણ ૯ અને ૧૦):
- અરીસાનું સૂત્ર: 1/f = 1/v + 1/u  |  મોટવણી m = -v/u = h'/h
- લેન્સનું સૂત્ર: 1/f = 1/v - 1/u   |  મોટવણી m = v/u = h'/h
- વક્રતાત્રિજ્યા અને કેન્દ્રલંબાઈ: R = 2f
- સ્નેલનો નિયમ: n = sin i / sin r  |  નિયત વક્રીભવનાંક n = c / v
- લેન્સનો પાવર: P = 1 / f (મીટરમાં) (એકમ: ડાયોપ્ટર D)

૪. વિદ્યુતશાસ્ત્ર (પ્રકરણ ૧૧ અને ૧૨):
- વિદ્યુતપ્રવાહ I = Q / t (Q = ne, e = 1.6 × 10⁻¹⁹ C)
- વિદ્યુતસ્થિતિમાન V = W / Q | ઓહ્મનો નિયમ: V = IR
- અવરોધ R = ρ(l/A) | શ્રેણી Rs = R₁+R₂+R₃ | સમાંતર 1/Rp = 1/R₁+1/R₂+1/R₃
- જૂલનો ઉષ્મીય નિયમ: H = I²Rt = VIt
- વિદ્યુત પાવર P = VI = I²R = V²/R | 1 kWh (૧ યુનિટ) = 3.6 × 10⁶ જૂલ""",
            keyFormulas = listOf(
                "POP: CaSO₄·½H₂O | ધોવાનો સોડા: Na₂CO₃·10H₂O",
                "અરીસો: 1/f = 1/v + 1/u | લેન્સ: 1/f = 1/v - 1/u",
                "P = 1/f (D) | ઓહ્મનો નિયમ: V = IR",
                "H = I²Rt | P = VI | 1 kWh = 3.6 × 10⁶ J"
            ),
            keyPoints = listOf(
                "બહિર્ગોળ લેન્સની કેન્દ્રલંબાઈ (+) ધન અને અંતર્ગોળ લેન્સની (-) ઋણ લેવી",
                "રાસાયણિક સમીકરણમાં ભૌતિક અવસ્થા (s, l, g, aq) લખવાથી પૂરા ગુણ મળે",
                "PDF ડાઉનલોડ કરી પરીક્ષા પહેલાં દરરોજ રિવિઝન કરો"
            ),
            marksWeightage = 24,
            tags = listOf("ફોર્મ્યુલા શીટ", "સમીકરણો", "વિજ્ઞાન", "PDF ડાઉનલોડ"),
            difficulty = MaterialDifficulty.MEDIUM,
            readTimeMinutes = 6,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "sci_05_notes_acid_base_carbon",
            subjectId = "science",
            subjectName = "વિજ્ઞાન અને ટેકનોલોજી",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.THEORY_NOTES,
            chapterNumber = 2,
            chapterTitle = "પ્રકરણ ૨ & ૪: એસિડ-બેઇઝ-ક્ષાર અને કાર્બન સંયોજનો",
            title = "પ્રકરણ ૨ & ૪: દૈનિક જીવનમાં ક્ષાર, pH અને કાર્બનની સમાનધર્મી શ્રેણી નોંધ",
            subtitle = "પ્રકરણ ૨, ૪ • ખાવાનો સોડા, વિરંજન પાઉડર, સાબુ અને ઇથેનોલના ગુણધર્મો",
            content = """૧. મહત્વપૂર્ણ ક્ષારોની બનાવટ અને ઉપયોગો:
• વિરંજન પાઉડર (CaOCl₂): Ca(OH)₂ + Cl₂ → CaOCl₂ + H₂O (પાણીને જંતુમુક્ત કરવા અને કાપડ ઉદ્યોગમાં).
• ખાવાનો સોડા (NaHCO₃): બેકિંગ પાઉડર બનાવવા, એસિડિટીમાં એન્ટાસિડ તરીકે અને અગ્નિશામકમાં.
• પ્લાસ્ટર ઓફ પેરિસ (CaSO₄·½H₂O): ૩૭૩ K તાપમાને જિપ્સમને ગરમ કરતાં બને છે. ભાંગેલા હાડકાં સાંધવા અને મૂર્તિઓ બનાવવા.

૨. કાર્બન અને તેનાં સંયોજનો (પ્રકરણ ૪):
• કાર્બનનાં અપરૂપો: હીરો (સૌથી કઠણ), ગ્રેફાઇટ (વિદ્યુત સુવાહક), ફુલેરીન (C-60).
• સમાનધર્મી શ્રેણી: ક્રમિક બે સભ્યો વચ્ચે -CH₂ (૧૪ u દળ) નો તફાવત હોય.
  - આલ્કેન: CₙH₂ₙ₊₂ (એકલ બંધ)
  - આલ્કીન: CₙH₂ₙ (દ્વિબંધ)
  - આલ્કાઇન: CₙH₂ₙ₋₂ (ત્રિબંધ)
• એસ્ટરીકરણ: ઇથેનોલ + ઇથેનોઇક એસિડ ➔ એસ્ટર (મીઠી સુગંધ) + પાણી.""",
            keyFormulas = listOf(
                "આલ્કેન: CₙH₂ₙ₊₂ | આલ્કીન: CₙH₂ₙ | આલ્કાઇન: CₙH₂ₙ₋₂",
                "Ca(OH)₂ + Cl₂ → CaOCl₂ + H₂O",
                "CaSO₄·2H₂O (373K) → CaSO₄·½H₂O + 1½H₂O"
            ),
            keyPoints = listOf(
                "સાબુ માત્ર નરમ પાણીમાં જ ફીણ આપે છે, જ્યારે ડિટર્જન્ટ કઠિન પાણીમાં પણ કામ કરે છે",
                "મિથેન (CH₄) ને માર્શ ગેસ અથવા CNG નો મુખ્ય ઘટક કહેવાય છે"
            ),
            marksWeightage = 6,
            tags = listOf("પ્રકરણ નોંધ", "વિજ્ઞાન", "એસિડ-બેઇઝ", "કાર્બન"),
            difficulty = MaterialDifficulty.MEDIUM,
            readTimeMinutes = 5,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "sci_06_textbook_pdf_complete",
            subjectId = "science",
            subjectName = "વિજ્ઞાન અને ટેકનોલોજી",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.TEXTBOOK_PDF,
            chapterNumber = 1,
            chapterTitle = "GSEB ધોરણ ૧૦ વિજ્ઞાન પાઠ્યપુસ્તક (પ્રકરણ ૧ થી ૧૩)",
            title = "ધોરણ ૧૦ વિજ્ઞાન પાઠ્યપુસ્તક — સંપૂર્ણ પ્રકરણ નોંધ, આકૃતિ & સ્વાધ્યાય PDF",
            subtitle = "પાઠ્યપુસ્તક PDF • રસાયણ, જીવવિજ્ઞાન અને ભૌતિકશાસ્ત્રના તમામ ૧૩ પ્રકરણો",
            content = """ગુજરાત માધ્યમિક શિક્ષણ બોર્ડ (GSEB) ધોરણ ૧૦ વિજ્ઞાન પાઠ્યપુસ્તક સારાંશ:
• વિભાગ ૧ (રસાયણશાસ્ત્ર - પ્રકરણ ૧ થી ૪):
  ૧. રાસાયણિક પ્રક્રિયાઓ અને સમીકરણો (સંયોગીકરણ, વિઘટન, વિસ્થાપન, રેડોક્ષ).
  ૨. એસિડ, બેઇઝ અને ક્ષાર (pH માપક્રમ, ક્લોર-આલ્કલી, POP, સોડા).
  ૩. ધાતુઓ અને અધાતુઓ (સક્રિયતા શ્રેણી, નિષ્કર્ષણ, ક્ષારણ અટકાવવું).
  ૪. કાર્બન અને તેનાં સંયોજનો (કેટેનેશન, IUPAC, ઇથેનોલ, સાબુ).

• વિભાગ ૨ (જીવવિજ્ઞાન - પ્રકરણ ૫ થી ૮, ૧૩):
  ૫. જૈવિક ક્રિયાઓ (પ્રકાશસંશ્લેષણ, પાચન, શ્વસન, માનવ હૃદય, નેફ્રોન).
  ૬. નિયંત્રણ અને સંકલન (ચેતાકોષ, મગજના ભાગો, અંતઃસ્ત્રાવો).
  ૭. સજીવોમાં પ્રજનન (અલિંગી, પુષ્પનું લિંગી પ્રજનન, માનવ પ્રજનન).
  ૮. આનુવંશિકતા (મેન્ડલના પ્રયોગો, XY લિંગ નિશ્ચયન).
  ૧૩. આપણું પર્યાવરણ (૧૦% ઊર્જા નિયમ, જૈવિક વિશાલન, ઓઝોન સ્તર).

• વિભાગ ૩ (ભૌતિકશાસ્ત્ર - પ્રકરણ ૯ થી ૧૨):
  ૯. પ્રકાશ: પરાવર્તન અને વક્રીભવન (ગોલીય અરીસા, લેન્સ સૂત્ર).
  ૧૦. માનવ આંખ અને રંગબેરંગી દુનિયા (ખામીઓ, પ્રિઝમ, ટિંડલ અસર).
  ૧૧. વિદ્યુત (ઓહ્મનો નિયમ, અવરોધોનું જોડાણ, જૂલનો ઉષ્મીય નિયમ).
  ૧૨. વિદ્યુતપ્રવાહની ચુંબકીય અસરો (સોલેનોઇડ, ફ્લેમિંગ નિયમ, ફ્યુઝ).""",
            keyFormulas = listOf(
                "કુલ પ્રકરણો: ૧૩ (નવો GSEB પાઠ્યપુસ્તક અભ્યાસક્રમ)",
                "મુખ્ય આકૃતિઓ: માનવ પાચનતંત્ર, હૃદય, નેફ્રોન, ચેતાકોષ, આંખ"
            ),
            keyPoints = listOf(
                "તમામ ૧૩ પ્રકરણોની પાઠ્યપુસ્તક આધારિત નોંધ અને સ્વાધ્યાય પ્રશ્નો સામેલ છે",
                "PDF ડાઉનલોડ કરી ઓફલાઇન ગમે ત્યારે અભ્યાસ કરો"
            ),
            marksWeightage = 80,
            tags = listOf("પાઠ્યપુસ્તક PDF", "વિજ્ઞાન", "GSEB", "ધોરણ ૧૦"),
            difficulty = MaterialDifficulty.MEDIUM,
            readTimeMinutes = 8,
            isBoardExamImp = true
        ),

        // ==========================================
        // સામાજિક વિજ્ઞાન (SOCIAL SCIENCE) STUDY MATERIALS
        // ==========================================
        GujaratiStudyMaterialItem(
            id = "soc_01_heritage_culture",
            subjectId = "social_science",
            subjectName = "સામાજિક વિજ્ઞાન (Social Science)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.THEORY_NOTES,
            chapterNumber = 1,
            chapterTitle = "પ્રકરણ ૧: ભારતનો વારસો",
            title = "ભારતનો પ્રાકૃતિક વારસો અને સાંસ્કૃતિક વારસો (તફાવત અને ઉદાહરણો)",
            subtitle = "પ્રકરણ ૧ • બોર્ડ પરીક્ષામાં ૨ અને ૩ ગુણમાં પૂછાતો મહત્વનો પ્રશ્ન",
            content = """વારસો એટલે આપણા પૂર્વજો તરફથી મળેલી અમૂલ્ય ભેટ. ભારતના વારસાને બે ભાગમાં વહેંચવામાં આવે છે:

૧. પ્રાકૃતિક વારસો:
- પ્રકૃતિ, પર્યાવરણ અને માનવજીવન વચ્ચેના અત્યંત નજીકના સંબંધોનું પરિણામ એટલે પ્રાકૃતિક વારસો.
- તે કુદરતની અમૂલ્ય ભેટ છે.
- સમાવેશ: નદીઓ, પર્વતો, સાગરો, ખીણપ્રદેશો, જંગલો, ખનીજો, વનસ્પતિ અને વન્યજીવો.
- પવિત્ર ગણાયેલી નદીઓ: ગંગા, યમુના, નર્મદા, ગોદાવરી.

૨. સાંસ્કૃતિક વારસો (માનવસર્જિત વારસો):
- માનવીએ પોતાની બુદ્ધિ, શક્તિ, કલા અને કૌશલ્ય વડે જે કંઈ મેળવ્યું કે સર્જ્યું તેને સાંસ્કૃતિક વારસો કહેવાય.
- સમાવેશ: મંદિરો, શિલાલેખો, સ્તૂપો, વિહારો, મસ્જિદો, કિલ્લાઓ, મહેલો, ઐતિહાસિક સ્મારકો.
- ગુજરાતનો સાંસ્કૃતિક વારસો:
  - લોથલ (ધોળકા તાલુકો - પ્રાચીન બંદર)
  - ધોળાવીરા (કચ્છ - હડપ્પીય નગર)
  - સિદી સૈયદની જાળી (અમદાવાદ)
  - રાણકી વાવ (પાટણ - વર્લ્ડ હેરિટેજ સાઇટ)
  - સૂર્યમંદિર (મોઢેરા).""",
            keyFormulas = listOf(
                "પ્રાકૃતિક વારસો = કુદરતી ભેટ (નદી, પર્વત, વન્યજીવ)",
                "સાંસ્કૃતિક વારસો = માનવસર્જિત રચનાઓ (મંદિર, સ્થાપત્ય, શિલ્પ)"
            ),
            keyPoints = listOf(
                "ભારતનું પ્રાકૃતિક સૌંદર્ય આપણી સંસ્કૃતિનો પાયો છે",
                "રાણકી વાવને યુનેસ્કો (UNESCO) દ્વારા વર્લ્ડ હેરિટેજ જાહેર કરાયેલ છે",
                "આર્યો અને દ્રવિડોએ ભારતીય વારસાને સમૃદ્ધ બનાવવામાં મોટો ફાળો આપ્યો છે"
            ),
            marksWeightage = 3,
            tags = listOf("વારસો", "૩ ગુણ", "ગુજરાત વારસો", "બોર્ડ IMP"),
            difficulty = MaterialDifficulty.EASY,
            readTimeMinutes = 3,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "soc_02_soil_types",
            subjectId = "social_science",
            subjectName = "સામાજિક વિજ્ઞાન (Social Science)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.IMP_QUESTIONS,
            chapterNumber = 8,
            chapterTitle = "પ્રકરણ ૮: કુદરતી સંસાધનો",
            title = "ભારતની જમીનના પ્રકારો: કાંપની જમીન અને કાળી જમીન (વિગતવાર)",
            subtitle = "પ્રકરણ ૮ • કૃષિ અને ભૂગોળ માટે સૌથી મહત્વપૂર્ણ નોંધ",
            content = """ભારતીય કૃષિ સંશોધન પરિષદ (ICAR) દ્વારા ભારતની જમીનને ૮ પ્રકારોમાં વહેંચવામાં આવી છે:

૧. કાંપની જમીન (Alluvial Soil):
- ભારતના કુલ ક્ષેત્રફળના લગભગ ૪૩% વિસ્તારમાં ફેલાયેલી છે.
- રચના: નદીઓ દ્વારા ઢસડાઈ આવેલા કાંપના નિક્ષેપણથી બની છે.
- પોટાશ, ફોસ્ફોરિક એસિડ અને ચૂનાનું પ્રમાણ વધુ હોય છે, જ્યારે નાઇટ્રોજનનું પ્રમાણ ઓછું હોય છે.
- અનુકૂળ પાકો: ઘઉં, ડાંગર, શેરડી, શણ, કપાસ.

૨. કાળી જમીન (Black Soil / રેગુર જમીન):
- ભારતના લગભગ ૧૫% વિસ્તારમાં ફેલાયેલી છે. દખ્ખણના લાવાના પથરાવાથી નિર્માણ પામી છે.
- વિશેષતા: ચીકણી, કસવાળી અને લાંબો સમય ભેજ સંગ્રહવાની અદભુત ક્ષમતા ધરાવે છે.
- સુકાઈ ત્યારે તેમાં મોટી તિરાડો પડે છે.
- કપાસના પાક માટે ઉત્તમ હોવાથી તેને 'કપાસની કાળી જમીન' કહે છે.
- અનુકૂળ પાકો: કપાસ, અળસી, સરસવ, મગફળી, તમાકુ.""",
            keyFormulas = listOf(
                "કાંપની જમીન: ૪૩% વિસ્તાર • નદી નિક્ષેપ • ઘઉં-ડાંગર",
                "કાળી જમીન: રેગુર • લાવાજન્ય • ભેજ સંગ્રહ શક્તિ • કપાસ"
            ),
            keyPoints = listOf(
                "કાળી જમીનને રેગુર તરીકે પણ ઓળખવામાં આવે છે",
                "રણ પ્રકારની જમીનમાં ક્ષાર કણોનું પ્રમાણ વધારે હોય છે",
                "પડખાઉ (લેટેરાઇટ) જમીનમાં લોહતત્વના કારણે લાલ રંગ જોવા મળે છે"
            ),
            marksWeightage = 3,
            tags = listOf("જમીનના પ્રકારો", "ભૂગોળ", "૩ ગુણ", "ICAR"),
            difficulty = MaterialDifficulty.EASY,
            readTimeMinutes = 4,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "soc_03_map_wildlife",
            subjectId = "social_science",
            subjectName = "સામાજિક વિજ્ઞાન (Social Science)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.DIAGRAMS_MAPS,
            chapterNumber = 9,
            chapterTitle = "પ્રકરણ ૯: વન અને વન્યજીવ સંસાધન",
            title = "ભારતના નકશામાં પૂછાતા રાષ્ટ્રીય ઉદ્યાનો અને અભયારણ્યો (૪ ગુણ રોકડા)",
            subtitle = "પ્રકરણ ૯ • બોર્ડ પરીક્ષાના નકશા પૂર્તિ માટેના ૧૦૦% ચોક્કસ સ્થાનો",
            content = """બોર્ડ પરીક્ષામાં નકશામાં દર્શાવવા માટેના મુખ્ય રાષ્ટ્રીય ઉદ્યાનો અને અભયારણ્યો:

૧. ગીર રાષ્ટ્રીય ઉદ્યાન (ગુજરાત):
- સ્થાન: સૌરાષ્ટ્ર (જૂનાગઢ/ગીર સોમનાથ)
- મુખ્ય વન્યજીવ: એશિયાઈ સિંહ (સમગ્ર એશિયામાં માત્ર ગીરમાં જ જોવા મળે છે).

૨. કાઝીરંગા રાષ્ટ્રીય ઉદ્યાન (અસમ):
- સ્થાન: ઉત્તર-પૂર્વ ભારત (અસમ રાજ્ય)
- મુખ્ય વન્યજીવ: એકશિંગી ભારતીય ગેંડો.

૩. જિમ કોર્બેટ રાષ્ટ્રીય ઉદ્યાન (ઉત્તરાખંડ):
- ભારતનું સૌથી પ્રથમ રાષ્ટ્રીય ઉદ્યાન. વાઘ સંરક્ષણ માટે જાણીતું.

૪. સુંદરવન રાષ્ટ્રીય ઉદ્યાન (પશ્ચિમ બંગાળ):
- ગંગા-બ્રહ્મપુત્રાનો મુખત્રિકોણ પ્રદેશ. રોયલ બેંગાલ ટાઇગરનું ઘર.

૫. કાન્હા રાષ્ટ્રીય ઉદ્યાન (મધ્ય પ્રદેશ):
- વાઘ અને ચિત્તલ માટે જાણીતું.

૬. દચીગામ રાષ્ટ્રીય ઉદ્યાન (જમ્મુ અને કાશ્મીર):
- કશ્મીરી હરણ (હંગૂલ) માટે સંરક્ષિત.""",
            keyFormulas = listOf(
                "ગીર (ગુજરાત) ➔ એશિયાઈ સિંહ",
                "કાઝીરંગા (અસમ) ➔ એકશિંગી ગેંડો",
                "કોર્બેટ (ઉત્તરાખંડ) ➔ પ્રથમ રાષ્ટ્રીય ઉદ્યાન",
                "સુંદરવન (પ. બંગાળ) ➔ રોયલ બેંગાલ ટાઈગર"
            ),
            keyPoints = listOf(
                "નકશામાં રાજ્યની ચોક્કસ સરહદની અંદર બિંદુ કરીને નામ લખવું",
                "યોગ્ય સંજ્ઞા સૂચિ (Legend) બનાવવી ફરજિયાત છે",
                "સિંહ માત્ર ગીરમાં અને ગેંડો મુખ્યત્વે અસમ/સુંદરવનમાં જોવા મળે છે"
            ),
            marksWeightage = 4,
            tags = listOf("નકશો", "૪ ગુણ", "રાષ્ટ્રીય ઉદ્યાન", "મોસ્ટ IMP"),
            difficulty = MaterialDifficulty.EASY,
            readTimeMinutes = 3,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "soc_04_dates_facts_formula_sheet",
            subjectId = "social_science",
            subjectName = "સામાજિક વિજ્ઞાન (Social Science)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.FORMULAS_RULES,
            chapterNumber = 0,
            chapterTitle = "ઈતિહાસ, ભૂગોળ & અર્થશાસ્ત્ર — ક્વિક ચાર્ટ & સૂત્ર શીટ",
            title = "ધોરણ ૧૦ સામાજિક વિજ્ઞાન: મહત્વની સાલ, UNESCO સ્થળો, નદી-પાક & આર્થિક સૂત્રો",
            subtitle = "હેતુલક્ષી ૨૪ ગુણ & નકશાપૂર્તિ માટે સંપૂર્ણ વન-પેજર રેફરન્સ PDF",
            content = """૧. અર્થશાસ્ત્રના સૂત્રો અને સૂચકાંક (પ્રકરણ ૧૫ થી ૨૦):
- માથાદીઠ આવક (Per Capita Income) = દેશની કુલ રાષ્ટ્રીય આવક ÷ દેશની કુલ વસ્તી
- HDI (માનવ વિકાસ આંક) ના ૩ આધારસ્તંભ: અપેક્ષિત આયુષ્ય, શિક્ષણ (જ્ઞાન), જીવનધોરણ (માથાદીઠ આવક).
- ૨૦૧૫ માં ભારતનો HDI: 0.609 (ક્રમ ૧૩૦/૧૮૮, પ્રથમ: નોર્વે).
- ગ્રાહક સુરક્ષા: ભારતમાં 'જાગો ગ્રાહક જાગો' (રાષ્ટ્રીય ગ્રાહક દિન: ૨૪ ડિસેમ્બર, વિશ્વ ગ્રાહક દિન: ૧૫ માર્ચ).

૨. ભારતના UNESCO વર્લ્ડ હેરિટેજ સ્થળો (ગુજરાત & ભારત):
- રાણકી વાવ (પાટણ - સોલંકી રાણી ઉદયમતી)
- ચાંપાનેર-પાવાગઢ પુરાતત્વીય ઉદ્યાન (પંચમહાલ)
- અમદાવાદ ઐતિહાસિક શહેર (વર્લ્ડ હેરિટેજ સિટી - ૨૦૧૭)
- ધોળાવીરા (કચ્છ - ત્રિસ્તરીય હડપ્પીય નગર)
- અજંતા-ઈલોરા (મહારાષ્ટ્ર), તાજમહાલ-લાલકિલ્લો (આગ્રા-દિલ્હી), કોણાર્ક સૂર્યમંદિર (ઓડિશા), ખજૂરાહો (MP), હમ્પી (કર્ણાટક).

૩. મહત્વપૂર્ણ બંધારણીય કલમો અને કાયદા:
- કલમ ૫૧(ક): નાગરિકની મૂળભૂત ફરજોમાં વારસાનું જતન.
- વન્યજીવ સુરક્ષા અધિનિયમ: ૧૯૭૨ | પર્યાવરણ સંરક્ષણ ધારો: ૧૯૮૬ | ગ્રાહક સુરક્ષા ધારો: ૧૯૮૬.
- બાળ મજૂરી નાબૂદી: ૧૪ વર્ષથી નીચેના બાળકોને જોખમી કામ પર રાખવા ગેરકાયદેસર.

૪. મુખ્ય બહુહેતુક યોજનાઓ અને નદીઓ:
- ભાખરા-નાંગલ (સતલજ) | હીરાકુડ (મહાનદી) | નાગાર્જુન સાગર (કૃષ્ણા) | સરદાર સરોવર (નર્મદા) | ઉકાઈ-કાકરાપાર (તાપી).""",
            keyFormulas = listOf(
                "માથાદીઠ આવક = રાષ્ટ્રીય આવક ÷ કુલ વસ્તી",
                "HDI ના ૩ ઘટકો: આરોગ્ય + શિક્ષણ + જીવનધોરણ",
                "રાષ્ટ્રીય ગ્રાહક દિન: ૨૪ ડિસેમ્બર | વન્યજીવ ધારો: ૧૯૭૨",
                "સરદાર સરોવર (નર્મદા) | ભાખરા-નાંગલ (સતલજ)"
            ),
            keyPoints = listOf(
                "ખેતીની ક્રાંતિ: હરિયાળી ક્રાંતિ (અનાજ), શ્વેત ક્રાંતિ (દૂધ - ડૉ. વર્ગીસ કુરિયન)",
                "ગુજરાતનાં ૪ UNESCO સ્થળો: ચાંપાનેર, રાણકી વાવ, અમદાવાદ શહેર, ધોળાવીરા",
                "સંપૂર્ણ ચાર્ટ PDF ડાઉનલોડ કરી MCQ અને જોડકાંમાં ૨૪/૨૪ મેળવો"
            ),
            marksWeightage = 24,
            tags = listOf("સામાન્ય જ્ઞાન & સૂત્રો", "સામાજિક વિજ્ઞાન", "PDF ડાઉનલોડ", "HDI"),
            difficulty = MaterialDifficulty.EASY,
            readTimeMinutes = 5,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "soc_05_textbook_pdf_complete",
            subjectId = "social_science",
            subjectName = "સામાજિક વિજ્ઞાન (Social Science)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.TEXTBOOK_PDF,
            chapterNumber = 1,
            chapterTitle = "GSEB ધોરણ ૧૦ સામાજિક વિજ્ઞાન પાઠ્યપુસ્તક",
            title = "ધોરણ ૧૦ સામાજિક વિજ્ઞાન પાઠ્યપુસ્તક — ઈતિહાસ, ભૂગોળ, નાગરિક & અર્થશાસ્ત્ર PDF",
            subtitle = "પાઠ્યપુસ્તક PDF • વારસો, સંસાધનો, કૃષિ, લોકશાહી, આર્થિક વિકાસ અને નકશા",
            content = """ગુજરાત બોર્ડ (GSEB) ધોરણ ૧૦ સામાજિક વિજ્ઞાન સંપૂર્ણ અભ્યાસક્રમ:
• વિભાગ ૧ (ભારતનો વારસો - પ્રકરણ ૧ થી ૭):
  - પ્રાકૃતિક અને સાંસ્કૃતિક વારસો, હસ્તકલા-લલિતકલા (સંગીત, નૃત્ય, નાટ્ય), મોહેં-જો-દડો અને લોથલ-ધોળાવીરા સ્થાપત્ય, વેદો-મહાકાવ્યો અને નાલંદા-વલ્લભી વિદ્યાપીઠ, આર્યભટ્ટ-નાગાર્જુન-ચરક વિજ્ઞાન વારસો, અજંતા-ઈલોરા-તાજમહાલ અને વારસાનું જતન.

• વિભાગ ૨ (ભૂગોળ અને સંસાધનો - પ્રકરણ ૮ થી ૧૪):
  - જમીનના ૮ પ્રકાર, વન અને વન્યજીવ સંસાધન (ગીર, કાઝીરંગા, કોર્બેટ), ભારત: કૃષિ (ધાન્ય, તેલીબિયાં, રોકડિયા પાકો), જળ સંસાધન, ખનીજ અને ઊર્જા, ઉત્પાદન ઉદ્યોગો, પરિવહન અને વ્યાપાર.

• વિભાગ ૩ (અર્થશાસ્ત્ર અને સામાજિક સમસ્યાઓ - પ્રકરણ ૧૫ થી ૨૧):
  - આર્થિક વિકાસ (મિશ્ર અર્થતંત્ર), આર્થિક ઉદારીકરણ અને વૈશ્વિકીકરણ (LPG), ગરીબી અને બેરોજગારી, ભાવવધારો અને ગ્રાહક જાગૃતિ, માનવ વિકાસ, ભારતની સામાજિક સમસ્યાઓ અને પડકારો, સામાજિક પરિવર્તન.""",
            keyFormulas = listOf(
                "૪ મુખ્ય વિભાગો: ઈતિહાસ, ભૂગોળ, અર્થશાસ્ત્ર, નાગરિક",
                "વિભાગ D માં ૪ ગુણનો ભારતનો નકશો ફરજિયાત પૂછાય છે"
            ),
            keyPoints = listOf(
                "વારસાના સ્થળો, જમીન, અભયારણ્ય અને નદી યોજનાઓ નકશા માટે તૈયાર કરવી",
                "સંપૂર્ણ પાઠ્યપુસ્તક સારાંશ PDF ડાઉનલોડ કરી ઓફલાઇન અભ્યાસ કરો"
            ),
            marksWeightage = 80,
            tags = listOf("પાઠ્યપુસ્તક PDF", "સામાજિક વિજ્ઞાન", "GSEB", "ધોરણ ૧૦"),
            difficulty = MaterialDifficulty.EASY,
            readTimeMinutes = 7,
            isBoardExamImp = true
        ),

        // ==========================================
        // ગુજરાતી (GUJARATI FIRST LANGUAGE)
        // ==========================================
        GujaratiStudyMaterialItem(
            id = "guj_01_grammar_samasa",
            subjectId = "gujarati",
            subjectName = "ગુજરાતી (પ્રથમ ભાષા)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.FORMULAS_RULES,
            chapterNumber = 0,
            chapterTitle = "વ્યાકરણ વિભાગ: સમાસ",
            title = "સમાસના પ્રકારો, ઓળખવાની ચાવી અને નિયમો",
            subtitle = "વ્યાકરણ • બોર્ડ પરીક્ષામાં ૨ ગુણનો રોકડો પ્રશ્ન",
            content = """સમાસ એટલે બે કે તેથી વધુ પદો જોડાઈને એક સ્વતંત્ર પદ બને તે પ્રક્રિયા.

૧. દ્વન્દ્વ સમાસ:
- બંને પદો સમાન મોભાના હોય અને વિગ્રહ કરતી વખતે 'અને' અથવા 'કે' મૂકાય.
- ઉદાહરણ: ભાઈ-બહેન (ભાઈ અને બહેન), રાત-દિવસ, દાળ-ભાત, બે-ત્રણ (બે કે ત્રણ).

૨. તત્પુરુષ સમાસ:
- બંને પદો વિભક્તિના પ્રત્યય (એ, ને, થી, માં, નો, ની, નું, ના) થી જોડાયેલા હોય.
- ઉદાહરણ: દેશભક્તિ (દેશ માટે ભક્તિ), ચિંતાતુર (ચિંતાથી આતુર), વનવાસ (વનમાં વાસ).

૩. મધ્યમપદલોપી સમાસ:
- વિગ્રહ કરતી વખતે વચ્ચેનું લુપ્ત થયેલું પદ ઉમેરવું પડે.
- ઉદાહરણ: આગગાડી (આગ વડે ચાલતી ગાડી), ઘોડાગાડી (ઘોડા વડે ખેંચાતી ગાડી), સૂર્યમુખી (સૂર્ય તરફ મુખ રાખનારું ફૂલ).

૪. કર્મધારય સમાસ:
- એક પદ વિશેષણ અને બીજું પદ વિશેષ્ય હોય.
- ઉદાહરણ: મહર્ષિ (મહાન ઋષિ), પરમેશ્વર (પરમ ઈશ્વર), જીવનબાગ (જીવનરૂપી બાગ).

૫. ઉપપદ સમાસ:
- ઉત્તરપદ (છેલ્લું પદ) ક્રિયા દર્શાવતું હોય અને વિગ્રહ કરતાં 'નાર' પ્રત્યય આવે.
- ઉદાહરણ: પંકજ (કાદવમાં જન્મનાર), નર્મદા (આનંદ આપનારી), ગગનચુંબી (ગગનને ચુંબનાર).""",
            keyFormulas = listOf(
                "દ્વન્દ્વ: 'અને' અથવા 'કે' થી વિગ્રહ",
                "તત્પુરુષ: વિભક્તિ પ્રત્યય (નો, ની, નું, ના, થી, માં)",
                "મધ્યમપદલોપી: વચ્ચેનું આખું પદ ઉમેરાય",
                "ઉપપદ: છેલ્લે 'નાર' પ્રત્યય આવે"
            ),
            keyPoints = listOf(
                "સમાસનો વિગ્રહ સાચો કરો એટલે પ્રકાર આપોઆપ ઓળખાઈ જશે",
                "દ્વિગુ સમાસમાં પ્રથમ પદ સંખ્યાવાચક હોય (દા.ત. નવરાત્રિ, ત્રિલોક)",
                "બહુવ્રીહિ સમાસમાં બંને પદો મળીને કોઈ ત્રીજા જ પદનું વિશેષણ બને છે"
            ),
            marksWeightage = 2,
            tags = listOf("વ્યાકરણ", "સમાસ", "૨ ગુણ", "બોર્ડ IMP"),
            difficulty = MaterialDifficulty.EASY,
            readTimeMinutes = 3,
            isBoardExamImp = true
        ),

        GujaratiStudyMaterialItem(
            id = "guj_02_vaishnavjan_poem",
            subjectId = "gujarati",
            subjectName = "ગુજરાતી (પ્રથમ ભાષા)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.THEORY_NOTES,
            chapterNumber = 1,
            chapterTitle = "કાવ્ય ૧: વૈષ્ણવજન",
            title = "કાવ્ય ૧: વૈષ્ણવજન (નરસિંહ મહેતા) - સંપૂર્ણ ભાવાર્થ અને વિશેષતાઓ",
            subtitle = "સાહિત્ય • ગાંધીજીનું અતિપ્રિય ભજન અને બોર્ડ IMP પ્રશ્નો",
            content = """સાહિત્ય પ્રકાર: પદ (ભજન)
કવિ: નરસિંહ મહેતા (આદિ કવિ)

કાવ્ય સાર:
આ પદમાં નરસિંહ મહેતાએ સાચા વૈષ્ણવજન (ભગવાનના સાચા ભક્ત) ના ઉત્તમ લક્ષણો દર્શાવ્યા છે:
૧. પરપીડા જાણે: સાચો ભક્ત અન્ય વ્યક્તિનું દુઃખ સમજે છે અને તેને દૂર કરે છે, છતાં મનમાં ઉપકાર કર્યાનું સહેજ પણ અભિમાન લાવતો નથી.
૨. સકળ લોકમાં વંદન: તે સમસ્ત જગતને વંદન કરે છે, કોઈની નિંદા કરતો નથી અને વાણી, કર્મ તથા મનથી શુદ્ધ રહે છે.
૩. સમદૃષ્ટિ અને તૃષ્ણાત્યાગી: બધા પ્રત્યે સમાન ભાવ રાખે છે, પરસ્ત્રીને માતા સમાન ગણે છે.
૪. અસત્ય વચન ન બોલે: જીભે ક્યારેય અસત્ય બોલતો નથી અને પારકા ધનને હાથ પણ અડાડતો નથી.
૫. મોહ-માયા વ્યાપે નહીં: જેના ચિત્તમાં વૈરાગ્ય દ્રઢ થયો છે, જેનું મન રામનામની ધૂનમાં લીન છે.
૬. ફળશ્રુતિ: નરસિંહ મહેતા કહે છે કે આવા સંત પુરુષનું દર્શન માત્ર કરવાથી સમગ્ર ૭૧ પેઢીનો ઉદ્ધાર થઈ જાય છે.""",
            keyFormulas = listOf(
                "વૈષ્ણવજન = વિષ્ણુનો સાચો ભક્ત",
                "પરદુઃખે ઉપકાર કરે તોયે મન અભિમાન ન આણે રે",
                "૭૧ કુળનો ઉદ્ધાર થાય"
            ),
            keyPoints = listOf(
                "આ પદ ગાંધીજીના દૈનિક પ્રાર્થનાક્રમમાં સ્થાન પામેલું હતું",
                "નરસિંહ મહેતાના પદો ઝૂલણા છંદમાં રચાયેલા છે",
                "સમાનાર્થી: સકળ = બધું/સમસ્ત, તૃષ્ણા = લાલસા/ઈચ્છા"
            ),
            marksWeightage = 4,
            tags = listOf("કાવ્ય", "નરસિંહ મહેતા", "૪ ગુણ", "ભાવાર્થ"),
            difficulty = MaterialDifficulty.EASY,
            readTimeMinutes = 3,
            isBoardExamImp = true
        ),

        // ==========================================
        // ENGLISH (SECOND LANGUAGE)
        // ==========================================
        GujaratiStudyMaterialItem(
            id = "eng_01_grammar_voice",
            subjectId = "english",
            subjectName = "અંગ્રેજી (Second Language)",
            standard = "ધોરણ ૧૦",
            category = MaterialCategory.FORMULAS_RULES,
            chapterNumber = 0,
            chapterTitle = "Grammar Section: Active & Passive Voice",
            title = "Active and Passive Voice Transformation Rules (with Gujarati explanation)",
            subtitle = "Grammar • બોર્ડ પરીક્ષામાં વાક્ય રૂપાંતરણ માટેના સરળ નિયમો",
            content = """Basic Rules for Active to Passive:
૧. Active Voice ના કર્મ (Object) ને Passive માં કર્તા (Subject) બનાવો.
૨. કાળ (Tense) મુજબ યોગ્ય To Be નું રૂપ મૂકો.
૩. મુખ્ય ક્રિયાપદનું હંમેશા ભૂતકૃદંત (Past Participle - V3) મૂકો.
૪. 'by' મૂકીને મૂળ કર્તાનું કર્મ વિભક્તિનું રૂપ મૂકો (I ➔ me, We ➔ us, He ➔ him, She ➔ her, They ➔ them).

Tense Wise Formula:
- Simple Present: Object + am/is/are + V3 + by + Subject
  Example: He writes a letter. ➔ A letter is written by him.
- Simple Past: Object + was/were + V3 + by + Subject
  Example: Sachin played cricket. ➔ Cricket was played by Sachin.
- Simple Future: Object + will/shall be + V3 + by + Subject
  Example: She will sing a song. ➔ A song will be sung by her.
- Present Continuous: Object + am/is/are + being + V3 + by + Subject
  Example: They are watching TV. ➔ TV is being watched by them.
- Present Perfect: Object + have/has + been + V3 + by + Subject
  Example: I have completed the task. ➔ The task has been completed by me.""",
            keyFormulas = listOf(
                "Active: Subject + Verb + Object",
                "Passive: Object + Helping Verb + V3 + by + Subject",
                "Continuous ➔ 'being' ઉમેરવું",
                "Perfect ➔ 'been' ઉમેરવું"
            ),
            keyPoints = listOf(
                "Passive Voice માં હંમેશા ક્રિયાપદનું ત્રીજું રૂપ (V3) જ આવે",
                "અકર્મક ક્રિયાપદો (Intransitive Verbs - જેમ કે go, sleep, come) નું Passive થતું નથી",
                "Let વાળા આજ્ઞાર્થ વાક્યો: Let + Object + be + V3"
            ),
            marksWeightage = 2,
            tags = listOf("English Grammar", "Voice", "Rules", "Board IMP"),
            difficulty = MaterialDifficulty.MEDIUM,
            readTimeMinutes = 4,
            isBoardExamImp = true
        )
    )

    fun getSubjectsForHub(standard: String): List<SubjectMaterialInfo> {
        val repoSubjects = StudyRepository.getSubjectsForStandard(standard)
        return repoSubjects.map { sub ->
            val cat = PaperGeneratorRepository.getSubjectCategory(sub.name, sub.id)
            val (colorHex, defaultBadge) = when (cat) {
                "math" -> "#FF5722" to "સૂત્રો & ગણતરી 📐"
                "physics" -> "#0284C7" to "ભૌતિક નિયમો ⚡"
                "chemistry" -> "#0D9488" to "રાસાયણિક સમીકરણ 🧪"
                "biology" -> "#16A34A" to "જૈવિક આકૃતિઓ 🧬"
                "science" -> "#059669" to "આકૃતિ & પ્રયોગો 🔬"
                "evs" -> "#15803D" to "પર્યાવરણ & આસપાસ 🌿"
                "social_science" -> "#D97706" to "નકશા & વારસો 🗺️"
                "economics" -> "#7C3AED" to "આલેખ & અર્થતંત્ર 📊"
                "commerce" -> "#B45309" to "સંચાલન & વ્યવસ્થા 💼"
                "gujarati" -> "#E11D48" to "વ્યાકરણ & સાહિત્ય 📖"
                "english" -> "#7C3AED" to "Grammar & Prose ✍️"
                "sanskrit" -> "#CA8A04" to "શ્લોક & વ્યાકરણ 🕉️"
                "hindi" -> "#2563EB" to "મુહાવરે & વ્યાકરણ 🇮🇳"
                else -> "#475569" to "પાઠ્યપુસ્તક નોંધ 📚"
            }
            val cleanGujName = sub.name.substringBefore("(").trim()
            SubjectMaterialInfo(
                subjectId = sub.id,
                subjectName = sub.name,
                gujaratiName = cleanGujName,
                englishName = cat.replace("_", " ").replaceFirstChar { it.uppercase() },
                iconName = sub.iconName,
                colorHex = colorHex,
                badgeText = defaultBadge,
                totalChapters = sub.chapters.size
            )
        }
    }

    /**
     * Generates authentic GSEB Study Hub materials for ANY standard (1-12) directly from StudyRepository textbooks
     * plus TextbookQuestionBank Swadhyay solutions, combined with curated Std 10 items when viewing Std 10.
     */
    fun getMaterialsForStandard(
        standard: String,
        subjectId: String?,
        category: MaterialCategory,
        query: String
    ): List<GujaratiStudyMaterialItem> {
        val normStd = PaperGeneratorRepository.normalizeStandard(standard)
        val repoSubjects = StudyRepository.getSubjectsForStandard(standard)

        val generatedItems = mutableListOf<GujaratiStudyMaterialItem>()

        // 1. Include curated master items only when viewing Std 10 (remap subjectId if needed)
        if (normStd == "10") {
            generatedItems.addAll(masterStudyMaterials)
        }

        // 2. Build structured study material items from every textbook chapter & topic in this standard
        repoSubjects.forEach { subject ->
            val cat = PaperGeneratorRepository.getSubjectCategory(subject.name, subject.id)
            subject.chapters.forEachIndexed { chIdx, chapter ->
                val chNum = chIdx + 1
                chapter.topics.forEach { topic ->
                    val topicLower = (topic.name + " " + topic.content).lowercase()
                    val topicCategory = when {
                        topicLower.contains("સૂત્ર") || topicLower.contains("પ્રમેય") ||
                            topicLower.contains("સમીકરણ") || topicLower.contains("વ્યાકરણ") ||
                            topicLower.contains("grammar") || topicLower.contains("formula") -> MaterialCategory.FORMULAS_RULES
                        else -> MaterialCategory.THEORY_NOTES
                    }

                    // Avoid duplicating identical chapter/title if already curated in Std 10
                    val alreadyExists = generatedItems.any {
                        it.chapterTitle.equals(chapter.title, ignoreCase = true) &&
                            it.title.equals(topic.name, ignoreCase = true)
                    }
                    if (!alreadyExists) {
                        val rawExtractedFormulas = topic.content.lines()
                            .map { it.trim().removePrefix("•").removePrefix("-").trim() }
                            .filter { line ->
                                line.length in 5..90 && (line.contains("=") || line.contains("→") || line.contains("સૂત્ર"))
                            }
                            .take(4)
                        val extractedFormulas = if (rawExtractedFormulas.isEmpty() && topicCategory == MaterialCategory.FORMULAS_RULES) {
                            topic.keyPoints.take(3)
                        } else {
                            rawExtractedFormulas
                        }

                        generatedItems.add(
                            GujaratiStudyMaterialItem(
                                id = "${subject.id}_${chapter.id}_${topic.id}",
                                subjectId = subject.id,
                                subjectName = subject.name,
                                standard = subject.standard,
                                category = topicCategory,
                                chapterNumber = chNum,
                                chapterTitle = chapter.title,
                                title = topic.name,
                                subtitle = "${subject.standard} • GSEB પાઠ્યપુસ્તક (${chapter.title})",
                                content = topic.content,
                                keyFormulas = extractedFormulas,
                                keyPoints = topic.keyPoints,
                                marksWeightage = null,
                                tags = listOf(subject.standard, "પાઠ્યપુસ્તક", topicCategory.gujaratiLabel),
                                difficulty = MaterialDifficulty.MEDIUM,
                                readTimeMinutes = maxOf(2, topic.content.length / 250),
                                isBoardExamImp = normStd == "10" || normStd == "12"
                            )
                        )
                    }
                }

                // 3. Add Textbook Swadhyay Q&A card if curated answers exist for this chapter
                val swadhyayList = TextbookQuestionBank.getSwadhyayForChapter(normStd, cat, chapter.title)
                if (swadhyayList.isNotEmpty()) {
                    val qaContent = swadhyayList.mapIndexed { idx, (q, a) ->
                        "પ્રશ્ન ${idx + 1}: $q\nઉત્તર: $a"
                    }.joinToString("\n\n")

                    generatedItems.add(
                        GujaratiStudyMaterialItem(
                            id = "${subject.id}_${chapter.id}_swadhyay",
                            subjectId = subject.id,
                            subjectName = subject.name,
                            standard = subject.standard,
                            category = MaterialCategory.SWADHYAY_SOLUTIONS,
                            chapterNumber = chNum,
                            chapterTitle = chapter.title,
                            title = "${chapter.title} — સ્વાધ્યાય પ્રશ્નોત્તર",
                            subtitle = "GSEB પાઠ્યપુસ્તક સ્વાધ્યાયના આદર્શ ઉત્તરો (${swadhyayList.size} પ્રશ્નો)",
                            content = qaContent,
                            keyPoints = swadhyayList.map { "${it.first.take(55)} ➔ ${it.second.take(45)}" },
                            marksWeightage = null,
                            tags = listOf("સ્વાધ્યાય", subject.standard, "પ્રશ્નોત્તર"),
                            difficulty = MaterialDifficulty.EASY,
                            readTimeMinutes = 3,
                            isBoardExamImp = true
                        )
                    )
                }

                // 4. Generate a downloadable Chapter Textbook PDF item per chapter
                val chapterAlreadyPdf = generatedItems.any {
                    it.category == MaterialCategory.TEXTBOOK_PDF &&
                        it.subjectId == subject.id &&
                        it.chapterNumber == chNum &&
                        it.chapterTitle.equals(chapter.title, ignoreCase = true)
                }
                if (!chapterAlreadyPdf && chapter.topics.isNotEmpty()) {
                    val mergedChapterBody = buildString {
                        appendLine("ગુજરાત માધ્યમિક શિક્ષણ બોર્ડ (GSEB) — ${subject.standard}")
                        appendLine("${subject.name} • ${chapter.title}")
                        appendLine()
                        chapter.topics.forEachIndexed { tIdx, topic ->
                            appendLine("${tIdx + 1}. ${topic.name}")
                            appendLine(topic.content.trim())
                            if (topic.keyPoints.isNotEmpty()) {
                                appendLine("• મુખ્ય મુદ્દા: ${topic.keyPoints.joinToString(" | ")}")
                            }
                            appendLine()
                        }
                        if (swadhyayList.isNotEmpty()) {
                            appendLine("--- પાઠ્યપુસ્તક સ્વાધ્યાય પ્રશ્નોત્તર ---")
                            swadhyayList.forEachIndexed { qIdx, (q, a) ->
                                appendLine("પ્ર.${qIdx + 1}: $q")
                                appendLine("ઉત્તર: $a")
                                appendLine()
                            }
                        }
                    }.trim()

                    val mergedKeyPoints = chapter.topics.flatMap { it.keyPoints }.distinct().take(6)
                    val mergedFormulas = chapter.topics.flatMap { t ->
                        t.content.lines()
                            .map { it.trim().removePrefix("•").removePrefix("-").trim() }
                            .filter { line -> line.length in 5..85 && (line.contains("=") || line.contains("→") || line.contains("સૂત્ર")) }
                    }.distinct().take(5)

                    generatedItems.add(
                        GujaratiStudyMaterialItem(
                            id = "${subject.id}_${chapter.id}_textbook_pdf",
                            subjectId = subject.id,
                            subjectName = subject.name,
                            standard = subject.standard,
                            category = MaterialCategory.TEXTBOOK_PDF,
                            chapterNumber = chNum,
                            chapterTitle = chapter.title,
                            title = "${chapter.title} — પાઠ્યપુસ્તક & સ્વાધ્યાય PDF",
                            subtitle = "${subject.standard} • સંપૂર્ણ પ્રકરણ નોંધ (${chapter.topics.size} મુદ્દા) • ડાઉનલોડ કરી શકાય તેવી PDF",
                            content = mergedChapterBody,
                            keyFormulas = mergedFormulas,
                            keyPoints = mergedKeyPoints,
                            marksWeightage = null,
                            tags = listOf("પાઠ્યપુસ્તક PDF", subject.standard, subject.name.substringBefore("(").trim()),
                            difficulty = MaterialDifficulty.EASY,
                            readTimeMinutes = maxOf(3, mergedChapterBody.length / 260),
                            isBoardExamImp = normStd == "10" || normStd == "12"
                        )
                    )
                }
            }
        }

        // Filter by subjectId (matches exact ID or canonical category)
        val selectedSubObj = repoSubjects.find { it.id == subjectId }
        val selectedCat = when {
            subjectId.isNullOrBlank() || subjectId == "all" -> null
            selectedSubObj != null -> PaperGeneratorRepository.getSubjectCategory(selectedSubObj.name, selectedSubObj.id)
            else -> PaperGeneratorRepository.getSubjectCategory("", subjectId)
        }

        val subjectFiltered = if (selectedCat == null) {
            generatedItems
        } else {
            generatedItems.filter { item ->
                item.subjectId.equals(subjectId, ignoreCase = true) ||
                    PaperGeneratorRepository.getSubjectCategory(item.subjectName, item.subjectId) == selectedCat
            }
        }

        // Filter by category
        val categoryFiltered = when (category) {
            MaterialCategory.ALL -> subjectFiltered
            MaterialCategory.QUICK_REVISION -> {
                val direct = subjectFiltered.filter { it.category == MaterialCategory.QUICK_REVISION }
                if (direct.isNotEmpty()) direct else subjectFiltered.filter { it.keyPoints.isNotEmpty() }
            }
            MaterialCategory.IMP_QUESTIONS -> {
                val direct = subjectFiltered.filter { it.category == MaterialCategory.IMP_QUESTIONS || it.category == MaterialCategory.SWADHYAY_SOLUTIONS }
                direct.ifEmpty { subjectFiltered }
            }
            else -> subjectFiltered.filter { it.category == category }
        }

        // Filter by search query
        val q = query.trim().lowercase()
        return if (q.isBlank()) {
            categoryFiltered
        } else {
            categoryFiltered.filter {
                it.title.lowercase().contains(q) ||
                    it.chapterTitle.lowercase().contains(q) ||
                    it.subtitle.lowercase().contains(q) ||
                    it.content.lowercase().contains(q) ||
                    it.tags.any { tag -> tag.lowercase().contains(q) } ||
                    it.keyFormulas.any { f -> f.lowercase().contains(q) } ||
                    it.keyPoints.any { kp -> kp.lowercase().contains(q) } ||
                    it.subjectName.lowercase().contains(q)
            }
        }
    }

    fun getMaterialsForSubject(subjectId: String): List<GujaratiStudyMaterialItem> {
        val cleanId = subjectId.lowercase()
        return masterStudyMaterials.filter {
            it.subjectId.lowercase() == cleanId ||
            (cleanId.contains("math") && it.subjectId == "math") ||
            (cleanId.contains("sci") && !cleanId.contains("soc") && it.subjectId == "science") ||
            (cleanId.contains("soc") && it.subjectId == "social_science") ||
            (cleanId.contains("guj") && it.subjectId == "gujarati") ||
            (cleanId.contains("eng") && it.subjectId == "english") ||
            (cleanId.contains("sans") && it.subjectId == "sanskrit") ||
            (cleanId.contains("hin") && it.subjectId == "hindi")
        }
    }

    fun getMaterialsByCategory(subjectId: String?, category: MaterialCategory): List<GujaratiStudyMaterialItem> {
        val pool = if (subjectId.isNullOrBlank() || subjectId == "all") {
            masterStudyMaterials
        } else {
            getMaterialsForSubject(subjectId)
        }

        return if (category == MaterialCategory.ALL) {
            pool
        } else {
            pool.filter { it.category == category }
        }
    }

    fun searchMaterials(query: String, subjectId: String?): List<GujaratiStudyMaterialItem> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return getMaterialsByCategory(subjectId, MaterialCategory.ALL)

        val pool = if (subjectId.isNullOrBlank() || subjectId == "all") {
            masterStudyMaterials
        } else {
            getMaterialsForSubject(subjectId)
        }

        return pool.filter {
            it.title.lowercase().contains(q) ||
            it.chapterTitle.lowercase().contains(q) ||
            it.subtitle.lowercase().contains(q) ||
            it.content.lowercase().contains(q) ||
            it.tags.any { tag -> tag.lowercase().contains(q) } ||
            it.keyFormulas.any { f -> f.lowercase().contains(q) } ||
            it.subjectName.lowercase().contains(q)
        }
    }
}
