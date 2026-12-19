package com.sandhya.app

import com.sandhya.app.astro.Festivals
import com.sandhya.app.astro.OfficialHolidays
import com.sandhya.app.astro.PLACES
import com.sandhya.app.astro.PanchangEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Holidays, other faiths' dates and eclipse cards. References: DoP&T O.M. 12/2/2023-JCA of 16 July 2026 (2027
 * gazetted and restricted lists), the CGEWCC Mumbai list for 2027, and reported Indian dates for 2025–2026.
 */
class BundledCalendarTest {
    private fun engine(id: String) = PanchangEngine(PLACES.first { it.id == id })
    private val delhi = engine("delhi")
    private val mumbai = engine("mumbai")
    private fun date(e: PanchangEngine, key: String, year: Int) = e.observancesForYear(year).filter { it.key == key }.map { it.date.toString() }

    private val misses = mutableListOf<String>()
    private fun expect(what: String, want: Any?, got: Any?) { if (want != got) misses += "$what: want $want, got $got" }
    private fun verdict() = assertTrue(misses.joinToString("\n", prefix = "\n"), misses.isEmpty())

    @Test fun christianAndParsi() {
        expect("Easter 2025", LocalDate.of(2025, 4, 20), Festivals.easter(2025))
        expect("Easter 2026", LocalDate.of(2026, 4, 5), Festivals.easter(2026))
        expect("Good Friday 2027 (DoPT)", listOf("2027-03-26"), date(delhi, "good_friday", 2027))
        expect("Easter 2027 (DoPT restricted)", listOf("2027-03-28"), date(delhi, "easter", 2027))
        expect("Navroz 2027 (DoPT restricted)", listOf("2027-08-15"), date(delhi, "navroz", 2027))
        expect("Navroz 2024", LocalDate.of(2024, 8, 15), Festivals.navroz(2024))
        verdict()
    }

    /** India's sighted dates in 2025 and Eid 2026; 2027 takes the published dates. */
    @Test fun islamic() {
        for ((k, want) in mapOf("ramzan" to "2025-03-02", "id_ul_fitr" to "2025-03-31", "bakrid" to "2025-06-07",
            "muharram" to "2025-07-06", "milad" to "2025-09-05")) expect("$k 2025", listOf(want), date(delhi, k, 2025))
        expect("Eid 2026", listOf("2026-03-21"), date(delhi, "id_ul_fitr", 2026))
        for ((k, want) in mapOf("id_ul_fitr" to "2027-03-10", "bakrid" to "2027-05-17", "muharram" to "2027-06-16", "milad" to "2027-08-15")) {
            expect("$k 2027 Delhi", listOf(want), date(delhi, k, 2027))
            expect("$k 2027 Mumbai", listOf(want), date(mumbai, k, 2027))
        }
        verdict()
    }

    @Test fun holidays() {
        val d27 = delhi.holidaysForYear(2027)
        expect("Delhi 2027 count", 17, d27.size)
        assertTrue(d27.all { it.official })
        expect("Mumbai 2027 has Gudi Padwa", true, mumbai.holidaysForYear(2027).any { it.key == "nava_varsha" && it.date == LocalDate.of(2027, 4, 7) })
        expect("Mumbai Diwali 2027 marked on the day sheet", true, mumbai.day(LocalDate.of(2027, 10, 29)).holidays.isNotEmpty())
        expect("London has no Indian holidays", 0, engine("london").holidaysForYear(2027).size)
        val d28 = delhi.holidaysForYear(2028)
        expect("Delhi 2028 projected count", 17, d28.size)
        assertTrue(d28.none { it.official })
        verdict()
    }

    /** How well Sandhya's own dates would have predicted the published 2027 list (printed; Hindu dates asserted). */
    @Test fun projectionAgainstPublished2027() {
        val projected = OfficialHolidays.projected(delhi, 2027).associate { it.key to it.date }
        val published = OfficialHolidays.PUBLISHED.getValue(OfficialHolidays.ListId.DELHI to 2027)
        val off = published.filter { (k, d) -> projected[k] != d }.map { (k, d) -> "$k published $d, projected ${projected[k]}" }
        println("2027 Delhi list: ${published.size - off.size}/${published.size} projected right; differences: $off")
        for (k in listOf("holi", "ram_navami", "mahavir_jayanti", "buddha_purnima", "janmashtami", "dussehra", "diwali", "guru_nanak", "good_friday"))
            expect("projected $k", published[k], projected[k])
        verdict()
    }

    /** Eclipse cards fall on the Hindu day (sunrise to sunrise) the eclipse begins in. */
    @Test fun eclipseCards() {
        val all = (2027..2031).flatMap { y -> mumbai.observancesForYear(y).filter { it.key.startsWith("eclipse") } }
        expect("Mumbai eclipse cards", listOf("2027-08-02", "2028-01-12", "2028-07-06", "2028-12-31", "2029-06-26", "2029-12-20", "2030-06-15", "2031-05-21"),
            all.map { it.date.toString() })
        val dec2028 = all.first { it.date.toString() == "2028-12-31" }.eclipse!!
        expect("sutak 31 Dec 2028", "11:37", dec2028.sutak!!.toLocalTime().toString().take(5))
        expect("no sutak when not visible", null, all.first { it.date.toString() == "2028-01-12" }.eclipse!!.sutak)
        verdict()
    }

    /** Holi after a Bhadra-bound Holika Dahan (DoPT: Holi 4 Mar 2026, 23 Mar 2027) and on the usual day otherwise. */
    @Test fun holi() {
        expect("Holi", listOf("2025-03-14", "2026-03-04", "2027-03-23", "2028-03-11"), (2025..2028).flatMap { date(delhi, "holi", it) })
        expect("Holika Dahan 2027 (DoPT restricted)", listOf("2027-03-22"), date(delhi, "holika_dahan", 2027))
        expect("Guru Nanak Jayanti", listOf("2025-11-05", "2026-11-24", "2027-11-14"), (2025..2027).flatMap { date(delhi, "guru_nanak", it) })
        expect("Janmashtami 2027 Smarta / Vaishnava (Maharashtra list)", listOf("2027-08-24", "2027-08-25"),
            date(mumbai, "janmashtami", 2027) + date(mumbai, "janmashtami_bhagavat", 2027))
        verdict()
    }

    @Test fun civicDaysOnlyInIndia() {
        assertEquals(emptyList<String>(), date(engine("london"), "republic_day", 2027))
        assertEquals(listOf("2027-12-25"), date(engine("london"), "christmas", 2027))
    }
}
