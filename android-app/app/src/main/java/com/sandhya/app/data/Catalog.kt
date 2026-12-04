package com.sandhya.app.data

/**
 * Placeholder devotional tracks for the alarm picker. No audio ships yet — licensed
 * recordings will replace these (see the React app's PHASE_1_STATUS "Waiting on content").
 */
data class Song(val id: String, val title: String, val subtitle: String, val minutes: String)

val SONGS = listOf(
    Song("gayatri", "Gayatri Mantra", "Morning raga · 108 chants", "11:20"),
    Song("bells", "Temple Bells at Dawn", "Ghanta & conch, ambient", "6:05"),
    Song("suprabhatam", "Venkatesa Suprabhatam", "Awakening hymn", "20:14"),
    Song("shiva_dhun", "Om Namah Shivaya", "Slow dhun with tanpura", "9:48"),
    Song("hanuman", "Hanuman Chalisa", "40 verses of courage", "8:31"),
    Song("mrityunjaya", "Mahamrityunjaya Mantra", "Healing chant", "12:00"),
    Song("flute", "Krishna's Flute — Prabhat", "Bansuri in Raag Bhairav", "7:42"),
    Song("vishnu", "Vishnu Sahasranama", "Thousand names", "24:10"),
)

/** Vedic weekday lords and their traditional colours, offerings and mantras. */
data class Graha(val name: String, val dev: String, val colors: List<Pair<String, Long>>, val seva: String, val mantra: String, val number: Int)

val DAY_LORD = mapOf(
    java.time.DayOfWeek.SUNDAY to Graha("Surya", "सूर्य", listOf("Saffron" to 0xFFE07B1F, "Ruby red" to 0xFFB3262E),
        "Offer water (arghya) to the rising sun from a copper vessel and greet your father or an elder.", "Om Suryaya Namah", 1),
    java.time.DayOfWeek.MONDAY to Graha("Chandra", "चन्द्र", listOf("White" to 0xFFF7F3EA, "Silver" to 0xFFB9BCC2),
        "Pour milk or water on a Shivling and give white rice or milk to someone in need.", "Om Somaya Namah", 2),
    java.time.DayOfWeek.TUESDAY to Graha("Mangala", "मंगल", listOf("Red" to 0xFFB8322A, "Coral" to 0xFFE2725B),
        "Recite the Hanuman Chalisa and donate red lentils (masoor dal).", "Om Angarakaya Namah", 9),
    java.time.DayOfWeek.WEDNESDAY to Graha("Budha", "बुध", listOf("Green" to 0xFF3F7A4A, "Emerald" to 0xFF2E8B57),
        "Feed fresh green grass to a cow and offer durva to Ganesha.", "Om Budhaya Namah", 5),
    java.time.DayOfWeek.THURSDAY to Graha("Guru", "गुरु", listOf("Yellow" to 0xFFE8B931, "Turmeric" to 0xFFD9A21B),
        "Offer chana dal and jaggery, water a banana plant, and thank a teacher.", "Om Brihaspataye Namah", 3),
    java.time.DayOfWeek.FRIDAY to Graha("Shukra", "शुक्र", listOf("Pastel pink" to 0xFFF2B8C6, "Ivory" to 0xFFF4EBD9),
        "Offer kheer or white sweets to young girls and feed a cow a roti.", "Om Shukraya Namah", 6),
    java.time.DayOfWeek.SATURDAY to Graha("Shani", "शनि", listOf("Navy blue" to 0xFF1F2E56, "Black" to 0xFF1B1B1B),
        "Feed a stray dog (a black one is traditional), light a mustard-oil lamp under a peepal tree, and help someone who labours.", "Om Shanaischaraya Namah", 8),
)

/** Ruling planet of each rashi (Mesha → Meena) with its colour. */
val RASHI_LORD = listOf(
    "Mangala" to ("Red" to 0xFFB8322A), "Shukra" to ("White" to 0xFFF4EBD9), "Budha" to ("Green" to 0xFF3F7A4A),
    "Chandra" to ("Silver" to 0xFFB9BCC2), "Surya" to ("Saffron" to 0xFFE07B1F), "Budha" to ("Green" to 0xFF3F7A4A),
    "Shukra" to ("Pink" to 0xFFF2B8C6), "Mangala" to ("Maroon" to 0xFF7A1E24), "Guru" to ("Yellow" to 0xFFE8B931),
    "Shani" to ("Blue" to 0xFF1F2E56), "Shani" to ("Blue" to 0xFF1F2E56), "Guru" to ("Yellow" to 0xFFE8B931),
)

/** Chandra bala — the transiting Moon counted from one's own rashi. Favourable: 1, 3, 6, 7, 10, 11. */
val CHANDRA_BALA = mapOf(
    1 to ("Favourable" to "The Moon is in your own sign — good for beginnings and devotion."),
    2 to ("Mixed" to "Guard speech and spending; a quiet day for family and accounts."),
    3 to ("Favourable" to "Courage and initiative are supported — a good day for effort and travel."),
    4 to ("Gentle caution" to "Mind may feel restless; keep to home, mother and simple routines."),
    5 to ("Mixed" to "Avoid hasty decisions; study, prayer and creative work go well."),
    6 to ("Favourable" to "Obstacles yield; good for health routines and clearing pending work."),
    7 to ("Favourable" to "Partnerships and meetings are supported."),
    8 to ("Caution" to "Chandrashtama — postpone new ventures, avoid arguments and rest well."),
    9 to ("Mixed" to "Seek blessings of elders; charity is especially meritorious."),
    10 to ("Favourable" to "Work and responsibilities flow; act with confidence."),
    11 to ("Favourable" to "Gains and good news; share sweets and gratitude."),
    12 to ("Gentle caution" to "Expenses and fatigue; meditate, sleep early and give in charity."),
)
