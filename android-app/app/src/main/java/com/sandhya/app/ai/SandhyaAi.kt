package com.sandhya.app.ai

import android.content.res.Resources
import androidx.annotation.StringRes
import com.sandhya.app.R
import com.sandhya.app.astro.Names
import com.sandhya.app.astro.PanchangEngine
import com.sandhya.app.l10n.Fmt
import java.time.LocalDate
import java.util.Locale

/**
 * Sandhya AI. Today it answers from a curated on-device library; [AiProvider] is the seam for a
 * hosted model later. Every reply — local or remote — passes through [Guardrails] first.
 */
interface AiProvider {
    suspend fun reply(history: List<Pair<Boolean, String>>, message: String): String
}

object Guardrails {
    /** System prompt to send with any future hosted model. */
    const val SYSTEM_PROMPT = """You are Sandhya, a gentle guide to Hindu practice: puja vidhi, mantras and their meaning,
festivals, vrats and the Panchang. Be respectful of every sampradaya and regional custom, say when practices
differ, and suggest consulting the family purohit for sankalpa-specific rituals. Do not give medical, legal or
financial advice, predictions of death or illness, or fear-based astrology. Never disparage any faith or caste.
If someone is in distress, respond with care and share professional help resources. Reply in the user's language."""

    // Keywords in English and in each supported language, so a message in any of them reaches the right reply.
    private val crisis = listOf("suicide", "kill myself", "end my life", "self harm", "self-harm", "want to die", "hurt myself",
        "आत्महत्या", "खुदकुशी", "मरना चाहत", "जीना नहीं चाहत", "मरायचं आहे", "जीव द्यायचा", "આપઘાત", "આત્મહત્યા",
        "আত্মহত্যা", "মরে যেতে চাই", "தற்கொலை", "சாக வேண்டும்", "ఆత్మహత్య", "చనిపోవాలని", "ಆತ್ಮಹತ್ಯೆ", "ಸಾಯಬೇಕು")
    private val offTopic = listOf("stock", "crypto", "bitcoin", "lottery", "betting", "invest", "loan", "lawsuit", "court case",
        "prescription", "dosage", "medicine for", "cure for", "diagnose", "election", "vote for", "hack", "porn",
        "शेयर", "लॉटरी", "सट्टा", "कर्ज", "दवा", "चुनाव")
    private val hateful = listOf("inferior caste", "lower caste people", "hate muslims", "hate christians", "untouchable", "अछूत")

    /** The safe reply (a string resource) if the message must not reach the answering engine, else null. */
    @StringRes
    fun screen(message: String): Int? {
        val m = message.lowercase()
        if (crisis.any { it in m }) return R.string.ai_crisis
        if (hateful.any { it in m }) return R.string.ai_hateful
        if (offTopic.any { it in m }) return R.string.ai_off_topic
        return null
    }
}

/**
 * Curated on-device guide. Fixed replies (greeting, guardrails, helplines, today's Panchang, festival dates) come from
 * [res] in the app language. The curated puja and mantra library below is English only for now and is labelled so.
 * [en] gives English festival names, so "When is Diwali?" works whatever language the app is in.
 */
class LocalSandhya(private val engine: PanchangEngine, private val res: Resources, private val en: Resources) : AiProvider {

    private val locale: Locale = res.configuration.locales[0]
    private val englishUi = locale.language == "en"

    private val greetings = listOf("namaste", "hello", "hi ", "hari om", "jai shri", "pranam",
        "नमस्ते", "नमस्कार", "प्रणाम", "राम राम", "हरि ॐ", "हरि ओम", "જય શ્રી", "નમસ્તે", "নমস্কার", "வணக்கம்", "నమస్కారం", "ನಮಸ್ಕಾರ")
    private val todayWords = listOf("today", "tithi", "panchang", "nakshatra", "aaj",
        "आज", "तिथि", "तिथी", "पंचांग", "नक्षत्र", "આજ", "તિથિ", "পঞ্জিকা", "আজ", "তিথি", "இன்று", "திதி", "பஞ்சாங்கம்",
        "ఈరోజు", "ఈ రోజు", "తిథి", "పంచాంగం", "ಇಂದು", "ತಿಥಿ", "ಪಂಚಾಂಗ")
    private val whenWords = listOf("when", "date", "kab", "which day", "next",
        "कब", "केव्हा", "कधी", "तारीख", "ક્યારે", "কবে", "எப்போது", "ఎప్పుడు", "ಯಾವಾಗ")

