package com.example.data.model

/**
 * Supplemental GSEB / GCERT Gujarati Medium Textbook Data
 * Completes missing core textbooks for Std 5, 6, 7, 8, and Std 9 (Gujarat Madhyamik).
 */
object GsebTextbookSupplementData {

    val std5ExtraSubjects = listOf(
        Subject(
            id = "std5_english",
            name = "અંગ્રેજી (English Marigold - Std 5)",
            iconName = "translate",
            colorHex = "#7C3AED",
            standard = "ધોરણ ૫",
            chapters = listOf(
                Chapter("std5_eng_u1", "Unit 1: What Is in This Unit? (Little Steps)", listOf(
                    Topic("std5_eng_u1_t1", "1. I Have a Little Shop & Rhymes", """• Poem: I have a little shop, these are all the things I stock: books and pictures, games and toys.
• Opposites: Big × Small, Tall × Short, Hot × Cold, Happy × Sad.""", listOf("Rhyming words & vocabulary", "Daily life objects in English", "Simple Present verbs"))
                )),
                Chapter("std5_eng_u2", "Unit 2: Umbrella Are Colorful", listOf(
                    Topic("std5_eng_u2_t1", "1. Colors, Shapes & Prepositions (In, On, Under)", """• Prepositions: 'In' (અંદર), 'On' (ઉપર), 'Under' (નીચે), 'Near' (નજીક).
• Example: The cat is under the table. The book is on the desk.""", listOf("Preposition usage in sentences", "Color & rainbow vocabulary", "Singular & Plural nouns"))
                )),
                Chapter("std5_eng_u3", "Unit 3: Travel Time & Helping Hands", listOf(
                    Topic("std5_eng_u3_t1", "1. Our Helpers & Action Words", """• Helpers: Doctor, Teacher, Postman, Farmer, Tailor, Cobbler, Carpenter.
• Action words: Reading, Writing, Playing, Jumping, Singing.""", listOf("Community helpers names", "Present Continuous (-ing) actions", "Days of the week"))
                ))
            ),
            quizzes = listOf(
                Quiz("std5_eng_quiz", "ધોરણ ૫ અંગ્રેજી પાઠ્યપુસ્તક કસોટી", listOf(
                    Question("Who mends our shoes?", listOf("Cobbler", "Tailor", "Carpenter", "Postman"), 0, "A cobbler mends shoes (મોચી બૂટ-ચંપલ સાંધે છે)."),
                    Question("What is the opposite of 'Happy'?", listOf("Sad", "Tall", "Big", "Fast"), 0, "Happy × Sad (ખુશ × દુઃખી).")
                ))
            )
        ),
        Subject(
            id = "std5_hindi",
            name = "હિન્દી (Hindi - Std 5)",
            iconName = "record_voice_over",
            colorHex = "#2563EB",
            standard = "ધોરણ ૫",
            chapters = listOf(
                Chapter("std5_hin_ch1", "पाठ १: यातायात (चित्रपाठ)", listOf(
                    Topic("std5_hin_ch1_t1", "१. यातायात के साधन और नियम", """• स्थल मार्ग: साइकिल, बस, रेलगाड़ी। जल मार्ग: नाव, जहाज। वायु मार्ग: हवाई जहाज, हेलीकॉप्टर।
• ट्रैफिक सिग्नल: लाल (रुकें), पीला (तैयार रहें), हरा (आगे बढ़ें)।""", listOf("तीन मार्ग के वाहन", "सड़क सुरक्षा नियम", "फूलों के नाम हिंदी में"))
                )),
                Chapter("std5_hin_ch2", "पाठ २: गिनती २१ से ५०", listOf(
                    Topic("std5_hin_ch2_t1", "१. हिन्दी शब्दों में गिनती", """• २१ (इक्कीस), २५ (पच्चीस), ३० (तीस), ३५ (पैंतीस), ४० (चालीस), ४५ (पैंतालीस), ५० (पचास)।""", listOf("२१ से ५० हिंदी अंक और शब्द", "वचन परिवर्तन", "सही उच्चारण"))
                )),
                Chapter("std5_hin_ch3", "पाठ ३: नन्हा मुन्ना राही हूँ", listOf(
                    Topic("std5_hin_ch3_t1", "१. देशभक्ति गीत (शकील बदायूंनी)", """• नन्हा मुन्ना राही हूँ, देश का सिपाही हूँ, बोलो मेरे संग जय हिंद!
• सीख: देश की रक्षा करना, आगे बढ़ते रहना और शांति फैलाना।""", listOf("देशभक्ति की भावना", "विपरीत शब्द: आगे × पीछे, सुख × दुख"))
                ))
            ),
            quizzes = listOf(
                Quiz("std5_hin_quiz", "ધોરણ ૫ હિન્દી પાઠ્યપુસ્તક કસોટી", listOf(
                    Question("ट्रैफिक सिग्नल में कौन-सा रंग रुकने का संकेत देता है?", listOf("लाल", "हरा", "पीला", "नीला"), 0, "लाल बत्ती (Red Light) रुकने का संकेत देती है।")
                ))
            )
        )
    )

