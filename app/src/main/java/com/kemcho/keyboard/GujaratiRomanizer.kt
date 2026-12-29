package com.kemcho.keyboard

/**
 * Reverse Transliteration engine: converts Gujarati Unicode (U+0A80–U+0AFF)
 * into natural, conversational Romanized Gujarati (English letters only).
 *
 * Uses a 500+ word everyday WhatsApp dictionary plus right-to-left Ohala
 * schwa deletion so unseen words like "સરખું" -> "sarkhu", "કરવા" -> "karva",
 * "ગમતું" -> "gamtu", "તકલીફ" -> "taklif", "ચમકતી" -> "chamakti", and
 * "અટકવું" -> "atakvu" transliterate accurately with zero academic IAST diacritics.
 */
object GujaratiRomanizer {

    enum class Mode {
        CASUAL,
        FORMAL
    }

    private const val VIRAMA = '\u0ACD'       // ્
    private const val ANUSVARA = '\u0A82'     // ં
    private const val CHANDRABINDU = '\u0A81' // ઁ
    private const val VISARGA = '\u0A83'      // ઃ
    private const val NUKTA = '\u0ABC'        // ઼
    private const val DANDA = '\u0964'        // ।
    private const val DOUBLE_DANDA = '\u0965' // ॥

    private val LABIAL_CONSONANTS = setOf(
        '\u0AAA', // પ
        '\u0AAB', // ફ
        '\u0AAC', // બ
        '\u0AAD', // ભ
        '\u0AAE'  // મ
    )

    private val NASAL_CONSONANTS = setOf(
        '\u0AA8', // ન
        '\u0AAE', // મ
        '\u0AA3', // ણ
        '\u0A99', // ઙ
        '\u0A9E'  // ઞ
    )

    private val INDEPENDENT_VOWELS_CASUAL = hashMapOf(
        '\u0A85' to "a",   // અ
        '\u0A86' to "aa",  // આ
        '\u0A87' to "i",   // ઇ
        '\u0A88' to "i",   // ઈ
        '\u0A89' to "u",   // ઉ
        '\u0A8A' to "u",   // ઊ
        '\u0A8B' to "ru",  // ઋ
        '\u0A8C' to "lu",  // ઌ
        '\u0A8D' to "e",   // ઍ
        '\u0A8F' to "e",   // એ
        '\u0A90' to "ai",  // ઐ
        '\u0A91' to "o",   // ઑ
        '\u0A93' to "o",   // ઓ
        '\u0A94' to "au",  // ઔ
        '\u0AE0' to "ru"   // ૠ
    )

    private val INDEPENDENT_VOWELS_FORMAL = hashMapOf(
        '\u0A85' to "a",
        '\u0A86' to "aa",
        '\u0A87' to "i",
        '\u0A88' to "ee",
        '\u0A89' to "u",
        '\u0A8A' to "oo",
        '\u0A8B' to "ru",
        '\u0A8C' to "lu",
        '\u0A8D' to "ae",
        '\u0A8F' to "e",
        '\u0A90' to "ai",
        '\u0A91' to "ao",
        '\u0A93' to "o",
        '\u0A94' to "au",
        '\u0AE0' to "ru"
    )

    private val MATRAS_CASUAL = hashMapOf(
        '\u0ABE' to "a",   // ા
        '\u0ABF' to "i",   // િ
        '\u0AC0' to "i",   // ી
        '\u0AC1' to "u",   // ુ
        '\u0AC2' to "u",   // ૂ
        '\u0AC3' to "ru",  // ૃ
        '\u0AC4' to "ru",  // ૄ
        '\u0AC5' to "e",   // ૅ
        '\u0AC7' to "e",   // ે
        '\u0AC8' to "ai",  // ૈ
        '\u0AC9' to "o",   // ૉ
        '\u0ACB' to "o",   // ો
        '\u0ACC' to "au"   // ૌ
    )

    private val MATRAS_FORMAL = hashMapOf(
        '\u0ABE' to "aa",
        '\u0ABF' to "i",
        '\u0AC0' to "ee",
        '\u0AC1' to "u",
        '\u0AC2' to "oo",
        '\u0AC3' to "ru",
        '\u0AC4' to "ru",
        '\u0AC5' to "ae",
        '\u0AC7' to "e",
        '\u0AC8' to "ai",
        '\u0AC9' to "ao",
        '\u0ACB' to "o",
        '\u0ACC' to "au"
    )

    private val CONSONANTS_CASUAL = hashMapOf(
        '\u0A95' to "k",   // ક
        '\u0A96' to "kh",  // ખ
        '\u0A97' to "g",   // ગ
        '\u0A98' to "gh",  // ઘ
        '\u0A99' to "ng",  // ઙ
        '\u0A9A' to "ch",  // ચ
        '\u0A9B' to "ch",  // છ (casual chat: cho, che, chu)
        '\u0A9C' to "j",   // જ
        '\u0A9D' to "jh",  // ઝ
        '\u0A9E' to "ny",  // ઞ
        '\u0A9F' to "t",   // ટ
        '\u0AA0' to "th",  // ઠ
        '\u0AA1' to "d",   // ડ
        '\u0AA2' to "dh",  // ઢ
        '\u0AA3' to "n",   // ણ
        '\u0AA4' to "t",   // ત
        '\u0AA5' to "th",  // થ
        '\u0AA6' to "d",   // દ
        '\u0AA7' to "dh",  // ધ
        '\u0AA8' to "n",   // ન
        '\u0AAA' to "p",   // પ
        '\u0AAB' to "f",   // ફ
        '\u0AAC' to "b",   // બ
        '\u0AAD' to "bh",  // ભ
        '\u0AAE' to "m",   // મ
        '\u0AAF' to "y",   // ય
        '\u0AB0' to "r",   // ર
        '\u0AB2' to "l",   // લ
        '\u0AB3' to "l",   // ળ
        '\u0AB5' to "v",   // વ
        '\u0AB6' to "sh",  // શ
        '\u0AB7' to "sh",  // ષ
        '\u0AB8' to "s",   // સ
        '\u0AB9' to "h"    // હ
    )

    private val CONSONANTS_FORMAL = hashMapOf(
        '\u0A95' to "k",
        '\u0A96' to "kh",
        '\u0A97' to "g",
        '\u0A98' to "gh",
        '\u0A99' to "ng",
        '\u0A9A' to "ch",
        '\u0A9B' to "chh", // છ (formal phonetic: chho, chhe, chhu)
        '\u0A9C' to "j",
        '\u0A9D' to "jh",
        '\u0A9E' to "ny",
        '\u0A9F' to "t",
        '\u0AA0' to "th",
        '\u0AA1' to "d",
        '\u0AA2' to "dh",
        '\u0AA3' to "n",
        '\u0AA4' to "t",
        '\u0AA5' to "th",
        '\u0AA6' to "d",
        '\u0AA7' to "dh",
        '\u0AA8' to "n",
        '\u0AAA' to "p",
        '\u0AAB' to "ph",
        '\u0AAC' to "b",
        '\u0AAD' to "bh",
        '\u0AAE' to "m",
        '\u0AAF' to "y",
        '\u0AB0' to "r",
        '\u0AB2' to "l",
        '\u0AB3' to "l",
        '\u0AB5' to "v",
        '\u0AB6' to "sh",
        '\u0AB7' to "sh",
        '\u0AB8' to "s",
        '\u0AB9' to "h"
    )

    private val DIGITS = hashMapOf(
        '\u0AE6' to '0',
        '\u0AE7' to '1',
        '\u0AE8' to '2',
        '\u0AE9' to '3',
        '\u0AEA' to '4',
        '\u0AEB' to '5',
        '\u0AEC' to '6',
        '\u0AED' to '7',
        '\u0AEE' to '8',
        '\u0AEF' to '9'
    )

