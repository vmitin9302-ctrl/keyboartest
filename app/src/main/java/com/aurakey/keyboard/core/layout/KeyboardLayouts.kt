package com.aurakey.keyboard.core.layout

import com.aurakey.keyboard.data.KeyboardLanguage

object KeyboardLayouts {

    private val numberRow = KeyboardRow(
        keys = (1..9).map { n ->
            KeySpec(
                id = "num_$n",
                label = n.toString(),
                alternates = when (n) {
                    1 -> listOf("¹", "½", "⅓", "¼")
                    2 -> listOf("²", "⅔")
                    3 -> listOf("³", "¾")
                    else -> emptyList()
                }
            )
        } + KeySpec(id = "num_0", label = "0", alternates = listOf("⁰", "°", "∅"))
    )

    private val enAlternates = mapOf(
        "q" to listOf("1", "œ"),
        "w" to listOf("2", "ŵ"),
        "e" to listOf("3", "é", "è", "ê", "ë", "€"),
        "r" to listOf("4", "®"),
        "t" to listOf("5", "™", "þ"),
        "y" to listOf("6", "ý", "ÿ"),
        "u" to listOf("7", "ú", "ù", "û", "ü"),
        "i" to listOf("8", "í", "ì", "î", "ï"),
        "o" to listOf("9", "ó", "ò", "ô", "ö", "ø", "œ"),
        "p" to listOf("0", "π"),
        "a" to listOf("@", "á", "à", "â", "ä", "æ", "å"),
        "s" to listOf("$", "ß", "ś", "š"),
        "d" to listOf("#", "ð"),
        "c" to listOf("ç", "ć", "č", "©"),
        "n" to listOf("ñ", "ń"),
        "." to listOf(",", "?", "!", ":", ";", ".com", ".org", ".net")
    )

    private val ruAlternates = mapOf(
        "е" to listOf("ё", "3"),
        "ь" to listOf("ъ"),
        "и" to listOf("й", "8"),
        "." to listOf(",", "?", "!", ":", ";", ".ru", ".com")
    )

    private val deAlternates = mapOf(
        "a" to listOf("ä", "á", "à", "@"),
        "o" to listOf("ö", "ó", "ò", "9"),
        "u" to listOf("ü", "ú", "ù", "7"),
        "s" to listOf("ß", "$"),
        "e" to listOf("€", "é", "è", "3"),
        "." to listOf(",", "?", "!", ":", ";", ".de", ".com")
    )

    fun getRows(
        language: KeyboardLanguage,
        page: KeyboardPage,
        showNumberRow: Boolean,
        shiftState: ShiftState,
        showLanguageKey: Boolean,
        enterLabel: String = "↵"
    ): List<KeyboardRow> {
        return when (page) {
            KeyboardPage.ALPHA -> buildAlphaRows(
                language = language,
                showNumberRow = showNumberRow,
                shiftState = shiftState,
                showLanguageKey = showLanguageKey,
                enterLabel = enterLabel
            )
            KeyboardPage.SYMBOLS_1 -> buildSymbolsPage1(enterLabel)
            KeyboardPage.SYMBOLS_2 -> buildSymbolsPage2(enterLabel)
            KeyboardPage.NUMPAD -> buildNumpad(enterLabel)
        }
    }

