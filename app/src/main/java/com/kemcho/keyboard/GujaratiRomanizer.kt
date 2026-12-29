package com.kemcho.keyboard

/**
 * Reverse Transliteration engine: converts Gujarati Unicode (U+0A80–U+0AFF)
 * into natural, conversational Romanized Gujarati (English letters only).
 *
 * Strictly transliteration (sounds), NEVER English language translation.
 * Produces zero academic IAST diacritics (no ā, ṭ, ḍ, etc.).
 */
object GujaratiRomanizer {

    enum class Mode {
        CASUAL,
        FORMAL
    }

    private const val VIRAMA = '\u0ACD'      // ્
    private const val ANUSVARA = '\u0A82'    // ં
    private const val CHANDRABINDU = '\u0A81' // ઁ
    private const val VISARGA = '\u0A83'     // ઃ
    private const val NUKTA = '\u0ABC'       // ઼
    private const val DANDA = '\u0964'       // ।
    private const val DOUBLE_DANDA = '\u0965'// ॥

    private val LABIAL_CONSONANTS = setOf(
        '\u0AAA', // પ
        '\u0AAB', // ફ
        '\u0AAC', // બ
        '\u0AAD', // ભ
        '\u0AAE'  // મ
    )

    private val INDEPENDENT_VOWELS_CASUAL = hashMapOf(
        '\u0A85' to "a",   // અ
        '\u0A86' to "aa",  // આ (word-initial kept crisp like aavu, aaje or dictionary overridden)
        '\u0A87' to "i",   // ઇ
        '\u0A88' to "ee",  // ઈ
        '\u0A89' to "u",   // ઉ
        '\u0A8A' to "oo",  // ઊ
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
     * 180+ high-frequency everyday Gujarati WhatsApp/chat words mapped to
     * natural Casual Romanized spellings.
     */
    val CASUAL_DICTIONARY: HashMap<String, String> = hashMapOf(
        "કેમ" to "kem",
        "છો" to "cho",
        "છે" to "che",
        "છું" to "chu",
        "હું" to "hu",
        "તમે" to "tame",
        "તું" to "tu",
        "તમને" to "tamne",
        "તને" to "tane",
        "મને" to "mane",
        "આપણે" to "apne",
        "અમે" to "ame",
        "તે" to "te",
        "તેઓ" to "teo",
        "શું" to "su",
        "ક્યાં" to "kya",
        "ક્યારે" to "kyare",
        "કેવી" to "kevi",
        "કેવો" to "kevo",
        "કેવા" to "keva",
        "કેવું" to "kevu",
        "કેટલું" to "ketlu",
        "કેટલા" to "ketla",
        "કેટલી" to "ketli",
        "મજામાં" to "majama",
        "મજા" to "maja",
        "બરાબર" to "barabar",
        "સારું" to "saru",
        "સારો" to "saro",
        "સારી" to "sari",
        "સારા" to "sara",
        "નથી" to "nathi",
        "નહીં" to "nahi",
        "નહિ" to "nahi",
        "હા" to "ha",
        "ના" to "na",
        "હો" to "ho",
        "પણ" to "pan",
        "અને" to "ane",
        "અથવા" to "athva",
        "તો" to "to",
        "જો" to "jo",
        "માટે" to "mate",
        "સાથે" to "sathe",
        "પાસે" to "pase",
        "પછી" to "pachi",
        "પહેલા" to "pahela",
        "હવે" to "have",
        "હમણાં" to "hamna",
        "આજે" to "aaje",
        "કાલે" to "kaale",
        "ગઈકાલે" to "gaikale",
        "અત્યારે" to "atyare",
        "સવારે" to "savare",
        "બપોરે" to "bapore",
        "સાંજે" to "sanje",
        "રાત્રે" to "ratre",
        "શુભ" to "shubh",
        "સવાર" to "savar",
        "રાત્રિ" to "ratri",
        "રાત" to "raat",
        "દિવસ" to "divas",
        "નમસ્તે" to "namaste",
        "નમસ્કાર" to "namaskar",
        "જય" to "jay",
        "શ્રી" to "shree",
        "કૃષ્ણ" to "krishna",
        "આવજો" to "aavjo",
        "આભાર" to "aabhar",
        "ધન્યવાદ" to "dhanyavad",
        "માફ" to "maaf",
        "કરો" to "karo",
        "કરું" to "karu",
        "કરીશ" to "karish",
        "કરવું" to "karvu",
        "કર્યું" to "karyu",
        "કર્યા" to "karya",
        "કરી" to "kari",
        "કરે" to "kare",
        "કર" to "kar",
        "જાઉં" to "jau",
        "જવું" to "javu",
        "જાઓ" to "jao",
        "જાવ" to "jaav",
        "જઈશ" to "jaish",
        "જશે" to "jashe",
        "ગયો" to "gayo",
        "ગઈ" to "gai",
        "ગયા" to "gaya",
        "ગયું" to "gayu",
        "આવ્યો" to "aavyo",
        "આવી" to "aavi",
        "આવ્યા" to "aavya",
        "આવ્યું" to "aavyu",
        "આવો" to "aavo",
        "આવ" to "aav",
        "આવું" to "aavu",
        "આવીશ" to "aavish",
        "આવશે" to "aavshe",
        "બોલો" to "bolo",
        "બોલ" to "bol",
        "બોલવું" to "bolvu",
        "બોલ્યો" to "bolyo",
        "કહો" to "kaho",
        "કહે" to "kahe",
        "કહ્યું" to "kahyu",
        "જોઈએ" to "joie",
        "મળીએ" to "malie",
        "મળ્યો" to "malyo",
        "મળ્યા" to "malya",
        "મળી" to "mali",
        "મળશે" to "malshe",
        "ચાલો" to "chalo",
        "ચાલ" to "chal",
        "બેસો" to "beso",
        "જમ્યા" to "jamya",
        "જમી" to "jami",
        "જમ્યો" to "jamyo",
        "જમવાનું" to "jamvanu",
        "જમો" to "jamo",
        "ખાવાનું" to "khavanu",
        "પાણી" to "pani",
        "ચા" to "cha",
        "કોફી" to "coffee",
        "ઘર" to "ghar",
        "ઘરે" to "ghare",
        "કામ" to "kaam",
        "ઓફિસ" to "office",
        "ફોન" to "phone",
        "મેસેજ" to "message",
        "વાત" to "vaat",
        "વાતો" to "vaato",
        "વાતચીત" to "vaatchit",
        "ખબર" to "khabar",
        "સમાચાર" to "samachar",
        "સમજાયું" to "samjayu",
        "સમજવું" to "samajvu",
        "સમજ" to "samaj",
        "બહુ" to "bahu",
        "ખૂબ" to "khub",
        "થોડું" to "thodu",
        "વધારે" to "vadhare",
        "ઓછું" to "ochu",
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
        "આપણું" to "aapnu",
        "નામ" to "naam",
        "ભાઈ" to "bhai",
        "બહેન" to "bahen",
        "બેન" to "ben",
        "મિત્ર" to "mitra",
        "દોસ્ત" to "dost",
        "મમ્મી" to "mummy",
        "પપ્પા" to "pappa",
        "દાદા" to "dada",
        "દાદી" to "dadi",
        "કાકા" to "kaka",
        "મામા" to "mama",
        "પ્રેમ" to "prem",
        "યાદ" to "yaad",
        "ચિંતા" to "chinta",
        "એકદમ" to "ekdam",
        "જલ્દી" to "jaldi",
        "ધીમે" to "dhime",
        "બધા" to "badha",
        "બધું" to "badhu",
        "બધી" to "badhi",
        "કોઈ" to "koi",
        "કંઈ" to "kai",
        "કઈ" to "kai",
        "ઓકે" to "ok",
        "ભલે" to "bhale",
        "વાહ" to "wah",
        "અરે" to "are",
        "લે" to "le",
        "દે" to "de",
        "લઈ" to "lai",
        "દઈ" to "dai",
        "રહ્યો" to "rahyo",
        "રહી" to "rahi",
        "રહ્યા" to "rahya",
        "રહ્યું" to "rahyu",
        "થયું" to "thayu",
        "થશે" to "thashe",
        "થઈ" to "thai",
        "થયો" to "thayo",
        "થયા" to "thaya",
        "હતું" to "hatu",
        "હતો" to "hato",
        "હતી" to "hati",
        "હતા" to "hata",
        "માત્ર" to "matra",
        "એક" to "ek",
        "બે" to "be",
        "ત્રણ" to "tran",
        "ચાર" to "char",
        "પાંચ" to "panch",
        "હોય" to "hoy",
        "હોવું" to "hovu",
        "શકું" to "shaku",
        "શકે" to "shake",
        "શકીએ" to "shakie",
        "મસ્ત" to "mast",
        "સુંદર" to "sundar",
        "ઝકાસ" to "jhakas",
        "હેલો" to "hello",
        "હાય" to "hi",
        "બાય" to "bye",
        "સોરી" to "sorry",
        "પ્લીઝ" to "please",
        "સમય" to "samay",
        "રસ્તો" to "rasto",
        "પૈસા" to "paisa",
        "મદદ" to "madad",
        "જરૂર" to "jarur",
        "જરૂરી" to "jaruri",
        "ખાસ" to "khaas",
        "સાચું" to "sachu",
        "સાચી" to "sachi",
        "ખોટું" to "khotu",
        "ઉપર" to "upar",
        "નીચે" to "niche",
        "અંદર" to "andar",
        "બહાર" to "bahar",
        "આગળ" to "aagal",
        "પાછળ" to "paachal",
        "અહીં" to "ahi",
        "ત્યાં" to "tya",
        "હજી" to "haji",
        "હજુ" to "haju",
        "ફરી" to "fari",
        "બીજું" to "biju",
        "નવું" to "navu",
        "જૂનું" to "junu",
        "મોટું" to "motu",
        "નાનું" to "nanu",
        "ઠીક" to "thik",
        "ખુશ" to "khush",
        "મળો" to "malo",
        "વાંચો" to "vancho",
        "લખો" to "lakho",
        "સાંભળો" to "sambhalo",
        "બતાવો" to "batavo",
        "મોકલો" to "moklo",
        "આપો" to "aapo",
        "પહોંચી" to "pahonchi",
        "પહોંચ્યો" to "pahonchyo",
        "ગુજરાતી" to "gujarati",
        "ગુજરાત" to "gujarat",
        "અમદાવાદ" to "ahmedabad",
        "સુરત" to "surat",
        "વડોદરા" to "vadodara",
        "રાજકોટ" to "rajkot",
        "દિવાળી" to "diwali",
        "ઉત્તરાયણ" to "uttarayan",
        "નવરાત્રી" to "navratri",
        "ગરબા" to "garba",
        "કંપની" to "company",
        "સંબંધ" to "sambandh",
        "સમયસર" to "samaysar",
        "કામકાજ" to "kaamkaaj",
        "ઘણું" to "ghanu",
        "જોવાનું" to "jovanu",
        "જવાનું" to "javanu",
        "આવવાનું" to "aavvanu",
        "કરવાનું" to "karvanu",
        "લખવાનું" to "lakhvanu",
        "વાંચવાનું" to "vanchvanu"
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
    }

    /**
     * Checks whether a character belongs to the Gujarati Unicode block (U+0A80–U+0AFF).
     */
    fun isGujaratiChar(c: Char): Boolean {
        return c in '\u0A80'..'\u0AFF'
    }

    fun isBaseConsonant(c: Char): Boolean {
        return CONSONANTS_CASUAL.containsKey(c)
    }

    /**
     * Transliterate a single Gujarati word buffer into Romanized Gujarati.
     * Priority:
     * 1. User custom dictionary override
     * 2. Mode high-frequency dictionary (Casual or Formal)
     * 3. Rule-based transliterator with schwa deletion & contextual anusvara
     */
    fun romanizeWord(
        word: String,
        mode: Mode = Mode.CASUAL,
        customOverrides: Map<String, String> = emptyMap()
    ): String {
        if (word.isEmpty()) return ""

        val cleaned = word.replace("\u200C", "").replace("\u200D", "")

        customOverrides[cleaned]?.let { return it }
        customOverrides[word]?.let { return it }

        val activeDict = if (mode == Mode.FORMAL) FORMAL_DICTIONARY else CASUAL_DICTIONARY
        activeDict[cleaned]?.let { return it }

        return romanizeAlgorithmic(cleaned, mode)
    }

    /**
     * Transliterate a full string containing Gujarati runs, spaces, punctuation, and Latin text.
     */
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

    /**
     * Returns 1–2 alternate spelling suggestions for the Candidate/Preview strip
     * so users can tap to override (e.g., "cho" <-> "chho", "su" <-> "shu" / "shun").
     */
    fun getAlternates(
        gujaratiWord: String,
        currentRoman: String,
        mode: Mode,
        customOverrides: Map<String, String> = emptyMap()
    ): List<String> {
        if (gujaratiWord.isEmpty()) return emptyList()
        val alts = LinkedHashSet<String>()

        // Opposite mode output (guarantees "cho" <-> "chho", "hu" <-> "hun", "majama" <-> "majaamaa")
        val otherMode = if (mode == Mode.CASUAL) Mode.FORMAL else Mode.CASUAL
        val otherSpelling = romanizeWord(gujaratiWord, otherMode, emptyMap())
        if (otherSpelling.isNotEmpty() && !otherSpelling.equals(currentRoman, ignoreCase = true)) {
            alts.add(otherSpelling)
        }

        // Extra natural WhatsApp alternates for popular words
        when (gujaratiWord) {
            "શું" -> { alts.add("shu"); alts.add("shun"); alts.add("su") }
            "છો" -> { alts.add("chho"); alts.add("cho") }
            "છે" -> { alts.add("chhe"); alts.add("che") }
            "છું" -> { alts.add("chhu"); alts.add("chu"); alts.add("chhun") }
            "હું" -> { alts.add("hun"); alts.add("hoon"); alts.add("hu") }
            "મજામાં" -> { alts.add("majaamaa"); alts.add("majamaa") }
            "આવું" -> { alts.add("avu"); alts.add("aavun") }
            "જાઉં" -> { alts.add("jau"); alts.add("jaaun") }
            "કેમ" -> { alts.add("Kem"); alts.add("km") }
            "સારું" -> { alts.add("saru"); alts.add("saaru") }
            "નથી" -> { alts.add("nathi"); alts.add("nathee") }
            "બહુ" -> { alts.add("bahu"); alts.add("bov") }
            "ખૂબ" -> { alts.add("khub"); alts.add("khoob") }
            "કામ" -> { alts.add("kam"); alts.add("kaam") }
            "નામ" -> { alts.add("nam"); alts.add("naam") }
            "આભાર" -> { alts.add("abhar"); alts.add("aabhar") }
            "આવજો" -> { alts.add("avjo"); alts.add("aavjo") }
        }

        // If user has a custom override, still offer the built-in algorithmic/dict default
        if (customOverrides.containsKey(gujaratiWord)) {
            val builtIn = romanizeWord(gujaratiWord, mode, emptyMap())
            if (builtIn.isNotEmpty() && !builtIn.equals(currentRoman, ignoreCase = true)) {
                alts.add(builtIn)
            }
        }

        alts.removeAll { it.equals(currentRoman, ignoreCase = true) }
        return alts.take(2)
    }

    private fun romanizeAlgorithmic(word: String, mode: Mode): String {
        val consMap = if (mode == Mode.FORMAL) CONSONANTS_FORMAL else CONSONANTS_CASUAL
        val matraMap = if (mode == Mode.FORMAL) MATRAS_FORMAL else MATRAS_CASUAL
        val vowelMap = if (mode == Mode.FORMAL) INDEPENDENT_VOWELS_FORMAL else INDEPENDENT_VOWELS_CASUAL

        val chars = word.toCharArray()
        val totalLetters = chars.count { isLetter(it) }
        val sb = StringBuilder()

        var i = 0
        while (i < chars.size) {
            val ch = chars[i]
            val next = chars.getOrNull(i + 1)
            val next2 = chars.getOrNull(i + 2)

            val digit = DIGITS[ch]
            if (digit != null) {
                sb.append(digit)
                i++
                continue
            }

            if (ch == DANDA || ch == DOUBLE_DANDA) {
                sb.append('.')
                i++
                continue
            }

            if (ch == VIRAMA || ch == NUKTA) {
                i++
                continue
            }

            if (ch == VISARGA) {
                sb.append('h')
                i++
                continue
            }

            if (ch == ANUSVARA || ch == CHANDRABINDU) {
                val isWordEnd = (i == chars.size - 1)
                when {
                    isWordEnd -> {
                        if (mode == Mode.FORMAL) {
                            sb.append('n')
                        }
                        // Casual mode keeps trailing nasal soft/silent (e.g. hu, chu, majama)
                    }
                    next != null && LABIAL_CONSONANTS.contains(next) -> sb.append('m')
                    else -> sb.append('n')
                }
                i++
                continue
            }

            val vowel = vowelMap[ch]
            if (vowel != null) {
                sb.append(vowel)
                i++
                continue
            }

            // Common conjunct: ક્ષ -> ksh
            if (ch == '\u0A95' && next == VIRAMA && next2 == '\u0AB7') {
                sb.append("ksh")
                i += 3
                val after = chars.getOrNull(i)
                if (after != null && matraMap.containsKey(after)) {
                    sb.append(matraMap[after])
                    i++
                } else if (after == VIRAMA) {
                    i++
                } else if (after != null && isLetter(after)) {
                    sb.append('a')
                }
                continue
            }

            // Common conjunct: જ્ઞ -> gn (formal) / gy (casual)
            if (ch == '\u0A9C' && next == VIRAMA && next2 == '\u0A9E') {
                sb.append(if (mode == Mode.FORMAL) "gn" else "gy")
                i += 3
                val after = chars.getOrNull(i)
                if (after != null && matraMap.containsKey(after)) {
                    sb.append(matraMap[after])
                    i++
                } else if (after == VIRAMA) {
                    i++
                } else if (after != null && isLetter(after)) {
                    sb.append('a')
                }
                continue
            }

            val consRoman = consMap[ch]
            if (consRoman != null) {
                var j = i + 1
                if (chars.getOrNull(j) == NUKTA) {
                    when (ch) {
                        '\u0A9C' -> sb.append('z')
                        '\u0AAB' -> sb.append('f')
                        else -> sb.append(consRoman)
                    }
                    j++
                } else {
                    sb.append(consRoman)
                }

                val afterCons = chars.getOrNull(j)
                if (afterCons == VIRAMA) {
                    // Virama explicitly suppresses the inherent 'a'
                    i = j + 1
                    continue
                }

                val matraRoman = afterCons?.let { matraMap[it] }
                if (matraRoman != null) {
                    sb.append(matraRoman)
                    i = j + 1
                    continue
                }

                val remainingLetters = countLettersFrom(chars, j)
                when {
                    // (a) Final schwa deletion on multi-letter words
                    remainingLetters == 0 -> {
                        if (totalLetters == 1) {
                            sb.append('a')
                        }
                    }
                    // (b) Medial schwa deletion for natural Gujarati verbs/nouns (VCV before a vowel-marked syllable)
                    shouldDeleteMedialSchwa(chars, i, j, totalLetters, remainingLetters) -> {
                        // Drop silent middle 'a'
                    }
                    else -> {
                        sb.append('a')
                    }
                }

                i = j
                continue
            }

            val matra = matraMap[ch]
            if (matra != null) {
                sb.append(matra)
                i++
                continue
            }

            sb.append(ch)
            i++
        }

        return sb.toString()
    }

    private fun shouldDeleteMedialSchwa(
        chars: CharArray,
        consIndex: Int,
        afterIndex: Int,
        totalLetters: Int,
        remainingLetters: Int
    ): Boolean {
        if (totalLetters < 3 || consIndex == 0 || remainingLetters <= 0) return false

        val nextChar = chars.getOrNull(afterIndex) ?: return false
        if (!isBaseConsonant(nextChar)) return false

        val nextModifier = chars.getOrNull(afterIndex + 1)
        val nextHasExplicitVowel = nextModifier != null &&
            (MATRAS_CASUAL.containsKey(nextModifier) || nextModifier == ANUSVARA)

        if (!nextHasExplicitVowel) return false

        // Keep 'a' after 'y'/'r'/'h' if prev had no vowel, drop after CV + bare consonant + CV
        val prevChar = chars.getOrNull(consIndex - 1) ?: return false
        val prevHadExplicitVowel = MATRAS_CASUAL.containsKey(prevChar) ||
            INDEPENDENT_VOWELS_CASUAL.containsKey(prevChar)

        // Common 3-letter verb stem ending in -વું / -વો / -વા (e.g., કરવું -> karvu, બોલવું -> bolvu)
        if (totalLetters >= 3 && nextChar == '\u0AB5' && remainingLetters == 1) {
            return true
        }

        return prevHadExplicitVowel && nextHasExplicitVowel
    }

    private fun isLetter(c: Char): Boolean {
        return CONSONANTS_CASUAL.containsKey(c) || INDEPENDENT_VOWELS_CASUAL.containsKey(c)
    }

    private fun countLettersFrom(chars: CharArray, start: Int): Int {
        var count = 0
        for (k in start until chars.size) {
            if (isLetter(chars[k])) count++
        }
        return count
    }
}