    /**
     * 500+ high-frequency everyday Gujarati WhatsApp/chat words mapped to
     * natural Casual Romanized spellings.
     */
    val CASUAL_DICTIONARY: HashMap<String, String> = hashMapOf(
        // Pronouns & demonstratives (disambiguating આ vs અ)
        "હું" to "hu",
        "તમે" to "tame",
        "તું" to "tu",
        "તમને" to "tamne",
        "તને" to "tane",
        "મને" to "mane",
        "આપણે" to "aapne",
        "અમે" to "ame",
        "અમને" to "amne",
        "તે" to "te",
        "તેઓ" to "teo",
        "તેને" to "tene",
        "તેમને" to "temne",
        "આ" to "aa",
        "આને" to "aane",
        "આમાં" to "aama",
        "આનો" to "aano",
        "આની" to "aani",
        "આના" to "aana",
        "આનું" to "aanu",
        "એ" to "e",
        "એને" to "ene",
        "એમાં" to "ema",
        "એનો" to "eno",
        "એની" to "eni",
        "એના" to "ena",
        "એનું" to "enu",
        "જે" to "je",
        "જેને" to "jene",
        "જેમાં" to "jema",
        "જેનો" to "jeno",
        "જેની" to "jeni",
        "જેના" to "jena",
        "જેનું" to "jenu",
        "જેવું" to "jevu",
        "તેવું" to "tevu",
        "એવું" to "evu",
        "મારું" to "maru",
        "મારો" to "maro",
        "મારી" to "mari",
        "મારા" to "mara",
        "તારું" to "taru",
        "તારો" to "taro",
        "તારી" to "tari",
        "તારા" to "tara",
        "તમારું" to "tamaru",
        "તમારો" to "tamaro",
        "તમારી" to "tamari",
        "તમારા" to "tamara",
        "અમારું" to "amaru",
        "અમારો" to "amaro",
        "અમારી" to "amari",
        "અમારા" to "amara",
        "આપણું" to "aapnu",
        "આપણો" to "aapno",
        "આપણી" to "aapni",
        "આપણા" to "aapna",
        "કોઈ" to "koi",
        "કોઈક" to "koik",
        "કોણે" to "kone",
        "કોનું" to "konu",
        "કોનો" to "kono",
        "કોની" to "koni",
        "કંઈ" to "kai",
        "કઈ" to "kai",
        "કયો" to "kayo",
        "કયા" to "kaya",
        "કયું" to "kayu",

        // Core verbs "to be" & helpers
        "છે" to "che",
        "છો" to "cho",
        "છું" to "chu",
        "છીએ" to "chie",
        "નથી" to "nathi",
        "નહીં" to "nahi",
        "નહિ" to "nahi",
        "ન" to "na",
        "હતું" to "hatu",
        "હતો" to "hato",
        "હતી" to "hati",
        "હતા" to "hata",
        "હશે" to "hashe",
        "હોય" to "hoy",
        "હોવું" to "hovu",
        "હો" to "ho",
        "હોઈ" to "hoi",

        // Question words
        "કેમ" to "kem",
        "કેમનું" to "kemnu",
        "કેમની" to "kemni",
        "કેમના" to "kemna",
        "શું" to "su",
        "શા" to "sha",
        "શાનું" to "shanu",
        "ક્યાં" to "kya",
        "ક્યાંય" to "kyay",
        "ક્યાંથી" to "kyathi",
        "ક્યારે" to "kyare",
        "ક્યારેય" to "kyarey",
        "કેવી" to "kevi",
        "કેવો" to "kevo",
        "કેવા" to "keva",
        "કેવું" to "kevu",
        "કેટલું" to "ketlu",
        "કેટલો" to "ketlo",
        "કેટલી" to "ketli",
        "કેટલા" to "ketla",
        "જેટલું" to "jetlu",
        "જેટલો" to "jetlo",
        "જેટલી" to "jetli",
        "જેટલા" to "jetla",
        "તેટલું" to "tetlu",
        "આટલું" to "aatlu",
        "એટલું" to "etlu",
        "એટલે" to "etle",
        "કેમકે" to "kemke",
        "કારણકે" to "karanke",

        // Connectors & adverbs
        "અને" to "ane",
        "પણ" to "pan",
        "અથવા" to "athva",
        "કે" to "ke",
        "તો" to "to",
        "જો" to "jo",
        "જ" to "j",
        "માટે" to "mate",
        "સાથે" to "sathe",
        "પાસે" to "pase",
        "વગર" to "vagar",
        "સિવાય" to "sivay",
        "પછી" to "pachi",
        "પહેલા" to "pahela",
        "પહેલું" to "pahelu",
        "પહેલી" to "paheli",
        "પહેલો" to "pahelo",
        "હવે" to "have",
        "હમણાં" to "hamna",
        "અત્યારે" to "atyare",
        "હંમેશા" to "hamesha",
        "કદાચ" to "kadach",
        "ચોક્કસ" to "chokkas",
        "ખરેખર" to "kharekhar",
        "સાચ્ચે" to "sachche",
        "એકદમ" to "ekdam",
        "જરા" to "jara",
        "જરાક" to "jarak",
        "જલ્દી" to "jaldi",
        "ધીમે" to "dhime",
        "ફટાફટ" to "fatafat",
        "બહુ" to "bahu",
        "ખૂબ" to "khub",
        "ઘણું" to "ghanu",
        "ઘણા" to "ghana",
        "ઘણી" to "ghani",
        "ઘણો" to "ghano",
        "થોડું" to "thodu",
        "થોડા" to "thoda",
        "થોડી" to "thodi",
        "થોડો" to "thodo",
        "વધારે" to "vadhare",
        "ઓછું" to "ochu",
        "બધા" to "badha",
        "બધું" to "badhu",
        "બધી" to "badhi",
        "બધો" to "badho",
        "આખું" to "aakhu",
        "અડધું" to "adhdhu",
        "ફરી" to "fari",
        "ફરીથી" to "farithi",
        "બીજું" to "biju",
        "બીજા" to "bija",
        "બીજી" to "biji",
        "બીજો" to "bijo",
        "હજી" to "haji",
        "હજુ" to "haju",
        "અહીં" to "ahi",
        "અહીંયા" to "ahiya",
        "ત્યાં" to "tya",
        "ત્યાંથી" to "tyathi",
        "જ્યાં" to "jya",
        "જ્યારે" to "jyare",
        "ત્યારે" to "tyare",
        "જેમ" to "jem",
        "તેમ" to "tem",
        "એમ" to "em",
        "આમ" to "aam",
        "માં" to "ma",
        "ઉપર" to "upar",
        "નીચે" to "niche",
        "અંદર" to "andar",
        "બહાર" to "bahar",
        "આગળ" to "aagal",
        "પાછળ" to "paachal",
        "નજીક" to "najik",
        "દૂર" to "dur",
        "સીધું" to "sidhu",
        "ઊંધું" to "undhu",
        "માત્ર" to "matra",
        "ખાલી" to "khali",
        "બસ" to "bas",

        // Greetings, exclamations & common replies
        "હા" to "ha",
        "ના" to "na",
        "ઓકે" to "ok",
        "ભલે" to "bhale",
        "વાહ" to "wah",
        "અરે" to "are",
        "ઓહ" to "oh",
        "હેલો" to "hello",
        "હાય" to "hi",
        "બાય" to "bye",
        "સોરી" to "sorry",
        "પ્લીઝ" to "please",
        "થેન્ક્યુ" to "thankyou",
        "નમસ્તે" to "namaste",
        "નમસ્કાર" to "namaskar",
        "પ્રણામ" to "pranam",
        "જય" to "jay",
        "શ્રી" to "shree",
        "કૃષ્ણ" to "krishna",
        "રામ" to "ram",
        "મહાદેવ" to "mahadev",
        "માતાજી" to "mataji",
        "શુભ" to "shubh",
        "શુભેચ્છા" to "shubhechha",
        "અભિનંદન" to "abhinandan",
        "આશીર્વાદ" to "ashirvad",
        "આભાર" to "aabhar",
        "ધન્યવાદ" to "dhanyavad",
        "માફ" to "maaf",
        "આવજો" to "aavjo",
        "મજામાં" to "majama",
        "મજા" to "maja",
        "મસ્તી" to "masti",
        "ધમાલ" to "dhamal",
        "મસ્ત" to "mast",
        "ઝકાસ" to "jhakas",
        "જબરદસ્ત" to "jabardast",
        "સુંદર" to "sundar",
        "સરસ" to "saras",
        "બરાબર" to "barabar",
        "ઠીક" to "thik",
        "સરખું" to "sarkhu",
        "સરખો" to "sarkho",
        "સરખી" to "sarkhi",
        "સારું" to "saru",
        "સારો" to "saro",
        "સારી" to "sari",
        "સારા" to "sara",
        "સાચું" to "sachu",
        "સાચી" to "sachi",
        "સાચો" to "sacho",
        "ખોટું" to "khotu",
        "ખોટી" to "khoti",
        "ખરું" to "kharu",
        "ખરાબ" to "kharab",

        // Everyday verbs
        "કર" to "kar",
        "કરો" to "karo",
        "કરું" to "karu",
        "કરી" to "kari",
        "કરે" to "kare",
        "કરવા" to "karva",
        "કરવું" to "karvu",
        "કરવાનું" to "karvanu",
        "કરીશ" to "karish",
        "કરશે" to "karshe",
        "કર્યો" to "karyo",
        "કર્યું" to "karyu",
        "કર્યા" to "karya",
        "કરતો" to "karto",
        "કરતી" to "karti",
        "કરતું" to "kartu",
        "કરતા" to "karta",
        "કરજો" to "karjo",
        "આવ" to "aav",
        "આવો" to "aavo",
        "આવું" to "aavu",
        "આવી" to "aavi",
        "આવે" to "aave",
        "આવવા" to "aavva",
        "આવવું" to "aavvu",
        "આવવાનું" to "aavvanu",
        "આવીશ" to "aavish",
        "આવશે" to "aavshe",
        "આવ્યો" to "aavyo",
        "આવ્યું" to "aavyu",
        "આવ્યા" to "aavya",
        "આવતો" to "aavto",
        "આવતી" to "aavti",
        "આવતું" to "aavtu",
        "આપ" to "aap",
        "આપો" to "aapo",
        "આપું" to "aapu",
        "આપી" to "aapi",
        "આપે" to "aape",
        "આપવા" to "aapva",
        "આપવું" to "aapvu",
        "આપવાનું" to "aapvanu",
        "આપીશ" to "aapish",
        "આપશે" to "aapshe",
        "આપ્યો" to "aapyo",
        "આપ્યું" to "aapyu",
        "આપ્યા" to "aapya",
        "આપજો" to "aapjo",
        "જા" to "ja",
        "જાઓ" to "jao",
        "જાવ" to "jaav",
        "જાઉં" to "jau",
        "જઈ" to "jai",
        "જાય" to "jay",
        "જવા" to "java",
        "જવું" to "javu",
        "જવાનું" to "javanu",
        "જઈશ" to "jaish",
        "જશે" to "jashe",
        "ગયો" to "gayo",
        "ગઈ" to "gai",
        "ગયા" to "gaya",
        "ગયું" to "gayu",
        "જતો" to "jato",
        "જતી" to "jati",
        "જતું" to "jatu",
        "બોલ" to "bol",
        "બોલો" to "bolo",
        "બોલું" to "bolu",
        "બોલી" to "boli",
        "બોલે" to "bole",
        "બોલવા" to "bolva",
        "બોલવું" to "bolvu",
        "બોલવાનું" to "bolvanu",
        "બોલીશ" to "bolish",
        "બોલશે" to "bolshe",
        "બોલ્યો" to "bolyo",
        "બોલ્યું" to "bolyu",
        "બોલ્યા" to "bolya",
        "કહો" to "kaho",
        "કહે" to "kahe",
        "કહું" to "kahu",
        "કહ્યું" to "kahyu",
        "કહી" to "kahi",
        "કહીશ" to "kahish",
        "કહેશે" to "kaheshe",
        "કહેવું" to "kahevu",
        "કહેવા" to "kaheva",
        "જોઈએ" to "joie",
        "જોવું" to "jovu",
        "જોવાનું" to "jovanu",
        "જોવા" to "jova",
        "જોયું" to "joyu",
        "જોયો" to "joyo",
        "જોઈ" to "joi",
        "જોયા" to "joya",
        "જોઉં" to "jou",
        "જોઈશ" to "joish",
        "જોશે" to "joshe",
        "જુઓ" to "juo",
        "જોજે" to "joje",
        "મળ" to "mal",
        "મળો" to "malo",
        "મળું" to "malu",
        "મળી" to "mali",
        "મળે" to "male",
        "મળીએ" to "malie",
        "મળવા" to "malva",
        "મળવું" to "malvu",
        "મળવાનું" to "malvanu",
        "મળીશ" to "malish",
        "મળશે" to "malshe",
        "મળ્યો" to "malyo",
        "મળ્યું" to "malyu",
        "મળ્યા" to "malya",
        "ચાલ" to "chal",
        "ચાલો" to "chalo",
        "ચાલે" to "chale",
        "ચાલશે" to "chalshe",
        "ચાલવું" to "chalvu",
        "ચાલતું" to "chaltu",
        "બેસ" to "bes",
        "બેસો" to "beso",
        "બેસું" to "besu",
        "બેઠો" to "betho",
        "બેઠી" to "bethi",
        "બેઠા" to "betha",
        "જમ" to "jam",
        "જમો" to "jamo",
        "જમું" to "jamu",
        "જમી" to "jami",
        "જમ્યા" to "jamya",
        "જમ્યો" to "jamyo",
        "જમ્યું" to "jamyu",
        "જમવા" to "jamva",
        "જમવું" to "jamvu",
        "જમવાનું" to "jamvanu",
        "જમીશ" to "jamish",
        "જમશે" to "jamshe",
        "ખા" to "kha",
        "ખાઓ" to "khao",
        "ખાઉં" to "khau",
        "ખાધું" to "khadhu",
        "ખાવા" to "khava",
        "ખાવું" to "khavu",
        "ખાવાનું" to "khavanu",
        "પી" to "pi",
        "પીઓ" to "pio",
        "પીવું" to "pivu",
        "પીવા" to "piva",
        "પીવાનું" to "pivanu",
        "પીધું" to "pidhu",
        "સૂ" to "su",
        "સૂઈ" to "sui",
        "સૂવું" to "suvu",
        "સૂતો" to "suto",
        "સૂતી" to "suti",
        "ઊંઘ" to "ungh",
        "લે" to "le",
        "લો" to "lo",
        "લઉં" to "lau",
        "લઈ" to "lai",
        "લેવા" to "leva",
        "લેવું" to "levu",
        "લેવાનું" to "levanu",
        "લીધું" to "lidhu",
        "લીધો" to "lidho",
        "લીધી" to "lidhi",
        "દે" to "de",
        "દો" to "do",
        "દઈ" to "dai",
        "દેવા" to "deva",
        "દેવું" to "devu",
        "દીધું" to "didhu",
        "રહ્યો" to "rahyo",
        "રહી" to "rahi",
        "રહ્યા" to "rahya",
        "રહ્યું" to "rahyu",
        "રહે" to "rahe",
        "રહેવું" to "rahevu",
        "રહેશે" to "raheshe",
        "રહો" to "raho",
        "થયું" to "thayu",
        "થયો" to "thayo",
        "થયા" to "thaya",
        "થઈ" to "thai",
        "થશે" to "thashe",
        "થાય" to "thay",
        "થવું" to "thavu",
        "થા" to "tha",
        "શકું" to "shaku",
        "શકે" to "shake",
        "શકીએ" to "shakie",
        "શકાય" to "shakay",
        "શક્યો" to "shakyo",
        "શકી" to "shaki",
        "શક્યા" to "shakya",
        "શકશે" to "shakshe",
        "શકતો" to "shakto",
        "શકતી" to "shakti",
        "શકતા" to "shakta",
        "ગમે" to "game",
        "ગમ્યું" to "gamyu",
        "ગમ્યો" to "gamyo",
        "ગમી" to "gami",
        "ગમશે" to "gamshe",
        "ગમતું" to "gamtu",
        "ગમતો" to "gamto",
        "ગમતી" to "gamti",
        "લાગે" to "lage",
        "લાગ્યું" to "lagyu",
        "લાગ્યો" to "lagyo",
        "લાગી" to "lagi",
        "લાગશે" to "lagshe",
        "લગતું" to "lagtu",
        "પડે" to "pade",
        "પડ્યું" to "padyu",
        "પડ્યો" to "padyo",
        "પડી" to "padi",
        "પડશે" to "padshe",
        "પડવું" to "padvu",
        "બનાવો" to "banavo",
        "બનાવું" to "banavu",
        "બનાવી" to "banavi",
        "બનાવ્યું" to "banavyu",
        "બનાવવા" to "banavva",
        "બનાવવું" to "banavvu",
        "બને" to "bane",
        "બન્યું" to "banyu",
        "બનશે" to "banshe",
        "મોકલ" to "mokal",
        "મોકલો" to "moklo",
        "મોકલું" to "moklu",
        "મોકલી" to "mokli",
        "મોકલ્યું" to "moklyu",
        "મોકલ્યો" to "moklyo",
        "મોકલીશ" to "moklish",
        "મોકલશે" to "mokalshe",
        "મોકલવું" to "mokalvu",
        "વાપર" to "vapar",
        "વાપરો" to "vapro",
        "વાપરવા" to "vaparva",
        "વાપરવું" to "vaparvu",
        "વાપર્યું" to "vaparyu",
        "વાપરી" to "vapri",
        "વાંચ" to "vanch",
        "વાંચો" to "vancho",
        "વાંચવું" to "vanchvu",
        "વાંચવાનું" to "vanchvanu",
        "વાંચ્યું" to "vanchyu",
        "લખ" to "lakh",
        "લખો" to "lakho",
        "લખું" to "lakhu",
        "લખી" to "lakhi",
        "લખે" to "lakhe",
        "લખવું" to "lakhvu",
        "લખવાનું" to "lakhvanu",
        "લખ્યું" to "lakhyu",
        "સાંભળ" to "sambhal",
        "સાંભળો" to "sambhalo",
        "સાંભળી" to "sambhli",
        "સાંભળ્યું" to "sambhlyu",
        "સમજ" to "samaj",
        "સમજો" to "samjo",
        "સમજું" to "samju",
        "સમજી" to "samji",
        "સમજાયું" to "samjayu",
        "સમજાય" to "samjay",
        "સમજવું" to "samajvu",
        "સમજાવો" to "samjavo",
        "બતાવ" to "batav",
        "બતાવો" to "batavo",
        "બતાવી" to "batavi",
        "બતાવ્યું" to "batavyu",
        "બતાવજે" to "batavje",
        "પૂછ" to "puch",
        "પૂછો" to "pucho",
        "પૂછું" to "puchu",
        "પૂછે" to "puche",
        "પૂછી" to "puchi",
        "પૂછ્યું" to "puchyu",
        "પૂછવું" to "puchvu",
        "રાખ" to "rakh",
        "રાખો" to "rakho",
        "રાખું" to "rakhu",
        "રાખી" to "rakhi",
        "રાખ્યું" to "rakhyu",
        "રાખવું" to "rakhvu",
        "રાખજે" to "rakhje",
        "ભૂલ" to "bhul",
        "ભૂલી" to "bhuli",
        "ભૂલ્યો" to "bhulyo",
        "ભૂલ્યું" to "bhulyu",
        "ભૂલશો" to "bhulsho",
        "ભૂલવું" to "bhulvu",
        "વિચાર" to "vichar",
        "વિચારું" to "vicharu",
        "વિચારે" to "vichare",
        "વિચાર્યું" to "vicharyu",
        "વિચારો" to "vicharo",
        "સુધારો" to "sudharo",
        "સુધાર્યું" to "sudharyu",
        "સુધર્યું" to "sudhryu",
        "બગડ્યું" to "bagdyu",
        "પહોંચી" to "pahonchi",
        "પહોંચ્યો" to "pahonchyo",
        "પહોંચ્યા" to "pahonchya",
        "પહોંચું" to "pahonchu",
        "પહોંચીશ" to "pahonchish",
        "પહોંચશે" to "pahonchshe",

        // Feelings, life, time, people, places, food
        "ખુશ" to "khush",
        "ખુશી" to "khushi",
        "દુઃખ" to "dukh",
        "દુખી" to "dukhi",
        "તકલીફ" to "taklif",
        "પરેશાન" to "pareshan",
        "થાક" to "thak",
        "થાકી" to "thaki",
        "થાક્યો" to "thakyo",
        "ભૂખ" to "bhukh",
        "તરસ" to "taras",
        "ચિંતા" to "chinta",
        "પ્રેમ" to "prem",
        "યાદ" to "yaad",
        "ગુસ્સો" to "gusso",
        "ડર" to "dar",
        "આનંદ" to "anand",
        "શાંતિ" to "shanti",
        "સપનું" to "sapnu",
        "જવાબ" to "javab",
        "સવાલ" to "saval",
        "ખબર" to "khabar",
        "સમાચાર" to "samachar",
        "વાત" to "vaat",
        "વાતો" to "vaato",
        "વાતચીત" to "vaatchit",
        "નામ" to "naam",
        "કામ" to "kaam",
        "કામકાજ" to "kaamkaaj",
        "મદદ" to "madad",
        "જરૂર" to "jarur",
        "જરૂરી" to "jaruri",
        "ખાસ" to "khaas",
        "પૈસા" to "paisa",
        "રસ્તો" to "rasto",
        "સમય" to "samay",
        "સમયસર" to "samaysar",
        "કલાક" to "kalak",
        "મિનિટ" to "minit",
        "સેકન્ડ" to "second",
        "આજે" to "aaje",
        "કાલે" to "kale",
        "ગઈકાલે" to "gaikale",
        "પરમદિવસે" to "paramdivse",
        "સવાર" to "savar",
        "સવારે" to "savare",
        "બપોર" to "bapor",
        "બપોરે" to "bapore",
        "સાંજ" to "sanj",
        "સાંજે" to "sanje",
        "રાત" to "raat",
        "રાત્રે" to "ratre",
        "રાત્રિ" to "ratri",
        "દિવસ" to "divas",
        "વર્ષ" to "varsh",
        "મહિનો" to "mahino",
        "અઠવાડિયું" to "athvadiyu",
        "રવિવાર" to "ravivar",
        "સોમવાર" to "somvar",
        "મંગળવાર" to "mangalvar",
        "બુધવાર" to "budhvar",
        "ગુરુવાર" to "guruvar",
        "શુક્રવાર" to "shukravar",
        "શનિવાર" to "shanivar",
        "નવું" to "navu",
        "જૂનું" to "junu",
        "મોટું" to "motu",
        "નાનું" to "nanu",
        "લાંબું" to "lambu",
        "ટૂંકું" to "tunku",
        "ભાઈ" to "bhai",
        "બહેન" to "bahen",
        "બેન" to "ben",
        "મિત્ર" to "mitra",
        "દોસ્ત" to "dost",
        "મમ્મી" to "mummy",
        "પપ્પા" to "pappa",
        "દાદા" to "dada",
        "દાદી" to "dadi",
        "નાના" to "nana",
        "નાની" to "nani",
        "કાકા" to "kaka",
        "કાકી" to "kaki",
        "મામા" to "mama",
        "મામી" to "mami",
        "ફોઈ" to "foi",
        "માસી" to "masi",
        "લગ્ન" to "lagna",
        "જન્મદિવસ" to "janmadivas",
        "ઘર" to "ghar",
        "ઘરે" to "ghare",
        "ઓફિસ" to "office",
        "ફોન" to "phone",
        "મેસેજ" to "message",
        "મંદિર" to "mandir",
        "શાળા" to "shala",
        "સ્કૂલ" to "school",
        "કોલેજ" to "college",
        "બજાર" to "bajar",
        "દુકાન" to "dukan",
        "ગાડી" to "gadi",
        "ટ્રેન" to "train",
        "હોસ્પિટલ" to "hospital",
        "કંપની" to "company",
        "સંબંધ" to "sambandh",
        "ગુજરાતી" to "gujarati",
        "ગુજરાત" to "gujarat",
        "અમદાવાદ" to "ahmedabad",
        "સુરત" to "surat",
        "વડોદરા" to "vadodara",
        "રાજકોટ" to "rajkot",
        "ભાવનગર" to "bhavnagar",
        "જામનગર" to "jamnagar",
        "દિવાળી" to "diwali",
        "ઉત્તરાયણ" to "uttarayan",
        "નવરાત્રી" to "navratri",
        "ગરબા" to "garba",
        "હોળી" to "holi",
        "રક્ષાબંધન" to "rakshabandhan",
        "પાણી" to "pani",
        "ચા" to "cha",
        "કોફી" to "coffee",
        "દૂધ" to "dudh",
        "નાસ્તો" to "nasto",
        "રોટલી" to "rotli",
        "શાક" to "shak",
        "દાળ" to "dal",
        "ભાત" to "bhat",
        "ખીચડી" to "khichdi",
        "ઢોકળા" to "dhokla",
        "ફાફડા" to "fafda",
        "જલેબી" to "jalebi",
        "થેપલા" to "thepla",
        "ખમણ" to "khaman",
        "ગાંઠિયા" to "ganthiya",
        "સમોસા" to "samosa",
        "પાણીપુરી" to "panipuri",
        "મીઠાઈ" to "mithai",
        "એક" to "ek",
        "બે" to "be",
        "ત્રણ" to "tran",
        "ચાર" to "char",
        "પાંચ" to "panch",
        "છ" to "chha",
        "સાત" to "saat",
        "આઠ" to "aath",
        "નવ" to "nav",
        "દસ" to "das",
        "સો" to "so",
        "હજાર" to "hajar",
        // Everyday English loanwords commonly typed in Gujarati script
        "ફ્યુચર" to "future",
        "ફયુચર" to "future",
        "ફ્યૂચર" to "future",
        "ફયૂચર" to "future",
        "ફિયુચર" to "future",
        "ફીયુચર" to "future",
        "ફિયૂચર" to "future",
        "મોબાઈલ" to "mobile",
        "મોબાઇલ" to "mobile",
        "વિડિયો" to "video",
        "વિડિઓ" to "video",
        "ફોટો" to "photo",
        "સિસ્ટમ" to "system",
        "ફ્રેન્ડ" to "friend",
        "ફ્રેન્ડ્સ" to "friends",
        "સિક્યુરિટી" to "security",
        "અપડેટ" to "update",
        "ઓપ્શન" to "option",
        "ટેન્શન" to "tension",
        "પોઝિશન" to "position",
        "લોકેશન" to "location",
        "કનેક્શન" to "connection",
        "ઇન્ફોર્મેશન" to "information",
        "એપ્લિકેશન" to "application",
        "ઇન્ટરનેટ" to "internet",
        "ઓનલાઈન" to "online",
        "ઓનલાઇન" to "online",
        "ઓફલાઈન" to "offline",
        "ઓફલાઇન" to "offline",
        "પ્રોબ્લેમ" to "problem",
        "સોલ્યુશન" to "solution",
        "પ્લાન" to "plan",
        "ટાઈમ" to "time",
        "ટાઇમ" to "time",
        "મીટિંગ" to "meeting",
        "મિટિંગ" to "meeting",
        "બિઝનેસ" to "business",
        "માર્કેટ" to "market",
        "બજેટ" to "budget",
        "પેમેન્ટ" to "payment",
        "એકાઉન્ટ" to "account",
        "પાસવર્ડ" to "password",
        "નંબર" to "number",
        "સ્પેલિંગ" to "spelling",
        "ઇંગ્લિશ" to "english",
        "કીબોર્ડ" to "keyboard",
        "ડાઉનલોડ" to "download",
        "અપલોડ" to "upload",
        "સેટિંગ" to "setting",
        "સેટિંગ્સ" to "settings",
        "ફાઈલ" to "file",
        "ફાઇલ" to "file",
        "લિંક" to "link",
        "સ્ટેટસ" to "status",
        "ગ્રુપ" to "group",
        "પ્રોફાઈલ" to "profile",
        "પ્રોફાઇલ" to "profile",
        "નોટિફિકેશન" to "notification",
        "રિપ્લાય" to "reply",
        "કોલ" to "call",
        "ચેક" to "check",
        "ઓર્ડર" to "order",
        "ડિલિવરી" to "delivery",
        "સર્વિસ" to "service",
        "સપોર્ટ" to "support",
        "હેલ્પ" to "help",
        "થેંક્સ" to "thanks",
        "વેલકમ" to "welcome",
        "બર્થડે" to "birthday",
        "પાર્ટી" to "party",
        "ફેમિલી" to "family",
        "ડોક્ટર" to "doctor",
        "એન્જિનિયર" to "engineer",
        "સ્ટુડન્ટ" to "student",
        "ટીચર" to "teacher",
        "એક્ઝામ" to "exam",
        "રિઝલ્ટ" to "result",
        "જોબ" to "job",
        "સેલેરી" to "salary",
        "ઓફર" to "offer",
        "શોપિંગ" to "shopping",
        "ટિકિટ" to "ticket",
        "હોટલ" to "hotel",
        "રેસ્ટોરન્ટ" to "restaurant",
        "ફૂડ" to "food",
        "પિઝા" to "pizza",
        "બર્ગર" to "burger",
        "આઈસ્ક્રીમ" to "icecream",
        "આઇસ્ક્રીમ" to "icecream",
        "મ્યુઝિક" to "music",
        "મૂવી" to "movie",
        "ગેમ" to "game",
        "ક્રિકેટ" to "cricket",
        "મેચ" to "match",
        "ટીમ" to "team",
        "લેપટોપ" to "laptop",
        "કમ્પ્યુટર" to "computer",
        "બેટરી" to "battery",
        "ચાર્જર" to "charger",
        "કેમેરા" to "camera",
        "સ્ક્રીન" to "screen",
        "બટન" to "button",
        "ચેટ" to "chat",
        "વોટ્સએપ" to "whatsapp",
        "ઇન્સ્ટાગ્રામ" to "instagram",
        "યુટ્યુબ" to "youtube",
        "ગૂગલ" to "google",
        "ફેસબુક" to "facebook",
        "મેઈલ" to "mail",
        "મેઇલ" to "mail",
        "ઈમેઈલ" to "email",
        "ઇમેઇલ" to "email",
        "સર" to "sir",
        "મેડમ" to "madam",
        "બોસ" to "boss",
        "ક્લાયન્ટ" to "client",
        "પ્રોજેક્ટ" to "project",
        "રિપોર્ટ" to "report",
        "ડેટા" to "data",
        "એરર" to "error",
        "ચેન્જ" to "change",
        "સ્ટાર્ટ" to "start",
        "સ્ટોપ" to "stop",
        "ઓપન" to "open",
        "ક્લોઝ" to "close",
        "સેવ" to "save",
        "ડિલીટ" to "delete",
        "એડિટ" to "edit",
        "શેર" to "share",
        "કોપી" to "copy",
        "પેસ્ટ" to "paste",
        "સેન્ડ" to "send",
        "રિસીવ" to "receive",
        "ટેસ્ટ" to "test",
        "લેવલ" to "level",
        "ક્વોલિટી" to "quality",
        "એડ્રેસ" to "address",
        "સિટી" to "city",
        "રોડ" to "road",
        "કાર" to "car",
        "બાઈક" to "bike",
        "બાઇક" to "bike",
        "ફ્લાઈટ" to "flight",
        "ફ્લાઇટ" to "flight",
        "એરપોર્ટ" to "airport",
        "રેડી" to "ready",
        "બિઝી" to "busy",
        "ફ્રી" to "free",
        "લેટ" to "late",
        "ફાસ્ટ" to "fast",
        "સ્લો" to "slow",
        "ન્યુ" to "new",
        "ન્યૂ" to "new",
        "ઓલ્ડ" to "old",
        "સ્માર્ટ" to "smart",
        "બેસ્ટ" to "best",
        "ગ્રેટ" to "great",
        "નાઈસ" to "nice",
        "નાઇસ" to "nice",
        "સુપર" to "super",
        "સિમ્પલ" to "simple",
        "ડિફરન્ટ" to "different",
        "સેમ" to "same",
        "સ્પેશિયલ" to "special",
        "નોર્મલ" to "normal",
        "ફાઈનલ" to "final",
        "ફાઇનલ" to "final",
        "ઓફિશિયલ" to "official",
        "એક્સ્ટ્રા" to "extra",
        "નેક્સ્ટ" to "next",
        "લાસ્ટ" to "last",
        "ફર્સ્ટ" to "first",
        "પર્સનલ" to "personal",
        "પબ્લિક" to "public",
        "પ્રાઈવેટ" to "private",
        "પ્રાઇવેટ" to "private",
        "રિયલ" to "real",
        "ફેક" to "fake",
        "ડાયરેક્ટ" to "direct",
        "ટ્રાય" to "try",
        "વેઈટ" to "wait",
        "વેઇટ" to "wait",
        "ફીલ" to "feel",
        "લવ" to "love",
        "લાઈક" to "like",
        "લાઇક" to "like",
        "મિસ" to "miss",
        "હોપ" to "hope",
        "શોર" to "sure",
        "સીરિયસ" to "serious",
        "હેપ્પી" to "happy",
        // Complex conjuncts & Sanskrit orthography words
        "દ્વારકા" to "dwarka",
        "શૃંગાર" to "shringar",
        "પરીક્ષા" to "pariksha",
        "દ્રાક્ષ" to "draksh",
        "દ્રવ્ય" to "dravya",
        "સમુદ્ર" to "samudra",
        "ઋષિ" to "rushi",
        "ઋતુ" to "rutu",
        "ઋણ" to "run",
        "શૃંખલા" to "shrunkhla",
        "કૃપા" to "krupa",
        "હૃદય" to "hruday",
        "દૃષ્ટિ" to "drashti",
        "વૃક્ષ" to "vruksh",
        "મૃત્યુ" to "mrutyu",
        "ગૃહ" to "gruh",
        "પૃથ્વી" to "pruthvi",
        "વિદ્યાર્થી" to "vidyarthi",
        "વિદ્યા" to "vidya",
        "પ્રાર્થના" to "prarthana",
        "સ્વતંત્ર" to "swatantra",
        "સંસ્કૃતિ" to "sanskruti",
        "આશ્ચર્ય" to "ashcharya",
        "શ્રદ્ધા" to "shraddha",
        "શ્રેષ્ઠ" to "shreshtha",
        "ક્ષમા" to "kshama",
        "ક્ષેત્ર" to "kshetra",
        "જ્ઞાન" to "gyan",
        "વિજ્ઞાન" to "vigyan",
        "ચંદ્ર" to "chandra",
        "નરેન્દ્ર" to "narendra",
        "રાજેન્દ્ર" to "rajendra",
        "પવિત્ર" to "pavitra",
        "ચિત્ર" to "chitra",
        "સૂત્ર" to "sutra",
        "રાષ્ટ્ર" to "rashtra",
        "મહારાષ્ટ્ર" to "maharashtra",
        "સ્વાસ્થ્ય" to "swasthya",
        "અધ્યક્ષ" to "adhyaksh",
        "વિશ્વાસ" to "vishwas",
        "પ્રયાસ" to "prayas",
        "લક્ષ્ય" to "lakshya",
        "રક્ષા" to "raksha",
        "શિક્ષા" to "shiksha",
        "દીક્ષા" to "diksha",
        "ઈશ્વર" to "ishwar",
        "ભવિષ્ય" to "bhavishya",
        "સત્ય" to "satya",
        "ધર્મ" to "dharm",
        "કર્મ" to "karm",
        "પર્વત" to "parvat",
        "દર્શન" to "darshan",
        "સંપૂર્ણ" to "sampurna",
        "ઓલ" to "all",
        "ઑલ" to "all",
        "ઓલરાઇટ" to "alright",
        "ઓલરેડી" to "already",
        "ઓલવેઝ" to "always",
        "ઑફિસ" to "office",
        "ઑનલાઇન" to "online",
        "ઑનલાઈન" to "online",
        "ઑર્ડર" to "order",
        "ઑપ્શન" to "option",
        "ઑટો" to "auto",
        "ઑક્ટોબર" to "october",
        "કૉલ" to "call",
        "મૉલ" to "mall",
        "હૉલ" to "hall",
        "બૉલ" to "ball",
        "બૉક્સ" to "box",
        "શૉપ" to "shop",
        "જૉબ" to "job",
        "ટૉપ" to "top",
        "લૉક" to "lock",
        "રૉંગ" to "wrong",
        "ડૉક્ટર" to "doctor",
        "કૉલેજ" to "college",
        "ફૉટો" to "photo",
        "હૉસ્પિટલ" to "hospital",
        "સૉફ્ટવેર" to "software",
        "લૅપટૉપ" to "laptop",
        "ઍપ" to "app",
        "એપ" to "app",
        "ઍડ" to "add",
        "બૅંક" to "bank",
        "મૅસેજ" to "message",
        "કૅમેરા" to "camera",
        "બૅગ" to "bag",
        "બૅડ" to "bad",
        "સૅડ" to "sad",
        "રૅડી" to "ready",
        "હૅપી" to "happy",
        "ટૅક્સી" to "taxi",
        "થૅંક્યુ" to "thank you",
        "જીમેલ" to "gmail",
        "જીમેઈલ" to "gmail",
        "ઈમેલ" to "email",
        "ઇમેલ" to "email",
        "ગુગલ" to "google",
        "વોટ્સઍપ" to "whatsapp",
        "ઓટીપી" to "otp",
        "ઇન્સ્ટોલ" to "install",
        "અનઇન્સ્ટોલ" to "uninstall",
        "સર્ચ" to "search",
        "સબ્સ્ક્રાઇબ" to "subscribe",
        "સ્ટીકર" to "sticker",
        "સ્ટીકર્સ" to "stickers",
        "ઇમોજી" to "emoji",
        "લોગિન" to "login",
        "લોગઆઉટ" to "logout",
        "વાઇફાઇ" to "wifi",
        "પિનકોડ" to "pincode",
        "ડિસ્કાઉન્ટ" to "discount",
        "કન્ફર્મ" to "confirm",
        "કેન્સલ" to "cancel",
        "રિક્વેસ્ટ" to "request",
        "ફોરવર્ડ" to "forward",
        "કમેન્ટ" to "comment",
        "સ્ટોરી" to "story",
        "ઇન્ડિયા" to "india",
        "મુંબઈ" to "mumbai",
        "દિલ્હી" to "delhi",
        "બિલકુલ" to "bilkul",
        "થેંક્યુ" to "thank you",
        "ગુડ" to "good",
        "મોર્નિંગ" to "morning",
        "નાઇટ" to "night",
        "નાઈટ" to "night",
        "હલો" to "hello",
        "મિસ્ટેક" to "mistake",
        "બીઝી" to "busy",
        "ઓન" to "on",
        "ઓફ" to "off",
        "ફોર્મ" to "form",
        "સમસ્યા" to "samasya",
        "વ્યવસ્થા" to "vyavastha",
        "અવસ્થા" to "avastha",
        "સંસ્થા" to "sanstha",
        "પુસ્તક" to "pustak",
        "શક્તિ" to "shakti",
        "ભક્તિ" to "bhakti",
        "વ્યક્તિ" to "vyakti",
        "વ્યસ્ત" to "vyast",
        "સ્પષ્ટ" to "spasht",
        "સ્થિતિ" to "sthiti",
        "સ્વપ્ન" to "swapna",
        "સ્વસ્થ" to "swasth",
        "મહત્વ" to "mahatva",
        "પ્રશ્ન" to "prashna",
        "પ્રયત્ન" to "prayatna",
        "પ્રકાર" to "prakar",
        "સ્નેહ" to "sneh",
        "જન્મ" to "janma",
        "કાર્ય" to "karya",
        "સૂર્ય" to "surya",
        "અર્થ" to "arth",
        "વ્યર્થ" to "vyarth",
        "સૃષ્ટિ" to "srushti",
        "કષ્ટ" to "kasht"
    )

