package com.sandhya.app.astro

import com.sandhya.app.astro.PanchangEngine.Kala
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Festival and vrat rules. Months are amānta (new moon → new moon), so a Krishna-paksha
 * festival is listed under the month that precedes its pūrṇimānta name
 * (e.g. Janmashtami = Bhādrapada Krishna Ashtami pūrṇimānta = Śrāvaṇa Krishna Ashtami amānta).
 * Tithi numbering: 1–15 Shukla (15 = Purnima), 16–30 Krishna (30 = Amavasya).
 */
object Festivals {

    private const val CHAITRA = 0; private const val VAISHAKHA = 1; private const val JYESHTHA = 2
    private const val ASHADHA = 3; private const val SHRAVANA = 4; private const val BHADRAPADA = 5
    private const val ASHWIN = 6; private const val KARTIKA = 7; private const val MARGASHIRSHA = 8
    private const val PAUSHA = 9; private const val MAGHA = 10; private const val PHALGUNA = 11

    data class Rule(
        val key: String, val name: String, val month: Int, val tithi: Int, val kala: Kala,
        val kind: ObsKind, val fasting: Boolean, val description: String,
    )

    val RULES = listOf(
        Rule("nava_varsha", "Gudi Padwa · Ugadi · Chaitra Navratri begins", CHAITRA, 1, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Hindu New Year (Vikram Samvat) in much of India. Homes raise the Gudi or prepare Ugadi pachadi — six tastes for the six flavours of life — and Chaitra Navratri's Ghatasthapana is performed."),
        Rule("ram_navami", "Ram Navami", CHAITRA, 9, Kala.MADHYAHNA, ObsKind.FESTIVAL, true,
            "Birth of Shri Ram at midday on Chaitra Shukla Navami. Devotees fast, read the Ramcharitmanas and celebrate at noon, the hour of his birth."),
        Rule("hanuman_jayanti", "Hanuman Jayanti", CHAITRA, 15, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Birth of Hanuman on Chaitra Purnima. Recite the Hanuman Chalisa, offer sindoor and jasmine oil, and visit a Hanuman temple at dawn."),
        Rule("akshaya_tritiya", "Akshaya Tritiya", VAISHAKHA, 3, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "‘The undiminishing third.’ An auspicious day for new beginnings, charity and buying gold; Parashurama Jayanti is also observed."),
        Rule("narasimha_jayanti", "Narasimha Jayanti", VAISHAKHA, 14, Kala.EVENING, ObsKind.FESTIVAL, true,
            "Lord Vishnu appeared as Narasimha at dusk to protect Prahlada. Fast through the day and worship at sandhya."),
        Rule("buddha_purnima", "Buddha Purnima", VAISHAKHA, 15, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Vaishakha Purnima marks the birth, enlightenment and passing of the Buddha, revered as an avatar of Vishnu in many Hindu traditions."),
        Rule("vat_savitri", "Vat Savitri Vrat · Shani Jayanti", VAISHAKHA, 30, Kala.SUNRISE, ObsKind.VRAT, true,
            "Married women fast and tie threads around the banyan tree, remembering Savitri who won back Satyavan's life. Shani Dev's birth is also honoured."),
        Rule("ganga_dussehra", "Ganga Dussehra", JYESHTHA, 10, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Descent of the Ganga to earth. A holy dip, offerings of ten items and the Ganga aarti cleanse ten kinds of sin."),
        Rule("vat_purnima", "Vat Purnima", JYESHTHA, 15, Kala.SUNRISE, ObsKind.VRAT, true,
            "The Purnima form of Vat Savitri observed in Maharashtra, Gujarat and the south."),
        Rule("rath_yatra", "Jagannath Rath Yatra", ASHADHA, 2, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Lord Jagannath, Balabhadra and Subhadra ride their chariots through Puri to the Gundicha temple."),
        Rule("guru_purnima", "Guru Purnima", ASHADHA, 15, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Vyasa Purnima — honour the guru and the teachers who carry the tradition. Begin Chaturmasya observances."),
        Rule("hariyali_teej", "Hariyali Teej", SHRAVANA, 3, Kala.SUNRISE, ObsKind.VRAT, true,
            "Monsoon festival of Parvati's union with Shiva. Women dress in green, apply mehendi, swing on jhoolas and fast."),
        Rule("nag_panchami", "Nag Panchami", SHRAVANA, 5, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Serpent deities are worshipped with milk and flowers; digging the earth is avoided."),
        Rule("raksha_bandhan", "Raksha Bandhan", SHRAVANA, 15, Kala.APARAHNA, ObsKind.FESTIVAL, false,
            "Sisters tie the rakhi and pray for their brothers' wellbeing. Avoid tying it during Bhadra (Vishti karana)."),
        Rule("janmashtami", "Krishna Janmashtami", SHRAVANA, 23, Kala.NISHITA, ObsKind.FESTIVAL, true,
            "Birth of Shri Krishna at midnight on Ashtami. Fast through the day, sing bhajans and break the fast after the midnight puja."),
        Rule("hartalika_teej", "Hartalika Teej", BHADRAPADA, 3, Kala.SUNRISE, ObsKind.VRAT, true,
            "A nirjala fast kept by women for Parvati's devotion to Shiva, with night-long worship of clay idols of Shiva-Parvati."),
        Rule("ganesh_chaturthi", "Ganesh Chaturthi", BHADRAPADA, 4, Kala.MADHYAHNA, ObsKind.FESTIVAL, false,
            "Ganapati is installed at midday and worshipped for 1½ to 10 days. Avoid looking at the moon tonight (Mithya Dosha)."),
        Rule("rishi_panchami", "Rishi Panchami", BHADRAPADA, 5, Kala.SUNRISE, ObsKind.VRAT, true,
            "Homage to the Saptarishis; a purifying fast traditionally kept by women."),
        Rule("anant_chaturdashi", "Anant Chaturdashi · Ganesh Visarjan", BHADRAPADA, 14, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Worship of Anant (Vishnu) with the 14-knotted thread, and immersion of Ganesh idols."),
        Rule("pitru_paksha", "Pitru Paksha begins", BHADRAPADA, 16, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Sixteen lunar days for offering tarpan and shraddha to the ancestors. New purchases and celebrations are usually deferred."),
        Rule("mahalaya", "Sarva Pitru Amavasya · Mahalaya", BHADRAPADA, 30, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Shraddha for all ancestors, especially those whose tithi is unknown. In Bengal, Mahalaya invokes Devi Durga."),
        Rule("navratri", "Sharad Navratri · Ghatasthapana", ASHWIN, 1, Kala.SUNRISE, ObsKind.FESTIVAL, true,
            "Nine nights of the Divine Mother begin with the kalash and sowing of barley. Each day honours one of the Navadurga."),
        Rule("durga_ashtami", "Durga Ashtami", ASHWIN, 8, Kala.SUNRISE, ObsKind.FESTIVAL, true,
            "Maha Ashtami — Kanya puja and Sandhi puja at the junction of Ashtami and Navami."),
        Rule("maha_navami", "Maha Navami", ASHWIN, 9, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Final day of Navratri; Ayudha puja in the south and havan to conclude the nine nights."),
        Rule("dussehra", "Vijayadashami · Dussehra", ASHWIN, 10, Kala.APARAHNA, ObsKind.FESTIVAL, false,
            "Victory of Shri Ram over Ravana and of Durga over Mahishasura. Shami puja, Ravan Dahan and Vidyarambham."),
        Rule("sharad_purnima", "Sharad Purnima", ASHWIN, 15, Kala.PRADOSH, ObsKind.FESTIVAL, false,
            "The brightest full moon of the year. Kheer is left in the moonlight and Lakshmi is worshipped through the night (Kojagari)."),
        Rule("karva_chauth", "Karva Chauth", ASHWIN, 19, Kala.EVENING, ObsKind.VRAT, true,
            "Married women keep a nirjala fast from sunrise and break it after sighting the moon and offering arghya."),
        Rule("ahoi_ashtami", "Ahoi Ashtami", ASHWIN, 23, Kala.EVENING, ObsKind.VRAT, true,
            "Mothers fast for their children's wellbeing and break the fast on sighting the stars."),
        Rule("dhanteras", "Dhanteras", ASHWIN, 28, Kala.PRADOSH, ObsKind.FESTIVAL, false,
            "Dhanvantari Jayanti and the first day of Deepavali. Light the Yama deepa and bring home new metal or utensils."),
        Rule("narak_chaturdashi", "Narak Chaturdashi · Choti Diwali", ASHWIN, 29, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Abhyanga snan before sunrise remembers Krishna's victory over Narakasura."),
        Rule("diwali", "Diwali · Lakshmi Puja", ASHWIN, 30, Kala.PRADOSH, ObsKind.FESTIVAL, false,
            "The festival of lights. Lakshmi and Ganesha are worshipped in pradosh kaal; diyas welcome prosperity and dispel darkness. Kali Puja in Bengal."),
        Rule("govardhan", "Govardhan Puja · Annakut", KARTIKA, 1, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Krishna lifted Govardhan hill to shelter Vraja. A mountain of food (Annakut) is offered; Gujarati New Year."),
        Rule("bhai_dooj", "Bhai Dooj", KARTIKA, 2, Kala.APARAHNA, ObsKind.FESTIVAL, false,
            "Yama Dwitiya — sisters apply tilak and pray for their brothers' long life."),
        Rule("chhath", "Chhath Puja", KARTIKA, 6, Kala.SUNRISE, ObsKind.VRAT, true,
            "Worship of Surya and Chhathi Maiya with arghya to the setting and rising sun, kept with a rigorous 36-hour fast."),
        Rule("kartik_purnima", "Kartik Purnima · Dev Deepawali", KARTIKA, 15, Kala.PRADOSH, ObsKind.FESTIVAL, false,
            "Gods are said to celebrate Diwali on the ghats of Kashi; a holy dip and lamp offerings. Guru Nanak Jayanti too."),
        Rule("vivah_panchami", "Vivah Panchami", MARGASHIRSHA, 5, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Celebrates the wedding of Shri Ram and Sita."),
        Rule("dattatreya_jayanti", "Dattatreya Jayanti", MARGASHIRSHA, 15, Kala.PRADOSH, ObsKind.FESTIVAL, false,
            "Birth of Lord Dattatreya, the combined form of Brahma, Vishnu and Shiva."),
        Rule("mauni_amavasya", "Mauni Amavasya", PAUSHA, 30, Kala.SUNRISE, ObsKind.VRAT, false,
            "A day of silence (mauna) and holy dips, especially at the Triveni Sangam."),
        Rule("vasant_panchami", "Vasant Panchami · Saraswati Puja", MAGHA, 5, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Spring arrives. Saraswati is worshipped in yellow; children begin learning their letters."),
        Rule("ratha_saptami", "Ratha Saptami", MAGHA, 7, Kala.SUNRISE, ObsKind.FESTIVAL, false,
            "Surya Jayanti — the Sun turns his chariot northward. Bathe at sunrise and offer arghya."),
        Rule("maha_shivaratri", "Maha Shivaratri", MAGHA, 29, Kala.NISHITA, ObsKind.FESTIVAL, true,
            "The great night of Shiva. Fast, keep vigil, chant Om Namah Shivaya and offer bilva, milk and water to the lingam in four prahars."),
        Rule("holika_dahan", "Holika Dahan", PHALGUNA, 15, Kala.PRADOSH, ObsKind.FESTIVAL, false,
            "The bonfire recalls Prahlada's protection and Holika's burning — the triumph of devotion over arrogance."),
    )

    /** Ekadashi names by amānta month (Shukla, Krishna). */
    private val EKADASHI = listOf(
        "Kamada" to "Varuthini", "Mohini" to "Apara", "Nirjala" to "Yogini", "Devshayani" to "Kamika",
        "Shravana Putrada" to "Aja", "Parivartini" to "Indira", "Papankusha" to "Rama", "Prabodhini (Dev Uthani)" to "Utpanna",
        "Mokshada" to "Saphala", "Pausha Putrada" to "Shattila", "Jaya" to "Vijaya", "Amalaki" to "Papmochani",
    )

    private fun ekadashiText(name: String) = when {
        name.startsWith("Nirjala") -> "The most austere Ekadashi — no food or water from sunrise to the next sunrise; equal in merit to all 24 Ekadashis."
        name.startsWith("Devshayani") -> "Vishnu enters yoga-nidra; Chaturmas begins. Ashadhi Ekadashi, the Pandharpur Wari, culminates today."
        name.startsWith("Prabodhini") -> "Vishnu awakens and Chaturmas ends; Tulsi Vivah begins and the wedding season opens."
        name.startsWith("Mokshada") -> "Also Gita Jayanti — the day Shri Krishna spoke the Bhagavad Gita at Kurukshetra."
        else -> "Fast for Lord Vishnu: avoid grains and beans, chant his names, and break the fast (parana) on Dwadashi after sunrise."
    }

    private val SANKRANTI = mapOf(
        0 to ("Mesha Sankranti · Baisakhi" to "The Sun enters Mesha — solar new year in Punjab, Bengal (Pohela Boishakh), Tamil Nadu (Puthandu), Kerala (Vishu) and Odisha."),
        3 to ("Karka Sankranti" to "The Sun turns south (Dakshinayana begins)."),
        9 to ("Makar Sankranti · Pongal" to "The Sun enters Makara and begins its northward journey (Uttarayana). Til-gud, kites, holy dips and Pongal."),
    )

    fun compute(e: PanchangEngine, year: Int): List<Observance> {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        val fromJd = e.kalaJd(from, Kala.SUNRISE) - 1
        val toJd = e.kalaJd(to, Kala.SUNRISE) + 1
        val out = mutableListOf<Observance>()
        val months = e.lunarMonthsBetween(fromJd - 31, toJd + 31)
        fun add(o: Observance) { if (o.date.year == year) out += o }

        for (m in months) {
            val fixedKeys = mutableSetOf<Int>()
            if (!m.adhika) {
                for (r in RULES.filter { it.month == m.index }) {
                    val window = e.tithiWindow(m, r.tithi)
                    var day = e.observedDay(window, r.kala)
                    if (r.key == "raksha_bandhan") {
                        // Udaya rule: if Purnima still runs ≥ 6 ghatis (2h24m) after the next sunrise, Rakhi moves there.
                        val next = day.plusDays(1)
                        val rise = e.sunTimes(next).first
                        if (window.second - rise >= 0.1) day = next
                    }
                    add(Observance(r.key, r.name, day, r.kind, r.description, r.fasting))
                    fixedKeys += r.tithi
                    if (r.key == "holika_dahan") {
                        add(Observance("holi", "Holi", day.plusDays(1), ObsKind.FESTIVAL,
                            "Festival of colours, spring and forgiveness. Play with gulal, share gujiya and greet even old rivals."))
                    }
                    if (r.key == "navratri") {
                        for (n in 2..7) add(Observance("navratri_day", "Navratri · Day $n", day.plusDays(n - 1L), ObsKind.VRAT,
                            "Navadurga day $n — ${NAVADURGA[n - 1]}.", fasting = true))
                    }
                }
            }
            // Ekadashi (Shukla 11, Krishna 26)
            for ((t, shukla) in listOf(11 to true, 26 to false)) {
                val nm = if (m.adhika) (if (shukla) "Padmini" else "Parama") else EKADASHI[m.index].let { if (shukla) it.first else it.second }
                val w = e.tithiWindow(m, t)
                val day = e.observedDay(w, Kala.SUNRISE)
                add(Observance("ekadashi", "$nm Ekadashi", day, ObsKind.EKADASHI, ekadashiText(nm), fasting = true))
            }
            // Monthly vrats
            for (t in listOf(13, 28)) {
                val day = e.observedDay(e.tithiWindow(m, t), Kala.PRADOSH)
                val prefix = when (day.dayOfWeek) { DayOfWeek.MONDAY -> "Soma "; DayOfWeek.TUESDAY -> "Bhauma "; DayOfWeek.SATURDAY -> "Shani "; else -> "" }
                add(Observance("pradosh", "${prefix}Pradosh Vrat", day, ObsKind.MONTHLY,
                    "Worship Shiva in the twilight (pradosh kaal) of Trayodashi with a day-long fast.", fasting = true))
            }
            if (m.adhika || m.index != MAGHA) {
                val day = e.observedDay(e.tithiWindow(m, 29), Kala.NISHITA)
                add(Observance("masik_shivaratri", "Masik Shivaratri", day, ObsKind.MONTHLY,
                    "The monthly night of Shiva on Krishna Chaturdashi.", fasting = true))
            }
            run {
                val day = e.observedDay(e.tithiWindow(m, 19), Kala.EVENING)
                val angaraki = day.dayOfWeek == DayOfWeek.TUESDAY
                if (m.adhika || m.index != ASHWIN) add(Observance("sankashti", if (angaraki) "Angaraki Sankashti Chaturthi" else "Sankashti Chaturthi", day, ObsKind.MONTHLY,
                    "Fast for Ganesha and break it after offering arghya to the rising moon.", fasting = true))
            }
            if (m.adhika || m.index != BHADRAPADA) {
                val day = e.observedDay(e.tithiWindow(m, 4), Kala.MADHYAHNA)
                add(Observance("vinayaka", "Vinayaka Chaturthi", day, ObsKind.MONTHLY, "Monthly worship of Ganesha at midday."))
            }
            if (15 !in fixedKeys || m.adhika) {
                val day = e.observedDay(e.tithiWindow(m, 15), Kala.SUNRISE)
                add(Observance("purnima", "Purnima", day, ObsKind.MONTHLY, "Full moon — Satyanarayan katha, charity and a holy dip are customary.", fasting = true))
            }
            if (30 !in fixedKeys || m.adhika) {
                val day = e.observedDay(e.tithiWindow(m, 30), Kala.SUNRISE)
                val tag = when (day.dayOfWeek) { DayOfWeek.MONDAY -> "Somvati "; DayOfWeek.SATURDAY -> "Shani "; else -> "" }
                add(Observance("amavasya", "${tag}Amavasya", day, ObsKind.MONTHLY, "New moon — a day for tarpan to the ancestors and quiet introspection."))
            }
        }

        // Solar sankrantis
        var jd = fromJd
        var sign = (Astro.siderealSun(jd) / 30).toInt()
        while (jd < toJd) {
            val next = jd + 1
            val s = (Astro.siderealSun(next) / 30).toInt()
            if (s != sign) {
                val at = Astro.solveSankranti(s, jd, next)
                var day = e.civilDate(at)
                if (at > e.sunTimes(day).second) day = day.plusDays(1) // punya kaal moves to the next day after sunset
                val (nm, text) = SANKRANTI[s] ?: ("${Names.RASHI[s]} Sankranti" to "The Sun enters ${Names.RASHI[s]} (${Names.RASHI_EN[s]}). A day for charity and a holy dip.")
                add(Observance("sankranti_$s", nm, day, ObsKind.SANKRANTI, text))
                if (s == 9) add(Observance("lohri", "Lohri", day.minusDays(1), ObsKind.FESTIVAL,
                    "Punjabi winter bonfire festival on the eve of Makar Sankranti; offerings of til, rewri and popcorn."))
                sign = s
            }
            jd = next
        }
        return out.sortedWith(compareBy({ it.date }, { it.kind.ordinal }))
    }

    private val NAVADURGA = listOf(
        "Shailaputri", "Brahmacharini", "Chandraghanta", "Kushmanda", "Skandamata", "Katyayani", "Kalaratri", "Mahagauri", "Siddhidatri",
    )
}