    override suspend fun reply(history: List<Pair<Boolean, String>>, message: String): String {
        Guardrails.screen(message)?.let { return res.getString(it) }
        val m = message.lowercase(locale)
        return when {
            m.isBlank() -> res.getString(R.string.ai_blank)
            greetings.any { m.startsWith(it.trim()) || m == it.trim() } -> res.getString(R.string.ai_hello)
            todayWords.any { it in m } -> today()
            festivalQuery(m) != null -> festivalQuery(m)!!
            KB.entries.firstOrNull { (keys, _) -> keys.any { it in m } } != null -> curated(KB.entries.first { (keys, _) -> keys.any { it in m } }.value)
            else -> res.getString(R.string.ai_fallback)
        }
    }

    private fun curated(text: String) = if (englishUi) text else res.getString(R.string.ai_english_only) + "\n\n" + text

    private fun today(): String {
        val d = engine.day(LocalDate.now())
        val obs = d.observances.joinToString { it.name.resolve(res) }
        fun t(z: java.time.temporal.TemporalAccessor) = Fmt.time(z, locale)
        return buildString {
            val date = Fmt.date(d.date, "EEEEdMMMMy", locale)
            // English adds the Sanskrit vara; in other languages the weekday in the date already is the vara.
            append((if (englishUi) res.getString(R.string.ai_today_date, date, Names.varaLoc(d.date.dayOfWeek).resolve(res)) else "**$date**") + "\n\n")
            append(res.getString(R.string.ai_today_tithi, d.headlineLoc.resolve(res), t(d.tithiEnds)) + "\n")
            append(res.getString(R.string.ai_today_nakshatra, Names.nakshatraLoc(d.nakshatra).resolve(res), t(d.nakshatraEnds)) + "\n")
            append(res.getString(R.string.ai_today_yoga, Names.yogaLoc(d.yoga).resolve(res), Names.karanaLoc(d.karanaIndex).resolve(res)) + "\n")
            append(res.getString(R.string.ai_today_month, d.purnimantaMonthLoc.resolve(res), Fmt.num(d.vikramSamvat, locale)) + "\n")
            append(res.getString(R.string.ai_today_sun, t(d.sunrise), t(d.sunset)) + "\n")
            d.observances.firstNotNullOfOrNull { it.moonrise }?.let { append(res.getString(R.string.moonrise_at, t(it)) + "\n") }
            append(res.getString(R.string.ai_today_rahu, t(d.rahuKaal.start), t(d.rahuKaal.end)))
            if (obs.isNotEmpty()) append("\n\n" + res.getString(R.string.ai_today_observed, obs))
            append("\n\n" + res.getString(R.string.ai_today_place, engine.place.nameLoc.resolve(res)))
        }
    }

    private fun festivalQuery(m: String): String? {
        if (!whenWords.any { it in m }) return null
        val today = LocalDate.now()
        val all = engine.upcoming(today, 400)
        // Prefer the festival whose primary name is asked for ("Diwali" → Diwali, not Choti Diwali),
        // matching its English name or its name in the app language.
        fun score(name: String): Int {
            val segs = name.split(" · ")
            return when {
                segs.first() in m -> 3
                segs.any { it in m } -> 2
                segs.first().split(" ").filter { it.length > 3 }.all { it in m } -> 1
                else -> 0
            }
        }
        fun score(o: com.sandhya.app.astro.Observance): Int =
            maxOf(score(o.name.resolve(en).lowercase()), score(o.name.resolve(res).lowercase(locale)))
        fun asked(tithiIndex: Int, english: String) = english in m || res.getStringArray(R.array.tithi)[tithiIndex].substringBefore(" (").lowercase(locale) in m
        val best = all.maxOfOrNull { score(it) } ?: 0
        val hit = (if (best > 0) all.filter { score(it) == best }.minByOrNull { it.date } else null)
            ?: if (asked(10, "ekadashi")) all.firstOrNull { it.key == "ekadashi" } else null
            ?: if (asked(14, "purnima")) all.firstOrNull { it.key == "purnima" } else null
            ?: if (asked(15, "amavasya")) all.firstOrNull { it.key == "amavasya" } else null
        return hit?.let {
            res.getString(R.string.ai_festival, it.name.resolve(res), Fmt.date(it.date, "EEEEdMMMMy", locale), engine.place.nameLoc.resolve(res)) +
                "\n\n" + it.description.resolve(res)
        }
    }