    val FORMAL_DICTIONARY: HashMap<String, String> = HashMap(CASUAL_DICTIONARY).apply {
        put("છો", "chho")
        put("છે", "chhe")
        put("છું", "chhu")
        put("હું", "hun")
        put("શું", "shun")
        put("મજામાં", "majaamaa")
        put("ક્યાં", "kyaan")
        put("સારું", "saarun")
        put("સરખું", "sarkhun")
        put("હા", "haa")
        put("ના", "naa")
        put("ખૂબ", "khoob")
        put("બધું", "badhun")
        put("થોડું", "thodun")
        put("ઓછું", "ochhun")
        put("પછી", "pachhi")
        put("સાચું", "saachun")
        put("ખોટું", "khotun")
        put("મારું", "maarun")
        put("તારું", "taarun")
        put("તમારું", "tamaarun")
        put("કરું", "karun")
        put("કરવું", "karvun")
        put("બોલવું", "bolvun")
        put("સમજવું", "samajvun")
        put("હમણાં", "hamnaan")
        put("આવું", "aavun")
        put("જાઉં", "jaaun")
        put("ઘણું", "ghanun")
        put("પાણી", "paani")
        put("ભાઈ", "bhaai")
        put("શુભેચ્છા", "shubhechchha")
    }

    private data class SyllableUnit(
        var text: String,
        val isConsonant: Boolean,
        val isConjunct: Boolean,
        var hasExplicitVowel: Boolean,
        var hasTrailingVirama: Boolean,
        var hasAnusvara: Boolean,
        val isDigitOrOther: Boolean,
        val originalChar: Char
    )

