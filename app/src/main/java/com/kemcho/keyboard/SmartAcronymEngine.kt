package com.kemcho.keyboard

/**
 * Pure Kotlin smart acronym & spoken English-letter decoder for Gujarati and Hindi.
 *
 * Solves the exact case where users type English acronyms phonetically in Indic scripts:
 * - "વીસી" / "વિસી" / "वीसी" / "विसी" -> "VC" (instead of "vi", "si", "visi", or "veesi")
 * - "વી" + "સી" or "वी" + "सी" (across a space) -> suggests "VC"
 * - "પીડીએફ" / "पीडीएफ" -> "PDF", "ઓટીપી" / "ओटीपी" -> "OTP", "સીબીએસઈ" / "सीबीएसई" -> "CBSE"
 * - Any other 2..6 letter spoken English sequence (e.g., "બીબીએ" -> "BBA", "પીપીટી" -> "PPT")
 *
 * Real Indic words (like "વીસ" = 20, "બસ" = bus) are never overridden by greedy decoding.
 */
object SmartAcronymEngine {

    /** Curated exact Gujarati acronyms (primary Slot 1 output). */
    val GUJARATI_EXACT_ACRONYMS: Map<String, String> = hashMapOf(
        "વીસી" to "VC",
        "વિસી" to "VC",
        "વી.સી." to "VC",
        "પીસી" to "PC",
        "એસી" to "AC",
        "ટીવી" to "TV",
        "આઈડી" to "ID",
        "આઇડી" to "ID",
        "ઓટીપી" to "OTP",
        "પીડીએફ" to "PDF",
        "યુપીઆઈ" to "UPI",
        "યુપીઆઇ" to "UPI",
        "એટીએમ" to "ATM",
        "ડીપી" to "DP",
        "ડીએમ" to "DM",
        "જીએમ" to "GM",
        "જીએન" to "GN",
        "વીઆઈપી" to "VIP",
        "વીઆઇપી" to "VIP",
        "એઆઈ" to "AI",
        "એઆઇ" to "AI",
        "સીસીટીવી" to "CCTV",
        "એલઈડી" to "LED",
        "એલસીડી" to "LCD",
        "યુએસબી" to "USB",
        "જીપીએસ" to "GPS",
        "એસએમએસ" to "SMS",
        "જીએસટી" to "GST",
        "ઈએમઆઈ" to "EMI",
        "કેવાયસી" to "KYC",
        "એફઆઈઆર" to "FIR",
        "એનઓસી" to "NOC",
        "સીવીવી" to "CVV",
        "સીઈઓ" to "CEO",
        "સીએફઓ" to "CFO",
        "એમડી" to "MD",
        "એચઆર" to "HR",
        "પીઆર" to "PR",
        "સીવી" to "CV",
        "સીએ" to "CA",
        "એમબી" to "MB",
        "જીબી" to "GB",
        "કેબી" to "KB",
        "ટીબી" to "TB",
        "આઈપી" to "IP",
        "યુઆઈ" to "UI",
        "યુએક્સ" to "UX",
        "ક્યુઆર" to "QR",
        "યુઆરએલ" to "URL",
        "આરસી" to "RC",
        "ડીએલ" to "DL",
        "એનજીઓ" to "NGO",
        "આરબીઆઈ" to "RBI",
        "એસબીઆઈ" to "SBI",
        "એચડીએફસી" to "HDFC",
        "એલઆઈસી" to "LIC",
        "આઈપીએલ" to "IPL",
        "સીબીએસઈ" to "CBSE",
        "એમબીબીએસ" to "MBBS",
        "બીજેપી" to "BJP",
        "એનઆરઆઈ" to "NRI",
        "એનઆરઆઇ" to "NRI",
        "એચડી" to "HD",
        "એસડી" to "SD",
        "ઓએમજી" to "OMG",
        "એલઓએલ" to "LOL",
        "બીઆરબી" to "BRB",
        "ડીજે" to "DJ",
        "પીએમ" to "PM",
        "એએમ" to "AM",
        "સીએમ" to "CM",
        "એમપી" to "MP",
        "એમએલએ" to "MLA",
        "આઈટી" to "IT",
        "ઓટીટી" to "OTT",
        "સીઓડી" to "COD",
        "બીસીએ" to "BCA",
        "એમસીએ" to "MCA",
        "એમબીએ" to "MBA",
        "એલએલબી" to "LLB",
        "આઈઆઈટી" to "IIT",
        "આઈઆઈએમ" to "IIM",
        "યુપીએસસી" to "UPSC",
        "જીપીએસસી" to "GPSC",
        "એસએસસી" to "SSC",
        "એચએસસી" to "HSC",
        "એનસીસી" to "NCC",
        "એનએસએસ" to "NSS"
    )

