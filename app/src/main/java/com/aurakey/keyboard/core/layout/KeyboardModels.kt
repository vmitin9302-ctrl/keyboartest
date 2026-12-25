package com.aurakey.keyboard.core.layout

enum class KeyType {
    CHARACTER,
    SHIFT,
    BACKSPACE,
    ENTER,
    SPACE,
    SYMBOLS_TOGGLE,
    LANGUAGE_SWITCH,
    EMOJI_PANEL,
    COMMA,
    PERIOD,
    SYMBOLS_PAGE_2
}

enum class KeyboardPage {
    ALPHA,
    SYMBOLS_1,
    SYMBOLS_2,
    NUMPAD
}

enum class ShiftState {
    OFF,
    ONCE,
    CAPS_LOCK
}

data class KeySpec(
    val id: String,
    val label: String,
    val output: String = label,
    val type: KeyType = KeyType.CHARACTER,
    val weight: Float = 1f,
    val hint: String? = null,
    val alternates: List<String> = emptyList()
)

data class KeyboardRow(
    val keys: List<KeySpec>,
    val horizontalPaddingDp: Float = 0f
)
