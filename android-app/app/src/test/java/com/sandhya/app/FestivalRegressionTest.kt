package com.sandhya.app

import com.sandhya.app.astro.Astro
import com.sandhya.app.astro.Convention
import com.sandhya.app.astro.PLACES
import com.sandhya.app.astro.PanchangEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Festival dates checked against published almanacs, exact to the day. Each case names its source so a
 * failure can be checked by hand. Add a case whenever a printed panchang and Sandhya disagree.
 */
class FestivalRegressionTest {
    private val mumbai = PLACES.first { it.id == "mumbai" }
    private val delhi = PLACES.first { it.id == "delhi" }

    private fun date(place: String, convention: Convention?, key: String, year: Int): LocalDate? {
        val p = PLACES.first { it.id == place }
        val e = if (convention == null) PanchangEngine(p) else PanchangEngine(p, convention)
        return e.observancesForYear(year).firstOrNull { it.key == key }?.date
    }

    private data class Case(val place: String, val convention: Convention?, val key: String, val want: String, val source: String)

    private val cases = listOf(
        // Lakshmi Pujan: the Marathi almanacs and the national drik panchangs split in 2024 and 2025.
        Case("mumbai", null, "diwali", "2024-11-01", "Date Panchang / Kalnirnay 2024 (datepanchang.com/blog/diwali2024)"),
        Case("mumbai", null, "diwali", "2025-10-21", "Date Panchang / Kalnirnay / Soman 2025 (datepanchang.com/blog/diwali2025)"),
        Case("pune", null, "diwali", "2025-10-21", "Date Panchang 2025"),
        Case("mumbai", null, "diwali", "2013-11-03", "Date Panchang's own precedent for the second day (diwali2024 post)"),
        // 2022: Amavasya ended on 25 Oct well short of 3½ prahar, and every almanac kept 24 Oct (solar eclipse on the 25th).
        Case("mumbai", null, "diwali", "2022-10-24", "Marathi almanacs and Drik 2022"),
        Case("mumbai", Convention.ALL_INDIA, "diwali", "2024-10-31", "Drik Panchang 2024"),
        Case("mumbai", Convention.ALL_INDIA, "diwali", "2025-10-20", "Drik Panchang 2025"),
        Case("delhi", null, "diwali", "2024-10-31", "Drik Panchang 2024, New Delhi"),
        Case("delhi", null, "diwali", "2025-10-20", "Drik Panchang 2025, New Delhi"),
        Case("delhi", null, "diwali", "2026-11-08", "Drik Panchang 2026"),
        Case("delhi", null, "diwali", "2027-10-29", "DoPT holiday list 2027 (memo of 16 Jul 2026)"),
        // The neighbouring Diwali days follow their own rules and must not move with Lakshmi Pujan.
        Case("mumbai", null, "narak_chaturdashi", "2025-10-20", "Date Panchang 2025"),
        Case("mumbai", null, "govardhan", "2025-10-22", "Date Panchang 2025 (Bali Pratipada)"),
        Case("mumbai", null, "bhai_dooj", "2025-10-23", "Date Panchang 2025 (Bhaubeej)"),
        // Ganesh Chaturthi by the madhyahna rule; 2023 was a close call (Chaturthi began 12:39).
        Case("mumbai", null, "ganesh_chaturthi", "2023-09-19", "Marathi almanacs and Drik 2023"),
        Case("mumbai", null, "ganesh_chaturthi", "2026-09-14", "Drik Panchang 2026"),
        Case("delhi", null, "ganesh_chaturthi", "2023-09-19", "Drik Panchang 2023, New Delhi"),
    )

    @Test fun publishedDates() {
        val misses = cases.mapNotNull { c ->
            val got = date(c.place, c.convention, c.key, LocalDate.parse(c.want).year)
            if (got.toString() != c.want) "${c.key} ${c.place} ${c.convention ?: "default"}: want ${c.want}, got $got (${c.source})" else null
        }
        assertTrue(misses.joinToString("\n", prefix = "\n"), misses.isEmpty())
    }

    @Test fun conventionFollowsTheCity() {
        assertEquals(Convention.MAHARASHTRA, Convention.forPlace(mumbai))
        assertEquals(Convention.MAHARASHTRA, Convention.forPlace(PLACES.first { it.id == "pune" }))
        assertEquals(Convention.ALL_INDIA, Convention.forPlace(delhi))
    }

    /**
     * Every year from 2013 in which the two traditions give different Lakshmi Pujan days, with how close the
     * call was. Years near the 3½-prahar line need a look at a printed Marathi almanac before release.
     */
    @Test fun lakshmiPujanSplitYears() {
        val f = DateTimeFormatter.ofPattern("EEE dd MMM yyyy")
        val maha = PanchangEngine(mumbai, Convention.MAHARASHTRA)
        val india = PanchangEngine(mumbai, Convention.ALL_INDIA)
        println("Lakshmi Pujan, Mumbai: years where the Maharashtra and all-India rules differ")
        for (y in 2013..2031) {
            val a = maha.observancesForYear(y).first { it.key == "diwali" }.date
            val b = india.observancesForYear(y).first { it.key == "diwali" }.date
            val second = maha.day(b.plusDays(1))
            val month = maha.lunarMonthAt(Astro.jd(maha.day(b).sunset.toInstant()))
            val amaEnd = maha.zdt(maha.tithiWindow(month, 30).second)
            val set = second.sunset.toLocalTime()
            val mark = if (a != b) "SPLIT" else "     "
            println("  $y $mark Maharashtra ${a.format(f)} · all-India ${b.format(f)} · Amavasya ends ${amaEnd.toLocalDate().format(f)} ${amaEnd.toLocalTime().withNano(0)}; 3½ prahar on the next day is ${second.sunrise.plus(java.time.Duration.between(second.sunrise, second.sunset).multipliedBy(7).dividedBy(8)).toLocalTime().withNano(0)}, sunset ${set.withNano(0)}")
        }
    }

    /** Writes the 2027–2031 festival table for Mumbai and New Delhi to build/festivals-2027-2031.tsv for review. */
    @Test fun dumpFiveYears() {
        val out = File("build/festivals-2027-2031.tsv")
        out.parentFile.mkdirs()
        out.bufferedWriter().use { w ->
            w.write("place\tconvention\tdate\tweekday\tkind\tkey\n")
            for (p in listOf(mumbai, delhi)) {
                val e = PanchangEngine(p)
                for (y in 2027..2031) e.observancesForYear(y).forEach {
                    w.write("${p.id}\t${e.convention}\t${it.date}\t${it.date.dayOfWeek.toString().take(3)}\t${it.kind}\t${it.key}\n")
                }
            }
        }
        println("wrote ${out.absolutePath} (${out.readLines().size - 1} rows)")
    }
}
