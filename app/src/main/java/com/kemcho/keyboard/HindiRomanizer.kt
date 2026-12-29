package com.kemcho.keyboard

/**
 * Pure Kotlin offline Hindi (Devanagari) to natural Hinglish / Romanized Hindi
 * transliteration engine featuring:
 * - Right-to-left Ohala schwa deletion
 * - Context-aware anusvara ('m' before labials, 'n' elsewhere, nasal dedup)
 * - Complex conjunct support (क्ष, ज्ञ, त्र, श्र, द्व, द्र, च्छ)
 * - Live spell-check status + 3-slot dynamic suggestion analysis
 */
object HindiRomanizer {

    private const val VIRAMA = '\u094D'
    private const val ANUSVARA = '\u0902'
    private const val CHANDRABINDU = '\u0901'
    private const val VISARGA = '\u0903'
    private const val NUKTA = '\u093C'
    private const val DANDA = '\u0964'
    private const val DOUBLE_DANDA = '\u0965'

    private val LABIAL_CONSONANTS = setOf('\u092A', '\u092B', '\u092C', '\u092D', '\u092E')
    private val NASAL_CONSONANTS = setOf('\u0919', '\u091E', '\u0923', '\u0928', '\u092E')

    private val DIGITS: Map<Char, Int> = hashMapOf(
        '\u0966' to 0, '\u0967' to 1, '\u0968' to 2, '\u0969' to 3, '\u096A' to 4,
        '\u096B' to 5, '\u096C' to 6, '\u096D' to 7, '\u096E' to 8, '\u096F' to 9
    )

    private val INDEPENDENT_VOWELS_CASUAL: Map<Char, String> = hashMapOf(
        '\u0905' to "a", '\u0906' to "aa", '\u0907' to "i", '\u0908' to "ee",
        '\u0909' to "u", '\u090A' to "oo", '\u090B' to "ri", '\u090F' to "e",
        '\u0910' to "ai", '\u0913' to "o", '\u0914' to "au"
    )

    private val INDEPENDENT_VOWELS_FORMAL: Map<Char, String> = hashMapOf(
        '\u0905' to "a", '\u0906' to "aa", '\u0907' to "i", '\u0908' to "ee",
        '\u0909' to "u", '\u090A' to "oo", '\u090B' to "ri", '\u090F' to "e",
        '\u0910' to "ai", '\u0913' to "o", '\u0914' to "au"
    )

    private val CONSONANTS_CASUAL: Map<Char, String> = hashMapOf(
        '\u0915' to "k", '\u0916' to "kh", '\u0917' to "g", '\u0918' to "gh", '\u0919' to "ng",
        '\u091A' to "ch", '\u091B' to "chh", '\u091C' to "j", '\u091D' to "jh", '\u091E' to "ny",
        '\u091F' to "t", '\u0920' to "th", '\u0921' to "d", '\u0922' to "dh", '\u0923' to "n",
        '\u0924' to "t", '\u0925' to "th", '\u0926' to "d", '\u0927' to "dh", '\u0928' to "n",
        '\u092A' to "p", '\u092B' to "f", '\u092C' to "b", '\u092D' to "bh", '\u092E' to "m",
        '\u092F' to "y", '\u0930' to "r", '\u0932' to "l", '\u0935' to "v",
        '\u0936' to "sh", '\u0937' to "sh", '\u0938' to "s", '\u0939' to "h", '\u0933' to "l"
    )

    private val CONSONANTS_FORMAL: Map<Char, String> = HashMap(CONSONANTS_CASUAL).apply {
        put('\u092B', "ph")
    }

    private val MATRAS_CASUAL: Map<Char, String> = hashMapOf(
        '\u093E' to "a", '\u093F' to "i", '\u0940' to "i", '\u0941' to "u", '\u0942' to "u",
        '\u0943' to "ri", '\u0947' to "e", '\u0948' to "ai", '\u094B' to "o", '\u094C' to "au"
    )

    private val MATRAS_FORMAL: Map<Char, String> = hashMapOf(
        '\u093E' to "aa", '\u093F' to "i", '\u0940' to "ee", '\u0941' to "u", '\u0942' to "oo",
        '\u0943' to "ri", '\u0947' to "e", '\u0948' to "ai", '\u094B' to "o", '\u094C' to "au"
    )

