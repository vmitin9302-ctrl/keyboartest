package com.aurakey.keyboard.core.layout

import com.aurakey.keyboard.data.KeyboardLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardLayoutsTest {

    @Test
    fun englishLayoutWithNumberRowHasFiveRows() {
        val rows = KeyboardLayouts.getRows(
            language = KeyboardLanguage.ENGLISH,
            page = KeyboardPage.ALPHA,
            showNumberRow = true,
            shiftState = ShiftState.OFF,
            showLanguageKey = true
        )
        assertEquals(5, rows.size)
        assertEquals(10, rows[0].keys.size)
        assertEquals("1", rows[0].keys[0].label)
    }

    @Test
    fun russianLayoutUppercasesLettersWhenShiftOn() {
        val rows = KeyboardLayouts.getRows(
            language = KeyboardLanguage.RUSSIAN,
            page = KeyboardPage.ALPHA,
            showNumberRow = false,
            shiftState = ShiftState.ONCE,
            showLanguageKey = true
        )
        assertEquals(4, rows.size)
        assertEquals("Й", rows[0].keys[0].label)
    }

    @Test
    fun germanLayoutUsesQwertz() {
        val rows = KeyboardLayouts.getRows(
            language = KeyboardLanguage.GERMAN,
            page = KeyboardPage.ALPHA,
            showNumberRow = false,
            shiftState = ShiftState.OFF,
            showLanguageKey = true
        )
        val topLabels = rows[0].keys.map { it.label }
        assertTrue(topLabels.contains("ü"))
        assertEquals("z", topLabels[5])
    }

    @Test
    fun numpadLayoutHasFourRows() {
        val rows = KeyboardLayouts.getRows(
            language = KeyboardLanguage.ENGLISH,
            page = KeyboardPage.NUMPAD,
            showNumberRow = true,
            shiftState = ShiftState.OFF,
            showLanguageKey = false
        )
        assertEquals(4, rows.size)
        assertEquals("1", rows[0].keys[0].label)
    }
}
