package com.example.data.model

/**
 * Official Gujarat State School Textbook Board (GCERT / GSEB)
 * Textbook-Verified Swadhyay & Exam Question Bank (Std 1 to 12).
 *
 * All questions here strictly map to the official chapters present in:
 * Std1To3Data, Std4To6Data, Std7To9Data, Std10Data, GsebTextbookSupplementData, and Std11To12Data.
 */
object TextbookQuestionBank {

    private data class BankEntry(
        val normStd: String,
        val subjectCategory: String,
        val chapter: String,
        val type: QuestionType,
        val questionText: String,
        val options: List<String> = emptyList(),
        val correctAnswer: String,
        val marks: Int = 1,
        val difficulty: DifficultyLevel = DifficultyLevel.NORMAL,
        val explanation: String = ""
    )

    private val entries: List<BankEntry> by lazy {
        listOf(
            // =========================================================
            // ધોરણ ૧ (STD 1 - કલરવ, ગણિત ગમ્મત, અંગ્રેજી ફન)
            // =========================================================
            BankEntry("1", "math", "પ્રકરણ ૧: આકારો અને જગ્યા", QuestionType.MCQ,
                "દડાનો આકાર કેવો હોય છે?", listOf("ગોળ", "ચોરસ", "ત્રિકોણ", "લંબચોરસ"), "ગોળ", 1, DifficultyLevel.EASY),
            BankEntry("1", "math", "પ્રકરણ ૨: ૧ થી ૯ સુધીની સંખ્યાઓ", QuestionType.MCQ,
                "પાંચ (૫) પછી તરત કઈ સંખ્યા આવે છે?", listOf("૬", "૪", "૭", "૩"), "૬", 1, DifficultyLevel.EASY),
            BankEntry("1", "math", "પ્રકરણ ૩: સરવાળા (૧ થી ૯)", QuestionType.FILL_BLANK,
                "૪ + ૩ = ............... થાય.", emptyList(), "૭", 1, DifficultyLevel.EASY),
            BankEntry("1", "math", "પ્રકરણ ૪: બાદબાકી", QuestionType.FILL_BLANK,
                "૮ - ૩ = ............... થાય.", emptyList(), "૫", 1, DifficultyLevel.EASY),
            BankEntry("1", "math", "પ્રકરણ ૫: ૧૦ થી ૨૦ સુધીની સંખ્યાઓ", QuestionType.SHORT_ANSWER,
                "૧ દશક અને ૪ એકમ એટલે કઈ સંખ્યા બને? ગણતરી દર્શાવો.", emptyList(), "૧૦ + ૪ = ૧૪", 2, DifficultyLevel.NORMAL),
            BankEntry("1", "math", "પ્રકરણ ૧૧: નાણું (Coins & Notes)", QuestionType.LONG_CALCULATION,
                "જો ૧ પેન્સિલની કિંમત ૫ રૂપિયા અને ૧ રબરની કિંમત ૩ રૂપિયા હોય, તો બંનેના કુલ કેટલા રૂપિયા થાય?", emptyList(), "૫ + ૩ = ૮ રૂપિયા", 3, DifficultyLevel.NORMAL),

            BankEntry("1", "gujarati", "પ્રકરણ ૧: શાળા તત્પરતા - ૧ (ચાંદો સૂરજ રમતા'તા)", QuestionType.MCQ,
                "બિલ્લી કોના પર સવાર થઈને દિલ્હી ગઈ હતી?", listOf("ગાડી", "ઘોડો", "બસ", "હાથી"), "ગાડી", 1, DifficultyLevel.EASY),
            BankEntry("1", "gujarati", "પ્રકરણ ૩: અજબ જેવી વાત છે", QuestionType.FILL_BLANK,
                "નાની મારી આંખ, એ જોતી ...............!", emptyList(), "કાંક કાંક", 1, DifficultyLevel.EASY),
            BankEntry("1", "gujarati", "પ્રકરણ ૫: અમે સૌ", QuestionType.SHORT_ANSWER,
                "'ગ', 'મ', 'ન', 'જ' મૂળાક્ષરોથી શરૂ થતા બે-બે શબ્દો લખો.", emptyList(), "ગ: ગણપતિ, ગાય; મ: મગર, માછલી; ન: નળ, નગારું; જ: જગ, જલેબી", 2, DifficultyLevel.NORMAL),
            BankEntry("1", "gujarati", "પ્રકરણ ૮: હું તો મોટો થઈશ", QuestionType.LONG_CALCULATION,
                "લાડુ કોણ બનાવે, કપડાં કોણ સીવે અને વાળ કોણ કાપે તે દરેકનું નામ લખો.", emptyList(), "લાડુ કંદોઈ બનાવે, કપડાં દરજી સીવે અને વાળ વાળંદ કાપે.", 3, DifficultyLevel.NORMAL),

            BankEntry("1", "english", "Unit 1: Alphabet A to Z", QuestionType.MCQ,
                "Which letter comes just after 'G' in English Alphabet?", listOf("H", "F", "I", "J"), "H", 1, DifficultyLevel.EASY),
            BankEntry("1", "english", "Unit 2: Fruits & Colors", QuestionType.FILL_BLANK,
                "The color of a ripe banana is ...............", emptyList(), "Yellow", 1, DifficultyLevel.EASY),
            BankEntry("1", "english", "Unit 3: Numbers 1 to 10", QuestionType.SHORT_ANSWER,
                "Write English spelling for numbers: 3, 5, 7, 9.", emptyList(), "Three, Five, Seven, Nine", 2, DifficultyLevel.NORMAL),

            // =========================================================
            // ધોરણ ૨ (STD 2 - કલ્લોલ, ગણિત ગમ્મત, અંગ્રેજી)
            // =========================================================
            BankEntry("2", "math", "પ્રકરણ ૧: શું લાંબું છે, શું ગોળ છે?", QuestionType.MCQ,
                "નીચેનામાંથી કઈ વસ્તુ ગબડી શકે અને સરકી પણ શકે?", listOf("સિક્કો", "લખોટી", "માપપટ્ટી", "દડો"), "સિક્કો", 1, DifficultyLevel.NORMAL),
            BankEntry("2", "math", "પ્રકરણ ૩: તમે કેટલું ઊંચકી શકો?", QuestionType.MCQ,
                "હાથી અને કીડીમાંથી કોનું વજન સૌથી વધારે હોય?", listOf("હાથી", "કીડી", "બંને સરખા", "કોઈ નહીં"), "હાથી", 1, DifficultyLevel.EASY),
            BankEntry("2", "math", "પ્રકરણ ૧૦: અમારા અંકો ઉમેરો", QuestionType.FILL_BLANK,
                "૩૫ + ૨૪ = ............... થાય.", emptyList(), "૫૯", 1, DifficultyLevel.NORMAL),
            BankEntry("2", "math", "પ્રકરણ ૧૪: પક્ષીઓ આવે, પક્ષીઓ જાય", QuestionType.LONG_CALCULATION,
                "એક વર્ગમાં ૩૬ છોકરાઓ અને ૨૮ છોકરીઓ છે, તો વર્ગમાં કુલ કેટલા વિદ્યાર્થીઓ થાય?", emptyList(), "૩૬ + ૨૮ = ૬૪ વિદ્યાર્થીઓ", 3, DifficultyLevel.NORMAL),

            BankEntry("2", "gujarati", "પ્રકરણ ૧: શરણાઈ, ઢોલક અને રંગ (વાંસળીવાળો)", QuestionType.MCQ,
                "વાંસળીવાળાએ ઉંદરોને ક્યાં ઉતાર્યા હતા?", listOf("નદીમાં", "કૂવામાં", "જંગલમાં", "મંદિરમાં"), "નદીમાં", 1, DifficultyLevel.EASY),
            BankEntry("2", "gujarati", "પ્રકરણ ૮: સોય, સંચો ને સાબુ", QuestionType.FILL_BLANK,
                "બિલ્લીમાસી ઘાણીએ જઈને ............... લઈ આવ્યાં.", emptyList(), "તેલ", 1, DifficultyLevel.NORMAL),
            BankEntry("2", "gujarati", "પ્રકરણ ૧૦: કામગરી મરઘી (કુકડે કૂક)", QuestionType.SHORT_ANSWER,
                "કર્મી મરઘીને જમીન પરથી શું જડ્યું અને તેણે તેનું શું કર્યું?", emptyList(), "કર્મી મરઘીને ઘઉંનો દાણો જડ્યો, જે તેણે જાતે વાવીને મહેનતથી રોટલી બનાવી.", 2, DifficultyLevel.NORMAL),

            BankEntry("2", "english", "Unit 1: Let's Revise (Alphabet & Phonics)", QuestionType.MCQ,
                "How many vowels are there in the English Alphabet?", listOf("5 (a, e, i, o, u)", "21", "26", "3"), "5 (a, e, i, o, u)", 1, DifficultyLevel.EASY),
            BankEntry("2", "english", "Unit 7: Opposites and Adjectives", QuestionType.FILL_BLANK,
                "The opposite of 'Day' is ...............", emptyList(), "Night", 1, DifficultyLevel.EASY),

            // =========================================================
            // ધોરણ ૩ (STD 3 - કલશોર, ગણિત ગમ્મત, આસપાસ, અંગ્રેજી)
            // =========================================================
            BankEntry("3", "math", "પ્રકરણ ૨: સંખ્યાની ગમ્મત (Numbers 100 to 1000)", QuestionType.MCQ,
                "અડધી સદી એટલે કેટલા રન થાય?", listOf("૫૦ રન", "૧૦૦ રન", "૨૫ રન", "૭૫ રન"), "૫૦ રન", 1, DifficultyLevel.EASY),
            BankEntry("3", "math", "પ્રકરણ ૪: લાંબુ અને ટૂંકું", QuestionType.FILL_BLANK,
                "૧ મીટર બરાબર ............... સેન્ટીમીટર થાય.", emptyList(), "૧૦૦ સેમી", 1, DifficultyLevel.EASY),
            BankEntry("3", "math", "પ્રકરણ ૯: કેટલા વખત? (ગુણાકાર)", QuestionType.SHORT_ANSWER,
                "એક બોક્સમાં ૧૨ લાડુ છે, તો આવા ૭ બોક્સમાં કુલ કેટલા લાડુ થાય?", emptyList(), "૧૨ × ૭ = ૮૪ લાડુ", 2, DifficultyLevel.NORMAL),
            BankEntry("3", "math", "પ્રકરણ ૧૪: રૂપિયા-પૈસા", QuestionType.LONG_CALCULATION,
                "મીના પાસે ₹૧૦૦ ની નોટ છે. તેણે ₹૩૫ ની નોટબુક અને ₹૨૫ ની પેન ખરીદી, તો તેની પાસે કેટલા રૂપિયા બાકી રહે?", emptyList(), "કુલ ખર્ચ = ૩૫ + ૨૫ = ₹૬૦; બાકી = ૧૦૦ - ૬૦ = ₹૪૦", 3, DifficultyLevel.NORMAL),

            BankEntry("3", "gujarati", "પ્રકરણ ૧: વાંદરાને વાંચતા ન આવડે", QuestionType.MCQ,
                "ખટખટ વાંદરાને ઠંડીથી બચવા માટે ઘર બનાવવાની સલાહ કોણે આપી હતી?", listOf("સુગરીએ (ચટપટ)", "કાગડાએ", "મોરે", "સસલાએ"), "સુગરીએ (ચટપટ)", 1, DifficultyLevel.EASY),
            BankEntry("3", "gujarati", "પ્રકરણ ૩: હું પતંગિયું મારા પિલ્લુનું", QuestionType.FILL_BLANK,
                "કોશેટો તૂટે એટલે તેમાંથી સુંદર ............... બહાર આવે છે.", emptyList(), "પતંગિયું", 1, DifficultyLevel.EASY),
            BankEntry("3", "evs", "પ્રકરણ ૧: પૂનમે શું જોયું?", QuestionType.MCQ,
                "તળાવમાં અને જમીન પર બંને જગ્યાએ રહી શકતું પ્રાણી કયું છે?", listOf("દેડકો", "સસલું", "વાઘ", "ચકલી"), "દેડકો", 1, DifficultyLevel.EASY),
            BankEntry("3", "evs", "પ્રકરણ ૩: પાણી જ પાણી!", QuestionType.SHORT_ANSWER,
                "પાણીના મુખ્ય ચાર પ્રાકૃતિક સ્ત્રોતોના નામ લખો.", emptyList(), "વરસાદ, નદી, તળાવ, ઝરણું / કૂવો", 2, DifficultyLevel.NORMAL),
            BankEntry("3", "english", "Unit 1: Our Alphabet & Words", QuestionType.MCQ,
                "Choose the correct plural of 'Book':", listOf("Books", "Bookes", "Book", "Booking"), "Books", 1, DifficultyLevel.EASY),

            // =========================================================
            // ધોરણ ૪ (STD 4 - કુહૂ, ગણિત ગમ્મત, આસપાસ, અંગ્રેજી, હિન્દી)
            // =========================================================
            BankEntry("4", "math", "પ્રકરણ ૧: ઈંટોની ઇમારત", QuestionType.MCQ,
                "એક ઈંટને કુલ કેટલી સપાટી (બાજુઓ) હોય છે?", listOf("૬", "૪", "૮", "૧૨"), "૬", 1, DifficultyLevel.EASY),
            BankEntry("4", "math", "પ્રકરણ ૮: ગાડાં અને પૈડાં", QuestionType.MCQ,
                "જો વર્તુળની ત્રિજ્યા ૫ સેમી હોય, તો તેનો વ્યાસ કેટલો થાય?", listOf("૧૦ સેમી", "૫ સેમી", "૧૫ સેમી", "૨.૫ સેમી"), "૧૦ સેમી", 1, DifficultyLevel.NORMAL),
            BankEntry("4", "math", "પ્રકરણ ૨: લાંબું અને ટૂંકું", QuestionType.FILL_BLANK,
                "૧ કિલોમીટર બરાબર ............... મીટર થાય.", emptyList(), "૧૦૦૦", 1, DifficultyLevel.EASY),
            BankEntry("4", "math", "પ્રકરણ ૯: અડધું અને પા", QuestionType.SHORT_ANSWER,
                "૧ કિલોગ્રામ ટામેટાનો ભાવ ₹૨૦ હોય, તો ૧/૨ કિગ્રા અને ૩/૪ કિગ્રા ટામેટાના કેટલા રૂપિયા થાય?", emptyList(), "૧/૨ કિગ્રા = ₹૧૦; ૩/૪ કિગ્રા = ₹૧૫", 2, DifficultyLevel.NORMAL),
            BankEntry("4", "math", "પ્રકરણ ૧૩: ખેતર અને તેની ફરતે વાડ", QuestionType.LONG_CALCULATION,
                "એક લંબચોરસ ખેતરની લંબાઈ ૫૦ મીટર અને પહોળાઈ ૩૦ મીટર છે. તેની ફરતે વાડ કરવા માટે કેટલા મીટર તાર જોઈએ?", emptyList(), "પરિમિતિ = ૨ × (૫૦ + ૩૦) = ૨ × ૮૦ = ૧૬૦ મીટર", 3, DifficultyLevel.NORMAL),

            BankEntry("4", "gujarati", "પ્રકરણ ૧: ખિસ્સામાં પહેલવાન? હા!", QuestionType.MCQ,
                "ગાંધીજીની આત્મકથા 'સત્યના પ્રયોગો' કે 'કુહૂ' માંથી ખિસ્સાની વાર્તામાં શેરડીનું રસદાર ખિસ્સું કોણે સીવ્યું?", listOf("દરજીએ", "ધોબીએ", "મોચીએ", "સુથારે"), "દરજીએ", 1, DifficultyLevel.NORMAL),
            BankEntry("4", "gujarati", "પ્રકરણ ૩: શંખલાની બહેન છીપલી", QuestionType.SHORT_ANSWER,
                "શંખલા અને છીપલા ક્યાંથી મળે છે? તેમના બે ઉપયોગ લખો.", emptyList(), "સમુદ્રકિનારેથી મળે છે; સજાવટ અને કલાત્મક વસ્તુઓ બનાવવા વપરાય છે.", 2, DifficultyLevel.EASY),
            BankEntry("4", "evs", "પ્રકરણ ૪: અમૃતાની વાર્તા", QuestionType.MCQ,
                "અમૃતાના ખેજડલી ગામમાં કયા વૃક્ષો બચાવવા લોકોએ બલિદાન આપ્યું હતું?", listOf("ખેજડી", "વડ", "આંબો", "લીમડો"), "ખેજડી", 1, DifficultyLevel.EASY),
            BankEntry("4", "evs", "પ્રકરણ ૧: રોજ નિશાળે જઈએ", QuestionType.SHORT_ANSWER,
                "કચ્છના રણમાં બાળકો શાળાએ જવા શાનો ઉપયોગ કરે છે?", emptyList(), "ઊંટગાડીનો ઉપયોગ કરે છે.", 2, DifficultyLevel.EASY),
            BankEntry("4", "english", "Unit 1: Wake Up! & Hop a Little", QuestionType.MCQ,
                "Choose the rhyming word for 'Day':", listOf("Play", "Night", "Boy", "Sun"), "Play", 1, DifficultyLevel.EASY),
            BankEntry("4", "hindi", "पाठ १: नयी राह", QuestionType.MCQ,
                "हिन्दी में 'पौधा' शब्द का बहुवचन क्या होगा?", listOf("पौधे", "पौधाएँ", "पौधों", "पौधी"), "पौधे", 1, DifficultyLevel.EASY),

            // =========================================================
            // ધોરણ ૫ (STD 5 - કેકારવ, ગણિત ગમ્મત, આસપાસ, અંગ્રેજી, હિન્દી)
            // =========================================================
            BankEntry("5", "math", "પ્રકરણ ૧: રાષ્ટ્રીય ફળ કેરી", QuestionType.MCQ,
                "૧ લાખમાં ૧ ની પાછળ કેટલા શૂન્ય આવે છે?", listOf("૫ શૂન્ય (૧,૦૦,૦૦૦)", "૪ શૂન્ય", "૬ શૂન્ય", "૭ શૂન્ય"), "૫ શૂન્ય (૧,૦૦,૦૦૦)", 1, DifficultyLevel.EASY),
            BankEntry("5", "math", "પ્રકરણ ૨: આકાર અને ખૂણા", QuestionType.MCQ,
                "૯૦° ના માપના ખૂણાને શું કહેવાય છે?", listOf("કાટકોણ", "લઘુકોણ", "ગુરુકોણ", "સરળકોણ"), "કાટકોણ", 1, DifficultyLevel.EASY),
            BankEntry("5", "math", "પ્રકરણ ૨: આકાર અને ખૂણા", QuestionType.FILL_BLANK,
                "કાટકોણથી નાના માપના ખૂણાને ............... કહેવાય છે.", emptyList(), "લઘુકોણ", 1, DifficultyLevel.NORMAL),
            BankEntry("5", "math", "પ્રકરણ ૩: કેટલા ચોરસ?", QuestionType.MCQ,
                "લંબચોરસનું ક્ષેત્રફળ શોધવાનું સૂત્ર કયું છે?", listOf("લંબાઈ × પહોળાઈ", "૪ × લંબાઈ", "૨ × (લંબાઈ + પહોળાઈ)", "બાજુ × બાજુ"), "લંબાઈ × પહોળાઈ", 1, DifficultyLevel.EASY),
            BankEntry("5", "math", "પ્રકરણ ૬: તું મારો ગુણક, હું તારો અવયવ", QuestionType.SHORT_ANSWER,
                "૧૨ અને ૧૮ નો ગુરુતમ સામાન્ય અવયવ (ગુ.સા.અ.) શોધો.", emptyList(), "૧૨ ના અવયવ: ૧, ૨, ૩, ૪, ૬, ૧૨; ૧૮ ના: ૧, ૨, ૩, ૬, ૯, ૧૮ ⟹ ગુ.સા.અ. = ૬", 2, DifficultyLevel.NORMAL),
            BankEntry("5", "math", "પ્રકરણ ૧૧: ક્ષેત્રફળ અને તેની સીમા", QuestionType.LONG_CALCULATION,
                "એક લંબચોરસ બગીચાની લંબાઈ ૨૫ મીટર અને પહોળાઈ ૧૫ મીટર છે. તેનું ક્ષેત્રફળ અને પરિમિતિ શોધો.", emptyList(), "ક્ષેત્રફળ = ૨૫ × ૧૫ = ૩૭૫ ચો.મી.; પરિમિતિ = ૨ × (૨૫ + ૧૫) = ૮૦ મીટર", 3, DifficultyLevel.NORMAL),

            BankEntry("5", "evs", "પ્રકરણ ૧: મજાની ઈન્દ્રિયો", QuestionType.MCQ,
                "કયું પક્ષી મનુષ્ય કરતાં ચાર ગણું દૂર સુધી જોઈ શકે છે?", listOf("સમડી / બાજ / ગીધ", "ચકલી", "કબૂતર", "ઘુવડ"), "સમડી / બાજ / ગીધ", 1, DifficultyLevel.EASY),
            BankEntry("5", "evs", "પ્રકરણ ૨: સાપ અને મદારી", QuestionType.MCQ,
                "ભારતમાં કેટલા પ્રકારના ઝેરી સાપ જોવા મળે છે?", listOf("૪ પ્રકારના (નાગ, કાળોતરો, ખડચિતળો, ફુરસા)", "૧૦ પ્રકારના", "બધા જ સાપ", "માત્ર ૧ પ્રકારનો"), "૪ પ્રકારના (નાગ, કાળોતરો, ખડચિતળો, ફુરસા)", 1, DifficultyLevel.NORMAL),
            BankEntry("5", "evs", "પ્રકરણ ૩: સ્વાદથી પાચન સુધી", QuestionType.FILL_BLANK,
                "તાત્કાલિક શક્તિ મેળવવા માટે દર્દીને ............... નું પાણી આપવામાં આવે છે.", emptyList(), "ગ્લુકોઝ", 1, DifficultyLevel.EASY),
            BankEntry("5", "evs", "પ્રકરણ ૧૧: સુનિતા અવકાશમાં", QuestionType.SHORT_ANSWER,
                "અવકાશમાં અવકાશયાત્રીઓના વાળ કેમ ઊભા રહે છે અને પાણીનાં ટીપાં કેમ તરે છે?", emptyList(), "અવકાશમાં પૃથ્વીનું ગુરુત્વાકર્ષણ બળ શૂન્ય (અતિ ઓછું) હોવાથી દરેક વસ્તુ હવામાં તરે છે.", 2, DifficultyLevel.NORMAL),

            BankEntry("5", "gujarati", "પ્રકરણ ૧: ચબૂતરો અને પર્વત તારા", QuestionType.MCQ,
                "'પર્વત તારા' પ્રાર્થનાગીતના કવિ કોણ છે?", listOf("સુરેશ દલાલ", "નરસિંહ મહેતા", "દલપતરામ", "રમેશ પારેખ"), "સુરેશ દલાલ", 1, DifficultyLevel.EASY),
            BankEntry("5", "gujarati", "પ્રકરણ ૪: સુંદર સુંદર", QuestionType.FILL_BLANK,
                "ધરતી પરનું સઘળું સૌંદર્ય બનાવનાર ............... છે.", emptyList(), "પ્રભુ / ઈશ્વર", 1, DifficultyLevel.EASY),
            BankEntry("5", "english", "Unit 3: Travel Time & Helping Hands", QuestionType.MCQ,
                "Who mends our shoes?", listOf("Cobbler", "Tailor", "Carpenter", "Postman"), "Cobbler", 1, DifficultyLevel.EASY),
            BankEntry("5", "english", "Unit 2: Umbrella Are Colorful", QuestionType.FILL_BLANK,
                "The cat is sleeping ............... the table. (in / under)", emptyList(), "under", 1, DifficultyLevel.EASY),
            BankEntry("5", "hindi", "पाठ १: यातायात (चित्रपाठ)", QuestionType.MCQ,
                "ट्रैफिक सिग्नल में कौन-सा रंग रुकने का संकेत देता है?", listOf("लाल", "हरा", "पीला", "सफेद"), "लाल", 1, DifficultyLevel.EASY),

            // =========================================================
            // ધોરણ ૬ (STD 6 - ગણિત, વિજ્ઞાન, સા.વિ., ગુજરાતી, અંગ્રેજી, સંસ્કૃત)
            // =========================================================
            BankEntry("6", "math", "પ્રકરણ ૧: સંખ્યા પરિચય (Knowing Our Numbers)", QuestionType.MCQ,
                "૧ મિલિયન બરાબર ભારતીય પદ્ધતિ મુજબ કેટલા લાખ થાય?", listOf("૧૦ લાખ", "૧ લાખ", "૧૦૦ લાખ", "૧ કરોડ"), "૧૦ લાખ", 1, DifficultyLevel.NORMAL),
            BankEntry("6", "math", "પ્રકરણ ૨: પૂર્ણ સંખ્યાઓ (Whole Numbers)", QuestionType.MCQ,
                "સૌથી નાની પૂર્ણ સંખ્યા કઈ છે?", listOf("૦", "૧", "-૧", "૨"), "૦", 1, DifficultyLevel.EASY),
            BankEntry("6", "math", "પ્રકરણ ૩: સંખ્યા સાથે રમત", QuestionType.FILL_BLANK,
                "એકમાત્ર બેકી અવિભાજ્ય સંખ્યા ............... છે.", emptyList(), "૨", 1, DifficultyLevel.NORMAL),
            BankEntry("6", "math", "પ્રકરણ ૧૦: માપન (Mensuration)", QuestionType.LONG_CALCULATION,
                "એક ચોરસની બાજુ ૧૨ સેમી છે. તેની પરિમિતિ અને ક્ષેત્રફળ શોધો.", emptyList(), "પરિમિતિ = ૪ × ૧૨ = ૪૮ સેમી; ક્ષેત્રફળ = ૧૨ × ૧૨ = ૧૪૪ ચો.સેમી.", 3, DifficultyLevel.NORMAL),

            BankEntry("6", "science", "પ્રકરણ ૧: ખોરાકના ઘટકો", QuestionType.MCQ,
                "વિટામિન C ની ઊણપથી કયો રોગ થાય છે?", listOf("સ્કર્વી", "રતાંધળાપણું", "બેરીબેરી", "રિકેટ્સ"), "સ્કર્વી", 1, DifficultyLevel.EASY),
            BankEntry("6", "science", "પ્રકરણ ૧૦: ચુંબક સાથે ગમ્મત", QuestionType.MCQ,
                "મુક્ત રીતે લટકાવેલું ચુંબક હંમેશા કઈ દિશામાં સ્થિર થાય છે?", listOf("ઉત્તર - દક્ષિણ", "પૂર્વ - પશ્ચિમ", "ઈશાન - નૈઋત્ય", "વાયવ્ય - અગ્નિ"), "ઉત્તર - દક્ષિણ", 1, DifficultyLevel.EASY),
            BankEntry("6", "science", "પ્રકરણ ૪: વનસ્પતિની જાણકારી મેળવીએ", QuestionType.SHORT_ANSWER,
                "પ્રકાશસંશ્લેષણ માટે વનસ્પતિને કયા ચાર ઘટકોની જરૂર પડે છે?", emptyList(), "સૂર્યપ્રકાશ, ક્લોરોફિલ (હરિતદ્રવ્ય), પાણી અને કાર્બન ડાયોક્સાઇડ (CO₂).", 2, DifficultyLevel.NORMAL),

            BankEntry("6", "social_science", "પ્રકરણ ૩: પ્રાચીન નગરો અને ગ્રંથો", QuestionType.MCQ,
                "ગુજરાતમાં સિંધુ ખીણની સભ્યતાનું પ્રાચીન બંદર કયું હતું?", listOf("લોથલ", "દ્વારકા", "પાટણ", "વડોદરા"), "લોથલ", 1, DifficultyLevel.EASY),
            BankEntry("6", "social_science", "પ્રકરણ ૫: શાંતિની શોધમાં : બુદ્ધ અને મહાવીર", QuestionType.FILL_BLANK,
                "ગૌતમ બુદ્ધના બાળપણનું નામ ............... હતું.", emptyList(), "સિદ્ધાર્થ", 1, DifficultyLevel.EASY),
            BankEntry("6", "gujarati", "પાઠ ૧: રેલવે સ્ટેશન & હિંદમાતાને સંબોધન", QuestionType.MCQ,
                "'હિંદમાતાને સંબોધન' કાવ્યના કવિ કોણ છે?", listOf("કવિ કાન્ત (મણિશંકર ભટ્ટ)", "નરસિંહ મહેતા", "દલપતરામ", "ઉમાશંકર જોશી"), "કવિ કાન્ત (મણિશંકર ભટ્ટ)", 1, DifficultyLevel.EASY),
            BankEntry("6", "english", "Unit 2: Two Boats & A Ship of Desert", QuestionType.MCQ,
                "Which animal is called the 'Ship of the Desert'?", listOf("Camel", "Horse", "Lion", "Elephant"), "Camel", 1, DifficultyLevel.EASY),
            BankEntry("6", "sanskrit", "પાઠ ૧: વંદના & ચિત્રપદાનિ ૧-૪", QuestionType.MCQ,
                "સંસ્કૃતમાં 'મોર' ને શું કહેવામાં આવે છે?", listOf("મયૂરઃ", "શુકઃ", "કાકઃ", "હંસઃ"), "મયૂરઃ", 1, DifficultyLevel.EASY),

            // =========================================================
            // ધોરણ ૭ (STD 7 - ગણિત, વિજ્ઞાન, સા.વિ., ગુજરાતી, અંગ્રેજી, સંસ્કૃત)
            // =========================================================
            BankEntry("7", "math", "પ્રકરણ ૧: પૂર્ણાંક સંખ્યાઓ (Integers)", QuestionType.MCQ,
                "(-૫) × (-૪) × (-૨) નો ગુણાકાર કેટલો થાય?", listOf("-૪૦", "૪૦", "-૧૧", "૨૨"), "-૪૦", 1, DifficultyLevel.NORMAL),
            BankEntry("7", "math", "પ્રકરણ ૪: સાદા સમીકરણ", QuestionType.FILL_BLANK,
                "જો 3x - 5 = 16 હોય, તો x = ............... થાય.", emptyList(), "7", 1, DifficultyLevel.NORMAL),
            BankEntry("7", "math", "પ્રકરણ ૯: પરિમિતિ અને ક્ષેત્રફળ", QuestionType.LONG_CALCULATION,
                "૭ સેમી ત્રિજ્યા ધરાવતા વર્તુળનો પરિઘ અને ક્ષેત્રફળ શોધો (π = ૨૨/૭).", emptyList(), "પરિઘ = 2πr = 2 × (22/7) × 7 = 44 સેમી; ક્ષેત્રફળ = πr² = (22/7) × 7 × 7 = 154 ચો.સેમી.", 3, DifficultyLevel.NORMAL),

            BankEntry("7", "science", "પ્રકરણ ૩: ઉષ્મા (Heat)", QuestionType.MCQ,
                "માનવ શરીરનું સામાન્ય તાપમાન કેટલું હોય છે?", listOf("37°C", "98.6°C", "32°C", "100°C"), "37°C", 1, DifficultyLevel.EASY),
            BankEntry("7", "science", "પ્રકરણ ૪: એસિડ, બેઇઝ અને ક્ષાર", QuestionType.FILL_BLANK,
                "એસિડ ભૂરા લિટમસ પત્રને ............... બનાવે છે.", emptyList(), "લાલ", 1, DifficultyLevel.EASY),
            BankEntry("7", "science", "પ્રકરણ ૯: ગતિ અને સમય", QuestionType.SHORT_ANSWER,
                "ઝડપનું સૂત્ર લખો. જો એક કાર ૩ કલાકમાં ૧૫૦ કિમી અંતર કાપે, તો તેની ઝડપ કેટલી થાય?", emptyList(), "ઝડપ = અંતર / સમય = ૧૫૦ / ૩ = ૫૦ કિમી/કલાક", 2, DifficultyLevel.NORMAL),

            BankEntry("7", "social_science", "પ્રકરણ ૧: રાજપૂત યુગ : નવા શાસકો અને રાજ્યો", QuestionType.MCQ,
                "પાટણમાં સુપ્રસિદ્ધ 'રાણકી વાવ' કોણે બંધાવી હતી?", listOf("રાણી ઉદયમતી", "સિદ્ધરાજ જયસિંહ", "મૂળરાજ સોલંકી", "કુમારપાળ"), "રાણી ઉદયમતી", 1, DifficultyLevel.NORMAL),
            BankEntry("7", "gujarati", "પાઠ ૧: મેળામાં & આજની ઘડી રળિયામણી", QuestionType.MCQ,
                "'આજની ઘડી રળિયામણી' ભક્તિગીતના કવિ કોણ છે?", listOf("નરસિંહ મહેતા", "મીરાંબાઈ", "દયારામ", "પ્રેમાનંદ"), "નરસિંહ મહેતા", 1, DifficultyLevel.EASY),
            BankEntry("7", "english", "Unit 1: Vini's Smile & How Many Did You?", QuestionType.MCQ,
                "What is the Simple Past (V2) form of 'Fly'?", listOf("Flew", "Flyed", "Flown", "Flying"), "Flew", 1, DifficultyLevel.EASY),
            BankEntry("7", "sanskrit", "પાઠ ૧: વંદના & પ્રહેલિકાઃ", QuestionType.MCQ,
                "સુભાષિત મુજબ પૃથ્વી પર સાચાં ત્રણ રત્નો કયાં છે?", listOf("જળ, અન્ન અને સુભાષિત", "હીરા, મોતી, માણેક", "સોનું, ચાંદી, તાંબું", "ધન, બળ, સત્તા"), "જળ, અન્ન અને સુભાષિત", 1, DifficultyLevel.NORMAL),

            // =========================================================
            // ધોરણ ૮ (STD 8 - ગણિત, વિજ્ઞાન, સા.વિ., ગુજરાતી, અંગ્રેજી, સંસ્કૃત)
            // =========================================================
            BankEntry("8", "math", "પ્રકરણ ૨: એક ચલ સુરેખ સમીકરણ", QuestionType.MCQ,
                "સમીકરણ 5x + 9 = 5 + 3x નો ઉકેલ x = કેટલા થાય?", listOf("-2", "2", "7", "-7"), "-2", 1, DifficultyLevel.NORMAL),
            BankEntry("8", "math", "પ્રકરણ ૫: વર્ગ અને વર્ગમૂળ (Squares & Square Roots)", QuestionType.MCQ,
                "નીચેનામાંથી કઈ સંખ્યા પૂર્ણવર્ગ નથી?", listOf("૧૦૫૭", "૧૦૦", "૧૬૯", "૬૨૫"), "૧૦૫૭", 1, DifficultyLevel.NORMAL),
            BankEntry("8", "math", "પ્રકરણ ૮: બૈજિક પદાવલિઓ અને નિત્યસમ (Algebra)", QuestionType.FILL_BLANK,
                "(a + b)² = a² + ............... + b².", emptyList(), "2ab", 1, DifficultyLevel.EASY),
            BankEntry("8", "math", "પ્રકરણ ૧૨: અવયવીકરણ (Factorisation)", QuestionType.LONG_CALCULATION,
                "અવયવ પાડો: x² + 7x + 12 અને 4p² - 9q².", emptyList(), "x² + 7x + 12 = (x + 3)(x + 4); 4p² - 9q² = (2p + 3q)(2p - 3q)", 3, DifficultyLevel.HARD),

            BankEntry("8", "science", "પ્રકરણ ૨: સૂક્ષ્મજીવો - મિત્ર અને શત્રુ", QuestionType.MCQ,
                "દૂધમાંથી દહીં બનાવવા માટે કયા બેક્ટેરિયા ઉપયોગી છે?", listOf("લેક્ટોબેસિલીસ", "રાઇઝોબિયમ", "પેનિસિલિયમ", "ઈસ્ટ"), "લેક્ટોબેસિલીસ", 1, DifficultyLevel.EASY),
            BankEntry("8", "science", "પ્રકરણ ૮: ધ્વનિ (Sound)", QuestionType.MCQ,
                "માનવ કાન માટે શ્રાવ્ય ધ્વનિની આવૃત્તિ મર્યાદા કેટલી છે?", listOf("૨૦ Hz થી ૨૦,૦૦૦ Hz", "૧૦ Hz થી ૧,૦૦૦ Hz", "૫૦ Hz થી ૫૦,૦૦૦ Hz", "૫ Hz થી ૫૦૦ Hz"), "૨૦ Hz થી ૨૦,૦૦૦ Hz", 1, DifficultyLevel.NORMAL),
            BankEntry("8", "science", "પ્રકરણ ૬: બળ અને દબાણ (Force & Pressure)", QuestionType.SHORT_ANSWER,
                "દબાણની વ્યાખ્યા, સૂત્ર અને SI એકમ લખો.", emptyList(), "એકમ ક્ષેત્રફળ દીઠ લાગતા લંબબળને દબાણ કહે છે. સૂત્ર: દબાણ = બળ / ક્ષેત્રફળ. SI એકમ: પાસ્કલ (Pa) અથવા N/m².", 2, DifficultyLevel.NORMAL),

            BankEntry("8", "social_science", "પ્રકરણ ૧: ભારતમાં યુરોપિયનો અને અંગ્રેજી શાસનની સ્થાપના", QuestionType.MCQ,
                "ઈ.સ. ૧૪૯૮ માં ભારત આવવાનો જળમાર્ગ કોણે શોધ્યો હતો?", listOf("વાસ્કો-દ-ગામા", "કોલંબસ", "મેગેલન", "રોબર્ટ ક્લાઇવ"), "વાસ્કો-દ-ગામા", 1, DifficultyLevel.EASY),
            BankEntry("8", "social_science", "પ્રકરણ ૪: અંગ્રેજ સમયનાં શહેરો, ગૃહઉદ્યોગો અને ૧૮૫૭ નો સ્વાતંત્ર્ય સંગ્રામ", QuestionType.MCQ,
                "૧૮૫૭ ના સ્વાતંત્ર્ય સંગ્રામના પ્રથમ શહીદ કોણ હતા?", listOf("મંગળ પાંડે", "તાત્યા ટોપે", "નાનાસાહેબ", "કુંવરસિંહ"), "મંગળ પાંડે", 1, DifficultyLevel.EASY),
            BankEntry("8", "gujarati", "પાઠ ૩: જુમો ભિસ્તી (ધૂમકેતુ)", QuestionType.MCQ,
                "'જુમો ભિસ્તી' વાર્તામાં જુમાના પાડાનું નામ શું હતું?", listOf("વેણું", "મોતી", "કાળુ", "હીરો"), "વેણું", 1, DifficultyLevel.EASY),
            BankEntry("8", "english", "Unit 2: You Love English, Don't You? (Tansen)", QuestionType.MCQ,
                "Who was Tansen's music guru?", listOf("Sant Haridas", "Birbal", "Akbar", "Raja Mansingh"), "Sant Haridas", 1, DifficultyLevel.NORMAL),
            BankEntry("8", "sanskrit", "પાઠ ૧: ચિત્રપદાનિ & ખેલ મહોત્સવઃ", QuestionType.MCQ,
                "સંસ્કૃતમાં 'દીર્ઘલંઘનમ્' નો અર્થ શું થાય?", listOf("લાંબી કૂદ", "ઊંચી કૂદ", "ગોળાફેંક", "દોડ"), "લાંબી કૂદ", 1, DifficultyLevel.NORMAL),

            // =========================================================
            // ધોરણ ૯ (STD 9 માધ્યમિક - ગણિત, વિજ્ઞાન, સા.વિ., ગુજરાતી, અંગ્રેજી, સંસ્કૃત)
            // =========================================================
            BankEntry("9", "math", "પ્રકરણ ૧: સંખ્યા પદ્ધતિ (Number Systems)", QuestionType.MCQ,
                "નીચેનામાંથી કઈ સંખ્યા અસંમેય (Irrational) છે?", listOf("√5", "√4", "√9", "0.25"), "√5", 1, DifficultyLevel.EASY),
            BankEntry("9", "math", "પ્રકરણ ૨: બહુપદીઓ (Polynomials)", QuestionType.MCQ,
                "બહુપદી p(x) = 2x + 5 નું શૂન્ય કયું છે?", listOf("-5/2", "5/2", "-2/5", "2/5"), "-5/2", 1, DifficultyLevel.NORMAL),
            BankEntry("9", "math", "પ્રકરણ ૩: યામ ભૂમિતિ (Coordinate Geometry)", QuestionType.FILL_BLANK,
                "બિંદુ (-3, 4) એ ............... ચરણમાં આવેલું છે.", emptyList(), "બીજા (II)", 1, DifficultyLevel.NORMAL),
            BankEntry("9", "math", "પ્રકરણ ૧૦: હેરોનનું સૂત્ર (Heron's Formula)", QuestionType.LONG_CALCULATION,
                "જે ત્રિકોણની બાજુઓ 3 cm, 4 cm અને 5 cm હોય તેનું ક્ષેત્રફળ હેરોનના સૂત્રથી શોધો.", emptyList(), "અર્ધપરિમિતિ s = (3+4+5)/2 = 6 cm; ક્ષેત્રફળ = √[6(6-3)(6-4)(6-5)] = √(6×3×2×1) = 6 ચો.સેમી.", 3, DifficultyLevel.HARD),

            BankEntry("9", "science", "પ્રકરણ ૧: આપણી આસપાસમાં દ્રવ્ય (Matter in Our Surroundings)", QuestionType.MCQ,
                "બરફનું ગલનબિંદુ કેલ્વિન (K) માપક્રમમાં કેટલું હોય છે?", listOf("273.15 K", "373.15 K", "0 K", "100 K"), "273.15 K", 1, DifficultyLevel.NORMAL),
            BankEntry("9", "science", "પ્રકરણ ૫: સજીવનો પાયાનો એકમ - કોષ (Cell - Fundamental Unit)", QuestionType.MCQ,
                "કોષનું 'ઊર્જાઘર' (Powerhouse of the Cell) તરીકે કઈ અંગિકા ઓળખાય છે?", listOf("કણાભસૂત્ર (Mitochondria)", "લાયસોસોમ", "ગોલ્ગીકાય", "રિબોઝોમ"), "કણાભસૂત્ર (Mitochondria)", 1, DifficultyLevel.EASY),
            BankEntry("9", "science", "પ્રકરણ ૮: બળ તથા ગતિના નિયમો", QuestionType.SHORT_ANSWER,
                "ન્યૂટનનો ગતિનો બીજો નિયમ લખો અને F = ma તારવો.", emptyList(), "પદાર્થના વેગમાનના ફેરફારનો સમય દર તેના પર લાગતા અસંતુલિત બાહ્ય બળના સમપ્રમાણમાં હોય છે; F = ma.", 2, DifficultyLevel.NORMAL),
            BankEntry("9", "science", "પ્રકરણ ૧૦: કાર્ય અને ઊર્જા", QuestionType.LONG_CALCULATION,
                "10 kg દળની વસ્તુ 5 m/s ના વેગથી ગતિ કરે છે, તો તેની ગતિઊર્જા (Kinetic Energy) શોધો.", emptyList(), "KE = ½ mv² = ½ × 10 × 5² = 5 × 25 = 125 જૂલ (J)", 3, DifficultyLevel.HARD),

            BankEntry("9", "social_science", "પ્રકરણ ૧: ભારતમાં બ્રિટિશ સત્તાનો ઉદય", QuestionType.MCQ,
                "ભારતમાં 'સહાયકારી યોજના' કોણે અમલમાં મૂકી હતી?", listOf("ગવર્નર જનરલ વેલેસ્લી", "લોર્ડ ડેલહાઉસી", "રોબર્ટ ક્લાઇવ", "વોરન હેસ્ટિંગ્સ"), "ગવર્નર જનરલ વેલેસ્લી", 1, DifficultyLevel.EASY),
            BankEntry("9", "social_science", "પ્રકરણ ૪: ભારતની રાષ્ટ્રીય ચળવળો", QuestionType.MCQ,
                "જલિયાંવાલા બાગ હત્યાકાંડ ક્યારે થયો હતો?", listOf("૧૩ એપ્રિલ, ૧૯૧૯", "૧૨ માર્ચ, ૧૯૩૦", "૮ ઓગસ્ટ, ૧૯૪૨", "૧૬ ઓક્ટોબર, ૧૯૦૫"), "૧૩ એપ્રિલ, ૧૯૧૯", 1, DifficultyLevel.EASY),
            BankEntry("9", "social_science", "પ્રકરણ ૮: ભારતના રાજ્યબંધારણનું ઘડતર અને લક્ષણો", QuestionType.FILL_BLANK,
                "ભારતના બંધારણની ખરડા (મુસદ્દા) સમિતિના અધ્યક્ષ ............... હતા.", emptyList(), "ડૉ. બી. આર. આંબેડકર", 1, DifficultyLevel.EASY),
            BankEntry("9", "social_science", "પ્રકરણ ૧૩: ભારત: સ્થાન, ભૂસ્તરીય રચના અને ભૂપૃષ્ઠ", QuestionType.SHORT_ANSWER,
                "ભારતની પ્રમાણસમય રેખા કયા રેખાંશ પરથી પસાર થાય છે અને તે GMT થી કેટલી આગળ છે?", emptyList(), "82°30' પૂર્વ રેખાંશ; ગ્રીનીચ સમય (GMT) કરતાં ૫ કલાક ૩૦ મિનિટ આગળ છે.", 2, DifficultyLevel.NORMAL),

            BankEntry("9", "gujarati", "પાઠ ૨: ચોરી અને પ્રાયશ્ચિત્ત (ગાંધીજી)", QuestionType.MCQ,
                "'ચોરી અને પ્રાયશ્ચિત્ત' પ્રસંગ ગાંધીજીની કઈ આત્મકથામાંથી લેવાયો છે?", listOf("સત્યના પ્રયોગો", "હિંદ સ્વરાજ", "મંગળ પ્રભાત", "દક્ષિણ આફ્રિકાનો સત્યાગ્રહ"), "સત્યના પ્રયોગો", 1, DifficultyLevel.EASY),
            BankEntry("9", "gujarati", "કાવ્ય ૧: સાંજ સમે શામળિયો (નરસિંહ મહેતા)", QuestionType.SHORT_ANSWER,
                "કવિએ શામળિયાની શોભાનું વર્ણન કઈ બે ઉપમાઓથી કર્યું છે?", emptyList(), "તારામંડળમાં ચંદ્ર (શશિયર) જેવો અને સોનાના અલંકારમાં જડેલા હીરા જેવો.", 2, DifficultyLevel.NORMAL),
            BankEntry("9", "english", "Unit 3: Mohan and His Veena", QuestionType.MCQ,
                "Who invented the 'Mohan Veena' and won the Grammy Award in 1993?", listOf("Pandit Vishwa Mohan Bhatt", "Pandit Ravi Shankar", "Ustad Zakir Hussain", "Bismillah Khan"), "Pandit Vishwa Mohan Bhatt", 1, DifficultyLevel.NORMAL),
            BankEntry("9", "sanskrit", "પાઠ ૧: સમર્ચનમ્ (પૂજન/અર્ચન)", QuestionType.FILL_BLANK,
                "'સંગચ્છધ્વં ............... સં વો મનાંસિ જાનતામ્।' (ઋગ્વેદ)", emptyList(), "સંવદધ્વં", 1, DifficultyLevel.NORMAL),

            // =========================================================
            // ધોરણ ૧૦ (STD 10 GSEB SSC બોર્ડ - તમામ ૭ વિષયો)
            // =========================================================
            // --- ગણિત (Mathematics - Std 10) ---
            BankEntry("10", "math", "પ્રકરણ ૧: વાસ્તવિક સંખ્યાઓ", QuestionType.MCQ,
                "જો ગુસાઅ(૬૫, ૧૧૭) = ૬૫m - ૧૧૭ હોય, તો m ની કિંમત કેટલી થાય?", listOf("૨", "૧", "૩", "૪"), "૨", 1, DifficultyLevel.HARD,
                "ગુસાઅ(૬૫, ૧૧૭) = ૧૩ થાય. તેથી ૬૫m - ૧૧૭ = ૧૩ → ૬૫m = ૧૩૦ → m = ૨."),
            BankEntry("10", "math", "પ્રકરણ ૧: વાસ્તવિક સંખ્યાઓ", QuestionType.MCQ,
                "બે અવિભાજ્ય સંખ્યાઓ p અને q નો ગુસાઅ (HCF) કેટલો થાય?", listOf("૧", "pq", "p + q", "૦"), "૧", 1, DifficultyLevel.EASY,
                "કોઈપણ બે ભિન્ન અવિભાજ્ય સંખ્યાઓમાં ૧ સિવાય કોઈ સામાન્ય અવયવ હોતો નથી, તેથી ગુસાઅ = ૧."),
            BankEntry("10", "math", "પ્રકરણ ૧: વાસ્તવિક સંખ્યાઓ", QuestionType.SHORT_ANSWER,
                "સાબિત કરો કે √૫ એ અસંમેય સંખ્યા છે.", emptyList(), "વિરોધાભાસની રીતે: √૫ = a/b ધારી સાબિત કરવું કે a અને b નો સામાન્ય અવયવ ૫ મળે છે, જે ધારણાથી વિરુદ્ધ છે.", 2, DifficultyLevel.NORMAL),
            BankEntry("10", "math", "પ્રકરણ ૨: બહુપદીઓ", QuestionType.MCQ,
                "દ્વિઘાત બહુપદી p(x) = x² - ૩x - ૪ ના શૂન્યોનો ગુણાકાર કેટલો થાય?", listOf("-૪", "૪", "-૩", "૩"), "-૪", 1, DifficultyLevel.EASY,
                "શૂન્યોનો ગુણાકાર (αβ) = c / a = -૪ / ૧ = -૪."),
            BankEntry("10", "math", "પ્રકરણ ૨: બહુપદીઓ", QuestionType.MCQ,
                "ત્રિઘાત બહુપદી p(x) = x³ - ૪x² + ૫x - ૨ ને વધુમાં વધુ કેટલા શૂન્યો હોઈ શકે?", listOf("૩", "૨", "૧", "૪"), "૩", 1, DifficultyLevel.EASY,
                "n ઘાત ધરાવતી બહુપદીને વધુમાં વધુ n વાસ્તવિક શૂન્યો હોઈ શકે; અહીં ઘાત ૩ છે."),
            BankEntry("10", "math", "પ્રકરણ ૩: દ્વિચલ સુરેખ સમીકરણ યુગ્મ", QuestionType.MCQ,
                "જો a₁/a₂ ≠ b₁/b₂ હોય, તો દ્વિચલ સુરેખ સમીકરણ યુગ્મનો આલેખ કેવો મળે?", listOf("એક બિંદુમાં છેદતી રેખાઓ", "સમાંતર રેખાઓ", "સંપાતી રેખાઓ", "વક્ર રેખા"), "એક બિંદુમાં છેદતી રેખાઓ", 1, DifficultyLevel.NORMAL,
                "જ્યારે a₁/a₂ ≠ b₁/b₂ હોય ત્યારે સમીકરણ યુગ્મને અનન્ય ઉકેલ મળે છે અને આલેખ એક બિંદુમાં છેદે છે."),
            BankEntry("10", "math", "પ્રકરણ ૩: દ્વિચલ સુરેખ સમીકરણ યુગ્મ", QuestionType.LONG_CALCULATION,
                "લોપની રીતે ઉકેલો: ૨x + ૩y = ૧૧ અને ૨x - ૪y = -૨૪.", emptyList(), "y = ૫ અને x = -૨", 3, DifficultyLevel.NORMAL),
            BankEntry("10", "math", "પ્રકરણ ૪: દ્વિઘાત સમીકરણ", QuestionType.MCQ,
                "દ્વિઘાત સમીકરણ x² - ૪x + ૪ = ૦ ના વિવેચક (D) ની કિંમત કેટલી થાય?", listOf("૦", "૧૬", "-૧૬", "૮"), "૦", 1, DifficultyLevel.NORMAL,
                "D = b² - 4ac = (-4)² - 4(1)(4) = 16 - 16 = 0 (વાસ્તવિક અને સમાન બીજ મળે)."),
            BankEntry("10", "math", "પ્રકરણ ૪: દ્વિઘાત સમીકરણ", QuestionType.FILL_BLANK,
                "દ્વિઘાત સમીકરણ ax² + bx + c = 0 ના વિવેચક D નું સૂત્ર D = ............... છે.", emptyList(), "b² - 4ac", 1, DifficultyLevel.EASY),
            BankEntry("10", "math", "પ્રકરણ ૫: સમાંતર શ્રેણી", QuestionType.MCQ,
                "સમાંતર શ્રેણી ૧૦, ૭, ૪, ... નું ૩૦મું પદ કયું થાય?", listOf("-૭૭", "૭૭", "-૮૭", "૯૭"), "-૭૭", 1, DifficultyLevel.NORMAL,
                "અહીં a = ૧૦, d = ૭ - ૧૦ = -૩. a₃₀ = a + ૨૯d = ૧૦ + ૨૯(-૩) = ૧૦ - ૮૭ = -૭૭."),
            BankEntry("10", "math", "પ્રકરણ ૫: સમાંતર શ્રેણી", QuestionType.FILL_BLANK,
                "સમાંતર શ્રેણી ૩, ૮, ૧૩, ૧૮... નું ૧૦મું પદ ............... થાય.", emptyList(), "૪૮", 1, DifficultyLevel.NORMAL),
            BankEntry("10", "math", "પ્રકરણ ૬: ત્રિકોણ", QuestionType.LONG_CALCULATION,
                "સમપ્રમાણતાનું મૂળભૂત પ્રમેય (થેલ્સનું પ્રમેય ૬.૧) લખીને સાબિત કરો.", emptyList(), "ΔABC માં DE ∥ BC હોય તો AD/DB = AE/EC (પક્ષ, સાધ્ય, રચના અને સાબિતી).", 3, DifficultyLevel.HARD),
            BankEntry("10", "math", "પ્રકરણ ૭: યામ ભૂમિતિ", QuestionType.MCQ,
                "બિંદુ P(-૩, ૪) નું x-અક્ષથી લંબ અંતર કેટલું થાય?", listOf("૪ એકમ", "-૩ એકમ", "૩ એકમ", "૫ એકમ"), "૪ એકમ", 1, DifficultyLevel.NORMAL,
                "કોઈપણ બિંદુ (x, y) નું x-અક્ષથી લંબ અંતર તેના y-યામના માનાંક |y| જેટલું એટલે કે |૪| = ૪ એકમ હોય."),
            BankEntry("10", "math", "પ્રકરણ ૭: યામ ભૂમિતિ", QuestionType.SHORT_ANSWER,
                "બિંદુઓ A(2, 3) અને B(5, 7) વચ્ચેનું અંતર શોધો.", emptyList(), "AB = √[(5-2)² + (7-3)²] = √(9 + 16) = √25 = 5 એકમ.", 2, DifficultyLevel.NORMAL),
            BankEntry("10", "math", "પ્રકરણ ૮: ત્રિકોણમિતિનો પરિચય", QuestionType.MCQ,
                "9 sec²A - 9 tan²A ની કિંમત કેટલી થાય?", listOf("9", "1", "8", "0"), "9", 1, DifficultyLevel.EASY,
                "9(sec²A - tan²A) = 9(1) = 9 કારણ કે sec²A - tan²A = 1 નિત્યસમ છે."),
            BankEntry("10", "math", "પ્રકરણ ૮: ત્રિકોણમિતિનો પરિચય", QuestionType.MCQ,
                "જો sin A = ૩/૫ હોય, તો cos A ની કિંમત કેટલી થાય?", listOf("૪/૫", "૩/૪", "૫/૪", "૧/૫"), "૪/૫", 1, DifficultyLevel.NORMAL,
                "cos²A = 1 - sin²A = 1 - (3/5)² = 1 - 9/25 = 16/25, તેથી cos A = 4/5."),
            BankEntry("10", "math", "પ્રકરણ ૮: ત્રિકોણમિતિનો પરિચય", QuestionType.FILL_BLANK,
                "sin²θ + cos²θ = ............... થાય.", emptyList(), "૧", 1, DifficultyLevel.EASY),
            BankEntry("10", "math", "પ્રકરણ ૧૦: વર્તુળ", QuestionType.MCQ,
                "વર્તુળની બહારના બિંદુમાંથી વર્તુળને વધુમાં વધુ કેટલા સ્પર્શકો દોરી શકાય?", listOf("૨", "૧", "૦", "અનંત"), "૨", 1, DifficultyLevel.EASY,
                "વર્તુળની બહારના કોઈપણ બિંદુમાંથી વર્તુળને બરાબર ૨ સ્પર્શકો દોરી શકાય અને તેમની લંબાઈ સમાન હોય છે."),
            BankEntry("10", "math", "પ્રકરણ ૧૨: પૃષ્ઠફળ અને ઘનફળ", QuestionType.MCQ,
                "r ત્રિજ્યા અને h ઊંચાઈ ધરાવતા નળાકારનું ઘનફળ શોધવાનું સૂત્ર કયું છે?", listOf("πr²h", "2πrh", "⅓ πr²h", "4/3 πr³"), "πr²h", 1, DifficultyLevel.EASY,
                "નળાકારના પાયાનું ક્ષેત્રફળ (πr²) × ઊંચાઈ (h) = πr²h."),
            BankEntry("10", "math", "પ્રકરણ ૧૩: આંકડાશાસ્ત્ર", QuestionType.MCQ,
                "મધ્યક, મધ્યસ્થ અને બહુલક વચ્ચેનો અનુભાવિક સંબંધ કયો છે?", listOf("Z = 3M - 2x̄", "Z = 2M - 3x̄", "M = 3Z - 2x̄", "x̄ = 3M - 2Z"), "Z = 3M - 2x̄", 1, DifficultyLevel.NORMAL,
                "અનુભાવિક સૂત્ર મુજબ બહુલક (Z) = 3 × મધ્યસ્થ (M) - 2 × મધ્યક (x̄) થાય છે."),
            BankEntry("10", "math", "પ્રકરણ ૧૪: સંભાવના", QuestionType.MCQ,
                "એક સમતોલ પાસાને એકવાર ઉછાળતાં અવિભાજ્ય સંખ્યા મળવાની સંભાવના કેટલી?", listOf("૧/૨", "૧/૩", "૧/૬", "૨/૩"), "૧/૨", 1, DifficultyLevel.NORMAL,
                "પાસા પરની અવિભાજ્ય સંખ્યાઓ {૨, ૩, ૫} એટલે કે ૩ છે. કુલ પરિણામો ૬ છે, માટે P = ૩/૬ = ૧/૨."),
            BankEntry("10", "math", "પ્રકરણ ૧૪: સંભાવના", QuestionType.SHORT_ANSWER,
                "જો કોઈ ઘટના E ની સંભાવના P(E) = 0.05 હોય, તો 'E નહીં' ની સંભાવના P(Ē) કેટલી થાય?", emptyList(), "P(Ē) = 1 - P(E) = 1 - 0.05 = 0.95", 2, DifficultyLevel.EASY),

            // --- વિજ્ઞાન (Science - Std 10) ---
            BankEntry("10", "science", "પ્રકરણ ૧: રાસાયણિક પ્રક્રિયાઓ અને સમીકરણો", QuestionType.MCQ,
                "ચૂનાના પથ્થર (કેલ્શિયમ કાર્બોનેટ) નું રાસાયણિક સૂત્ર કયું છે?", listOf("CaCO₃", "CaO", "Ca(OH)₂", "CaCl₂"), "CaCO₃", 1, DifficultyLevel.EASY,
                "આરસપહાણ અને ચૂનાના પથ્થરનું રાસાયણિક નામ કેલ્શિયમ કાર્બોનેટ (CaCO₃) છે."),
            BankEntry("10", "science", "પ્રકરણ ૧: રાસાયણિક પ્રક્રિયાઓ અને સમીકરણો", QuestionType.MCQ,
                "ચીપ્સના પેકેટમાં ઓક્સિડેશન અટકાવવા કયો નિષ્ક્રિય વાયુ ભરવામાં આવે છે?", listOf("નાઇટ્રોજન (N₂)", "ઓક્સિજન (O₂)", "હાઇડ્રોજન (H₂)", "કાર્બન ડાયોક્સાઇડ (CO₂)"), "નાઇટ્રોજન (N₂)", 1, DifficultyLevel.EASY,
                "ખોરાકને ખોરો થતો (Rancidity) અટકાવવા નાઇટ્રોજન જેવો નિષ્ક્રિય વાયુ ભરવામાં આવે છે."),
            BankEntry("10", "science", "પ્રકરણ ૨: એસિડ, બેઇઝ અને ક્ષાર", QuestionType.MCQ,
                "શુદ્ધ પાણીનું pH મૂલ્ય કેટલું હોય છે?", listOf("૭", "૦", "૧૪", "૧"), "૭", 1, DifficultyLevel.EASY,
                "શુદ્ધ પાણી તટસ્થ દ્રાવણ હોવાથી તેનું pH મૂલ્ય ૭ હોય છે."),
            BankEntry("10", "science", "પ્રકરણ ૨: એસિડ, બેઇઝ અને ક્ષાર", QuestionType.MCQ,
                "કીડીના ડંખમાં કયો કુદરતી એસિડ હાજર હોય છે?", listOf("મિથેનોઇક એસિડ (ફોર્મિક)", "એસિટિક એસિડ", "સાઇટ્રિક એસિડ", "ઓક્ઝેલિક એસિડ"), "મિથેનોઇક એસિડ (ફોર્મિક)", 1, DifficultyLevel.NORMAL,
                "કીડીના ડંખમાં મિથેનોઇક એસિડ હોય છે જે બળતરા પેદા કરે છે; તેના પર બેકિંગ સોડા લગાવાથી રાહત મળે છે."),
            BankEntry("10", "science", "પ્રકરણ ૩: ધાતુઓ અને અધાતુઓ", QuestionType.MCQ,
                "નીચેનામાંથી કઈ ધાતુને કેરોસીનમાં ડુબાડીને રાખવામાં આવે છે?", listOf("સોડિયમ (Na)", "લોખંડ (Fe)", "તાંબુ (Cu)", "ચાંદી (Ag)"), "સોડિયમ (Na)", 1, DifficultyLevel.EASY,
                "સોડિયમ અને પોટેશિયમ અત્યંત સક્રિય ધાતુઓ છે; હવા અને પાણી સાથે આગ પકડી લેતી હોવાથી તેને કેરોસીનમાં રખાય છે."),
            BankEntry("10", "science", "પ્રકરણ ૩: ધાતુઓ અને અધાતુઓ", QuestionType.FILL_BLANK,
                "ઓરડાના તાપમાને પ્રવાહી સ્વરૂપે મળતી એકમાત્ર ધાતુ ............... છે.", emptyList(), "પારો (મર્ક્યુરી - Hg)", 1, DifficultyLevel.EASY),
            BankEntry("10", "science", "પ્રકરણ ૪: કાર્બન અને તેના સંયોજનો", QuestionType.MCQ,
                "ઇથેન (C₂H₆) ના અણુમાં કેટલા સહસંયોજક બંધ આવેલા હોય છે?", listOf("૭", "૬", "૮", "૯"), "૭", 1, DifficultyLevel.NORMAL,
                "ઇથેનમાં ૧ C-C બંધ અને ૬ C-H બંધ મળીને કુલ ૭ સહસંયોજક એકલ બંધ હોય છે."),
            BankEntry("10", "science", "પ્રકરણ ૪: કાર્બન અને તેના સંયોજનો", QuestionType.SHORT_ANSWER,
                "ઇથેન (C₂H₆) અને ઇથીન (C₂H₄) ના બંધારણીય સૂત્રો લખો તથા સંતૃપ્ત-અસંતૃપ્ત તફાવત જણાવો.", emptyList(), "ઇથેન સંતૃપ્ત (એકલ બંધ C-C) અને ઇથીન અસંતૃપ્ત (દ્વિબંધ C=C) હાઇડ્રોકાર્બન છે.", 2, DifficultyLevel.NORMAL),
            BankEntry("10", "science", "પ્રકરણ ૫: જૈવિક ક્રિયાઓ", QuestionType.MCQ,
                "માનવ શરીરમાં મૂત્રપિંડ (કિડની) નો ગાળણ એકમ કયો છે?", listOf("મૂત્રપિંડનલિકા (Nephron)", "ચેતાકોષ (Neuron)", "વાયુકોષ્ઠ", "કર્ણક"), "મૂત્રપિંડનલિકા (Nephron)", 1, DifficultyLevel.NORMAL,
                "દરેક મૂત્રપિંડમાં લાખો સૂક્ષ્મ ગાળણ એકમો હોય છે જેને મૂત્રપિંડનલિકા (નેફ્રોન) કહે છે."),
            BankEntry("10", "science", "પ્રકરણ ૫: જૈવિક ક્રિયાઓ", QuestionType.LONG_CALCULATION,
                "મનુષ્યના હૃદયમાં થતું બેવડું રુધિરાભિસરણ તંત્ર વિગતવાર સમજાવો.", emptyList(), "ફુપ્ફુસ શિરા → ડાબું કર્ણક → ડાબું ક્ષેપક → મહાધમની → શરીર → મહાશિરા → જમણું કર્ણક → જમણું ક્ષેપક → ફુપ્ફુસ ધમની → ફેફસાં.", 3, DifficultyLevel.HARD),
            BankEntry("10", "science", "પ્રકરણ ૬: નિયંત્રણ અને સંકલન", QuestionType.MCQ,
                "માનવ શરીરમાં લોહીમાં શર્કરા (Sugar) નું નિયમન કરતો અંતઃસ્ત્રાવ કયો છે?", listOf("ઇન્સ્યુલિન", "થાયરોક્સિન", "એડ્રિનાલિન", "વૃદ્ધિ અંતઃસ્ત્રાવ"), "ઇન્સ્યુલિન", 1, DifficultyLevel.EASY,
                "સ્વાદુપિંડમાંથી ઉત્પન્ન થતું ઇન્સ્યુલિન રુધિરમાં શર્કરાનું પ્રમાણ નિયંત્રિત કરે છે; તેની ઊણપથી મધુપ્રમેહ (ડાયાબિટીસ) થાય છે."),
            BankEntry("10", "science", "પ્રકરણ ૮: આનુવંશિકતા", QuestionType.MCQ,
                "મનુષ્યના દૈહિક કોષોમાં રંગસૂત્રોની કેટલી જોડ હોય છે?", listOf("૨૩ જોડ (૪૬)", "૨૨ જોડ (૪૪)", "૪૬ જોડ", "૧૨ જોડ"), "૨૩ જોડ (૪૬)", 1, DifficultyLevel.EASY,
                "માનવ કોષોમાં કુલ ૪૬ રંગસૂત્રો એટલે કે ૨૩ જોડ હોય છે, જેમાં ૨૨ જોડ દૈહિક અને ૧ જોડ લિંગી રંગસૂત્ર હોય છે."),
            BankEntry("10", "science", "પ્રકરણ ૯: પ્રકાશ-પરાવર્તન અને વક્રીભવન", QuestionType.MCQ,
                "લેન્સના પાવરનો SI એકમ કયો છે?", listOf("ડાયોપ્ટર (D)", "મીટર", "વોટ", "વોલ્ટ"), "ડાયોપ્ટર (D)", 1, DifficultyLevel.EASY,
                "લેન્સનો પાવર P = 1/f (મીટરમાં) વડે દર્શાવાય છે અને તેનો SI એકમ ડાયોપ્ટર (D) છે."),
            BankEntry("10", "science", "પ્રકરણ ૯: પ્રકાશ-પરાવર્તન અને વક્રીભવન", QuestionType.FILL_BLANK,
                "અંતર્ગોળ અરીસાની કેન્દ્રલંબાઈ વક્રતા ત્રિજ્યા કરતાં ............... હોય છે.", emptyList(), "અડધી (f = R/2)", 1, DifficultyLevel.NORMAL),
            BankEntry("10", "science", "પ્રકરણ ૧૦: માનવ-આંખ અને રંગબેરંગી દુનિયા", QuestionType.MCQ,
                "પ્રિઝમ વડે શ્વેત પ્રકાશનું સાત ઘટક રંગોમાં વિભાજન થવાની ઘટનાને શું કહે છે?", listOf("પ્રકાશનું વિભાજન (Dispersion)", "પરાવર્તન", "વક્રીભવન", "પ્રકીર્ણન"), "પ્રકાશનું વિભાજન (Dispersion)", 1, DifficultyLevel.NORMAL,
                "કાચના પ્રિઝમમાંથી શ્વેત પ્રકાશ પસાર થતાં VIBGYOR ના સાત રંગોનો વર્ણપટ રચાય છે."),
            BankEntry("10", "science", "પ્રકરણ ૧૧: વિદ્યુત", QuestionType.MCQ,
                "વિદ્યુત અવરોધ (Resistance) નો SI એકમ કયો છે?", listOf("ઓહ્મ (Ω)", "એમ્પિયર (A)", "વોલ્ટ (V)", "કુલંબ (C)"), "ઓહ્મ (Ω)", 1, DifficultyLevel.EASY,
                "ઓહ્મના નિયમ R = V/I અનુસાર વિદ્યુત અવરોધનો SI એકમ ઓહ્મ (Ω) છે."),
            BankEntry("10", "science", "પ્રકરણ ૧૧: વિદ્યુત", QuestionType.LONG_CALCULATION,
                "ઓહ્મનો નિયમ લખીને અવરોધોના શ્રેણી જોડાણનું સમતુલ્ય અવરોધ સૂત્ર Rs = R₁ + R₂ + R₃ સાબિત કરો.", emptyList(), "V = IR; શ્રેણીમાં પ્રવાહ I સમાન રહે છે અને V = V₁ + V₂ + V₃ પરથી Rs = R₁ + R₂ + R₃.", 3, DifficultyLevel.NORMAL),
            BankEntry("10", "science", "પ્રકરણ ૧૩: આપણું પર્યાવરણ", QuestionType.MCQ,
                "ઓઝોન (O₃) સ્તર સૂર્યના કયા હાનિકારક વિકિરણોથી પૃથ્વીના સજીવોનું રક્ષણ કરે છે?", listOf("પારજાંબલી (UV) વિકિરણો", "ઇન્ફ્રારેડ વિકિરણો", "રેડિયો તરંગો", "ક્ષ-કિરણો"), "પારજાંબલી (UV) વિકિરણો", 1, DifficultyLevel.EASY,
                "સમતાપ આવરણમાં આવેલું ઓઝોન સ્તર સૂર્યના ઘાતક પારજાંબલી (UV) કિરણોને શોષી લે છે."),

            // --- સામાજિક વિજ્ઞાન (Social Science - Std 10) ---
            BankEntry("10", "social_science", "પ્રકરણ ૧: ભારતનો વારસો", QuestionType.MCQ,
                "ગુજરાતના પાટણમાં આવેલી 'રાણકી વાવ' ને UNESCO દ્વારા કયો દરજ્જો અપાયો છે?", listOf("વર્લ્ડ હેરિટેજ સાઇટ", "રાષ્ટ્રીય ઉદ્યાન", "જૈવ આરક્ષિત ક્ષેત્ર", "કૃષિ કેન્દ્ર"), "વર્લ્ડ હેરિટેજ સાઇટ", 1, DifficultyLevel.EASY,
                "સોલંકી વંશની રાણી ઉદયમતી દ્વારા નિર્મિત રાણકી વાવને UNESCO એ ૨૦૧૪ માં વર્લ્ડ હેરિટેજ સાઇટ જાહેર કરી."),
            BankEntry("10", "social_science", "પ્રકરણ ૨: ભારતનો સાંસ્કૃતિક વારસો : પરંપરાઓ", QuestionType.MCQ,
                "ભારતમાં સંગીત ક્ષેત્રે 'તૂતી-એ-હિંદ' (હિંદના પોપટ) તરીકે કોણ જાણીતું હતું?", listOf("અમીર ખુશરો", "તાનસેન", "પંડિત સારંગદેવ", "બૈજુ બાવરા"), "અમીર ખુશરો", 1, DifficultyLevel.NORMAL,
                "મધ્યકાલીન ભારતના મહાન કવિ અને સંગીતજ્ઞ અમીર ખુશરોને 'તૂતી-એ-હિંદ' તરીકે ઓળખવામાં આવે છે."),
            BankEntry("10", "social_science", "પ્રકરણ ૩: ભારતનો સાંસ્કૃતિક વારસો : શિલ્પ અને સ્થાપત્ય", QuestionType.MCQ,
                "મોઢેરાનું સુપ્રસિદ્ધ સૂર્યમંદિર કયા વંશના શાસનકાળ દરમિયાન બંધાયું હતું?", listOf("સોલંકી વંશ (ભીમદેવ-૧)", "મૌર્ય વંશ", "ગુપ્ત વંશ", "મુઘલ વંશ"), "સોલંકી વંશ (ભીમદેવ-૧)", 1, DifficultyLevel.NORMAL,
                "ઈ.સ. ૧૦૨૬ માં સોલંકી રાજા ભીમદેવ પ્રથમના સમયમાં મોઢેરાનું સૂર્યમંદિર નિર્માણ પામ્યું હતું."),
            BankEntry("10", "social_science", "પ્રકરણ ૪: ભારતનો સાહિત્યિક વારસો", QuestionType.MCQ,
                "વિશ્વપ્રસિદ્ધ પ્રાચીન વિદ્યાપીઠ 'નાલંદા' કયા રાજ્યમાં આવેલી હતી?", listOf("બિહાર", "ગુજરાત", "મધ્યપ્રદેશ", "ઉત્તર પ્રદેશ"), "બિહાર", 1, DifficultyLevel.EASY,
                "નાલંદા વિદ્યાપીઠ બિહારના પટના જિલ્લાના બડગાંવ પાસે આવેલી પ્રાચીન જ્ઞાનપીઠ હતી."),
            BankEntry("10", "social_science", "પ્રકરણ ૫: ભારતનો વિજ્ઞાન અને ટેક્નોલોજીનો વારસો", QuestionType.MCQ,
                "'ચરકસંહિતા' અને 'સુશ્રુતસંહિતા' એ કયા પ્રાચીન ભારતીય વિજ્ઞાનના ગ્રંથો છે?", listOf("વૈદકવિદ્યા અને શલ્યચિકિત્સા", "ખગોળશાસ્ત્ર", "વાસ્તુશાસ્ત્ર", "રસાયણશાસ્ત્ર"), "વૈદકવિદ્યા અને શલ્યચિકિત્સા", 1, DifficultyLevel.EASY,
                "મહર્ષિ ચરકે 'ચરકસંહિતા' અને મહર્ષિ સુશ્રુતે 'સુશ્રુતસંહિતા' (શલ્યચિકિત્સા/સર્જરી) ગ્રંથો રચ્યા."),
            BankEntry("10", "social_science", "પ્રકરણ ૮: કુદરતી સંસાધનો", QuestionType.MCQ,
                "ભારતના કુલ ક્ષેત્રફળના આશરે ૪૩% ભાગમાં કયા પ્રકારની જમીન આવેલી છે?", listOf("કાંપની જમીન", "કાળી જમીન", "રાતી જમીન", "પડખાઉ જમીન"), "કાંપની જમીન", 1, DifficultyLevel.NORMAL,
                "ભારતના વિશાળ મેદાની પ્રદેશોમાં નદીઓ દ્વારા નિક્ષેપિત ફળદ્રુપ કાંપની જમીન લગભગ ૪૩% વિસ્તારમાં ફેલાયેલી છે."),
            BankEntry("10", "social_science", "પ્રકરણ ૯: વન અને વન્યજીવ સંસાધન", QuestionType.MCQ,
                "એશિયાઈ સિંહોની વસ્તી ધરાવતું 'ગીર રાષ્ટ્રીય ઉદ્યાન' ગુજરાતના કયા વિસ્તારમાં છે?", listOf("સૌરાષ્ટ્ર (જૂનાગઢ/ગીર સોમનાથ)", "કચ્છ", "ઉત્તર ગુજરાત", "દક્ષિણ ગુજરાત"), "સૌરાષ્ટ્ર (જૂનાગઢ/ગીર સોમનાથ)", 1, DifficultyLevel.EASY,
                "ગીરનું જંગલ સમગ્ર વિશ્વમાં એશિયાઈ સિંહોનું એકમાત્ર કુદરતી નિવાસસ્થાન છે."),
            BankEntry("10", "social_science", "પ્રકરણ ૯: વન અને વન્યજીવ સંસાધન", QuestionType.FILL_BLANK,
                "સમગ્ર એશિયામાં એશિયાઈ સિંહો માત્ર ગુજરાતના ............... રાષ્ટ્રીય ઉદ્યાનમાં જ જોવા મળે છે.", emptyList(), "ગીર", 1, DifficultyLevel.EASY),
            BankEntry("10", "social_science", "પ્રકરણ ૧૦: ભારત : કૃષિ", QuestionType.MCQ,
                "ચોમાસામાં લેવાતા ડાંગર, મકાઈ, જુવાર, બાજરી અને કપાસ જેવા પાકોને કયા પાક કહેવાય છે?", listOf("ખરીફ પાક", "રવિ પાક", "જાયદ પાક", "બાગાયતી પાક"), "ખરીફ પાક", 1, DifficultyLevel.EASY,
                "જૂન-જુલાઈથી ઓક્ટોબર-નવેમ્બર (ચોમાસાની ઋતુ) દરમિયાન લેવાતા પાકને ખરીફ પાક કહે છે."),
            BankEntry("10", "social_science", "પ્રકરણ ૧૨: ભારત : ખનિજ અને શક્તિનાં સંસાધનો", QuestionType.MCQ,
                "સૌથી ઉત્તમ ગુણવત્તાનો અને સૌથી વધુ કાર્બન ધરાવતો કોલસાનો પ્રકાર કયો છે?", listOf("એન્થ્રેસાઇટ", "બિટ્યુમિનસ", "લિગ્નાઇટ", "પીટ"), "એન્થ્રેસાઇટ", 1, DifficultyLevel.NORMAL,
                "એન્થ્રેસાઇટ કોલસામાં લગભગ ૮૦-૯૦% થી વધુ કાર્બન હોય છે, જે શ્રેષ્ઠ ગુણવત્તાનો કોલસો છે."),
            BankEntry("10", "social_science", "પ્રકરણ ૧૫: આર્થિક વિકાસ", QuestionType.MCQ,
                "કોઈપણ દેશની રાષ્ટ્રીય આવકને તેની કુલ વસ્તી વડે ભાગવાથી શું પ્રાપ્ત થાય છે?", listOf("માથાદીઠ આવક", "ગરીબી રેખા", "ફુગાવો", "મૂડી સર્જન"), "માથાદીઠ આવક", 1, DifficultyLevel.EASY,
                "માથાદીઠ આવક = દેશની કુલ રાષ્ટ્રીય આવક ÷ દેશની કુલ વસ્તી."),
            BankEntry("10", "social_science", "પ્રકરણ ૧૫: આર્થિક વિકાસ", QuestionType.SHORT_ANSWER,
                "મિશ્ર અર્થતંત્રના કોઈ પણ ત્રણ લક્ષણો લખો.", emptyList(), "૧. જાહેર અને ખાનગી ક્ષેત્રનું સહઅસ્તિત્વ, ૨. ભાવતંત્ર અને સરકારી અંકુશ, ૩. ગ્રાહકોની પસંદગીનું સ્વાતંત્ર્ય.", 2, DifficultyLevel.NORMAL),
            BankEntry("10", "social_science", "પ્રકરણ ૧૮: ભાવવધારો અને ગ્રાહક જાગૃતિ", QuestionType.MCQ,
                "વિશ્વ ગ્રાહક અધિકાર દિન દર વર્ષે કઈ તારીખે ઉજવવામાં આવે છે?", listOf("૧૫ માર્ચ", "૨૪ ડિસેમ્બર", "૫ જૂન", "૧૦ ડિસેમ્બર"), "૧૫ માર્ચ", 1, DifficultyLevel.NORMAL,
                "વિશ્વ ગ્રાહક અધિકાર દિન ૧૫ માર્ચ અને ભારતમાં રાષ્ટ્રીય ગ્રાહક અધિકાર દિન ૨૪ ડિસેમ્બરે ઉજવાય છે."),

            // --- ગુજરાતી / અંગ્રેજી / સંસ્કૃત / હિન્દી (Std 10) ---
            BankEntry("10", "gujarati", "કાવ્ય ૧: વૈષ્ણવજન (નરસિંહ મહેતા)", QuestionType.MCQ,
                "'વૈષ્ણવજન તો તેને રે કહીએ' પદની રચના કોણે કરી છે?", listOf("નરસિંહ મહેતા", "મીરાંબાઈ", "દયારામ", "ગંગાસતી"), "નરસિંહ મહેતા", 1, DifficultyLevel.EASY),
            BankEntry("10", "gujarati", "પાઠ ૨: રેસનો ઘોડો (વર્ષા અડાલજા)", QuestionType.MCQ,
                "'રેસનો ઘોડો' વાર્તામાં અંકિતના પિતાનું નામ શું હતું?", listOf("સંજયભાઈ", "વિનુકાકા", "યશવંતરાય", "રમેશભાઈ"), "સંજયભાઈ", 1, DifficultyLevel.NORMAL),
            BankEntry("10", "gujarati", "કાવ્ય ૩: શીલવંત સાધુને (ગંગાસતી)", QuestionType.FILL_BLANK,
                "ગંગાસતીએ પોતાના ભજનો ............... ને સંબોધીને રચ્યા હતા.", emptyList(), "પાનબાઈ", 1, DifficultyLevel.EASY),
            BankEntry("10", "gujarati", "કાવ્ય ૩: શીલવંત સાધુને (ગંગાસતી)", QuestionType.MCQ,
                "'શીલવંત સાધુને વારે વારે નમીએ' ભજન કોને સંબોધીને રચાયું છે?", listOf("પાનબાઈ", "મીરાંબાઈ", "જશોદા", "રાધા"), "પાનબાઈ", 1, DifficultyLevel.EASY,
                "ભક્ત કવયિત્રી ગંગાસતીએ પોતાના પુત્રવધૂ અને શિષ્યા પાનબાઈને ઉપદેશ આપતાં આ ભજનો રચ્યા હતા."),
            BankEntry("10", "gujarati", "પાઠ ૪: ભૂલી ગયા પછી (રઘુવીર ચૌધરી)", QuestionType.MCQ,
                "'ભૂલી ગયા પછી' એકાંકીના લેખક કોણ છે?", listOf("રઘુવીર ચૌધરી", "પન્નાલાલ પટેલ", "ઈશ્વર પેટલીકર", "ઉમાશંકર જોશી"), "રઘુવીર ચૌધરી", 1, DifficultyLevel.NORMAL,
                "જ્ઞાનપીઠ એવોર્ડ વિજેતા સાહિત્યકાર રઘુવીર ચૌધરીએ 'ભૂલી ગયા પછી' એકાંકી લખ્યું છે."),
            BankEntry("10", "gujarati", "કાવ્ય ૫: દીકરી (અશોક ચાવડા 'બેદિલ')", QuestionType.MCQ,
                "'દીકરી' ગઝલમાં કવિ દીકરીને કયા પવિત્ર વૃક્ષની જેમ ઉછેરવાની વાત કરે છે?", listOf("સુખડ (ચંદન)", "વડ", "પીપળો", "આંબો"), "સુખડ (ચંદન)", 1, DifficultyLevel.NORMAL,
                "કવિ દીકરીને ખડકીમાં ઉછેરતી સુખડ (ચંદન)ની જેમ સ્નેહથી ઉછેરવાનું વર્ણવે છે."),
            BankEntry("10", "gujarati", "પાઠ ૬: વાઇરલ ઇન્ફેક્શન (ગુણવંત શાહ)", QuestionType.SHORT_ANSWER,
                "'વાઇરલ ઇન્ફેક્શન' નિબંધમાં લેખકે માંદગીથી બચવા કયો મુખ્ય ઉપાય સૂચવ્યો છે?", emptyList(), "યોગ્ય આહાર, નિયમિત વ્યાયામ અને સ્વચ્છ તથા તણાવમુક્ત જીવનશૈલી.", 2, DifficultyLevel.NORMAL),
            BankEntry("10", "gujarati", "કાવ્ય ૭: હું એવો ગુજરાતી (વિનોદ જોશી)", QuestionType.MCQ,
                "'હું એવો ગુજરાતી' કાવ્યના કવિ કોણ છે?", listOf("વિનોદ જોશી", "સુરેશ દલાલ", "રમેશ પારેખ", "રાજેન્દ્ર શાહ"), "વિનોદ જોશી", 1, DifficultyLevel.EASY,
                "'હું એવો ગુજરાતી' એ કવિ વિનોદ જોશીનું ગુજરાતની અસ્મિતા વ્યક્ત કરતું જાણીતું ગીતકાવ્ય છે."),
            BankEntry("10", "gujarati", "વ્યાકરણ વિભાગ", QuestionType.MCQ,
                "'સૂર્ય + ઉદય' ની સાચી સંધિ કઈ થશે?", listOf("સૂર્યોદય", "સૂર્યઉદય", "સુર્યોદય", "સૂર્યોદાય"), "સૂર્યોદય", 1, DifficultyLevel.EASY,
                "અ/આ + ઉ = ઓ (ગુણ સંધિ) નિયમ મુજબ સૂર્ય + ઉદય = સૂર્યોદય થાય છે."),

            BankEntry("10", "english", "Unit 1: Against the Odds", QuestionType.MCQ,
                "Why did residents of Taj Nagar pool in 21 lakh rupees?", listOf("To build a railway station in their village", "To build a school", "To construct a solar power plant", "To open a library"), "To build a railway station in their village", 1, DifficultyLevel.EASY),
            BankEntry("10", "english", "Unit 2: The Human Robot", QuestionType.MCQ,
                "What was the name of the robot bought by Prem Chopra?", listOf("Ram Singh - 070", "Chitti - 2.0", "Robo - 007", "Super-70"), "Ram Singh - 070", 1, DifficultyLevel.EASY),
            BankEntry("10", "english", "Unit 3: An Interview with Arun Krishnamurthy", QuestionType.FILL_BLANK,
                "Arun Krishnamurthy founded the NGO called ............... at the age of 17.", emptyList(), "EFI (Environmentalist Foundation of India)", 1, DifficultyLevel.NORMAL),
            BankEntry("10", "english", "Unit 3: An Interview with Arun Krishnamurthy", QuestionType.MCQ,
                "Which NGO did Arun Krishnamurthy found at the age of 17?", listOf("EFI (Environmentalist Foundation of India)", "WWF India", "Greenpeace India", "Narmada Bachao"), "EFI (Environmentalist Foundation of India)", 1, DifficultyLevel.NORMAL),
            BankEntry("10", "english", "Unit 4: A Wonderful Creation", QuestionType.SHORT_ANSWER,
                "Why did the Lord say that the mother's tears were a miracle?", emptyList(), "Because a mother's tears are for joy, sorrow, disappointment, love, and pride all at once.", 2, DifficultyLevel.NORMAL),
            BankEntry("10", "english", "Unit 5: Playing with Fire", QuestionType.MCQ,
                "Which city in Tamil Nadu is famous as the firework capital of India?", listOf("Sivakasi", "Madurai", "Chennai", "Coimbatore"), "Sivakasi", 1, DifficultyLevel.NORMAL),
            BankEntry("10", "english", "Unit 6: I Love You, Teacher", QuestionType.MCQ,
                "Who was Helen Keller's dedicated teacher?", listOf("Miss Anne Sullivan", "Mrs. Arthur Keller", "Florence Nightingale", "Jane Addams"), "Miss Anne Sullivan", 1, DifficultyLevel.EASY),

            BankEntry("10", "sanskrit", "પદ્ય ૧: સંવદધ્વમ્ (વેદામૃતમ્)", QuestionType.MCQ,
                "'સંગચ્છધ્વં સંવદધ્વં' મંત્ર કયા વેદમાંથી લેવામાં આવ્યો છે?", listOf("ઋગ્વેદ", "યજુર્વેદ", "સામવેદ", "અથર્વવેદ"), "ઋગ્વેદ", 1, DifficultyLevel.NORMAL),
            BankEntry("10", "sanskrit", "ગદ્ય ૨: યદ્ભવિષ્યો વિનશ્યતિ (પંચતંત્ર / હિતોપદેશ)", QuestionType.SHORT_ANSWER,
                "સરોવરમાં રહેતા ત્રણેય માછલાંનાં નામ અને તેમના સ્વભાવ લખો.", emptyList(), "૧. અનાગતવિધાતા (આવનારી આફતનો ઉપાય પહેલેથી કરે), ૨. પ્રત્યુત્પન્નમતિ (ત્વરિત બુદ્ધિવાળું), ૩. યદ્ભવિષ્ય (નસીબ પર છોડનાર).", 2, DifficultyLevel.NORMAL),
            BankEntry("10", "sanskrit", "ગદ્ય ૨: યદ્ભવિષ્યો વિનશ્યતિ", QuestionType.MCQ,
                "ત્રણેય માછલાંમાં અંતે કોનો વિનાશ થયો?", listOf("યદ્ભવિષ્યનો", "અનાગતવિધાતાનો", "પ્રત્યુત્પન્નમતિનો", "સરોવરનો"), "યદ્ભવિષ્યનો", 1, DifficultyLevel.EASY),
            BankEntry("10", "sanskrit", "પદ્ય ૩: સ્વસ્થવૃત્તં સમાચર", QuestionType.MCQ,
                "'શરીરમાદ્યં ખલુ ધર્મસાધનમ્' કયા મહાકવિનું વાક્ય છે?", listOf("મહાકવિ કાલિદાસ", "મહાકવિ ભાસ", "બાણભટ્ટ", "ભવભૂતિ"), "મહાકવિ કાલિદાસ", 1, DifficultyLevel.NORMAL),
            BankEntry("10", "sanskrit", "ગદ્ય ૪: જનાર્દનસ્ય પશ્ચિમઃ સંદેશઃ", QuestionType.MCQ,
                "દૂત ઘટોત્કચ નાટકના રચયિતા કોણ છે?", listOf("મહાકવિ ભાસ", "કાલિદાસ", "શૂદ્રક", "વિશાખદત્ત"), "મહાકવિ ભાસ", 1, DifficultyLevel.NORMAL),

            BankEntry("10", "hindi", "पाठ १: प्रभु जी तुम चंदन हम पानी (रैदास)", QuestionType.MCQ,
                "'प्रभु जी तुम चंदन हम पानी' पद के रचयिता कौन हैं?", listOf("संत रैदास", "कबीरदास", "तुलसीदास", "सूरदास"), "संत रैदास", 1, DifficultyLevel.EASY),
            BankEntry("10", "hindi", "पाठ २: बूढ़ी काकी (प्रेमचंद)", QuestionType.MCQ,
                "'बूढ़ी काकी' कहानी के लेखक कौन हैं?", listOf("मुंशी प्रेमचंद", "जयशंकर प्रसाद", "महादेवी वर्मा", "सुदर्शन"), "मुंशी प्रेमचंद", 1, DifficultyLevel.EASY),
            BankEntry("10", "hindi", "पाठ ३: सवैये (रसखान)", QuestionType.MCQ,
                "कवि रसखान किसकी अनन्य भक्ति के लिए प्रसिद्ध हैं?", listOf("श्रीकृष्ण", "श्रीराम", "शिव", "विष्णु"), "श्रीकृष्ण", 1, DifficultyLevel.EASY),
            BankEntry("10", "hindi", "पाठ २: बूढ़ी काकी (प्रेमचंद)", QuestionType.SHORT_ANSWER,
                "'बूढ़ी काकी' कहानी में काकी के प्रति किसका व्यवहार सबसे स्नेहपूर्ण था?", emptyList(), "लाड़ली का (बुद्धिराम की छोटी बेटी ने अपने हिस्से की पूड़ियाँ काकी को दीं)।", 2, DifficultyLevel.NORMAL),

            // =========================================================
            // ધોરણ ૧૧ (STD 11 GSEB ઉચ્ચતર માધ્યમિક - Math, Phy, Chem, Bio, Eco, Guj, Eng)
            // =========================================================
            BankEntry("11", "math", "પ્રકરણ ૧: ગણ (Sets)", QuestionType.MCQ,
                "જો ગણ A માં n(A) = 3 ઘટકો હોય, તો તેના ઘાત ગણ P(A) માં કેટલા ઘટકો હશે?", listOf("8", "6", "9", "3"), "8", 1, DifficultyLevel.EASY),
            BankEntry("11", "math", "પ્રકરણ ૩: ત્રિકોણમિતીય વિધેયો (Trigonometric Functions)", QuestionType.MCQ,
                "π રેડિયન બરાબર કેટલા અંશ (Degree) થાય?", listOf("180°", "90°", "360°", "270°"), "180°", 1, DifficultyLevel.EASY),
            BankEntry("11", "math", "પ્રકરણ ૪: સંકર સંખ્યાઓ અને દ્વિઘાત સમીકરણો", QuestionType.FILL_BLANK,
                "જો z = 3 + 4i હોય, તો તેનો માનાંક |z| = ............... થાય.", emptyList(), "5", 1, DifficultyLevel.NORMAL),
            BankEntry("11", "math", "પ્રકરણ ૧૨: લક્ષ અને વિકલન (Limits & Derivatives)", QuestionType.LONG_CALCULATION,
                "લક્ષનું મૂલ્ય શોધો: lim(x→2) (x³ - 8)/(x - 2) અને f(x) = x⁴ + 3x² નું વિકલિત શોધો.", emptyList(), "lim = 3·(2)² = 12; f'(x) = 4x³ + 6x", 3, DifficultyLevel.HARD),

            BankEntry("11", "physics", "પ્રકરણ ૧: એકમો અને માપન (Units & Measurements)", QuestionType.MCQ,
                "બળ (Force) નું પારિમાણિક સૂત્ર કયું છે?", listOf("[M¹L¹T⁻²]", "[M¹L²T⁻²]", "[M⁰L¹T⁻¹]", "[M¹L¹T⁻¹]"), "[M¹L¹T⁻²]", 1, DifficultyLevel.EASY),
            BankEntry("11", "physics", "પ્રકરણ ૭: ગુરુત્વાકર્ષણ (Gravitation)", QuestionType.MCQ,
                "પૃથ્વીની સપાટી પરથી પદાર્થની નિષ્ક્રમણ ઝડપ (Escape Speed) આશરે કેટલી હોય છે?", listOf("11.2 km/s", "9.8 km/s", "7.9 km/s", "33.2 km/s"), "11.2 km/s", 1, DifficultyLevel.NORMAL),
            BankEntry("11", "physics", "પ્રકરણ ૨: સુરેખ પથ પર ગતિ (Motion in a Straight Line)", QuestionType.FILL_BLANK,
                "વેગ-સમય (v-t) આલેખનો ઢાળ પદાર્થનો ............... દર્શાવે છે.", emptyList(), "પ્રવેગ (Acceleration)", 1, DifficultyLevel.NORMAL),
            BankEntry("11", "physics", "પ્રકરણ ૪: ગતિના નિયમો (Laws of Motion)", QuestionType.LONG_CALCULATION,
                "ન્યૂટનના ગતિનો બીજો નિયમ જણાવી રેખીય વેગમાન સંરક્ષણનો નિયમ સાબિત કરો.", emptyList(), "F_ext = dp/dt; જો F_ext = 0 હોય તો p₁ + p₂ = અચળ રહે છે.", 3, DifficultyLevel.HARD),

            BankEntry("11", "chemistry", "પ્રકરણ ૧: રસાયણવિજ્ઞાનની કેટલીક પાયાની સંકલ્પનાઓ", QuestionType.MCQ,
                "નીચેનામાંથી કયો સાંદ્રતા એકમ તાપમાન પર આધાર રાખતો નથી?", listOf("મોલાલિટી (m)", "મોલારિટી (M)", "નોર્માલિટી (N)", "કદ ટકાવારી (% v/v)"), "મોલાલિટી (m)", 1, DifficultyLevel.NORMAL),
            BankEntry("11", "chemistry", "પ્રકરણ ૩: તત્વોનું વર્ગીકરણ અને ગુણધર્મોમાં આવર્તિતા", QuestionType.MCQ,
                "આધુનિક આવર્ત કોષ્ટકમાં સૌથી વધુ વિદ્યુતઋણ તત્વ કયું છે?", listOf("ફ્લોરિન (F)", "ક્લોરિન (Cl)", "ઓક્સિજન (O)", "નાઇટ્રોજન (N)"), "ફ્લોરિન (F)", 1, DifficultyLevel.EASY),
            BankEntry("11", "chemistry", "પ્રકરણ ૨: પરમાણુનું બંધારણ (Structure of Atom)", QuestionType.SHORT_ANSWER,
                "પૌલીનો નિષેધ નિયમ અને હુંડનો નિયમ ઉદાહરણ સાથે સમજાવો.", emptyList(), "પૌલી: એક કક્ષકમાં વધુમાં વધુ ૨ વિરુદ્ધ સ્પિન ઇલેક્ટ્રોન રહી શકે; હુંડ: સમાન ઊર્જાવાળી કક્ષકોમાં પ્રથમ અયુગ્મિત ગોઠવણી થાય.", 2, DifficultyLevel.NORMAL),

            BankEntry("11", "biology", "પ્રકરણ ૧: સજીવ વિશ્વ અને જૈવિક વર્ગીકરણ", QuestionType.MCQ,
                "પાંચ સૃષ્ટિ વર્ગીકરણ પદ્ધતિ (Five Kingdom Classification) કોણે આપી હતી?", listOf("આર. એચ. વ્હિટેકર", "કેરોલસ લિનિયસ", "રોબર્ટ હૂક", "અર્ન્સ્ટ હેકલ"), "આર. એચ. વ્હિટેકર", 1, DifficultyLevel.EASY),
            BankEntry("11", "biology", "પ્રકરણ ૮: કોષ: જીવનનો એકમ (Cell: The Unit of Life)", QuestionType.FILL_BLANK,
                "કોષરસપટલનું 'ફ્લૂઇડ મોઝેઇક મોડેલ' ૧૯૭૨ માં ............... અને નિકોલસને આપ્યું હતું.", emptyList(), "સિંગર", 1, DifficultyLevel.NORMAL),
            BankEntry("11", "economics", "પ્રકરણ ૧: અર્થશાસ્ત્ર વિષય-પ્રવેશ", QuestionType.MCQ,
                "'વેલ્થ ઓફ નેશન્સ' (1776) પુસ્તકના લેખક કોણ છે?", listOf("એડમ સ્મિથ", "આલ્ફ્રેડ માર્શલ", "લિયોનેલ રોબિન્સ", "કૌટિલ્ય"), "એડમ સ્મિથ", 1, DifficultyLevel.EASY),
            BankEntry("11", "economics", "પ્રકરણ ૩: માંગ (Demand)", QuestionType.SHORT_ANSWER,
                "માંગનો નિયમ જણાવી તેના બે અપવાદો લખો.", emptyList(), "અન્ય પરિબળો યથાવત રહેતાં કિંમત ઘટતાં માંગ વધે અને કિંમત વધતાં માંગ ઘટે. અપવાદો: ગિફન વસ્તુઓ, પ્રતિષ્ઠામૂલ્ય ધરાવતી વસ્તુઓ.", 2, DifficultyLevel.NORMAL),
            BankEntry("11", "gujarati", "પાઠ ૨: પોસ્ટ ઓફિસ (ગૌરીશંકર જોશી 'ધૂમકેતુ')", QuestionType.MCQ,
                "'પોસ્ટ ઓફિસ' નવલિકામાં કોચમેન અલી ડોસો કોના પત્રની રાહ જોતા હતા?", listOf("દીકરી મરિયમ", "પુત્ર અમૃત", "પત્ની રમા", "મિત્ર લક્ષ્મીદાસ"), "દીકરી મરિયમ", 1, DifficultyLevel.EASY),
            BankEntry("11", "english", "Unit 1: The Journey of My Life: From Earth to Everest", QuestionType.MCQ,
                "Who became the first female amputee in the world to climb Mount Everest?", listOf("Arunima Sinha", "Bachendri Pal", "Santosh Yadav", "Premlata Agarwal"), "Arunima Sinha", 1, DifficultyLevel.EASY),

            // =========================================================
            // ધોરણ ૧૨ (STD 12 GSEB HSC બોર્ડ - Math, Phy, Chem, Bio, Eco, BA, Guj, Eng)
            // =========================================================
            BankEntry("12", "math", "પ્રકરણ ૪: નિશ્ચાયક (Determinants)", QuestionType.MCQ,
                "જો A એ 3 × 3 કક્ષાનો ચોરસ શ્રેણિક હોય, તો |2A| બરાબર શું થાય?", listOf("8|A|", "2|A|", "4|A|", "6|A|"), "8|A|", 1, DifficultyLevel.NORMAL),
            BankEntry("12", "math", "પ્રકરણ ૭: સંકલન (Integrals)", QuestionType.MCQ,
                "∫ sec²x dx નું સંકલન શું થાય?", listOf("tan x + c", "sec x + c", "-cot x + c", "log|sec x| + c"), "tan x + c", 1, DifficultyLevel.EASY),
            BankEntry("12", "math", "પ્રકરણ ૧: સંબંધ અને વિધેય (Relations & Functions)", QuestionType.FILL_BLANK,
                "જે સંબંધ સ્વવાચક, સંમિત અને પરંપરિત ત્રણેય હોય તેને ............... સંબંધ કહેવાય છે.", emptyList(), "સામ્ય (Equivalence)", 1, DifficultyLevel.EASY),
            BankEntry("12", "math", "પ્રકરણ ૩: શ્રેણિક (Matrices)", QuestionType.LONG_CALCULATION,
                "જો A = [2 3; 1 4] અને B = [1 0; 2 5] હોય, તો AB અને (AB)' શોધી ચકાસો કે (AB)' = B'A'.", emptyList(), "AB = [8 15; 9 20]; (AB)' = [8 9; 15 20] = B'A'.", 3, DifficultyLevel.HARD),

            BankEntry("12", "physics", "પ્રકરણ ૩: પ્રવાહ વિદ્યુત (Current Electricity)", QuestionType.MCQ,
                "કિર્ચોફનો પ્રથમ (જંક્શન) નિયમ કયા સંરક્ષણના નિયમ પર આધારિત છે?", listOf("વિદ્યુતભાર સંરક્ષણ", "ઊર્જા સંરક્ષણ", "વેગમાન સંરક્ષણ", "દળ સંરક્ષણ"), "વિદ્યુતભાર સંરક્ષણ", 1, DifficultyLevel.EASY),
            BankEntry("12", "physics", "પ્રકરણ ૯: કિરણ પ્રકાશશાસ્ત્ર (Ray Optics)", QuestionType.MCQ,
                "ઓપ્ટિકલ ફાઇબર કયા ભૌતિક સિદ્ધાંત પર કાર્ય કરે છે?", listOf("પૂર્ણ આંતરિક પરાવર્તન (TIR)", "વ્યતિકરણ", "વિવર્તન", "ધ્રુવીભવન"), "પૂર્ણ આંતરિક પરાવર્તન (TIR)", 1, DifficultyLevel.EASY),
            BankEntry("12", "physics", "પ્રકરણ ૧: વિદ્યુતભારો અને ક્ષેત્રો", QuestionType.LONG_CALCULATION,
                "ગોસનો નિયમ લખી અનંત લંબાઈના સમાન રીતે વિદ્યુતભારિત સુરેખ તાર વડે ઉદભવતા વિદ્યુતક્ષેત્રનું સૂત્ર E = λ/(2πε₀r) તારવો.", emptyList(), "Φ = E(2πrl) = λl/ε₀ ⟹ E = λ / (2πε₀r).", 3, DifficultyLevel.HARD),

            BankEntry("12", "chemistry", "પ્રકરણ ૨: વિદ્યુતરસાયણવિજ્ઞાન (Electrochemistry)", QuestionType.MCQ,
                "૧ ફેરાડે (1 F) વિદ્યુતભારનું મૂલ્ય આશરે કેટલું હોય છે?", listOf("96500 C/mol", "6.022 × 10²³ C", "1.6 × 10⁻¹⁹ C", "8.314 C"), "96500 C/mol", 1, DifficultyLevel.EASY),
            BankEntry("12", "chemistry", "પ્રકરણ ૬: હેલોઆલ્કેન અને હેલોએરિન સંયોજનો", QuestionType.MCQ,
                "SN1 પ્રક્રિયા માટે આલ્કાઇલ હેલાઇડની પ્રતિક્રિયાત્મકતાનો સાચો ક્રમ કયો છે?", listOf("3° > 2° > 1°", "1° > 2° > 3°", "2° > 3° > 1°", "1° > 3° > 2°"), "3° > 2° > 1°", 1, DifficultyLevel.NORMAL),
            BankEntry("12", "chemistry", "પ્રકરણ ૧: દ્રાવણો (Solutions)", QuestionType.SHORT_ANSWER,
                "હેન્રીનો નિયમ અને રાઉલ્ટનો નિયમ લખો તથા ઉત્કલનબિંદુ ઉન્નયનનું સૂત્ર જણાવો.", emptyList(), "હેન્રી: p = K_H·x; રાઉલ્ટ: p₁ = p₁°·x₁; ΔT_b = K_b·m.", 2, DifficultyLevel.NORMAL),

            BankEntry("12", "biology", "પ્રકરણ ૧: સપુષ્પી વનસ્પતિઓમાં લિંગી પ્રજનન", QuestionType.MCQ,
                "આવૃત બીજધારી વનસ્પતિઓમાં ભ્રૂણપોષ (Endosperm) ની પ્લોઇડી શું હોય છે?", listOf("ત્રિકીય (3n)", "એકકીય (n)", "દ્વિકીય (2n)", "ચતુષ્કીય (4n)"), "ત્રિકીય (3n)", 1, DifficultyLevel.NORMAL),
            BankEntry("12", "biology", "પ્રકરણ ૪: આનુવંશિકતા અને ભિન્નતાના સિદ્ધાંતો", QuestionType.FILL_BLANK,
                "મેન્ડેલના દ્વિસંકરણ પ્રયોગમાં F2 પેઢીનું સ્વરૂપ પ્રકાર પ્રમાણ ............... મળે છે.", emptyList(), "9 : 3 : 3 : 1", 1, DifficultyLevel.NORMAL),

            BankEntry("12", "economics", "પ્રકરણ ૨: વૃદ્ધિ અને વિકાસના નિર્દેશકો", QuestionType.MCQ,
                "માનવ વિકાસ આંક (HDI) નું મૂલ્ય કેટલાની વચ્ચે હોય છે?", listOf("૦ થી ૧", "૦ થી ૧૦૦", "૧ થી ૧૦", "-૧ થી +૧"), "૦ થી ૧", 1, DifficultyLevel.EASY),
            BankEntry("12", "economics", "પ્રકરણ ૩: નાણું અને ફુગાવો (Money & Inflation)", QuestionType.SHORT_ANSWER,
                "નાણાંના મુખ્ય ત્રણ કાર્યો જણાવો અને ફુગાવાની વ્યાખ્યા લખો.", emptyList(), "કાર્યો: વિનિમયનું માધ્યમ, મૂલ્યનું સંગ્રાહક, મૂલ્યનું માપદંડ. ફુગાવો: અર્થતંત્રના બધા ક્ષેત્રોમાં ભાવમાં થતો સતત અને સાર્વત્રિક વધારો.", 2, DifficultyLevel.NORMAL),

            BankEntry("12", "commerce", "પ્રકરણ ૨: સંચાલનના સિદ્ધાંતો", QuestionType.MCQ,
                "વૈજ્ઞાનિક સંચાલનના સિદ્ધાંતના પિતા તરીકે કોણ ઓળખાય છે?", listOf("ફેડરિક વિન્સલો ટેલર", "હેન્રી ફેયોલ", "પીટર એફ. ડ્રકર", "લ્યુથર ગ્યુલિક"), "ફેડરિક વિન્સલો ટેલર", 1, DifficultyLevel.EASY),
            BankEntry("12", "commerce", "પ્રકરણ ૧: સંચાલનનું સ્વરૂપ અને મહત્વ", QuestionType.FILL_BLANK,
                "............... એ સંચાલનનો આત્મા ગણાય છે અને આયોજન એ પ્રથમ કાર્ય છે.", emptyList(), "સંકલન", 1, DifficultyLevel.NORMAL),

            BankEntry("12", "gujarati", "કાવ્ય ૧: અખિલ બ્રહ્માંડમાં (નરસિંહ મહેતા)", QuestionType.MCQ,
                "'અખિલ બ્રહ્માંડમાં' પદમાં કવિએ ઈશ્વરની સર્વવ્યાપકતા સમજાવવા શેનું દૃષ્ટાંત આપ્યું છે?", listOf("સોનું અને ઘરેણાં", "નદી અને સાગર", "માટી અને ઘડો", "ફૂલ અને સુગંધ"), "સોનું અને ઘરેણાં", 1, DifficultyLevel.EASY),
            BankEntry("12", "english", "Unit 1: Can You Install Love? & Sunrise on the Kangchenjunga", QuestionType.MCQ,
                "In 'Can You Install Love?', which files must be deleted before installing LOVE?", listOf("PASTHURT.EXE & GRUDGE.EXE", "SMILE.EXE", "HOPE.DOC", "KINDNESS.EXE"), "PASTHURT.EXE & GRUDGE.EXE", 1, DifficultyLevel.EASY)
        )
    }

