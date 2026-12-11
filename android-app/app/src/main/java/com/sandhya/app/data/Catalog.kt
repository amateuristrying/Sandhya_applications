package com.sandhya.app.data

import androidx.annotation.StringRes
import com.sandhya.app.R

/**
 * Placeholder devotional tracks for the alarm picker. No audio ships yet — licensed
 * recordings will replace these (see the React app's PHASE_1_STATUS "Waiting on content").
 */
data class Song(val id: String, @StringRes val title: Int, @StringRes val subtitle: Int, val minutes: String)

val SONGS = listOf(
    Song("gayatri", R.string.song_gayatri, R.string.song_gayatri_sub, "11:20"),
    Song("bells", R.string.song_bells, R.string.song_bells_sub, "6:05"),
    Song("suprabhatam", R.string.song_suprabhatam, R.string.song_suprabhatam_sub, "20:14"),
    Song("shiva_dhun", R.string.song_shiva_dhun, R.string.song_shiva_dhun_sub, "9:48"),
    Song("hanuman", R.string.song_hanuman, R.string.song_hanuman_sub, "8:31"),
    Song("mrityunjaya", R.string.song_mrityunjaya, R.string.song_mrityunjaya_sub, "12:00"),
    Song("flute", R.string.song_flute, R.string.song_flute_sub, "7:42"),
    Song("vishnu", R.string.song_vishnu, R.string.song_vishnu_sub, "24:10"),
)

/**
 * Vedic weekday lords and their traditional colours, offerings and mantras. [graha] indexes R.array.graha and
 * R.array.graha_mantra (0 Surya … 6 Shani); [dev] is the Devanagari name shown beside it in the English UI.
 */
data class Graha(val graha: Int, val dev: String, val colors: List<Pair<Int, Long>>, @StringRes val seva: Int, val number: Int)

val DAY_LORD = mapOf(
    java.time.DayOfWeek.SUNDAY to Graha(0, "सूर्य", listOf(R.string.colour_saffron to 0xFFE07B1F, R.string.colour_ruby_red to 0xFFB3262E), R.string.seva_sun, 1),
    java.time.DayOfWeek.MONDAY to Graha(1, "चन्द्र", listOf(R.string.colour_white to 0xFFF7F3EA, R.string.colour_silver to 0xFFB9BCC2), R.string.seva_mon, 2),
    java.time.DayOfWeek.TUESDAY to Graha(2, "मंगल", listOf(R.string.colour_red to 0xFFB8322A, R.string.colour_coral to 0xFFE2725B), R.string.seva_tue, 9),
    java.time.DayOfWeek.WEDNESDAY to Graha(3, "बुध", listOf(R.string.colour_green to 0xFF3F7A4A, R.string.colour_emerald to 0xFF2E8B57), R.string.seva_wed, 5),
    java.time.DayOfWeek.THURSDAY to Graha(4, "गुरु", listOf(R.string.colour_yellow to 0xFFE8B931, R.string.colour_turmeric to 0xFFD9A21B), R.string.seva_thu, 3),
    java.time.DayOfWeek.FRIDAY to Graha(5, "शुक्र", listOf(R.string.colour_pastel_pink to 0xFFF2B8C6, R.string.colour_ivory to 0xFFF4EBD9), R.string.seva_fri, 6),
    java.time.DayOfWeek.SATURDAY to Graha(6, "शनि", listOf(R.string.colour_navy_blue to 0xFF1F2E56, R.string.colour_black to 0xFF1B1B1B), R.string.seva_sat, 8),
)

/** Ruling planet of each rashi (Mesha → Meena), as an R.array.graha index, with its colour. */
val RASHI_LORD = listOf(
    2 to (R.string.colour_red to 0xFFB8322A), 5 to (R.string.colour_white to 0xFFF4EBD9), 3 to (R.string.colour_green to 0xFF3F7A4A),
    1 to (R.string.colour_silver to 0xFFB9BCC2), 0 to (R.string.colour_saffron to 0xFFE07B1F), 3 to (R.string.colour_green to 0xFF3F7A4A),
    5 to (R.string.colour_pink to 0xFFF2B8C6), 2 to (R.string.colour_maroon to 0xFF7A1E24), 4 to (R.string.colour_yellow to 0xFFE8B931),
    6 to (R.string.colour_blue to 0xFF1F2E56), 6 to (R.string.colour_blue to 0xFF1F2E56), 4 to (R.string.colour_yellow to 0xFFE8B931),
)

enum class Verdict(@StringRes val label: Int) {
    FAVOURABLE(R.string.verdict_favourable), MIXED(R.string.verdict_mixed),
    GENTLE_CAUTION(R.string.verdict_gentle_caution), CAUTION(R.string.verdict_caution)
}

/** Chandra bala — the transiting Moon counted from one's own rashi. Favourable: 1, 3, 6, 7, 10, 11. */
val CHANDRA_BALA = mapOf(
    1 to (Verdict.FAVOURABLE to R.string.cb_1),
    2 to (Verdict.MIXED to R.string.cb_2),
    3 to (Verdict.FAVOURABLE to R.string.cb_3),
    4 to (Verdict.GENTLE_CAUTION to R.string.cb_4),
    5 to (Verdict.MIXED to R.string.cb_5),
    6 to (Verdict.FAVOURABLE to R.string.cb_6),
    7 to (Verdict.FAVOURABLE to R.string.cb_7),
    8 to (Verdict.CAUTION to R.string.cb_8),
    9 to (Verdict.MIXED to R.string.cb_9),
    10 to (Verdict.FAVOURABLE to R.string.cb_10),
    11 to (Verdict.FAVOURABLE to R.string.cb_11),
    12 to (Verdict.GENTLE_CAUTION to R.string.cb_12),
)
