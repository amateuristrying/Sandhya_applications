package com.sandhya.app

import com.sandhya.app.astro.Astro
import com.sandhya.app.astro.Eclipse
import com.sandhya.app.astro.EclipseKind
import com.sandhya.app.astro.Eclipses
import com.sandhya.app.astro.PLACES
import com.sandhya.app.astro.Visibility
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * Eclipses checked against NASA's decade tables (eclipse.gsfc.nasa.gov LEdecade2021, SEdecade2021/2031; Eclipse
 * Predictions by Fred Espenak, NASA's GSFC) and timeanddate.com's local circumstances for Mumbai and Bengaluru.
 */
class EclipseTest {
    private val ist = ZoneId.of("Asia/Kolkata")
    private val mumbai = PLACES.first { it.id == "mumbai" }
    private val bengaluru = PLACES.first { it.id == "bengaluru" }
    private fun jd(y: Int) = Astro.jd(LocalDateTime.of(y, 1, 1, 0, 0).toInstant(ZoneOffset.UTC))
    private fun local(jd: Double) = Astro.instant(jd).atZone(ist).toLocalDateTime()
    private fun eclipses(p: com.sandhya.app.astro.Place) = Eclipses.between(jd(2027), jd(2032), p.lat, p.lon)

    private val misses = mutableListOf<String>()
    private fun near(what: String, got: LocalDateTime, want: String, minutes: Long = 2) {
        val w = LocalDateTime.parse(want)
        if (kotlin.math.abs(Duration.between(w, got).seconds) > minutes * 60) misses += "$what: want $w, got ${got.withNano(0)}"
    }
    private fun verdict() = assertTrue(misses.joinToString("\n", prefix = "\n"), misses.isEmpty())

    /** NASA: greatest eclipse (TD, less ΔT ≈ 71 s), umbral magnitude, partial and total durations, 2027–2031. */
    @Test fun lunarAgainstNasa() {
        data class Ref(val tdGreatest: String, val mag: Double, val partialMin: Int, val totalMin: Int)
        val refs = listOf(
            Ref("2028-01-12T04:14:13", 0.066, 56, 0), Ref("2028-07-06T18:20:57", 0.389, 141, 0),
            Ref("2028-12-31T16:53:15", 1.246, 209, 71), Ref("2029-06-26T03:23:22", 1.844, 220, 102),
            Ref("2029-12-20T22:43:12", 1.117, 213, 54), Ref("2030-06-15T18:34:34", 0.502, 144, 0),
        )
        val got = eclipses(mumbai).filter { it.lunar }
        if (got.size != refs.size) misses += "lunar count: want ${refs.size}, got ${got.size} (${got.map { local(it.max).toLocalDate() }})"
        for ((r, e) in refs.zip(got)) {
            val ut = LocalDateTime.parse(r.tdGreatest).minusSeconds(71)
            val gotUt = Astro.instant(e.max).atZone(ZoneOffset.UTC).toLocalDateTime()
            if (kotlin.math.abs(Duration.between(ut, gotUt).seconds) > 120) misses += "${r.tdGreatest} greatest: want $ut UT, got $gotUt"
            if (kotlin.math.abs(e.magnitude - r.mag) > 0.01) misses += "${r.tdGreatest} magnitude: want ${r.mag}, got ${"%.3f".format(e.magnitude)}"
            val partial = ((e.end - e.begin) * 1440).toInt()
            if (kotlin.math.abs(partial - r.partialMin) > 3) misses += "${r.tdGreatest} partial: want ${r.partialMin} min, got $partial"
            val total = e.innerBegin?.let { ((e.innerEnd!! - it) * 1440).toInt() } ?: 0
            if (kotlin.math.abs(total - r.totalMin) > 3) misses += "${r.tdGreatest} total: want ${r.totalMin} min, got $total"
        }
        verdict()
    }

    /** timeanddate, Mumbai: 31 Dec 2028 total lunar eclipse, fully visible; Jan 2028 and Jun 2029 not visible. */
    @Test fun lunarInMumbai() {
        val all = eclipses(mumbai).filter { it.lunar }
        val e = all.first { local(it.max).toLocalDate().toString() == "2028-12-31" }
        near("partial begins", local(e.begin), "2028-12-31T20:37")
        near("total begins", local(e.innerBegin!!), "2028-12-31T21:46")
        near("maximum", local(e.max), "2028-12-31T22:22")
        near("total ends", local(e.innerEnd!!), "2028-12-31T22:57")
        near("partial ends", local(e.end), "2029-01-01T00:06")
        if (e.visibility != Visibility.FULL) misses += "2028-12-31 visibility ${e.visibility}"
        val visible = all.filter { it.visibility != Visibility.NONE }.map { local(it.max).toLocalDate().toString() }
        // timeanddate lists the partial and total lunar eclipses seen from Mumbai as 6-7 Jul 2028, 31 Dec 2028, 20 Dec 2029, 15-16 Jun 2030.
        if (visible != listOf("2028-07-06", "2028-12-31", "2029-12-21", "2030-06-16")) misses += "visible lunar eclipses: $visible"
        verdict()
    }

    /** timeanddate: the only solar eclipses seen from Mumbai in 2027–2031 are 2 Aug 2027 and 21 May 2031, both partial. */
    @Test fun solarInMumbaiAndBengaluru() {
        val solar = eclipses(mumbai).filter { !it.lunar }
        if (solar.map { local(it.max).toLocalDate().toString() } != listOf("2027-08-02", "2031-05-21")) misses += "Mumbai solar: ${solar.map { local(it.max) }}"
        fun check(e: Eclipse?, label: String, b: String, m: String, mag: Double, end: String) {
            if (e == null) { misses += "$label missing"; return }
            near("$label begins", local(e.begin), b); near("$label maximum", local(e.max), m); near("$label ends", local(e.end), end)
            if (kotlin.math.abs(e.magnitude - mag) > 0.01) misses += "$label magnitude: want $mag, got ${"%.3f".format(e.magnitude)}"
            if (e.kind != EclipseKind.SOLAR_PARTIAL) misses += "$label kind ${e.kind}"
        }
        check(solar.firstOrNull { local(it.max).year == 2027 }, "Mumbai 2027", "2027-08-02T15:47", "2027-08-02T16:41", 0.432, "2027-08-02T17:31")
        check(solar.firstOrNull { local(it.max).year == 2031 }, "Mumbai 2031", "2031-05-21T11:03", "2031-05-21T12:55", 0.688, "2031-05-21T14:47")
        check(eclipses(bengaluru).firstOrNull { !it.lunar && local(it.max).year == 2031 }, "Bengaluru 2031",
            "2031-05-21T11:05", "2031-05-21T13:09", 0.883, "2031-05-21T15:04")
        verdict()
    }
}