    val std6ExtraSubjects = listOf(
        Subject(
            id = "std6_gujarati",
            name = "ગુજરાતી (પ્રથમ ભાષા - Std 6)",
            iconName = "menu_book",
            colorHex = "#E11D48",
            standard = "ધોરણ ૬",
            chapters = listOf(
                Chapter("std6_guj_ch1", "પાઠ ૧: રેલવે સ્ટેશન & હિંદમાતાને સંબોધન", listOf(
                    Topic("std6_guj_ch1_t1", "૧. કવિ કાન્ત (મણિશંકર ભટ્ટ) નું પ્રાર્થનાગીત", """• 'ઓ હિંદ દેવભૂમિ, સંતાન સૌ તમારાં' — કવિ કાન્ત.
• ભાવ: ભારતમાતાનાં સૌ સંતાનો ભલે અલગ ધર્મ કે ભાષા પાળતાં હોય, પણ સૌ સમાન છે અને એકબીજાને પ્રેમથી મદદ કરે.""", listOf("કવિ કાન્તનો પરિચય", "સર્વધર્મ સમભાવ", "વિરોધી અને સમાનાર્થી શબ્દો"))
                )),
                Chapter("std6_guj_ch2", "પાઠ ૩: દ્વિદલ (ડૉ. આઈ. કે. વીજળીવાળા)", listOf(
                    Topic("std6_guj_ch2_t1", "૧. મૂર્તિ અને સ્વમૂલ્યાંકન (બે બોધકથાઓ)", """• પ્રથમ વાર્તા 'મૂર્તિ': શિલ્પી પોતાના કામમાં ભગવાનને ખુશ કરવા પૂરી નિષ્ઠાથી મૂર્તિ કોતરે છે, કારણ કે ભગવાન તો બધું જુએ છે!
• બીજી વાર્તા 'સ્વમૂલ્યાંકન': યુવક ફોન દ્વારા પોતાના જ કામની ગુણવત્તા તપાસે છે.""", listOf("કામમાં નિષ્ઠા અને ઈમાનદારી", "સ્વમૂલ્યાંકનનું મહત્વ"))
                ))
            ),
            quizzes = listOf(
                Quiz("std6_guj_quiz", "ધોરણ ૬ ગુજરાતી પાઠ્યપુસ્તક કસોટી", listOf(
                    Question("'હિંદમાતાને સંબોધન' કાવ્યના કવિ કોણ છે?", listOf("કવિ કાન્ત", "નરસિંહ મહેતા", "દલપતરામ", "ઉમાશંકર જોશી"), 0, "મણિશંકર રત્નજી ભટ્ટ 'કાન્ત' આ કાવ્યના રચયિતા છે.")
                ))
            )
        ),
        Subject(
            id = "std6_english",
            name = "અંગ્રેજી (English - Std 6)",
            iconName = "translate",
            colorHex = "#7C3AED",
            standard = "ધોરણ ૬",
            chapters = listOf(
                Chapter("std6_eng_u1", "Unit 1: Where Were You?", listOf(
                    Topic("std6_eng_u1_t1", "1. Past Tense (Was / Were) & Birbal's Wit", """• 'Was' is used with I, He, She, It; 'Were' is used with We, You, They.
• Example: Yesterday I was at school. They were in the garden.""", listOf("Was / Were usage", "Simple Past action verbs", "Wh- questions (Where, When, Who)"))
                )),
                Chapter("std6_eng_u2", "Unit 2: Two Boats & A Ship of Desert", listOf(
                    Topic("std6_eng_u2_t1", "1. The Camel - Ship of the Desert", """• Camel can live without water for days and has padded feet to walk easily on hot desert sand.
• Comparison: Degrees of comparison (fast - faster - fastest).""", listOf("Adaptations of Camel", "Degrees of comparison", "Antonyms & Synonyms"))
                ))
            ),
            quizzes = listOf(
                Quiz("std6_eng_quiz", "ધોરણ ૬ અંગ્રેજી કસોટી", listOf(
                    Question("Which animal is called the 'Ship of the Desert'?", listOf("Camel", "Horse", "Lion", "Elephant"), 0, "The camel is called the Ship of the Desert.")
                ))
            )
        ),
        Subject(
            id = "std6_sanskrit",
            name = "સંસ્કૃત (Sanskrit - Std 6)",
            iconName = "auto_stories",
            colorHex = "#CA8A04",
            standard = "ધોરણ ૬",
            chapters = listOf(
                Chapter("std6_sans_ch1", "પાઠ ૧: વંદના & ચિત્રપદાનિ ૧-૪", listOf(
                    Topic("std6_sans_ch1_t1", "૧. ગુરુવંદના અને સંસ્કૃત શબ્દભંડોળ", """• ગુરુર્બ્રહ્મા ગુરુર્વિષ્ણુઃ ગુરુર્દેવો મહેશ્વરઃ।
• વક્રતુંડ મહાકાય સૂર્યકોટિ સમપ્રભ।
• ચિત્રપદાનિ: વૃષભઃ (બળદ), ગર્દભઃ (ગધેડો), મયૂરઃ (મોર), ઉત્પીઠિકા (ટેબલ), ઘટી (ઘડિયાળ).""", listOf("સંસ્કૃત શ્લોક ગાન", "પુલ્લિંગ, સ્ત્રીલિંગ અને નપુંસકલિંગ શબ્દો"))
                )),
                Chapter("std6_sans_ch2", "પાઠ ૨: આકાશઃ પતતિ (આકાશ પડે છે)", listOf(
                    Topic("std6_sans_ch2_t1", "૧. સસલાની બીક અને સિંહની સમજદારી", """• પાંદડું પડવાથી ડરેલો શશકઃ (સસલું) કહે છે 'આકાશઃ પતતિ'. અંતે સિંહ સાચી વાત તપાસીને સત્ય સમજાવે છે.""", listOf("અફવા પર વિશ્વાસ ન કરવો", "ક્રિયાપદો: ધાવતિ (દોડે છે), વદતિ (બોલે છે)"))
                ))
            ),
            quizzes = listOf(
                Quiz("std6_sans_quiz", "ધોરણ ૬ સંસ્કૃત કસોટી", listOf(
                    Question("સંસ્કૃતમાં 'મોર' ને શું કહેવાય?", listOf("મયૂરઃ", "શુકઃ", "કાકઃ", "હંસઃ"), 0, "મયૂરઃ એટલે મોર.")
                ))
            )
        )
    )

