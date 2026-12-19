package com.sandhya.app

import com.sandhya.app.astro.PLACES
import com.sandhya.app.astro.PanchangEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

/**
 * Moonrise and Sankashti Chaturthi.
 *
 * Moonrise is the upper limb on the horizon with refraction, and matches timeanddate.com to the minute. The
 * almanacs each use their own definition: Kalnirnay's 2026 Mumbai times run 1–3 minutes earlier than ours and
 * Drik Panchang's 3–4 minutes later, so their times are checked only loosely and their days exactly.
 */
class MoonriseTest {
    private val mumbai = PLACES.first { it.id == "mumbai" }
    private val delhi = PLACES.first { it.id == "delhi" }

    /** timeanddate.com/moon/india/{mumbai,new-delhi}, January and October 2026. */
    @Test fun moonriseMatchesTimeanddate() {
        val refs = listOf(
            Triple(mumbai, "2026-01-05", "20:24" to "08:54"), Triple(mumbai, "2026-01-06", "21:24" to "09:39"),
            Triple(mumbai, "2026-01-07", "22:19" to "10:18"), Triple(mumbai, "2026-10-28", "19:54" to "08:41"),
            Triple(mumbai, "2026-10-29", "20:56" to "09:49"), Triple(mumbai, "2026-10-30", "22:02" to "10:54"),
            Triple(delhi, "2026-01-05", "19:50" to "08:54"), Triple(delhi, "2026-01-06", "20:55" to "09:34"),
            Triple(delhi, "2026-01-07", "21:55" to "10:07"), Triple(delhi, "2026-10-28", "19:11" to "08:46"),
            Triple(delhi, "2026-10-29", "20:12" to "09:56"), Triple(delhi, "2026-10-30", "21:18" to "11:01"),
        )
        val misses = mutableListOf<String>()
        for ((place, date, times) in refs) {
            val d = PanchangEngine(place).day(LocalDate.parse(date))
            for ((label, want, got) in listOf(Triple("rise", times.first, d.moonrise), Triple("set", times.second, d.moonset))) {
                val diff = Duration.between(LocalDate.parse(date).atTime(LocalTime.parse(want)), got!!.toLocalDateTime()).seconds
                if (kotlin.math.abs(diff) > 60) misses += "${place.id} $date moon$label want $want got ${got.toLocalTime()}"
            }
        }
        assertTrue(misses.joinToString("\n", prefix = "\n"), misses.isEmpty())
    }

    /** timeanddate: 9 Jan 2026 has no moonrise in Mumbai and 25 Jan no moonset. */
    @Test fun daysWithoutMoonriseOrMoonset() {
        val e = PanchangEngine(mumbai)
        val days = (1..31).map { e.day(LocalDate.of(2026, 1, it)) }
        assertEquals(listOf(9), days.filter { it.moonrise == null }.map { it.date.dayOfMonth })
        assertEquals(listOf(25), days.filter { it.moonset == null }.map { it.date.dayOfMonth })
    }

    private fun sankashtiDays(place: com.sandhya.app.astro.Place, year: Int) =
        PanchangEngine(place).observancesForYear(year).filter { it.key == "sankashti" }

    /**
     * Sankashti days, exact, from Kalnirnay's 2026 list (kalnirnay.com/sankashta-chaturthi-moonrise-timings) and
     * Drik Panchang's lists for Mumbai (drikpanchang.com/vrats/sankashti-chaturthi-dates.html?geoname-id=1275339).
     * 2027-02, 2028-01, 2028-05, 2030-04, 2031-05 and 2031-08 are months where Chaturthi misses moonrise on both days.
     */
    @Test fun sankashtiDaysMumbai() {
        val want = mapOf(
            2026 to "01-06 02-05 03-06 04-05 05-05 06-03 07-03 08-02 08-31 09-29 10-29 11-27 12-26",
            2027 to "01-25 02-24 03-25 04-24 05-23 06-22 07-22 08-20 09-19 10-18 11-17 12-16",
            2028 to "01-15 02-13 03-13 04-12 05-12 06-10 07-10 08-08 09-07 10-07 11-05 12-05",
            2030 to "01-22 02-21 03-22 04-21 05-20 06-18 07-18 08-16 09-15 10-15 11-13 12-13",
            2031 to "01-12 02-10 03-12 04-10 05-10 06-08 07-07 08-06 09-04 10-04 11-02 12-02",
        )
        val misses = want.mapNotNull { (y, days) ->
            val w = days.split(" ").map { "$y-$it" }
            val got = sankashtiDays(mumbai, y).map { it.date.toString() }
            if (got != w) "$y: want $w\n       got $got" else null
        }
        assertTrue(misses.joinToString("\n", prefix = "\n"), misses.isEmpty())
    }

    /** Kalnirnay's printed Mumbai and Pune moonrise for each 2026 Sankashti: ours is 0–4 minutes later. */
    @Test fun sankashtiMoonriseNearKalnirnay() {
        val kalnirnay = mapOf(
            "mumbai" to "21:22 21:48 21:19 21:47 22:19 21:52 21:52 21:37 20:51 20:14 20:53 20:51 20:45",
            "pune" to "21:17 21:43 21:14 21:42 22:14 21:46 21:47 21:33 20:47 20:10 20:50 20:48 20:42",
        )
        for ((city, times) in kalnirnay) {
            val got = sankashtiDays(PLACES.first { it.id == city }, 2026)
            times.split(" ").zip(got).forEach { (t, o) ->
                val diff = Duration.between(o.date.atTime(LocalTime.parse(t)), o.moonrise!!.toLocalDateTime()).seconds
                assertTrue("$city ${o.date}: Kalnirnay $t, ours ${o.moonrise.toLocalTime()}", diff in 0..240)
            }
        }
    }

    @Test fun angarakiIsTuesday() {
        val e = PanchangEngine(mumbai)
        val tuesdays = e.observancesForYear(2026).filter { it.key == "sankashti" && it.date.dayOfWeek.value == 2 }.map { it.date.toString() }
        assertTrue(tuesdays.toString(), tuesdays == listOf("2026-01-06", "2026-05-05", "2026-09-29"))
    }

    /** Years 2027–2031: Sankashti days where Chaturthi starts or ends within 30 minutes of moonrise, for a hand check. */
    @Test fun closeCalls() {
        val e = PanchangEngine(mumbai)
        println("Sankashti, Mumbai, 2027–2031: days where Chaturthi starts or ends within 30 min of moonrise")
        for (y in 2027..2031) for (o in e.observancesForYear(y).filter { it.key == "sankashti" }) {
            val rise = o.moonrise!!
            val d = e.day(o.date)
            val month = e.lunarMonthAt(com.sandhya.app.astro.Astro.jd(rise.toInstant()))
            val (s, end) = e.tithiWindow(month, 19)
            val toStart = Duration.between(e.zdt(s), rise).toMinutes()
            val toEnd = Duration.between(rise, e.zdt(end)).toMinutes()
            if (toStart < 30 || toEnd < 30) println("  ${o.date} ${o.date.dayOfWeek} moonrise ${rise.toLocalTime().withNano(0)}; Chaturthi ${e.zdt(s).toLocalDateTime().withNano(0)} → ${e.zdt(end).toLocalDateTime().withNano(0)}")
            check(d.date == o.date)
        }
    }
}