    private fun buildAlphaRows(
        language: KeyboardLanguage,
        showNumberRow: Boolean,
        shiftState: ShiftState,
        showLanguageKey: Boolean,
        enterLabel: String
    ): List<KeyboardRow> {
        val isUpper = shiftState != ShiftState.OFF
        val rows = mutableListOf<KeyboardRow>()
        if (showNumberRow) {
            rows += numberRow
        }

        val (row1Chars, row2Chars, row3Chars, alternatesMap) = when (language) {
            KeyboardLanguage.ENGLISH -> Quad(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf("z", "x", "c", "v", "b", "n", "m"),
                enAlternates
            )
            KeyboardLanguage.RUSSIAN -> Quad(
                listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х"),
                listOf("ф", "ы", "в", "а", "п", "р", "о", "л", "д", "ж", "э"),
                listOf("я", "ч", "с", "м", "и", "т", "ь", "б", "ю"),
                ruAlternates
            )
            KeyboardLanguage.GERMAN -> Quad(
                listOf("q", "w", "e", "r", "t", "z", "u", "i", "o", "p", "ü"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ö", "ä"),
                listOf("y", "x", "c", "v", "b", "n", "m"),
                deAlternates
            )
        }

        rows += KeyboardRow(
            keys = row1Chars.mapIndexed { idx, ch ->
                val label = if (isUpper) ch.uppercase() else ch
                val hint = if (!showNumberRow && idx < 10) ((idx + 1) % 10).toString() else alternatesMap[ch]?.firstOrNull()
                KeySpec(
                    id = "r1_$ch",
                    label = label,
                    output = label,
                    hint = hint,
                    alternates = alternatesMap[ch].orEmpty().map { if (isUpper && it.length == 1 && it[0].isLetter()) it.uppercase() else it }
                )
            }
        )

        rows += KeyboardRow(
            keys = row2Chars.map { ch ->
                val label = if (isUpper) ch.uppercase() else ch
                KeySpec(
                    id = "r2_$ch",
                    label = label,
                    output = label,
                    hint = alternatesMap[ch]?.firstOrNull(),
                    alternates = alternatesMap[ch].orEmpty()
                )
            },
            horizontalPaddingDp = if (language == KeyboardLanguage.ENGLISH) 14f else 0f
        )

        val row3Keys = mutableListOf<KeySpec>()
        val shiftWeight = if (language == KeyboardLanguage.RUSSIAN) 1.15f else 1.45f
        val backspaceWeight = if (language == KeyboardLanguage.RUSSIAN) 1.15f else 1.45f
        row3Keys += KeySpec(
            id = "shift",
            label = when (shiftState) {
                ShiftState.OFF -> "⇧"
                ShiftState.ONCE -> "⬆"
                ShiftState.CAPS_LOCK -> "⇪"
            },
            type = KeyType.SHIFT,
            weight = shiftWeight
        )
        row3Keys += row3Chars.map { ch ->
            val label = if (isUpper) ch.uppercase() else ch
            KeySpec(
                id = "r3_$ch",
                label = label,
                output = label,
                hint = alternatesMap[ch]?.firstOrNull(),
                alternates = alternatesMap[ch].orEmpty()
            )
        }
        row3Keys += KeySpec(
            id = "backspace",
            label = "⌫",
            type = KeyType.BACKSPACE,
            weight = backspaceWeight
        )
        rows += KeyboardRow(keys = row3Keys)

        rows += buildBottomRow(
            languageLabel = language.shortLabel,
            symbolsLabel = "?123",
            showLanguageKey = showLanguageKey,
            enterLabel = enterLabel,
            alternatesMap = alternatesMap
        )
        return rows
    }

    private fun buildSymbolsPage1(enterLabel: String): List<KeyboardRow> {
        val r1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        val r2 = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/")
        val r3 = listOf("*", "\"", "'", ":", ";", "!", "?")

        return listOf(
            KeyboardRow(r1.map { KeySpec("s1_$it", it) }),
            KeyboardRow(r2.map { KeySpec("s1_$it", it) }),
            KeyboardRow(
                listOf(KeySpec("sym_p2", "=\\<", type = KeyType.SYMBOLS_PAGE_2, weight = 1.45f)) +
                    r3.map { KeySpec("s1_$it", it) } +
                    listOf(KeySpec("backspace", "⌫", type = KeyType.BACKSPACE, weight = 1.45f))
            ),
            buildBottomRow(
                languageLabel = "ABC",
                symbolsLabel = "ABC",
                showLanguageKey = false,
                enterLabel = enterLabel,
                alternatesMap = emptyMap(),
                isSymbolsPage = true
            )
        )
    }

    private fun buildSymbolsPage2(enterLabel: String): List<KeyboardRow> {
        val r1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "Δ")
        val r2 = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\")
        val r3 = listOf("%", "©", "®", "™", "✓", "[", "]")

        return listOf(
            KeyboardRow(r1.map { KeySpec("s2_$it", it) }),
            KeyboardRow(r2.map { KeySpec("s2_$it", it) }),
            KeyboardRow(
                listOf(KeySpec("sym_p1", "123", type = KeyType.SYMBOLS_TOGGLE, weight = 1.45f)) +
                    r3.map { KeySpec("s2_$it", it) } +
                    listOf(KeySpec("backspace", "⌫", type = KeyType.BACKSPACE, weight = 1.45f))
            ),
            buildBottomRow(
                languageLabel = "ABC",
                symbolsLabel = "ABC",
                showLanguageKey = false,
                enterLabel = enterLabel,
                alternatesMap = emptyMap(),
                isSymbolsPage = true
            )
        )
    }