    val std7ExtraSubjects = listOf(
        Subject(
            id = "std7_gujarati",
            name = "ગુજરાતી (પ્રથમ ભાષા - Std 7)",
            iconName = "menu_book",
            colorHex = "#E11D48",
            standard = "ધોરણ ૭",
            chapters = listOf(
                Chapter("std7_guj_ch1", "પાઠ ૧: મેળામાં & આજની ઘડી રળિયામણી", listOf(
                    Topic("std7_guj_ch1_t1", "૧. ભક્તિગીત: આજની ઘડી રળિયામણી (નરસિંહ મહેતા)", """• કવિ: નરસિંહ મહેતા. પ્રકાર: ભક્તિગીત.
• સાર: શ્રીકૃષ્ણ પધારવાના છે તે માટે સખીઓ લીલા વાંસના મંડપ અને આસોપાલવનાં તોરણ બાંધે છે, ગંગા-જમનાનાં નીરથી પગ ધોવાની તૈયારી કરે છે.""", listOf("શ્રીકૃષ્ણના આગમનનો ઉમંગ", "તળપદા શબ્દોના અર્થ"))
                )),
                Chapter("std7_guj_ch2", "પાઠ ૪: બે ખાનાનો પરિગ્રહ (મનુબહેન ગાંધી)", listOf(
                    Topic("std7_guj_ch2_t1", "૧. ગાંધીજીનો અપરિગ્રહ અને સાદગીનો પ્રસંગ", """• પટણાથી દિલ્હીની રેલમુસાફરીમાં મનુબહેને બે ખાનાનો ડબ્બો પસંદ કરતાં ગાંધીજીએ જરૂર કરતાં વધુ સગવડ વાપરવા બદલ પ્રેમથી ઠપકો આપ્યો અને સાદગી શીખવી.""", listOf("અપરિગ્રહનું મૂલ્ય", "જાહેર સંપત્તિનો વિવેકપૂર્ણ ઉપયોગ"))
                ))
            ),
            quizzes = listOf(
                Quiz("std7_guj_quiz", "ધોરણ ૭ ગુજરાતી કસોટી", listOf(
                    Question("'આજની ઘડી રળિયામણી' ભક્તિગીતના કવિ કોણ છે?", listOf("નરસિંહ મહેતા", "મીરાંબાઈ", "દયારામ", "પ્રેમાનંદ"), 0, "આ પદ આદિકવિ નરસિંહ મહેતાનું છે.")
                ))
            )
        ),
        Subject(
            id = "std7_english",
            name = "અંગ્રેજી (English - Std 7)",
            iconName = "translate",
            colorHex = "#7C3AED",
            standard = "ધોરણ ૭",
            chapters = listOf(
                Chapter("std7_eng_u1", "Unit 1: Vini's Smile & How Many Did You?", listOf(
                    Topic("std7_eng_u1_t1", "1. Gopal's Cleverness (7 at One Blow)", """• Tejaswini rode a magical bicycle and noticed garbage and clean rivers.
• Grammar: Simple Past Tense (V2) & Question formation with 'Did'.""", listOf("Irregular past verbs (go-went, see-saw, fly-flew)", "Did + V1 rule"))
                )),
                Chapter("std7_eng_u2", "Unit 2: Yes, You Can!", listOf(
                    Topic("std7_eng_u2_t1", "1. Modal Auxiliary 'Can / Cannot'", """• Expressing ability: I can swim fast. Birds can fly. Fish cannot walk.""", listOf("Use of Can/Could", "Positive & Negative sentences"))
                ))
            ),
            quizzes = listOf(
                Quiz("std7_eng_quiz", "ધોરણ ૭ અંગ્રેજી કસોટી", listOf(
                    Question("What is the past tense (V2) of 'Fly'?", listOf("Flew", "Flyed", "Flown", "Flying"), 0, "Fly - Flew - Flown.")
                ))
            )
        ),
        Subject(
            id = "std7_sanskrit",
            name = "સંસ્કૃત (Sanskrit - Std 7)",
            iconName = "auto_stories",
            colorHex = "#CA8A04",
            standard = "ધોરણ ૭",
            chapters = listOf(
                Chapter("std7_sans_ch1", "પાઠ ૧: વંદના & પ્રહેલિકાઃ", listOf(
                    Topic("std7_sans_ch1_t1", "૧. સુભાષિતો અને પ્રહેલિકાઓ", """• યા દેવી સર્વભૂતેષુ વિદ્યારૂપેણ સંસ્થિતા। નમસ્તસ્યૈ નમસ્તસ્યૈ નમસ્તસ્યૈ નમો નમઃ॥
• પૃથિવ્યાં ત્રીણિ રત્નાનિ જલમન્નં સુભાષિતમ્।""", listOf("પૃથ્વી પરનાં ત્રણ રત્નો: જળ, અન્ન અને સુભાષિત", "સંસ્કૃત સંખ્યા ૧ થી ૫૦"))
                ))
            ),
            quizzes = listOf(
                Quiz("std7_sans_quiz", "ધોરણ ૭ સંસ્કૃત કસોટી", listOf(
                    Question("સુભાષિત મુજબ પૃથ્વી પર સાચાં ત્રણ રત્નો કયાં છે?", listOf("જળ, અન્ન અને સુભાષિત", "હીરા, મોતી, માણેક", "સોનું, ચાંદી, તાંબું", "ધન, બળ, સત્તા"), 0, "જલમન્નં સુભાષિતમ્ — જળ, અન્ન અને સુભાષિત એ ત્રણ રત્નો છે.")
                ))
            )
        )
    )

