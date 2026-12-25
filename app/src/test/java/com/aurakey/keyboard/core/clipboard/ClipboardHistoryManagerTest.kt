package com.aurakey.keyboard.core.clipboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardHistoryManagerTest {

    @Test
    fun addsDeduplicatesAndRespectsPins() {
        val manager = ClipboardHistoryManager(initialMaxItems = 3)
        manager.addClip("first")
        manager.addClip("second")
        manager.addClip("first")

        val items = manager.items.value
        assertEquals(2, items.size)
        assertEquals("first", items[0].text)

        manager.togglePin(items[1].id)
        manager.addClip("third")
        manager.addClip("fourth")

        val after = manager.items.value
        assertEquals(3, after.size)
        assertTrue(after.any { it.text == "second" && it.isPinned })

        manager.clearUnpinned()
        assertEquals(1, manager.items.value.size)
        assertEquals("second", manager.items.value[0].text)
    }

    @Test
    fun incognitoModeDoesNotRecordClips() {
        val manager = ClipboardHistoryManager()
        manager.addClip("secret", enabled = true, incognito = true)
        assertTrue(manager.items.value.isEmpty())
    }
}
