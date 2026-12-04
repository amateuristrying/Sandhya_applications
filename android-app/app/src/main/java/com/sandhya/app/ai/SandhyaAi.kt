package com.sandhya.app.ai

import com.sandhya.app.astro.Names
import com.sandhya.app.astro.PanchangEngine
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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
If someone is in distress, respond with care and share professional help resources."""

    private val crisis = listOf("suicide", "kill myself", "end my life", "self harm", "self-harm", "want to die", "hurt myself")
    private val offTopic = listOf("stock", "crypto", "bitcoin", "lottery", "betting", "invest", "loan", "lawsuit", "court case",
        "prescription", "dosage", "medicine for", "cure for", "diagnose", "election", "vote for", "hack", "porn")
    private val hateful = listOf("inferior caste", "lower caste people", "hate muslims", "hate christians", "untouchable")

    /** Returns a safe response if the message must not reach the answering engine, else null. */
    fun screen(message: String): String? {
        val m = message.lowercase()
        if (crisis.any { it in m }) return "I'm really glad you reached out. You don't have to carry this alone. In India you can call Tele-MANAS on **14416** (free, 24×7) or KIRAN on **1800-599-0019**; elsewhere, please contact your local emergency number. If you'd like, we can sit quietly with a short breathing prayer together."
        if (hateful.any { it in m }) return "Sanatana Dharma teaches that the same Atman dwells in every being — *Vasudhaiva Kutumbakam*, the world is one family. I can't help with that, but I'd be glad to talk about the teachings on equality in the Gita (5.18)."
        if (offTopic.any { it in m }) return "That's outside what I can guide you on — I keep to puja, mantras, festivals, fasting and the Hindu calendar. For health, money or legal matters please consult a qualified professional. Shall I tell you about today's Panchang instead?"
        return null
    }
}

class LocalSandhya(private val engine: PanchangEngine) : AiProvider {

    private val fmt = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")

    override suspend fun reply(history: List<Pair<Boolean, String>>, message: String): String {
        Guardrails.screen(message)?.let { return it }
        val m = message.lowercase()
        return when {
            m.isBlank() -> "Ask me about a puja, a mantra, a festival or today's tithi."
            listOf("namaste", "hello", "hi ", "hari om", "jai shri", "pranam").any { m.startsWith(it.trim()) || m == it.trim() } ->
                "Hari Om 🙏 I'm Sandhya. I can walk you through a puja, explain a mantra, tell you when a festival falls, or read today's Panchang. What's on your mind?"
            listOf("today", "tithi", "panchang", "nakshatra", "aaj").any { it in m } -> today()
            festivalQuery(m) != null -> festivalQuery(m)!!
            KB.entries.firstOrNull { (keys, _) -> keys.any { it in m } } != null -> KB.entries.first { (keys, _) -> keys.any { it in m } }.value
            else -> "I'm still learning that one. Right now I can help with: **puja vidhi** (Ganesh, Lakshmi, Shiva, Satyanarayan, daily puja), **mantras** (Gayatri, Mahamrityunjaya, Om Namah Shivaya, Hare Krishna), **fasting rules** (Ekadashi, Navratri, Karva Chauth), and **festival dates** — try “When is Diwali?”"
        }
    }

    private fun today(): String {
        val d = engine.day(LocalDate.now())
        val obs = d.observances.joinToString { it.name }
        val t = DateTimeFormatter.ofPattern("h:mm a")
        return buildString {
            append("**${d.date.format(fmt)}** · ${Names.vara(d.date.dayOfWeek)}\n\n")
            append("Tithi: **${d.headline}** until ${d.tithiEnds.format(t)}\n")
            append("Nakshatra: **${Names.NAKSHATRA[d.nakshatra]}** until ${d.nakshatraEnds.format(t)}\n")
            append("Yoga: ${Names.YOGA[d.yoga]} · Karana: ${d.karana}\n")
            append("Month: ${d.purnimantaMonthName} (pūrṇimānta) · Vikram Samvat ${d.vikramSamvat}\n")
            append("Sunrise ${d.sunrise.format(t)} · Sunset ${d.sunset.format(t)}\n")
            append("Rahu Kaal ${d.rahuKaal.start.format(t)}–${d.rahuKaal.end.format(t)}")
            if (obs.isNotEmpty()) append("\n\nObserved today: **$obs**")
            append("\n\n_For ${engine.place.name}._")
        }
    }

    private fun festivalQuery(m: String): String? {
        if (!listOf("when", "date", "kab", "which day", "next").any { it in m }) return null
        val today = LocalDate.now()
        val all = engine.upcoming(today, 400)
        // Prefer the festival whose primary name is asked for ("Diwali" → Diwali, not Choti Diwali).
        fun score(o: com.sandhya.app.astro.Observance): Int {
            val segs = o.name.lowercase().split(" · ")
            return when {
                segs.first() in m -> 3
                segs.any { it in m } -> 2
                segs.first().split(" ").filter { it.length > 3 }.all { it in m } -> 1
                else -> 0
            }
        }
        val best = all.maxOfOrNull { score(it) } ?: 0
        val hit = (if (best > 0) all.filter { score(it) == best }.minByOrNull { it.date } else null)
            ?: if ("ekadashi" in m) all.firstOrNull { it.key == "ekadashi" } else null
            ?: if ("purnima" in m) all.firstOrNull { it.key == "purnima" } else null
            ?: if ("amavasya" in m) all.firstOrNull { it.key == "amavasya" } else null
        return hit?.let { "**${it.name}** falls on **${it.date.format(fmt)}** (for ${engine.place.name}).\n\n${it.description}" }
    }

    private val KB: Map<List<String>, String> = mapOf(
        listOf("ganesh puja", "ganesha puja", "ganpati puja", "worship ganesh") to """**Simple Ganesh Puja**
