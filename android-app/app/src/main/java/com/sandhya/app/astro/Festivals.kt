package com.sandhya.app.astro

import androidx.annotation.StringRes
import com.sandhya.app.R
import com.sandhya.app.astro.PanchangEngine.Kala
import com.sandhya.app.l10n.Term
import com.sandhya.app.l10n.Txt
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
        val key: String, @StringRes val name: Int, val month: Int, val tithi: Int, val kala: Kala,
        val kind: ObsKind, val fasting: Boolean, @StringRes val description: Int,
        /** Observed only under this convention (Maharashtra community dates), or everywhere when null. */
        val region: Convention? = null,
    )

    val RULES = listOf(
        Rule("nava_varsha", R.string.fest_nava_varsha, CHAITRA, 1, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_nava_varsha_d),
        Rule("ram_navami", R.string.fest_ram_navami, CHAITRA, 9, Kala.MADHYAHNA, ObsKind.FESTIVAL, true, R.string.fest_ram_navami_d),
        Rule("hanuman_jayanti", R.string.fest_hanuman_jayanti, CHAITRA, 15, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_hanuman_jayanti_d),
        Rule("akshaya_tritiya", R.string.fest_akshaya_tritiya, VAISHAKHA, 3, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_akshaya_tritiya_d),
        Rule("narasimha_jayanti", R.string.fest_narasimha_jayanti, VAISHAKHA, 14, Kala.EVENING, ObsKind.FESTIVAL, true, R.string.fest_narasimha_jayanti_d),
        Rule("buddha_purnima", R.string.fest_buddha_purnima, VAISHAKHA, 15, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_buddha_purnima_d),
        Rule("vat_savitri", R.string.fest_vat_savitri, VAISHAKHA, 30, Kala.SUNRISE, ObsKind.VRAT, true, R.string.fest_vat_savitri_d),
        Rule("ganga_dussehra", R.string.fest_ganga_dussehra, JYESHTHA, 10, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_ganga_dussehra_d),
        Rule("vat_purnima", R.string.fest_vat_purnima, JYESHTHA, 15, Kala.SUNRISE, ObsKind.VRAT, true, R.string.fest_vat_purnima_d),
        Rule("rath_yatra", R.string.fest_rath_yatra, ASHADHA, 2, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_rath_yatra_d),
        Rule("guru_purnima", R.string.fest_guru_purnima, ASHADHA, 15, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_guru_purnima_d),
        Rule("hariyali_teej", R.string.fest_hariyali_teej, SHRAVANA, 3, Kala.SUNRISE, ObsKind.VRAT, true, R.string.fest_hariyali_teej_d),
        Rule("nag_panchami", R.string.fest_nag_panchami, SHRAVANA, 5, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_nag_panchami_d),
        Rule("raksha_bandhan", R.string.fest_raksha_bandhan, SHRAVANA, 15, Kala.APARAHNA, ObsKind.FESTIVAL, false, R.string.fest_raksha_bandhan_d),
        Rule("janmashtami", R.string.fest_janmashtami, SHRAVANA, 23, Kala.NISHITA, ObsKind.FESTIVAL, true, R.string.fest_janmashtami_d),
        Rule("hartalika_teej", R.string.fest_hartalika_teej, BHADRAPADA, 3, Kala.SUNRISE, ObsKind.VRAT, true, R.string.fest_hartalika_teej_d),
        Rule("ganesh_chaturthi", R.string.fest_ganesh_chaturthi, BHADRAPADA, 4, Kala.MADHYAHNA, ObsKind.FESTIVAL, false, R.string.fest_ganesh_chaturthi_d),
        Rule("rishi_panchami", R.string.fest_rishi_panchami, BHADRAPADA, 5, Kala.SUNRISE, ObsKind.VRAT, true, R.string.fest_rishi_panchami_d),
        Rule("anant_chaturdashi", R.string.fest_anant_chaturdashi, BHADRAPADA, 14, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_anant_chaturdashi_d),
        Rule("pitru_paksha", R.string.fest_pitru_paksha, BHADRAPADA, 16, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_pitru_paksha_d),
        Rule("mahalaya", R.string.fest_mahalaya, BHADRAPADA, 30, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_mahalaya_d),
        Rule("navratri", R.string.fest_navratri, ASHWIN, 1, Kala.SUNRISE, ObsKind.FESTIVAL, true, R.string.fest_navratri_d),
        Rule("durga_ashtami", R.string.fest_durga_ashtami, ASHWIN, 8, Kala.SUNRISE, ObsKind.FESTIVAL, true, R.string.fest_durga_ashtami_d),
        Rule("maha_navami", R.string.fest_maha_navami, ASHWIN, 9, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_maha_navami_d),
        Rule("dussehra", R.string.fest_dussehra, ASHWIN, 10, Kala.APARAHNA, ObsKind.FESTIVAL, false, R.string.fest_dussehra_d),
        Rule("sharad_purnima", R.string.fest_sharad_purnima, ASHWIN, 15, Kala.PRADOSH, ObsKind.FESTIVAL, false, R.string.fest_sharad_purnima_d),
        Rule("karva_chauth", R.string.fest_karva_chauth, ASHWIN, 19, Kala.MOONRISE, ObsKind.VRAT, true, R.string.fest_karva_chauth_d),
        Rule("ahoi_ashtami", R.string.fest_ahoi_ashtami, ASHWIN, 23, Kala.EVENING, ObsKind.VRAT, true, R.string.fest_ahoi_ashtami_d),
        Rule("dhanteras", R.string.fest_dhanteras, ASHWIN, 28, Kala.PRADOSH, ObsKind.FESTIVAL, false, R.string.fest_dhanteras_d),
        Rule("narak_chaturdashi", R.string.fest_narak_chaturdashi, ASHWIN, 29, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_narak_chaturdashi_d),
        Rule("diwali", R.string.fest_diwali, ASHWIN, 30, Kala.PRADOSH, ObsKind.FESTIVAL, false, R.string.fest_diwali_d),
        Rule("govardhan", R.string.fest_govardhan, KARTIKA, 1, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_govardhan_d),
        Rule("bhai_dooj", R.string.fest_bhai_dooj, KARTIKA, 2, Kala.APARAHNA, ObsKind.FESTIVAL, false, R.string.fest_bhai_dooj_d),
        Rule("chhath", R.string.fest_chhath, KARTIKA, 6, Kala.SUNRISE, ObsKind.VRAT, true, R.string.fest_chhath_d),
        Rule("kartik_purnima", R.string.fest_kartik_purnima, KARTIKA, 15, Kala.PRADOSH, ObsKind.FESTIVAL, false, R.string.fest_kartik_purnima_d),
        Rule("vivah_panchami", R.string.fest_vivah_panchami, MARGASHIRSHA, 5, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_vivah_panchami_d),
        Rule("dattatreya_jayanti", R.string.fest_dattatreya_jayanti, MARGASHIRSHA, 15, Kala.PRADOSH, ObsKind.FESTIVAL, false, R.string.fest_dattatreya_jayanti_d),
        Rule("mauni_amavasya", R.string.fest_mauni_amavasya, PAUSHA, 30, Kala.SUNRISE, ObsKind.VRAT, false, R.string.fest_mauni_amavasya_d),
        Rule("vasant_panchami", R.string.fest_vasant_panchami, MAGHA, 5, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_vasant_panchami_d),
        Rule("ratha_saptami", R.string.fest_ratha_saptami, MAGHA, 7, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_ratha_saptami_d),
        Rule("maha_shivaratri", R.string.fest_maha_shivaratri, MAGHA, 29, Kala.NISHITA, ObsKind.FESTIVAL, true, R.string.fest_maha_shivaratri_d),
        Rule("holika_dahan", R.string.fest_holika_dahan, PHALGUNA, 15, Kala.PRADOSH, ObsKind.FESTIVAL, false, R.string.fest_holika_dahan_d),
        // Maharashtra community dates, as the Marathi almanacs list them.
        Rule("pola", R.string.fest_pola, SHRAVANA, 30, Kala.APARAHNA, ObsKind.FESTIVAL, false, R.string.fest_pola_d, Convention.MAHARASHTRA),
        Rule("vasubaras", R.string.fest_vasubaras, ASHWIN, 27, Kala.PRADOSH, ObsKind.FESTIVAL, false, R.string.fest_vasubaras_d, Convention.MAHARASHTRA),
        Rule("tulsi_vivah", R.string.fest_tulsi_vivah, KARTIKA, 12, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_tulsi_vivah_d, Convention.MAHARASHTRA),
        Rule("champa_shashti", R.string.fest_champa_shashti, MARGASHIRSHA, 6, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_champa_shashti_d, Convention.MAHARASHTRA),
        Rule("shiv_jayanti_tithi", R.string.fest_shiv_jayanti_tithi, PHALGUNA, 18, Kala.SUNRISE, ObsKind.FESTIVAL, false, R.string.fest_shiv_jayanti_d, Convention.MAHARASHTRA),
    )

    /** Ekadashi names live in R.array.ekadashi: amānta month i → 2i (Shukla), 2i+1 (Krishna); 24/25 = Adhika. */
    private fun ekadashiIndex(m: LunarMonth, shukla: Boolean) = if (m.adhika) (if (shukla) 24 else 25) else m.index * 2 + if (shukla) 0 else 1

    private fun ekadashiText(idx: Int) = when (idx) {
        4 -> R.string.ekadashi_nirjala_d
        6 -> R.string.ekadashi_devshayani_d
        14 -> R.string.ekadashi_prabodhini_d
        16 -> R.string.ekadashi_mokshada_d
        else -> R.string.ekadashi_d
    }

    /** Named sankrantis (by sidereal sign entered); the rest use the generic text. */
    private val SANKRANTI = mapOf(
        0 to (R.string.fest_sankranti_mesha to R.string.fest_sankranti_mesha_d),
        3 to (R.string.fest_sankranti_karka to R.string.fest_sankranti_karka_d),
        9 to (R.string.fest_sankranti_makar to R.string.fest_sankranti_makar_d),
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
                for (r in RULES.filter { it.month == m.index && (it.region == null || it.region == e.convention) }) {
                    val window = e.tithiWindow(m, r.tithi)
                    var day = e.observedDay(window, r.kala)
                    if (r.key == "raksha_bandhan") {
                        // Udaya rule: if Purnima still runs ≥ 6 ghatis (2h24m) after the next sunrise, Rakhi moves there.
                        val next = day.plusDays(1)
                        val rise = e.sunTimes(next).first
                        if (window.second - rise >= 0.1) day = next
                    }
                    if (r.key == "mahalaya") day = e.aparahnaDay(window) // Sarva Pitru shraddha, by the shraddha rule
                    if (r.key == "diwali" && e.convention == Convention.MAHARASHTRA) day = e.lakshmiPujanSecondDay(window, day)
                    val moonrise = if (r.kala == Kala.MOONRISE) e.zdt(e.kalaJd(day, Kala.MOONRISE)) else null
                    add(Observance(r.key, Txt(r.name), day, r.kind, Txt(r.description), r.fasting, moonrise))
                    if (r.region == null) fixedKeys += r.tithi
                    if (r.key == "janmashtami" && e.convention == Convention.MAHARASHTRA) {
                        add(Observance("gopalkala", Txt(R.string.fest_gopalkala), day.plusDays(1), ObsKind.FESTIVAL, Txt(R.string.fest_gopalkala_d)))
                    }
                    if (r.key == "holika_dahan") {
                        add(Observance("holi", Txt(R.string.fest_holi), day.plusDays(1), ObsKind.FESTIVAL, Txt(R.string.fest_holi_d)))
                    }
                    if (r.key == "navratri") {
                        for (n in 2..7) add(Observance("navratri_day", Txt(R.string.fest_navratri_day, n), day.plusDays(n - 1L), ObsKind.VRAT,
                            Txt(R.string.fest_navratri_day_d, n, Term(R.array.navadurga, n - 1)), fasting = true))
                    }
                }
            }
            // Ekadashi (Shukla 11, Krishna 26)
            for ((t, shukla) in listOf(11 to true, 26 to false)) {
                val idx = ekadashiIndex(m, shukla)
                val (smarta, vaishnava) = e.ekadashiDays(m, t)
                val maha = e.convention == Convention.MAHARASHTRA
                val name = when {
                    maha && idx == 6 -> Txt(R.string.ekadashi_ashadhi, Term(R.array.ekadashi, idx))
                    maha && idx == 14 -> Txt(R.string.ekadashi_kartiki, Term(R.array.ekadashi, idx))
                    else -> Txt(R.string.ekadashi_named, Term(R.array.ekadashi, idx))
                }
                val text = if (maha && idx == 14) R.string.ekadashi_kartiki_d else ekadashiText(idx)
                if (smarta == vaishnava) {
                    add(Observance("ekadashi", name, smarta, ObsKind.EKADASHI, Txt(text), fasting = true, parana = e.parana(smarta)))
                } else {
                    add(Observance("ekadashi", Txt(R.string.ekadashi_smarta, name), smarta, ObsKind.EKADASHI, Txt(text), fasting = true,
                        parana = e.parana(smarta)))
                    add(Observance("ekadashi_bhagavat", Txt(R.string.ekadashi_bhagavat, name), vaishnava, ObsKind.EKADASHI,
                        Txt(R.string.ekadashi_bhagavat_d), fasting = true, parana = e.parana(vaishnava)))
                }
            }
            if (m.index == BHADRAPADA && !m.adhika) {
                // Pitru Paksha: each tithi's shraddha on the day it is current at aparahna; Bharani and Magha shraddha
                // on the days those nakshatras are.
                for (t in 15..29) {
                    val day = e.aparahnaDay(e.tithiWindow(m, t))
                    val name = if (t == 24) Txt(R.string.shraddha_avidhava) else Txt(R.string.shraddha_named, Names.tithiLoc(t))
                    add(Observance("shraddha_$t", name, day, ObsKind.MONTHLY, Txt(R.string.shraddha_d)))
                }
                val from = e.civilDate(e.tithiWindow(m, 15).first)
                val to = e.civilDate(m.endJd)
                for ((nak, label) in listOf(1 to R.string.shraddha_bharani, 9 to R.string.shraddha_magha)) {
                    val key = if (nak == 1) "shraddha_bharani" else "shraddha_magha"
                    generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }
                        .firstOrNull { e.nakshatraAt(e.kalaJd(it, Kala.APARAHNA)) == nak }
                        ?.let { add(Observance(key, Txt(label), it, ObsKind.MONTHLY, Txt(R.string.shraddha_d))) }
                }
                if (e.convention == Convention.MAHARASHTRA) {
                    // Jyeshtha Gauri: called on Anuradha, worshipped on Jyeshtha, sent off on Mula, each on its udaya day.
                    var from = m.startJd
                    for ((nak, key) in listOf(16 to "gauri_avahan", 17 to "gauri_pujan", 18 to "gauri_visarjan")) {
                        val w = e.nakshatraWindowAfter(nak, from)
                        val (name, text) = when (key) {
                            "gauri_avahan" -> R.string.fest_gauri_avahan to R.string.fest_gauri_avahan_d
                            "gauri_pujan" -> R.string.fest_gauri_pujan to R.string.fest_gauri_pujan_d
                            else -> R.string.fest_gauri_visarjan to R.string.fest_gauri_visarjan_d
                        }
                        add(Observance(key, Txt(name), e.observedDay(w, Kala.SUNRISE), ObsKind.FESTIVAL, Txt(text)))
                        from = w.first
                    }
                }
            }
            // Monthly vrats
            for (t in listOf(13, 28)) {
                val day = e.observedDay(e.tithiWindow(m, t), Kala.PRADOSH)
                val name = when (day.dayOfWeek) {
                    DayOfWeek.MONDAY -> R.string.fest_pradosh_soma; DayOfWeek.TUESDAY -> R.string.fest_pradosh_bhauma
                    DayOfWeek.SATURDAY -> R.string.fest_pradosh_shani; else -> R.string.fest_pradosh
                }
                add(Observance("pradosh", Txt(name), day, ObsKind.MONTHLY, Txt(R.string.fest_pradosh_d), fasting = true))
            }
            if (m.adhika || m.index != MAGHA) {
                val day = e.observedDay(e.tithiWindow(m, 29), Kala.NISHITA)
                add(Observance("masik_shivaratri", Txt(R.string.fest_masik_shivaratri), day, ObsKind.MONTHLY,
                    Txt(R.string.fest_masik_shivaratri_d), fasting = true))
            }
            run {
                // Sankashti: the day Krishna Chaturthi is current at moonrise (chandrodaya-vyapini); Angaraki on a Tuesday.
                val day = e.observedDay(e.tithiWindow(m, 19), Kala.MOONRISE)
                val angaraki = day.dayOfWeek == DayOfWeek.TUESDAY
                // In Ashwin it shares the day with Karva Chauth; both are listed, as the almanacs do.
                add(Observance("sankashti",
                    Txt(if (angaraki) R.string.fest_sankashti_angaraki else R.string.fest_sankashti), day, ObsKind.MONTHLY,
                    Txt(R.string.fest_sankashti_d), fasting = true, moonrise = e.zdt(e.kalaJd(day, Kala.MOONRISE))))
            }
            if (m.adhika || m.index != BHADRAPADA) {
                val day = e.observedDay(e.tithiWindow(m, 4), Kala.MADHYAHNA)
                add(Observance("vinayaka", Txt(R.string.fest_vinayaka), day, ObsKind.MONTHLY, Txt(R.string.fest_vinayaka_d)))
            }
            if (15 !in fixedKeys || m.adhika) {
                val day = e.observedDay(e.tithiWindow(m, 15), Kala.SUNRISE)
                add(Observance("purnima", Txt(R.string.fest_purnima), day, ObsKind.MONTHLY, Txt(R.string.fest_purnima_d), fasting = true))
            }
            if (30 !in fixedKeys || m.adhika) {
                val day = e.observedDay(e.tithiWindow(m, 30), Kala.SUNRISE)
                val name = when (day.dayOfWeek) {
                    DayOfWeek.MONDAY -> R.string.fest_amavasya_somvati; DayOfWeek.SATURDAY -> R.string.fest_amavasya_shani; else -> R.string.fest_amavasya
                }
                add(Observance("amavasya", Txt(name), day, ObsKind.MONTHLY, Txt(R.string.fest_amavasya_d)))
            }
        }

        // Weekday vrats of a month: Shravan Mondays (the amanta Shravan in Maharashtra, the purnimanta one elsewhere)
        // and, in Maharashtra, the Margashirsha Thursdays of the Mahalakshmi vrat.
        var d = from
        while (!d.isAfter(to)) {
            val dow = d.dayOfWeek
            if (dow == DayOfWeek.MONDAY || (dow == DayOfWeek.THURSDAY && e.convention == Convention.MAHARASHTRA)) {
                val rise = e.sunTimes(d).first
                val m = e.lunarMonthAt(rise)
                if (!m.adhika) {
                    val purnimanta = if (e.tithiAt(rise) > 15) (m.index + 1) % 12 else m.index
                    val monthHere = if (e.convention == Convention.MAHARASHTRA) m.index else purnimanta
                    if (dow == DayOfWeek.MONDAY && monthHere == SHRAVANA)
                        add(Observance("shravan_somvar", Txt(R.string.fest_shravan_somvar), d, ObsKind.VRAT, Txt(R.string.fest_shravan_somvar_d), fasting = true))
                    if (dow == DayOfWeek.THURSDAY && m.index == MARGASHIRSHA)
                        add(Observance("margashirsha_guruvar", Txt(R.string.fest_margashirsha_guruvar), d, ObsKind.VRAT, Txt(R.string.fest_margashirsha_guruvar_d)))
                }
            }
            d = d.plusDays(1)
        }
        if (e.convention == Convention.MAHARASHTRA) {
            add(Observance("shiv_jayanti", Txt(R.string.fest_shiv_jayanti), LocalDate.of(year, 2, 19), ObsKind.FESTIVAL, Txt(R.string.fest_shiv_jayanti_d)))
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
                val (nm, text) = SANKRANTI[s]?.let { (n, d) -> Txt(n) to Txt(d) }
                    ?: (Txt(R.string.fest_sankranti, Names.rashiLoc(s)) to Txt(R.string.fest_sankranti_d, Names.rashiLoc(s), Term(R.array.rashi_western, s)))
                add(Observance("sankranti_$s", nm, day, ObsKind.SANKRANTI, text))
                if (s == 9) add(Observance("lohri", Txt(R.string.fest_lohri), day.minusDays(1), ObsKind.FESTIVAL, Txt(R.string.fest_lohri_d)))
                sign = s
            }
            jd = next
        }
        return out.sortedWith(compareBy({ it.date }, { it.kind.ordinal }))
    }
}