    /** Curated exact Hindi acronyms (primary Slot 1 output). */
    val HINDI_EXACT_ACRONYMS: Map<String, String> = hashMapOf(
        "वीसी" to "VC",
        "विसी" to "VC",
        "वी.सी." to "VC",
        "पीसी" to "PC",
        "एसी" to "AC",
        "टीवी" to "TV",
        "आईडी" to "ID",
        "आइडी" to "ID",
        "ओटीपी" to "OTP",
        "पीडीएफ" to "PDF",
        "यूपीआई" to "UPI",
        "एटीएम" to "ATM",
        "डीपी" to "DP",
        "डीएम" to "DM",
        "जीएम" to "GM",
        "जीएन" to "GN",
        "वीआईपी" to "VIP",
        "एआई" to "AI",
        "सीसीटीवी" to "CCTV",
        "एलईडी" to "LED",
        "एलसीडी" to "LCD",
        "यूएसबी" to "USB",
        "जीपीएस" to "GPS",
        "एसएमएस" to "SMS",
        "जीएसटी" to "GST",
        "ईएमआई" to "EMI",
        "केवाईसी" to "KYC",
        "एफआईआर" to "FIR",
        "एनओसी" to "NOC",
        "सीवीवी" to "CVV",
        "सीईओ" to "CEO",
        "सीएफओ" to "CFO",
        "एमडी" to "MD",
        "एचआर" to "HR",
        "पीआर" to "PR",
        "सीवी" to "CV",
        "सीए" to "CA",
        "एमबी" to "MB",
        "जीबी" to "GB",
        "केबी" to "KB",
        "टीबी" to "TB",
        "आईपी" to "IP",
        "यूआई" to "UI",
        "यूएक्स" to "UX",
        "क्यूआर" to "QR",
        "यूआरएल" to "URL",
        "आरसी" to "RC",
        "डीएल" to "DL",
        "एनजीओ" to "NGO",
        "आरबीआई" to "RBI",
        "एसबीआई" to "SBI",
        "एचडीएफसी" to "HDFC",
        "एलआईसी" to "LIC",
        "आईपीएल" to "IPL",
        "सीबीएसई" to "CBSE",
        "एमबीबीएस" to "MBBS",
        "बीजेपी" to "BJP",
        "एनआरआई" to "NRI",
        "एचडी" to "HD",
        "एसडी" to "SD",
        "ओएमजी" to "OMG",
        "एलओएल" to "LOL",
        "बीआरबी" to "BRB",
        "डीजे" to "DJ",
        "पीएम" to "PM",
        "एएम" to "AM",
        "सीएम" to "CM",
        "एमपी" to "MP",
        "एमएलए" to "MLA",
        "आईटी" to "IT",
        "ओटीटी" to "OTT",
        "सीओडी" to "COD",
        "बीसीए" to "BCA",
        "एमसीए" to "MCA",
        "एमबीए" to "MBA",
        "एलएलबी" to "LLB",
        "आईआईटी" to "IIT",
        "आईआईएम" to "IIM",
        "यूपीएससी" to "UPSC",
        "एसएससी" to "SSC",
        "एनसीसी" to "NCC",
        "एनएसएस" to "NSS"
    )

    // Spoken English letter names in Gujarati (longest tokens matched first)
    private val GU_LETTER_TOKENS: List<Pair<String, String>> = listOf(
        "ડબલ્યુ" to "W", "ડબલ્યૂ" to "W",
        "એક્સ" to "X", "એકસ" to "X",
        "ક્યુ" to "Q", "ક્યૂ" to "Q",
        "ઝેડ" to "Z", "જેડ" to "Z",
        "આઈ" to "I", "આઇ" to "I",
        "એફ" to "F", "એચ" to "H", "એલ" to "L", "એમ" to "M", "એન" to "N", "એસ" to "S",
        "આર" to "R", "વાય" to "Y",
        "બી" to "B", "બિ" to "B",
        "સી" to "C", "સિ" to "C",
        "ડી" to "D", "ડિ" to "D",
        "જી" to "G", "જિ" to "G",
        "જે" to "J", "કે" to "K",
        "પી" to "P", "પિ" to "P",
        "ટી" to "T", "ટિ" to "T",
        "યુ" to "U", "યૂ" to "U",
        "વી" to "V", "વિ" to "V",
        "એ" to "A", "ઈ" to "E", "ઇ" to "E", "ઓ" to "O"
    )