    /**
     * Checks whether a question's chapter matches the selected textbook chapters.
     */
    private fun chapterMatches(questionChapter: String, targetChapters: List<Chapter>): Boolean {
        if (targetChapters.isEmpty()) return true
        val qNumRegex = Regex("""(પ્રકરણ|Unit|પાઠ|કાવ્ય|પદ્ય|ગદ્ય|पाठ)\s*([\d૦-૯]+)""", RegexOption.IGNORE_CASE)
        fun normalizeNum(raw: String?): String? = raw?.map { ch ->
            when (ch) {
                '૦' -> '0'; '૧' -> '1'; '૨' -> '2'; '૩' -> '3'; '૪' -> '4'
                '૫' -> '5'; '૬' -> '6'; '૭' -> '7'; '૮' -> '8'; '૯' -> '9'
                else -> ch
            }
        }?.joinToString("")

        val qNum = normalizeNum(qNumRegex.find(questionChapter)?.groupValues?.getOrNull(2))
        return targetChapters.any { ch ->
            if (ch.title.equals(questionChapter, ignoreCase = true) ||
                ch.title.contains(questionChapter, ignoreCase = true) ||
                questionChapter.contains(ch.title, ignoreCase = true)
            ) {
                true
            } else if (qNum != null) {
                val cNum = normalizeNum(qNumRegex.find(ch.title)?.groupValues?.getOrNull(2))
                cNum == qNum
            } else {
                false
            }
        }
    }

