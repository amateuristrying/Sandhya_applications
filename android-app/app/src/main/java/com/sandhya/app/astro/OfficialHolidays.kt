package com.sandhya.app.astro

import androidx.annotation.StringRes
import com.sandhya.app.R
import com.sandhya.app.l10n.Txt
import java.time.LocalDate
import java.time.MonthDay

/**
 * Public holidays for central government offices, the only dates in Sandhya that are decided by people rather than
 * computed. Each list is copied from the government's published order; years with no order yet are projected from
 * Sandhya's own festival dates and shown as "expected". Sandhya has no internet access, so this table is refreshed
 * in a yearly release once the next year's orders are out (see docs/yearly-update.md).
 */
object OfficialHolidays {
    /** Bumped with every change to the published lists below. */
    const val VERSION = "2027.1"

    enum class ListId { DELHI, MAHARASHTRA }

    /** Delhi's list for cities in India, the Mumbai committee's list for cities in Maharashtra, none elsewhere. */
    fun listFor(place: Place): ListId? = when {
        place.zone != "Asia/Kolkata" -> null
        place.region == "Maharashtra" -> ListId.MAHARASHTRA
        else -> ListId.DELHI
    }

    /** Holiday key → name. Keys are also the observance keys their projected dates come from. */
    val NAMES: Map<String, Int> = mapOf(
        "republic_day" to R.string.fest_republic_day, "id_ul_fitr" to R.string.fest_id_ul_fitr, "holi" to R.string.fest_holi,
        "good_friday" to R.string.fest_good_friday, "ram_navami" to R.string.fest_ram_navami, "nava_varsha" to R.string.fest_gudi_padwa,
        "mahavir_jayanti" to R.string.fest_mahavir_jayanti, "bakrid" to R.string.fest_bakrid, "buddha_purnima" to R.string.fest_buddha_purnima,
        "muharram" to R.string.fest_muharram, "independence_day" to R.string.fest_independence_day, "milad" to R.string.fest_milad,
        "janmashtami" to R.string.fest_janmashtami, "gandhi_jayanti" to R.string.fest_gandhi_jayanti, "dussehra" to R.string.fest_dussehra,
        "diwali" to R.string.fest_diwali, "guru_nanak" to R.string.fest_guru_nanak, "christmas" to R.string.fest_christmas,
    )

    private val FIXED = mapOf(
        "republic_day" to MonthDay.of(1, 26), "independence_day" to MonthDay.of(8, 15),
        "gandhi_jayanti" to MonthDay.of(10, 2), "christmas" to MonthDay.of(12, 25),
    )

    /** The holidays each list carries every year (the 14 compulsory ones plus the committee's three choices). */
    private val KEYS = mapOf(
        ListId.DELHI to listOf("republic_day", "id_ul_fitr", "holi", "good_friday", "ram_navami", "mahavir_jayanti", "bakrid",
            "buddha_purnima", "muharram", "independence_day", "milad", "janmashtami", "gandhi_jayanti", "dussehra", "diwali",
            "guru_nanak", "christmas"),
        ListId.MAHARASHTRA to listOf("republic_day", "id_ul_fitr", "holi", "good_friday", "nava_varsha", "mahavir_jayanti", "bakrid",
            "buddha_purnima", "muharram", "independence_day", "milad", "janmashtami", "gandhi_jayanti", "dussehra", "diwali",
            "guru_nanak", "christmas"),
    )

    private fun list(year: Int, text: String) =
        text.trim().split(Regex("\\s*,\\s*")).map { it.split(" ") }.associate { (k, md) -> k to LocalDate.parse("$year-$md") }

    /**
     * Published lists.
     *  - DELHI 2027: DoP&T O.M. No. 12/2/2023-JCA of 16 July 2026, Annexure I (gazetted holidays, Delhi/New Delhi).
     *  - MAHARASHTRA 2027: Central Government Employees Welfare Coordination Committee, Mumbai, list for central
     *    government offices in Maharashtra under that O.M.; the Islamic dates may change with the moon.
     */
    val PUBLISHED: Map<Pair<ListId, Int>, Map<String, LocalDate>> = mapOf(
        (ListId.DELHI to 2027) to list(2027, """
            republic_day 01-26, id_ul_fitr 03-10, holi 03-23, good_friday 03-26, ram_navami 04-15, mahavir_jayanti 04-19,
            bakrid 05-17, buddha_purnima 05-20, muharram 06-16, independence_day 08-15, milad 08-15, janmashtami 08-25,
            gandhi_jayanti 10-02, dussehra 10-09, diwali 10-29, guru_nanak 11-14, christmas 12-25"""),
        (ListId.MAHARASHTRA to 2027) to list(2027, """
            republic_day 01-26, id_ul_fitr 03-10, holi 03-23, good_friday 03-26, nava_varsha 04-07, mahavir_jayanti 04-19,
            bakrid 05-17, buddha_purnima 05-20, muharram 06-16, independence_day 08-15, milad 08-15, janmashtami 08-25,
            gandhi_jayanti 10-02, dussehra 10-09, diwali 10-29, guru_nanak 11-14, christmas 12-25"""),
    )

    /** The published date for a holiday, if the city's list for that year is out. */
    fun published(place: Place, key: String, year: Int): LocalDate? = listFor(place)?.let { PUBLISHED[it to year]?.get(key) }

    fun forYear(e: PanchangEngine, year: Int): List<Holiday> {
        val id = listFor(e.place) ?: return emptyList()
        PUBLISHED[id to year]?.let { published ->
            return published.map { (k, d) -> Holiday(k, Txt(NAMES.getValue(k)), d, official = true) }.sortedBy { it.date }
        }
        return projected(e, year)
    }

    /** The city's list for [year] as Sandhya's own dates predict it, ignoring any published order. */
    fun projected(e: PanchangEngine, year: Int): List<Holiday> {
        val id = listFor(e.place) ?: return emptyList()
        val observed = e.observancesForYear(year)
        return KEYS.getValue(id).mapNotNull { k ->
            // The government lists the Vaishnava Janmashtami when the two traditions differ.
            val source = if (k == "janmashtami" && observed.any { it.key == "janmashtami_bhagavat" }) "janmashtami_bhagavat" else k
            val date = FIXED[k]?.atYear(year) ?: observed.firstOrNull { it.key == source }?.date ?: return@mapNotNull null
            Holiday(k, Txt(nameOf(k)), date, official = false)
        }.sortedBy { it.date }
    }

    @StringRes private fun nameOf(key: String): Int = NAMES.getValue(key)
}