    val std8ExtraSubjects = listOf(
        Subject(
            id = "std8_social_science",
            name = "સામાજિક વિજ્ઞાન (Social Science - Std 8)",
            iconName = "public",
            colorHex = "#D97706",
            standard = "ધોરણ ૮",
            chapters = listOf(
                Chapter("std8_soc_ch1", "પ્રકરણ ૧: ભારતમાં યુરોપિયનો અને અંગ્રેજી શાસનની સ્થાપના", listOf(
                    Topic("std8_soc_ch1_t1", "૧. વાસ્કો-દ-ગામા, પ્લાસીનું યુદ્ધ (૧૭૫૭) અને બક્સરનું યુદ્ધ (૧૭૬૪)", """• ઈ.સ. ૧૪૯૮ માં પોર્ટુગીઝ નાવિક વાસ્કો-દ-ગામાએ ભારત આવવાનો જળમાર્ગ શોધ્યો (કાલિકટ બંદર).
• પ્લાસીનું યુદ્ધ (૨૩ જૂન ૧૭૫૭): સિરાજ-ઉદ્-દૌલા અને અંગ્રેજો (રોબર્ટ ક્લાઇવ) વચ્ચે; મીર જાફરના વિશ્વાસઘાતથી અંગ્રેજોની જીત.
• બક્સરનું યુદ્ધ (૧૭૬૪): બંગાળ, અવધ અને મુઘલ સેના સામે અંગ્રેજોનો વિજય અને દિવાની સત્તા પ્રાપ્ત થઈ.""", listOf("૧૪૯૮: વાસ્કો-દ-ગામા ભારત આવ્યો", "૧૭૫૭: પ્લાસીનું યુદ્ધ", "૧૭૬૪: બક્સરનું યુદ્ધ અને દિવાની સત્તા"))
                )),
                Chapter("std8_soc_ch4", "પ્રકરણ ૪: અંગ્રેજ સમયનાં શહેરો, ગૃહઉદ્યોગો અને ૧૮૫૭ નો સ્વાતંત્ર્ય સંગ્રામ", listOf(
                    Topic("std8_soc_ch4_t1", "૧. ૧૮૫૭ નો સંગ્રામ: મંગળ પાંડે, ઝાંસીની રાણી લક્ષ્મીબાઈ, તાત્યા ટોપે", """• તાત્કાલિક કારણ: એનફિલ્ડ રાઇફલની ચરબીવાળી કારતૂસ.
• પ્રથમ શહીદ: મંગળ પાંડે (બેરકપુર છાવણી).
• મુખ્ય નેતાઓ: બહાદુરશાહ ઝફર (દિલ્હી), નાનાસાહેબ પેશ્વા (કાનપુર), રાણી લક્ષ્મીબાઈ (ઝાંસી), કુંવરસિંહ (બિહાર).""", listOf("૧૮૫૭ ના સંગ્રામના પ્રથમ શહીદ મંગળ પાંડે", "રાણી લક્ષ્મીબાઈની વીરતા", "૧૮૫૮ થી રાણી વિક્ટોરિયાનું સીધું શાસન"))
                )),
                Chapter("std8_soc_ch9", "પ્રકરણ ૯: સંસાધન, કૃષિ અને ભારતીય બંધારણ", listOf(
                    Topic("std8_soc_ch9_t1", "૧. ભારતીય બંધારણના મૂળભૂત અધિકારો અને ફરજો", listOf(
                        "સમાનતા, સ્વતંત્રતા, શોષણ સામે રક્ષણ, ધાર્મિક સ્વતંત્રતા, સાંસ્કૃતિક-શૈક્ષણિક અને બંધારણીય ઇલાજોનો અધિકાર.",
                        "ડૉ. બાબાસાહેબ આંબેડકર બંધારણની મુસદ્દા સમિતિના અધ્યક્ષ હતા."
                    ).joinToString("\n"), listOf("૬ મૂળભૂત અધિકારો", "ડૉ. આંબેડકર: મુસદ્દા સમિતિના અધ્યક્ષ", "૨૬ જાન્યુઆરી ૧૯૫૦: બંધારણ અમલ"))
                ))
            ),
            quizzes = listOf(
                Quiz("std8_soc_quiz", "ધોરણ ૮ સામાજિક વિજ્ઞાન પાઠ્યપુસ્તક કસોટી", listOf(
                    Question("ઈ.સ. ૧૪૯૮ માં ભારત આવવાનો જળમાર્ગ કોણે શોધ્યો?", listOf("વાસ્કો-દ-ગામા", "કોલંબસ", "મેગેલન", "રોબર્ટ ક્લાઇવ"), 0, "પોર્ટુગીઝ નાવિક વાસ્કો-દ-ગામા ૧૪૯૮ માં કાલિકટ બંદરે આવ્યો."),
                    Question("૧૮૫૭ ના સ્વાતંત્ર્ય સંગ્રામના પ્રથમ શહીદ કોણ હતા?", listOf("મંગળ પાંડે", "તાત્યા ટોપે", "કુંવરસિંહ", "નાનાસાહેબ"), 0, "બેરકપુર છાવણીના મંગળ પાંડે પ્રથમ શહીદ હતા.")
                ))
            )
        ),
        Subject(
            id = "std8_gujarati",
            name = "ગુજરાતી (પ્રથમ ભાષા - Std 8)",
            iconName = "menu_book",
            colorHex = "#E11D48",
            standard = "ધોરણ ૮",
            chapters = listOf(
                Chapter("std8_guj_ch1", "પાઠ ૧: બજારમાં & એક જ દે ચિનગારી", listOf(
                    Topic("std8_guj_ch1_t1", "૧. પ્રાર્થનાકાવ્ય: એક જ દે ચિનગારી (હરિહર ભટ્ટ)", """• કવિ: હરિહર પ્રાણશંકર ભટ્ટ.
• સાર: હે મહાનલ! હું આપની પાસે મોટી સંપત્તિ નહીં, પણ માત્ર જ્ઞાનની એક જ ચિનગારી માંગું છું જે મારા જીવનને પ્રકાશિત કરે.""", listOf("મહાનલ = પરમાત્મા (અગ્નિ સ્વરૂપ)", "ચકમક લોઢું ઘસતાં ઘસતાં જીવન ખર્ચાઈ જવું", "અલંકાર અને છંદ પરિચય"))
                )),
                Chapter("std8_guj_ch2", "પાઠ ૩: જુમો ભિસ્તી (ધૂમકેતુ)", listOf(
                    Topic("std8_guj_ch2_t1", "૧. જુમો અને પાડા 'વેણું' નો નિઃસ્વાર્થ પ્રેમ", """• લેખક: ગૌરીશંકર જોશી 'ધૂમકેતુ'.
• સાર: જુમા ભિસ્તીનો પોતાના પાડા વેણું પ્રત્યેનો અતૂટ પ્રેમ. રેલવે પાટામાં વેણુંનો પગ ફસાતા જુમો પણ તેની સાથે પ્રાણ આપવા તૈયાર થાય છે, પણ સમજુ વેણું શિંગડેથી જુમાને દૂર ધકેલી પોતાનો જીવ બલિદાન આપે છે.""", listOf("પશુ અને માનવ વચ્ચેની અનોખી મૈત્રી", "તળપદા શબ્દો અને રૂઢિપ્રયોગો"))
                ))
            ),
            quizzes = listOf(
                Quiz("std8_guj_quiz", "ધોરણ ૮ ગુજરાતી પાઠ્યપુસ્તક કસોટી", listOf(
                    Question("'જુમો ભિસ્તી' વાર્તાના લેખક કોણ છે?", listOf("ધૂમકેતુ", "ઝવેરચંદ મેઘાણી", "પન્નાલાલ પટેલ", "ઈશ્વર પેટલીકર"), 0, "ગૌરીશંકર જોશી 'ધૂમકેતુ' આ વાર્તાના લેખક છે.")
                ))
            )
        ),
        Subject(
            id = "std8_english",
            name = "અંગ્રેજી (English - Std 8)",
            iconName = "translate",
            colorHex = "#7C3AED",
            standard = "ધોરણ ૮",
            chapters = listOf(
                Chapter("std8_eng_u1", "Unit 1: Q For Question (Sunita Williams)", listOf(
                    Topic("std8_eng_u1_t1", "1. Interview with Astronaut Sunita Williams & Wh-Questions", """• Sunita Williams completed graduation from Florida Institute of Technology and spent 195 days in space (record at that time).
• Grammar: Framing Wh-questions using Who, What, Where, When, Why, How many.""", listOf("NASA Astronaut Sunita Williams", "Kalpana Chawla as her inspiration", "Question tags and Wh-words"))
                )),
                Chapter("std8_eng_u2", "Unit 2: You Love English, Don't You? (Tansen)", listOf(
                    Topic("std8_eng_u2_t1", "1. Akbar, Tansen & Sant Haridas", """• Tansen was one of the nine gems in Akbar's court. When Akbar asked Tansen to sing Raga Deepak, his daughter Saraswati and Rupvati sang Raga Megh to save him.
• Sant Haridas sang for the Almighty, not for kings.""", listOf("Raga Deepak & Raga Megh", "Question Tags: positive statement -> negative tag"))
                ))
            ),
            quizzes = listOf(
                Quiz("std8_eng_quiz", "ધોરણ ૮ અંગ્રેજી પાઠ્યપુસ્તક કસોટી", listOf(
                    Question("Who was Tansen's music guru?", listOf("Sant Haridas", "Birbal", "King Akbar", "Baiju Bawra"), 0, "Sant Haridas was Tansen's guru who lived in Vrindavan.")
                ))
            )
        ),
        Subject(
            id = "std8_sanskrit",
            name = "સંસ્કૃત (Sanskrit - Std 8)",
            iconName = "auto_stories",
            colorHex = "#CA8A04",
            standard = "ધોરણ ૮",
            chapters = listOf(
                Chapter("std8_sans_ch1", "પાઠ ૧: ચિત્રપદાનિ & ખેલ મહોત્સવઃ", listOf(
                    Topic("std8_sans_ch1_t1", "૧. સર્વનામ (એષઃ, સા, તત્) અને વિવેકાનંદ વિદ્યાલયનો ખેલ મહોત્સવ", """• એષઃ / સઃ (પુલ્લિંગ), એષા / સા (સ્ત્રીલિંગ), એતત્ / તત્ (નપુંસકલિંગ).
• રમતો: ધાવનસ્પર્ધા (દોડ), ગોલક્ષેપકસ્પર્ધા (ગોળાફેંક), દીર્ઘલંઘનમ્ (લાંબી કૂદ).""", listOf("સર્વનામના રૂપો", "સંસ્કૃત વાક્ય રચના"))
                ))
            ),
            quizzes = listOf(
                Quiz("std8_sans_quiz", "ધોરણ ૮ સંસ્કૃત કસોટી", listOf(
                    Question("'દીર્ઘલંઘનમ્' નો ગુજરાતી અર્થ શું થાય?", listOf("લાંબી કૂદ", "ઊંચી કૂદ", "ગોળાફેંક", "દોડ"), 0, "દીર્ઘલંઘનમ્ એટલે લાંબી કૂદ (Long Jump).")
                ))
            )
        )
    )

