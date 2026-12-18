package com.sandhya.app.astro

import com.sandhya.app.R
import com.sandhya.app.l10n.Loc
import com.sandhya.app.l10n.Term
import com.sandhya.app.l10n.Txt
import java.time.DayOfWeek

/**
 * Sanskrit names used across the Panchang. The Latin lists are the canonical (English UI) forms and are what the
 * tests check; the *Loc helpers return the same term from res/values-xx arrays, written in each language's script.
 */
object Names {
    fun tithiLoc(t: Int): Loc = Term(R.array.tithi, if (t == 30) 15 else (t - 1) % 15)
    fun pakshaLoc(t: Int): Loc = Term(R.array.paksha, if (t <= 15) 0 else 1)
    /** "Shukla Dashami"; Purnima and Amavasya stand alone. */
    fun headlineLoc(t: Int): Loc = if (t == 15 || t == 30) tithiLoc(t) else Txt(R.string.paksha_tithi, pakshaLoc(t), tithiLoc(t))
    fun nakshatraLoc(i: Int): Loc = Term(R.array.nakshatra, i)
    /** The year's name in the sixty-year cycle as the Shalivahana Shaka almanacs give it (Shaka 1947 = Vishvavasu). */
    fun samvatsaraLoc(shakaYear: Int): Loc = Term(R.array.samvatsara, (shakaYear + 11) % 60)
    fun yogaLoc(i: Int): Loc = Term(R.array.yoga, i)
    fun karanaLoc(i: Int): Loc = Term(R.array.karana, i)
    fun rashiLoc(i: Int): Loc = Term(R.array.rashi, i)
    fun monthLoc(i: Int, adhika: Boolean = false): Loc =
        if (adhika) Txt(R.string.adhika_month, Term(R.array.lunar_month, i)) else Term(R.array.lunar_month, i)
    fun varaLoc(d: DayOfWeek): Loc = Term(R.array.vara, d.value % 7)

    val TITHI = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami", "Shashthi", "Saptami", "Ashtami",
        "Navami", "Dashami", "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima",
    )
    val TITHI_DEV = listOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी", "षष्ठी", "सप्तमी", "अष्टमी",
        "नवमी", "दशमी", "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी", "पूर्णिमा",
    )

    /** tithi 1..30 → display name (30 = Amavasya). */
    fun tithiName(t: Int) = if (t == 30) "Amavasya" else TITHI[(t - 1) % 15]
    fun tithiDev(t: Int) = if (t == 30) "अमावस्या" else TITHI_DEV[(t - 1) % 15]
    fun paksha(t: Int) = if (t <= 15) "Shukla" else "Krishna"
    fun pakshaDev(t: Int) = if (t <= 15) "शुक्ल" else "कृष्ण"

    val MONTHS = listOf(
        "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada",
        "Ashwin", "Kartika", "Margashirsha", "Pausha", "Magha", "Phalguna",
    )
    val MONTHS_DEV = listOf(
        "चैत्र", "वैशाख", "ज्येष्ठ", "आषाढ़", "श्रावण", "भाद्रपद", "आश्विन", "कार्तिक", "मार्गशीर्ष", "पौष", "माघ", "फाल्गुन",
    )

    val NAKSHATRA = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra", "Punarvasu", "Pushya", "Ashlesha",
        "Magha", "Purva Phalguni", "Uttara Phalguni", "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishtha", "Shatabhisha", "Purva Bhadrapada",
        "Uttara Bhadrapada", "Revati",
    )
    val NAKSHATRA_DEV = listOf(
        "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा", "पुनर्वसु", "पुष्य", "आश्लेषा", "मघा",
        "पूर्वाफाल्गुनी", "उत्तराफाल्गुनी", "हस्त", "चित्रा", "स्वाती", "विशाखा", "अनुराधा", "ज्येष्ठा", "मूल",
        "पूर्वाषाढ़ा", "उत्तराषाढ़ा", "श्रवण", "धनिष्ठा", "शतभिषा", "पूर्वाभाद्रपद", "उत्तराभाद्रपद", "रेवती",
    )

    val YOGA = listOf(
        "Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda", "Sukarma", "Dhriti", "Shula",
        "Ganda", "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra", "Siddhi", "Vyatipata", "Variyana",
        "Parigha", "Shiva", "Siddha", "Sadhya", "Shubha", "Shukla", "Brahma", "Indra", "Vaidhriti",
    )

    private val MOVABLE_KARANA = listOf("Bava", "Balava", "Kaulava", "Taitila", "Garaja", "Vanija", "Vishti (Bhadra)")

    /** Index into R.array.karana: 0–6 the movable karanas, 7 Kimstughna, 8 Shakuni, 9 Chatushpada, 10 Naga. */
    fun karanaIndex(k: Int): Int = when (k) { 0 -> 7; 57 -> 8; 58 -> 9; 59 -> 10; else -> (k - 1) % 7 }

    /** Karana from the 60 half-tithis of a lunar month (k = floor(elongation / 6)). */
    fun karana(k: Int): String = when (k) {
        0 -> "Kimstughna"
        57 -> "Shakuni"
        58 -> "Chatushpada"
        59 -> "Naga"
        else -> MOVABLE_KARANA[(k - 1) % 7]
    }

    val RASHI = listOf(
        "Mesha", "Vrishabha", "Mithuna", "Karka", "Simha", "Kanya",
        "Tula", "Vrishchika", "Dhanu", "Makara", "Kumbha", "Meena",
    )
    val RASHI_DEV = listOf("मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या", "तुला", "वृश्चिक", "धनु", "मकर", "कुम्भ", "मीन")
    val RASHI_EN = listOf(
        "Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo", "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces",
    )
    /** Zodiac signs with U+FE0E so they render as engraved text, not colour emoji. */
    val RASHI_GLYPH = listOf("♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏", "♐", "♑", "♒", "♓").map { it + "\uFE0E" }

    fun vara(d: DayOfWeek) = when (d) {
        DayOfWeek.SUNDAY -> "Ravivara"; DayOfWeek.MONDAY -> "Somavara"; DayOfWeek.TUESDAY -> "Mangalavara"
        DayOfWeek.WEDNESDAY -> "Budhavara"; DayOfWeek.THURSDAY -> "Guruvara"; DayOfWeek.FRIDAY -> "Shukravara"
        DayOfWeek.SATURDAY -> "Shanivara"
    }
    fun varaDev(d: DayOfWeek) = when (d) {
        DayOfWeek.SUNDAY -> "रविवार"; DayOfWeek.MONDAY -> "सोमवार"; DayOfWeek.TUESDAY -> "मंगलवार"
        DayOfWeek.WEDNESDAY -> "बुधवार"; DayOfWeek.THURSDAY -> "गुरुवार"; DayOfWeek.FRIDAY -> "शुक्रवार"
        DayOfWeek.SATURDAY -> "शनिवार"
    }
}
