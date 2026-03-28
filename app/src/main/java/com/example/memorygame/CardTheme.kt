package com.example.memorygame

enum class CardTheme(
    val displayName: String,
    val icon: String,
    val emojis: List<String>
) {
    ANIMALS(
        displayName = "Animals",
        icon = "🦊",
        emojis = listOf("🦊", "🐼", "🦁", "🐸", "🦋", "🐬", "🦄", "🐙", "🦅", "🐳", "🦎", "🐺")
    ),
    FOOD(
        displayName = "Food",
        icon = "🍕",
        emojis = listOf("🍕", "🍣", "🍜", "🍩", "🥑", "🍓", "🌮", "🧁", "🍔", "🍦", "🥐", "🍇")
    ),
    FLAGS(
        displayName = "Flags",
        icon = "🌍",
        emojis = listOf("🇯🇵", "🇧🇷", "🇫🇷", "🇮🇳", "🇩🇪", "🇲🇽", "🇰🇷", "🇮🇹", "🇦🇺", "🇨🇦", "🇪🇸", "🇬🇧")
    ),
    SPACE(
        displayName = "Space",
        icon = "🚀",
        emojis = listOf("🚀", "🌙", "⭐", "🪐", "☄️", "🌌", "🛸", "🔭", "🌠", "💫", "🌞", "👽")
    ),
    SPORTS(
        displayName = "Sports",
        icon = "⚽",
        emojis = listOf("⚽", "🏀", "🎾", "🏈", "⚾", "🏐", "🏓", "🥊", "🎯", "🏊", "🚴", "🏋️")
    ),
    WEATHER(
        displayName = "Weather",
        icon = "⛅",
        emojis = listOf("☀️", "🌧️", "⛄", "🌈", "⚡", "🌊", "🔥", "🌪️", "❄️", "🌫️", "🌤️", "🌙")
    )
}
