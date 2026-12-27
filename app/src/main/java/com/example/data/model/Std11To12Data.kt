package com.example.data.model

/**
 * Gujarat Secondary and Higher Secondary Education Board (GSEB / GSSTB)
 * Official Textbooks Data for Standard 11 & Standard 12 (ધોરણ ૧૧ અને ૧૨ - ઉચ્ચતર માધ્યમિક)
 */
object Std11To12Data {

    // ==========================================
    // ધોરણ ૧૧ (STANDARD 11 - GSEB ઉચ્ચતર માધ્યમિક)
    // ==========================================
    val std11Subjects = listOf(
        Subject(
            id = "std11_math",
            name = "ગણિત (Mathematics - Std 11)",
            iconName = "functions",
            colorHex = "#FF5722",
            standard = "ધોરણ ૧૧",
            chapters = listOf(
                Chapter(
                    id = "std11_math_ch1",
                    title = "પ્રકરણ ૧: ગણ (Sets)",
                    topics = listOf(
                        Topic(
                            id = "std11_math_ch1_t1",
                            name = "૧. ગણની યાદીની અને ગુણધર્મની રીત, ઉપગણ, યોગ અને છેદ",
                            content = """• ગણ (Set): સુવ્યાખ્યાયિત વસ્તુઓનો સમૂહ. (દા.ત. N, Z, Q, R).
• યાદીની રીત: A = {1, 2, 3, 4}, ગુણધર્મની રીત: A = {x : x ∈ N, x < 5}.
• ખાલી ગણ (∅): જે ગણમાં એક પણ સભ્ય ન હોય.
• ઉપગણ (Subset A ⊆ B): ગણ A નો દરેક ઘટક ગણ B માં હોય. જો n(A) = m હોય તો ઉપગણોની સંખ્યા = 2^m.
• યોગ ગણ (A ∪ B) અને છેદ ગણ (A ∩ B): n(A ∪ B) = n(A) + n(B) - n(A ∩ B).
• દ-મોર્ગનના નિયમો: (A ∪ B)' = A' ∩ B' અને (A ∩ B)' = A' ∪ B'.""",
                            keyPoints = listOf("ઘાત ગણ P(A) ના ઘટકોની સંખ્યા = 2^n", "n(A ∪ B) = n(A) + n(B) - n(A ∩ B)", "દ-મોર્ગનના નિયમો: (A∪B)' = A'∩B'")
                        )
                    )
                ),
                Chapter(
                    id = "std11_math_ch2",
                    title = "પ્રકરણ ૨: સંબંધ અને વિધેય (Relations & Functions)",
                    topics = listOf(
                        Topic(
                            id = "std11_math_ch2_t1",
                            name = "૧. કાર્તેઝિયન ગુણાકાર, પ્રદેશ, સહપ્રદેશ અને વિસ્તાર",
                            content = """• બે અરિક્ત ગણ A અને B નો કાર્તેઝિયન ગુણાકાર A × B = {(a, b) : a ∈ A, b ∈ B}.
• જો n(A) = p અને n(B) = q હોય, તો n(A × B) = pq અને A થી B ના કુલ સંબંધોની સંખ્યા = 2^(pq).
• વિધેય (Function): પ્રદેશના દરેક ઘટકને સહપ્રદેશમાં અનન્ય પ્રતિબિંબ મળે.
• વિધેયોના પ્રકાર: તદેવ વિધેય f(x)=x, અચળ વિધેય f(x)=c, માનાંક વિધેય f(x)=|x|, મહત્તમ પૂર્ણાંક વિધેય [x].""",
                            keyPoints = listOf("n(A × B) = n(A) × n(B)", "કુલ સંબંધોની સંખ્યા = 2^(pq)", "વિસ્તાર હંમેશા સહપ્રદેશનો ઉપગણ હોય છે")
                        )
                    )
                ),
                Chapter(
                    id = "std11_math_ch3",
                    title = "પ્રકરણ ૩: ત્રિકોણમિતીય વિધેયો (Trigonometric Functions)",
                    topics = listOf(
                        Topic(
                            id = "std11_math_ch3_t1",
                            name = "૧. રેડિયન માપ અને સરવાળા-બાદબાકીનાં સૂત્રો",
                            content = """• રેડિયન અને અંશ સંબંધ: π રેડિયન = 180°, 1 રેડિયન ≈ 57° 16'.
• ચાપની લંબાઈ l = rθ (જ્યાં θ રેડિયનમાં છે).
• મુખ્ય સૂત્રો:
  - sin(A ± B) = sinA cosB ± cosA sinB
  - cos(A ± B) = cosA cosB ∓ sinA sinB
  - sin 2x = 2 sinx cosx = 2tanx / (1 + tan²x)
  - cos 2x = cos²x - sin²x = 2cos²x - 1 = 1 - 2sin²x""",
                            keyPoints = listOf("રેડિયન માપ = (π / 180) × અંશ માપ", "l = rθ", "sin²x + cos²x = 1")
                        )
                    )
                ),
                Chapter(
                    id = "std11_math_ch5",
                    title = "પ્રકરણ ૪: સંકર સંખ્યાઓ અને દ્વિઘાત સમીકરણો",
                    topics = listOf(
                        Topic(
                            id = "std11_math_ch5_t1",
                            name = "૧. કાલ્પનિક એકમ i, અનુબદ્ધ સંકર સંખ્યા અને માનાંક",
                            content = """• i = √(-1), i² = -1, i³ = -i, i⁴ = 1.
• સંકર સંખ્યા z = a + ib માં a વાસ્તવિક ભાગ Re(z) અને b કાલ્પનિક ભાગ Im(z) છે.
• અનુબદ્ધ સંકર સંખ્યા z̄ = a - ib અને માનાંક |z| = √(a² + b²).
• ગુણાકાર વ્યસ્ત z⁻¹ = z̄ / |z|².""",
                            keyPoints = listOf("i² = -1 અને i⁴ = 1", "|z| = √(a² + b²)", "z · z̄ = |z|²")
                        )
                    )
                ),
                Chapter(
                    id = "std11_math_ch12",
                    title = "પ્રકરણ ૧૨: લક્ષ અને વિકલન (Limits & Derivatives)",
                    topics = listOf(
                        Topic(
                            id = "std11_math_ch12_t1",
                            name = "૧. પ્રમાણિત લક્ષ સૂત્રો અને વિકલનના નિયમો",
                            content = """• lim(x→a) (x^n - a^n)/(x - a) = n · a^(n-1).
• lim(θ→0) (sinθ / θ) = 1.
• વિકલનના મૂળભૂત સૂત્રો:
  - d/dx (x^n) = n · x^(n-1)
  - d/dx (sin x) = cos x, d/dx (cos x) = -sin x
  - ગુણાકારનો નિયમ: (uv)' = u'v + uv'
  - ભાગાકારનો નિયમ: (u/v)' = (u'v - uv') / v²""",
                            keyPoints = listOf("d/dx (અચળ) = 0", "d/dx (x^n) = n·x^(n-1)", "lim(x→0) sinx/x = 1")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std11_math_quiz",
                    title = "ધોરણ ૧૧ ગણિત પાઠ્યપુસ્તક કસોટી",
                    questions = listOf(
                        Question("જો n(A) = 3 હોય, તો ગણ A ના કુલ ઉપગણોની સંખ્યા કેટલી થાય?", listOf("8", "6", "9", "3"), 0, "કુલ ઉપગણોની સંખ્યા = 2^n = 2³ = 8."),
                        Question("π રેડિયન બરાબર કેટલા અંશ થાય?", listOf("180°", "90°", "360°", "270°"), 0, "π રેડિયન = 180° થાય છે."),
                        Question("i⁴ ની કિંમત કેટલી થાય?", listOf("1", "-1", "i", "-i"), 0, "i² = -1 હોવાથી i⁴ = (-1)² = 1 થાય.")
                    )
                )
            )
        ),
        Subject(
            id = "std11_physics",
            name = "ભૌતિકવિજ્ઞાન (Physics - Std 11)",
            iconName = "science",
            colorHex = "#059669",
            standard = "ધોરણ ૧૧",
            chapters = listOf(
                Chapter(
                    id = "std11_phy_ch1",
                    title = "પ્રકરણ ૧: એકમો અને માપન (Units & Measurements)",
                    topics = listOf(
                        Topic(
                            id = "std11_phy_ch1_t1",
                            name = "૧. SI એકમ પદ્ધતિ અને પારિમાણિક સૂત્રો",
                            content = """• ૭ મૂળભૂત SI રાશિઓ: લંબાઈ (m), દળ (kg), સમય (s), વિદ્યુતપ્રવાહ (A), થર્મોડાયનેમિક તાપમાન (K), દ્રવ્યનો જથ્થો (mol), જ્યોતિ તીવ્રતા (cd).
• પારિમાણિક સૂત્રો (Dimensional Formula):
  - વેગ = [M⁰L¹T⁻¹]
  - પ્રવેગ = [M⁰L¹T⁻²]
  - બળ (F = ma) = [M¹L¹T⁻²]
  - કાર્ય / ઊર્જા = [M¹L²T⁻²]""",
                            keyPoints = listOf("૭ મૂળભૂત SI એકમો અને ૨ પૂરક એકમો (રેડિયન, સ્ટેરેડિયન)", "બળનું પારિમાણિક સૂત્ર [M¹L¹T⁻²]", "૧ પ્રકાશવર્ષ = 9.46 × 10¹⁵ m")
                        )
                    )
                ),
                Chapter(
                    id = "std11_phy_ch2",
                    title = "પ્રકરણ ૨: સુરેખ પથ પર ગતિ (Motion in a Straight Line)",
                    topics = listOf(
                        Topic(
                            id = "std11_phy_ch2_t1",
                            name = "૧. અચળ પ્રવેગી ગતિના સમીકરણો",
                            content = """• અચળ પ્રવેગી ગતિના ત્રણ મુખ્ય સમીકરણો:
  ૧. v = v₀ + at
  ૨. x = v₀t + ½at²
  ૩. v² - v₀² = 2ax
• વેગ-સમય (v-t) આલેખનો ઢાળ પ્રવેગ આપે છે અને આલેખ નીચેનું ક્ષેત્રફળ સ્થાનાંતર આપે છે.""",
                            keyPoints = listOf("v = v₀ + at", "x = v₀t + ½at²", "v² - v₀² = 2ax")
                        )
                    )
                ),
                Chapter(
                    id = "std11_phy_ch4",
                    title = "પ્રકરણ ૪: ગતિના નિયમો (Laws of Motion)",
                    topics = listOf(
                        Topic(
                            id = "std11_phy_ch4_t1",
                            name = "૧. ન્યૂટનના ગતિના ત્રણ નિયમો અને વેગમાન સંરક્ષણ",
                            content = """• પ્રથમ નિયમ (જડત્વ): બાહ્ય અસંતુલિત બળ ન લાગે ત્યાં સુધી પદાર્થ સ્થિર કે અચળ વેગી ગતિ જાળવી રાખે છે.
• બીજો નિયમ: વેગમાનના ફેરફારનો સમય દર બાહ્ય બળના સમપ્રમાણમાં હોય છે (F = ma = dp/dt).
• ત્રીજો નિયમ: આઘાત અને પ્રત્યાઘાત સમાન મૂલ્યના અને પરસ્પર વિરુદ્ધ દિશામાં હોય છે.
• સ્થિત ઘર્ષણબળ: f_s ≤ μ_s N.""",
                            keyPoints = listOf("F = dp/dt = ma (SI એકમ: ન્યૂટન)", "જડત્વનો ગુણધર્મ દળ પર આધાર રાખે", "બાહ્ય બળ શૂન્ય હોય તો કુલ વેગમાન અચળ રહે")
                        )
                    )
                ),
                Chapter(
                    id = "std11_phy_ch7",
                    title = "પ્રકરણ ૭: ગુરુત્વાકર્ષણ (Gravitation)",
                    topics = listOf(
                        Topic(
                            id = "std11_phy_ch7_t1",
                            name = "૧. કેપ્લરના નિયમો, G, g અને નિષ્ક્રમણ ઝડપ",
                            content = """• ન્યૂટનનો સાર્વત્રિક નિયમ: F = G(m₁m₂)/r² જ્યાં G = 6.67 × 10⁻¹¹ N·m²/kg².
• પૃથ્વીની સપાટી પર ગુરુત્વપ્રવેગ g = GM/R² ≈ 9.8 m/s².
• નિષ્ક્રમણ ઝડપ (Escape Speed): v_e = √(2gR) ≈ 11.2 km/s.""",
                            keyPoints = listOf("G = 6.67 × 10⁻¹¹ N·m²/kg²", "પૃથ્વી પર નિષ્ક્રમણ ઝડપ = 11.2 km/s", "કેપ્લરનો ત્રીજો નિયમ: T² ∝ a³")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std11_phy_quiz",
                    title = "ધોરણ ૧૧ ભૌતિકવિજ્ઞાન કસોટી",
                    questions = listOf(
                        Question("બળનું પારિમાણિક સૂત્ર કયું છે?", listOf("[M¹L¹T⁻²]", "[M¹L²T⁻²]", "[M⁰L¹T⁻¹]", "[M¹L¹T⁻¹]"), 0, "F = ma મુજબ દળ [M¹] અને પ્રવેગ [L¹T⁻²] હોવાથી [M¹L¹T⁻²] થાય."),
                        Question("પૃથ્વીની સપાટી પરથી પદાર્થની નિષ્ક્રમણ ઝડપ (Escape Speed) કેટલી છે?", listOf("11.2 km/s", "9.8 km/s", "7.9 km/s", "33.2 km/s"), 0, "પૃથ્વી માટે v_e = √(2gR) ≈ 11.2 km/s હોય છે.")
                    )
                )
            )
        ),
        Subject(
            id = "std11_chemistry",
            name = "રસાયણવિજ્ઞાન (Chemistry - Std 11)",
            iconName = "science",
            colorHex = "#0D9488",
            standard = "ધોરણ ૧૧",
            chapters = listOf(
                Chapter(
                    id = "std11_chem_ch1",
                    title = "પ્રકરણ ૧: રસાયણવિજ્ઞાનની કેટલીક પાયાની સંકલ્પનાઓ",
                    topics = listOf(
                        Topic(
                            id = "std11_chem_ch1_t1",
                            name = "૧. મોલ સંકલ્પના, એવોગેડ્રો અંક અને મોલારિટી",
                            content = """• ૧ મોલ = 6.022 × 10²³ કણો (એવોગેડ્રો અચળાંક N_A).
• મોલ (n) = આપેલ દળ (g) / આણ્વીય દળ (g/mol).
• મોલારિટી (M) = દ્રાવ્યના મોલ / દ્રાવણનું કદ (લીટરમાં).
• મોલાલિટી (m) = દ્રાવ્યના મોલ / દ્રાવકનું દળ (કિગ્રામાં) — તાપમાનથી સ્વતંત્ર છે.""",
                            keyPoints = listOf("N_A = 6.022 × 10²³ mol⁻¹", "મોલાલિટી તાપમાન પર આધાર રાખતી નથી", "STP એ ૧ મોલ વાયુનું કદ ૨૨.૪ લીટર")
                        )
                    )
                ),
                Chapter(
                    id = "std11_chem_ch2",
                    title = "પ્રકરણ ૨: પરમાણુનું બંધારણ (Structure of Atom)",
                    topics = listOf(
                        Topic(
                            id = "std11_chem_ch2_t1",
                            name = "૧. ક્વોન્ટમ આંક, બોહર મોડેલ અને ઓફબાઉ નિયમ",
                            content = """• ૪ ક્વોન્ટમ આંકો: મુખ્ય (n), કોણીય વેગમાન (l = 0..n-1), ચુંબકીય (m_l = -l..+l), સ્પિન (m_s = ±1/2).
• પૌલીનો નિષેધ નિયમ: કોઈ એક કક્ષકમાં વધુમાં વધુ ૨ ઇલેક્ટ્રોન વિરુદ્ધ સ્પિન સાથે રહી શકે.
• હુંડનો મહત્તમ ભ્રમણ ગુણકતાનો નિયમ અને ઓફબાઉ (n + l) નિયમ.""",
                            keyPoints = listOf("s, p, d, f કક્ષકો માટે l = 0, 1, 2, 3", "ઓફબાઉ નિયમ: કક્ષકો ઓછી ઊર્જાથી વધુ ઊર્જા તરફ ભરાય", "ડી-બ્રોગ્લી: λ = h/mv")
                        )
                    )
                ),
                Chapter(
                    id = "std11_chem_ch3",
                    title = "પ્રકરણ ૩: તત્વોનું વર્ગીકરણ અને ગુણધર્મોમાં આવર્તિતા",
                    topics = listOf(
                        Topic(
                            id = "std11_chem_ch3_t1",
                            name = "૧. આધુનિક આવર્ત નિયમ અને આવર્ત વલણો",
                            content = """• આધુનિક આવર્ત નિયમ (મોસેલે): તત્વોના ગુણધર્મો તેમના પરમાણ્વીય ક્રમાંક (Z) ના આવર્તનીય વિધેય છે.
• સમૂહમાં ઉપરથી નીચે જતાં પરમાણ્વીય ત્રિજ્યા વધે છે અને આયનીકરણ એન્થાલ્પી ઘટે છે.
• આવર્તમાં ડાબેથી જમણે જતાં વિદ્યુતઋણતા વધે છે (ફ્લોરિન F ની સૌથી વધુ 4.0).""",
                            keyPoints = listOf("આધુનિક આવર્ત કોષ્ટકમાં ૧૮ સમૂહ અને ૭ આવર્ત છે", "ફ્લોરિન સૌથી વધુ વિદ્યુતઋણ તત્વ છે", "ક્લોરિનની ઇલેક્ટ્રોન પ્રાપ્તિ એન્થાલ્પી સૌથી વધુ ઋણ છે")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std11_chem_quiz",
                    title = "ધોરણ ૧૧ રસાયણવિજ્ઞાન કસોટી",
                    questions = listOf(
                        Question("નીચેનામાંથી કયો સાંદ્રતા એકમ તાપમાન પર આધાર રાખતો નથી?", listOf("મોલાલિટી (m)", "મોલારિટી (M)", "નોર્માલિટી (N)", "ફોર્માલિટી"), 0, "મોલાલિટી દ્રાવકના દળ (kg) પર આધારિત હોવાથી તાપમાનથી સ્વતંત્ર છે."),
                        Question("સૌથી વધુ વિદ્યુતઋણ તત્વ કયું છે?", listOf("ફ્લોરિન (F)", "ક્લોરિન (Cl)", "ઓક્સિજન (O)", "નાઇટ્રોજન (N)"), 0, "પૌલિંગ માપક્રમ મુજબ ફ્લોરિનની વિદ્યુતઋણતા 4.0 સૌથી વધુ છે.")
                    )
                )
            )
        ),
        Subject(
            id = "std11_biology",
            name = "જીવવિજ્ઞાન (Biology - Std 11)",
            iconName = "eco",
            colorHex = "#16A34A",
            standard = "ધોરણ ૧૧",
            chapters = listOf(
                Chapter(
                    id = "std11_bio_ch1",
                    title = "પ્રકરણ ૧: સજીવ વિશ્વ અને જૈવિક વર્ગીકરણ",
                    topics = listOf(
                        Topic(
                            id = "std11_bio_ch1_t1",
                            name = "૧. દ્વિનામી નામકરણ અને પાંચ સૃષ્ટિ વર્ગીકરણ",
                            content = """• કેરોલસ લિનિયસે દ્વિનામી નામકરણ પદ્ધતિ આપી (દા.ત. આંબો: Mangifera indica, મનુષ્ય: Homo sapiens).
• આર. એચ. વ્હિટેકર (1969) ની ૫ સૃષ્ટિઓ: મોનેરા, પ્રોટિસ્ટા, ફૂગ (Fungi), વનસ્પતિ સૃષ્ટિ અને પ્રાણી સૃષ્ટિ.""",
                            keyPoints = listOf("વર્ગીકરણનો પાયાનો એકમ: જાતિ (Species)", "પાંચ સૃષ્ટિ વર્ગીકરણ વ્હિટેકરે આપ્યું", "બેક્ટેરિયા મોનેરા સૃષ્ટિમાં આવે")
                        )
                    )
                ),
                Chapter(
                    id = "std11_bio_ch8",
                    title = "પ્રકરણ ૮: કોષ: જીવનનો એકમ (Cell: The Unit of Life)",
                    topics = listOf(
                        Topic(
                            id = "std11_bio_ch8_t1",
                            name = "૧. કોષીય અંગિકાઓ અને ફ્લૂઇડ મોઝેઇક મોડેલ",
                            content = """• કોષવાદ: સ્ક્લાઇડન અને શ્વાન (રુડોલ્ફ વિર્કો: Omnis cellula-e cellula).
• કોષરસપટલનું ફ્લૂઇડ મોઝેઇક મોડેલ (સિંગર અને નિકોલસન - 1972).
• કણાભસૂત્ર (Mitochondria): કોષનું ઊર્જાઘર (ATP ઉત્પાદન). લાયસોસોમ: આત્મઘાતી કોથળી.""",
                            keyPoints = listOf("કણાભસૂત્ર = ATP નું ઊર્જાઘર", "હરિતકણમાં પ્રકાશસંશ્લેષણ થાય છે", "આદિકોષકેન્દ્રીમાં 70S અને સુકોષકેન્દ્રીમાં 80S રિબોઝોમ્સ હોય છે")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std11_bio_quiz",
                    title = "ધોરણ ૧૧ જીવવિજ્ઞાન કસોટી",
                    questions = listOf(
                        Question("પાંચ સૃષ્ટિ વર્ગીકરણ પદ્ધતિ કયા વૈજ્ઞાનિકે આપી હતી?", listOf("આર. એચ. વ્હિટેકર", "કેરોલસ લિનિયસ", "રોબર્ટ હૂક", "ચાર્લ્સ ડાર્વિન"), 0, "૧૯૬૯ માં આર. એચ. વ્હિટેકરે પાંચ સૃષ્ટિ વર્ગીકરણ આપ્યું.")
                    )
                )
            )
        ),
        Subject(
            id = "std11_economics",
            name = "અર્થશાસ્ત્ર (Economics - Std 11)",
            iconName = "public",
            colorHex = "#D97706",
            standard = "ધોરણ ૧૧",
            chapters = listOf(
                Chapter(
                    id = "std11_eco_ch1",
                    title = "પ્રકરણ ૧: અર્થશાસ્ત્ર વિષય-પ્રવેશ",
                    topics = listOf(
                        Topic(
                            id = "std11_eco_ch1_t1",
                            name = "૧. કૌટિલ્ય, એડમ સ્મિથ, માર્શલ અને રોબિન્સની વ્યાખ્યાઓ",
                            content = """• અર્થશાસ્ત્રના પિતા: એડમ સ્મિથ ('Wealth of Nations' - 1776).
• કૌટિલ્ય (ચાણક્ય) એ 'અર્થશાસ્ત્ર' ગ્રંથ લખ્યો.
• પ્રો. આલ્ફ્રેડ માર્શલે ભૌતિક કલ્યાણલક્ષી વ્યાખ્યા આપી, જ્યારે લિયોનેલ રોબિન્સે અછતલક્ષી વ્યાખ્યા આપી.""",
                            keyPoints = listOf("એડમ સ્મિથ: સંપત્તિનું શાસ્ત્ર (1776)", "પ્રો. સેમ્યુઅલસન: આર્થિક વિકાસનું શાસ્ત્ર", "માંગ અને પુરવઠાનો સિદ્ધાંત")
                        )
                    )
                ),
                Chapter(
                    id = "std11_eco_ch3",
                    title = "પ્રકરણ ૩: માંગ (Demand)",
                    topics = listOf(
                        Topic(
                            id = "std11_eco_ch3_t1",
                            name = "૧. માંગનો નિયમ અને માંગમાં વિસ્તરણ-સંકોચન",
                            content = """• અન્ય પરિબળો યથાવત રહેતાં વસ્તુની કિંમત ઘટતાં તેની માંગ વધે છે અને કિંમત વધતાં માંગ ઘટે છે (વ્યસ્ત સંબંધ).
• અપવાદો: ગિફન વસ્તુઓ (હલકી ગુણવત્તાની વસ્તુ), પ્રતિષ્ઠામૂલ્ય ધરાવતી વસ્તુઓ.""",
                            keyPoints = listOf("કિંમત અને માંગ વચ્ચે વ્યસ્ત સંબંધ", "માંગ રેખા ડાબેથી જમણે નીચે તરફ ઢળે છે", "ગિફન વસ્તુઓ માંગના નિયમનો અપવાદ છે")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std11_eco_quiz",
                    title = "ધોરણ ૧૧ અર્થશાસ્ત્ર કસોટી",
                    questions = listOf(
                        Question("'વેલ્થ ઓફ નેશન્સ' પુસ્તકના લેખક કોણ છે?", listOf("એડમ સ્મિથ", "આલ્ફ્રેડ માર્શલ", "લિયોનેલ રોબિન્સ", "કૌટિલ્ય"), 0, "૧૭૭૬ માં એડમ સ્મિથે 'વેલ્થ ઓફ નેશન્સ' પુસ્તક લખ્યું.")
                    )
                )
            )
        ),
        Subject(
            id = "std11_gujarati",
            name = "ગુજરાતી (પ્રથમ ભાષા - Std 11)",
            iconName = "menu_book",
            colorHex = "#E11D48",
            standard = "ધોરણ ૧૧",
            chapters = listOf(
                Chapter(
                    id = "std11_guj_ch1",
                    title = "કાવ્ય ૧: નાવિક વળતો બોલિયો",
                    topics = listOf(
                        Topic(
                            id = "std11_guj_ch1_t1",
                            name = "૧. કવિ ભાલણ, સાહિત્ય પ્રકાર અને પદ સાર",
                            content = """• કવિ: ભાલણ ('આખ્યાનના પિતા'). સાહિત્ય પ્રકાર: પદ.
• સાર: કેવટ (નાવિક) શ્રીરામના ચરણ પખાળીને જ પોતાની હોડીમાં બેસાડવાની મધુર ભક્તિભરી જીદ કરે છે, કારણ કે તેને બીક છે કે ચરણની રજથી અહલ્યા સ્ત્રી બની ગઈ તેમ તેની લાકડાની હોડી પણ સ્ત્રી બની જશે તો તેની આજીવિકા છીનવાઈ જશે!""",
                            keyPoints = listOf("કવિ ભાલણ આખ્યાનના પિતા કહેવાય છે", "નાવિકનો નિર્દોષ ભક્તિભાવ", "શ્રીરામ અને કેવટનો સંવાદ")
                        )
                    )
                ),
                Chapter(
                    id = "std11_guj_ch2",
                    title = "પાઠ ૨: પોસ્ટ ઓફિસ (ગૌરીશંકર જોશી 'ધૂમકેતુ')",
                    topics = listOf(
                        Topic(
                            id = "std11_guj_ch2_t1",
                            name = "૧. કોચમેન અલીની સંવેદના અને ટૂંકી વાર્તા",
                            content = """• લેખક: ધૂમકેતુ ('તણખા' મંડળ). સાહિત્ય પ્રકાર: નવલિકા (ટૂંકી વાર્તા).
• પાત્રો: કોચમેન અલી ડોસો, મરિયમ (દીકરી), પોસ્ટમાસ્તર, લક્ષ્મીદાસ.
• સંદેશ: પોતાના સંતાનનો વિયોગ થાય ત્યારે જ બીજા પિતાના હૃદયની વેદના સમજાય છે.""",
                            keyPoints = listOf("પોસ્ટ ઓફિસ વિશ્વકક્ષાની ગુજરાતી ટૂંકી વાર્તા છે", "અલી ડોસાની ૫ વર્ષની ધીરજ", "મરિયમના કાગળની પ્રતીક્ષા")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std11_guj_quiz",
                    title = "ધોરણ ૧૧ ગુજરાતી પાઠ્યપુસ્તક કસોટી",
                    questions = listOf(
                        Question("'પોસ્ટ ઓફિસ' નવલિકાના મુખ્ય પાત્ર કોચમેન અલી કોના પત્રની રાહ જોતા હતા?", listOf("દીકરી મરિયમ", "પુત્ર અમૃત", "પત્ની રમા", "મિત્ર લક્ષ્મીદાસ"), 0, "અલી ડોસો પોતાની પરણેલી દીકરી મરિયમના પત્રની પાંચ વર્ષ સુધી રાહ જોતા હતા.")
                    )
                )
            )
        ),
        Subject(
            id = "std11_english",
            name = "અંગ્રેજી (English SL - Std 11)",
            iconName = "translate",
            colorHex = "#7C3AED",
            standard = "ધોરણ ૧૧",
            chapters = listOf(
                Chapter(
                    id = "std11_eng_u1",
                    title = "Unit 1: The Journey of My Life: From Earth to Everest",
                    topics = listOf(
                        Topic(
                            id = "std11_eng_u1_t1",
                            name = "1. Arunima Sinha's Inspirational True Story",
                            content = """• Arunima Sinha was a national-level volleyball player who lost her left leg after being thrown out of a moving train by thugs.
• Despite having an artificial leg, she resolved to climb Mount Everest and became the first female amputee in the world to scale Mount Everest on 21 May 2013.""",
                            keyPoints = listOf("Arunima Sinha: First female amputee to climb Mt. Everest", "Trained by Bachendri Pal", "Moral: Courage and determination overcome disability")
                        )
                    )
                ),
                Chapter(
                    id = "std11_eng_u2",
                    title = "Unit 2: Autofab Technology & Pranav Mistry",
                    topics = listOf(
                        Topic(
                            id = "std11_eng_u2_t1",
                            name = "1. Automated Fabrication (3D Printing) & SixthSense",
                            content = """• Autofab (Automated Fabrication) builds three-dimensional solid objects directly from raw materials using digital blueprints.
• Pranav Mistry (from Palanpur, Gujarat) invented 'SixthSense', a wearable gestural interface bridging the physical and digital worlds.""",
                            keyPoints = listOf("Autofab allows custom product design", "Pranav Mistry invented SixthSense & TeleTouch", "Language Functions: Expressing Ability, Condition, Contrast")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std11_eng_quiz",
                    title = "Std 11 English GSEB Textbook Quiz",
                    questions = listOf(
                        Question("Who became the first female amputee to scale Mount Everest?", listOf("Arunima Sinha", "Bachendri Pal", "Kalpana Chawla", "Sunita Williams"), 0, "Arunima Sinha achieved this historic feat on 21 May 2013.")
                    )
                )
            )
        )
    )

    // ==========================================
    // ધોરણ ૧૨ (STANDARD 12 - GSEB બોર્ડ ઉચ્ચતર માધ્યમિક)
    // ==========================================
    val std12Subjects = listOf(
        Subject(
            id = "std12_math",
            name = "ગણિત (Mathematics - Std 12)",
            iconName = "functions",
            colorHex = "#FF5722",
            standard = "ધોરણ ૧૨",
            chapters = listOf(
                Chapter(
                    id = "std12_math_ch1",
                    title = "પ્રકરણ ૧: સંબંધ અને વિધેય (Relations & Functions)",
                    topics = listOf(
                        Topic(
                            id = "std12_math_ch1_t1",
                            name = "૧. સામ્ય સંબંધ અને એક-એક, વ્યાપ્ત વિધેયો",
                            content = """• સામ્ય સંબંધ (Equivalence Relation): જે સંબંધ સ્વવાચક (Reflexive), સંમિત (Symmetric) અને પરંપરિત (Transitive) ત્રણેય હોય.
• એક-એક વિધેય (One-one / Injective): f(x₁) = f(x₂) ⟹ x₁ = x₂.
• વ્યાપ્ત વિધેય (Onto / Surjective): વિસ્તાર = સહપ્રદેશ.
• વ્યસ્ત સંપન્ન વિધેય માત્ર એક-એક અને વ્યાપ્ત (Bijective) હોય તો જ અસ્તિત્વ ધરાવે.""",
                            keyPoints = listOf("સ્વવાચક + સંમિત + પરંપરિત = સામ્ય સંબંધ", "વ્યસ્ત વિધેય માટે f એક-એક અને વ્યાપ્ત હોવું જરૂરી", "દ્વિક્રિયાના ગુણધર્મો")
                        )
                    )
                ),
                Chapter(
                    id = "std12_math_ch3",
                    title = "પ્રકરણ ૩: શ્રેણિક (Matrices)",
                    topics = listOf(
                        Topic(
                            id = "std12_math_ch3_t1",
                            name = "૧. શ્રેણિકના પ્રકારો, ગુણાકાર અને પરિવર્ત શ્રેણિક",
                            content = """• m × n કક્ષાના શ્રેણિકમાં m હાર અને n સ્તંભ હોય છે.
• શ્રેણિક ગુણાકાર AB માટે A ના સ્તંભોની સંખ્યા = B ની હારની સંખ્યા. સામાન્ય રીતે AB ≠ BA.
• પરિવર્ત શ્રેણિક (Transpose A'): હાર અને સ્તંભની અદલાબદલી. (AB)' = B'A'.
• સંમિત શ્રેણિક: A' = A, વિસંમિત શ્રેણિક: A' = -A (વિકર્ણના ઘટકો શૂન્ય હોય).""",
                            keyPoints = listOf("(AB)' = B'A'", "સંમિત: A' = A, વિસંમિત: A' = -A", "દરેક ચોરસ શ્રેણિકને સંમિત અને વિસંમિતના સરવાળા રૂપે દર્શાવી શકાય")
                        )
                    )
                ),
                Chapter(
                    id = "std12_math_ch4",
                    title = "પ્રકરણ ૪: નિશ્ચાયક (Determinants)",
                    topics = listOf(
                        Topic(
                            id = "std12_math_ch4_t1",
                            name = "૧. સહ-અવયવજ (Adjoint) અને વ્યસ્ત શ્રેણિક A⁻¹",
                            content = """• જો |A| ≠ 0 હોય તો A સામાન્ય શ્રેણિક કહેવાય અને વ્યસ્ત A⁻¹ = (1 / |A|) · adj(A).
• |kA| = k^n |A| (જ્યાં n એ ચોરસ શ્રેણિક A ની કક્ષા છે).
• ત્રિકોણનું ક્ષેત્રફળ = ½ |x₁ y₁ 1; x₂ y₂ 1; x₃ y₃ 1|.
• સુરેખ સમીકરણ સંહતિ AX = B નો અનન્ય ઉકેલ X = A⁻¹B.""",
                            keyPoints = listOf("A · adj(A) = |A| I", "|adj(A)| = |A|^(n-1)", "A⁻¹ = adj(A) / |A| (જ્યાં |A| ≠ 0)")
                        )
                    )
                ),
                Chapter(
                    id = "std12_math_ch7",
                    title = "પ્રકરણ ૭: સંકલન (Integrals)",
                    topics = listOf(
                        Topic(
                            id = "std12_math_ch7_t1",
                            name = "૧. અનિયત અને નિયત સંકલનના પ્રમાણિત સૂત્રો",
                            content = """• ∫ x^n dx = x^(n+1)/(n+1) + c (n ≠ -1)
• ∫ (1/x) dx = log|x| + c, ∫ e^x dx = e^x + c
• ∫ sin x dx = -cos x + c, ∫ cos x dx = sin x + c, ∫ sec²x dx = tan x + c
• ખંડશઃ સંકલન (Integration by Parts - LIATE): ∫ u·v dx = u ∫ v dx - ∫ (du/dx · ∫ v dx) dx.""",
                            keyPoints = listOf("કલનશાસ્ત્રનું મૂળભૂત પ્રમેય: ∫[a to b] f(x)dx = F(b) - F(a)", "∫ e^x [f(x) + f'(x)] dx = e^x f(x) + c", "અયુગ્મ વિધેય માટે ∫[-a to a] f(x) dx = 0")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std12_math_quiz",
                    title = "ધોરણ ૧૨ બોર્ડ ગણિત કસોટી",
                    questions = listOf(
                        Question("જો A એ 3 × 3 કક્ષાનો ચોરસ શ્રેણિક હોય, તો |2A| = ______.", listOf("8|A|", "2|A|", "6|A|", "4|A|"), 0, "|kA| = k^n |A| મુજબ n = 3 માટે |2A| = 2³|A| = 8|A|."),
                        Question("∫ sec²x dx = ______.", listOf("tan x + c", "sec x + c", "-cot x + c", "log|sec x| + c"), 0, "tan x નું વિકલન sec²x હોવાથી ∫ sec²x dx = tan x + c.")
                    )
                )
            )
        ),
        Subject(
            id = "std12_physics",
            name = "ભૌતિકવિજ્ઞાન (Physics - Std 12)",
            iconName = "science",
            colorHex = "#059669",
            standard = "ધોરણ ૧૨",
            chapters = listOf(
                Chapter(
                    id = "std12_phy_ch1",
                    title = "પ્રકરણ ૧: વિદ્યુતભારો અને ક્ષેત્રો",
                    topics = listOf(
                        Topic(
                            id = "std12_phy_ch1_t1",
                            name = "૧. કુલંબનો નિયમ, વિદ્યુતક્ષેત્ર અને ગોસનો નિયમ",
                            content = """• વિદ્યુતભારનું ક્વોન્ટમીકરણ: q = ±ne (e = 1.6 × 10⁻¹⁹ C).
• કુલંબનો નિયમ: F = k(q₁q₂)/r² જ્યાં k = 1/(4πε₀) = 9 × 10⁹ N·m²/C².
• ગોસનો નિયમ: બંધ પૃષ્ઠ સાથે સંકળાયેલ કુલ ફ્લક્સ Φ = q_in / ε₀.""",
                            keyPoints = listOf("વિદ્યુતક્ષેત્ર E = F/q (એકમ: N/C અથવા V/m)", "ડાયપોલ ચાકમાત્રા p = 2aq", "ગોસનો નિયમ Φ = Σq / ε₀")
                        )
                    )
                ),
                Chapter(
                    id = "std12_phy_ch3",
                    title = "પ્રકરણ ૩: પ્રવાહ વિદ્યુત (Current Electricity)",
                    topics = listOf(
                        Topic(
                            id = "std12_phy_ch3_t1",
                            name = "૧. ડ્રિફ્ટ વેગ, કિર્ચોફના નિયમો અને વ્હીટસ્ટોન બ્રિજ",
                            content = """• પ્રવાહ ઘનતા J = I/A = σE = n e v_d.
• કિર્ચોફનો પ્રથમ નિયમ (જંક્શન નિયમ): ΣI = 0 (વિદ્યુતભાર સંરક્ષણ).
• કિર્ચોફનો બીજો નિયમ (લૂપ નિયમ): ΣΔV = 0 (ઊર્જા સંરક્ષણ).
• સંતુલિત વ્હીટસ્ટોન બ્રિજની શરત: R₁ / R₂ = R₃ / R₄.""",
                            keyPoints = listOf("કિર્ચોફનો પ્રથમ નિયમ વિદ્યુતભાર સંરક્ષણ પર આધારિત", "બીજો નિયમ ઊર્જા સંરક્ષણ પર આધારિત", "સુપરપોઝિશન અને વ્હીટસ્ટોન બ્રિજ")
                        )
                    )
                ),
                Chapter(
                    id = "std12_phy_ch9",
                    title = "પ્રકરણ ૯: કિરણ પ્રકાશશાસ્ત્ર (Ray Optics)",
                    topics = listOf(
                        Topic(
                            id = "std12_phy_ch9_t1",
                            name = "૧. સ્નેલનો નિયમ, પૂર્ણ આંતરિક પરાવર્તન અને લેન્સ મેકર્સ સૂત્ર",
                            content = """• વક્રીભવનનો સ્નેલનો નિયમ: n₁ sin i = n₂ sin r.
• પૂર્ણ આંતરિક પરાવર્તન (TIR): પ્રકાશ ઘટ્ટમાંથી પાતળા માધ્યમમાં જાય અને આપાતકોણ ક્રાંતિકોણ (sin C = 1/n) થી મોટો હોય ત્યારે થાય (ઉદા. મરીચિકા, ઓપ્ટિકલ ફાઇબર).
• લેન્સ મેકર્સ સૂત્ર: 1/f = (n₂₁ - 1)(1/R₁ - 1/R₂).""",
                            keyPoints = listOf("ઓપ્ટિકલ ફાઇબર TIR ના સિદ્ધાંત પર કાર્ય કરે છે", "લેન્સનો પાવર P = 1/f (એકમ: ડાયોપ્ટર D)", "સંયુક્ત લેન્સની કેન્દ્રલંબાઈ 1/f = 1/f₁ + 1/f₂")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std12_phy_quiz",
                    title = "ધોરણ ૧૨ બોર્ડ ભૌતિકવિજ્ઞાન કસોટી",
                    questions = listOf(
                        Question("કિર્ચોફનો પ્રથમ (જંક્શન) નિયમ કયા સંરક્ષણના નિયમ પર આધારિત છે?", listOf("વિદ્યુતભાર સંરક્ષણ", "ઊર્જા સંરક્ષણ", "વેગમાન સંરક્ષણ", "દળ સંરક્ષણ"), 0, "કોઈ જંક્શન પર આવતો કુલ પ્રવાહ = જતો કુલ પ્રવાહ, જે વિદ્યુતભાર સંરક્ષણ દર્શાવે છે."),
                        Question("ઓપ્ટિકલ ફાઇબર કયા સિદ્ધાંત પર કાર્ય કરે છે?", listOf("પૂર્ણ આંતરિક પરાવર્તન (TIR)", "વ્યતિકરણ", "વિવર્તન", "ધ્રુવીભવન"), 0, "ઓપ્ટિકલ ફાઇબરમાં પ્રકાશનું પૂર્ણ આંતરિક પરાવર્તન થાય છે.")
                    )
                )
            )
        ),
        Subject(
            id = "std12_chemistry",
            name = "રસાયણવિજ્ઞાન (Chemistry - Std 12)",
            iconName = "science",
            colorHex = "#0D9488",
            standard = "ધોરણ ૧૨",
            chapters = listOf(
                Chapter(
                    id = "std12_chem_ch1",
                    title = "પ્રકરણ ૧: દ્રાવણો (Solutions)",
                    topics = listOf(
                        Topic(
                            id = "std12_chem_ch1_t1",
                            name = "૧. હેન્રીનો નિયમ, રાઉલ્ટનો નિયમ અને સંખ્યાત્મક ગુણધર્મો",
                            content = """• હેન્રીનો નિયમ: વાયુની પ્રવાહીમાં દ્રાવ્યતા તેના આંશિક દબાણના સમપ્રમાણમાં હોય છે (p = K_H · x).
• રાઉલ્ટનો નિયમ: p₁ = p₁° · x₁.
• ૪ સંખ્યાત્મક ગુણધર્મો (Colligative Properties): (૧) બાષ્પદબાણમાં સાપેક્ષ ઘટાડો, (૨) ઉત્કલનબિંદુ ઉન્નયન ΔT_b = K_b·m, (૩) ઠારબિંદુ અવનયન ΔT_f = K_f·m, (૪) અભિસરણ દબાણ π = CRT.""",
                            keyPoints = listOf("ઉત્કલનબિંદુ ઉન્નયન અને ઠારબિંદુ અવનયન દ્રાવ્યના કણોની સંખ્યા પર આધાર રાખે", "રિવર્સ ઓસ્મોસિસ (RO) દરિયાના પાણીના શુદ્ધિકરણમાં વપરાય", "આદર્શ દ્રાવણ માટે ΔH_mix = 0 અને ΔV_mix = 0")
                        )
                    )
                ),
                Chapter(
                    id = "std12_chem_ch2",
                    title = "પ્રકરણ ૨: વિદ્યુતરસાયણવિજ્ઞાન (Electrochemistry)",
                    topics = listOf(
                        Topic(
                            id = "std12_chem_ch2_t1",
                            name = "૧. નર્ન્સ્ટ સમીકરણ, કોહલરોશ નિયમ અને ફેરાડેના નિયમો",
                            content = """• પ્રમાણિત કોષ પોટેન્શિયલ: E°_cell = E°_cathode - E°_anode.
• નર્ન્સ્ટ સમીકરણ (298 K): E_cell = E°_cell - (0.059 / n) log([Ox]/[Red]).
• મુક્ત ઊર્જા સંબંધ: ΔG° = -n F E°_cell (જ્યાં 1 ફેરાડે F = 96500 C/mol).
• કોહલરોશનો સ્વતંત્ર અભિગમનનો નિયમ: Λ°_m(NaCl) = λ°(Na⁺) + λ°(Cl⁻).""",
                            keyPoints = listOf("એનોડ પર હંમેશા ઓક્સિડેશન અને કેથોડ પર રિડક્શન થાય", "1 F ≈ 96500 C", "ΔG° = -nFE°_cell")
                        )
                    )
                ),
                Chapter(
                    id = "std12_chem_ch6",
                    title = "પ્રકરણ ૬: હેલોઆલ્કેન અને હેલોએરિન સંયોજનો",
                    topics = listOf(
                        Topic(
                            id = "std12_chem_ch6_t1",
                            name = "૧. SN1 અને SN2 પ્રક્રિયાની ક્રિયાવિધિ અને વુર્ટ્ઝ પ્રક્રિયા",
                            content = """• SN1 ક્રિયાવિધિ: બે તબક્કા, કાર્બોકેટાયન મધ્યવર્તી, પ્રતિક્રિયાત્મકતા ક્રમ: 3° > 2° > 1°. રેસેમિકરણ થાય છે.
• SN2 ક્રિયાવિધિ: એક તબક્કો, વિન્યાસનું વ્યુત્ક્રમણ (Walden Inversion), ક્રમ: 1° > 2° > 3°.
• વુર્ટ્ઝ પ્રક્રિયા: 2 R-X + 2 Na (શુષ્ક ઈથર) → R-R + 2 NaX.""",
                            keyPoints = listOf("SN1 માં 3° હેલાઇડ સૌથી ઝડપી", "SN2 માં 1° હેલાઇડ સૌથી ઝડપી", "ફ્રિન્કેલસ્ટેઇન અને સ્વાર્ટ્સ હેલોજન વિનિમય પ્રક્રિયાઓ છે")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std12_chem_quiz",
                    title = "ધોરણ ૧૨ બોર્ડ રસાયણવિજ્ઞાન કસોટી",
                    questions = listOf(
                        Question("1 ફેરાડે (F) વિદ્યુતભારનું મૂલ્ય આશરે કેટલું હોય છે?", listOf("96500 C", "6.022 × 10²³ C", "1.6 × 10⁻¹⁹ C", "8.314 C"), 0, "૧ મોલ ઇલેક્ટ્રોન પરનો કુલ વિદ્યુતભાર ≈ 96487 C ≈ 96500 C હોય છે."),
                        Question("SN1 પ્રક્રિયા માટે આલ્કાઇલ હેલાઇડની પ્રતિક્રિયાત્મકતાનો સાચો ક્રમ કયો છે?", listOf("3° > 2° > 1°", "1° > 2° > 3°", "2° > 3° > 1°", "1° > 3° > 2°"), 0, "૩° કાર્બોકેટાયન સૌથી વધુ સ્થાયી હોવાથી SN1 પ્રક્રિયા 3° હેલાઇડમાં સૌથી ઝડપી થાય છે.")
                    )
                )
            )
        ),
        Subject(
            id = "std12_biology",
            name = "જીવવિજ્ઞાન (Biology - Std 12)",
            iconName = "eco",
            colorHex = "#16A34A",
            standard = "ધોરણ ૧૨",
            chapters = listOf(
                Chapter(
                    id = "std12_bio_ch1",
                    title = "પ્રકરણ ૧: સપુષ્પી વનસ્પતિઓમાં લિંગી પ્રજનન",
                    topics = listOf(
                        Topic(
                            id = "std12_bio_ch1_t1",
                            name = "૧. બેવડું ફલન (Double Fertilization) અને પરાગનયન",
                            content = """• બેવડું ફલન આવૃત બીજધારી વનસ્પતિઓની અનન્ય લાક્ષણિકતા છે:
  ૧. સંયુગ્મન (Syngamy): નરજન્યુ + અંડકોષ → યુગ્મનજ (2n).
  ૨. ત્રિકીય જોડાણ (Triple Fusion): બીજો નરજન્યુ + દ્વિતીય કોષકેન્દ્ર (2n) → પ્રાથમિક ભ્રૂણપોષ કોષકેન્દ્ર (3n).
• ભ્રૂણપોષ વિકસતા ભ્રૂણને પોષણ પૂરું પાડે છે.""",
                            keyPoints = listOf("પરાગરજનું બાહ્ય આવરણ સ્પોરોપોલેનિનનું બનેલું છે", "ભ્રૂણપોષ (Endosperm) ૩n હોય છે", "બેવડું ફલન આવૃત બીજધારીની મુખ્ય લાક્ષણિકતા")
                        )
                    )
                ),
                Chapter(
                    id = "std12_bio_ch4",
                    title = "પ્રકરણ ૪: આનુવંશિકતા અને ભિન્નતાના સિદ્ધાંતો",
                    topics = listOf(
                        Topic(
                            id = "std12_bio_ch4_t1",
                            name = "૧. મેન્ડેલના નિયમો અને સહપ્રભાવિતા",
                            content = """• આનુવંશિકતાના પિતા: ગ્રેગર જોહાન મેન્ડેલ (વટાણા Pisum sativum પર ૭ જોડ વિરોધાભાસી લક્ષણો).
• એકસંકરણ F2 સ્વરૂપ પ્રકાર પ્રમાણ = 3:1, જનીન પ્રકાર પ્રમાણ = 1:2:1.
• દ્વિસંકરણ F2 સ્વરૂપ પ્રકાર પ્રમાણ = 9:3:3:1.
• મનુષ્યમાં ABO રુધિરજૂથ સહપ્રભાવિતા અને બહુવૈકલ્પિક કારકોનું ઉદાહરણ છે.""",
                            keyPoints = listOf("મેન્ડેલે વટાણાના છોડ પર પ્રયોગો કર્યા", "દ્વિસંકરણ પ્રમાણ = 9:3:3:1", "ડાઉન્સ સિન્ડ્રોમ ૨૧માં રંગસૂત્રની ટ્રાયસોમીથી થાય")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std12_bio_quiz",
                    title = "ધોરણ ૧૨ બોર્ડ જીવવિજ્ઞાન કસોટી",
                    questions = listOf(
                        Question("આવૃત બીજધારી વનસ્પતિઓમાં ભ્રૂણપોષ (Endosperm) કેવું હોય છે?", listOf("ત્રિકીય (3n)", "એકકીય (n)", "દ્વિકીય (2n)", "ચતુષ્કીય (4n)"), 0, "ત્રિકીય જોડાણને કારણે પ્રાથમિક ભ્રૂણપોષ કોષકેન્દ્ર 3n બને છે.")
                    )
                )
            )
        ),
        Subject(
            id = "std12_economics",
            name = "અર્થશાસ્ત્ર (Economics - Std 12)",
            iconName = "public",
            colorHex = "#D97706",
            standard = "ધોરણ ૧૨",
            chapters = listOf(
                Chapter(
                    id = "std12_eco_ch2",
                    title = "પ્રકરણ ૨: વૃદ્ધિ અને વિકાસના નિર્દેશકો",
                    topics = listOf(
                        Topic(
                            id = "std12_eco_ch2_t1",
                            name = "૧. આર્થિક વૃદ્ધિ, આર્થિક વિકાસ અને HDI / PQLI",
                            content = """• આર્થિક વૃદ્ધિ: પરિમાણાત્મક પરિવર્તન (માત્ર ઉત્પાદન વધવું).
• આર્થિક વિકાસ: ગુણાત્મક + પરિમાણાત્મક પરિવર્તન (જીવનધોરણમાં સુધારો).
• PQLI (Physical Quality of Life Index): પ્રો. મોરિસ ડેવિસ મોરિસ (૩ ઘટકો: અપેક્ષિત આયુષ્ય, શિક્ષણ અને બાળમૃત્યુદર).
• HDI (માનવ વિકાસ આંક): ૧૯૯૦ માં મહબૂબ-ઉલ-હક અને યુએનડીપી (UNDP), મૂલ્ય ૦ થી ૧ ની વચ્ચે.""",
                            keyPoints = listOf("HDI નું મહત્તમ મૂલ્ય ૧ હોય છે", "PQLI ના ૩ નિર્દેશકો છે", "માથાદીઠ આવક = રાષ્ટ્રીય આવક / કુલ વસ્તી")
                        )
                    )
                ),
                Chapter(
                    id = "std12_eco_ch3",
                    title = "પ્રકરણ ૩: નાણું અને ફુગાવો (Money & Inflation)",
                    topics = listOf(
                        Topic(
                            id = "std12_eco_ch3_t1",
                            name = "૧. નાણાંના કાર્યો અને ફુગાવાના કારણો",
                            content = """• સાટા પ્રથા (Barter System) ની મર્યાદાઓ દૂર કરવા નાણાંનો ઉદભવ થયો.
• નાણાંના ૩ કાર્યો: વિનિમયનું માધ્યમ, મૂલ્યનું સંગ્રાહક અને મૂલ્યનું માપદંડ.
• ફુગાવો (Inflation): સતત ભાવવધારો. કારણો: (૧) માંગમાં વધારો, (૨) ઉત્પાદન ખર્ચમાં વધારો.""",
                            keyPoints = listOf("RBI ભારતની મધ્યસ્થ બેંક છે (સ્થાપના: ૧૯૩૫)", "માંગપ્રેરિત અને ખર્ચપ્રેરિત ફુગાવો", "ફુગાવામાં નાણાંનું મૂલ્ય ઘટે છે")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std12_eco_quiz",
                    title = "ધોરણ ૧૨ બોર્ડ અર્થશાસ્ત્ર કસોટી",
                    questions = listOf(
                        Question("માનવ વિકાસ આંક (HDI) નું મૂલ્ય કેટલાની વચ્ચે હોય છે?", listOf("૦ થી ૧", "૦ થી ૧૦૦", "૧ થી ૧૦", "૦ થી ૫૦"), 0, "UNDP દ્વારા રજૂ કરાતા HDI નું મૂલ્ય ૦ થી ૧ ની વચ્ચે હોય છે.")
                    )
                )
            )
        ),
        Subject(
            id = "std12_commerce",
            name = "વાણિજ્ય વ્યવસ્થા અને સંચાલન (B.A. - Std 12)",
            iconName = "school",
            colorHex = "#2563EB",
            standard = "ધોરણ ૧૨",
            chapters = listOf(
                Chapter(
                    id = "std12_ba_ch1",
                    title = "પ્રકરણ ૧: સંચાલનનું સ્વરૂપ અને મહત્વ",
                    topics = listOf(
                        Topic(
                            id = "std12_ba_ch1_t1",
                            name = "૧. સંચાલનની સપાટીઓ અને કાર્યો (POSDCORB)",
                            content = """• સંચાલન એટલે અન્ય વ્યક્તિઓ પાસેથી કામ લેવાની કળા (કૂન્ત્ઝ અને ઓ'ડોનેલ).
• ત્રણ સપાટીઓ: ઉચ્ચ સપાટી (સંચાલક મંડળ, MD), મધ્ય સપાટી (વિભાગીય અધિકારીઓ), તળ સપાટી (નિરીક્ષકો, જોબર, ફોરમેન).
• લ્યુથર ગ્યુલિકનું સૂત્ર: POSDCORB (આયોજન, વ્યવસ્થાતંત્ર, કર્મચારી વ્યવસ્થા, દોરવણી, અંકુશ).""",
                            keyPoints = listOf("સંચાલન વિજ્ઞાન, કળા અને વ્યવસાય છે", "સંકલન એ સંચાલનનો આત્મા છે", "આયોજન એ સંચાલનનું પ્રથમ કાર્ય છે")
                        )
                    )
                ),
                Chapter(
                    id = "std12_ba_ch2",
                    title = "પ્રકરણ ૨: સંચાલનના સિદ્ધાંતો",
                    topics = listOf(
                        Topic(
                            id = "std12_ba_ch2_t1",
                            name = "૧. ફેડરિક ટેલરનું વૈજ્ઞાનિક સંચાલન અને હેન્રી ફેયોલના ૧૪ સિદ્ધાંતો",
                            content = """• ફેડરિક ટેલર: 'વૈજ્ઞાનિક સંચાલનના પિતા' — સમય નિરીક્ષણ, ગતિ નિરીક્ષણ અને ભિન્ન વેતન દરની પદ્ધતિ.
• હેન્રી ફેયોલ (ફ્રેન્ચ એન્જિનિયર): આધુનિક સંચાલનના પિતા — ૧૪ સિદ્ધાંતો (શ્રમવિભાજન, સત્તા અને જવાબદારી, હુકમની એકવાક્યતા, રૈખિક સાંકળ, જૂથભાવના).""",
                            keyPoints = listOf("ફેડરિક ટેલર: વૈજ્ઞાનિક સંચાલનના પિતા", "હેન્રી ફેયોલે સંચાલનના ૧૪ સિદ્ધાંતો આપ્યા", "હુકમની એકવાક્યતા એટલે એક કર્મચારીને એક જ ઉપરી અધિકારી તરફથી હુકમ")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std12_ba_quiz",
                    title = "ધોરણ ૧૨ બોર્ડ B.A. કસોટી",
                    questions = listOf(
                        Question("વૈજ્ઞાનિક સંચાલનના સિદ્ધાંતના પિતા તરીકે કોને ઓળખવામાં આવે છે?", listOf("ફેડરિક ટેલર", "હેન્રી ફેયોલ", "પીટર ડ્રકર", "જ્યોર્જ ટેરી"), 0, "ફેડરિક ટેલરે વૈજ્ઞાનિક સંચાલનનો ખ્યાલ રજૂ કર્યો હતો.")
                    )
                )
            )
        ),
        Subject(
            id = "std12_gujarati",
            name = "ગુજરાતી (પ્રથમ ભાષા - Std 12)",
            iconName = "menu_book",
            colorHex = "#E11D48",
            standard = "ધોરણ ૧૨",
            chapters = listOf(
                Chapter(
                    id = "std12_guj_ch1",
                    title = "કાવ્ય ૧: અખિલ બ્રહ્માંડમાં (નરસિંહ મહેતા)",
                    topics = listOf(
                        Topic(
                            id = "std12_guj_ch1_t1",
                            name = "૧. અદ્વૈત દર્શન અને સોના-ઘરેણાંનું દૃષ્ટાંત",
                            content = """• કવિ: નરસિંહ મહેતા. સાહિત્ય પ્રકાર: પદ.
• સાર: સમગ્ર બ્રહ્માંડમાં એક જ પરમાત્મા 'શ્રીહરિ' વિવિધ સ્વરૂપે વ્યાપ્ત છે. જેમ ઘાટ ઘડ્યા પછી સોનાનાં અલગ-અલગ નામો (કંકણ, કુંડળ) પડે છે પણ અંતે તો એ સોનું જ હોય છે, તેમ સર્વ જીવોમાં એક જ ઈશ્વરનો વાસ છે.""",
                            keyPoints = listOf("'ઘાટ ઘડિયા પછી નામરૂપ જૂજવાં, અંતે તો હેમનું હેમ હોયે'", "જૂજવાં = જુદા જુદા, હેમ = સોનું", "આ પદમાં વેદાંત/અદ્વૈત દર્શન રજૂ થયું છે")
                        )
                    )
                ),
                Chapter(
                    id = "std12_guj_ch2",
                    title = "પાઠ ૨: ખિજડિયે ટેકરે (ચુનીલાલ મડિયા)",
                    topics = listOf(
                        Topic(
                            id = "std12_guj_ch2_t1",
                            name = "૧. ભોજાનું પિતૃહૃદય અને પોસ્ટમાસ્તરની ઉદારતા",
                            content = """• લેખક: ચુનીલાલ મડિયા. સાહિત્ય પ્રકાર: નવલિકા.
• પાત્રો: ભોજો (કાળુ મજૂર), જીવલી, પોસ્ટમાસ્તર.
• સાર: ઠંડીથી બચવા માટે ભોજો ટેકરા પર દફન કરેલા બાળકનું કફન લેવા જાય છે, પણ તે બાળક જીવિત હોવાનું જાણીને તેની માનવતા જાગે છે અને તે બાળકને પોસ્ટમાસ્તરને પાછું સોંપે છે.""",
                            keyPoints = listOf("હિરણ નદીના કાંઠે ખિજડિયું ટેકરું", "ભોજાની ગરીબી છતાં તેની ઉચ્ચ માનવતા", "પોસ્ટમાસ્તરે ભોજાને વસ્ત્રો અને ઇનામ આપ્યું")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std12_guj_quiz",
                    title = "ધોરણ ૧૨ બોર્ડ ગુજરાતી કસોટી",
                    questions = listOf(
                        Question("'અખિલ બ્રહ્માંડમાં' પદમાં કવિએ ઈશ્વરની સર્વવ્યાપકતા સમજાવવા શેનું ઉદાહરણ આપ્યું છે?", listOf("સોનું અને ઘરેણાં", "નદી અને સાગર", "માટી અને માટલું", "ફૂલ અને સુગંધ"), 0, "નરસિંહ મહેતાએ ઘાટ ઘડ્યા પછી પણ અંતે સોનું જ રહે છે તેવું દૃષ્ટાંત આપ્યું છે.")
                    )
                )
            )
        ),
        Subject(
            id = "std12_english",
            name = "અંગ્રેજી (English SL - Std 12)",
            iconName = "translate",
            colorHex = "#7C3AED",
            standard = "ધોરણ ૧૨",
            chapters = listOf(
                Chapter(
                    id = "std12_eng_u1",
                    title = "Unit 1: Can You Install Love? & Sunrise on the Kangchenjunga",
                    topics = listOf(
                        Topic(
                            id = "std12_eng_u1_t1",
                            name = "1. Customer Service Metaphor for Love & Poem Analysis",
                            content = """• Read 1: Installing LOVE requires deleting PASTHURT.EXE, LOWESTEEM.EXE, GRUDGE.EXE and RESENTMENT.COM, then turning on FORGIVENESS.
• Read 2 (Poem - Christina Albers): Sunrise on the Kangchenjunga describes the Himalayan queen bathed in golden morning rays and eternal snow.""",
                            keyPoints = listOf("Love is freeware that multiplies when shared", "Self-acceptance comes before loving others", "Kangchenjunga is called 'The Himalayan Queen'")
                        )
                    )
                ),
                Chapter(
                    id = "std12_eng_u2",
                    title = "Unit 2: Unforgettable Walt Disney",
                    topics = listOf(
                        Topic(
                            id = "std12_eng_u2_t1",
                            name = "1. Roy Disney's Tribute to Walt Disney's Creativity",
                            content = """• Written by Roy Disney about his younger brother Walt Disney.
• Walt started with a mouse sketch and created Mickey Mouse, Snow White and the Seven Dwarfs, and Disneyland.
• Even in financial debt, Walt never gave up his creative vision.""",
                            keyPoints = listOf("Disneyland opened in July 1955", "First full-length animated feature: Snow White", "Walt's famous rule: Keep moving forward")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std12_eng_quiz",
                    title = "Std 12 English Board Quiz",
                    questions = listOf(
                        Question("In 'Can You Install Love?', what must be deleted before installing LOVE?", listOf("PASTHURT.EXE & GRUDGE.EXE", "SMILE.EXE", "HOPE.DOC", "KINDNESS.EXE"), 0, "The customer service rep advises removing PASTHURT, LOWESTEEM, and GRUDGE first.")
                    )
                )
            )
        )
    )
}
