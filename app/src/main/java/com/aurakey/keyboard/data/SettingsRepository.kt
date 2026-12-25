package com.aurakey.keyboard.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aurakey.keyboard.ui.theme.KeyboardThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.auraKeyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aurakey_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
        val HEIGHT_SCALE = floatPreferencesKey("height_scale")
        val KEY_GAP = floatPreferencesKey("key_gap")
        val SHOW_BORDERS = booleanPreferencesKey("show_borders")
        val KEY_OPACITY = floatPreferencesKey("key_opacity")
        val SHOW_POPUP = booleanPreferencesKey("show_popup")

        val ENABLED_LANGUAGES = stringSetPreferencesKey("enabled_languages")
        val ACTIVE_LANGUAGE = stringPreferencesKey("active_language")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val ONE_HANDED_MODE = stringPreferencesKey("one_handed_mode")
        val SHOW_TOOLBAR = booleanPreferencesKey("show_toolbar")

        val AUTO_CAPITALIZE = booleanPreferencesKey("auto_capitalize")
        val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period")
        val SHOW_SUGGESTIONS = booleanPreferencesKey("show_suggestions")
        val AUTO_CORRECT = booleanPreferencesKey("auto_correct")
        val INCOGNITO_MODE = booleanPreferencesKey("incognito_mode")

        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val HAPTIC_STRENGTH = intPreferencesKey("haptic_strength")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")

        val CLIPBOARD_ENABLED = booleanPreferencesKey("clipboard_enabled")
        val MAX_CLIPBOARD_ITEMS = intPreferencesKey("max_clipboard_items")
    }

    val settingsFlow: Flow<KeyboardSettings> = context.auraKeyDataStore.data.map { prefs ->
        val themeId = prefs[Keys.THEME_ID]?.let { name ->
            KeyboardThemeId.entries.firstOrNull { it.name == name }
        } ?: KeyboardThemeId.OBSIDIAN_GLASS

        val enabledLangs = prefs[Keys.ENABLED_LANGUAGES]?.mapNotNull { code ->
            KeyboardLanguage.entries.firstOrNull { it.code == code }
        }?.toSet()?.ifEmpty { setOf(KeyboardLanguage.ENGLISH) }
            ?: setOf(KeyboardLanguage.ENGLISH, KeyboardLanguage.RUSSIAN, KeyboardLanguage.GERMAN)

        val activeLang = prefs[Keys.ACTIVE_LANGUAGE]?.let { code ->
            KeyboardLanguage.entries.firstOrNull { it.code == code }
        }?.takeIf { it in enabledLangs } ?: enabledLangs.first()

        val oneHanded = prefs[Keys.ONE_HANDED_MODE]?.let { name ->
            OneHandedMode.entries.firstOrNull { it.name == name }
        } ?: OneHandedMode.OFF

        KeyboardSettings(
            themeId = themeId,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS] ?: 10f,
            keyboardHeightScale = prefs[Keys.HEIGHT_SCALE] ?: 1.0f,
            keyGapDp = prefs[Keys.KEY_GAP] ?: 4f,
            showKeyBorders = prefs[Keys.SHOW_BORDERS] ?: true,
            keyOpacity = prefs[Keys.KEY_OPACITY] ?: 0.96f,
            showPopupPreview = prefs[Keys.SHOW_POPUP] ?: true,
            enabledLanguages = enabledLangs,
            activeLanguage = activeLang,
            showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: true,
            oneHandedMode = oneHanded,
            showToolbar = prefs[Keys.SHOW_TOOLBAR] ?: true,
            autoCapitalize = prefs[Keys.AUTO_CAPITALIZE] ?: true,
            doubleSpacePeriod = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: true,
            showSuggestions = prefs[Keys.SHOW_SUGGESTIONS] ?: true,
            autoCorrect = prefs[Keys.AUTO_CORRECT] ?: false,
            incognitoMode = prefs[Keys.INCOGNITO_MODE] ?: false,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            hapticStrengthMs = prefs[Keys.HAPTIC_STRENGTH] ?: 18,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
            soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.5f,
            clipboardEnabled = prefs[Keys.CLIPBOARD_ENABLED] ?: true,
            maxClipboardItems = prefs[Keys.MAX_CLIPBOARD_ITEMS] ?: 25
        )
    }

    suspend fun update(transform: (KeyboardSettings) -> KeyboardSettings) {
        context.auraKeyDataStore.edit { prefs ->
            val current = KeyboardSettings(
                themeId = prefs[Keys.THEME_ID]?.let { n -> KeyboardThemeId.entries.firstOrNull { it.name == n } }
                    ?: KeyboardThemeId.OBSIDIAN_GLASS,
                cornerRadiusDp = prefs[Keys.CORNER_RADIUS] ?: 10f,
                keyboardHeightScale = prefs[Keys.HEIGHT_SCALE] ?: 1.0f,
                keyGapDp = prefs[Keys.KEY_GAP] ?: 4f,
                showKeyBorders = prefs[Keys.SHOW_BORDERS] ?: true,
                keyOpacity = prefs[Keys.KEY_OPACITY] ?: 0.96f,
                showPopupPreview = prefs[Keys.SHOW_POPUP] ?: true,
                enabledLanguages = prefs[Keys.ENABLED_LANGUAGES]?.mapNotNull { c ->
                    KeyboardLanguage.entries.firstOrNull { it.code == c }
                }?.toSet()?.ifEmpty { setOf(KeyboardLanguage.ENGLISH) }
                    ?: setOf(KeyboardLanguage.ENGLISH, KeyboardLanguage.RUSSIAN, KeyboardLanguage.GERMAN),
                activeLanguage = prefs[Keys.ACTIVE_LANGUAGE]?.let { c ->
                    KeyboardLanguage.entries.firstOrNull { it.code == c }
                } ?: KeyboardLanguage.ENGLISH,
                showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: true,
                oneHandedMode = prefs[Keys.ONE_HANDED_MODE]?.let { n ->
                    OneHandedMode.entries.firstOrNull { it.name == n }
                } ?: OneHandedMode.OFF,
                showToolbar = prefs[Keys.SHOW_TOOLBAR] ?: true,
                autoCapitalize = prefs[Keys.AUTO_CAPITALIZE] ?: true,
                doubleSpacePeriod = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: true,
                showSuggestions = prefs[Keys.SHOW_SUGGESTIONS] ?: true,
                autoCorrect = prefs[Keys.AUTO_CORRECT] ?: false,
                incognitoMode = prefs[Keys.INCOGNITO_MODE] ?: false,
                hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
                hapticStrengthMs = prefs[Keys.HAPTIC_STRENGTH] ?: 18,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
                soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.5f,
                clipboardEnabled = prefs[Keys.CLIPBOARD_ENABLED] ?: true,
                maxClipboardItems = prefs[Keys.MAX_CLIPBOARD_ITEMS] ?: 25
            )
            val updated = transform(current)
            prefs[Keys.THEME_ID] = updated.themeId.name
            prefs[Keys.CORNER_RADIUS] = updated.cornerRadiusDp
            prefs[Keys.HEIGHT_SCALE] = updated.keyboardHeightScale
            prefs[Keys.KEY_GAP] = updated.keyGapDp
            prefs[Keys.SHOW_BORDERS] = updated.showKeyBorders
            prefs[Keys.KEY_OPACITY] = updated.keyOpacity
            prefs[Keys.SHOW_POPUP] = updated.showPopupPreview
            prefs[Keys.ENABLED_LANGUAGES] = updated.enabledLanguages.map { it.code }.toSet()
            prefs[Keys.ACTIVE_LANGUAGE] = updated.activeLanguage.code
            prefs[Keys.SHOW_NUMBER_ROW] = updated.showNumberRow
            prefs[Keys.ONE_HANDED_MODE] = updated.oneHandedMode.name
            prefs[Keys.SHOW_TOOLBAR] = updated.showToolbar
            prefs[Keys.AUTO_CAPITALIZE] = updated.autoCapitalize
            prefs[Keys.DOUBLE_SPACE_PERIOD] = updated.doubleSpacePeriod
            prefs[Keys.SHOW_SUGGESTIONS] = updated.showSuggestions
            prefs[Keys.AUTO_CORRECT] = updated.autoCorrect
            prefs[Keys.INCOGNITO_MODE] = updated.incognitoMode
            prefs[Keys.HAPTIC_ENABLED] = updated.hapticEnabled
            prefs[Keys.HAPTIC_STRENGTH] = updated.hapticStrengthMs
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.SOUND_VOLUME] = updated.soundVolume
            prefs[Keys.CLIPBOARD_ENABLED] = updated.clipboardEnabled
            prefs[Keys.MAX_CLIPBOARD_ITEMS] = updated.maxClipboardItems
        }
    }
}
