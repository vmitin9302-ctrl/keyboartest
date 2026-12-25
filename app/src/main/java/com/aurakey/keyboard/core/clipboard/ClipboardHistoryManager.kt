package com.aurakey.keyboard.core.clipboard

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class ClipboardItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)

class ClipboardHistoryManager(
    initialMaxItems: Int = 25
) {
    private var maxItems: Int = initialMaxItems.coerceIn(1, 100)
    private val _items = MutableStateFlow<List<ClipboardItem>>(emptyList())
    val items: StateFlow<List<ClipboardItem>> = _items.asStateFlow()

    fun setMaxItems(limit: Int) {
        maxItems = limit.coerceIn(1, 100)
        trimToLimit()
    }

    fun addClip(rawText: String?, enabled: Boolean = true, incognito: Boolean = false) {
        if (!enabled || incognito) return
        val text = rawText?.trim()?.takeIf { it.isNotEmpty() } ?: return

        val current = _items.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.text == text }
        val wasPinned = if (existingIndex >= 0) current[existingIndex].isPinned else false
        if (existingIndex >= 0) {
            current.removeAt(existingIndex)
        }
        current.add(
            0,
            ClipboardItem(
                text = text,
                timestampMs = System.currentTimeMillis(),
                isPinned = wasPinned
            )
        )
        _items.value = sortAndTrim(current)
    }

    fun togglePin(id: String) {
        _items.value = sortAndTrim(
            _items.value.map { item ->
                if (item.id == id) item.copy(isPinned = !item.isPinned) else item
            }
        )
    }

    fun deleteItem(id: String) {
        _items.value = _items.value.filterNot { it.id == id }
    }

    fun clearUnpinned() {
        _items.value = _items.value.filter { it.isPinned }
    }

    private fun trimToLimit() {
        _items.value = sortAndTrim(_items.value)
    }

    private fun sortAndTrim(list: List<ClipboardItem>): List<ClipboardItem> {
        val pinned = list.filter { it.isPinned }
        val unpinned = list.filterNot { it.isPinned }
        val remainingSlots = (maxItems - pinned.size).coerceAtLeast(0)
        return pinned + unpinned.take(remainingSlots)
    }
}