    fun isGujaratiChar(c: Char): Boolean {
        return c in '\u0A80'..'\u0AFF'
    }

    fun isBaseConsonant(c: Char): Boolean {
        return CONSONANTS_CASUAL.containsKey(c)
    }

    @Volatile
    private var externalDictionary: Map<String, String> = emptyMap()

    fun setExternalDictionary(words: Map<String, String>) {
        externalDictionary = words
    }

    fun totalDictionarySize(): Int {
        val keys = HashSet<String>(CASUAL_DICTIONARY.keys)
        keys.addAll(externalDictionary.keys)
        keys.addAll(SmartAcronymEngine.GUJARATI_EXACT_ACRONYMS.keys)
        return keys.size
    }

    fun romanizeWord(
        word: String,
        mode: Mode = Mode.CASUAL,
        customOverrides: Map<String, String> = emptyMap()
    ): String {
        if (word.isEmpty()) return ""

        val cleaned = word.replace("\u200C", "").replace("\u200D", "")

        val customClean = customOverrides[cleaned]
        if (customClean != null) return customClean
        val customRaw = customOverrides[word]
        if (customRaw != null) return customRaw

        val activeDict = if (mode == Mode.FORMAL) FORMAL_DICTIONARY else CASUAL_DICTIONARY
        val dictMatch = activeDict[cleaned]
        if (dictMatch != null) return dictMatch

        val exactAcronym = SmartAcronymEngine.getExactAcronym(cleaned, isHindi = false)
        if (exactAcronym != null) return exactAcronym

        val extMatch = externalDictionary[cleaned]
        if (extMatch != null) return extMatch

        return romanizeAlgorithmic(cleaned, mode)
    }

