package com.example.data.model

object Std1To3Data {

    // ==========================================
    // ધોરણ ૧ (STANDARD 1)
    // ==========================================
    val std1Subjects = listOf(
        Subject(
            id = "std1_math",
            name = "ગણિત ગમ્મત (Mathematics)",
            iconName = "functions",
            colorHex = "#FF5722",
            standard = "ધોરણ ૧",
            chapters = listOf(
                Chapter(
                    id = "std1_math_ch1",
                    title = "પ્રકરણ ૧: આકારો અને જગ્યા",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch1_t1",
                            name = "૧. અંદર અને બહાર / નાનું અને મોટું",
                            content = """આકારોની મૂળભૂત ઓળખ:
- અંદર અને બહાર: ટોપલીની અંદર ફળ છે, બિલાડી ઘરની બહાર છે.
- નાનું અને મોટું: હાથી મોટો છે અને કીડી નાની છે.
- નજીક અને દૂર: ઘરની નજીક ઝાડ છે, આકાશમાં વાદળ દૂર છે.""",
                            keyPoints = listOf("મોટી અને નાની વસ્તુઓની ઓળખ", "અંદર-બહાર અને ઉપર-નીચેની સમજ", "સરકતી અને ગબડતી વસ્તુઓની સરખામણી")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch2",
                    title = "પ્રકરણ ૨: ૧ થી ૯ સુધીની સંખ્યાઓ",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch2_t1",
                            name = "૧. અંક ગણતરી અને જોડકાં (૧ થી ૯)",
                            content = """૧ - એક (સૂર્ય એક છે), ૨ - બે (આંખો બે છે), ૩ - ત્રણ (રીક્ષાના પૈડાં), ૪ - ચાર (ગાયના પગ), ૫ - પાંચ (હાથની આંગળીઓ), ૬ - છ, ૭ - સાત, ૮ - આઠ, ૯ - નવ.""",
                            keyPoints = listOf("૧ થી ૯ અંકોનું લેખન અને વાચન", "વસ્તુઓની ગણતરી કરીને અંક લખવો", "ચડતો અને ઊતરતો ક્રમ")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch3",
                    title = "પ્રકરણ ૩: સરવાળા (Addition)",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch3_t1",
                            name = "૧. સાદા સરવાળા અને શૂન્ય",
                            content = """સરવાળો એટલે વસ્તુઓ ભેગી કરવી:
૨ + ૩ = ૫, ૪ + ૨ = ૬, ૫ + ૦ = ૫.""",
                            keyPoints = listOf("ચિત્રો ગણી સરવાળા કરવા", "કોઈપણ સંખ્યામાં ૦ ઉમેરતા તે જ સંખ્યા રહે", "આંગળીઓથી ગણતરી")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch4",
                    title = "પ્રકરણ ૪: બાદબાકી (Subtraction)",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch4_t1",
                            name = "૧. વસ્તુઓ ઓછી કરવી",
                            content = """બાદબાકી એટલે આપેલ સમૂહમાંથી વસ્તુઓ ઓછી કરવી:
૫ - ૨ = ૩, ૪ - ૧ = ૩, ૩ - ૩ = ૦.""",
                            keyPoints = listOf("વસ્તુઓ બાદ કરવાની રીત", "બાકી રહેલ સંખ્યા શોધવી", "સરવાળા-બાદબાકીનો સંબંધ")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch5",
                    title = "પ્રકરણ ૫: ૧૦ થી ૨૦ સુધીની સંખ્યાઓ",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch5_t1",
                            name = "૧. દશક અને એકમ (૧૦ થી ૨૦)",
                            content = """૧૦ નું ૧ જૂથ = ૧ દશક.
૧ દશક + ૧ એકમ = ૧૧, ૧ દશક + ૨ એકમ = ૧૨, ... ૧ દશક + ૯ એકમ = ૧૯, ૨ દશક = ૨૦.""",
                            keyPoints = listOf("૧૦ ના જૂથની સમજ", "૧૧ થી ૨૦ અંકો અને શબ્દોમાં", "મોટી-નાની સંખ્યા ઓળખવી")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch6",
                    title = "પ્રકરણ ૬: સમય (Time)",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch6_t1",
                            name = "૧. સવાર, બપોર, સાંજ અને રાત",
                            content = """- સવારે સૂરજ ઊગે ત્યારે જાગવું અને બ્રશ કરવું.
- બપોરે ભોજન કરવું અને શાળામાં અભ્યાસ.
- સાંજે બગીચામાં રમવું.
- રાત્રે તારા અને ચંદ્ર દેખાય ત્યારે સૂઈ જવું.""",
                            keyPoints = listOf("દિવસના વિવિધ ભાગો", "દૈનિક પ્રવૃત્તિઓનો ક્રમ", "વહેલા તે પહેલાનો ખ્યાલ")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch7",
                    title = "પ્રકરણ ૭: માપન (Measurement)",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch7_t1",
                            name = "૧. લાંબુ-ટૂંકું અને ઊંચું-નીચું",
                            content = """- વેંત અને પગલાંથી માપન.
- લાંબી પેન્સિલ અને ટૂંકી પેન્સિલ.
- ઊંચું ઝાડ અને નીચો છોડ.""",
                            keyPoints = listOf("અપ્રમાણિત એકમોથી માપન", "જાડું-પાતળું ઓળખવું", "ભારે-હલકી વસ્તુઓ")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch8",
                    title = "પ્રકરણ ૮: ૨૧ થી ૫૦ સુધીની સંખ્યાઓ",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch8_t1",
                            name = "૧. દશક-એકમથી ૫૦ સુધી",
                            content = """૨ દશક = ૨૦, ૩ દશક = ૩૦, ૪ દશક = ૪૦, ૫ દશક = ૫૦.
૨૫ = ૨ દશક અને ૫ એકમ.""",
                            keyPoints = listOf("૨૧ થી ૫૦ નું અંક-શબ્દ લેખન", "સંખ્યાની આગળ-પાછળની સંખ્યા", "ખૂટતા અંકો પૂરો")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch9",
                    title = "પ્રકરણ ૯: માહિતીનો ઉપયોગ",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch9_t1",
                            name = "૧. આકારો અને નામોની ગણતરી",
                            content = """ચિત્રમાં ત્રિકોણ, ચોરસ, ગોળ અને લંબચોરસ કેટલા છે તે ગણીને કોષ્ટકમાં લખો.""",
                            keyPoints = listOf("માહિતી એકઠી કરવી", "આકારોની સંખ્યા ગણવી", "સરખામણી કરવી")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch10",
                    title = "પ્રકરણ ૧૦: પેટર્ન (Patterns)",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch10_t1",
                            name = "૧. આકારો અને અંકોની પેટર્ન",
                            content = """પેટર્ન આગળ વધારવી:
○ ▲ ○ ▲ ○ ___
૧, ૨, ૩, ૧, ૨, ૩, ___
૨, ૪, ૬, ૮, ___""",
                            keyPoints = listOf("આકારોની પુનરાવર્તિત પેટર્ન", "અંકોની પેટર્ન", "સર્જનાત્મક રંગપૂરી")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch11",
                    title = "પ્રકરણ ૧૧: સંખ્યાઓ (૫૧ થી ૧૦૦)",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch11_t1",
                            name = "૧. ૧૦૦ સુધી ગણતરી",
                            content = """૫ દશક ૧ એકમ = ૫૧ થી ૧૦ દશક = ૧૦૦.
સૌથી નાની ૨ અંકની સંખ્યા = ૧૦, સૌથી મોટી ૨ અંકની સંખ્યા = ૯૯.""",
                            keyPoints = listOf("૫૧ થી ૧૦૦ સુધી ક્રમિક સંખ્યા", "દસ-દસની ગણતરી", "૧૦૦ = ૧ સદી")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch12",
                    title = "પ્રકરણ ૧૨: નાણું (Money)",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch12_t1",
                            name = "૧. ભારતીય સિક્કા અને નોટો",
                            content = """- સિક્કા: ₹૧, ₹૨, ₹૫, ₹૧૦.
- નોટો: ₹૧૦, ₹૨૦, ₹૫૦, ₹૧૦૦.
- ₹૫ ની પેન્સિલ માટે ₹૫ નો સિક્કો આપવો.""",
                            keyPoints = listOf("ચલણી સિક્કા અને નોટોની ઓળખ", "સાદી ખરીદી અને હિસાબ", "મૂલ્યની સરખામણી")
                        )
                    )
                ),
                Chapter(
                    id = "std1_math_ch13",
                    title = "પ્રકરણ ૧૩: કેટલા? (How Many?)",
                    topics = listOf(
                        Topic(
                            id = "std1_math_ch13_t1",
                            name = "૧. વસ્તુઓની કુલ સંખ્યા અને કોયડા",
                            content = """લાકડીઓ અને મોતી ગણી સંખ્યા લખવી. બિલ બનાવવું અને મિત્રોમાં વહેંચણી કરવી.""",
                            keyPoints = listOf("વ્યવહારુ ગણતરી", "મોતીની માળા અને છૂટા મોતી", "આત્મવિશ્વાસપૂર્વક ગણિત")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std1_math_quiz",
                    title = "ધોરણ ૧: ગણિત કસોટી",
                    questions = listOf(
                        Question(
                            text = "નીચેનામાંથી કઈ વસ્તુ જમીન પર ગબડે છે?",
                            options = listOf("દડો (Ball)", "ચોરસ બોક્સ", "ઈંટ", "નોટબુક"),
                            correctAnswerIndex = 0,
                            explanation = "દડો ગોળ હોવાથી તે સપાટી પર ગબડે છે."
                        ),
                        Question(
                            text = "૨ + ૩ બરાબર કેટલા થાય?",
                            options = listOf("૫", "૪", "૬", "૭"),
                            correctAnswerIndex = 0,
                            explanation = "૨ માં ૩ ઉમેરતા ૫ થાય છે."
                        ),
                        Question(
                            text = "આપણા એક હાથમાં કેટલી આંગળીઓ હોય છે?",
                            options = listOf("૫", "૪", "૬", "૧૦"),
                            correctAnswerIndex = 0,
                            explanation = "આપણા એક હાથમાં ૫ આંગળીઓ (અંગૂઠા સહિત) હોય છે."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std1_gujarati",
            name = "કલરવ (ગુજરાતી)",
            iconName = "book",
            colorHex = "#E91E63",
            standard = "ધોરણ ૧",
            chapters = listOf(
                Chapter(
                    id = "std1_guj_ch1",
                    title = "પ્રકરણ ૧: શાળા તત્પરતા ૧ (ચાલો ગાઈએ ગીતડું)",
                    topics = listOf(
                        Topic(
                            id = "std1_guj_ch1_t1",
                            name = "૧. ચકીબેન ચકીબેન & બાળગીતો",
                            content = """ચકીબેન ચકીબેન, મારી સાથે રમવા આવશો કે નહિ? બેસવાને પાટલો, સુવાને ખાટલો, ઓઢવાને પીંછા આપીશ તને!""",
                            keyPoints = listOf("બાળગીતોનું શ્રવણ-કથન", "શાળા વાતાવરણ સાથે અનુકૂલન", "પક્ષીઓ અને કલરવ")
                        )
                    )
                ),
                Chapter(
                    id = "std1_guj_ch2",
                    title = "પ્રકરણ ૨: શાળા તત્પરતા ૨ (ચક્કી ચોખા ખા)",
                    topics = listOf(
                        Topic(
                            id = "std1_guj_ch2_t1",
                            name = "૧. જોડકણાં અને મૂળાક્ષરો ગ, મ, ન, જ",
                            content = """ગ - ગણપતિનો ગ, મ - મરચાંનો મ, ન - નગારાનો ન, જ - જમરૂખનો જ.
શબ્દો: જગ, મગ, મન, ગગન, જમ.""",
                            keyPoints = listOf("ગ, મ, ન, જ મૂળાક્ષરો", "કાના વગરના સાદા શબ્દો", "જોડકણાં અને ઉચ્ચારણ")
                        )
                    )
                ),
                Chapter(
                    id = "std1_guj_ch3",
                    title = "પ્રકરણ ૩: અજબ જેવી વાત છે!",
                    topics = listOf(
                        Topic(
                            id = "std1_guj_ch3_t1",
                            name = "૧. નાની મારી આંખ એ જોતી કાંક કાંક",
                            content = """નાની મારી આંખ એ જોતી કાંક કાંક, એ તે કેવી અજબ જેવી વાત છે!
નાક મારું નાનું એ સુંઘે ફૂલ મજાનું!
કાન મારા નાના એ સાંભળે દઈ ધ્યાન!""",
                            keyPoints = listOf("શરીરના અંગો અને કાર્યો", "સ્વચ્છતાનું મહત્વ", "કાવ્યગાન")
                        )
                    )
                ),
                Chapter(
                    id = "std1_guj_ch4",
                    title = "પ્રકરણ ૪: આવરે વરસાદ, ઘેબરિયો પરસાદ",
                    topics = listOf(
                        Topic(
                            id = "std1_guj_ch4_t1",
                            name = "૧. વર્ષાઋતુ અને કાગળની હોડી",
                            content = """આવરે વરસાદ, ઘેબરિયો પરસાદ, ઊની ઊની રોટલી ને કારેલાનું શાક!
વરસાદમાં છત્રી, રેઇનકોટ અને પાણીમાં કાગળની હોડી તરાવવાની મજા.""",
                            keyPoints = listOf("વરસાદનું આગમન અને આનંદ", "વ, ર, સ, દ મૂળાક્ષરો", "ઋતુચર્યા")
                        )
                    )
                ),
                Chapter(
                    id = "std1_guj_ch5",
                    title = "પ્રકરણ ૫: અમે સૌ (શાકભાજી અને ફળો)",
                    topics = listOf(
                        Topic(
                            id = "std1_guj_ch5_t1",
                            name = "૧. બટાકા, કોબીજ અને કેરી",
                            content = """બટાકું રે ભાઈ બટાકું, માટી નીચે ઊગતું બટાકું!
કેરી સૌને ભાવે, ઉનાળામાં આંબે આવે!""",
                            keyPoints = listOf("ફળો અને શાકભાજીની ઓળખ", "કા, ના, મા માત્રાઓનો પરિચય", "સ્વાદ અને ગુણો")
                        )
                    )
                ),
                Chapter(
                    id = "std1_guj_ch6",
                    title = "પ્રકરણ ૬: મજા પડે ભાઈ મજા પડે",
                    topics = listOf(
                        Topic(
                            id = "std1_guj_ch6_t1",
                            name = "૧. ત્રણ ઋતુઓ: શિયાળો, ઉનાળો, ચોમાસું",
                            content = """શિયાળામાં તાપણું તાપવાની મજા, ગરમ સ્વેટર પહેરવાની મજા!
ઉનાળામાં ઠંડા પાણીમાં નાહવાની મજા, આઈસ્ક્રીમ ખાવાની મજા!
ચોમાસામાં છત્રી ઓઢવાની મજા!""",
                            keyPoints = listOf("શિયાળો, ઉનાળો, ચોમાસું", "ઋતુ પ્રમાણે પોશાક અને ખોરાક", "પ, ડ, ત, ણ મૂળાક્ષરો")
                        )
                    )
                ),
                Chapter(
                    id = "std1_guj_ch7",
                    title = "પ્રકરણ ૭: ચપટી વાગી! (ચપ ચપ ચપ)",
                    topics = listOf(
                        Topic(
                            id = "std1_guj_ch7_t1",
                            name = "૧. ચપટી વાગી પટ પટ પટ",
                            content = """હાલતાં ચાલતાં ચપટી વગાડું, લખતાં વાંચતાં ચપટી વગાડું!
મમ્મીના કાનમાં ચપટી વગાડું, પપ્પાના કાનમાં ચપટી વગાડું!""",
                            keyPoints = listOf("પરિવારના સભ્યો: મમ્મી, પપ્પા, ભાઈ, બહેન", "ચપટીનો નાદ", "લ, ટ, ચ, ખ મૂળાક્ષરો")
                        )
                    )
                ),
                Chapter(
                    id = "std1_guj_ch8",
                    title = "પ્રકરણ ૮: હું તો મોટો થઈશ!",
                    topics = listOf(
                        Topic(
                            id = "std1_guj_ch8_t1",
                            name = "૧. આપણા વ્યવસાયકારો અને મદદગારો",
                            content = """- સુથારભાઈ લાકડું વહેરે, કરવત વડે ટેબલ ખુરશી બનાવે.
- લુહારભાઈ ધમણ ફૂંકે, લોઢું ટીપે.
- કુંભારભાઈ માટીમાંથી માટલાં બનાવે.
- ડોક્ટર દર્દીને તપાસે અને દવા આપે.""",
                            keyPoints = listOf("સમાજના સેવકો અને કારીગરો", "તેમના સાધનોની ઓળખ", "ઝ, હ, ઘ, ળ મૂળાક્ષરો")
                        )
                    )
                ),
                Chapter(
                    id = "std1_guj_ch9",
                    title = "પ્રકરણ ૯: પોપટે ખાધી પાકી કેરી",
                    topics = listOf(
                        Topic(
                            id = "std1_guj_ch9_t1",
                            name = "૧. પોપટ અને કાગડાની ચતુરાઈ",
                            content = """આંબાના ઝાડ પર પાકી મીઠી કેરી હતી. પોપટને ભૂખ લાગી.
કાગડાએ કહ્યું: 'કાં કાં કાં, આંબો મારો છે!'
પોપટે ફુગ્ગો ફોડી કાગડાને ભગાડ્યો અને નિરાંતે કેરી ખાધી.""",
                            keyPoints = listOf("બુદ્ધિ અને ચતુરાઈની વાર્તા", "પક્ષીઓ અને તેમના રંગ", "ભ, ય, ધ, ફ મૂળાક્ષરો")
                        )
                    )
                ),
                Chapter(
                    id = "std1_guj_ch10",
                    title = "પ્રકરણ ૧૦: આનંદી કાગડો & વડદાદા",
                    topics = listOf(
                        Topic(
                            id = "std1_guj_ch10_t1",
                            name = "૧. રાજા અને આનંદી કાગડો",
                            content = """રાજાએ કાગડાને કૂવામાં નાખ્યો, તેલની કઢાઈમાં નાખ્યો, ગોળના કોઠારમાં નાખ્યો. કાગડો હંમેશા હસતો અને ગીતો ગાતો: 'અમે આનંદી કાગડા ભાઈ!'""",
                            keyPoints = listOf("હંમેશા ખુશ રહેવાનો બોધ", "વડના ટેટા અને વડવાઈ", "સંપૂર્ણ બારાક્ષરી રિવિઝન")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std1_guj_quiz",
                    title = "ધોરણ ૧: કલરવ કસોટી",
                    questions = listOf(
                        Question(
                            text = "'કમળ' શબ્દનો પહેલો અક્ષર કયો છે?",
                            options = listOf("ક", "મ", "ળ", "ગ"),
                            correctAnswerIndex = 0,
                            explanation = "કમળ શબ્દ 'ક' થી શરૂ થાય છે."
                        ),
                        Question(
                            text = "આંબાના ઝાડ પર કયું ફળ ઊગે છે?",
                            options = listOf("કેરી", "સફરજન", "કેળું", "જામફળ"),
                            correctAnswerIndex = 0,
                            explanation = "આંબાના ઝાડ પર મીઠી રસદાર કેરી ઊગે છે."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std1_english",
            name = "અંગ્રેજી ફન (English Basics)",
            iconName = "translate",
            colorHex = "#3F51B5",
            standard = "ધોરણ ૧",
            chapters = listOf(
                Chapter(
                    id = "std1_eng_ch1",
                    title = "Chapter 1: Alphabet Fun (A to Z)",
                    topics = listOf(
                        Topic(
                            id = "std1_eng_ch1_t1",
                            name = "1. Capital and Small Letters",
                            content = """A for Apple, B for Ball, C for Cat, D for Dog, E for Elephant, F for Fish, G for Grapes, H for Hen, I for Ice-cream, J for Jug, K for Kite, L for Lion, M for Mango, N for Nest, O for Orange, P for Parrot, Q for Queen, R for Rose, S for Sun, T for Tree, U for Umbrella, V for Van, W for Watch, X for X-mas tree, Y for Yak, Z for Zebra.""",
                            keyPoints = listOf("Alphabet recognition A to Z", "Phonics sounds", "Tracing letters")
                        )
                    )
                ),
                Chapter(
                    id = "std1_eng_ch2",
                    title = "Chapter 2: Numbers (1 to 20)",
                    topics = listOf(
                        Topic(
                            id = "std1_eng_ch2_t1",
                            name = "1. Number Names and Counting",
                            content = """One (1), Two (2), Three (3), Four (4), Five (5), Six (6), Seven (7), Eight (8), Nine (9), Ten (10), Eleven (11), Twelve (12), Thirteen (13), Fourteen (14), Fifteen (15), Sixteen (16), Seventeen (17), Eighteen (18), Nineteen (19), Twenty (20).""",
                            keyPoints = listOf("Counting objects in English", "Writing number names", "Matching digits")
                        )
                    )
                ),
                Chapter(
                    id = "std1_eng_ch3",
                    title = "Chapter 3: Colours and Shapes",
                    topics = listOf(
                        Topic(
                            id = "std1_eng_ch3_t1",
                            name = "1. Primary Colours & Shapes",
                            content = """Colours: Red (લાલ), Green (લીલો), Blue (વાદળી), Yellow (પીળો), White (સફેદ), Black (કાળો), Orange (નારંગી), Pink (ગુલાબી).
Shapes: Circle (વર્તુળ), Square (ચોરસ), Triangle (ત્રિકોણ), Rectangle (લંબચોરસ).""",
                            keyPoints = listOf("Colour recognition", "Geometric shapes", "Real-world examples")
                        )
                    )
                ),
                Chapter(
                    id = "std1_eng_ch4",
                    title = "Chapter 4: Fruits and Vegetables",
                    topics = listOf(
                        Topic(
                            id = "std1_eng_ch4_t1",
                            name = "1. Healthy Food Vocabulary",
                            content = """Fruits: Apple, Banana, Mango, Grapes, Papaya, Orange.
Vegetables: Potato, Tomato, Onion, Brinjal, Carrot, Peas.""",
                            keyPoints = listOf("Fruit names in English", "Vegetable vocabulary", "Pronunciation")
                        )
                    )
                ),
                Chapter(
                    id = "std1_eng_ch5",
                    title = "Chapter 5: Animals and Birds",
                    topics = listOf(
                        Topic(
                            id = "std1_eng_ch5_t1",
                            name = "1. Domestic and Wild Animals",
                            content = """Domestic: Cow, Dog, Cat, Goat, Horse.
Wild: Lion, Tiger, Elephant, Monkey, Bear.
Birds: Peacock, Parrot, Sparrow, Crow, Pigeon, Duck.""",
                            keyPoints = listOf("Animal names", "Bird identification", "Animal sounds")
                        )
                    )
                ),
                Chapter(
                    id = "std1_eng_ch6",
                    title = "Chapter 6: Parts of the Body",
                    topics = listOf(
                        Topic(
                            id = "std1_eng_ch6_t1",
                            name = "1. My Body Parts",
                            content = """Head, Eyes, Nose, Ears, Mouth, Teeth, Hands, Fingers, Legs, Feet.
Eyes to see, Ears to hear, Nose to smell.""",
                            keyPoints = listOf("Body parts recognition", "Action verbs with body", "Rhymes")
                        )
                    )
                ),
                Chapter(
                    id = "std1_eng_ch7",
                    title = "Chapter 7: Action Words",
                    topics = listOf(
                        Topic(
                            id = "std1_eng_ch7_t1",
                            name = "1. Simple Verbs and Actions",
                            content = """Stand up, Sit down, Clap your hands, Jump, Run, Walk, Read, Write, Eat, Drink, Sleep, Dance, Sing.""",
                            keyPoints = listOf("Physical response actions", "Classroom commands", "Daily actions")
                        )
                    )
                ),
                Chapter(
                    id = "std1_eng_ch8",
                    title = "Chapter 8: Rhymes and Stories",
                    topics = listOf(
                        Topic(
                            id = "std1_eng_ch8_t1",
                            name = "1. Classic Nursery Rhymes",
                            content = """- Twinkle Twinkle Little Star
- Johny Johny Yes Papa
- Baa Baa Black Sheep
- Humpty Dumpty sat on a wall""",
                            keyPoints = listOf("Rhythm and melody", "Sentence recitation", "Vocabulary in context")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std1_eng_quiz",
                    title = "Std 1: English Fun Quiz",
                    questions = listOf(
                        Question(
                            text = "Which letter comes after 'A'?",
                            options = listOf("B", "C", "D", "Z"),
                            correctAnswerIndex = 0,
                            explanation = "Letter 'B' comes immediately after 'A'."
                        ),
                        Question(
                            text = "What colour is an Apple?",
                            options = listOf("Red", "Blue", "Black", "Green"),
                            correctAnswerIndex = 0,
                            explanation = "A ripe apple is red."
                        )
                    )
                )
            )
        )
    )

    // ==========================================
    // ધોરણ ૨ (STANDARD 2)
    // ==========================================
    val std2Subjects = listOf(
        Subject(
            id = "std2_math",
            name = "ગણિત ગમ્મત (Mathematics)",
            iconName = "functions",
            colorHex = "#FF5722",
            standard = "ધોરણ ૨",
            chapters = listOf(
                Chapter(
                    id = "std2_math_ch1",
                    title = "પ્રકરણ ૧: શું લાંબુ છે, શું ગોળ છે?",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch1_t1",
                            name = "૧. આકારો અને સપાટી",
                            content = """- લાંબી વસ્તુઓ: બેટ, પેન્સિલ, વાંસળી, સીડી.
- ગોળ વસ્તુઓ: સિક્કો, બંગડી, રોટલી, દડો.
- થપ્પી કરી શકાય: પુસ્તકો, સાબુ, ખોખાં.""",
                            keyPoints = listOf("લાંબી અને ગોળ વસ્તુઓનું વર્ગીકરણ", "સપાટ સપાટી અને થપ્પી", "ગબડતી અને સરકતી વસ્તુઓ")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch2",
                    title = "પ્રકરણ ૨: જૂથમાં ગણવું",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch2_t1",
                            name = "૧. ૨, ૫ અને ૧૦ ના જૂથ",
                            content = """ચપ્પલની જોડી (૨), આંગળીઓ (૫), દસની નોટો (૧૦).
જૂથ બનાવીને ઝડપી ગણતરી કરવી.""",
                            keyPoints = listOf("જોડી અને જૂથની સમજ", "અંદાજ લગાવવો", "સરવાળાનું સરળ રૂપ")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch3",
                    title = "પ્રકરણ ૩: તમે કેટલું ઊંચકી શકો?",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch3_t1",
                            name = "૧. ભારે અને હલકી વસ્તુઓ",
                            content = """- ગધેડા અને મીઠાની વાર્તા.
- કાગળ પીંછા જેવો હલકો છે, પથ્થર ભારે છે.
- ચીંચવો (સી-સો) પર ભારે વ્યક્તિ નીચે જાય છે.""",
                            keyPoints = listOf("વજનની સરખામણી", "ચીંચવા પર સંતુલન", "વજન ઊંચકવાની ક્ષમતા")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch4",
                    title = "પ્રકરણ ૪: દસ-દસની ગણતરી",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch4_t1",
                            name = "૧. ૧૦ થી ૧૦૦ સુધી દસના જૂથ",
                            content = """૧૦, ૨૦, ૩૦, ૪૦, ૫૦, ૬૦, ૭૦, ૮૦, ૯૦, ૧૦૦.
પીલું અને શિયાળની વાર્તા: ટોપલીમાં ૧૦-૧૦ પીલું.""",
                            keyPoints = listOf("દસનું જૂથ બનાવવું", "દસ-દસની ગણતરી", "૧૦૦ સુધી મૌખિક ગણતરી")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch5",
                    title = "પ્રકરણ ૫: પેટર્ન (Patterns)",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch5_t1",
                            name = "૧. સાડી, લાદી અને વાડની ભાત",
                            content = """પ્રકૃતિમાં પેટર્ન: પાંદડાની ડિઝાઇન, ઝીબ્રાની પટ્ટીઓ.
સંખ્યા પેટર્ન: ૨, ૪, ૬, ૮, ૧૦... / ૫, ૧૦, ૧૫, ૨૦...""",
                            keyPoints = listOf("આકારો અને રંગોની પેટર્ન", "સંખ્યાની કુદકા પેટર્ન", "નવી પેટર્નનું નિર્માણ")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch6",
                    title = "પ્રકરણ ૬: પગની છાપ (Footprints)",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch6_t1",
                            name = "૧. પ્રાણીઓ અને વસ્તુઓની છાપ",
                            content = """હાથી, કૂતરો, બતક અને દેડકાના પગની છાપ.
વાટકી, બંગડી, સિક્કા અને રબરની છાપ પાડી આકારો બનાવવા.""",
                            keyPoints = listOf("છાપ દ્વારા આકારોની ઓળખ", "વર્તુળ, ચોરસ, ત્રિકોણ", "સર્જનાત્મક ચિત્રકામ")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch7",
                    title = "પ્રકરણ ૭: જગ અને મગ (ક્ષમતા)",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch7_t1",
                            name = "૧. પ્રવાહીનું માપન અને વાસણો",
                            content = """લીંબુ શરબત બનાવવું: ૧ ગ્લાસમાં ૧ ચમચી ખાંડ અને અડધું લીંબુ.
ડોલ, જગ, ગ્લાસ, કપની ક્ષમતા માપવી.""",
                            keyPoints = listOf("પ્રવાહી ક્ષમતાની સરખામણી", "લીટર અને મિલીલીટરની સમજ", "વ્યવહારુ ગણતરી")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch8",
                    title = "પ્રકરણ ૮: દશક અને એકમ",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch8_t1",
                            name = "૧. સ્થાનકિંમત અને નોટ-સિક્કા",
                            content = """₹૧૦ ની નોટો અને ₹૧ ના સિક્કા.
દા.ત. ₹૨૪ = ૨ દશક (₹૨૦) + ૪ એકમ (₹૪).""",
                            keyPoints = listOf("દશક અને એકમની સ્થાનકિંમત", "રૂપિયા-પૈસામાં રૂપાંતર", "સંખ્યા વિભાજન")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch9",
                    title = "પ્રકરણ ૯: મારો મજાનો દિવસ (કેલેન્ડર)",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch9_t1",
                            name = "૧. અઠવાડિયાના વાર અને મહિના",
                            content = """૭ વાર: સોમવાર, મંગળવાર, બુધવાર, ગુરુવાર, શુક્રવાર, શનિવાર, રવિવાર.
૧૨ મહિના: કાર્તક થી આસો / જાન્યુઆરી થી ડિસેમ્બર.""",
                            keyPoints = listOf("અઠવાડિયાના ૭ વારનો ક્રમ", "ઋતુઓ અને મહિના", "શાળાનું સમયપત્રક")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch10",
                    title = "પ્રકરણ ૧૦: અમારા અંકો ઉમેરો",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch10_t1",
                            name = "૧. રમત રમીને સરવાળા",
                            content = """પાસાની રમત: બે પાસા ફેંકી અંકો ઉમેરવા.
૧૬ + ૭ = ૨૩, ઝડપથી મનમાં સરવાળા કરવાની રીત.""",
                            keyPoints = listOf("ત્રણ સંખ્યાઓના સરવાળા", "મૌખિક ગણતરી કુશળતા", "રમત સાથે ગણિત")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch11",
                    title = "પ્રકરણ ૧૧: લીટીઓ જ લીટીઓ",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch11_t1",
                            name = "૧. ઊભી, આડી અને ત્રાંસી લીટીઓ",
                            content = """- ઊભી લીટી (Standing line)
- આડી લીટી (Sleeping line)
- ત્રાંસી લીટી (Slanting line)
- વળાંકવાળી લીટી (Curved line)""",
                            keyPoints = listOf("લીટીઓના પ્રકારો", "લીટીઓથી ચિત્રો અને નૃત્ય મુદ્રાઓ", "ઘડિયાળના કાંટા")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch12",
                    title = "પ્રકરણ ૧૨: આપો અને લો (સરવાળા-બાદબાકી)",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch12_t1",
                            name = "૧. વદ્દીવાળા સરવાળા અને દસકાવાળી બાદબાકી",
                            content = """મોતીની માળા બનાવી વદ્દી અને દસકો લેવાની સાદી સમજ.
૨૮ + ૧૫ = ૪૩, ૩૫ - ૧૭ = ૧૮.""",
                            keyPoints = listOf("બે અંકના વદ્દીવાળા સરવાળા", "દસકાવાળી બાદબાકી", "વ્યવહારુ કોયડા")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch13",
                    title = "પ્રકરણ ૧૩: સૌથી લાંબુ ડગલું (અંતર)",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch13_t1",
                            name = "૧. વેંત, આંગળી અને ડગલાંથી માપન",
                            content = """ટેબલની લંબાઈ વેંતથી માપવી, મેદાનનું માપ પગલાંથી માપવું.
બિલાડી અને ઉંદર વચ્ચેનું અંતર.""",
                            keyPoints = listOf("અંતર અને લંબાઈની સરખામણી", "શરીરના અંગો દ્વારા માપન", "અંદાજ લગાવવો")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch14",
                    title = "પ્રકરણ ૧૪: પક્ષીઓ આવે પક્ષીઓ જાય",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch14_t1",
                            name = "૧. જૂથમાં પક્ષીઓની ગણતરી",
                            content = """સરોવરમાં ૨૫ બગલા હતા, બીજા ૧૬ આવ્યા = ૨૫ + ૧૬ = ૪૧.
સાંજે ૧૨ ઊડી ગયા = ૪૧ - ૧૨ = ૨૯.""",
                            keyPoints = listOf("વ્યવહારુ સરવાળા-બાદબાકી", "ટોકન કાર્ડ વડે ગણતરી", "સમસ્યા નિવારણ")
                        )
                    )
                ),
                Chapter(
                    id = "std2_math_ch15",
                    title = "પ્રકરણ ૧૫: કેટલી ચોટલી છે? (માહિતી)",
                    topics = listOf(
                        Topic(
                            id = "std2_math_ch15_t1",
                            name = "૧. નામ અને વાળની ગણતરી",
                            content = """વર્ગખંડમાં મિત્રોના નામમાં અક્ષરોની સંખ્યા ગણવી.
કોને કયું ફળ ગમે છે તેનું કોષ્ટક બનાવવું.""",
                            keyPoints = listOf("ડેટા એકત્રીકરણ", "કોષ્ટક બનાવવું અને પ્રશ્નોત્તરી", "સૌથી વધુ અને ઓછું")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std2_math_quiz",
                    title = "ધોરણ ૨: ગણિત કસોટી",
                    questions = listOf(
                        Question(
                            text = "સંખ્યા '૩૭' માં દશકનો અંક કયો છે?",
                            options = listOf("૩", "૭", "૧૦", "૩૦"),
                            correctAnswerIndex = 0,
                            explanation = "૩૭ = ૩ દશક (૩૦) અને ૭ એકમ. તેથી દશકનો અંક ૩ છે."
                        ),
                        Question(
                            text = "અઠવાડિયામાં કુલ કેટલા વાર (દિવસો) હોય છે?",
                            options = listOf("૭", "૫", "૬", "૧૨"),
                            correctAnswerIndex = 0,
                            explanation = "અઠવાડિયામાં સોમ થી રવિ કુલ ૭ વાર હોય છે."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std2_gujarati",
            name = "કલ્લોલ (ગુજરાતી)",
            iconName = "book",
            colorHex = "#E91E63",
            standard = "ધોરણ ૨",
            chapters = listOf(
                Chapter(
                    id = "std2_guj_ch1",
                    title = "પ્રકરણ ૧: શરણાઈ, ઢોલક અને રંગ (વાંસળીવાળો)",
                    topics = listOf(
                        Topic(
                            id = "std2_guj_ch1_t1",
                            name = "૧. વાંસળીવાળાની વાર્તા",
                            content = """ગામમાં ઉંદરોનો ત્રાસ હતો. વાંસળીવાળાએ મીઠી સૂર વગાડી બધા ઉંદરોને નદીમાં ભગાડ્યા. ગામલોકોએ રૂપિયા ન આપ્યા એટલે તેણે બાળકોને વાંસળી વગાડી ભેગા કર્યા.""",
                            keyPoints = listOf("વાર્તામાંથી બોધ: વચન પાળવું", "ઉંદર અને વાંસળીના અવાજો", "જોડાક્ષર વાળા શબ્દો")
                        )
                    )
                ),
                Chapter(
                    id = "std2_guj_ch2",
                    title = "પ્રકરણ ૨: દાદા ખોવાયા છે (મેળો)",
                    topics = listOf(
                        Topic(
                            id = "std2_guj_ch2_t1",
                            name = "૧. આનંદ મેળો અને યજ્ઞ",
                            content = """વાત્રકનગરમાં આનંદ મેળો હતો. યજ્ઞ તેના દાદા ત્રિકમદાસ સાથે ગયો. ચકડોળમાં ફર્યો અને રમકડાં જોતાં ખોવાઈ ગયો. પોલીસ અંકલે તેને દાદા પાસે પહોંચાડ્યો.""",
                            keyPoints = listOf("મેળાનું સુંદર વર્ણન", "સંકટ સમયમાં પોલીસની મદદ", "વાચન અને શ્રુતલેખન")
                        )
                    )
                ),
                Chapter(
                    id = "std2_guj_ch3",
                    title = "પ્રકરણ ૩: આટલા બધા રમકડાં!",
                    topics = listOf(
                        Topic(
                            id = "std2_guj_ch3_t1",
                            name = "૧. રૂપેશકાકાનું ટોય હાઉસ",
                            content = """રૂપેશકાકાના ઘરમાં રમકડાં જ રમકડાં! અક્ષય અને શ્રીકાંત ત્યાં ગયા. બોલતું વાંદરું અને જેસીબીથી રમવાની મજા પડી.""",
                            keyPoints = listOf("રમકડાંની વહેંચણી અને પ્રેમ", "ક્ષ, શ્ર, ઋ, રૂ અક્ષરોની ઓળખ", "માટીકામથી રમકડાં")
                        )
                    )
                ),
                Chapter(
                    id = "std2_guj_ch4",
                    title = "પ્રકરણ ૪: જંગલ બુક",
                    topics = listOf(
                        Topic(
                            id = "std2_guj_ch4_t1",
                            name = "૧. સિંહ અને શિયાળની વાર્તા",
                            content = """સિંહ ઘરડો થઈ ગયો હતો. શિયાળે સસલાને પકડવા માટે સિંહના મરવાનું નાટક કર્યું. સસલાએ ચતુરાઈ વાપરી પોતાની જાન બચાવી.""",
                            keyPoints = listOf("સસલાની ચતુરાઈ", "પ્રાણીઓનો સ્વભાવ", "અભિનય સાથે વાર્તાકથન")
                        )
                    )
                ),
                Chapter(
                    id = "std2_guj_ch5",
                    title = "પ્રકરણ ૫: મારે તો બસ રમવું છે!",
                    topics = listOf(
                        Topic(
                            id = "std2_guj_ch5_t1",
                            name = "૧. દેશી રમતો અને ગીત",
                            content = """સતોડિયું, ગિલ્લી-દંડા, પકડદાવ, આંધળો પાટો, ખો-ખો. રમતો રમવાથી શરીર તંદુરસ્ત બને છે.""",
                            keyPoints = listOf("પરંપરાગત દેશી રમતો", "શારીરિક કસરતનું મહત્વ", "રમતના નિયમો")
                        )
                    )
                ),
                Chapter(
                    id = "std2_guj_ch6",
                    title = "પ્રકરણ ૬: પર્વતનો મુરબ્બો",
                    topics = listOf(
                        Topic(
                            id = "std2_guj_ch6_t1",
                            name = "૧. બજારમાં પર્વત (બળદ) ભાગ્યો!",
                            content = """અમૃતકાકાનો બળદ પર્વત બજારમાં દોડ્યો. શાકભાજીની લારી ઊંધી વળી, ફુગ્ગા ઊડી ગયા! ખૂબ રમૂજી વાતાવરણ સર્જાયું.""",
                            keyPoints = listOf("રમૂજી વાર્તા અને ચિત્રવર્ણન", "બજારના દ્રશ્યો", "જોડાક્ષર લેખન")
                        )
                    )
                ),
                Chapter(
                    id = "std2_guj_ch7",
                    title = "પ્રકરણ ૭: આમ પણ હોય!",
                    topics = listOf(
                        Topic(
                            id = "std2_guj_ch7_t1",
                            name = "૧. સોમાભાઈ અને ગોરિયો બળદ",
                            content = """સોમાભાઈના બે બળદ: કાળિયો અને ગોરિયો. ગોરિયો વાડીમાં ખોવાઈ ગયો અને બાજરીના રોટલાના કોપટામાંથી નીકળ્યો!""",
                            keyPoints = listOf("કલ્પના અને વિનોદ", "ખેતી અને અનાજની વાવણી", "વાર્તા સર્જન")
                        )
                    )
                ),
                Chapter(
                    id = "std2_guj_ch8",
                    title = "પ્રકરણ ૮: સોય, સંચો ને સાબુ",
                    topics = listOf(
                        Topic(
                            id = "std2_guj_ch8_t1",
                            name = "૧. બિલ્લીમાસીની દિલ્હી યાત્રા",
                            content = """બિલ્લીમાસીને દિલ્હી જવું હતું. તે ખેડૂત, પીંજારો, વણકર, ધોબી, દરજી, મોચી અને સુથાર પાસે ગઈ અને ગાડી બનાવી.""",
                            keyPoints = listOf("કારીગરોના સાધનો અને કામ", "સહકારની ભાવના", "સંવાદ લેખન")
                        )
                    )
                ),
                Chapter(
                    id = "std2_guj_ch9",
                    title = "પ્રકરણ ૯: આપણે સૌ તોફાની!",
                    topics = listOf(
                        Topic(
                            id = "std2_guj_ch9_t1",
                            name = "૧. બાળ હનુમાનજીની વાર્તા",
                            content = """માતા અંજની અને પિતા કેસરી. બાળ હનુમાનજીએ સૂર્યને લાલ ફળ સમજી ગળી લીધો!""",
                            keyPoints = listOf("બાળ હનુમાનની બાળલીલા", "માતૃપ્રેમ", "શબ્દભંડોળ")
                        )
                    )
                ),
                Chapter(
                    id = "std2_guj_ch10",
                    title = "પ્રકરણ ૧૦: કામગરી મરઘી (કુકડે કૂક)",
                    topics = listOf(
                        Topic(
                            id = "std2_guj_ch10_t1",
                            name = "૧. કલક મરઘી અને ઘઉંનો દાણો",
                            content = """મરઘીને ઘઉંનો દાણો મળ્યો. કુતરો, બિલાડી અને વાંદરાએ મદદ ન કરી. મરઘીએ જાતે વાવ્યો, લણ્યો અને રોટલી બનાવીને બચ્ચાઓ સાથે ખાધી.""",
                            keyPoints = listOf("મહેનતનો મીઠો રોટલો", "આળસનું પરિણામ", "ક્રિયાપદોની સમજ")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std2_guj_quiz",
                    title = "ધોરણ ૨: કલ્લોલ કસોટી",
                    questions = listOf(
                        Question(
                            text = "રૂપેશકાકાના ઘરમાં શું હતું?",
                            options = listOf("ટોય હાઉસ (રમકડાં)", "સિનેમા ઘર", "પુસ્તકાલય", "હોસ્પિટલ"),
                            correctAnswerIndex = 0,
                            explanation = "રૂપેશકાકાએ બાળકો માટે સરસ મજાનું ટોય હાઉસ બનાવ્યું હતું."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std2_english",
            name = "અંગ્રેજી (English Basics)",
            iconName = "translate",
            colorHex = "#3F51B5",
            standard = "ધોરણ ૨",
            chapters = listOf(
                Chapter(
                    id = "std2_eng_ch1",
                    title = "Unit 1: Let's Revise (Alphabet & Phonics)",
                    topics = listOf(
                        Topic(
                            id = "std2_eng_ch1_t1",
                            name = "1. Vowels and Consonants",
                            content = """Vowels: A, E, I, O, U (5 vowels).
Consonants: Remaining 21 letters.
Three-letter words: Bat, Cat, Mat, Pen, Hen, Pin, Tin, Pot, Sun.""",
                            keyPoints = listOf("Vowels identification", "Sight words", "Short vowel sounds")
                        )
                    )
                ),
                Chapter(
                    id = "std2_eng_ch2",
                    title = "Unit 2: Numbers & Countables (1 to 50)",
                    topics = listOf(
                        Topic(
                            id = "std2_eng_ch2_t1",
                            name = "1. Tens and Ones in English",
                            content = """Counting in tens: Ten, Twenty, Thirty, Forty, Fifty.
Singular and Plural: One apple - Two apples, One book - Five books.""",
                            keyPoints = listOf("Number spelling 1 to 50", "Singular and Plural (s/es)", "Simple counting sentences")
                        )
                    )
                ),
                Chapter(
                    id = "std2_eng_ch3",
                    title = "Unit 3: My Family & Helpers",
                    topics = listOf(
                        Topic(
                            id = "std2_eng_ch3_t1",
                            name = "1. Family Members and Community Helpers",
                            content = """Father, Mother, Brother, Sister, Grandfather, Grandmother.
Doctor, Teacher, Police, Farmer, Postman, Driver.""",
                            keyPoints = listOf("Family relationships", "Helper professions", "Sentences: This is my mother.")
                        )
                    )
                ),
                Chapter(
                    id = "std2_eng_ch4",
                    title = "Unit 4: Things in the Classroom & House",
                    topics = listOf(
                        Topic(
                            id = "std2_eng_ch4_t1",
                            name = "1. Objects and Simple Sentences",
                            content = """Blackboard, Chalk, Duster, Bench, Bag, Water bottle, Pencil, Eraser.
Table, Chair, Bed, Fan, Cupboard, Clock.""",
                            keyPoints = listOf("Common nouns", "Articles (A/An)", "Sentences: This is a pencil.")
                        )
                    )
                ),
                Chapter(
                    id = "std2_eng_ch5",
                    title = "Unit 5: Action Words and Commands",
                    topics = listOf(
                        Topic(
                            id = "std2_eng_ch5_t1",
                            name = "1. Doing Words (Verbs)",
                            content = """Clapping, Jumping, Running, Walking, Swimming, Drinking, Reading, Writing, Laughing, Crying.""",
                            keyPoints = listOf("Action verbs with -ing", "Classroom instructions", "Demonstration")
                        )
                    )
                ),
                Chapter(
                    id = "std2_eng_ch6",
                    title = "Unit 6: Animals, Birds & Their Sounds",
                    topics = listOf(
                        Topic(
                            id = "std2_eng_ch6_t1",
                            name = "1. Animal Homes & Sounds",
                            content = """Dog barks, Cat meows, Cow moos, Lion roars, Duck quacks, Sparrow chirps.
Horse in stable, Bird in nest, Dog in kennel.""",
                            keyPoints = listOf("Animal sound verbs", "Animal shelters", "Nature vocabulary")
                        )
                    )
                ),
                Chapter(
                    id = "std2_eng_ch7",
                    title = "Unit 7: Opposites and Adjectives",
                    topics = listOf(
                        Topic(
                            id = "std2_eng_ch7_t1",
                            name = "1. Common Opposite Pairs",
                            content = """Big x Small, Tall x Short, Hot x Cold, Happy x Sad, Up x Down, Fast x Slow, Day x Night.""",
                            keyPoints = listOf("Opposite words", "Descriptive adjectives", "Picture matching")
                        )
                    )
                ),
                Chapter(
                    id = "std2_eng_ch8",
                    title = "Unit 8: Rhymes and Simple Stories",
                    topics = listOf(
                        Topic(
                            id = "std2_eng_ch8_t1",
                            name = "1. Reading Comprehension",
                            content = """- Teddy Bear, Teddy Bear turn around!
- Hickory Dickory Dock
- Two Little Dicky Birds
- The Thirsty Crow short story.""",
                            keyPoints = listOf("Simple story reading", "Moral of the story", "Pronunciation fluency")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std2_eng_quiz",
                    title = "Std 2: English Quiz",
                    questions = listOf(
                        Question(
                            text = "What is the opposite of 'Big'?",
                            options = listOf("Small", "Tall", "Cold", "Fat"),
                            correctAnswerIndex = 0,
                            explanation = "The opposite of Big is Small."
                        )
                    )
                )
            )
        )
    )

    // ==========================================
    // ધોરણ ૩ (STANDARD 3)
    // ==========================================
    val std3Subjects = listOf(
        Subject(
            id = "std3_math",
            name = "ગણિત ગમ્મત (Mathematics)",
            iconName = "functions",
            colorHex = "#FF5722",
            standard = "ધોરણ ૩",
            chapters = listOf(
                Chapter(
                    id = "std3_math_ch1",
                    title = "પ્રકરણ ૧: ક્યાંથી જોવું? (Views & Symmetry)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch1_t1",
                            name = "૧. સામેથી, બાજુમાંથી અને ઉપરથી દેખાવ",
                            content = """કાર, સીડી, કુકર અને ટેબલનો દેખાવ. દર્પણમાં અડધો ભાગ જોઈ આખો આકાર બનાવવો (સપ્રમાણતા).""",
                            keyPoints = listOf("ટોપ વ્યૂ, સાઈડ વ્યૂ, ફ્રન્ટ વ્યૂ", "સપ્રમાણ રેખા (Mirror Halves)", "બિંદુઓની રંગોળી")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch2",
                    title = "પ્રકરણ ૨: સંખ્યાની ગમ્મત (Numbers 100 to 1000)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch2_t1",
                            name = "૧. સદી, અડધી સદી અને સ્થાનકિંમત",
                            content = """ક્રિકેટરોનો સ્કોર: ૧ સદી = ૧૦૦ રન, અડધી સદી = ૫૦ રન.
૧૦૧ થી ૯૯૯ સુધી સંખ્યાનું અંક અને શબ્દમાં લેખન. ૧૦, ૫૦ અને ૧૦૦ ના કુદકા.""",
                            keyPoints = listOf("ત્રણ અંકની સંખ્યાની સ્થાનકિંમત", "વિસ્તૃત રૂપ (Expansion)", "ચડતો અને ઊતરતો ક્રમ")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch3",
                    title = "પ્રકરણ ૩: આપ-લેની ગમ્મત (સરવાળા)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch3_t1",
                            name = "૧. ત્રણ અંકના સરવાળા અને કાર્ડ પદ્ધતિ",
                            content = """કીટ્ટુનું ઘર અને ૧૦ ના કુદકા.
૨૩૭ + ૧૫૨ = ૩૮૯. વદ્દીવાળા સરવાળા અને મૌખિક ચકાસણી.""",
                            keyPoints = listOf("ત્રણ અંકના વદ્દીવાળા સરવાળા", "ટોકન કાર્ડ વડે ગણતરી", "સરવાળાના કોયડા")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch4",
                    title = "પ્રકરણ ૪: લાંબુ અને ટૂંકું (મીટર & સેમી)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch4_t1",
                            name = "૧. મીટર અને સેન્ટીમીટરનું માપન",
                            content = """૧ મીટર (m) = ૧૦૦ સેન્ટીમીટર (cm).
માપપટ્ટી (Scale) વડે પેન્સિલ, નોટબુક અને ટેબલ માપવા.""",
                            keyPoints = listOf("૧ મીટર = ૧૦૦ સેમી", "માપપટ્ટીનો સાચો ઉપયોગ", "લંબાઈના વ્યવહારુ એકમો")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch5",
                    title = "પ્રકરણ ૫: આકાર અને ભાત (ડિઝાઇન)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch5_t1",
                            name = "૧. ખૂણા, કિનારીઓ અને ટેન્ગ્રામ",
                            content = """- ધાર અને ખૂણા: ચોરસને ૪ ખૂણા, ગોળને ૦ ખૂણા.
- ૫ અને ૭ ટુકડાઓનો ટેન્ગ્રામ (Tangram).
- ભોંયતળિયાની લાદીની ડિઝાઇન (Tessellation).""",
                            keyPoints = listOf("ખૂણા અને સીધી-વળાંકવાળી ધાર", "ટેન્ગ્રામથી પ્રાણી-વસ્તુના આકારો", "લાદીની પેટર્ન")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch6",
                    title = "પ્રકરણ ૬: આપ-લેની ગમ્મત ૨ (બાદબાકી)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch6_t1",
                            name = "૧. ત્રણ અંકની દસકાવાળી બાદબાકી",
                            content = """ક્રિકેટ મેચ: ૨૩૬ માંથી ૧૪૮ રન બાદ કરવા.
દસકાવાળી બાદબાકી અને સરવાળા વડે જવાબની ચકાસણી.""",
                            keyPoints = listOf("ત્રણ અંકની બાદબાકી", "દસકો લેવાની રીત", "વ્યવહારુ વેપાર હિસાબ")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch7",
                    title = "પ્રકરણ ૭: સમય વહી જાય છે (ઘડિયાળ)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch7_t1",
                            name = "૧. કલાક, મિનિટ અને કેલેન્ડર",
                            content = """૧ કલાક = ૬૦ મિનિટ, ૧ મિનિટ = ૬૦ સેકન્ડ.
ઘડિયાળમાં સમય વાંચવો (કલાક કાંટો અને મિનિટ કાંટો).
જન્મ તારીખ અને ઉંમરની ગણતરી.""",
                            keyPoints = listOf("ઘડિયાળ જોવી અને સમય નોંધવો", "કેલેન્ડરના તહેવારો", "સમયગાળો નક્કી કરવો")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch8",
                    title = "પ્રકરણ ૮: વધુ ભારે કોણ? (કિગ્રા અને ગ્રામ)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch8_t1",
                            name = "૧. કિલોગ્રામ (kg) અને ગ્રામ (g)",
                            content = """૧ કિલોગ્રામ = ૧૦૦૦ ગ્રામ.
ત્રાજવું અને વજનિયાં (૧૦૦g, ૨૦૦g, ૫૦૦g, ૧kg, ૨kg, ૫kg).
ગોળ અને મગફળીનું વજન.""",
                            keyPoints = listOf("૧ કિગ્રા = ૧૦૦૦ ગ્રામ", "ત્રાજવાનું સંતુલન", "વજનિયાંની પસંદગી")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch9",
                    title = "પ્રકરણ ૯: કેટલી વખત? (ગુણાકાર)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch9_t1",
                            name = "૧. પુનરાવર્તિત સરવાળો એટલે ગુણાકાર",
                            content = """૫ બકરીઓના પગ = ૪ + ૪ + ૪ + ૪ + ૪ = ૫ × ૪ = ૨૦ પગ.
૧ થી ૧૦ ના ઘડિયા અને ગુણાકારની રીતો.""",
                            keyPoints = listOf("ગુણાકાર = પુનરાવર્તિત સરવાળો", "ઘડિયાનું નિર્માણ", "ગુણાકારના વ્યવહારુ દાખલા")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch10",
                    title = "પ્રકરણ ૧૦: ભાત (પેટર્ન) ની રમત",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch10_t1",
                            name = "૧. ગુપ્ત સંદેશ અને સંખ્યા પેટર્ન",
                            content = """ગુપ્ત સંદેશ: ૧ = A, ૨ = B, ૩ = C...
સંખ્યાના સરવાળાની સમાન પેટર્ન.
બેકી સંખ્યા (૨, ૪, ૬, ૮...) અને એકી સંખ્યા (૧, ૩, ૫, ૭...).""",
                            keyPoints = listOf("એકી અને બેકી સંખ્યાઓ", "ગુપ્ત કોડ સંદેશ", "સર્જનાત્મક પેટર્ન")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch11",
                    title = "પ્રકરણ ૧૧: જગ અને મગ (લીટર-મિલી)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch11_t1",
                            name = "૧. ૧ લીટર = ૧૦૦૦ મિલીલીટર",
                            content = """બન્ની અને બન્નોના લગ્નમાં ખીરનું વિતરણ.
૫૦૦ મિલી + ૫૦૦ મિલી = ૧ લીટર.
પાણીની ટાંકી અને ડોલનું માપન.""",
                            keyPoints = listOf("૧ લીટર = ૧૦૦૦ મિલી", "પ્રવાહી મિશ્રણ અને સરવાળા", "દવા-ઇન્જેક્શનનું માપ")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch12",
                    title = "પ્રકરણ ૧૨: આપણે સરખા ભાગે વહેંચી શકીએ? (ભાગાકાર)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch12_t1",
                            name = "૧. સરખા ભાગે વહેંચણી એટલે ભાગાકાર",
                            content = """૧૨ લાડુ ૪ થાળીમાં સરખે ભાગે વહેંચતા દરેક થાળીમાં ૩ લાડુ આવે (૧૨ ÷ ૪ = ૩).
પુનરાવર્તિત બાદબાકી સ્વરૂપે ભાગાકાર.""",
                            keyPoints = listOf("ભાગાકારની પ્રાથમિક સંકલ્પના", "સરખા ભાગ પાડવા", "ભાગાકારના સાદા દાખલા")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch13",
                    title = "પ્રકરણ ૧૩: સ્માર્ટ ચાર્ટ (Smart Charts)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch13_t1",
                            name = "૧. આવૃત્તિ ચિહ્ન અને સ્તંભ આલેખ",
                            content = """રસ્તા પર વાહનોની ગણતરી (બસ, કાર, સાયકલ, રીક્ષા).
ચાર્ટ જોઈને સૌથી વધુ અને સૌથી ઓછા વાહનો શોધવા.""",
                            keyPoints = listOf("ટેલી માર્ક્સ (Tally Marks)", "ચિત્ર આલેખનું વાચન", "તારણો કાઢવા")
                        )
                    )
                ),
                Chapter(
                    id = "std3_math_ch14",
                    title = "પ્રકરણ ૧૪: રૂપિયા અને પૈસા (Money)",
                    topics = listOf(
                        Topic(
                            id = "std3_math_ch14_t1",
                            name = "૧. ખરીદી, રોકડ મેમો અને બિલ",
                            content = """૧ રૂપિયો = ૧૦૦ પૈસા.
દુકાનદાર પાસેથી પેન, નોટબુક ખરીદી બિલ બનાવવું અને છૂટા પૈસાનો હિસાબ કરવો.""",
                            keyPoints = listOf("રૂપિયા અને પૈસાનું રૂપાંતર", "રોકડ મેમો (Cash Memo)", "દૈનિક વ્યવહારનું ગણિત")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std3_math_quiz",
                    title = "ધોરણ ૩: ગણિત કસોટી",
                    questions = listOf(
                        Question(
                            text = "૧ મીટર બરાબર કેટલા સેન્ટીમીટર થાય?",
                            options = listOf("૧૦૦ સેમી", "૧૦ સેમી", "૧૦૦૦ સેમી", "૫૦ સેમી"),
                            correctAnswerIndex = 0,
                            explanation = "૧ મીટર (m) = ૧૦૦ સેન્ટીમીટર (cm)."
                        ),
                        Question(
                            text = "૫ × ૮ બરાબર કેટલા થાય?",
                            options = listOf("૪૦", "૩૫", "૪૫", "૫૮"),
                            correctAnswerIndex = 0,
                            explanation = "૫ અઠ્ઠા ૪૦ થાય."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std3_gujarati",
            name = "કલશોર (ગુજરાતી)",
            iconName = "book",
            colorHex = "#E91E63",
            standard = "ધોરણ ૩",
            chapters = listOf(
                Chapter(
                    id = "std3_guj_ch1",
                    title = "પ્રકરણ ૧: વાંદરાને વાંચતા ન આવડે",
                    topics = listOf(
                        Topic(
                            id = "std3_guj_ch1_t1",
                            name = "૧. ખટખટ વાંદરો અને સુગરીની સલાહ",
                            content = """ખટખટ વાંદરાને શિયાળામાં ઠંડી લાગતી હતી. સુગરી (ચટપટ) એ ઘર બનાવવાની સલાહ આપી પણ વાંદરાએ માન્યું નહિ અને હેરાન થયો.""",
                            keyPoints = listOf("ઘરનું મહત્વ અને સલાહ માનવી", "ઋતુઓ અને પ્રાણીઓનું જીવન", "જોડાક્ષર વાચન")
                        )
                    )
                ),
                Chapter(
                    id = "std3_guj_ch2",
                    title = "પ્રકરણ ૨: પોટલાં કે વ્હાલ! (વાદળાંની ગમ્મત)",
                    topics = listOf(
                        Topic(
                            id = "std3_guj_ch2_t1",
                            name = "૧. ગુલાબી ઠંડી અને વાદળાંનો પ્રવાસ",
                            content = """રાતા, પીળા, ગુલાબી વાદળાં ફરવા નીકળ્યા. સૂરજ ઊગ્યો અને વાદળાંઓએ આકાશમાં કલબલાટ મચાવ્યો અને વરસાદ વરસાવ્યો.""",
                            keyPoints = listOf("આકાશ અને વાદળોના રંગ", "વરસાદની પ્રક્રિયા", "કાવ્યાત્મક ભાષા")
                        )
                    )
                ),
                Chapter(
                    id = "std3_guj_ch3",
                    title = "પ્રકરણ ૩: હું પતંગિયું મારા પિલ્લુનું",
                    topics = listOf(
                        Topic(
                            id = "std3_guj_ch3_t1",
                            name = "૧. ઈંડા, ઈયળ, કોશેટો અને પતંગિયું",
                            content = """દ્વિજ અને ઈવાએ લીમડાના પાન પર ઈંડા જોયા. તેમાંથી ઈયળ (પિલ્લુ) બની, પછી કોશેટો અને અંતે સુંદર રૂપાળું પતંગિયું બની ઊડી ગયું!""",
                            keyPoints = listOf("પતંગિયાનું જીવનચક્ર", "પ્રકૃતિ પ્રેમ અને જિજ્ઞાસા", "વિજ્ઞાન આધારિત વાર્તા")
                        )
                    )
                ),
                Chapter(
                    id = "std3_guj_ch4",
                    title = "પ્રકરણ ૪: સસલાની પાછળ કૂતરો",
                    topics = listOf(
                        Topic(
                            id = "std3_guj_ch4_t1",
                            name = "૧. એક્સપ્રેસ ડોગ અને ફાસ્ટુ સસલું",
                            content = """હન્ટ્રિક શિકારી બપોરે આરામ કરતો હતો. એક્સપ્રેસ ડોગ ફાસ્ટુ સસલા પાછળ દોડ્યો. સસલું જીવ બચાવવા દોડતું હતું એટલે બચી ગયું.""",
                            keyPoints = listOf("જીવન બચાવવાની પ્રબળ ઇચ્છા", "ચિત્રવાર્તા લેખન", "વિરોધી શબ્દો")
                        )
                    )
                ),
                Chapter(
                    id = "std3_guj_ch5",
                    title = "પ્રકરણ ૫: કોરો કાગળ (કાચબો અને હંસ)",
                    topics = listOf(
                        Topic(
                            id = "std3_guj_ch5_t1",
                            name = "૧. ટપ્પુ કાચબો અને પેરાશૂટ",
                            content = """ટપ્પુ કાચબો હંસો સાથે માનસરોવર જવા નીકળ્યો. તેણે આંખો પર ચશ્મા પહેર્યા અને મોંમાંથી લાકડી છૂટતા પેરાશૂટ ખોલીને સહીસલામત ઉતર્યો!""",
                            keyPoints = listOf("આધુનિક વિચાર અને વિનોદ", "મિત્રતાનું મૂલ્ય", "કવિતા ગાન")
                        )
                    )
                ),
                Chapter(
                    id = "std3_guj_ch6",
                    title = "પ્રકરણ ૬: બતક અને અથવા પણ હંસ",
                    topics = listOf(
                        Topic(
                            id = "std3_guj_ch6_t1",
                            name = "૧. કદરૂપું બતકડું (રાજહંસ)",
                            content = """એક બતકીના ઈંડામાંથી અલગ બચ્ચું નીકળ્યું. બધા તેને કદરૂપું કહેતા. છેલ્લે ખબર પડી કે તે એક સુંદર રાજહંસ હતો!""",
                            keyPoints = listOf("બાહ્ય દેખાવથી મૂલ્યાંકન ન કરવું", "આત્મસન્માન", "વ્યાકરણ: અને, પણ, અથવા")
                        )
                    )
                ),
                Chapter(
                    id = "std3_guj_ch7",
                    title = "પ્રકરણ ૭: એક છલાંગે પુલ કૂદો",
                    topics = listOf(
                        Topic(
                            id = "std3_guj_ch7_t1",
                            name = "૧. હનુમાનજી લંકામાં",
                            content = """હનુમાનજી લંકામાં રાવણની સભામાં ગયા. પોતાની પૂંછડીનું આસન બનાવ્યું અને લંકા દહન કર્યું.""",
                            keyPoints = listOf("સાહસ અને ભક્તિ", "સંવાદો અને નાટ્યીકરણ", "પૌરાણિક કથા")
                        )
                    )
                ),
                Chapter(
                    id = "std3_guj_ch8",
                    title = "પ્રકરણ ૮: કીડી હતી કે હાથી હશે!",
                    topics = listOf(
                        Topic(
                            id = "std3_guj_ch8_t1",
                            name = "૧. ચંદુ હાથી અને ટીકુ કીડીની રમત",
                            content = """હાથી અને કીડી થપ્પો રમતા હતા. હાથી ઝાડ પાછળ છુપાયો તો સૂંઢ દેખાઈ ગઈ. કીડી પાંદડા નીચે છુપાઈ ગઈ અને જીતી ગઈ!""",
                            keyPoints = listOf("બુદ્ધિ અને યુક્તિની સરખામણી", "હળવી રમૂજ", "જોડાક્ષર શબ્દો")
                        )
                    )
                ),
                Chapter(
                    id = "std3_guj_ch9",
                    title = "પ્રકરણ ૯: રંગબેરંગી મસાલીયું",
                    topics = listOf(
                        Topic(
                            id = "std3_guj_ch9_t1",
                            name = "૧. સ્વાદ અને રસોડાના મસાલા",
                            content = """તીખો મરચું, ગળ્યો ગોળ, ખારો મીઠું, ખાટો લીંબુ અને કડવો કારેલું. રસોઈમાં મસાલાની સુગંધ અને સ્વાદ.""",
                            keyPoints = listOf("છ સ્વાદોની ઓળખ", "રસોઈ અને આરોગ્ય", "શબ્દ કોયડા")
                        )
                    )
                ),
                Chapter(
                    id = "std3_guj_ch10",
                    title = "પ્રકરણ ૧૦: ચાલો હસીએ!",
                    topics = listOf(
                        Topic(
                            id = "std3_guj_ch10_t1",
                            name = "૧. જોક્સ, ઉખાણા અને ઉલ્લાસ",
                            content = """ઉખાણા ઉકેલવા, રમુજી ટુચકા કહેવા અને મિત્રો સાથે ખડખડાટ હસવું. હાસ્ય એ ઉત્તમ ઔષધ છે.""",
                            keyPoints = listOf("ઉખાણા અને બુદ્ધિ ચાતુર્ય", "નિર્દોષ હાસ્ય", "ભાષાભિવ્યક્તિ")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std3_guj_quiz",
                    title = "ધોરણ ૩: કલશોર કસોટી",
                    questions = listOf(
                        Question(
                            text = "પિલ્લુ મોટો થઈને શું બન્યો?",
                            options = listOf("સુંદર પતંગિયું", "ભમરો", "ચકલી", "માખી"),
                            correctAnswerIndex = 0,
                            explanation = "કોશેટો તૂટીને તેમાંથી રૂપાળું પતંગિયું બહાર આવ્યું."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std3_evs",
            name = "આસપાસ - પર્યાવરણ (EVS)",
            iconName = "eco",
            colorHex = "#4CAF50",
            standard = "ધોરણ ૩",
            chapters = listOf(
                Chapter(
                    id = "std3_evs_ch1",
                    title = "પ્રકરણ ૧: પૂનમે શું જોયું?",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch1_t1",
                            name = "૧. પ્રાણીઓ, પક્ષીઓ અને તેમના રહેઠાણ",
                            content = """ઝાડ પર કાગડો, કબૂતર, ખિસકોલી. તળાવમાં બગલો, દેડકો, કાચબો, ભેંસ. જમીન પર ગાય, કૂતરો.""",
                            keyPoints = listOf("પ્રાણીઓનું વર્ગીકરણ (જળચર, ભૂચર, ખેચર)", "હલનચલનની રીતો", "અવાજોની ઓળખ")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch2",
                    title = "પ્રકરણ ૨: વનપરી (વનસ્પતિ જગત)",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch2_t1",
                            name = "૧. વૃક્ષો, છોડ, વેલા અને પાંદડાં",
                            content = """- વૃક્ષ: વડ, લીમડો, પીપળો.
- છોડ: તુલસી, ગુલાબ, ગલગોટો.
- વેલા: દૂધી, કારેલા, દ્રાક્ષ.
- પાંદડાની છાપ પાડી કલાત્મક ચિત્રો બનાવવા.""",
                            keyPoints = listOf("વનસ્પતિના વિવિધ અંગો", "પાંદડાંના આકાર અને સુગંધ", "પર્યાવરણનું રક્ષણ")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch3",
                    title = "પ્રકરણ ૩: પાણી જ પાણી",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch3_t1",
                            name = "૧. પાણીના સ્ત્રોતો અને ઉપયોગ",
                            content = """પાણી ક્યાંથી મળે છે? વરસાદ, નદી, તળાવ, કૂવો, ઝરણું, બોરવેલ.
પીવા, રસોઈ, નાહવા, ખેતી અને ઉદ્યોગ માટે પાણી જીવન છે.""",
                            keyPoints = listOf("જળ એ જ જીવન", "પાણીની બચત અને સ્વચ્છતા", "પાણીના ત્રણ સ્વરૂપો (બરફ, પાણી, વરાળ)")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch4",
                    title = "પ્રકરણ ૪: છોટુંનું ઘર (રહેઠાણ)",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch4_t1",
                            name = "૧. વિવિધ પ્રકારના ઘરો અને સ્વચ્છતા",
                            content = """છોટું અમદાવાદ આવ્યો અને પાઇપને ઘર બનાવ્યું.
ઘરના ભાગો: રસોડું, બેઠકરૂમ, સુવાનો ખંડ. ઘરમાં આપણી સાથે રહેતા જીવો: ગરોળી, ઉંદર, કીડી.""",
                            keyPoints = listOf("ઘરની જરૂરિયાત", "ઘરની સજાવટ અને રંગોળી", "સ્વચ્છ ઘર તંદુરસ્ત જીવન")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch5",
                    title = "પ્રકરણ ૫: ઘર એક શાળા (કુટુંબ)",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch5_t1",
                            name = "૧. પરિવારના સંબંધો અને મૂલ્યો",
                            content = """આપણું પહેલું શિક્ષણ પરિવારમાંથી મળે છે.
દાદા-દાદી, મમ્મી-પપ્પા, કાકા-કાકી, ભાઈ-બહેન. વડીલોને માન આપવું.""",
                            keyPoints = listOf("સંયુક્ત અને વિભક્ત કુટુંબ", "ઘરકામમાં સહકાર", "સંસ્કાર અને સદ્ગુણો")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch6",
                    title = "પ્રકરણ ૬: ખાધા વિના ન ચાલે (ખોરાક)",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch6_t1",
                            name = "૧. વિવિધ પ્રદેશોનો ખોરાક અને પોષણ",
                            content = """ગુજરાતમાં દાળ-ભાત-શાક-રોટલી, દક્ષિણ ભારતમાં ઈડલી-ઢોસા, પંજાબમાં રોટલો અને લસ્સી.
બાળકો, યુવાનો અને વૃદ્ધોનો આહાર.""",
                            keyPoints = listOf("સંતુલિત આહાર", "વય પ્રમાણે ખોરાક", "અનાજનો બગાડ અટકાવવો")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch7",
                    title = "પ્રકરણ ૭: અનોખો સંવાદ (ઇશારાઓની ભાષા)",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch7_t1",
                            name = "૧. મુક-બધિર સંવાદ અને ચહેરાના હાવભાવ",
                            content = """જે લોકો બોલી કે સાંભળી શકતા નથી તેઓ સાંકેતિક ભાષા (Sign Language) નો ઉપયોગ કરે છે.
નૃત્યમાં હસ્ત મુદ્રાઓ.""",
                            keyPoints = listOf("સંવેદનશીલતા અને સમાનતા", "ચહેરાના ભાવ ઓળખવા", "વિશેષ જરૂરિયાતવાળા બાળકો")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch8",
                    title = "પ્રકરણ ૮: પંખી ઉડે ફરરર...",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch8_t1",
                            name = "૧. પક્ષીઓની ચાંચ, પીંછા અને ખોરાક",
                            content = """મોર (સુંદર કલગી), પોપટ (લાલ વાંકી ચાંચ), ગીધ (મરેલા પ્રાણીઓ ખાય), લક્કડખોદ (ઝાડના થડમાં કાણું પાડે).""",
                            keyPoints = listOf("પક્ષીઓની ચાંચના પ્રકાર", "પીંછાનું મહત્વ", "પક્ષીઓનો કલરવ")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch9",
                    title = "પ્રકરણ ૯: આવરે વરસાદ (અપ્પુ હાથી)",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch9_t1",
                            name = "૧. વૃક્ષોને પાણી અને જળચક્ર",
                            content = """અપ્પુ હાથીએ કેળાના ઝાડને સૂંઢ વડે પાણી પાયું. વાદળોમાંથી વરસાદ પડે ત્યારે ધરતી લીલીછમ બને છે.""",
                            keyPoints = listOf("વનસ્પતિ માટે પાણી", "વરસાદ અને મેઘધનુષ્ય", "કુદરતી સૌંદર્ય")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch10",
                    title = "પ્રકરણ ૧૦: રસોડાની વાત",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch10_t1",
                            name = "૧. વાસણો, ચૂલો અને રાંધવાની રીતો",
                            content = """રાંધવાની રીતો: શેકીને (રોટલી), તળીને (પૂરી), બાફીને (ભાત), સાંતળીને (શાક).
વાસણો: માટી, તાંબુ, પીતળ, સ્ટીલ, એલ્યુમિનિયમ.""",
                            keyPoints = listOf("રસોઈના પ્રકારો", "વાસણોની વિવિધતા", "ઈંધણ અને ગેસ સુરક્ષા")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch11",
                    title = "પ્રકરણ ૧૧: આપણા વાહનો",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch11_t1",
                            name = "૧. જમીન, પાણી અને હવાઈ વાહનવ્યવહાર",
                            content = """- જમીન પર: સાયકલ, બસ, ટ્રેન, બળદગાડું.
- પાણીમાં: હોડી, સ્ટીમર, જહાજ.
- આકાશમાં: વિમાન, હેલિકોપ્ટર.
- ખાસ વાહનો: એમ્બ્યુલન્સ, ફાયર બ્રિગેડ.""",
                            keyPoints = listOf("પરિવહનના સાધનો", "ઈંધણ (પેટ્રોલ, ડીઝલ, સીએનજી)", "ટ્રાફિક નિયમો")
                        )
                    )
                ),
                Chapter(
                    id = "std3_evs_ch12",
                    title = "પ્રકરણ ૧૨: આપણા કામ (વ્યવસાયો)",
                    topics = listOf(
                        Topic(
                            id = "std3_evs_ch12_t1",
                            name = "૧. જાહેર સ્થળો અને સેવાઓ",
                            content = """પોસ્ટ ઓફિસ, હોસ્પિટલ, બેંક, પોલીસ સ્ટેશન, શાળા.
સમાજના તમામ કામનું ગૌરવ.""",
                            keyPoints = listOf("જાહેર સંસ્થાઓની ઉપયોગિતા", "શ્રમનું ગૌરવ", "પરસ્પર અવલંબન")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std3_evs_quiz",
                    title = "ધોરણ ૩: પર્યાવરણ કસોટી",
                    questions = listOf(
                        Question(
                            text = "પાણીનો મુખ્ય સ્ત્રોત કયો છે?",
                            options = listOf("વરસાદ", "નળ", "બોટલ", "કૂવો"),
                            correctAnswerIndex = 0,
                            explanation = "પૃથ્વી પર પાણીનો મુખ્ય સ્ત્રોત વરસાદ છે."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std3_english",
            name = "અંગ્રેજી (English)",
            iconName = "translate",
            colorHex = "#3F51B5",
            standard = "ધોરણ ૩",
            chapters = listOf(
                Chapter(
                    id = "std3_eng_ch1",
                    title = "Unit 1: Numbers & Spelling (1 to 100)",
                    topics = listOf(
                        Topic(
                            id = "std3_eng_ch1_t1",
                            name = "1. Cardinal and Ordinal Numbers",
                            content = """Numbers 1 to 100 in words. First, Second, Third, Fourth, Fifth...""",
                            keyPoints = listOf("Spelling 1 to 100", "Ordinal numbers", "Simple maths words")
                        )
                    )
                ),
                Chapter(
                    id = "std3_eng_ch2",
                    title = "Unit 2: Fruits and Vegetables World",
                    topics = listOf(
                        Topic(
                            id = "std3_eng_ch2_t1",
                            name = "1. Food Vocabulary and Descriptions",
                            content = """Mango is sweet, Lemon is sour. Spinach is green, Carrot is orange.""",
                            keyPoints = listOf("Adjectives of taste and color", "Healthy diet phrases", "Plurals")
                        )
                    )
                ),
                Chapter(
                    id = "std3_eng_ch3",
                    title = "Unit 3: Birds, Animals & Nature",
                    topics = listOf(
                        Topic(
                            id = "std3_eng_ch3_t1",
                            name = "1. Habitats and Characteristics",
                            content = """Peacock has colorful feathers. Lion is the king of the jungle. Birds fly with wings.""",
                            keyPoints = listOf("Nature vocabulary", "Simple present tense", "Sentences")
                        )
                    )
                ),
                Chapter(
                    id = "std3_eng_ch4",
                    title = "Unit 4: Prepositions (In, On, Under, Near)",
                    topics = listOf(
                        Topic(
                            id = "std3_eng_ch4_t1",
                            name = "1. Position Words",
                            content = """The book is ON the table. The ball is UNDER the chair. The bird is IN the cage. The car is NEAR the tree.""",
                            keyPoints = listOf("Prepositions of place", "Picture comprehension", "Where is it?")
                        )
                    )
                ),
                Chapter(
                    id = "std3_eng_ch5",
                    title = "Unit 5: Daily Routine & Action Words",
                    topics = listOf(
                        Topic(
                            id = "std3_eng_ch5_t1",
                            name = "1. Verbs and Time Phrases",
                            content = """I wake up early in the morning. I brush my teeth. I go to school. I play in the evening.""",
                            keyPoints = listOf("Daily routine verbs", "Simple present tense", "Time words")
                        )
                    )
                ),
                Chapter(
                    id = "std3_eng_ch6",
                    title = "Unit 6: Stories and Comprehension",
                    topics = listOf(
                        Topic(
                            id = "std3_eng_ch6_t1",
                            name = "1. Short Stories and Questions",
                            content = """The Lion and the Mouse: A kind mouse helped a mighty lion by biting the net. True friendship matters!""",
                            keyPoints = listOf("Story reading", "Question and answer", "Moral values")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std3_eng_quiz",
                    title = "Std 3: English Quiz",
                    questions = listOf(
                        Question(
                            text = "Where is the cat? (The cat is ______ the table)",
                            options = listOf("under", "into", "flying", "behind of"),
                            correctAnswerIndex = 0,
                            explanation = "Preposition 'under' means beneath the table."
                        )
                    )
                )
            )
        )
    )
}
