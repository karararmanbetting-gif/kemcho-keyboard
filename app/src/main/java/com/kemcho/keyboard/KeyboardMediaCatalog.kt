package com.kemcho.keyboard

/**
 * Immutable offline catalog of everyday Unicode emojis and one-tap
 * Gujarati/Gujlish text phrase stickers for universal Android app insertion.
 */
object KeyboardMediaCatalog {

    data class StickerItem(
        val label: String,
        val commitText: String
    )

    val emojis: List<String> = listOf(
        // Smileys & Expressions
        "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣",
        "😊", "😇", "🙂", "😉", "😍", "🥰", "😘", "😋",
        "😎", "🤩", "🥳", "😏", "🤔", "🤗", "🤭", "🤫",
        "😌", "😴", "🥲", "😢", "😭", "😤", "😡", "🤯",
        "😱", "😳", "🥺", "😬", "🙏", "🤝", "👏", "🙌",
        // Gestures & Hearts
        "👍", "👎", "👌", "✌️", "🤞", "🤟", "👋", "💪",
        "🫶", "❤️", "🧡", "💛", "💚", "💙", "💜", "🤍",
        "💔", "❤️‍🔥", "💕", "💖", "💯", "🔥", "✨", "⭐",
        // Celebrations, Food & Daily Life
        "🎉", "🎊", "🎂", "🎁", "🎈", "💐", "🌹", "☀️",
        "🌙", "🌈", "☔", "☕", "🍵", "🍕", "🍔", "🍟",
        "🍿", "🍫", "🍦", "🍰", "🏠", "📱", "💼", "🚗",
        "✈️", "🎵", "📸", "⏰", "✅", "❌", "⚡", "🧿"
    )

    val stickers: List<StickerItem> = listOf(
        StickerItem("Kem cho bhai! 😄", "Kem cho bhai! 😄"),
        StickerItem("Majama chu 💯", "Majama chu 💯"),
        StickerItem("Bahu mast! 🔥", "Bahu mast! 🔥"),
        StickerItem("Aabhar 🙏", "Aabhar 🙏"),
        StickerItem("Shubh savar ☀️", "Shubh savar ☀️"),
        StickerItem("Shubh ratri 🌙", "Shubh ratri 🌙"),
        StickerItem("Jai Shri Krishna 🙏", "Jai Shri Krishna 🙏"),
        StickerItem("Jai Jinendra 🙏", "Jai Jinendra 🙏"),
        StickerItem("Chalo chai piye ☕", "Chalo chai piye ☕"),
        StickerItem("Saru, pachi maliye 👋", "Saru, pachi maliye 👋"),
        StickerItem("Tension na lo! 👍", "Tension na lo! 👍"),
        StickerItem("Ekdam jordar! ✨", "Ekdam jordar! ✨"),
        StickerItem("Happy Birthday! 🎉", "Happy Birthday! 🎉"),
        StickerItem("Abhinandan! 🎊", "Abhinandan! 🎊"),
        StickerItem("Best of luck! 💪", "Best of luck! 💪"),
        StickerItem("Jami lidhu? 🍽️", "Jami lidhu? 🍽️"),
        StickerItem("Ghar pohnchi gayo 🏠", "Ghar pohnchi gayo 🏠"),
        StickerItem("Thodi vaar ma call karu 📱", "Thodi vaar ma call karu 📱"),
        StickerItem("Koi vaandho nahi 😊", "Koi vaandho nahi 😊"),
        StickerItem("Bahu yaad aave che ❤️", "Bahu yaad aave che ❤️"),
        StickerItem("Sachi vaat che 👌", "Sachi vaat che 👌"),
        StickerItem("Fari thi kaho ne? 🤔", "Fari thi kaho ne? 🤔"),
        StickerItem("Aavo, swagat che! 💐", "Aavo, swagat che! 💐"),
        StickerItem("Hamesha khush raho 😇", "Hamesha khush raho 😇"),
        StickerItem("Namaste dost! 🙏", "Namaste dost! 🙏"),
        StickerItem("Kaise ho bhai? 😄", "Kaise ho bhai? 😄"),
        StickerItem("Bahut badhiya! 🔥", "Bahut badhiya! 🔥"),
        StickerItem("Shukriya dost! ❤️", "Shukriya dost! ❤️")
    )
}