    fun romanizeText(
        input: String,
        mode: Mode = Mode.CASUAL,
        customOverrides: Map<String, String> = emptyMap()
    ): String {
        if (input.isEmpty()) return ""
        val sb = StringBuilder()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (isGujaratiChar(ch)) {
                val start = i
                while (i < input.length && isGujaratiChar(input[i])) {
                    i++
                }
                sb.append(romanizeWord(input.substring(start, i), mode, customOverrides))
            } else {
                when (ch) {
                    DANDA, DOUBLE_DANDA -> sb.append('.')
                    else -> sb.append(ch)
                }
                i++
            }
        }
        return sb.toString()
    }

    fun getAlternates(
        gujaratiWord: String,
        currentRoman: String,
        mode: Mode,
        customOverrides: Map<String, String> = emptyMap()
    ): List<String> {
        if (gujaratiWord.isEmpty()) return emptyList()
        val alts = LinkedHashSet<String>()

        val otherMode = if (mode == Mode.CASUAL) Mode.FORMAL else Mode.CASUAL
        val otherSpelling = romanizeWord(gujaratiWord, otherMode, emptyMap())
        if (otherSpelling.isNotEmpty() && !otherSpelling.equals(currentRoman, ignoreCase = true)) {
            alts.add(otherSpelling)
        }

        val exactAcronym = SmartAcronymEngine.getExactAcronym(gujaratiWord, isHindi = false)
        if (exactAcronym != null) {
            val phonetic = romanizeAlgorithmic(gujaratiWord, mode)
            if (phonetic.isNotEmpty() && !phonetic.equals(currentRoman, ignoreCase = true)) {
                alts.add(phonetic)
            }
        }

        val singleLetter = SmartAcronymEngine.getSingleLetter(gujaratiWord, isHindi = false)
        if (singleLetter != null && !singleLetter.equals(currentRoman, ignoreCase = true)) {
            alts.add(singleLetter)
        }

        when (gujaratiWord) {
            "શું" -> { alts.add("shu"); alts.add("shun"); alts.add("su") }
            "છો" -> { alts.add("chho"); alts.add("cho") }
            "છે" -> { alts.add("chhe"); alts.add("che") }
            "છું" -> { alts.add("chhu"); alts.add("chu"); alts.add("chhun") }
            "હું" -> { alts.add("hun"); alts.add("hoon"); alts.add("hu") }
            "બહુ" -> { alts.add("bau"); alts.add("bov"); alts.add("bahu") }
            "જોઈએ" -> { alts.add("joye"); alts.add("joie") }
            "માં" -> { alts.add("ma"); alts.add("mah"); alts.add("maa") }
            "આમાં" -> { alts.add("ama"); alts.add("aama") }
            "આને" -> { alts.add("ane"); alts.add("aane") }
            "કરવા" -> { alts.add("karwa"); alts.add("karva") }
            "સરખું" -> { alts.add("sarkhun"); alts.add("sarkhu") }
            "મજામાં" -> { alts.add("majaamaa"); alts.add("majamaa") }
            "આવું" -> { alts.add("avu"); alts.add("aavun") }
            "જાઉં" -> { alts.add("jau"); alts.add("jaaun") }
            "કેમ" -> { alts.add("km"); alts.add("kem") }
            "સારું" -> { alts.add("saru"); alts.add("saaru") }
            "નથી" -> { alts.add("nathi"); alts.add("nathee") }
            "ખૂબ" -> { alts.add("khub"); alts.add("khoob") }
            "કામ" -> { alts.add("kam"); alts.add("kaam") }
            "નામ" -> { alts.add("nam"); alts.add("naam") }
            "આભાર" -> { alts.add("abhar"); alts.add("aabhar") }
            "આવજો" -> { alts.add("avjo"); alts.add("aavjo") }
            "હંમેશા" -> { alts.add("hamesha"); alts.add("hammesha") }
            "શુભેચ્છા" -> { alts.add("shubhechchha"); alts.add("shubhechha") }
            "ફ્યુચર" -> { alts.add("fyuchar"); alts.add("future") }
            "ફયુચર" -> { alts.add("fyuchar"); alts.add("future") }
            "ફ્યૂચર" -> { alts.add("fyuchar"); alts.add("future") }
            "ફિયુચર" -> { alts.add("fiyuchar"); alts.add("future") }
            "ફીયુચર" -> { alts.add("fiyuchar"); alts.add("future") }
            "ઓપ્શન" -> { alts.add("opshan"); alts.add("option") }
            "ટેન્શન" -> { alts.add("tenshan"); alts.add("tension") }
            "મોબાઈલ" -> { alts.add("mobail"); alts.add("mobile") }
            "મોબાઇલ" -> { alts.add("mobail"); alts.add("mobile") }
            "સિસ્ટમ" -> { alts.add("sistam"); alts.add("system") }
            "સ્પેલિંગ" -> { alts.add("speling"); alts.add("spelling") }
            "વિડિયો" -> { alts.add("vidiyo"); alts.add("video") }
            "બસ" -> { alts.add("bus"); alts.add("bas") }
            "દ્વારકા" -> { alts.add("dvarka"); alts.add("dwarka") }
            "શૃંગાર" -> { alts.add("shungar"); alts.add("shrungar") }
            "પરીક્ષા" -> { alts.add("pareeksha"); alts.add("pariksha") }
            "દ્રાક્ષ" -> { alts.add("draksha"); alts.add("draksh") }
            "ઋષિ" -> { alts.add("rishi"); alts.add("rushi") }
            "ઋતુ" -> { alts.add("ritu"); alts.add("rutu") }
            "કૃષ્ણ" -> { alts.add("krushna"); alts.add("krishna") }
            "ઓલ" -> { alts.add("ol"); alts.add("all") }
            "ઑલ" -> { alts.add("ol"); alts.add("all") }
            "જીમેલ" -> { alts.add("gmail.com"); alts.add("@gmail.com") }
            "ઍપ" -> { alts.add("ep"); alts.add("app") }
        }

        if (customOverrides.containsKey(gujaratiWord)) {
            val builtIn = romanizeWord(gujaratiWord, mode, emptyMap())
            if (builtIn.isNotEmpty() && !builtIn.equals(currentRoman, ignoreCase = true)) {
                alts.add(builtIn)
            }
        }

        val ordered = LinkedHashSet<String>()
        val orthoFix = getOrthographyCorrection(gujaratiWord)
        if (orthoFix != null && !orthoFix.roman.equals(currentRoman, ignoreCase = true)) {
            ordered.add(orthoFix.roman)
        }
        ordered.addAll(alts)

        ordered.removeAll { it.equals(currentRoman, ignoreCase = true) }
        return ordered.take(2)
    }

    data class OrthographyCorrection(
        val suggested: String,
        val roman: String,
        val reason: String
    )

    private val ORTHOGRAPHY_CORRECTIONS: Map<String, OrthographyCorrection> = hashMapOf(
        "પરિક્ષા" to OrthographyCorrection("પરીક્ષા", "pariksha", "દીર્ઘ ી"),
        "પરિક્શા" to OrthographyCorrection("પરીક્ષા", "pariksha", "ક્ષ જોડાક્ષર"),
        "પરીક્શા" to OrthographyCorrection("પરીક્ષા", "pariksha", "ક્ષ જોડાક્ષર"),
        "દવારકા" to OrthographyCorrection("દ્વારકા", "dwarka", "દ્વા જોડાક્ષર"),
        "દ્વાર્કા" to OrthographyCorrection("દ્વારકા", "dwarka", "દ્વારકા જોડણી"),
        "દ્વરકા" to OrthographyCorrection("દ્વારકા", "dwarka", "દ્વા કાનો"),
        "શ્રીંગાર" to OrthographyCorrection("શૃંગાર", "shringar", "શૃ માત્રા"),
        "શ્રુંગાર" to OrthographyCorrection("શૃંગાર", "shringar", "શૃ માત્રા"),
        "શ્રિંગાર" to OrthographyCorrection("શૃંગાર", "shringar", "શૃ માત્રા"),
        "શુંગાર" to OrthographyCorrection("શૃંગાર", "shringar", "શૃ માત્રા"),
        "રુષિ" to OrthographyCorrection("ઋષિ", "rushi", "સંસ્કૃત ઋ"),
        "રૂષિ" to OrthographyCorrection("ઋષિ", "rushi", "સંસ્કૃત ઋ"),
        "રુતુ" to OrthographyCorrection("ઋતુ", "rutu", "સંસ્કૃત ઋ"),
        "રૂતુ" to OrthographyCorrection("ઋતુ", "rutu", "સંસ્કૃત ઋ"),
        "દરાક્ષ" to OrthographyCorrection("દ્રાક્ષ", "draksh", "દ્રા જોડાક્ષર"),
        "દ્રક્ષ" to OrthographyCorrection("દ્રાક્ષ", "draksh", "દ્રા કાનો"),
        "ક્રીષ્ણ" to OrthographyCorrection("કૃષ્ણ", "krishna", "કૃ માત્રા"),
        "ક્રુષ્ણ" to OrthographyCorrection("કૃષ્ણ", "krishna", "કૃ માત્રા"),
        "સંસ્ક્રુતિ" to OrthographyCorrection("સંસ્કૃતિ", "sanskruti", "કૃ માત્રા"),
        "પ્રુથ્વી" to OrthographyCorrection("પૃથ્વી", "pruthvi", "પૃ માત્રા"),
        "પૃથવિ" to OrthographyCorrection("પૃથ્વી", "pruthvi", "દીર્ઘ ી"),
        "વ્રુક્ષ" to OrthographyCorrection("વૃક્ષ", "vruksh", "વૃ + ક્ષ"),
        "વૃક્શ" to OrthographyCorrection("વૃક્ષ", "vruksh", "ક્ષ જોડાક્ષર"),
        "હ્રદય" to OrthographyCorrection("હૃદય", "hruday", "હૃ માત્રા"),
        "હ્રુદય" to OrthographyCorrection("હૃદય", "hruday", "હૃ માત્રા"),
        "આશિર્વાદ" to OrthographyCorrection("આશીર્વાદ", "ashirvad", "દીર્ઘ ી"),
        "આર્શિવાદ" to OrthographyCorrection("આશીર્વાદ", "ashirvad", "રેફ વ પર"),
        "સમુદર" to OrthographyCorrection("સમુદ્ર", "samudra", "દ્ર જોડાક્ષર"),
        "સમૂદ્ર" to OrthographyCorrection("સમુદ્ર", "samudra", "હ્રસ્વ ુ"),
        "ચંદર" to OrthographyCorrection("ચંદ્ર", "chandra", "દ્ર જોડાક્ષર"),
        "વિસ્વાસ" to OrthographyCorrection("વિશ્વાસ", "vishwas", "શ્વ જોડાક્ષર"),
        "શ્રધા" to OrthographyCorrection("શ્રદ્ધા", "shraddha", "દ્ધ જોડાક્ષર"),
        "શ્રધ્ધા" to OrthographyCorrection("શ્રદ્ધા", "shraddha", "દ્ધ જોડાક્ષર"),
        "ઈશવર" to OrthographyCorrection("ઈશ્વર", "ishwar", "શ્વ જોડાક્ષર"),
        "ઇશ્વર" to OrthographyCorrection("ઈશ્વર", "ishwar", "દીર્ઘ ઈ"),
        "મ્રુત્યુ" to OrthographyCorrection("મૃત્યુ", "mrutyu", "મૃ માત્રા"),
        "વિદ્યાર્થિ" to OrthographyCorrection("વિદ્યાર્થી", "vidyarthi", "દીર્ઘ ી"),
        "સંપુર્ણ" to OrthographyCorrection("સંપૂર્ણ", "sampurna", "દીર્ઘ ૂ"),
        "દિવાલિ" to OrthographyCorrection("દિવાળી", "diwali", "દીર્ઘ ી"),
        "નવરાત્રિ" to OrthographyCorrection("નવરાત્રી", "navratri", "દીર્ઘ ી"),
        "ગુજરાતિ" to OrthographyCorrection("ગુજરાતી", "gujarati", "દીર્ઘ ી"),
        "ફિયુચર" to OrthographyCorrection("ફ્યુચર", "future", "ફ્ય જોડાક્ષર"),
        "ફીયુચર" to OrthographyCorrection("ફ્યુચર", "future", "ફ્ય જોડાક્ષર"),
        "ફયુચર" to OrthographyCorrection("ફ્યુચર", "future", "ફ્ય જોડાક્ષર")
    )

    private val ORTHOGRAPHY_TRIGGERS: Map<String, List<String>> = hashMapOf(
        "દ્" to listOf("દ્વારકા"),
        "દ્વ" to listOf("દ્વારકા"),
        "દ્વા" to listOf("દ્વારકા"),
        "દ્ર" to listOf("દ્રાક્ષ", "દ્રવ્ય"),
        "દ્રા" to listOf("દ્રાક્ષ"),
        "શૃ" to listOf("શૃંગાર", "શૃંખલા"),
        "ઋ" to listOf("ઋષિ", "ઋતુ", "ઋણ"),
        "ક્ષ" to listOf("ક્ષમા", "ક્ષેત્ર", "પરીક્ષા"),
        "કૃ" to listOf("કૃષ્ણ", "કૃપા"),
        "હૃ" to listOf("હૃદય"),
        "પૃ" to listOf("પૃથ્વી"),
        "વૃ" to listOf("વૃક્ષ"),
        "પરિ" to listOf("પરીક્ષા"),
        "ઓ" to listOf("ઓલ", "ઓકે"),
        "ઑ" to listOf("ઑલ", "ઑફિસ"),
        "ઍ" to listOf("ઍપ", "ઍડ"),
        "ઈ" to listOf("ઈમેલ", "ઈશ્વર"),
        "સમસ" to listOf("સમસ્યા"),
        "સમસ્" to listOf("સમસ્યા"),
        "વ્ય" to listOf("વ્યક્તિ", "વ્યવસ્થા"),
        "પ્રશ" to listOf("પ્રશ્ન"),
        "સ્પ" to listOf("સ્પષ્ટ")
    )

    fun getOrthographyCorrection(word: String): OrthographyCorrection? {
        val clean = word.trim()
        if (clean.isEmpty()) return null
        return ORTHOGRAPHY_CORRECTIONS[clean]
    }

    fun getOrthographySuggestions(prefix: String): List<String> {
        val clean = prefix.trim()
        if (clean.isEmpty()) return emptyList()
        val result = ArrayList<String>()
        val correction = ORTHOGRAPHY_CORRECTIONS[clean]
        if (correction != null) {
            result.add(correction.suggested)
        }
        val triggered = ORTHOGRAPHY_TRIGGERS[clean]
        if (triggered != null) {
            for (item in triggered) {
                if (!result.contains(item)) {
                    result.add(item)
                }
            }
        }
        return result.take(2)
    }

    enum class SpellStatus {
        VALID,
        CUSTOM,
        CORRECTION_AVAILABLE,
        UNKNOWN
    }

    data class SuggestionSlot(
        val display: String,
        val hint: String?,
        val commitText: String,
        val isCorrection: Boolean
    )

    data class BufferAnalysis(
        val roman: String,
        val status: SpellStatus,
        val correction: OrthographyCorrection?,
        val suggestions: List<SuggestionSlot>
    )

    fun analyzeBuffer(
        gujaratiWord: String,
        mode: Mode = Mode.CASUAL,
        customOverrides: Map<String, String> = emptyMap()
    ): BufferAnalysis {
        val cleaned = gujaratiWord.replace("\u200C", "").replace("\u200D", "").trim()
        if (cleaned.isEmpty()) {
            val idle = listOf(
                SuggestionSlot("kem", "કેમ", "kem", false),
                SuggestionSlot(
                    if (mode == Mode.FORMAL) "chho" else "cho",
                    "છો",
                    if (mode == Mode.FORMAL) "chho" else "cho",
                    false
                ),
                SuggestionSlot(
                    if (mode == Mode.FORMAL) "majaamaa" else "majama",
                    "મજામાં",
                    if (mode == Mode.FORMAL) "majaamaa" else "majama",
                    false
                )
            )
            return BufferAnalysis("", SpellStatus.VALID, null, idle)
        }

        val activeDict = if (mode == Mode.FORMAL) FORMAL_DICTIONARY else CASUAL_DICTIONARY
        val roman = romanizeWord(cleaned, mode, customOverrides)
        val isCustom = customOverrides.containsKey(cleaned) || customOverrides.containsKey(gujaratiWord)
        val correction = if (isCustom) null else getOrthographyCorrection(cleaned)

        val exactAcronym = SmartAcronymEngine.getExactAcronym(cleaned, isHindi = false)
        val decodedAcronym = if (exactAcronym == null) SmartAcronymEngine.decodeAcronym(cleaned, isHindi = false) else null
        val inAnyDict = activeDict.containsKey(cleaned) || externalDictionary.containsKey(cleaned) || exactAcronym != null

        val status = when {
            isCustom -> SpellStatus.CUSTOM
            correction != null -> SpellStatus.CORRECTION_AVAILABLE
            inAnyDict -> SpellStatus.VALID
            else -> SpellStatus.UNKNOWN
        }

        val slots = ArrayList<SuggestionSlot>(3)
        val seenCommit = HashSet<String>()

        fun tryAddSlot(display: String, hint: String?, commitText: String, isCorrection: Boolean) {
            if (slots.size >= 3) return
            val key = commitText.lowercase()
            if (commitText.isEmpty() || seenCommit.contains(key)) return
            seenCommit.add(key)
            slots.add(SuggestionSlot(display, hint, commitText, isCorrection))
        }

        // 1. Highest priority: orthography / conjunct auto-correction
        if (correction != null) {
            tryAddSlot(correction.roman, correction.suggested, correction.roman, true)
        }

        // 2. Live transliterated word for current buffer (exact acronyms like VC appear here!)
        tryAddSlot(roman, cleaned, roman, false)

        // 2b. If algorithmically decoded acronym (e.g., પીપીટી -> PPT) & word isn't a known native word
        if (decodedAcronym != null && !activeDict.containsKey(cleaned) && !externalDictionary.containsKey(cleaned)) {
            tryAddSlot(decodedAcronym, cleaned, decodedAcronym, false)
        }

        // 2c. If single spoken English letter (e.g. સી -> C, વી -> V), offer uppercase letter in Slot 2
        val singleLetter = SmartAcronymEngine.getSingleLetter(cleaned, isHindi = false)
        if (singleLetter != null) {
            tryAddSlot(singleLetter, cleaned, singleLetter, false)
        }

        // 3. Orthography trigger completions for complex conjunct prefixes (e.g., દ્વા, શૃ, દ્રા, ઋ, ક્ષ)
        val orthoHints = getOrthographySuggestions(cleaned)
        for (hintGu in orthoHints) {
            if (slots.size >= 3) break
            if (hintGu != cleaned) {
                val hintRoman = romanizeWord(hintGu, mode, customOverrides)
                tryAddSlot(hintRoman, hintGu, hintRoman, correction == null && hintGu == orthoHints.firstOrNull())
            }
        }

        // 4. Opposite mode / popular alternate spellings
        val alts = getAlternates(cleaned, roman, mode, customOverrides)
        for (alt in alts) {
            if (slots.size >= 3) break
            tryAddSlot(alt, cleaned, alt, false)
        }

        // 5. Prefix predictions from built-in + external mega-dictionaries (shortest matches first)
        if (slots.size < 3 && cleaned.isNotEmpty()) {
            val prefixMatches = ArrayList<Pair<String, String>>()
            val seenGu = HashSet<String>()
            for ((dictGu, dictEn) in activeDict) {
                if (dictGu != cleaned && dictGu.startsWith(cleaned) && seenGu.add(dictGu)) {
                    prefixMatches.add(dictGu to dictEn)
                }
            }
            for ((extGu, extEn) in externalDictionary) {
                if (extGu != cleaned && extGu.startsWith(cleaned) && seenGu.add(extGu)) {
                    prefixMatches.add(extGu to extEn)
                }
            }
            prefixMatches.sortBy { it.first.length }
            for ((dictGu, dictEn) in prefixMatches) {
                if (slots.size >= 3) break
                tryAddSlot(dictEn, dictGu, dictEn, false)
            }
        }

        return BufferAnalysis(
            roman = roman,
            status = status,
            correction = correction,
            suggestions = slots
        )
    }

    private fun romanizeAlgorithmic(word: String, mode: Mode): String {
        val consMap = if (mode == Mode.FORMAL) CONSONANTS_FORMAL else CONSONANTS_CASUAL
        val matraMap = if (mode == Mode.FORMAL) MATRAS_FORMAL else MATRAS_CASUAL
        val vowelMap = if (mode == Mode.FORMAL) INDEPENDENT_VOWELS_FORMAL else INDEPENDENT_VOWELS_CASUAL

        val chars = word.toCharArray()
        val units = ArrayList<SyllableUnit>(chars.size)

        var i = 0
        while (i < chars.size) {
            val ch = chars[i]
            val next = chars.getOrNull(i + 1)
            val next2 = chars.getOrNull(i + 2)

            val digit = DIGITS[ch]
            if (digit != null) {
                units.add(SyllableUnit(digit.toString(), false, false, false, false, false, true, ch))
                i++
                continue
            }

            if (ch == DANDA || ch == DOUBLE_DANDA) {
                units.add(SyllableUnit(".", false, false, false, false, false, true, ch))
                i++
                continue
            }

            if (ch == VIRAMA || ch == NUKTA) {
                i++
                continue
            }

            if (ch == VISARGA) {
                if (i == chars.size - 1) {
                    units.add(SyllableUnit("h", false, false, false, false, false, true, ch))
                }
                i++
                continue
            }

            if (ch == ANUSVARA || ch == CHANDRABINDU) {
                if (units.isNotEmpty()) {
                    units[units.size - 1].hasAnusvara = true
                }
                i++
                continue
            }

            val vowel = vowelMap[ch]
            if (vowel != null) {
                units.add(SyllableUnit(vowel, false, false, true, false, false, false, ch))
                i++
                continue
            }

            // Special conjunct: ક્ષ -> ksh
            if (ch == '\u0A95' && next == VIRAMA && next2 == '\u0AB7') {
                val unit = SyllableUnit("ksh", true, true, false, false, false, false, ch)
                i += 3
                val after = chars.getOrNull(i)
                if (after == VIRAMA) {
                    unit.hasTrailingVirama = true
                    i++
                } else {
                    val m = after?.let { matraMap[it] }
                    if (m != null) {
                        unit.text += m
                        unit.hasExplicitVowel = true
                        i++
                    }
                }
                units.add(unit)
                continue
            }

            // Special conjunct: જ્ઞ -> gn (formal) / gy (casual)
            if (ch == '\u0A9C' && next == VIRAMA && next2 == '\u0A9E') {
                val unit = SyllableUnit(
                    if (mode == Mode.FORMAL) "gn" else "gy",
                    true, true, false, false, false, false, ch
                )
                i += 3
                val after = chars.getOrNull(i)
                if (after == VIRAMA) {
                    unit.hasTrailingVirama = true
                    i++
                } else {
                    val m = after?.let { matraMap[it] }
                    if (m != null) {
                        unit.text += m
                        unit.hasExplicitVowel = true
                        i++
                    }
                }
                units.add(unit)
                continue
            }

            // Special conjunct: ચ્છ -> chh / chchh
            if (ch == '\u0A9A' && next == VIRAMA && next2 == '\u0A9B') {
                val unit = SyllableUnit(
                    if (mode == Mode.FORMAL) "chchh" else "chh",
                    true, true, false, false, false, false, ch
                )
                i += 3
                val after = chars.getOrNull(i)
                if (after == VIRAMA) {
                    unit.hasTrailingVirama = true
                    i++
                } else {
                    val m = after?.let { matraMap[it] }
                    if (m != null) {
                        unit.text += m
                        unit.hasExplicitVowel = true
                        i++
                    }
                }
                units.add(unit)
                continue
            }

            // Complex conjuncts: દ્ર -> dr, દ્વ -> dw/dv, ત્ર -> tr, શ્ર -> shr
            if (
                next == VIRAMA &&
                ((ch == '\u0AA6' && (next2 == '\u0AB0' || next2 == '\u0AB5')) ||
                    (ch == '\u0AA4' && next2 == '\u0AB0') ||
                    (ch == '\u0AB6' && next2 == '\u0AB0'))
            ) {
                val conjText = when {
                    ch == '\u0AA6' && next2 == '\u0AB0' -> "dr"
                    ch == '\u0AA6' && next2 == '\u0AB5' -> if (mode == Mode.FORMAL) "dv" else "dw"
                    ch == '\u0AB6' && next2 == '\u0AB0' -> "shr"
                    else -> "tr"
                }
                val unit = SyllableUnit(conjText, true, true, false, false, false, false, ch)
                i += 3
                val after = chars.getOrNull(i)
                if (after == VIRAMA) {
                    unit.hasTrailingVirama = true
                    i++
                } else {
                    val m = after?.let { matraMap[it] }
                    if (m != null) {
                        unit.text += m
                        unit.hasExplicitVowel = true
                        i++
                    }
                }
                units.add(unit)
                continue
            }

            val consRoman = consMap[ch]
            if (consRoman != null) {
                var roman = consRoman
                var j = i + 1
                if (chars.getOrNull(j) == NUKTA) {
                    roman = when (ch) {
                        '\u0A9C' -> "z"
                        '\u0AAB' -> "f"
                        else -> consRoman
                    }
                    j++
                }

                val unit = SyllableUnit(roman, true, false, false, false, false, false, ch)
                val afterCons = chars.getOrNull(j)
                if (afterCons == VIRAMA) {
                    unit.hasTrailingVirama = true
                    i = j + 1
                } else {
                    val m = afterCons?.let { matraMap[it] }
                    if (m != null) {
                        unit.text += m
                        unit.hasExplicitVowel = true
                        i = j + 1
                    } else {
                        i = j
                    }
                }
                units.add(unit)
                continue
            }

            val matra = matraMap[ch]
            if (matra != null) {
                if (units.isNotEmpty() && !units[units.size - 1].hasExplicitVowel) {
                    units[units.size - 1].text += matra
                    units[units.size - 1].hasExplicitVowel = true
                } else {
                    units.add(SyllableUnit(matra, false, false, true, false, false, false, ch))
                }
                i++
                continue
            }

            units.add(SyllableUnit(ch.toString(), false, false, false, false, false, true, ch))
            i++
        }

        // Right-to-left Ohala schwa deletion
        val keepSchwa = BooleanArray(units.size)
        var letterCount = 0
        for (u in units) {
            if (!u.isDigitOrOther) letterCount++
        }

        for (k in units.size - 1 downTo 0) {
            val u = units[k]
            if (!u.isConsonant || u.hasExplicitVowel || u.hasTrailingVirama) continue

            if (letterCount == 1) {
                keepSchwa[k] = true
                continue
            }

            val prev = units.getOrNull(k - 1)
            val next = units.getOrNull(k + 1)

            if (u.hasAnusvara) {
                keepSchwa[k] = true
                continue
            }

            if (next == null || next.isDigitOrOther) {
                keepSchwa[k] = (prev != null && prev.hasTrailingVirama) || u.isConjunct
                continue
            }

            val prevIsCluster = prev != null && prev.hasTrailingVirama
            val prevHasVowel = prev != null && !prev.isDigitOrOther &&
                (prev.hasExplicitVowel || (!prev.hasTrailingVirama && prev.isConsonant))
            val nextHasVowel = next.hasExplicitVowel || keepSchwa[k + 1]

            keepSchwa[k] = when {
                prev == null || prevIsCluster -> true
                prevHasVowel && nextHasVowel && !next.hasTrailingVirama -> false
                else -> true
            }
        }

        val sb = StringBuilder()
        for (k in units.indices) {
            val u = units[k]
            sb.append(u.text)
            if (u.isConsonant && !u.hasExplicitVowel && !u.hasTrailingVirama && keepSchwa[k]) {
                sb.append('a')
            }
            if (u.hasAnusvara) {
                val next = units.getOrNull(k + 1)
                if (next == null || next.isDigitOrOther) {
                    if (mode == Mode.FORMAL) {
                        sb.append('n')
                    }
                } else if (next.isConsonant && NASAL_CONSONANTS.contains(next.originalChar)) {
                    // Avoid doubled nasals like હંમેશા -> hammesha
                } else if (next.isConsonant && LABIAL_CONSONANTS.contains(next.originalChar)) {
                    sb.append('m')
                } else {
                    sb.append('n')
                }
            }
        }

        return sb.toString()
    }
}
