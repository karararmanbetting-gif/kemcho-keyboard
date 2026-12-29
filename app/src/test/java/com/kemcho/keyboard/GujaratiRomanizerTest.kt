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
    fun medialAndFinalSchwaDeletion() {
        assertEquals("karvu", GujaratiRomanizer.romanizeWord("કરવું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("samajvu", GujaratiRomanizer.romanizeWord("સમજવું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("bolvu", GujaratiRomanizer.romanizeWord("બોલવું", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("hamna", GujaratiRomanizer.romanizeWord("હમણાં", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("tame", GujaratiRomanizer.romanizeWord("તમે", GujaratiRomanizer.Mode.CASUAL))
    }

    @Test
    fun contextAwareAnusvara() {
        assertEquals("sambandh", GujaratiRomanizer.romanizeWord("સંબંધ", GujaratiRomanizer.Mode.CASUAL))
        assertEquals("chinta", GujaratiRomanizer.romanizeWord("ચિંતા", GujaratiRomanizer.Mode.CASUAL))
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
    fun alternatesProvideOppositeStyleChip() {
        val alts = GujaratiRomanizer.getAlternates("છો", "cho", GujaratiRomanizer.Mode.CASUAL)
        assertTrue(alts.contains("chho"))
    }
}
