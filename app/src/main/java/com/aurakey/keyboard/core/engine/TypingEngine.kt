package com.aurakey.keyboard.core.engine

import com.aurakey.keyboard.data.KeyboardLanguage
import kotlin.math.min

class TypingEngine {

    private val userDictionary = linkedSetOf<String>()

    private val englishWords = listOf(
        "the", "and", "that", "have", "for", "not", "with", "you", "this", "but",
        "his", "from", "they", "say", "her", "she", "will", "one", "all", "would",
        "there", "their", "what", "about", "which", "when", "make", "can", "like", "time",
        "just", "know", "take", "people", "into", "year", "your", "good", "some", "could",
        "them", "see", "other", "than", "then", "now", "look", "only", "come", "its",
        "over", "think", "also", "back", "after", "use", "two", "how", "our", "work",
        "first", "well", "way", "even", "new", "want", "because", "any", "these", "give",
        "day", "most", "hello", "thanks", "thank", "please", "sorry", "great", "awesome",
        "keyboard", "aurakey", "android", "design", "modern", "theme", "settings", "message",
        "today", "tomorrow", "meeting", "project", "perfect", "awesome", "beautiful"
    )

    private val russianWords = listOf(
        "привет", "как", "дела", "хорошо", "спасибо", "пожалуйста", "давай", "будет",
        "можно", "нужно", "очень", "просто", "сейчас", "сегодня", "завтра", "вчера",
        "работа", "проект", "клавиатура", "настройки", "дизайн", "красивый", "отлично",
        "сообщение", "время", "человек", "жизнь", "день", "город", "новый", "старый",
        "большой", "маленький", "если", "чтобы", "потому", "когда", "где", "почему",
        "конечно", "возможно", "наверное", "быстро", "удобно", "супер", "класс"
    )

    private val germanWords = listOf(
        "hallo", "danke", "bitte", "guten", "morgen", "abend", "nacht", "heute", "morgen",
        "immer", "wieder", "nicht", "haben", "sein", "werden", "kann", "muss", "auch",
        "sehr", "gut", "schön", "super", "projekt", "arbeit", "zeit", "mensch", "leben",
        "tastatur", "design", "modern", "einstellungen", "nachricht", "warum", "wann"
    )

    fun learnWord(word: String, incognito: Boolean) {
        if (incognito) return
        val cleaned = word.trim()
        if (cleaned.length >= 2 && cleaned.all { it.isLetter() }) {
            userDictionary.add(cleaned.lowercase())
        }
    }

    fun getSuggestions(
        currentWord: String,
        language: KeyboardLanguage,
        maxResults: Int = 3
    ): List<String> {
        val query = currentWord.trim()
        val corpus = when (language) {
            KeyboardLanguage.ENGLISH -> userDictionary + englishWords
            KeyboardLanguage.RUSSIAN -> userDictionary + russianWords
            KeyboardLanguage.GERMAN -> userDictionary + germanWords
        }.distinct()

        if (query.isEmpty()) {
            return when (language) {
                KeyboardLanguage.ENGLISH -> listOf("Hello", "Thanks", "Okay")
                KeyboardLanguage.RUSSIAN -> listOf("Привет", "Спасибо", "Хорошо")
                KeyboardLanguage.GERMAN -> listOf("Hallo", "Danke", "Super")
            }.take(maxResults)
        }

        val lower = query.lowercase()
        val preserveTitleCase = query.firstOrNull()?.isUpperCase() == true

        val prefixMatches = corpus
            .filter { it.startsWith(lower) && it != lower }
            .take(maxResults)

        val results = if (prefixMatches.size >= maxResults) {
            prefixMatches
        } else {
            val fuzzy = corpus
                .filter { it !in prefixMatches && it != lower && kotlin.math.abs(it.length - lower.length) <= 2 }
                .map { it to levenshtein(lower, it) }
                .filter { (_, dist) -> dist in 1..2 }
                .sortedBy { it.second }
                .map { it.first }
            (prefixMatches + fuzzy).distinct().take(maxResults)
        }

        return results.map { word ->
            if (preserveTitleCase) word.replaceFirstChar { it.uppercase() } else word
        }
    }

    fun shouldAutoCapitalize(textBeforeCursor: CharSequence?): Boolean {
        if (textBeforeCursor.isNullOrEmpty()) return true
        val trimmed = textBeforeCursor.toString().trimEnd()
        if (trimmed.isEmpty()) return true
        val lastChar = trimmed.last()
        return lastChar == '.' || lastChar == '!' || lastChar == '?' || textBeforeCursor.endsWith('\n')
    }

    fun canApplyDoubleSpacePeriod(textBeforeCursor: CharSequence?): Boolean {
        if (textBeforeCursor.isNullOrEmpty()) return false
        if (textBeforeCursor.length < 2) return false
        val last = textBeforeCursor[textBeforeCursor.length - 1]
        val prev = textBeforeCursor[textBeforeCursor.length - 2]
        return last == ' ' && prev.isLetterOrDigit()
    }

    fun extractCurrentWord(textBeforeCursor: CharSequence?): String {
        if (textBeforeCursor.isNullOrEmpty()) return ""
        val sb = StringBuilder()
        for (i in textBeforeCursor.length - 1 downTo 0) {
            val ch = textBeforeCursor[i]
            if (ch.isLetter() || ch == '\'') {
                sb.append(ch)
            } else {
                break
            }
        }
        return sb.reverse().toString()
    }

    internal fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)

        for (i in a.indices) {
            curr[0] = i + 1
            for (j in b.indices) {
                val cost = if (a[i] == b[j]) 0 else 1
                curr[j + 1] = min(
                    min(curr[j] + 1, prev[j + 1] + 1),
                    prev[j] + cost
                )
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }
}
