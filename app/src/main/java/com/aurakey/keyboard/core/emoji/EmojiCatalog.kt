package com.aurakey.keyboard.core.emoji

enum class EmojiCategory(val title: String, val icon: String) {
    RECENT("Recent", "🕒"),
    SMILEYS("Smileys", "😀"),
    GESTURES("Gestures", "👋"),
    HEARTS("Hearts", "❤️"),
    OBJECTS("Tech", "🚀"),
    KAOMOJI("Kaomoji", "(ツ)")
}

object EmojiCatalog {

    val smileys = listOf(
        "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣",
        "😊", "😇", "🙂", "😉", "😍", "🥰", "😘", "😋",
        "😎", "🤩", "🥳", "😏", "🤔", "🤨", "😐", "😴",
        "🤯", "😱", "😭", "😤", "😡", "🥺", "🤗", "🤫"
    )

    val gestures = listOf(
        "👋", "👍", "👎", "👏", "🙌", "🤝", "🙏", "✌️",
        "🤞", "🤟", "🤘", "👌", "🤌", "💪", "🫶", "🫡",
        "👀", "🔥", "✨", "⚡", "💯", "🎉", "🏆", "🚀"
    )

    val hearts = listOf(
        "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
        "💖", "💗", "💓", "💞", "💕", "💘", "💝", "❤️‍🔥"
    )

    val objects = listOf(
        "💻", "📱", "⌨️", "🖥️", "🎧", "🎮", "📷", "🎬",
        "☕", "🍕", "🍔", "🌍", "✈️", "🚗", "🏠", "💡",
        "🔒", "🔑", "📌", "📎", "📝", "✅", "❌", "⭐"
    )

    val kaomoji = listOf(
        "¯\\_(ツ)_/¯",
        "(╯°□°)╯︵ ┻━┻",
        "┬─┬ ノ( ゜-゜ノ)",
        "(づ｡◕‿‿◕｡)づ",
        "(•_•) ( •_•)>⌐■-■ (⌐■_■)",
        "ʕ•ᴥ•ʔ",
        "(ง •̀_•́)ง",
        "(╥﹏╥)",
        "(✿◠‿◠)",
        "(*^▽^*)",
        "(¬_¬)",
        "UwU"
    )

    fun itemsFor(category: EmojiCategory, recent: List<String>): List<String> {
        return when (category) {
            EmojiCategory.RECENT -> recent.ifEmpty { smileys.take(12) }
            EmojiCategory.SMILEYS -> smileys
            EmojiCategory.GESTURES -> gestures
            EmojiCategory.HEARTS -> hearts
            EmojiCategory.OBJECTS -> objects
            EmojiCategory.KAOMOJI -> kaomoji
        }
    }
}