    private fun buildNumpad(enterLabel: String): List<KeyboardRow> {
        return listOf(
            KeyboardRow(
                listOf(
                    KeySpec("np_1", "1"),
                    KeySpec("np_2", "2"),
                    KeySpec("np_3", "3"),
                    KeySpec("np_minus", "-")
                )
            ),
            KeyboardRow(
                listOf(
                    KeySpec("np_4", "4"),
                    KeySpec("np_5", "5"),
                    KeySpec("np_6", "6"),
                    KeySpec("np_space", "␣", output = " ", type = KeyType.SPACE)
                )
            ),
            KeyboardRow(
                listOf(
                    KeySpec("np_7", "7"),
                    KeySpec("np_8", "8"),
                    KeySpec("np_9", "9"),
                    KeySpec("np_bs", "⌫", type = KeyType.BACKSPACE)
                )
            ),
            KeyboardRow(
                listOf(
                    KeySpec("np_abc", "ABC", type = KeyType.SYMBOLS_TOGGLE),
                    KeySpec("np_0", "0"),
                    KeySpec("np_dot", ".", type = KeyType.PERIOD),
                    KeySpec("np_enter", enterLabel, type = KeyType.ENTER)
                )
            )
        )
    }

    private fun buildBottomRow(
        languageLabel: String,
        symbolsLabel: String,
        showLanguageKey: Boolean,
        enterLabel: String,
        alternatesMap: Map<String, List<String>>,
        isSymbolsPage: Boolean = false
    ): KeyboardRow {
        val keys = mutableListOf<KeySpec>()
        keys += KeySpec(
            id = "sym_toggle",
            label = symbolsLabel,
            type = KeyType.SYMBOLS_TOGGLE,
            weight = 1.45f
        )
        if (!isSymbolsPage && showLanguageKey) {
            keys += KeySpec(
                id = "lang_switch",
                label = "🌐",
                hint = languageLabel,
                type = KeyType.LANGUAGE_SWITCH,
                weight = 1.0f
            )
        } else {
            keys += KeySpec(
                id = "emoji_key",
                label = "☺",
                type = KeyType.EMOJI_PANEL,
                weight = 1.0f
            )
        }
        keys += KeySpec(
            id = "comma",
            label = ",",
            output = ",",
            type = KeyType.COMMA,
            weight = 0.85f
        )
        keys += KeySpec(
            id = "space",
            label = if (isSymbolsPage) "Space" else "AuraKey · $languageLabel",
            output = " ",
            type = KeyType.SPACE,
            weight = if (showLanguageKey) 3.7f else 4.0f
        )
        keys += KeySpec(
            id = "period",
            label = ".",
            output = ".",
            type = KeyType.PERIOD,
            weight = 0.85f,
            alternates = alternatesMap["."] ?: listOf(",", "?", "!", ":", ";")
        )
        keys += KeySpec(
            id = "enter",
            label = enterLabel,
            type = KeyType.ENTER,
            weight = 1.55f
        )
        return KeyboardRow(keys)
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
