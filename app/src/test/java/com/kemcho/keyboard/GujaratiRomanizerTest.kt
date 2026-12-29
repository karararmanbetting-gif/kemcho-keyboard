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
    }
}