    private val CASUAL_DICTIONARY: Map<String, String> = hashMapOf(
        "नमस्ते" to "namaste",
        "नमस्कार" to "namaskar",
        "प्रणाम" to "pranam",
        "कैसे" to "kaise",
        "कैसी" to "kaisi",
        "क्या" to "kya",
        "क्यों" to "kyun",
        "कहाँ" to "kahan",
        "कब" to "kab",
        "कौन" to "kaun",
        "मैं" to "main",
        "हम" to "hum",
        "तुम" to "tum",
        "आप" to "aap",
        "तू" to "tu",
        "मेरा" to "mera",
        "मेरी" to "meri",
        "तेरा" to "tera",
        "आपका" to "aapka",
        "हमारा" to "hamara",
        "अच्छा" to "achha",
        "अच्छी" to "achhi",
        "बहुत" to "bahut",
        "बढ़िया" to "badhiya",
        "धन्यवाद" to "dhanyavad",
        "शुक्रिया" to "shukriya",
        "माफ" to "maaf",
        "कृपया" to "kripya",
        "शुभ" to "shubh",
        "सुबह" to "subah",
        "रात" to "raat",
        "दिन" to "din",
        "आज" to "aaj",
        "कल" to "kal",
        "अभी" to "abhi",
        "फिर" to "phir",
        "साथ" to "saath",
        "दोस्त" to "dost",
        "भाई" to "bhai",
        "बहन" to "behen",
        "माँ" to "maa",
        "पापा" to "papa",
        "घर" to "ghar",
        "काम" to "kaam",
        "नाम" to "naam",
        "बात" to "baat",
        "समय" to "samay",
        "प्यार" to "pyaar",
        "दिल" to "dil",
        "खुश" to "khush",
        "खुशी" to "khushi",
        "ठीक" to "theek",
        "हाँ" to "haan",
        "नहीं" to "nahi",
        "जी" to "ji",
        "हो" to "ho",
        "हैं" to "hain",
        "है" to "hai",
        "हूँ" to "hoon",
        "था" to "tha",
        "थी" to "thi",
        "थे" to "the",
        "करना" to "karna",
        "करो" to "karo",
        "जाना" to "jana",
        "जाओ" to "jao",
        "आना" to "aana",
        "आओ" to "aao",
        "खाना" to "khana",
        "पीना" to "peena",
        "सोना" to "sona",
        "देखना" to "dekhna",
        "सुनना" to "sunna",
        "बोलना" to "bolna",
        "समझना" to "samajhna",
        "मिलना" to "milna",
        "रुकना" to "rukna",
        "चलना" to "chalna",
        "चलो" to "chalo",
        "चाय" to "chai",
        "पानी" to "paani",
        "बाजार" to "bazaar",
        "रास्ता" to "raasta",
        "पैसा" to "paisa",
        "शांति" to "shanti",
        "शुभकामना" to "shubhkamna",
        "जन्मदिन" to "janamdin",
        "बधाई" to "badhai",
        "स्वागत" to "swagat",
        "भारत" to "bharat",
        "हिंदी" to "hindi",
        "हिन्दी" to "hindi",
        "गुजराती" to "gujarati",
        "अंग्रेजी" to "angrezi",
        "सफलता" to "safalta",
        "परीक्षा" to "pariksha",
        "द्वारका" to "dwarka",
        "श्रृंगार" to "shringar",
        "कृष्ण" to "krishna",
        "ऋषि" to "rishi",
        "ऋतु" to "ritu",
        "क्षमा" to "kshama",
        "ज्ञान" to "gyan",
        "मित्र" to "mitra",
        "विश्वास" to "vishwas",
        "श्रद्धा" to "shraddha",
        "पृथ्वी" to "prithvi",
        "समुद्र" to "samudra",
        "चंद्र" to "chandra",
        "हृदय" to "hriday",
        "आशीर्वाद" to "ashirvad",
        "मोबाइल" to "mobile",
        "वीडियो" to "video",
        "फ्यूचर" to "future"
    )

    private val FORMAL_DICTIONARY: Map<String, String> = HashMap(CASUAL_DICTIONARY).apply {
        put("अच्छा", "achchha")
        put("नहीं", "naheen")
        put("शुभकामना", "shubhkaamnaa")
        put("धन्यवाद", "dhanyavaad")
        put("परीक्षा", "pareekshaa")
    }

