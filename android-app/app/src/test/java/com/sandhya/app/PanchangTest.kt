package com.sandhya.app

import com.sandhya.app.astro.Names
import com.sandhya.app.astro.PLACES
import com.sandhya.app.astro.PanchangEngine
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class PanchangTest {
    private val engine = PanchangEngine(PLACES.first { it.id == "ujjain" })

    @Test fun printYear() {
        val f = DateTimeFormatter.ofPattern("EEE dd MMM")
        engine.observancesForYear(2026).filter { it.kind.name != "MONTHLY" }.forEach {
            println("${it.date.format(f)}  ${it.kind}  ${it.name}")
        }
        val d = engine.day(LocalDate.of(2026, 6, 10))
        println("Jun 10 2026: ${d.headline} ends ${d.tithiEnds} · ${Names.NAKSHATRA[d.nakshatra]} ends ${d.nakshatraEnds} · ${Names.YOGA[d.yoga]} · ${d.karana} · ${d.month.name} · rise ${d.sunrise.toLocalTime()} set ${d.sunset.toLocalTime()}")
        val t = engine.day(LocalDate.of(2026, 12, 4))
        println("Dec 4 2026: ${t.headline} · ${t.month.name} / ${t.purnimantaMonthName} · VS ${t.vikramSamvat} · ${Names.NAKSHATRA[t.nakshatra]}")
    }

    /** Reference dates from published 2026 panchangs; ±1 day allowed for regional/kala differences. */
    @Test fun knownFestivals2026() {
        val expected = mapOf(
            "sankranti_9" to "2026-01-14", "vasant_panchami" to "2026-01-23", "maha_shivaratri" to "2026-02-15",
            "holi" to "2026-03-04", "nava_varsha" to "2026-03-19", "ram_navami" to "2026-03-26",
            "raksha_bandhan" to "2026-08-28", "janmashtami" to "2026-09-04", "ganesh_chaturthi" to "2026-09-14",
            "navratri" to "2026-10-11", "dussehra" to "2026-10-20", "karva_chauth" to "2026-10-29",
            "diwali" to "2026-11-08", "bhai_dooj" to "2026-11-11", "guru_purnima" to "2026-07-29",
        )
        val all = engine.observancesForYear(2026)
        val misses = expected.mapNotNull { (k, v) ->
            val got = all.firstOrNull { it.key == k }?.date
            val want = LocalDate.parse(v)
            if (got == null || kotlin.math.abs(got.toEpochDay() - want.toEpochDay()) > 1) "$k: want $want got $got" else null
        }
        println("misses: $misses")
        assertTrue(misses.joinToString(), misses.isEmpty())
    }

    @Test fun june10ValidationFromReactApp() {
        val d = engine.day(LocalDate.of(2026, 6, 10))
        assertTrue(d.headline, d.headline == "Krishna Dashami")
        assertTrue(Names.NAKSHATRA[d.nakshatra], Names.NAKSHATRA[d.nakshatra] == "Uttara Bhadrapada")
        assertTrue(Names.YOGA[d.yoga], Names.YOGA[d.yoga] == "Ayushman")
    }
}