1. Bathe, wear clean clothes and sit facing east or north.
2. Place Ganesha on a red cloth; light a ghee diya and incense.
3. Achaman (sip water thrice), then take a sankalpa stating your name, the date and your wish.
4. Invoke him: *Om Gam Ganapataye Namah* (11 or 108 times).
5. Offer durva grass (21 blades), red flowers, sindoor, modak or laddoo.
6. Sing the aarti *Jai Ganesh Deva* and circle the diya clockwise.
7. Ask forgiveness for any omission (kshama prarthana) and share the prasad.""",
        listOf("lakshmi puja", "laxmi puja", "diwali puja") to """**Lakshmi Puja (Diwali evening, pradosh kaal)**
1. Clean the house; draw rangoli and small footprints leading inside.
2. On a raised seat with red cloth, place a kalash, Ganesha on the left and Lakshmi on the right.
3. Worship Ganesha first, then Lakshmi with kumkum, rice, lotus or red flowers, sweets and coins.
4. Chant *Om Shreem Mahalakshmyai Namah* 108 times and read the Shri Suktam if you can.
5. Offer the aarti *Om Jai Lakshmi Mata*, then light diyas at every doorway.
Keep one lamp burning through the night.""",
        listOf("shiv puja", "shiva puja", "rudrabhishek", "abhishek", "shivling") to """**Shiva Abhishek at home**
1. Place the Shivling in a plate facing north.
2. Pour water slowly while chanting *Om Namah Shivaya*.
3. Offer in order: milk, curd, ghee, honey, sugar (panchamrit), then water again.
4. Apply chandan, offer bilva leaves (three-leaved, smooth side down), dhatura and white flowers.
5. Light a diya and incense; recite the Mahamrityunjaya mantra 11 times.
Avoid offering tulsi, kumkum or ketaki flowers to Shiva.""",
        listOf("satyanarayan", "satya narayan") to """**Satyanarayan Katha** — usually on Purnima or for a new beginning.