    // ==========================================
    // ધોરણ ૯ માધ્યમિક (STD 9 MISSING CORE TEXTBOOKS)
    // ==========================================
    val std9ExtraSubjects = listOf(
        Subject(
            id = "std9_social_science",
            name = "સામાજિક વિજ્ઞાન (Social Science - Std 9)",
            iconName = "public",
            colorHex = "#D97706",
            standard = "ધોરણ ૯",
            chapters = listOf(
                Chapter("std9_soc_ch1", "પ્રકરણ ૧: ભારતમાં બ્રિટિશ સત્તાનો ઉદય", listOf(
                    Topic("std9_soc_ch1_t1", "૧. પ્લાસી, બક્સર, સહાયકારી યોજના અને ખાલસા નીતિ", """• વેલેસ્લીની સહાયકારી યોજના: પ્રથમ નિઝામ (હૈદરાબાદ) એ સ્વીકારી; મીઠા ઝેર સમાન યોજના.
• ડેલહાઉસીની ખાલસા નીતિ: અપુત્ર રાજાનું રાજ્ય ખાલસા કરવું (સતારા, ઝાંસી, નાગપુર).
• બ્રિટિશ શાસનની આર્થિક અને સામાજિક અસરો.""", listOf("વેલેસ્લીની સહાયકારી યોજના", "ડેલહાઉસીની ખાલસા નીતિ", "નિયામક ધારો (1773)"))
                )),
                Chapter("std9_soc_ch2", "પ્રકરણ ૨: પ્રથમ વિશ્વયુદ્ધ અને રશિયન ક્રાંતિ", listOf(
                    Topic("std9_soc_ch2_t1", "૧. પ્રથમ વિશ્વયુદ્ધ (1914-1918), વર્સેલ્સની સંધિ અને બોલ્શેવિક ક્રાંતિ (1917)", """• તાત્કાલિક કારણ: ઓસ્ટ્રિયાના રાજકુમાર આર્કડ્યુક ફર્ડિનાન્ડની 'બ્લેક હેન્ડ' સંસ્થા દ્વારા હત્યા (સરાજેવો).
• રશિયન ક્રાંતિ (૧૯૧૭): લેનિનનું નેતૃત્વ અને ઝારશાહીનો અંત.
• રાષ્ટ્રસંઘ (League of Nations) ની સ્થાપના (1920).""", listOf("૧ ઓગસ્ટ ૧૯૧૪: પ્રથમ વિશ્વયુદ્ધ શરૂ", "વર્સેલ્સની સંધિ (જૂન ૧૯૧૯)", "૧૯૧૭: લેનિન અને રશિયન ક્રાંતિ"))
                )),
                Chapter("std9_soc_ch4", "પ્રકરણ ૪: ભારતની રાષ્ટ્રીય ચળવળો", listOf(
                    Topic("std9_soc_ch4_t1", "૧. બંગભંગ, અસહકાર, દાંડીકૂચ અને 'હિંદ છોડો' (૧૯૪૨)", """• બંગભંગ આંદોલન (૧૯૦૫ - લોર્ડ કર્ઝન).
• જલિયાંવાલા બાગ હત્યાકાંડ (૧૩ એપ્રિલ ૧૯૧૯ - અમૃતસર, જનરલ ડાયર).
• દાંડીકૂચ (૧૨ માર્ચ ૧૯૩૦, સાબરમતી થી દાંડી - ૩૭૦ કિમી).
• આઝાદ હિંદ ફોજ (નેતાજી સુભાષચંદ્ર બોઝ - 'ચલો દિલ્હી').""", listOf("જલિયાંવાલા બાગ: ૧૩ એપ્રિલ ૧૯૧૯", "દાંડીકૂચ: ૧૨ માર્ચ થી ૬ એપ્રિલ ૧૯૩૦", "હિંદ છોડો: ૮ ઓગસ્ટ ૧૯૪૨"))
                )),
                Chapter("std9_soc_ch8", "પ્રકરણ ૮: ભારતના રાજ્યબંધારણનું ઘડતર અને લક્ષણો", listOf(
                    Topic("std9_soc_ch8_t1", "૧. બંધારણનું આમુખ અને મુખ્ય લાક્ષણિકતાઓ", """• બંધારણ સભાના અધ્યક્ષ: ડૉ. રાજેન્દ્ર પ્રસાદ. ખરડા સમિતિના અધ્યક્ષ: ડૉ. બી. આર. આંબેડકર.
• આમુખના આધારસ્તંભો: સાર્વભૌમ, સમાજવાદી, બિનસાંપ્રદાયિક (Secular), લોકશાહી, પ્રજાસત્તાક.""", listOf("૨૬ નવેમ્બર ૧૯૪૯: બંધારણ પસાર", "૨૬ જાન્યુઆરી ૧૯૫૦: અમલીકરણ", "આમુખ એ બંધારણનો આત્મા છે"))
                )),
                Chapter("std9_soc_ch13", "પ્રકરણ ૧૩: ભારત: સ્થાન, ભૂસ્તરીય રચના અને ભૂપૃષ્ઠ", listOf(
                    Topic("std9_soc_ch13_t1", "૧. કર્કવૃત્ત, પ્રમાણસમય રેખા (82.5° પૂ.) અને હિમાલય પર્વતશ્રેણી", """• ભારત ઉત્તર-પૂર્વ ગોળાર્ધમાં આવેલું છે. ૨૩.૫° ઉત્તર અક્ષાંશ (કર્કવૃત્ત) ભારતની મધ્યમાંથી (ગુજરાતમાંથી પણ) પસાર થાય છે.
• ભારતનો પ્રમાણસમય (IST) 82°30' પૂર્વ રેખાંશ (અલ્હાબાદ/મિર્ઝાપુર) પરથી ગણાય છે (GMT કરતાં ૫ કલાક ૩૦ મિનિટ આગળ).""", listOf("ભારત વિશ્વમાં વિસ્તારની દૃષ્ટિએ ૭મા ક્રમે", "હિમાલયની ૩ સમાંતર શ્રેણીઓ: બૃહદ હિમાલય, મધ્ય હિમાલય, શિવાલિક"))
                ))
            ),
            quizzes = listOf(
                Quiz("std9_soc_quiz", "ધોરણ ૯ સામાજિક વિજ્ઞાન માધ્યમિક કસોટી", listOf(
                    Question("ભારતમાં 'સહાયકારી યોજના' કોણે અમલમાં મૂકી હતી?", listOf("ગવર્નર જનરલ વેલેસ્લી", "લોર્ડ ડેલહાઉસી", "રોબર્ટ ક્લાઇવ", "વોરન હેસ્ટિંગ્સ"), 0, "લોર્ડ વેલેસ્લીએ સહાયકારી યોજના દાખલ કરી, જે સૌપ્રથમ હૈદરાબાદના નિઝામે સ્વીકારી."),
                    Question("જલિયાંવાલા બાગ હત્યાકાંડ ક્યારે થયો હતો?", listOf("૧૩ એપ્રિલ, ૧૯૧૯", "૧૨ માર્ચ, ૧૯૩૦", "૮ ઓગસ્ટ, ૧૯૪૨", "૧૬ ઓક્ટોબર, ૧૯૦૫"), 0, "૧૩ એપ્રિલ, ૧૯૧૯ (વૈશાખીના દિવસે) અમૃતસરના જલિયાંવાલા બાગમાં જનરલ ડાયરે ગોળીબાર કર્યો હતો.")
                ))
            )
        ),
        Subject(
            id = "std9_gujarati",
            name = "ગુજરાતી (પ્રથમ ભાષા - Std 9)",
            iconName = "menu_book",
            colorHex = "#E11D48",
            standard = "ધોરણ ૯",
            chapters = listOf(
                Chapter("std9_guj_ch1", "કાવ્ય ૧: સાંજ સમે શામળિયો (નરસિંહ મહેતા)", listOf(
                    Topic("std9_guj_ch1_t1", "૧. શ્રીકૃષ્ણના મોહક સ્વરૂપનું વર્ણન", """• કવિ: નરસિંહ મહેતા. સાહિત્ય પ્રકાર: પદ.
• વર્ણન: સાંજના સમયે ગાયોના ધણની આગળ મોરપિચ્છ ધારણ કરેલો શામળિયો (શ્રીકૃષ્ણ) પીળું પીતાંબર અને કુંડળ પહેરીને પાછો ફરી રહ્યો છે. તેનું રૂપ તારાઓ વચ્ચે ચંદ્ર જેવું અને સોનાના અલંકારોમાં જડેલા હીરા જેવું શોભે છે.""", listOf("કાનકુંડળ, પીતાંબર અને મોરમુગટનું વર્ણન", "તારામંડળમાં શશિયર (ચંદ્ર) ની ઉપમા"))
                )),
                Chapter("std9_guj_ch2", "પાઠ ૨: ચોરી અને પ્રાયશ્ચિત્ત (ગાંધીજી)", listOf(
                    Topic("std9_guj_ch2_t1", "૧. 'સત્યના પ્રયોગો' માંથી સત્ય અને અહિંસાનો પ્રસંગ", """• લેખક: મહાત્મા ગાંધી. પ્રકાર: આત્મકથા ખંડ.
• સાર: બીડી પીવાના શોખ માટે પૈસા ન મળતા મોહનદાસે માંસાહારી ભાઈના સોનાના કડામાંથી થોડું સોનું કાપી દેવું ચૂકવ્યું. પાછળથી અત્યંત પસ્તાવો થતાં પિતા કરમચંદ ગાંધીને ચિઠ્ઠી લખી નિખાલસ કબૂલાત કરી. પિતાના અશ્રુઓએ ગાંધીજીને અહિંસાનો પ્રથમ પાઠ ભણાવ્યો.""", listOf("નિખાલસ કબૂલાત અને અહિંસા", "કદી ચોરી ન કરવાની પ્રતિજ્ઞા"))
                )),
                Chapter("std9_guj_ch3", "કાવ્ય ૩: પછે શામળિયોજી બોલિયા (પ્રેમાનંદ)", listOf(
                    Topic("std9_guj_ch3_t1", "૧. 'સુદામાચરિત' આખ્યાનમાંથી કૃષ્ણ-સુદામા મૈત્રી", """• કવિ: મહાકવિ પ્રેમાનંદ. પ્રકાર: આખ્યાનખંડ.
• સાંદીપનિ ઋષિના આશ્રમમાં શ્રીકૃષ્ણ અને સુદામાની બાળપણની મૈત્રી તથા લાકડાં લાવતી વખતે વરસાદમાં ભીંજાયાની સ્મૃતિ.""", listOf("ગુરુ સાંદીપનિનો આશ્રમ", "સુદામાએ સંતાડેલા ચણા"))
                ))
            ),
            quizzes = listOf(
                Quiz("std9_guj_quiz", "ધોરણ ૯ ગુજરાતી માધ્યમિક કસોટી", listOf(
                    Question("'ચોરી અને પ્રાયશ્ચિત્ત' પાઠ ગાંધીજીના કયા પુસ્તકમાંથી લેવામાં આવ્યો છે?", listOf("સત્યના પ્રયોગો", "હિંદ સ્વરાજ", "દક્ષિણ આફ્રિકાનો ઇતિહાસ", "મંગળ પ્રભાત"), 0, "આ આત્મકથાખંડ ગાંધીજીની આત્મકથા 'સત્યના પ્રયોગો' માંથી લેવામાં આવ્યો છે."),
                    Question("શ્રીકૃષ્ણ અને સુદામા કયા ઋષિના આશ્રમમાં સાથે ભણતા હતા?", listOf("સાંદીપનિ ઋષિ", "વશિષ્ઠ ઋષિ", "વિશ્વામિત્ર ઋષિ", "વાલ્મીકિ ઋષિ"), 0, "બંને ઉજ્જૈનમાં સાંદીપનિ ઋષિના આશ્રમમાં અભ્યાસ કરતા હતા.")
                ))
            )
        ),
        Subject(
            id = "std9_english",
            name = "અંગ્રેજી (English SL - Std 9)",
            iconName = "translate",
            colorHex = "#7C3AED",
            standard = "ધોરણ ૯",
            chapters = listOf(
                Chapter("std9_eng_u1", "Unit 1: Cheetah's Tears", listOf(
                    Topic("std9_eng_u1_t1", "1. Edie the Lazy Hunter & Wise Old Shanno", """• Edie, a lazy Zulu hunter, stole two cheetah cubs so they would hunt for him.
• The mother cheetah cried all night until dark stains formed under her eyes. Wise old Shanno punished Edie and returned the cubs.""", listOf("Moral: Never take shortcuts by stealing", "Why cheetahs have black tear-lines under eyes", "Vocabulary: envy, wicked, cub, tribe"))
                )),
                Chapter("std9_eng_u2", "Unit 2: Dental Health", listOf(
                    Topic("std9_eng_u2_t1", "1. Sonia's Visit to Dr. Bansidhar Sharma", """• Enamel is the hardest part of our body; tooth decay occurs due to bacteria acting on leftover food particles.
• Correct way to brush: move the brush upwards and downwards gently twice a day.""", listOf("Three layers of teeth: Enamel, Dentin, Pulp", "Deciduous (milk) teeth = 20, Permanent = 32"))
                )),
                Chapter("std9_eng_u3", "Unit 3: Mohan and His Veena", listOf(
                    Topic("std9_eng_u3_t1", "1. Pandit Vishwa Mohan Bhatt & Mohan Veena", """• Pandit Vishwa Mohan Bhatt modified the Western guitar by adding strings to create the Indian classical 'Mohan Veena' and won the Grammy Award in 1993.""", listOf("Grammy Award Winner (1993)", "Dedication & Riyaaz (practice)"))
                ))
            ),
            quizzes = listOf(
                Quiz("std9_eng_quiz", "ધોરણ ૯ અંગ્રેજી માધ્યમિક કસોટી", listOf(
                    Question("Who won the Grammy Award in 1993 for creating the Mohan Veena?", listOf("Pandit Vishwa Mohan Bhatt", "Pandit Ravi Shankar", "Ustad Zakir Hussain", "Hariprasad Chaurasia"), 0, "Pandit Vishwa Mohan Bhatt invented Mohan Veena and won the Grammy Award in 1993.")
                ))
            )
        ),
        Subject(
            id = "std9_sanskrit",
            name = "સંસ્કૃત (Sanskrit - Std 9)",
            iconName = "auto_stories",
            colorHex = "#CA8A04",
            standard = "ધોરણ ૯",
            chapters = listOf(
                Chapter("std9_sans_ch1", "પાઠ ૧: સમર્ચનમ્ (પૂજન/અર્ચન)", listOf(
                    Topic("std9_sans_ch1_t1", "૧. વેદમંત્રો અને લૌકિક શ્લોકો", """• 'અગ્નિમીળે પુરોહિતં યજ્ઞસ્ય દેવમૃત્વિજમ્' (ઋગ્વેદ).
• 'અગ્ને વ્રતપતે વ્રતં ચરિષ્યામિ તચ્છકેયં તન્મે રાધ્યતામ્' (યજુર્વેદ).
• 'સંગચ્છધ્વં સંવદધ્વં સં વો મનાંસિ જાનતામ્' — સૌ સાથે મળીને ચાલો અને પ્રેમથી બોલો.""", listOf("વૈદિક મંત્રોનો સાર", "વિશ્વબંધુત્વ અને સત્યનો સંદેશ"))
                )),
                Chapter("std9_sans_ch2", "પાઠ ૨: કુલસ્ય આચારઃ (કુળની પરંપરા)", listOf(
                    Topic("std9_sans_ch2_t1", "૧. ચાતક શિશુ અને માતાનો સંવાદ", """• તરસ્યા ચાતકનું બચ્ચું વરસાદનું જ પાણી પીવાની પોતાની કુળપરંપરા જાળવી રાખવા તળાવનું પાણી પીતું નથી અને અંતે વરસાદ વરસે છે.""", listOf("કુળની પરંપરા અને સંસ્કારનું રક્ષણ", "પંચતંત્ર અને હિતોપદેશ શૈલીની વાર્તા"))
                ))
            ),
            quizzes = listOf(
                Quiz("std9_sans_quiz", "ધોરણ ૯ સંસ્કૃત માધ્યમિક કસોટી", listOf(
                    Question("ચાતક પક્ષી હંમેશા કયું પાણી પીવે છે?", listOf("વરસાદનું (મેઘજળ)", "તળાવનું", "નદીનું", "કૂવાનું"), 0, "ચાતક કુળની પરંપરા મુજબ માત્ર વરસાદનું જ પાણી પીવે છે.")
                ))
            )
        )
    )
}
