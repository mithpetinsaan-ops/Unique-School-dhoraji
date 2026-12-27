package com.example.data.model

object Std4To6Data {

    // ==========================================
    // ધોરણ ૪ (STANDARD 4)
    // ==========================================
    val std4Subjects = listOf(
        Subject(
            id = "std4_math",
            name = "ગણિત ગમ્મત (Mathematics)",
            iconName = "functions",
            colorHex = "#FF5722",
            standard = "ધોરણ ૪",
            chapters = listOf(
                Chapter(
                    id = "std4_math_ch1",
                    title = "પ્રકરણ ૧: ઈંટોની ઇમારત",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch1_t1",
                            name = "૧. ઈંટની રચના, સપાટી અને પેટર્ન",
                            content = """- ઈંટને ૬ સપાટી (મુખ), ૧૨ ધાર અને ૮ ખૂણા (શિરોબિંદુ) હોય છે.
- ઈંટની લંબચોરસ સપાટી વડે જાળી અને ઝરૂખાની સુંદર ડિઝાઇનો બનાવવી.
- ૧ લાખની સંખ્યાની ઓળખ: ૧૦૦ હજાર = ૧,૦૦,૦૦૦.""",
                            keyPoints = listOf("ઈંટની ૩D રચના (૬ ફલક, ૧૨ ધાર, ૮ શિરોબિંદુ)", "જાળી અને કમાનની પેટર્ન", "૧ લાખ સુધીની સંખ્યાની સમજ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch2",
                    title = "પ્રકરણ ૨: લાંબુ અને ટૂંકું",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch2_t1",
                            name = "૧. સેમી, મીટર અને કિલોમીટર",
                            content = """- ૧ મીટર = ૧૦૦ સેન્ટીમીટર.
- ૧ કિલોમીટર (km) = ૧૦૦૦ મીટર (m).
- દોડ સ્પર્ધા: ૧૫૦૦ મીટર અને ૩૦૦૦ મીટરની દોડ.
- કુતુબમિનારની ઊંચાઈ અને ઊંચા-લાંબા કૂદકા.""",
                            keyPoints = listOf("૧ કિમી = ૧૦૦૦ મીટર, ૧ મીટર = ૧૦૦ સેમી", "દોડ અને અંતરની ગણતરી", "લંબાઈના રૂપાંતરણો")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch3",
                    title = "પ્રકરણ ૩: ભોપાલનો પ્રવાસ",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch3_t1",
                            name = "૧. વ્યવહારુ ગણિત અને બસનો પ્રવાસ",
                            content = """- ૫૦ સીટ વાળી બસમાં ૨૧૦ બાળકોને બેસાડવા કેટલી બસ જોઈએ? (૨૧૦ ÷ ૫૦ = ૪ બસ અને ૧૦ બાળકો વધે).
- ડીઝલ પુરાવવાનો ખર્ચ, નર્મદા પુલની લંબાઈ, ભીમબેટકાની ગુફાઓ.""",
                            keyPoints = listOf("વ્યવહારુ સરવાળા-બાદબાકી-ગુણાકાર-ભાગાકાર", "સમય અને ઝડપનો અંદાજ", "ટિકિટ અને નાણાકીય હિસાબ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch4",
                    title = "પ્રકરણ ૪: ટીક-ટીક-ટીક (સમય)",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch4_t1",
                            name = "૧. ૨૪ કલાકની ઘડિયાળ અને કેલેન્ડર",
                            content = """- ૧૨ કલાક અને ૨૪ કલાકની ઘડિયાળ (રેલવે સમય: બપોરે ૧:૦૦ = ૧૩:૦૦ કલાક, સાંજે ૮:૩૦ = ૨૦:૩૦ કલાક).
- ઉત્પાદન તારીખ (Mfg Date) અને સમાપ્તિ તારીખ (Expiry Date).""",
                            keyPoints = listOf("૨૪ કલાકની ઘડિયાળનું રૂપાંતર", "તારીખોની ગણતરી (દિવસો-મહિના)", "દવા-ખાદ્ય પદાર્થોની એક્સપાયરી ડેટ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch5",
                    title = "પ્રકરણ ૫: દુનિયા જોવાનો રસ્તો",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch5_t1",
                            name = "૧. ઉપરથી અને સામેથી નકશો જોવો",
                            content = """ગપ્પુનો હવાઈ પ્રવાસ: ફુગ્ગામાં બેસીને ઉપરથી જોતાં પંખો, ટેબલ, ખુરશી કેવા દેખાય? પાસાની સામસામેની બાજુઓનો સરવાળો = ૭ થાય.""",
                            keyPoints = listOf("ટોપ વ્યૂ અને ફ્રન્ટ વ્યૂ", "પાસાના નિયમો (સરવાળો = ૭)", "નકશાનું અર્થઘટન")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch6",
                    title = "પ્રકરણ ૬: ભંગાર વેચનાર (કિરણ)",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch6_t1",
                            name = "૧. ગુણાકાર અને નફો-નુકસાન",
                            content = """કિરણની ભંગારની દુકાન: વર્તમાનપત્ર, લોખંડ, પ્લાસ્ટિક, પિત્તળનો ભાવ.
ગુણાકારની બોક્સ પદ્ધતિ અને સ્તંભ પદ્ધતિ. વ્યાજ અને લોન.""",
                            keyPoints = listOf("ગુણાકારના વ્યવહારુ દાખલા", "ભાવપત્રક (Rate Chart) અને બિલિંગ", "ધિરાણ (Loan) અને વ્યાજ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch7",
                    title = "પ્રકરણ ૭: જગ અને મગ (લીટર-મિલી)",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch7_t1",
                            name = "૧. પ્રવાહીનું કદ અને ક્ષમતા",
                            content = """૧ લીટર (L) = ૧૦૦૦ મિલીલીટર (mL).
ખીરનું વિતરણ, આંખના ટીપાં (૧ મિલી), પાણીની ટાંકી (૧૦૦૦ લીટર).""",
                            keyPoints = listOf("૧ લીટર = ૧૦૦૦ મિલીલીટર", "માપિયાં (૧૦૦ml, ૨૦૦ml, ૫૦૦ml, ૧L)", "દૈનિક પ્રવાહી વપરાશ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch8",
                    title = "પ્રકરણ ૮: ગાડાં અને પૈડાં (વર્તુળ)",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch8_t1",
                            name = "૧. વર્તુળ, કેન્દ્ર, ત્રિજ્યા અને વ્યાસ",
                            content = """- પરિકર વડે વર્તુળ દોરવું.
- ત્રિજ્યા (Radius): કેન્દ્રથી વર્તુળ સુધીનું અંતર.
- વ્યાસ (Diameter) = ૨ × ત્રિજ્યા (વ્યાસ ત્રિજ્યા કરતાં બમણો હોય છે).""",
                            keyPoints = listOf("વર્તુળનું કેન્દ્ર, ત્રિજ્યા અને વ્યાસ", "વ્યાસ = ૨ × ત્રિજ્યા", "પરિકરનો સાચો ઉપયોગ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch9",
                    title = "પ્રકરણ ૯: અડધું અને પા (અપૂર્ણાંક)",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch9_t1",
                            name = "૧. ૧/૨ (અડધું), ૧/૪ (પા), ૩/૪ (પોણો)",
                            content = """- અડધું = ૧/૨
- પા (ચોથો ભાગ) = ૧/૪
- પોણો ભાગ = ૩/૪
- ૧ મીટરનો અડધો ભાગ = ૫૦ સેમી, ૧ કિગ્રા નો પા ભાગ = ૨૫૦ ગ્રામ.""",
                            keyPoints = listOf("અપૂર્ણાંકની સંકલ્પના (અંશ અને છેદ)", "૧/૨, ૧/૪, ૩/૪ નું વ્યવહારુ માપન", "ભાગ અને પૂરાનું પ્રમાણ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch10",
                    title = "પ્રકરણ ૧૦: પેટર્નની રમત",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch10_t1",
                            name = "૧. બ્લોક પ્રિન્ટિંગ અને જાદુઈ ચોરસ",
                            content = """બ્લોકને ઘડિયાળના કાંટાની દિશામાં ૧/૪, ૧/૨ ફેરવવું.
જાદુઈ ત્રિકોણ અને જાદુઈ ચોરસ (આડી-ઊભી હરોળનો સરવાળો સમાન).""",
                            keyPoints = listOf("પરિભ્રમણ પેટર્ન (૧/૪ અને ૧/૨ આંટો)", "જાદુઈ ચોરસ અને પેટર્ન", "કોડિંગ અને ડીકોડિંગ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch11",
                    title = "પ્રકરણ ૧૧: ઘડિયા અને ભાગાકાર",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch11_t1",
                            name = "૧. ઘડિયા નિર્માણ અને ૨ અંકનો ભાગાકાર",
                            content = """૨ અને ૫ ના ઘડિયા પરથી ૭ નો ઘડિયો બનાવવો.
કૂદકા મારીને ભાગાકાર કરવો (દા.ત. ૮૪ ÷ ૪ = ૨૧, શેષ = ૦).""",
                            keyPoints = listOf("ભાગ્ય = ભાજક × ભાગફળ + શેષ", "બે અંકનો એક અંક વડે ભાગાકાર", "વ્યવહારુ વેપાર દાખલા")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch12",
                    title = "પ્રકરણ ૧૨: કેટલું ભારે? કેટલું હલકું?",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch12_t1",
                            name = "૧. ૧ કિલોગ્રામ = ૧૦૦૦ ગ્રામ",
                            content = """હાથીનું વજન કેવી રીતે માપવું? હોડીમાં પાણીની સપાટી પરથી.
ત્રાજવા પર વજનિયાં સરખાં કરવા.""",
                            keyPoints = listOf("કિલોગ્રામ અને ગ્રામનું રૂપાંતરણ", "ત્રાજવાના વ્યવહારુ કોયડા", "પોસ્ટ ઓફિસના પાર્સલ દર")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch13",
                    title = "પ્રકરણ ૧૩: ખેતર અને તેની ફરતે વાડ (પરિમિતિ)",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch13_t1",
                            name = "૧. પરિમિતિ (સીમાનું માપ)",
                            content = """પરિમિતિ = બધી બાજુઓના માપનો સરવાળો.
લંબચોરસ ખેતરની પરિમિતિ = ૨ × (લંબાઈ + પહોળાઈ). તારની વાડનો ખર્ચ.""",
                            keyPoints = listOf("પરિમિતિની સંકલ્પના", "ખેતરની ફરતે વાડની લંબાઈ", "ચોરસ અને લંબચોરસ પરિમિતિ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_math_ch14",
                    title = "પ્રકરણ ૧૪: સ્માર્ટ ચાર્ટ",
                    topics = listOf(
                        Topic(
                            id = "std4_math_ch14_t1",
                            name = "૧. ચપાતી ચાર્ટ (પાઈ ચાર્ટ) અને સ્તંભાલેખ",
                            content = """ગોળ ચાર્ટ (ચપાતી ચાર્ટ): ૧/૨ ભાગ બાળકોને વરસાદ ગમે છે, ૧/૪ ને ગમતો નથી.
પરિવારના વૃક્ષમાં સભ્યોની ગણતરી.""",
                            keyPoints = listOf("પાઈ ચાર્ટ (વર્તુળ આલેખ) નું અર્થઘટન", "સ્તંભ આલેખ બનાવવો", "ડેટા વિશ્લેષણ")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std4_math_quiz",
                    title = "ધોરણ ૪: ગણિત કસોટી",
                    questions = listOf(
                        Question(
                            text = "ઈંટને કુલ કેટલી બાજુઓ (સપાટી) હોય છે?",
                            options = listOf("૬", "૪", "૮", "૧૨"),
                            correctAnswerIndex = 0,
                            explanation = "ઈંટ લંબઘન આકાર ધરાવે છે જેને ૬ સપાટી હોય છે."
                        ),
                        Question(
                            text = "જો વર્તુળની ત્રિજ્યા ૫ સેમી હોય, તો તેનો વ્યાસ કેટલો થાય?",
                            options = listOf("૧૦ સેમી", "૫ સેમી", "૧૫ સેમી", "૨.૫ સેમી"),
                            correctAnswerIndex = 0,
                            explanation = "વ્યાસ = ૨ × ત્રિજ્યા = ૨ × ૫ = ૧૦ સેમી."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std4_gujarati",
            name = "કુહૂ (ગુજરાતી)",
            iconName = "book",
            colorHex = "#E91E63",
            standard = "ધોરણ ૪",
            chapters = listOf(
                Chapter(
                    id = "std4_guj_ch1",
                    title = "પ્રકરણ ૧: ખિસ્સામાં પહેલવાન હા!",
                    topics = listOf(
                        Topic(
                            id = "std4_guj_ch1_t1",
                            name = "૧. ખિસ્સું અને નીરજભાઈનો શર્ટ",
                            content = """નાનકડું ખિસ્સું ગંદુ હતું. સુરજદાદાએ સુકવ્યું, ધોબીભાઈએ ઇસ્ત્રી કરી અને દરજીભાઈએ નીરજભાઈના નવા શર્ટ પર ચોંટાડ્યું!""",
                            keyPoints = listOf("ખિસ્સાની સફાઈ અને નવી ઓળખ", "સહાયકોની ભૂમિકા", "જોડાક્ષર લેખન")
                        )
                    )
                ),
                Chapter(
                    id = "std4_guj_ch2",
                    title = "પ્રકરણ ૨: તેને તે ઉગશે?",
                    topics = listOf(
                        Topic(
                            id = "std4_guj_ch2_t1",
                            name = "૧. કૂકડીને માથે કલગી ઉગી!",
                            content = """કૂકડીને ઊંચે ઊડવાની અને વંડી પર બેસવાની તીવ્ર ઇચ્છા હતી. સતત પ્રયત્નથી તે વંડી પર ચડી અને માથે કલગી ઊગી.""",
                            keyPoints = listOf("દૃઢ સંકલ્પ અને પરિશ્રમ", "પક્ષીઓનું જીવન", "નામપદ અને ક્રિયાપદ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_guj_ch3",
                    title = "પ્રકરણ ૩: શંખલાની બહેન છીપલી",
                    topics = listOf(
                        Topic(
                            id = "std4_guj_ch3_t1",
                            name = "૧. દિવ્યેશની રાખડીઓ અને કલા",
                            content = """ગરીબ દિવ્યેશ નકામી વસ્તુઓમાંથી સુંદર રાખડીઓ બનાવતો. રક્ષાબંધને શાળાના તમામ બાળકોએ તેની રાખડીઓ પ્રેમથી ખરીદી.""",
                            keyPoints = listOf("હસ્તકલા અને આત્મનિર્ભરતા", "ભાઈ-બહેનનો અનોખો પ્રેમ", "સહાનુભૂતિ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_guj_ch4",
                    title = "પ્રકરણ ૪: સિંહ ઘૂઘવે, બકરો ભાગે!",
                    topics = listOf(
                        Topic(
                            id = "std4_guj_ch4_t1",
                            name = "૧. સિંહણે ઉછેરેલો બકરો (મોટિયો)",
                            content = """સિંહણે બકરીના બચ્ચાને પોતાના બચ્ચા સાથે ઉછેર્યો. હાથી સામે આવ્યો ત્યારે બકરો ડરી ગયો અને સિંહણે તેને જંગલ છોડી જવા કહ્યું.""",
                            keyPoints = listOf("સંસ્કાર અને મૂળ સ્વભાવ", "વાર્તાબોધ", "સમાનાર્થી અને વિરોધી શબ્દો")
                        )
                    )
                ),
                Chapter(
                    id = "std4_guj_ch5",
                    title = "પ્રકરણ ૫: પવન ખીજાય તો બળવાન કોણ?",
                    topics = listOf(
                        Topic(
                            id = "std4_guj_ch5_t1",
                            name = "૧. સુરજ અને પવનની શરત",
                            content = """મુસાફરનો કોટ કઢાવવા પવન અને સુરજ વચ્ચે સ્પર્ધા થઈ. પવન જોરથી ફૂંકાયો તો મુસાફરે કોટ પકડી રાખ્યો, સુરજે ગરમી વધારી તો મુસાફરે કોટ ઉતાર્યો.""",
                            keyPoints = listOf("નમ્રતા અને બુદ્ધિની તાકાત", "અહંકારનું પરિણામ", "વિરામચિહ્નો")
                        )
                    )
                ),
                Chapter(
                    id = "std4_guj_ch6",
                    title = "પ્રકરણ ૬: ભાઈબંધ મારો બોલ્યો!",
                    topics = listOf(
                        Topic(
                            id = "std4_guj_ch6_t1",
                            name = "૧. વૃક્ષ અને બાળકની મિત્રતા",
                            content = """વૃક્ષો આપણા સાચા મિત્રો છે. છાંયડો આપે, મીઠા ફળો આપે અને પ્રાણવાયુ (ઓક્સિજન) આપે છે.""",
                            keyPoints = listOf("વૃક્ષારોપણ અને પર્યાવરણ પ્રેમ", "સંવાદ રચના", "વિશેષણની સમજ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_guj_ch7",
                    title = "પ્રકરણ ૭: ખોટો જાદુ, આવો જાદુ!",
                    topics = listOf(
                        Topic(
                            id = "std4_guj_ch7_t1",
                            name = "૧. જાદુના પ્રયોગો પાછળનું વિજ્ઞાન",
                            content = """લીંબુમાંથી લોહી કાઢવું કે કાગળ પર ગુપ્ત લખાણ લખવું તે વિજ્ઞાનના સાદા પ્રયોગો છે, ચમત્કાર નથી.""",
                            keyPoints = listOf("અંધશ્રદ્ધા નિવારણ અને વૈજ્ઞાનિક દ્રષ્ટિ", "પ્રયોગોની સમજ", "રૂઢિપ્રયોગો")
                        )
                    )
                ),
                Chapter(
                    id = "std4_guj_ch8",
                    title = "પ્રકરણ ૮: ટામેટાની સાહસયાત્રા",
                    topics = listOf(
                        Topic(
                            id = "std4_guj_ch8_t1",
                            name = "૧. ફ્રિજમાં ઠંડી અને સુરજનો તડકો",
                            content = """ફ્રિજમાં ટામેટાને ખૂબ ઠંડી લાગતી હતી: 'મને ફ્રિજમાં બહુ લાગે છે ઠંડી, દૂધીમાસી દૂધીમાસી ઝટ પહેરાવો બંડી!' દરવાજો ખુલતાં સુરજના કિરણોથી આનંદ થયો.""",
                            keyPoints = listOf("કાવ્યરસ અને કલ્પના", "સૂર્યપ્રકાશનું મહત્વ", "પ્રાસયુક્ત શબ્દો")
                        )
                    )
                ),
                Chapter(
                    id = "std4_guj_ch9",
                    title = "પ્રકરણ ૯: કમળ જળકમળ (નાગદમન)",
                    topics = listOf(
                        Topic(
                            id = "std4_guj_ch9_t1",
                            name = "૧. બાળ કૃષ્ણ અને કાળિયા નાગ",
                            content = """જળકમળ છાંડી જાને બાળા, સ્વામી અમારો જાગશે...
બાળકૃષ્ણે યમુના નદીમાં દડો લેવા જઈ કાળિયા નાગને નાથ્યો અને યમુના જળ શુદ્ધ કર્યું.""",
                            keyPoints = listOf("નરસિંહ મહેતાનું પ્રભાતિયું", "સાહસ અને નિર્ભયતા", "પૌરાણિક કથા")
                        )
                    )
                ),
                Chapter(
                    id = "std4_guj_ch10",
                    title = "પ્રકરણ ૧૦: ચાલો રમીએ!",
                    topics = listOf(
                        Topic(
                            id = "std4_guj_ch10_t1",
                            name = "૧. વિવિધ રમતો અને આનંદ",
                            content = """ખો-ખો, કબડ્ડી, ક્રિકેટ અને દોડ. રમત રમવાથી ખેલદિલી અને ટીમ ભાવના વધે છે.""",
                            keyPoints = listOf("રમતો અને તેના નિયમો", "શારીરિક અને માનસિક વિકાસ", "નિબંધ લેખન")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std4_guj_quiz",
                    title = "ધોરણ ૪: કુહૂ કસોટી",
                    questions = listOf(
                        Question(
                            text = "દિવ્યેશ નકામી વસ્તુઓમાંથી શું બનાવતો હતો?",
                            options = listOf("સુંદર રાખડીઓ", "કાગળના પ્લેન", "માટીના વાસણ", "પ્લાસ્ટિકના રમકડાં"),
                            correctAnswerIndex = 0,
                            explanation = "દિવ્યેશ રાખડીઓ બનાવીને શાળાના મિત્રોને આપતો હતો."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std4_evs",
            name = "આસપાસ - પર્યાવરણ (EVS)",
            iconName = "eco",
            colorHex = "#4CAF50",
            standard = "ધોરણ ૪",
            chapters = listOf(
                Chapter(
                    id = "std4_evs_ch1",
                    title = "પ્રકરણ ૧: રોજ નિશાળે જઈએ",
                    topics = listOf(
                        Topic(
                            id = "std4_evs_ch1_t1",
                            name = "૧. શાળાએ પહોંચવાના વિવિધ માધ્યમો",
                            content = """સિમેન્ટનો પુલ, બેટ દ્વારકામાં હોડી (ડીંગી), રણમાં ઊંટગાડી, ખેતરમાં બળદગાડું, જંગલમાં પગપાળા, પહાડોમાં ઉડનખટોલા (રોપવે).""",
                            keyPoints = listOf("ભૌગોલિક વિવિધતા અને શાળા ગમન", "શિક્ષણનો અધિકાર", "દિવ્યાંગ બાળકો માટે સુવિધાઓ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_evs_ch2",
                    title = "પ્રકરણ ૨: કાનથી કાન",
                    topics = listOf(
                        Topic(
                            id = "std4_evs_ch2_t1",
                            name = "૧. કાન દેખાતા અને ન દેખાતા પ્રાણીઓ",
                            content = """- જે પ્રાણીઓના કાન બહાર દેખાય છે અને શરીર પર વાળ હોય છે તેઓ બચ્ચાંને જન્મ આપે છે (દા.ત. ગાય, હાથી, કૂતરો).
- જેમના કાન બહાર દેખાતા નથી (કાણાં હોય છે) અને પીંછા/ભીંગડા હોય છે તેઓ ઈંડા મૂકે છે (દા.ત. ચકલી, ગરોળી, સાપ).""",
                            keyPoints = listOf("અંડપ્રસવી અને જરાયુજ પ્રાણીઓ", "ચામડીની ભાત અને વાળ", "કાનનું શ્રવણ કાર્ય")
                        )
                    )
                ),
                Chapter(
                    id = "std4_evs_ch3",
                    title = "પ્રકરણ ૩: નંદુ સાથે એક દિવસ (હાથીનું ટોળું)",
                    topics = listOf(
                        Topic(
                            id = "std4_evs_ch3_t1",
                            name = "૧. હાથીઓનું જીવન અને ટોળું",
                            content = """નંદુ હાથીનું નાનું બચ્ચું છે. હાથીના ટોળામાં માત્ર હાથણીઓ અને બચ્ચાં રહે છે. સૌથી ઘરડી હાથણી ટોળાની પ્રમુખ હોય છે. એક પુખ્ત હાથી એક દિવસમાં ૧૦૦ કિગ્રાથી વધુ પાંદડાં ખાઈ શકે છે.""",
                            keyPoints = listOf("હાથીની દિનચર્યા અને ખોરાક", "ટોળામાં રહેવાના ફાયદા", "પ્રાણી સંરક્ષણ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_evs_ch4",
                    title = "પ્રકરણ ૪: અમૃતાની વાર્તા (ખેજડી ગામ)",
                    topics = listOf(
                        Topic(
                            id = "std4_evs_ch4_t1",
                            name = "૧. બિશ્નોઈ સમાજ અને વૃક્ષ રક્ષણ",
                            content = """રાજસ્થાનના જોધપુર પાસે ખેજડી ગામ. અમૃતા અને ગામલોકોએ ખેજડી વૃક્ષો બચાવવા વૃક્ષોને બાથ ભરી બલિદાન આપ્યું. 'રૂખ રહે તો હી હમ રહેંગે!'""",
                            keyPoints = listOf("ખેજડી વૃક્ષની ઉપયોગિતા", "ચિપકો આંદોલનની પ્રેરણા", "પર્યાવરણ સંરક્ષણ")
                        )
                    )
                ),
                Chapter(
                    id = "std4_evs_ch5",
                    title = "પ્રકરણ ૫: અનિતાની મધમાખીઓ",
                    topics = listOf(
                        Topic(
                            id = "std4_evs_ch5_t1",
                            name = "૧. મધમાખી પાલન અને બાલિકા શિક્ષણ",
                            content = """બિહારના બોચાહા ગામની અનિતા કુશવાહા. કોલેજ ભણી મધમાખી પાલન કરી આત્મનિર્ભર બની. રાણી માખી ઈંડા મૂકે છે, કામદાર માખીઓ મધ એકઠું કરે છે.""",
                            keyPoints = listOf("મધમાખીઓનું સામાજિક જીવન", "મધપૂડાની રચના", "કન્યા કેળવણી અને ઉદ્યોગ સાહસિકતા")
                        )
                    )
                ),
                Chapter(
                    id = "std4_evs_ch6",
                    title = "પ્રકરણ ૬: રિયાની સફર (ગાંધીધામથી વાપી)",
                    topics = listOf(
                        Topic(
                            id = "std4_evs_ch6_t1",
                            name = "૧. કચ્છ એક્સપ્રેસ અને રેલવે સ્ટેશન",
                            content = """સૂરજબારી પુલ (કચ્છનું પ્રવેશદ્વાર), મીઠાના અગરો, સુરતનું સ્ટેશન, પ્લેટફોર્મની વ્યવસ્થાઓ અને ટિકિટ ચેકર (TTE) ની ફરજો.""",
                            keyPoints = listOf("રેલવે મુસાફરી અને નિયમો", "કચ્છનું રણ અને અગરિયા", "રેલવે ટિકિટનું વાચન")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std4_evs_quiz",
                    title = "ધોરણ ૪: પર્યાવરણ કસોટી",
                    questions = listOf(
                        Question(
                            text = "જે પ્રાણીઓના કાન બહાર દેખાય છે અને શરીર પર વાળ હોય છે તે શું આપે છે?",
                            options = listOf("બચ્ચાંને જન્મ આપે છે", "ઈંડા મૂકે છે", "દૂધ આપતા નથી", "માત્ર પાણીમાં રહે છે"),
                            correctAnswerIndex = 0,
                            explanation = "તે સસ્તન પ્રાણીઓ કહેવાય છે જે સીધા બચ્ચાંને જન્મ આપે છે."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std4_english",
            name = "અંગ્રેજી (English - Marigold)",
            iconName = "translate",
            colorHex = "#3F51B5",
            standard = "ધોરણ ૪",
            chapters = listOf(
                Chapter(
                    id = "std4_eng_u1",
                    title = "Unit 1: Get Up and Dance",
                    topics = listOf(
                        Topic(
                            id = "std4_eng_u1_t1",
                            name = "1. Action Songs & Body Movements",
                            content = """Hop a little, jump a little, one two three! Run a little, skip a little, tap one knee! Bend a little, stretch a little, nod your head!""",
                            keyPoints = listOf("Imperative action verbs", "Rhyming cadence", "Classroom movement")
                        )
                    )
                ),
                Chapter(
                    id = "std4_eng_u2",
                    title = "Unit 2: Things Around Us",
                    topics = listOf(
                        Topic(
                            id = "std4_eng_u2_t1",
                            name = "1. Shapes, Colors & Sizes",
                            content = """A big red balloon went up in the sky. He smiled at the kite and said good-bye! Identifying objects by size, color and shape.""",
                            keyPoints = listOf("Adjectives of size and color", "Prepositions", "Descriptive sentences")
                        )
                    )
                ),
                Chapter(
                    id = "std4_eng_u3",
                    title = "Unit 3: My Family",
                    topics = listOf(
                        Topic(
                            id = "std4_eng_u3_t1",
                            name = "1. Family Relationships & Occupations",
                            content = """Mr. Suresh Patel is a farmer. Mrs. Surya Patel is a home maker. Ritesh is an artist. Rita is a teacher.""",
                            keyPoints = listOf("Family vocabulary", "Professions and duties", "Pronouns (He, She, They)")
                        )
                    )
                ),
                Chapter(
                    id = "std4_eng_u4",
                    title = "Unit 4: Our Helpers",
                    topics = listOf(
                        Topic(
                            id = "std4_eng_u4_t1",
                            name = "1. Community Professions and Tools",
                            content = """Doctor treats sick people. Policeman catches thieves. Carpenter makes furniture with wood. Tailor stitches clothes.""",
                            keyPoints = listOf("Helpers and their work tools", "Simple present tense", "Sentences with 'Who is...?'")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std4_eng_quiz",
                    title = "Std 4: English Quiz",
                    questions = listOf(
                        Question(
                            text = "Who stitches our clothes?",
                            options = listOf("Tailor", "Cobbler", "Barber", "Potter"),
                            correctAnswerIndex = 0,
                            explanation = "A tailor cuts and stitches cloth to make garments."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std4_hindi",
            name = "હિન્દી (Hindi)",
            iconName = "translate",
            colorHex = "#9C27B0",
            standard = "ધોરણ ૪",
            chapters = listOf(
                Chapter(
                    id = "std4_hin_ch1",
                    title = "પ્રકરણ ૧: वर्णमाला और गिनती",
                    topics = listOf(
                        Topic(
                            id = "std4_hin_ch1_t1",
                            name = "૧. स्वर, व्यंजन और १ से २० गिनती",
                            content = """स्वर: अ, आ, इ, ई, उ, ऊ, ऋ, ए, ऐ, ओ, औ, अं, अः.
गिनती: एक, दो, तीन, चार, पांच, छह, सात, आठ, नौ, दस... बीस.""",
                            keyPoints = listOf("देवनागरी वर्णमाला", "१ से २० हिन्दी गिनती", "सरल शब्द लेखन")
                        )
                    )
                ),
                Chapter(
                    id = "std4_hin_ch2",
                    title = "પ્રકરણ ૨: धम्मक धम्मक आता हाथी",
                    topics = listOf(
                        Topic(
                            id = "std4_hin_ch2_t1",
                            name = "૧. हाथी की कविता",
                            content = """धम्मक धम्मक आता हाथी, धम्मक धम्मक जाता हाथी। अपनी सूंड उठाता हाथी, अपनी सूंड गिराता हाथी। जब पानी में जाता हाथी, भर-भर सूंड नहाता हाथी।""",
                            keyPoints = listOf("कविता गायन और लय", "हाथी की शारीरिक विशेषताएं", "तुकांत शब्द")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std4_hin_quiz",
                    title = "ધોરણ ૪: હિન્દી કસોટી",
                    questions = listOf(
                        Question(
                            text = "हाथी पानी में जाकर क्या करता है?",
                            options = listOf("भर-भर सूंड नहाता है", "दौड़ लगाता है", "सो जाता है", "पेड़ काटता है"),
                            correctAnswerIndex = 0,
                            explanation = "हाथी सूंड में पानी भरकर मजे से नहाता है।"
                        )
                    )
                )
            )
        )
    )

    // ==========================================
    // ધોરણ ૫ (STANDARD 5)
    // ==========================================
    val std5Subjects = listOf(
        Subject(
            id = "std5_math",
            name = "ગણિત ગમ્મત (Mathematics)",
            iconName = "functions",
            colorHex = "#FF5722",
            standard = "ધોરણ ૫",
            chapters = listOf(
                Chapter(
                    id = "std5_math_ch1",
                    title = "પ્રકરણ ૧: રાષ્ટ્રીય ફળ કેરી",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch1_t1",
                            name = "૧. મોટી સંખ્યાઓ અને કેરીનો વ્યવસાય",
                            content = """- કેરીના બોક્સનો હિસાબ, ૧ લાખ (૧,૦૦,૦૦૦) અને ૧ કરોડ (૧,૦૦,૦૦,૦૦૦).
- બોટની ઝડપ, વજન અને વેચાણ કિંમત.
- મહિલા આમ્ર બેંકનો વ્યવહાર.""",
                            keyPoints = listOf("૧ લાખ અને ૧ કરોડ સુધી સ્થાનકિંમત", "ઝડપ, સમય અને અંતરના દાખલા", "નફો, ખોટ અને સાદું વ્યાજ")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch2",
                    title = "પ્રકરણ ૨: આકાર અને ખૂણા",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch2_t1",
                            name = "૧. કાટકોણ, લઘુકોણ અને ગુરુકોણ",
                            content = """- કાટકોણ (Right angle) = ૯૦° (L આકાર).
- લઘુકોણ (Acute angle) = ૯૦° થી નાનો ખૂણો.
- ગુરુકોણ (Obtuse angle) = ૯૦° થી મોટો ખૂણો.
- ઘડિયાળના કાંટા વચ્ચે બનતા ખૂણા (દા.ત. ૩:૦૦ વાગ્યે કાટકોણ).""",
                            keyPoints = listOf("કાટકોણ, લઘુકોણ, ગુરુકોણની ઓળખ", "કોણમાપકનો ઉપયોગ", "ઘડિયાળ અને યોગાસનમાં ખૂણા")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch3",
                    title = "પ્રકરણ ૩: કેટલા ચોરસ? (ક્ષેત્રફળ)",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch3_t1",
                            name = "૧. ક્ષેત્રફળ અને પરિમિતિ",
                            content = """- ચોરસનું ક્ષેત્રફળ = લંબાઈ × લંબાઈ (l²).
- લંબચોરસનું ક્ષેત્રફળ = લંબાઈ × પહોળાઈ (l × b).
- ૧ સેમી ગ્રીડ પેપર પર ટિકિટ, પાંદડાં અને પગની છાપનું ક્ષેત્રફળ શોધવું.""",
                            keyPoints = listOf("ક્ષેત્રફળનો એકમ: ચોરસ સેમી / ચોરસ મીટર", "અડધા અને આખા ખાનાની ગણતરી", "પરિમિતિ અને ક્ષેત્રફળનો તફાવત")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch4",
                    title = "પ્રકરણ ૪: ભાગ અને પૂર્ણ (અપૂર્ણાંક)",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch4_t1",
                            name = "૧. અપૂર્ણાંકના સરવાળા અને ભાગ",
                            content = """- રાષ્ટ્રધ્વજના ત્રણ સરખા ભાગ (૧/૩ કેસરી, ૧/૩ સફેદ, ૧/૩ લીલો).
- ચોકલેટના ૧૨ ટુકડામાંથી ૧/૪, ૧/૩ ભાગની વહેંચણી.
- સમાન અપૂર્ણાંક: ૧/૨ = ૨/૪ = ૪/૮.""",
                            keyPoints = listOf("અપૂર્ણાંકની સરખામણી", "સમાન અપૂર્ણાંક બનાવવાની રીત", "વ્યવહારુ ભાગાકાર")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch5",
                    title = "પ્રકરણ ૫: તે સરખું દેખાય છે? (સપ્રમાણતા)",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch5_t1",
                            name = "૧. દર્પણ સપ્રમાણતા અને પરિભ્રમણ",
                            content = """- દર્પણ રેખા પરથી અડધો ભાગ પૂરો કરવો.
- ૧/૨ આંટો (૧૮૦°) અને ૧/૪ આંટો (૯૦°) ફેરવતા આકાર કેવો દેખાય? (દા.ત. H, I, O, N, S, Z).""",
                            keyPoints = listOf("સપ્રમાણ રેખા (Line of Symmetry)", "૧/૨, ૧/૪ અને ૧/૬ પરિભ્રમણ", "અંગ્રેજી મૂળાક્ષરોની સપ્રમાણતા")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch6",
                    title = "પ્રકરણ ૬: તું મારો ગુણક, હું તારો અવયવ",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch6_t1",
                            name = "૧. અવયવ અને ગુણક (લ.સા.અ. & ગુ.સા.અ.)",
                            content = """- અવયવ: ૧૨ ના અવયવો = ૧, ૨, ૩, ૪, ૬, ૧૨.
- ગુણક: ૪ ના ગુણકો = ૪, ૮, ૧૨, ૧૬, ૨૦...
- સામાન્ય ગુણક (લઘુતમ સામાન્ય અવયવી - LCM).
- સામાન્ય અવયવ (ગુરુતમ સામાન્ય અવયવ - HCF).""",
                            keyPoints = listOf("અવયવ વૃક્ષ (Factor Tree)", "સામાન્ય અવયવો શોધવા", "લસાઅ અને ગુસાઅ ની સમજ")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch7",
                    title = "પ્રકરણ ૭: તમે પેટર્ન જોઈ શકો છો?",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch7_t1",
                            name = "૧. જાદુઈ ચોરસ અને સંખ્યા પેટર્ન",
                            content = """- ૩ × ૩ નો જાદુઈ ચોરસ (સરવાળો = ૧૫).
- પાલિન્ડ્રોમ સંખ્યા (આગળ-પાછળથી સરખી, દા.ત. ૧૨૧, ૩૫૩, નયન).
- સંખ્યાઓની વિશિષ્ટ પેટર્ન: (૧×૧=૧, ૧૧×૧૧=૧૨૧, ૧૧૧×૧૧૧=૧૨૩૨૧).""",
                            keyPoints = listOf("જાદુઈ ષટ્કોણ અને ચોરસ", "પાલિન્ડ્રોમ શબ્દો અને સંખ્યાઓ", "ગાણિતિક તર્કશક્તિ")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch8",
                    title = "પ્રકરણ ૮: નકશા આલેખન (Mapping)",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch8_t1",
                            name = "૧. પ્રમાણમાપ અને દિશાઓ",
                            content = """- ઈન્ડિયા ગેટ અને રાષ્ટ્રપતિ ભવનનો નકશો (રાજપથ).
- પ્રમાણમાપ: ૧ સેમી = ૨ કિમી જમીન પર.
- નકશાને મોટો કે નાનો (૨ સેમી ગ્રીડ) કરવો.""",
                            keyPoints = listOf("પ્રમાણમાપ (Scale Factor) ની ગણતરી", "દિશાઓ (ઉત્તર, દક્ષિણ, પૂર્વ, પશ્ચિમ)", "નકશા પરથી અંતર શોધવું")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch9",
                    title = "પ્રકરણ ૯: ખોખાં અને રેખાચિત્રો (૩D Shapes)",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch9_t1",
                            name = "૧. ૨D નેટ પરથી ૩D ખોખું બનાવવું",
                            content = """- સમઘન (Cube) ની નેટ: ૬ ચોરસ સપાટી.
- ખુલ્લું ખોખું, નળાકાર અને શંકુ.
- ઘરનો ઊંડાણવાળો નકશો (Floor Map vs Deep Drawing).""",
                            keyPoints = listOf("સમઘનની નેટ ડિઝાઇન", "૨D થી ૩D માં રૂપાંતર", "દ્રશ્ય-સ્થાનિક સમજ")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch10",
                    title = "પ્રકરણ ૧૦: દસમો અને સોમો ભાગ (દશાંશ)",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch10_t1",
                            name = "૧. દશાંશ અપૂર્ણાંક (Decimals)",
                            content = """- ૧ સેમી = ૧૦ મિમી, તેથી ૧ મિમી = ૦.૧ સેમી (દસમો ભાગ).
- ૧ રૂપિયો = ૧૦૦ પૈસા, તેથી ૫૦ પૈસા = ₹૦.૫૦.
- તાપમાન માપન (સેલ્સિયસ) અને દેશોના ચલણ (ડોલર, યુરો, યેન).""",
                            keyPoints = listOf("દશાંશ સંખ્યાઓની સ્થાનકિંમત", "મિમી થી સેમી અને પૈસા થી રૂપિયા રૂપાંતર", "દશાંશના સરવાળા-બાદબાકી")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch11",
                    title = "પ્રકરણ ૧૧: ક્ષેત્રફળ અને તેની સીમા",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch11_t1",
                            name = "૧. પરિમિતિ અને ક્ષેત્રફળના વ્યવહારુ દાખલા",
                            content = """- ચોરસની પરિમિતિ = ૪ × લંબાઈ, ક્ષેત્રફળ = લંબાઈ².
- લંબચોરસની પરિમિતિ = ૨ × (લંબાઈ + પહોળાઈ), ક્ષેત્રફળ = લંબાઈ × પહોળાઈ.
- પોસ્ટકાર્ડમાંથી પસાર થવું અને દોરાથી ઘેરાયેલું ક્ષેત્રફળ.""",
                            keyPoints = listOf("પરિમિતિ અને ક્ષેત્રફળના સૂત્રો", "વાડ કરવાનો ખર્ચ અને લાદી બેસાડવાનો ખર્ચ", "સરખામણી")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch12",
                    title = "પ્રકરણ ૧૨: સ્માર્ટ ચાર્ટ (આલેખ)",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch12_t1",
                            name = "૧. ટેલી માર્ક્સ અને સ્તંભાલેખ",
                            content = """- આવૃત્તિ ચિહ્ન (Tally Marks): 卌 = ૫.
- રસ્તા પર વાહનોની ગણતરી, પરિવાર વૃક્ષ અને સસલાંની સંખ્યા વૃદ્ધિ.""",
                            keyPoints = listOf("ટેલી માર્ક્સ બનાવવાની રીત", "સ્તંભ આલેખનું વિશ્લેષણ", "સંભાવના અને અંદાજ")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch13",
                    title = "પ્રકરણ ૧૩: ગુણાકાર અને ભાગાકારની રીતો",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch13_t1",
                            name = "૧. બે અને ત્રણ અંકના ગુણાકાર-ભાગાકાર",
                            content = """- બેલાની ગુણાકાર પદ્ધતિ (સ્તંભ રીત).
- ખેડૂત, રસોઈયા અને મંત્રીનો પગાર હિસાબ.
- ભાગાકારના વ્યવહારુ કોયડા (દા.ત. ૫૭૬ પુસ્તકો ૨૪ બોક્સમાં ભરવા).""",
                            keyPoints = listOf("મોટી સંખ્યાઓના ગુણાકાર અને ભાગાકાર", "દૈનિક વેતન અને વાર્ષિક આવક", "ચકાસણી પદ્ધતિ")
                        )
                    )
                ),
                Chapter(
                    id = "std5_math_ch14",
                    title = "પ્રકરણ ૧૪: કેટલું મોટું? કેટલું ભારે? (ઘનફળ)",
                    topics = listOf(
                        Topic(
                            id = "std5_math_ch14_t1",
                            name = "૧. ઘનફળ (Volume) અને વજન",
                            content = """- સમઘનનું ઘનફળ = લંબાઈ × લંબાઈ × લંબાઈ (l³).
- લંબઘનનું ઘનફળ = લંબાઈ × પહોળાઈ × ઊંચાઈ (l × b × h).
- ૧ ઘન સેમીના સમઘન ગોઠવીને વોલ્યુમ માપવું. સૈનિકોના સામાનનું વજન.""",
                            keyPoints = listOf("ઘનફળની સંકલ્પના અને એકમ (ઘન સેમી)", "પાણીમાં વસ્તુ નાખી કદ માપવું", "વજન અને પેકિંગ")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std5_math_quiz",
                    title = "ધોરણ ૫: ગણિત કસોટી",
                    questions = listOf(
                        Question(
                            text = "૯૦° ના ખૂણાને કયો ખૂણો કહેવાય છે?",
                            options = listOf("કાટકોણ", "લઘુકોણ", "ગુરુકોણ", "સરળકોણ"),
                            correctAnswerIndex = 0,
                            explanation = "બરાબર ૯૦ અંશના ખૂણાને કાટકોણ (Right Angle) કહેવાય છે."
                        ),
                        Question(
                            text = "લંબચોરસનું ક્ષેત્રફળ શોધવાનું સૂત્ર કયું છે?",
                            options = listOf("લંબાઈ × પહોળાઈ", "૪ × લંબાઈ", "૨ × (લંબાઈ + પહોળાઈ)", "બાજુ × બાજુ"),
                            correctAnswerIndex = 0,
                            explanation = "લંબચોરસનું ક્ષેત્રફળ = લંબાઈ × પહોળાઈ (l × b) થાય."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std5_evs",
            name = "આસપાસ - પર્યાવરણ (EVS)",
            iconName = "eco",
            colorHex = "#4CAF50",
            standard = "ધોરણ ૫",
            chapters = listOf(
                Chapter(
                    id = "std5_evs_ch1",
                    title = "પ્રકરણ ૧: મજાની ઈન્દ્રિયો (Super Senses)",
                    topics = listOf(
                        Topic(
                            id = "std5_evs_ch1_t1",
                            name = "૧. પ્રાણીઓની અદ્ભુત ઈન્દ્રિયો",
                            content = """- કીડીઓ ગંધની રેખા પારખીને ચાલે છે.
- રેશમનો કીડો માદાને તેની ગંધથી કિલોમીટરો દૂરથી શોધી લે છે.
- સમડી, ગરુડ અને ગીધ આપણા કરતાં ૪ ગણું દૂર જોઈ શકે છે.
- વાઘની સાંભળવાની અને મૂછોની સંવેદનશીલતા.""",
                            keyPoints = listOf("સૂંઘવાની, જોવાની અને સાંભળવાની તીવ્ર શક્તિ", "રાત્રે જોતા પ્રાણીઓ (કાળો અને સફેદ રંગ)", "પ્રાણીઓની ચેતવણીની ભાષા")
                        )
                    )
                ),
                Chapter(
                    id = "std5_evs_ch2",
                    title = "પ્રકરણ ૨: સાપ અને મદારી (કાલબેલિયા)",
                    topics = listOf(
                        Topic(
                            id = "std5_evs_ch2_t1",
                            name = "૧. સાપનું જીવન અને ઝેરી સાપ",
                            content = """- કાલબેલિયા જાતિના લોકો બીન વગાડી સાપને નચાવે છે.
- ભારતમાં ૪ પ્રકારના ઝેરી સાપ: ૧. કોબ્રા (નાગ), ૨. કાળોતરો, ૩. ખડચીતળો, ૪. ફુરસા.
- સાપ ખેડૂતનો મિત્ર છે કારણ કે તે પાકને નુકસાન કરતા ઉંદરોને ખાઈ જાય છે.""",
                            keyPoints = listOf("ઝેરી અને બિનઝેરી સાપની ઓળખ", "સાપના બે પોલા દાંત (વિષદંત)", "સાપ કરડવાની દવા (સીરમ)")
                        )
                    )
                ),
                Chapter(
                    id = "std5_evs_ch3",
                    title = "પ્રકરણ ૩: સ્વાદથી પાચન સુધી",
                    topics = listOf(
                        Topic(
                            id = "std5_evs_ch3_t1",
                            name = "૧. જીભના સ્વાદ કેન્દ્રો અને પાચનતંત્ર",
                            content = """- જીભ પર સ્વાદ પારખવા રસાંકુરો (Taste buds) હોય છે: આગળ ગળ્યો, બાજુમાં ખાટો-ખારો, પાછળ કડવો.
- મોંમાં લાળરસ ખોરાકના સ્ટાર્ચનું શર્કરામાં રૂપાંતર કરે છે.
- પેટમાં જઠરરસ પાચન કરે છે (ડો. બ્યુમોન્ટ અને માર્ટિનનો પ્રયોગ).""",
                            keyPoints = listOf("પાચનતંત્રના અંગો (મોં, અન્નનળી, જઠર, નાનું-મોટું આંતરડું)", "ગ્લુકોઝ ડ્રિપ અને ઓઆરએસ (ORS)", "સંતુલિત આહાર અને ભૂખ")
                        )
                    )
                ),
                Chapter(
                    id = "std5_evs_ch4",
                    title = "પ્રકરણ ૪: કેરીઓ બારેમાસ (ખોરાકની જાળવણી)",
                    topics = listOf(
                        Topic(
                            id = "std5_evs_ch4_t1",
                            name = "૧. કેરીના પાપડ (મામિડી તાંડ્રા) અને સાચવણી",
                            content = """- ખોરાક બગડવાના કારણો: ભેજ, તાપમાન, ફૂગ અને બેક્ટેરિયા.
- કેરીના પાપડ બનાવવાની રીત (આંધ્રપ્રદેશ).
- ખોરાક સાચવવાની પદ્ધતિઓ: સૂકવીને, ઉકાળીને, મીઠું/ખાંડ નાખીને, અથાણું બનાવીને.""",
                            keyPoints = listOf("બ્રેડ પર ફૂગ થવાનો પ્રયોગ", "ખાદ્ય પદાર્થોની સાચવણીની રીતો", "પેકિંગ ફૂડ પરની તારીખો")
                        )
                    )
                ),
                Chapter(
                    id = "std5_evs_ch5",
                    title = "પ્રકરણ ૫: બીજ, બીજ, બીજ (વનસ્પતિ પ્રસારણ)",
                    topics = listOf(
                        Topic(
                            id = "std5_evs_ch5_t1",
                            name = "૧. બીજનો ફેલાવો અને શિકારી છોડ",
                            content = """- બીજ ફેલાવાના માધ્યમો: પવન (આંકડો), પાણી (નારિયેળ), પ્રાણીઓ (ગોખરું-વેલ્ક્રો), શીંગો ફાટવાથી (સોયાબીન).
- શિકારી છોડ: કળશપર્ણ (કીટકોનો શિકાર કરે છે).
- વિદેશથી આવેલા બીજ: મરચાં (દક્ષિણ અમેરિકા), ભીંડા/કોફી (આફ્રિકા), કોબીજ/વટાણા (યુરોપ).""",
                            keyPoints = listOf("જ્યોર્જ મેસ્ટ્રલ અને વેલ્ક્રોની શોધ", "બીજના અંકુરણ માટે હવા, પાણી અને ગરમી", "દેશ-વિદેશના પાક")
                        )
                    )
                ),
                Chapter(
                    id = "std5_evs_ch6",
                    title = "પ્રકરણ ૬: ટીપું ટીપું દરિયો (જળ સંચય)",
                    topics = listOf(
                        Topic(
                            id = "std5_evs_ch6_t1",
                            name = "૧. ઘડસીસર તળાવ, વાવ અને રેઈનવોટર હાર્વેસ્ટિંગ",
                            content = """- જેસલમેરનું ઘડસીસર તળાવ (૯ તળાવો જોડાયેલા).
- વાવ (Stepwell) ના પ્રકારો: નંદા, ભદ્રા, જયા, વિજયા.
- અલ-બિરુનીની ભારત યાત્રા અને જળ સ્થાપત્યોનું વર્ણન.""",
                            keyPoints = listOf("વરસાદી પાણીનો સંગ્રહ (ટાંકી પદ્ધતિ)", "વાવ અને પૌરાણિક જળ સંચય", "પાણીનું પુનઃઉપયોગ")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std5_evs_quiz",
                    title = "ધોરણ ૫: પર્યાવરણ કસોટી",
                    questions = listOf(
                        Question(
                            text = "ભારતમાં જોવા મળતા સાપોમાંથી કેટલા પ્રકારના સાપ ઝેરી હોય છે?",
                            options = listOf("૪ પ્રકારના", "૧૦ પ્રકારના", "બધા જ સાપ", "૨ પ્રકારના"),
                            correctAnswerIndex = 0,
                            explanation = "ભારતમાં મુખ્ય ૪ ઝેરી સાપ છે: કોબ્રા, કાળોતરો, ખડચીતળો અને ફુરસા."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std5_gujarati",
            name = "કેકારવ (ગુજરાતી)",
            iconName = "book",
            colorHex = "#E91E63",
            standard = "ધોરણ ૫",
            chapters = listOf(
                Chapter(
                    id = "std5_guj_ch1",
                    title = "પ્રકરણ ૧: મજા પડે ભાઈ મજા પડે",
                    topics = listOf(
                        Topic(
                            id = "std5_guj_ch1_t1",
                            name = "૧. પ્રકૃતિ સૌંદર્ય અને ઋતુગીત",
                            content = """વસંત ઋતુમાં કોયલના ટહુકા, આંબા પર મંજરી અને કેસૂડાના રંગો.""",
                            keyPoints = listOf("કાવ્યગાન", "શબ્દાર્થ અને પ્રાસ", "પ્રકૃતિ વર્ણન")
                        )
                    )
                ),
                Chapter(
                    id = "std5_guj_ch2",
                    title = "પ્રકરણ ૨: શરદીના પ્રતાપે (હાસ્ય વાર્તા)",
                    topics = listOf(
                        Topic(
                            id = "std5_guj_ch2_t1",
                            name = "૧. જ્યોતીન્દ્ર દવેની હાસ્ય વાર્તા",
                            content = """લેખક શરદીવાળા સજ્જનને મળવા ગયા. સજ્જન ઓછું સાંભળતા હતા તેથી ચા ને બદલે ના, કોફી ને બદલે ખાંસી જેવો રમૂજી સંવાદ થયો!""",
                            keyPoints = listOf("હાસ્ય નિબંધ શૈલી", "જોડાક્ષર અને અર્થભેદ (શાળા-સાળા, દિન-દીન)", "વિનોદી સંવાદો")
                        )
                    )
                ),
                Chapter(
                    id = "std5_guj_ch3",
                    title = "પ્રકરણ ૩: નર્મદા મૈયા (પ્રવાસ નિબંધ)",
                    topics = listOf(
                        Topic(
                            id = "std5_guj_ch3_t1",
                            name = "૧. અમરકંટકથી ખંભાતના અખાત સુધી",
                            content = """નર્મદા નદી મધ્યપ્રદેશના અમરકંટક સરોવરમાંથી નીકળે છે. ધુઆંધાર ધોધ, કબીરવડ, સરદાર સરોવર બંધ અને સ્ટેચ્યુ ઓફ યુનિટી.""",
                            keyPoints = listOf("ગુજરાતની જીવાદોરી નર્મદા", "ભૌગોલિક અને ઐતિહાસિક સ્થળો", "પ્રવાસ વર્ણન લેખન")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std5_guj_quiz",
                    title = "ધોરણ ૫: કેકારવ કસોટી",
                    questions = listOf(
                        Question(
                            text = "ગુજરાતની સૌથી મોટી અને જીવાદોરી સમાન નદી કઈ છે?",
                            options = listOf("નર્મદા", "તાપી", "સાબરમતી", "મહી"),
                            correctAnswerIndex = 0,
                            explanation = "નર્મદા ગુજરાતની સૌથી મોટી અને સમૃદ્ધિ લાવનારી જીવાદોરી નદી છે."
                        )
                    )
                )
            )
        )
    )

    // ==========================================
    // ધોરણ ૬ (STANDARD 6)
    // ==========================================
    val std6Subjects = listOf(
        Subject(
            id = "std6_math",
            name = "ગણિત (Mathematics)",
            iconName = "functions",
            colorHex = "#FF5722",
            standard = "ધોરણ ૬",
            chapters = listOf(
                Chapter(
                    id = "std6_math_ch1",
                    title = "પ્રકરણ ૧: સંખ્યા પરિચય",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch1_t1",
                            name = "૧. મોટી સંખ્યાઓ, આસન્ન મૂલ્ય અને રોમન અંક",
                            content = """- ભારતીય સંખ્યા લેખન પદ્ધતિ અને આંતરરાષ્ટ્રીય સંખ્યા લેખન પદ્ધતિ (Million, Billion).
- આસન્ન મૂલ્ય (Rounding off): નજીકના ૧૦, ૧૦૦ અને ૧૦૦૦ સુધી.
- રોમન અંકો: I=1, V=5, X=10, L=50, C=100, D=500, M=1000.""",
                            keyPoints = listOf("અલ્પવિરામનો યોગ્ય ઉપયોગ", "રોમન અંક પદ્ધતિના નિયમો", "વ્યવહારુ ગણતરી અને અંદાજ")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch2",
                    title = "પ્રકરણ ૨: પૂર્ણ સંખ્યાઓ (Whole Numbers)",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch2_t1",
                            name = "૧. સંખ્યારેખા અને ગુણધર્મો",
                            content = """- પ્રાકૃતિક સંખ્યાઓ (N) = {૧, ૨, ૩...} અને પૂર્ણ સંખ્યાઓ (W) = {૦, ૧, ૨, ૩...}.
- સંવૃતતા, ક્રમનો ગુણધર્મ, જૂથનો ગુણધર્મ અને વિભાજનનો નિયમ: a × (b + c) = a×b + a×c.
- ૦ વડે ભાગાકાર વ્યાખ્યાયિત નથી.""",
                            keyPoints = listOf("સંખ્યારેખા પર સરવાળા-બાદબાકી-ગુણાકાર", "વિભાજનનો ગુણધર્મ", "ગુણાકાર માટે તટસ્થ સંખ્યા ૧, સરવાળા માટે ૦")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch3",
                    title = "પ્રકરણ ૩: સંખ્યા સાથે રમત (અવયવ & લસાઅ-ગુસાઅ)",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch3_t1",
                            name = "૧. વિભાજ્યતાની ચાવીઓ અને અવિભાજ્ય અવયવીકરણ",
                            content = """- ચાવીઓ: ૨, ૩, ૪, ૫, ૬, ૮, ૯, ૧૦, ૧૧ ની વિભાજ્યતાની ચાવીઓ.
- અવિભાજ્ય સંખ્યાઓ (Prime numbers) અને વિભાજ્ય સંખ્યાઓ (Composite numbers).
- ગુ.સા.અ. (HCF) અને લ.સા.અ. (LCM) શોધવાની રીતો.""",
                            keyPoints = listOf("વિભાજ્યતાની ચાવીઓનો ઉપયોગ", "અવિભાજ્ય અવયવીકરણ પદ્ધતિ", "લસાઅ-ગુસાઅ ના વ્યવહારુ કૂટપ્રશ્નો")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch4",
                    title = "પ્રકરણ ૪: પાયાના ગાણિતિક ખ્યાલો (ભૂમિતિ)",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch4_t1",
                            name = "૧. બિંદુ, રેખા, રેખાખંડ, કિરણ અને બહુકોણ",
                            content = """- રેખા (Line), રેખાખંડ (Line segment), કિરણ (Ray).
- સમાંતર રેખાઓ અને છેદતી રેખાઓ.
- વક્ર (બંધ વક્ર અને ખુલ્લો વક્ર), બહુકોણ, ત્રિકોણ, ચતુષ્કોણ અને વર્તુળ.""",
                            keyPoints = listOf("ભૂમિતિના પાયાના અંગો", "વર્તુળની ત્રિજ્યા, વ્યાસ, જીવા, વૃતાંશ અને વૃતખંડ", "ખૂણાના પ્રકારો")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch5",
                    title = "પ્રકરણ ૫: પાયાના આકારોની સમજૂતી",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch5_t1",
                            name = "૧. ખૂણાનું માપન, ત્રિકોણનું વર્ગીકરણ અને ૩D આકારો",
                            content = """- ખૂણાઓ: લઘુકોણ (<૯૦°), કાટકોણ (=૯૦°), ગુરુકોણ (>૯૦°), સરળકોણ (=૧૮૦°), પ્રતિબિંબ કોણ (>૧૮૦°).
- ત્રિકોણના પ્રકારો (બાજુઓ અને ખૂણાઓને આધારે).
- ૩D ઘન આકારો: સમઘન, લંબઘન, નળાકાર, શંકુ, ગોલક, પિરામિડ, પ્રિઝમ.""",
                            keyPoints = listOf("કોણમાપક વડે ખૂણાનું અંશ માપ", "લંબરેખાઓ અને ચતુષ્કોણના પ્રકાર", "ફલક (F), ધાર (E), શિરોબિંદુ (V)")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch6",
                    title = "પ્રકરણ ૬: પૂર્ણાંક સંખ્યાઓ (Integers)",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch6_t1",
                            name = "૧. ધન, ઋણ પૂર્ણાંકો અને સંખ્યારેખા",
                            content = """- પૂર્ણાંકો (Z) = {... -૩, -૨, -૧, ૦, ૧, ૨, ૩...}.
- વિરોધી સંખ્યાઓ (દા.ત. +૫ નો વિરોધી -૫).
- પૂર્ણાંકોના સરવાળા-બાદબાકી:
  (-) + (-) = (-) સરવાળો
  (-) × (-) = (+) ગુણાકાર""",
                            keyPoints = listOf("સંખ્યારેખા પર પૂર્ણાંકોનું નિરૂપણ", "પૂર્ણાંકોની સરખામણી", "વાસ્તવિક જીવનમાં તાપમાન અને નફો-નુકસાન")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch7",
                    title = "પ્રકરણ ૭: અપૂર્ણાંક સંખ્યાઓ (Fractions)",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch7_t1",
                            name = "૧. શુદ્ધ, અશુદ્ધ, મિશ્ર અને સમચ્છેદી અપૂર્ણાંક",
                            content = """- શુદ્ધ અપૂર્ણાંક (અંશ < છેદ, દા.ત. ૩/૫).
- અશુદ્ધ અપૂર્ણાંક (અંશ > છેદ, દા.ત. ૭/૪).
- મિશ્ર અપૂર્ણાંક (દા.ત. ૧ ૩/૪).
- અપૂર્ણાંકોના સરવાળા અને બાદબાકી (લસાઅ લઈ સમચ્છેદી બનાવવા).""",
                            keyPoints = listOf("અપૂર્ણાંકનું અતિસંક્ષિપ્ત રૂપ", "સમચ્છેદી અને વિષમચ્છેદી અપૂર્ણાંક", "વ્યવહારુ દાખલા")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch8",
                    title = "પ્રકરણ ૮: દશાંશ સંખ્યાઓ (Decimals)",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch8_t1",
                            name = "૧. દશાંશ, શતાંશ અને સહસ્ત્રાંશ",
                            content = """- સ્થાનકિંમત કોષ્ટક: દશાંશ (૧/૧૦), શતાંશ (૧/૧૦૦), સહસ્ત્રાંશ (૧/૧૦૦૦).
- નાણાં, લંબાઈ અને વજનમાં દશાંશનો ઉપયોગ (દા.ત. ₹૫.૭૫, ૨.૩૫ મીટર, ૪.૫૦૦ કિગ્રા).
- દશાંશ સંખ્યાઓના સરવાળા અને બાદબાકી.""",
                            keyPoints = listOf("દશાંશનું અપૂર્ણાંકમાં રૂપાંતર", "દશાંશ સંખ્યાઓની સરખામણી", "દશાંશ ચિહ્નની યોગ્ય ગોઠવણી")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch9",
                    title = "પ્રકરણ ૯: માહિતીનું નિયમન (Data Handling)",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch9_t1",
                            name = "૧. આવૃત્તિ કોષ્ટક, ચિત્ર આલેખ અને સ્તંભાલેખ",
                            content = """- આવૃત્તિ વિતરણ કોષ્ટક (Tally Marks).
- ચિત્ર આલેખ (Pictograph) નું વાચન અને અર્થઘટન.
- સ્તંભ આલેખ (Bar Graph) દોરવો અને પ્રમાણમાપ નક્કી કરવું.""",
                            keyPoints = listOf("માહિતીનું એકત્રીકરણ અને વર્ગીકરણ", "આલેખ પરથી પ્રશ્નોના ઉત્તરો", "ચિત્ર સંકેતનું મૂલ્ય")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch10",
                    title = "પ્રકરણ ૧૦: ક્ષેત્રમિતિ (Mensuration)",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch10_t1",
                            name = "૧. પરિમિતિ અને ક્ષેત્રફળ",
                            content = """- સમબાજુ ત્રિકોણની પરિમિતિ = ૩ × લંબાઈ.
- નિયમિત ષટ્કોણની પરિમિતિ = ૬ × લંબાઈ.
- ચોરસનું ક્ષેત્રફળ = લંબાઈ², લંબચોરસનું ક્ષેત્રફળ = લંબાઈ × પહોળાઈ.""",
                            keyPoints = listOf("બહુકોણની પરિમિતિના સૂત્રો", "ખેતર, રૂમ અને લાદીના દાખલા", "ક્ષેત્રફળના એકમો (ચોરસ મીટર)")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch11",
                    title = "પ્રકરણ ૧૧: બીજગણિત (Algebra)",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch11_t1",
                            name = "૧. ચલ, પદાવલિ અને સમીકરણ",
                            content = """- દિવાસળીની પેટર્ન: L બનાવવા માટે ૨n દિવાસળી જોઈએ (જ્યાં n = ચલ).
- બૈજિક પદાવલિઓ: x + ૫, ૨y - ૩, ૪p.
- સમીકરણનો ઉકેલ: x + ૪ = ૧૦ => x = ૬.""",
                            keyPoints = listOf("ચલની સંકલ્પના (અજ્ઞાત સંખ્યા)", "સામાન્ય નિયમોનું બીજગણિતીય સ્વરૂપ", "સમીકરણની સમાનતા")
                        )
                    )
                ),
                Chapter(
                    id = "std6_math_ch12",
                    title = "પ્રકરણ ૧૨: ગુણોત્તર અને પ્રમાણ (Ratio & Proportion)",
                    topics = listOf(
                        Topic(
                            id = "std6_math_ch12_t1",
                            name = "૧. ગુણોત્તર અને એકાત્મક પદ્ધતિ (Unitary Method)",
                            content = """- ગુણોત્તર (Ratio): ભાગાકાર દ્વારા સરખામણી (a:b). બંને એકમો સમાન હોવા જોઈએ.
- પ્રમાણ: ચાર રાશિઓ પ્રમાણમાં હોય જો a:b = c:d (અંત્ય પદોનો ગુણાકાર = મધ્યમ પદોનો ગુણાકાર).
- એકાત્મક પદ્ધતિ: પહેલા ૧ એકમની કિંમત શોધવી અને પછી માગેલ એકમોની કિંમત શોધવી.""",
                            keyPoints = listOf("ગુણોત્તરનું અતિસંક્ષિપ્ત રૂપ", "પ્રમાણની ચકાસણી", "એકાત્મક પદ્ધતિના વ્યવહારુ દાખલા")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std6_math_quiz",
                    title = "ધોરણ ૬: ગણિત કસોટી",
                    questions = listOf(
                        Question(
                            text = "સૌથી નાની પૂર્ણ સંખ્યા (Whole Number) કઈ છે?",
                            options = listOf("૦", "૧", "-૧", "૨"),
                            correctAnswerIndex = 0,
                            explanation = "પૂર્ણ સંખ્યાઓની શરૂઆત ૦ થી થાય છે (W = {૦, ૧, ૨...})."
                        ),
                        Question(
                            text = "રોમન અંક પદ્ધતિમાં 'L' કઈ સંખ્યા દર્શાવે છે?",
                            options = listOf("૫૦", "૧૦૦", "૫૦૦", "૧૦"),
                            correctAnswerIndex = 0,
                            explanation = "રોમન અંક L = ૫૦, C = ૧૦૦, D = ૫૦૦, M = ૧૦૦૦."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std6_science",
            name = "વિજ્ઞાન (Science)",
            iconName = "science",
            colorHex = "#009688",
            standard = "ધોરણ ૬",
            chapters = listOf(
                Chapter(
                    id = "std6_sci_ch1",
                    title = "પ્રકરણ ૧: ખોરાકના ઘટકો (Components of Food)",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch1_t1",
                            name = "૧. પોષક દ્રવ્યો અને ત્રુટિજન્ય રોગો",
                            content = """- કાર્બોહાઈડ્રેટ અને ચરબી: ઊર્જા આપતા પોષક ઘટકો (આયોડિન કસોટી - ભૂરો કાળો રંગ).
- પ્રોટીન: શરીરવર્ધક ખોરાક (કોપર સલ્ફેટ + કોસ્ટિક સોડા - જાંબલી રંગ).
- વિટામિન અને ખનીજ ક્ષાર: રોગો સામે રક્ષણ (વિટામિન A - રતાંધળાપણું, વિટામિન C - સ્કર્વી, વિટામિન D - રિકેટ્સ/સૂકતાન, આયર્ન - એનિમિયા, આયોડિન - ગોઇટર).""",
                            keyPoints = listOf("મુખ્ય પોષક ઘટકોની કસોટીઓ", "સમતોલ આહાર અને પાચક રેસા (રૂક્ષાંશ)", "ત્રુટિજન્ય રોગો અને લક્ષણો")
                        )
                    )
                ),
                Chapter(
                    id = "std6_sci_ch2",
                    title = "પ્રકરણ ૨: પદાર્થોનું જૂથ બનાવવું",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch2_t1",
                            name = "૧. પદાર્થોના ભૌતિક ગુણધર્મો",
                            content = """- દેખાવ અને ચમક (ધાતુઓ ચમકદાર હોય છે).
- સખતપણું (નરમ vs સખત પદાર્થો).
- દ્રાવ્યતા: પાણીમાં ઓગળતા (મીઠું, ખાંડ) vs અદ્રાવ્ય (રેતી, તેલ).
- પારદર્શકતા: પારદર્શક (કાચ), અપારદર્શક (લાકડું, ધાતુ), પારભાષક (તેલિયો કાગળ).""",
                            keyPoints = listOf("પદાર્થોનું વર્ગીકરણ શા માટે?", "તરતા અને ડૂબતા પદાર્થો", "પારદર્શકતાના પ્રકાર")
                        )
                    )
                ),
                Chapter(
                    id = "std6_sci_ch3",
                    title = "પ્રકરણ ૩: પદાર્થોનું અલગીકરણ (Separation of Substances)",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch3_t1",
                            name = "૧. અલગીકરણની પદ્ધતિઓ",
                            content = """- વીણવું (Handpicking), અનાજનું છડવું (Threshing), ઉપણવું (Winnowing), ચાળવું (Sieving).
- નિક્ષેપન (Sedimentation), નિતારણ (Decantation), ગાળણ (Filtration).
- બાષ્પીભવન (Evaporation) અને ઘનીભવન (Condensation). સંતૃપ્ત દ્રાવણ.""",
                            keyPoints = listOf("મિશ્રણમાંથી ઘટકો અલગ કરવાની રીતો", "મીઠું મેળવવાની બાષ્પીભવન પદ્ધતિ", "જળ શુદ્ધિકરણ પ્રક્રિયા")
                        )
                    )
                ),
                Chapter(
                    id = "std6_sci_ch4",
                    title = "પ્રકરણ ૪: વનસ્પતિની જાણકારી મેળવીએ",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch4_t1",
                            name = "૧. વનસ્પતિના પ્રકારો અને અંગો",
                            content = """- પ્રકારો: છોડ (Herbs), ક્ષુપ (Shrubs), વૃક્ષ (Trees), વેલા (Climbers/Creepers).
- પર્ણ: શિરાવિન્યાસ (સમાંતર શિરાવિન્યાસ - ઘાસ/મકાઈ, જાલાકાર શિરાવિન્યાસ - પીપળો/વડ). બાષ્પોત્સર્જન અને પ્રકાશસંશ્લેષણ.
- મૂળ: સોટીમૂળ (Taproot) અને તંતુમૂળ (Fibrous root).
- પુષ્પના ભાગો: વજ્રપત્ર, દલપત્ર, પુંકેસર, સ્ત્રીકેસર.""",
                            keyPoints = listOf("પ્રકાશસંશ્લેષણ પ્રક્રિયા (ખોરાક નિર્માણ)", "પર્ણ શિરાવિન્યાસ અને મૂળનો સંબંધ", "પુષ્પના પ્રજનન અંગો")
                        )
                    )
                ),
                Chapter(
                    id = "std6_sci_ch5",
                    title = "પ્રકરણ ૫: શરીરનું હલનચલન",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch5_t1",
                            name = "૧. સાંધા, કંકાલતંત્ર અને પ્રાણીઓની ગતિ",
                            content = """- સાંધાના પ્રકારો: ખલ-દસ્તો સાંધો (Ball and socket - ખભામાં), મિજાગરા સાંધો (Hinge - કોણી/ઘૂંટણમાં), ઊખળી સાંધો (Pivot - ગરદનમાં), અચલ સાંધા (ખોપરીમાં).
- કાસ્થિ (કાનની બૂટ) અને અસ્થિ.
- પ્રાણી ગતિ: અળસિયું (સ્નાયુ સંકોચન-વિસ્તરણ), ગોકળગાય (સ્નાયુલ પગ), વંદો, પક્ષીઓ, માછલી (ધારારેખીય શરીર), સાપ (વલયો).""",
                            keyPoints = listOf("માનવ કંકાલતંત્રના કાર્યો", "એક્સ-રે ચિત્રનું મહત્વ", "પ્રાણીઓમાં લોકોમોશન")
                        )
                    )
                ),
                Chapter(
                    id = "std6_sci_ch6",
                    title = "પ્રકરણ ૬: સજીવો - લક્ષણો અને નિવાસસ્થાન",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch6_t1",
                            name = "૧. અનુકૂલન, જૈવિક-અજૈવિક ઘટકો",
                            content = """- નિવાસસ્થાન: ભૂ-નિવાસ (રણ - ઊંટ/થોર, પર્વત - યાક/બરફીલો ચિત્તો, ઘાસના મેદાન - સિંહ/હરણ) અને જલીય નિવાસ (સમુદ્ર, તળાવ).
- સજીવોના લક્ષણો: વૃદ્ધિ, શ્વસન, ઉત્તેજના પ્રત્યે પ્રતિચાર, ઉત્સર્જન, પ્રજનન, હલનચલન.""",
                            keyPoints = listOf("રણની વનસ્પતિમાં પર્ણનું કાંટામાં રૂપાંતર", "જલીય વનસ્પતિના અનુકૂલનો", "જૈવિક vs અજૈવિક ઘટકો")
                        )
                    )
                ),
                Chapter(
                    id = "std6_sci_ch7",
                    title = "પ્રકરણ ૭: ગતિ અને અંતરનું માપન",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch7_t1",
                            name = "૧. SI એકમો અને ગતિના પ્રકારો",
                            content = """- લંબાઈનો પ્રમાણિત SI એકમ = મીટર (m). ૧ મીટર = ૧૦૦ સેમી, ૧ કિમી = ૧૦૦૦ મીટર.
- ગતિના પ્રકારો:
  ૧. સુરેખ ગતિ (વાહનોની ગતિ).
  ૨. વર્તુળાકાર ગતિ (પંખાના પાંખિયા, ઘડિયાળના કાંટા).
  ૩. આવર્ત ગતિ (લોલકની ગતિ, હિંચકો, સિતારનો તાર).""",
                            keyPoints = listOf("માપનના પ્રાચીન vs SI એકમો", "ગતિના પ્રકારોની ઓળખ", "માપપટ્ટીથી સાચું માપન કરવાની રીત")
                        )
                    )
                ),
                Chapter(
                    id = "std6_sci_ch8",
                    title = "પ્રકરણ ૮: પ્રકાશ, પડછાયો અને પરાવર્તન",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch8_t1",
                            name = "૧. પ્રકાશનું સુરેખ પ્રસરણ અને પિનહોલ કેમેરા",
                            content = """- પ્રકાશ સીધી રેખામાં ગતિ કરે છે.
- પડછાયો બનવા માટે પ્રકાશનો સ્ત્રોત, અપારદર્શક પદાર્થ અને પડદો જરૂરી છે.
- પિનહોલ કેમેરા ઊલટું પ્રતિબિંબ રચે છે.
- અરીસા વડે પ્રકાશનું નિયમિત પરાવર્તન થાય છે.""",
                            keyPoints = listOf("પ્રકાશિત vs અપ્રકાશિત પદાર્થો", "પડછાયો અને પ્રતિબિંબ વચ્ચેનો તફાવત", "પરાવર્તનના નિયમો")
                        )
                    )
                ),
                Chapter(
                    id = "std6_sci_ch9",
                    title = "પ્રકરણ ૯: વિદ્યુત તથા પરિપથ (Electricity & Circuits)",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch9_t1",
                            name = "૧. વિદ્યુતકોષ, બલ્બ, સ્વિચ અને વાહક-અવાહક",
                            content = """- વિદ્યુતકોષ (Cell) ને બે ટર્મિનલ હોય છે: ધન (+) અને ઋણ (-).
- બંધ પરિપથમાં વિદ્યુતપ્રવાહ ધનથી ઋણ તરફ વહે છે અને બલ્બ પ્રકાશે છે.
- વિદ્યુત સુવાહક (ધાતુઓ, ગ્રેફાઇટ, માનવ શરીર) vs વિદ્યુત અવાહક (રબર, પ્લાસ્ટિક, લાકડું).""",
                            keyPoints = listOf("વિદ્યુત પરિપથની રચના", "સ્વિચનું કાર્ય (ઓન/ઓફ)", "વિદ્યુત સુરક્ષાના નિયમો")
                        )
                    )
                ),
                Chapter(
                    id = "std6_sci_ch10",
                    title = "પ્રકરણ ૧૦: ચુંબક સાથે ગમ્મત (Fun with Magnets)",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch10_t1",
                            name = "૧. ચુંબકના ધ્રુવો અને હોકાયંત્ર",
                            content = """- ચુંબકીય પદાર્થો (લોખંડ, નિકલ, કોબાલ્ટ).
- ચુંબકને બે ધ્રુવ હોય છે: ઉત્તર ધ્રુવ (N) અને દક્ષિણ ધ્રુવ (S).
- સમાન ધ્રુવો વચ્ચે અપાકર્ષણ (N-N, S-S), અસમાન ધ્રુવો વચ્ચે આકર્ષણ (N-S).
- મુક્ત રીતે લટકાવેલ ચુંબક હંમેશા ઉત્તર-દક્ષિણ દિશામાં સ્થિર થાય છે (હોકાયંત્ર/Compass).""",
                            keyPoints = listOf("ચુંબકના પ્રકારો (ગજિયો, નાળ, નળાકાર)", "દિશા જાણવા હોકાયંત્રનો ઉપયોગ", "ચુંબકત્વની જાળવણી")
                        )
                    )
                ),
                Chapter(
                    id = "std6_sci_ch11",
                    title = "પ્રકરણ ૧૧: આપણી આસપાસની હવા",
                    topics = listOf(
                        Topic(
                            id = "std6_sci_ch11_t1",
                            name = "૧. હવાનું બંધારણ અને વાતાવરણ",
                            content = """- હવામાં વાયુઓનું પ્રમાણ: નાઇટ્રોજન (૭૮%), ઓક્સિજન (૨૧%), કાર્બન ડાયોક્સાઇડ, પાણીની વરાળ અને ધૂળના રજકણો (૧%).
- સજીવો શ્વસનમાં ઓક્સિજન વાપરે છે અને CO2 મુક્ત કરે છે.
- વનસ્પતિ પ્રકાશસંશ્લેષણમાં CO2 વાપરી O2 મુક્ત કરે છે (ઓક્સિજન સંતુલન).""",
                            keyPoints = listOf("વાતાવરણનું મહત્વ", "દહન માટે ઓક્સિજન અનિવાર્ય છે", "પવનચક્કીના ઉપયોગો")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std6_sci_quiz",
                    title = "ધોરણ ૬: વિજ્ઞાન કસોટી",
                    questions = listOf(
                        Question(
                            text = "વિટામિન C ની ઊણપથી કયો રોગ થાય છે?",
                            options = listOf("સ્કર્વી", "રતાંધળાપણું", "બેરીબેરી", "રિકેટ્સ"),
                            correctAnswerIndex = 0,
                            explanation = "વિટામિન C ની ઊણપથી પેઢામાંથી લોહી નીકળે છે જેને સ્કર્વી કહેવાય છે."
                        ),
                        Question(
                            text = "મુક્ત રીતે લટકાવેલું ચુંબક કઈ દિશામાં સ્થિર થાય છે?",
                            options = listOf("ઉત્તર - દક્ષિણ", "પૂર્વ - પશ્ચિમ", "ઈશાન - નૈઋત્ય", "વાયવ્ય - અગ્નિ"),
                            correctAnswerIndex = 0,
                            explanation = "ચુંબકનો ઉત્તર ધ્રુવ પૃથ્વીના ભૌગોલિક ઉત્તર તરફ સ્થિર થાય છે."
                        )
                    )
                )
            )
        ),
        Subject(
            id = "std6_social_science",
            name = "સામાજિક વિજ્ઞાન (Social Science)",
            iconName = "public",
            colorHex = "#3F51B5",
            standard = "ધોરણ ૬",
            chapters = listOf(
                Chapter(
                    id = "std6_ss_ch1",
                    title = "પ્રકરણ ૧: ચાલો, ઇતિહાસ જાણીએ!",
                    topics = listOf(
                        Topic(
                            id = "std6_ss_ch1_t1",
                            name = "૧. ઇતિહાસ જાણવાના સ્ત્રોતો",
                            content = """- તાળપત્ર અને ભોજપત્ર (હિમાલયમાં થતા ભૂર્જ નામના વૃક્ષની છાલ).
- અભિલેખો અને શિલાલેખો (જૂનાગઢમાં સમ્રાટ અશોકનો શિલાલેખ).
- તામ્રપત્રો અને સિક્કાઓ (પંચમાર્ક સિક્કા - ઇ.સ.પૂ. ૫મી સદી).
- ઇતિહાસકારો અને પુરાતત્વશાસ્ત્રીઓ (આર્કિયોલોજિસ્ટ).""",
                            keyPoints = listOf("ભોજપત્ર અને તામ્રપત્રનો તફાવત", "શિલાલેખોનું ઐતિહાસિક મહત્વ", "ઇ.સ. (AD) અને ઇ.સ.પૂ. (BC) ની સમજ")
                        )
                    )
                ),
                Chapter(
                    id = "std6_ss_ch2",
                    title = "પ્રકરણ ૨: આદિમાનવથી સ્થાયી જીવનની સફર",
                    topics = listOf(
                        Topic(
                            id = "std6_ss_ch2_t1",
                            name = "૧. પાષાણયુગ, અગ્નિ-ચક્રની શોધ અને ખેતી",
                            content = """- શિકારી અને ભટકતું જીવન (Hunter-gatherers).
- ભીમબેટકાની ગુફાઓ (મધ્યપ્રદેશ) માંથી આદિમાનવના ગુફાચિત્રો મળ્યા છે.
- અગ્નિ અને ચક્ર (પૈડું) ની ક્રાંતિકારી શોધ.
- મેહરગઢ (પાકિસ્તાન) અને મહાગઢામાંથી ઘઉં, જવ અને પશુપાલનના પુરાવા.""",
                            keyPoints = listOf("આદિમાનવના પથ્થરના ઓજારો", "સ્થાયી વસવાટની શરૂઆત", "પ્રાચીન કૃષિ અને પશુપાલન")
                        )
                    )
                ),
                Chapter(
                    id = "std6_ss_ch3",
                    title = "પ્રકરણ ૩: પ્રાચીન નગરો અને ગ્રંથો (હડપ્પીય સભ્યતા)",
                    topics = listOf(
                        Topic(
                            id = "std6_ss_ch3_t1",
                            name = "૧. સિંધુ ખીણની સભ્યતા અને વેદો",
                            content = """- હડપ્પા, મોહેં-જો-દડો (વિશાળ સ્નાનાગાર અને અન્નભંડાર).
- ગુજરાતના નગરો: લોથલ (વિશ્વનું પ્રાચીન બંદર અને ડૉકયાર્ડ), ધોળાવીરા (ત્રિસ્તરીય નગરરચના અને રેઈનવોટર હાર્વેસ્ટિંગ), રંગપુર.
- ચાર વેદો: ઋગ્વેદ (સૌથી પ્રાચીન ગ્રંથ - ૧૦૨૮ સુક્તો), યજુર્વેદ, સામવેદ (સંગીતની ગંગોત્રી), અથર્વવેદ.""",
                            keyPoints = listOf("આયોજનબદ્ધ ભૂગર્ભ ગટર વ્યવસ્થા અને રસ્તા", "લોથલ બંદર અને આંતરરાષ્ટ્રીય વેપાર", "ઋગ્વેદકાલીન સમાજજીવન")
                        )
                    )
                ),
                Chapter(
                    id = "std6_ss_ch4",
                    title = "પ્રકરણ ૪: ભારતની પ્રારંભિક રાજ્યવ્યવસ્થા",
                    topics = listOf(
                        Topic(
                            id = "std6_ss_ch4_t1",
                            name = "૧. જનપદ, મહાજનપદ અને ગણરાજ્ય",
                            content = """- ૧૬ મહાજનપદો (દા.ત. મગધ, કોશલ, વત્સ, અવંતિ).
- મગધ સામ્રાજ્ય: હર્યંક વંશ (બિમ્બિસાર), શિશુનાગ વંશ, નંદ વંશ (મહાપદ્મનંદ).
- વૈશાલીનું વજ્જી સંઘ ગણરાજ્ય (લોકશાહી રાજ્યવ્યવસ્થા, સંથાગાર).""",
                            keyPoints = listOf("રાજાશાહી vs ગણરાજ્ય શાસન", "ગણરાજ્યની સભા અને મતદાન પદ્ધતિ", "પ્રાચીન કર વ્યવસ્થા")
                        )
                    )
                ),
                Chapter(
                    id = "std6_ss_ch5",
                    title = "પ્રકરણ ૫: શાંતિની શોધમાં - બુદ્ધ અને મહાવીર",
                    topics = listOf(
                        Topic(
                            id = "std6_ss_ch5_t1",
                            name = "૧. ગૌતમ બુદ્ધ અને મહાવીર સ્વામીના ઉપદેશો",
                            content = """- ગૌતમ બુદ્ધ: કપિલવસ્તુના શાક્ય ગણરાજ્યના રાજકુમાર સિદ્ધાર્થ. બોધિગયા ખાતે જ્ઞાનપ્રાપ્તિ, સારનાથમાં પ્રથમ ઉપદેશ (ધર્મચક્ર પ્રવર્તન). ચાર આર્ય સત્ય (અષ્ટાંગિક માર્ગ).
- મહાવીર સ્વામી: જૈન ધર્મના ૨૪મા તીર્થંકર. પંચ મહાવ્રતો: અહિંસા, સત્ય, અસ્તેય, અપરિગ્રહ, બ્રહ્મચર્ય.""",
                            keyPoints = listOf("અહિંસા અને સદાચારનો સંદેશ", "ત્રિરત્ન અને અષ્ટાંગિક માર્ગ", "સમાજ સુધારણા")
                        )
                    )
                ),
                Chapter(
                    id = "std6_ss_ch6",
                    title = "પ્રકરણ ૬: આપણું ઘર પૃથ્વી (પૃથ્વીના આવરણો)",
                    topics = listOf(
                        Topic(
                            id = "std6_ss_ch6_t1",
                            name = "૧. મૃદાવરણ, જલાવરણ, વાતાવરણ અને જીવાવરણ",
                            content = """- મૃદાવરણ (Lithosphere): પૃથ્વીની માટી અને ખડકોનું ઘન આવરણ (૨૯% ભાગ).
- જલાવરણ (Hydrosphere): પૃથ્વી પરનું પાણી (૭૧% ભાગ - મહાસાગરો).
- વાતાવરણ (Atmosphere): પૃથ્વીની ચારેબાજુ વીંટળાયેલું હવાનું આવરણ.
- જીવાવરણ (Biosphere): સજીવોની સૃષ્ટિ.""",
                            keyPoints = listOf("ચાર મુખ્ય આવરણોનું સંતુલન", "ઓઝોન વાયુનું મહત્વ", "પર્યાવરણીય પ્રદૂષણ અટકાવવું")
                        )
                    )
                )
            ),
            quizzes = listOf(
                Quiz(
                    id = "std6_ss_quiz",
                    title = "ધોરણ ૬: સામાજિક વિજ્ઞાન કસોટી",
                    questions = listOf(
                        Question(
                            text = "ગુજરાતમાં સિંધુ ખીણની સભ્યતાનું પ્રાચીન બંદર કયું હતું?",
                            options = listOf("લોથલ", "ધોળાવીરા", "હડપ્પા", "મોહેં-જો-દડો"),
                            correctAnswerIndex = 0,
                            explanation = "લોથલ અમદાવાદ જિલ્લાના ધોળકા તાલુકામાં આવેલું વિશ્વનું પ્રાચીન ગોદીવાળું (Dockyard) બંદર હતું."
                        )
                    )
                )
            )
        )
    )
}
