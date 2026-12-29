package com.kemcho.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GujaratiRomanizerTest {

    @Test
    fun casualGreeting_matchesNaturalWhatsAppGujlish() {
        assertEquals(
            "kem cho?",
            GujaratiRomanizer.romanizeText("કેમ છો?", GujaratiRomanizer.Mode.CASUAL)
        )
    }

    @Test
    fun formalGreeting_usesCloserPhoneticSpelling() {
        assertEquals(
            "kem chho?",
            GujaratiRomanizer.romanizeText("કેમ છો?", GujaratiRomanizer.Mode.FORMAL)
        )
    }

    @Test
    fun casualVsFormalCorePronounsAndWords() {
        assertEquals("chu", GujaratiRomanizer.romanizeWord("છું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("chhu", GujaratiRomanizer.romanizeWord("છું", GujaratiRomanizer.Mode.FORMAL))
        assertEquals("che", GujaratiRomanizer.romanizeWord("છે", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("chhe", GujaratiRomanizer.romanizeWord("છે", GujaratiRomanizer.Mode.FORMAL))
        assertEquals("hu", GujaratiRomanizer.romanizeWord("હું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("hun", GujaratiRomanizer.romanizeWord("હું", GujaratiRomanizer.Mode.FORMAL))
        assertEquals("su", GujaratiRomanizer.romanizeWord("શું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("shun", GujaratiRomanizer.romanizeWord("શું", GujaratiRomanizer.Mode.FORMAL))
        assertEquals("majama", GujaratiRomanizer.romanizeWord("મજામાં", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("majaamaa", GujaratiRomanizer.romanizeWord("મજામાં", GujaratiRomanizer.Mode.FORMAL))
    }

    @Test
    fun realWorldChatSentence_zeroAwkwardSchwas() {
        assertEquals(
            "aama ketli badhi vaato che",
            GujaratiRomanizer.romanizeText("આમાં કેટલી બધી વાતો છે", GujaratiRomanizer.Mode.CASUAL)
        )
        assertEquals(
            "aane sarkhu karo",
            GujaratiRomanizer.romanizeText("આને સરખું કરો", GujaratiRomanizer.Mode.CASUAL)
        )
        assertEquals(
            "taklif na lo, hamesha khush raho",
            GujaratiRomanizer.romanizeText("તકલીફ ના લો, હંમેશા ખુશ રહો", GujaratiRomanizer.Mode.CASUAL)
        )
    }

    @Test
    fun medialAndFinalSchwaDeletion_dictionaryAndAlgorithmic() {
        assertEquals("karvu", GujaratiRomanizer.romanizeWord("કરવું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("karva", GujaratiRomanizer.romanizeWord("કરવા", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("samajvu", GujaratiRomanizer.romanizeWord("સમજવું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("bolvu", GujaratiRomanizer.romanizeWord("બોલવું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("hamna", GujaratiRomanizer.romanizeWord("હમણાં", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("tame", GujaratiRomanizer.romanizeWord("તમે", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("sarkhu", GujaratiRomanizer.romanizeWord("સરખું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("gamtu", GujaratiRomanizer.romanizeWord("ગમતું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("padshe", GujaratiRomanizer.romanizeWord("પડશે", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("athvadiyu", GujaratiRomanizer.romanizeWord("અઠવાડિયું", GujaratiRomanizer.Mode.CASUAL))
        // Pure algorithmic words not in dictionary
        assertEquals("chamakti", GujaratiRomanizer.romanizeWord("ચમકતી", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("dhamki", GujaratiRomanizer.romanizeWord("ધમકી", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("atakvu", GujaratiRomanizer.romanizeWord("અટકવું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("namrata", GujaratiRomanizer.romanizeWord("નમ્રતા", GujaratiRomanizer.Mode.CASUAL))
    }

    @Test
    fun clusterEndingsAndConjuncts() {
        assertEquals("lagna", GujaratiRomanizer.romanizeWord("લગ્ન", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("mitra", GujaratiRomanizer.romanizeWord("મિત્ર", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("shubhechha", GujaratiRomanizer.romanizeWord("શુભેચ્છા", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("dukh", GujaratiRomanizer.romanizeWord("દુઃખ", GujaratiRomanizer.Mode.CASUAL))
    }

    @Test
    fun contextAwareAnusvara() {
        assertEquals("sambandh", GujaratiRomanizer.romanizeWord("સંબંધ", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("chinta", GujaratiRomanizer.romanizeWord("ચિંતા", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("hamesha", GujaratiRomanizer.romanizeWord("હંમેશા", GujaratiRomanizer.Mode.CASUAL))
    }

    @Test
    fun customDictionaryOverridesBuiltIn() {
        val overrides = mapOf("છો" to "chhho")
        assertEquals(
            "chhho",
            GujaratiRomanizer.romanizeWord("છો", GujaratiRomanizer.Mode.CASUAL, overrides)
        )
    }

    @Test
    fun alternatesProvideOppositeStyleAndChatVariants() {
        val alts = GujaratiRomanizer.getAlternates("છો", "cho", GujaratiRomanizer.Mode.CASUAL)
        assertTrue(alts.contains("chho"))
        val bahuAlts = GujaratiRomanizer.getAlternates("બહુ", "bahu", GujaratiRomanizer.Mode.CASUAL)
        assertTrue(bahuAlts.contains("bau"))
        val futureAlts = GujaratiRomanizer.getAlternates("ફ્યુચર", "future", GujaratiRomanizer.Mode.CASUAL)
        assertTrue(futureAlts.contains("fyuchar"))
    }

    @Test
    fun englishLoanwordsMapToStandardEnglishSpellings() {
        assertEquals("future", GujaratiRomanizer.romanizeWord("ફ્યુચર", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("future", GujaratiRomanizer.romanizeWord("ફયુચર", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("future", GujaratiRomanizer.romanizeWord("ફિયુચર", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("future", GujaratiRomanizer.romanizeWord("ફીયુચર", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("future", GujaratiRomanizer.romanizeWord("ફ્યૂચર", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("mobile", GujaratiRomanizer.romanizeWord("મોબાઈલ", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("video", GujaratiRomanizer.romanizeWord("વિડિયો", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("option", GujaratiRomanizer.romanizeWord("ઓપ્શન", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("tension", GujaratiRomanizer.romanizeWord("ટેન્શન", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("english", GujaratiRomanizer.romanizeWord("ઇંગ્લિશ", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("spelling", GujaratiRomanizer.romanizeWord("સ્પેલિંગ", GujaratiRomanizer.Mode.CASUAL))
        // Custom override takes highest priority even over built-in loanwords
        val custom = mapOf("ફ્યુચર" to "fyuchr")
        assertEquals("fyuchr", GujaratiRomanizer.romanizeWord("ફ્યુચર", GujaratiRomanizer.Mode.CASUAL, custom))
    }

    @Test
    fun advancedOrthographyAndComplexConjuncts() {
        assertEquals("dwarka", GujaratiRomanizer.romanizeWord("દ્વારકા", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("shringar", GujaratiRomanizer.romanizeWord("શૃંગાર", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("pariksha", GujaratiRomanizer.romanizeWord("પરીક્ષા", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("draksh", GujaratiRomanizer.romanizeWord("દ્રાક્ષ", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("rushi", GujaratiRomanizer.romanizeWord("ઋષિ", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("rutu", GujaratiRomanizer.romanizeWord("ઋતુ", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("krishna", GujaratiRomanizer.romanizeWord("કૃષ્ણ", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("bas", GujaratiRomanizer.romanizeWord("બસ", GujaratiRomanizer.Mode.CASUAL))

        assertEquals("પરીક્ષા", GujaratiRomanizer.getOrthographyCorrection("પરિક્ષા")?.suggested)
        assertEquals("શૃંગાર", GujaratiRomanizer.getOrthographyCorrection("શ્રીંગાર")?.suggested)
        assertEquals("દ્વારકા", GujaratiRomanizer.getOrthographyCorrection("દવારકા")?.suggested)
        assertEquals("ઋષિ", GujaratiRomanizer.getOrthographyCorrection("રુષિ")?.suggested)
        assertTrue(GujaratiRomanizer.getOrthographySuggestions("શૃ").contains("શૃંગાર"))
        assertTrue(GujaratiRomanizer.getOrthographySuggestions("દ્વા").contains("દ્વારકા"))
    }

    @Test
    fun analyzeBuffer_returnsSpellCheckStatusAndThreeSlotSuggestions() {
        val idle = GujaratiRomanizer.analyzeBuffer("", GujaratiRomanizer.Mode.CASUAL)
        assertEquals(GujaratiRomanizer.SpellStatus.VALID, idle.status)
        assertEquals(3, idle.suggestions.size)
        assertEquals("kem", idle.suggestions[0].commitText)

        val validWord = GujaratiRomanizer.analyzeBuffer("પરીક્ષા", GujaratiRomanizer.Mode.CASUAL)
        assertEquals(GujaratiRomanizer.SpellStatus.VALID, validWord.status)
        assertEquals("pariksha", validWord.roman)
        assertTrue(validWord.suggestions.isNotEmpty() && validWord.suggestions.size <= 3)

        val typoPariksha = GujaratiRomanizer.analyzeBuffer("પરિક્ષા", GujaratiRomanizer.Mode.CASUAL)
        assertEquals(GujaratiRomanizer.SpellStatus.CORRECTION_AVAILABLE, typoPariksha.status)
        assertEquals("pariksha", typoPariksha.suggestions[0].commitText)
        assertTrue(typoPariksha.suggestions[0].isCorrection)

        val typoFuture = GujaratiRomanizer.analyzeBuffer("ફિયુચર", GujaratiRomanizer.Mode.CASUAL)
        assertEquals(GujaratiRomanizer.SpellStatus.CORRECTION_AVAILABLE, typoFuture.status)
        assertEquals("future", typoFuture.suggestions[0].commitText)
        assertEquals("ફ્યુચર", typoFuture.correction?.suggested)

        val custom = GujaratiRomanizer.analyzeBuffer(
            "ફિયુચર",
            GujaratiRomanizer.Mode.CASUAL,
            mapOf("ફિયુચર" to "future2")
        )
        assertEquals(GujaratiRomanizer.SpellStatus.CUSTOM, custom.status)
        assertEquals("future2", custom.roman)
        assertEquals("future2", custom.suggestions[0].commitText)

        val dwarkaPrefix = GujaratiRomanizer.analyzeBuffer("દ્વા", GujaratiRomanizer.Mode.CASUAL)
        assertTrue(dwarkaPrefix.suggestions.any { it.commitText == "dwarka" })

        val shruPrefix = GujaratiRomanizer.analyzeBuffer("શૃ", GujaratiRomanizer.Mode.CASUAL)
        assertTrue(shruPrefix.suggestions.any { it.commitText == "shringar" })

        val rushiPrefix = GujaratiRomanizer.analyzeBuffer("ઋ", GujaratiRomanizer.Mode.CASUAL)
        assertTrue(rushiPrefix.suggestions.any { it.commitText == "rushi" })
        assertTrue(rushiPrefix.suggestions.size <= 3)

        assertTrue(KeyboardMediaCatalog.emojis.isNotEmpty())
        assertTrue(KeyboardMediaCatalog.stickers.isNotEmpty())
    }

    @Test
    fun hindiRomanizer_handlesSchwaDeletionConjunctsAndSuggestions() {
        assertEquals("namaste", HindiRomanizer.romanizeWord("नमस्ते", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("kaise", HindiRomanizer.romanizeWord("कैसे", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("dwarka", HindiRomanizer.romanizeWord("द्वारका", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("shringar", HindiRomanizer.romanizeWord("श्रृंगार", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("pariksha", HindiRomanizer.romanizeWord("परीक्षा", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("namaste dost", HindiRomanizer.romanizeText("नमस्ते दोस्त", GujaratiRomanizer.Mode.CASUAL))

        val hiTypo = HindiRomanizer.analyzeBuffer("परिक्षा", GujaratiRomanizer.Mode.CASUAL)
        assertEquals(GujaratiRomanizer.SpellStatus.CORRECTION_AVAILABLE, hiTypo.status)
        assertEquals("pariksha", hiTypo.suggestions[0].commitText)

        val hiCustom = HindiRomanizer.analyzeBuffer(
            "नमस्ते",
            GujaratiRomanizer.Mode.CASUAL,
            mapOf("नमस्ते" to "namastey")
        )
        assertEquals(GujaratiRomanizer.SpellStatus.CUSTOM, hiCustom.status)
        assertEquals("namastey", hiCustom.roman)
    }
}