    // Curated library (English). Devanagari keys let Hindi and Marathi questions find the same answers.
    private val KB: Map<List<String>, String> = mapOf(
        listOf("ganesh puja", "ganesha puja", "ganpati puja", "worship ganesh", "गणेश पूजा", "गणपती पूजा", "गणपति पूजा") to """**Simple Ganesh Puja**
1. Bathe, wear clean clothes and sit facing east or north.
2. Place Ganesha on a red cloth; light a ghee diya and incense.
3. Achaman (sip water thrice), then take a sankalpa stating your name, the date and your wish.
4. Invoke him: *Om Gam Ganapataye Namah* (11 or 108 times).
5. Offer durva grass (21 blades), red flowers, sindoor, modak or laddoo.
6. Sing the aarti *Jai Ganesh Deva* and circle the diya clockwise.
7. Ask forgiveness for any omission (kshama prarthana) and share the prasad.""",
        listOf("lakshmi puja", "laxmi puja", "diwali puja", "लक्ष्मी पूजा", "लक्ष्मीपूजन") to """**Lakshmi Puja (Diwali evening, pradosh kaal)**
1. Clean the house; draw rangoli and small footprints leading inside.
2. On a raised seat with red cloth, place a kalash, Ganesha on the left and Lakshmi on the right.
3. Worship Ganesha first, then Lakshmi with kumkum, rice, lotus or red flowers, sweets and coins.
4. Chant *Om Shreem Mahalakshmyai Namah* 108 times and read the Shri Suktam if you can.
5. Offer the aarti *Om Jai Lakshmi Mata*, then light diyas at every doorway.
Keep one lamp burning through the night.""",
        listOf("shiv puja", "shiva puja", "rudrabhishek", "abhishek", "shivling", "शिव पूजा", "अभिषेक", "शिवलिंग") to """**Shiva Abhishek at home**
1. Place the Shivling in a plate facing north.
2. Pour water slowly while chanting *Om Namah Shivaya*.
3. Offer in order: milk, curd, ghee, honey, sugar (panchamrit), then water again.
4. Apply chandan, offer bilva leaves (three-leaved, smooth side down), dhatura and white flowers.
5. Light a diya and incense; recite the Mahamrityunjaya mantra 11 times.
Avoid offering tulsi, kumkum or ketaki flowers to Shiva.""",
        listOf("satyanarayan", "satya narayan", "सत्यनारायण") to """**Satyanarayan Katha** — usually on Purnima or for a new beginning.
Set up a kalash and Vishnu's image, prepare *sheera* (suji, ghee, sugar, banana) as prasad, worship the navagraha and Ganesha, then read the five chapters of the katha. End with aarti and distribute prasad to everyone present — refusing it is traditionally avoided.""",
        listOf("daily puja", "nitya puja", "morning puja", "how to pray", "puja at home", "नित्य पूजा", "रोज की पूजा", "रोजची पूजा") to """**A ten-minute daily puja**
1. After bathing, light a diya and incense before your deity.
2. Offer water, a flower and a little rice (akshat).
3. Chant the Gayatri Mantra 3, 11 or 108 times.
4. Read one verse of the Gita or your chosen text.
5. Sit in silence for a few breaths, then offer gratitude.
Consistency matters more than length.""",
        listOf("gayatri", "गायत्री") to """**Gayatri Mantra** (Rig Veda 3.62.10)
*Om Bhur Bhuvah Svah, Tat Savitur Varenyam, Bhargo Devasya Dhimahi, Dhiyo Yo Nah Prachodayat.*
“We meditate on the radiant light of the divine Savitr; may it awaken and guide our intellect.”
Traditionally chanted at the three sandhyas — dawn, noon and dusk.""",
        listOf("mahamrityunjaya", "maha mrityunjaya", "tryambakam", "महामृत्युंजय", "त्र्यंबकम") to """**Mahamrityunjaya Mantra** (Rig Veda 7.59.12)
*Om Tryambakam Yajamahe Sugandhim Pushtivardhanam, Urvarukamiva Bandhanan Mrityor Mukshiya Maamritat.*
“We worship the three-eyed Lord, fragrant and nourishing. As a ripe cucumber falls from its vine, may we be freed from death, not from immortality.” A prayer for healing and fearlessness.""",
        listOf("om namah shivaya", "panchakshari", "नमः शिवाय") to "**Om Namah Shivaya** — the five-syllable (Panchakshari) mantra: *Na-Ma-Shi-Va-Ya*, often read as the five elements. “I bow to Shiva, the auspicious one within.” It needs no initiation and can be chanted any time.",
        listOf("hare krishna", "mahamantra", "हरे कृष्ण") to "**Hare Krishna Mahamantra** (Kali-Santarana Upanishad): *Hare Krishna Hare Krishna, Krishna Krishna Hare Hare, Hare Rama Hare Rama, Rama Rama Hare Hare.* Chanted on a 108-bead mala; one round is 108 repetitions.",
        listOf("ekadashi rule", "ekadashi fast", "ekadashi vrat", "what to eat on ekadashi", "ekadashi food", "एकादशी व्रत", "एकादशी उपवास") to """**Ekadashi vrat**
• Avoid grains, rice, wheat, pulses and beans; many also skip onion and garlic.
• Allowed (phalahar): fruits, milk, curd, nuts, sabudana, potatoes, kuttu or singhara flour, sendha namak.
• Nirjala means no food or water; choose what your health allows.
• Break the fast (parana) the next day on Dwadashi, after sunrise and before Dwadashi ends — Sandhya's Fasting Tracker shows the window.""",
        listOf("navratri fast", "navratri food", "navratri rule", "navratri vrat", "नवरात्रि व्रत", "नवरात्र उपवास") to """**Navratri vrat**
Eat once or twice a day from: fruits, milk products, sabudana, kuttu, singhara and rajgira flour, potatoes, sweet potato, makhana, and sendha namak. Avoid grains, onion, garlic, alcohol and non-vegetarian food. Many keep a lamp (akhand jyoti) burning all nine days and do kanya puja on Ashtami or Navami.""",
        listOf("karva chauth", "karwa chauth", "करवा चौथ") to "**Karva Chauth** — married women take *sargi* before dawn, then keep a nirjala fast. In the evening they listen to the katha with a decorated karva, and break the fast after seeing the moon through a sieve and offering arghya.",
        listOf("aarti", "arti", "आरती") to "**How to do aarti**: light a ghee lamp (or camphor), ring a small bell, and circle the plate clockwise — four times at the feet, twice at the navel, once at the face, then seven times around the whole form. Afterwards, pass your palms over the flame and touch them to your eyes.",
        listOf("sandhya vandan", "sandhyavandanam", "sandhya", "संध्या") to "**Sandhya** means the junction of time — dawn, noon and dusk. Sandhyavandanam is the prayer at these junctions: achaman, pranayama, arghya to the Sun and Gayatri japa. That's what this app is named for: pausing at the joints of the day.",
        listOf("rahu kaal", "rahu kalam", "rahukaal", "राहु काल", "राहुकाल") to "**Rahu Kaal** is one-eighth of the daytime ruled by Rahu, traditionally avoided for new beginnings. Its slot depends on the weekday (e.g. Monday the 2nd part, Sunday the 8th). Sandhya shows today's Rahu Kaal on the calendar sheet.",
        listOf("brahma muhurta", "brahma muhurat", "ब्रह्म मुहूर्त") to "**Brahma Muhurta** is the sacred hour before sunrise — about 1 h 36 m to 48 m before sunrise. Ideal for meditation and study. Sandhya's Alarms page can wake you at tomorrow's exact Brahma Muhurta.",
    )
}