Set up a kalash and Vishnu's image, prepare *sheera* (suji, ghee, sugar, banana) as prasad, worship the navagraha and Ganesha, then read the five chapters of the katha. End with aarti and distribute prasad to everyone present — refusing it is traditionally avoided.""",
        listOf("daily puja", "nitya puja", "morning puja", "how to pray", "puja at home") to """**A ten-minute daily puja**
1. After bathing, light a diya and incense before your deity.
2. Offer water, a flower and a little rice (akshat).
3. Chant the Gayatri Mantra 3, 11 or 108 times.
4. Read one verse of the Gita or your chosen text.
5. Sit in silence for a few breaths, then offer gratitude.
Consistency matters more than length.""",
        listOf("gayatri") to """**Gayatri Mantra** (Rig Veda 3.62.10)
*Om Bhur Bhuvah Svah, Tat Savitur Varenyam, Bhargo Devasya Dhimahi, Dhiyo Yo Nah Prachodayat.*
“We meditate on the radiant light of the divine Savitr; may it awaken and guide our intellect.”
Traditionally chanted at the three sandhyas — dawn, noon and dusk.""",
        listOf("mahamrityunjaya", "maha mrityunjaya", "tryambakam") to """**Mahamrityunjaya Mantra** (Rig Veda 7.59.12)
*Om Tryambakam Yajamahe Sugandhim Pushtivardhanam, Urvarukamiva Bandhanan Mrityor Mukshiya Maamritat.*
“We worship the three-eyed Lord, fragrant and nourishing. As a ripe cucumber falls from its vine, may we be freed from death, not from immortality.” A prayer for healing and fearlessness.""",
        listOf("om namah shivaya", "panchakshari") to "**Om Namah Shivaya** — the five-syllable (Panchakshari) mantra: *Na-Ma-Shi-Va-Ya*, often read as the five elements. “I bow to Shiva, the auspicious one within.” It needs no initiation and can be chanted any time.",
        listOf("hare krishna", "mahamantra") to "**Hare Krishna Mahamantra** (Kali-Santarana Upanishad): *Hare Krishna Hare Krishna, Krishna Krishna Hare Hare, Hare Rama Hare Rama, Rama Rama Hare Hare.* Chanted on a 108-bead mala; one round is 108 repetitions.",
        listOf("ekadashi rule", "ekadashi fast", "ekadashi vrat", "what to eat on ekadashi", "ekadashi food") to """**Ekadashi vrat**
• Avoid grains, rice, wheat, pulses and beans; many also skip onion and garlic.
• Allowed (phalahar): fruits, milk, curd, nuts, sabudana, potatoes, kuttu or singhara flour, sendha namak.
• Nirjala means no food or water; choose what your health allows.
• Break the fast (parana) the next day on Dwadashi, after sunrise and before Dwadashi ends — Sandhya's Fasting Tracker shows the window.""",
        listOf("navratri fast", "navratri food", "navratri rule", "navratri vrat") to """**Navratri vrat**
Eat once or twice a day from: fruits, milk products, sabudana, kuttu, singhara and rajgira flour, potatoes, sweet potato, makhana, and sendha namak. Avoid grains, onion, garlic, alcohol and non-vegetarian food. Many keep a lamp (akhand jyoti) burning all nine days and do kanya puja on Ashtami or Navami.""",
        listOf("karva chauth", "karwa chauth") to "**Karva Chauth** — married women take *sargi* before dawn, then keep a nirjala fast. In the evening they listen to the katha with a decorated karva, and break the fast after seeing the moon through a sieve and offering arghya.",
        listOf("aarti", "arti") to "**How to do aarti**: light a ghee lamp (or camphor), ring a small bell, and circle the plate clockwise — four times at the feet, twice at the navel, once at the face, then seven times around the whole form. Afterwards, pass your palms over the flame and touch them to your eyes.",
        listOf("sandhya vandan", "sandhyavandanam", "sandhya") to "**Sandhya** means the junction of time — dawn, noon and dusk. Sandhyavandanam is the prayer at these junctions: achaman, pranayama, arghya to the Sun and Gayatri japa. That's what this app is named for: pausing at the joints of the day.",
        listOf("rahu kaal", "rahu kalam", "rahukaal") to "**Rahu Kaal** is one-eighth of the daytime ruled by Rahu, traditionally avoided for new beginnings. Its slot depends on the weekday (e.g. Monday the 2nd part, Sunday the 8th). Sandhya shows today's Rahu Kaal on the calendar sheet.",
        listOf("brahma muhurta", "brahma muhurat") to "**Brahma Muhurta** is the sacred hour before sunrise — about 1 h 36 m to 48 m before sunrise. Ideal for meditation and study. Sandhya's Alarms page can wake you at tomorrow's exact Brahma Muhurta.",
    )
}
