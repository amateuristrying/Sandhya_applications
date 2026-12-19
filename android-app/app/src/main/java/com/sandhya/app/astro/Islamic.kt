package com.sandhya.app.astro

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos

/**
 * Expected Islamic dates. A month begins the day after the evening its crescent can first be seen, judged by
 * Yallop's q-test (NAO Technical Note 69) at the best time after sunset; the month is numbered from the tabular
 * Hijri calendar. Real dates follow the local sighting committees and can differ by a day, so Sandhya labels them
 * "expected". For India the crescent is judged at New Delhi, as for the national holiday list.
 */
object Islamic {
    private const val D2R = PI / 180

    /** Hijri (year, month) of a date in the arithmetic (tabular) calendar. */
    fun tabular(date: LocalDate): Pair<Int, Int> {
        val jdn = date.toEpochDay() + 2440588
        var l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val m = (24 * l) / 709
        val y = 30 * n + j - 30
        return y.toInt() to m.toInt()
    }

    /** Yallop's q for the crescent on the evening of [d], or null if the Moon sets before the Sun. */
    fun yallopQ(d: LocalDate, lat: Double, lon: Double, zone: ZoneId): Double? {
        val mid = Astro.jd(d.atStartOfDay(zone).toInstant())
        val sunset = Astro.sunCrossing(mid + 0.4, lat, lon, rising = false) ?: return null
        val moonset = Astro.moonCrossing(sunset - 0.1, lat, lon, rising = false, withinDays = 0.6) ?: return null
        if (moonset <= sunset) return null
        val best = sunset + (moonset - sunset) * 4 / 9
        val s = Astro.sunEquatorial(best)
        val m = Astro.moonEquatorial(best)
        val arcv = Astro.altitude(m, best, lat, lon) - Astro.altitude(s, best, lat, lon)
        val arcl = Astro.separation(s, m)
        val sinPi = 6378.14 / m.distKm
        val sd = asin(1737.4 / m.distKm) / D2R * 60 * (1 + kotlin.math.sin(Astro.altitude(m, best, lat, lon) * D2R) * sinPi)
        val w = sd * (1 - cos(arcl * D2R))
        return (arcv - (11.8371 - 6.3226 * w + 0.7319 * w * w - 0.1018 * w * w * w)) / 10
    }

    /** Crescent visible to the naked eye in good conditions (Yallop zones A and B). */
    const val VISIBLE_Q = -0.014

    data class Month(val year: Int, val month: Int, val start: LocalDate)

    /** Islamic months whose first day falls between [from] and [to], for a place. */
    fun months(from: LocalDate, to: LocalDate, lat: Double, lon: Double, zone: ZoneId): List<Month> {
        val out = mutableListOf<Month>()
        val a = Astro.jd(from.minusDays(40).atStartOfDay(zone).toInstant())
        val b = Astro.jd(to.plusDays(5).atStartOfDay(zone).toInstant())
        for (nm in Astro.newMoons(a, b)) {
            var evening = Astro.instant(nm).atZone(zone).toLocalDate()
            var tries = 0
            while (tries < 3 && (yallopQ(evening, lat, lon, zone) ?: -9.0) <= VISIBLE_Q) { evening = evening.plusDays(1); tries++ }
            val start = evening.plusDays(1)
            val (y, m) = tabular(start.plusDays(5))
            if (!start.isBefore(from) && !start.isAfter(to)) out += Month(y, m, start)
        }
        return out
    }
}