    /**
     * Returns textbook-verified PaperQuestions strictly for the given standard, subject category, and chapters.
     */
    fun getPaperQuestions(
        normStd: String,
        subjectCategory: String,
        standardLabel: String,
        subjectName: String,
        targetChapters: List<Chapter>,
        isAllChapters: Boolean
    ): List<PaperQuestion> {
        return entries
            .filter { it.normStd == normStd && it.subjectCategory == subjectCategory }
            .filter { isAllChapters || chapterMatches(it.chapter, targetChapters) }
            .map { e ->
                PaperQuestion(
                    standard = standardLabel,
                    subjectCategory = subjectCategory,
                    subjectName = subjectName,
                    chapter = e.chapter,
                    type = e.type,
                    questionText = e.questionText,
                    options = e.options,
                    correctAnswer = e.correctAnswer,
                    marks = e.marks,
                    difficulty = e.difficulty
                )
            }
    }

    /**
     * Returns verified MCQ Question objects for online practice tests across any standard (1-12),
     * with options shuffled so the correct answer position varies naturally.
     */
    fun getPracticeQuizQuestions(normStd: String, subjectCategory: String): List<Question> {
        return entries
            .filter { it.normStd == normStd && it.subjectCategory == subjectCategory && it.type == QuestionType.MCQ && it.options.size >= 2 }
            .map { e ->
                val shuffledOptions = e.options.shuffled()
                val ansIdx = shuffledOptions.indexOfFirst { it == e.correctAnswer }.let { if (it >= 0) it else 0 }
                val exp = e.explanation.ifBlank { "${e.chapter} (GSEB પાઠ્યપુસ્તક): સાચો જવાબ '${e.correctAnswer}' છે." }
                Question(
                    text = e.questionText,
                    options = shuffledOptions,
                    correctAnswerIndex = ansIdx,
                    explanation = exp
                )
            }
    }

    /**
     * Returns Swadhyay Q&A pairs mapped to a specific chapter for StudyMaterialScreen.
     */
    fun getSwadhyayForChapter(normStd: String, subjectCategory: String, chapterTitle: String): List<Pair<String, String>> {
        val dummyChapter = listOf(Chapter(id = "", title = chapterTitle, topics = emptyList()))
        return entries
            .filter { it.normStd == normStd && it.subjectCategory == subjectCategory }
            .filter { chapterMatches(it.chapter, dummyChapter) }
            .map { e ->
                val qPrefix = when (e.type) {
                    QuestionType.MCQ -> "[MCQ] "
                    QuestionType.FILL_BLANK -> "[ખાલી જગ્યા] "
                    QuestionType.SHORT_ANSWER -> "[ટૂંકો પ્રશ્ન] "
                    QuestionType.LONG_CALCULATION -> "[સવિસ્તર / દાખલો] "
                }
                "$qPrefix${e.questionText}" to e.correctAnswer
            }
    }
}