    private val ORTHOGRAPHY_CORRECTIONS: Map<String, GujaratiRomanizer.OrthographyCorrection> = hashMapOf(
        "परिक्षा" to GujaratiRomanizer.OrthographyCorrection("परीक्षा", "pariksha", "दीर्घ ी"),
        "दवारका" to GujaratiRomanizer.OrthographyCorrection("द्वारका", "dwarka", "द्व संयुक्ताक्षर"),
        "श्रींगार" to GujaratiRomanizer.OrthographyCorrection("श्रृंगार", "shringar", "श्रृ मात्रा"),
        "रुषि" to GujaratiRomanizer.OrthographyCorrection("ऋषि", "rishi", "संस्कृत ऋ"),
        "हिंदि" to GujaratiRomanizer.OrthographyCorrection("हिंदी", "hindi", "दीर्घ ी"),
        "आशिर्वाद" to GujaratiRomanizer.OrthographyCorrection("आशीर्वाद", "ashirvad", "दीर्घ ी")
    )

    private val ORTHOGRAPHY_TRIGGERS: Map<String, List<String>> = hashMapOf(
        "द्व" to listOf("द्वारका"),
        "श्र" to listOf("श्रृंगार", "श्रद्धा"),
        "ऋ" to listOf("ऋषि", "ऋतु"),
        "क्ष" to listOf("क्षमा"),
        "ज्ञ" to listOf("ज्ञान"),
        "पर" to listOf("परीक्षा")
    )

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

    fun isHindiChar(c: Char): Boolean {
        return c in '\u0900'..'\u097F'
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
        keys.addAll(SmartAcronymEngine.HINDI_EXACT_ACRONYMS.keys)
        return keys.size
    }

    fun romanizeWord(
        word: String,
        mode: GujaratiRomanizer.Mode = GujaratiRomanizer.Mode.CASUAL,
        customOverrides: Map<String, String> = emptyMap()
    ): String {
        if (word.isEmpty()) return ""
        val cleaned = word.replace("\u200C", "").replace("\u200D", "")

        val customClean = customOverrides[cleaned]
        if (customClean != null) return customClean
        val customRaw = customOverrides[word]
        if (customRaw != null) return customRaw

        val activeDict = if (mode == GujaratiRomanizer.Mode.FORMAL) FORMAL_DICTIONARY else CASUAL_DICTIONARY
        val match = activeDict[cleaned]
        if (match != null) return match

        val exactAcronym = SmartAcronymEngine.getExactAcronym(cleaned, isHindi = true)
        if (exactAcronym != null) return exactAcronym

        val extMatch = externalDictionary[cleaned]
        if (extMatch != null) return extMatch

        return romanizeAlgorithmic(cleaned, mode)
    }

