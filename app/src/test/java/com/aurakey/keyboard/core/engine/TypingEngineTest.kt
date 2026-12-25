package com.aurakey.keyboard.core.engine

import com.aurakey.keyboard.data.KeyboardLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TypingEngineTest {

    private val engine = TypingEngine()

    @Test
    fun prefixSuggestionsMatchEnglishWords() {
        val suggestions = engine.getSuggestions("keyb", KeyboardLanguage.ENGLISH)
        assertTrue(suggestions.contains("keyboard"))
    }

    @Test
    fun titleCaseIsPreservedInSuggestions() {
        val suggestions = engine.getSuggestions("Keyb", KeyboardLanguage.ENGLISH)
        assertTrue(suggestions.contains("Keyboard"))
    }

    @Test
    fun incognitoPreventsLearningNewWords() {
        engine.learnWord("superunique", incognito = true)
        val suggestions = engine.getSuggestions("superuni", KeyboardLanguage.ENGLISH)
        assertFalse(suggestions.contains("superunique"))

        engine.learnWord("superunique", incognito = false)
        val after = engine.getSuggestions("superuni", KeyboardLanguage.ENGLISH)
        assertTrue(after.contains("superunique"))
    }

    @Test
    fun autoCapitalizeAndDoubleSpacePeriodWorkAsExpected() {
        assertTrue(engine.shouldAutoCapitalize(""))
        assertTrue(engine.shouldAutoCapitalize("Hello. "))
        assertFalse(engine.shouldAutoCapitalize("Hello "))

        assertTrue(engine.canApplyDoubleSpacePeriod("Hello "))
        assertFalse(engine.canApplyDoubleSpacePeriod("Hello"))
        assertEquals("world", engine.extractCurrentWord("hello world"))
    }
}