    // Spoken English letter names in Hindi (longest tokens matched first)
    private val HI_LETTER_TOKENS: List<Pair<String, String>> = listOf(
        "डब्ल्यू" to "W", "डब्लू" to "W",
        "एक्स" to "X", "एकस" to "X",
        "क्यू" to "Q", "क्यु" to "Q",
        "ज़ेड" to "Z", "जेड" to "Z",
        "आई" to "I", "आइ" to "I",
        "एफ" to "F", "एच" to "H", "एल" to "L", "एम" to "M", "एन" to "N", "एस" to "S",
        "आर" to "R", "वाई" to "Y", "वाइ" to "Y",
        "बी" to "B", "बि" to "B",
        "सी" to "C", "सि" to "C",
        "डी" to "D", "डि" to "D",
        "जी" to "G", "जि" to "G",
        "जे" to "J", "के" to "K",
        "पी" to "P", "पि" to "P",
        "टी" to "T", "टि" to "T",
        "यू" to "U", "यु" to "U",
        "वी" to "V", "वि" to "V",
        "ए" to "A", "ई" to "E", "इ" to "E", "ओ" to "O"
    )

    private val GU_LETTER_MAP: Map<String, String> = HashMap<String, String>().apply {
        for ((k, v) in GU_LETTER_TOKENS) put(k, v)
    }

    private val HI_LETTER_MAP: Map<String, String> = HashMap<String, String>().apply {
        for ((k, v) in HI_LETTER_TOKENS) put(k, v)
    }

    // Also allow joining a previous Romanized letter/syllable with current letter (e.g., "V" or "vi" + "સી" -> "VC")
    private val ROMAN_SINGLE_LETTER_PREFIX: Map<String, String> = hashMapOf(
        "a" to "A", "b" to "B", "bi" to "B", "bee" to "B",
        "c" to "C", "si" to "C", "see" to "C",
        "d" to "D", "di" to "D", "dee" to "D",
        "e" to "E", "ee" to "E",
        "f" to "F", "ef" to "F",
        "g" to "G", "gi" to "G", "ji" to "G", "gee" to "G",
        "h" to "H", "ech" to "H",
        "i" to "I", "ai" to "I", "aai" to "I",
        "j" to "J", "je" to "J",
        "k" to "K", "ke" to "K",
        "l" to "L", "el" to "L",
        "m" to "M", "em" to "M",
        "n" to "N", "en" to "N",
        "o" to "O",
        "p" to "P", "pi" to "P", "pee" to "P",
        "q" to "Q", "kyu" to "Q",
        "r" to "R", "aar" to "R",
        "s" to "S", "es" to "S",
        "t" to "T", "ti" to "T", "tee" to "T",
        "u" to "U", "yu" to "U",
        "v" to "V", "vi" to "V", "vee" to "V",
        "w" to "W", "x" to "X", "y" to "Y", "z" to "Z"
    )

    fun getExactAcronym(word: String, isHindi: Boolean): String? {
        val clean = word.trim()
        if (clean.isEmpty()) return null
        return if (isHindi) HINDI_EXACT_ACRONYMS[clean] else GUJARATI_EXACT_ACRONYMS[clean]
    }

    /**
     * Returns uppercase single letter if [word] is exactly one spoken English letter name
     * (e.g., "વી" -> "V", "સી" -> "C", "वी" -> "V", "सी" -> "C").
     */
    fun getSingleLetter(word: String, isHindi: Boolean): String? {
        val clean = word.trim()
        if (clean.isEmpty()) return null
        return if (isHindi) HI_LETTER_MAP[clean] else GU_LETTER_MAP[clean]
    }

    /**
     * Greedily decodes a 2..6 letter spoken English acronym (with optional spaces or dots).
     * Returns null if any characters cannot be cleanly matched as English letter names.
     */
    fun decodeAcronym(word: String, isHindi: Boolean): String? {
        val clean = word.replace(".", "").replace(" ", "").trim()
        if (clean.isEmpty()) return null

        val exact = if (isHindi) HINDI_EXACT_ACRONYMS[clean] else GUJARATI_EXACT_ACRONYMS[clean]
        if (exact != null) return exact

        val tokens = if (isHindi) HI_LETTER_TOKENS else GU_LETTER_TOKENS
        val result = StringBuilder()
        var index = 0
        while (index < clean.length) {
            var matched = false
            for ((token, letter) in tokens) {
                if (clean.startsWith(token, startIndex = index)) {
                    result.append(letter)
                    index += token.length
                    matched = true
                    break
                }
            }
            if (!matched) return null
        }

        val out = result.toString()
        return if (out.length in 2..6) out else null
    }

    /**
     * If the user just committed a single spoken letter (like "V" or "vi") and is now typing
     * another single spoken letter (like "સી" or "सी"), returns the combined acronym (e.g. "VC").
     */
    fun combineWithPreviousLetter(previousCommitted: String, currentIndicWord: String, isHindi: Boolean): String? {
        val prevClean = previousCommitted.trim().lowercase()
        if (prevClean.isEmpty()) return null
        val firstLetter = ROMAN_SINGLE_LETTER_PREFIX[prevClean] ?: return null
        val secondLetter = getSingleLetter(currentIndicWord, isHindi) ?: return null
        val combined = "$firstLetter$secondLetter"
        return if (combined.length == 2) combined else null
    }
}