    fun romanizeText(
        input: String,
        mode: GujaratiRomanizer.Mode = GujaratiRomanizer.Mode.CASUAL,
        customOverrides: Map<String, String> = emptyMap()
    ): String {
        if (input.isEmpty()) return ""
        val sb = StringBuilder()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (isHindiChar(ch)) {
                val start = i
                while (i < input.length && isHindiChar(input[i])) {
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

    fun analyzeBuffer(
        hindiWord: String,
        mode: GujaratiRomanizer.Mode = GujaratiRomanizer.Mode.CASUAL,
        customOverrides: Map<String, String> = emptyMap()
    ): GujaratiRomanizer.BufferAnalysis {
        val cleaned = hindiWord.replace("\u200C", "").replace("\u200D", "").trim()
        if (cleaned.isEmpty()) {
            val idle = listOf(
                GujaratiRomanizer.SuggestionSlot("namaste", "नमस्ते", "namaste", false),
                GujaratiRomanizer.SuggestionSlot("kaise", "कैसे", "kaise", false),
                GujaratiRomanizer.SuggestionSlot("shukriya", "शुक्रिया", "shukriya", false)
            )
            return GujaratiRomanizer.BufferAnalysis("", GujaratiRomanizer.SpellStatus.VALID, null, idle)
        }

        val activeDict = if (mode == GujaratiRomanizer.Mode.FORMAL) FORMAL_DICTIONARY else CASUAL_DICTIONARY
        val roman = romanizeWord(cleaned, mode, customOverrides)
        val isCustom = customOverrides.containsKey(cleaned) || customOverrides.containsKey(hindiWord)
        val correction = if (isCustom) null else ORTHOGRAPHY_CORRECTIONS[cleaned]

        val exactAcronym = SmartAcronymEngine.getExactAcronym(cleaned, isHindi = true)
        val decodedAcronym = if (exactAcronym == null) SmartAcronymEngine.decodeAcronym(cleaned, isHindi = true) else null
        val inAnyDict = activeDict.containsKey(cleaned) || externalDictionary.containsKey(cleaned) || exactAcronym != null

        val status = when {
            isCustom -> GujaratiRomanizer.SpellStatus.CUSTOM
            correction != null -> GujaratiRomanizer.SpellStatus.CORRECTION_AVAILABLE
            inAnyDict -> GujaratiRomanizer.SpellStatus.VALID
            else -> GujaratiRomanizer.SpellStatus.UNKNOWN
        }

        val slots = ArrayList<GujaratiRomanizer.SuggestionSlot>(3)
        val seen = HashSet<String>()

        fun tryAdd(display: String, hint: String?, commitText: String, isCorrection: Boolean) {
            if (slots.size >= 3) return
            val key = commitText.lowercase()
            if (commitText.isEmpty() || seen.contains(key)) return
            seen.add(key)
            slots.add(GujaratiRomanizer.SuggestionSlot(display, hint, commitText, isCorrection))
        }

        if (correction != null) {
            tryAdd(correction.roman, correction.suggested, correction.roman, true)
        }
        tryAdd(roman, cleaned, roman, false)

        if (exactAcronym != null) {
            val phonetic = romanizeAlgorithmic(cleaned, mode)
            if (!phonetic.equals(exactAcronym, ignoreCase = true)) {
                tryAdd(phonetic, cleaned, phonetic, false)
            }
        }
        if (decodedAcronym != null && !activeDict.containsKey(cleaned) && !externalDictionary.containsKey(cleaned)) {
            tryAdd(decodedAcronym, cleaned, decodedAcronym, false)
        }

        val singleLetter = SmartAcronymEngine.getSingleLetter(cleaned, isHindi = true)
        if (singleLetter != null) {
            tryAdd(singleLetter, cleaned, singleLetter, false)
        }

        val triggers = ORTHOGRAPHY_TRIGGERS[cleaned]
        if (triggers != null) {
            for (t in triggers) {
                if (slots.size >= 3) break
                val tRoman = romanizeWord(t, mode, customOverrides)
                tryAdd(tRoman, t, tRoman, correction == null)
            }
        }

        if (slots.size < 3) {
            val matches = ArrayList<Pair<String, String>>()
            val seenHi = HashSet<String>()
            for ((k, v) in activeDict) {
                if (k != cleaned && k.startsWith(cleaned) && seenHi.add(k)) {
                    matches.add(k to v)
                }
            }
            for ((k, v) in externalDictionary) {
                if (k != cleaned && k.startsWith(cleaned) && seenHi.add(k)) {
                    matches.add(k to v)
                }
            }
            matches.sortBy { it.first.length }
            for ((k, v) in matches) {
                if (slots.size >= 3) break
                tryAdd(v, k, v, false)
            }
        }

        return GujaratiRomanizer.BufferAnalysis(
            roman = roman,
            status = status,
            correction = correction,
            suggestions = slots
        )
    }

    private fun romanizeAlgorithmic(word: String, mode: GujaratiRomanizer.Mode): String {
        val consMap = if (mode == GujaratiRomanizer.Mode.FORMAL) CONSONANTS_FORMAL else CONSONANTS_CASUAL
        val matraMap = if (mode == GujaratiRomanizer.Mode.FORMAL) MATRAS_FORMAL else MATRAS_CASUAL
        val vowelMap = if (mode == GujaratiRomanizer.Mode.FORMAL) INDEPENDENT_VOWELS_FORMAL else INDEPENDENT_VOWELS_CASUAL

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

            if (next == VIRAMA && (
                    (ch == '\u0915' && next2 == '\u0937') ||
                    (ch == '\u091C' && next2 == '\u091E') ||
                    (ch == '\u0924' && next2 == '\u0930') ||
                    (ch == '\u0936' && next2 == '\u0930') ||
                    (ch == '\u0926' && (next2 == '\u0930' || next2 == '\u0935'))
                )
            ) {
                val conjText = when {
                    ch == '\u0915' && next2 == '\u0937' -> "ksh"
                    ch == '\u091C' && next2 == '\u091E' -> if (mode == GujaratiRomanizer.Mode.FORMAL) "gn" else "gy"
                    ch == '\u0926' && next2 == '\u0930' -> "dr"
                    ch == '\u0926' && next2 == '\u0935' -> if (mode == GujaratiRomanizer.Mode.FORMAL) "dv" else "dw"
                    ch == '\u0936' && next2 == '\u0930' -> "shr"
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
                        '\u091C' -> "z"
                        '\u092B' -> "f"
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
                    if (mode == GujaratiRomanizer.Mode.FORMAL) {
                        sb.append('n')
                    }
                } else if (next.isConsonant && NASAL_CONSONANTS.contains(next.originalChar)) {
                    // avoid doubled nasal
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
