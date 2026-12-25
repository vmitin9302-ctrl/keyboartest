package com.aurakey.keyboard.data

import com.aurakey.keyboard.ui.theme.KeyboardThemeId

enum class KeyboardLanguage(
    val code: String,
    val displayName: String,
    val shortLabel: String
) {
    ENGLISH("en", "English (QWERTY)", "EN"),
    RUSSIAN("ru", "Русский (ЙЦУКЕН)", "RU"),
    GERMAN("de", "Deutsch (QWERTZ)", "DE")
}

enum class OneHandedMode(val label: String) {
    OFF("Full Width"),
    LEFT("Left Hand"),
    RIGHT("Right Hand")
}

data class KeyboardSettings(
    val themeId: KeyboardThemeId = KeyboardThemeId.OBSIDIAN_GLASS,
    val cornerRadiusDp: Float = 10f,
    val keyboardHeightScale: Float = 1.0f,
    val keyGapDp: Float = 4f,
    val showKeyBorders: Boolean = true,
    val keyOpacity: Float = 0.96f,
    val showPopupPreview: Boolean = true,

    val enabledLanguages: Set<KeyboardLanguage> = setOf(
        KeyboardLanguage.ENGLISH,
        KeyboardLanguage.RUSSIAN,
        KeyboardLanguage.GERMAN
    ),
    val activeLanguage: KeyboardLanguage = KeyboardLanguage.ENGLISH,
    val showNumberRow: Boolean = true,
    val oneHandedMode: OneHandedMode = OneHandedMode.OFF,
    val showToolbar: Boolean = true,

    val autoCapitalize: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val showSuggestions: Boolean = true,
    val autoCorrect: Boolean = false,
    val incognitoMode: Boolean = false,

    val hapticEnabled: Boolean = true,
    val hapticStrengthMs: Int = 18,
    val soundEnabled: Boolean = false,
    val soundVolume: Float = 0.5f,

    val clipboardEnabled: Boolean = true,
    val maxClipboardItems: Int = 25
)
