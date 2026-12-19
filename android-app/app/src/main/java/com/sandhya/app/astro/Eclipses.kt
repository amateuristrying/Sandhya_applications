package com.sandhya.app.astro

import kotlin.math.PI
import kotlin.math.asin

enum class EclipseKind { LUNAR_PARTIAL, LUNAR_TOTAL, SOLAR_PARTIAL, SOLAR_ANNULAR, SOLAR_TOTAL }

/** Whether an eclipse can be seen from a place: throughout, only in part (it rises or sets eclipsed), or not at all. */
enum class Visibility { FULL, PARTLY, NONE }

/**
 * An eclipse as seen from one place. Times are Julian Days (UT). For a lunar eclipse [begin]/[end] are the umbral
 * contacts (the partial phase) and [innerBegin]/[innerEnd] the total phase; for a solar eclipse they are the local
 * contacts and the annular or total phase at this place, if any.
 */
data class Eclipse(
    val kind: EclipseKind,
    val begin: Double, val max: Double, val end: Double,
    val innerBegin: Double?, val innerEnd: Double?,
    val magnitude: Double,
    val visibility: Visibility,
) {
    val lunar: Boolean get() = kind == EclipseKind.LUNAR_PARTIAL || kind == EclipseKind.LUNAR_TOTAL
}

/**
 * Lunar and solar eclipses computed from Sandhya's own Sun and Moon positions, so they work for any city and year
 * without data. Lunar eclipses use the Danjon shadow (umbra and penumbra enlarged by 1%, as in NASA's canon);
 * penumbral eclipses are left out, since the almanacs do not observe them. Solar eclipses are found from the
 * topocentric Sun and Moon at the place itself.
 */
object Eclipses {
    private const val D2R = PI / 180
    private const val AU = 149_597_870.7

    private class Shadow(val d: Double, val umbra: Double, val moonR: Double)

    private fun shadow(jd: Double): Shadow {
        val s = Astro.sunEquatorial(jd)
        val m = Astro.moonEquatorial(jd)
        val anti = Astro.Equ(Astro.norm(s.ra + 180), -s.dec, s.distKm)
        val piM = asin(6378.14 / m.distKm) / D2R
        val rAu = s.distKm / AU
        val piS = 8.794 / 3600 / rAu
        val sunR = 959.63 / 3600 / rAu
        return Shadow(Astro.separation(m, anti), 1.01 * 0.998340 * piM - sunR + piS, 0.272488 * piM)
    }

    /** Minimum of [f] in [lo, hi], where it has a single dip. */
    private fun argMin(lo0: Double, hi0: Double, f: (Double) -> Double): Double {
        var lo = lo0; var hi = hi0
        repeat(60) {
            val a = lo + (hi - lo) / 3; val b = hi - (hi - lo) / 3
            if (f(a) < f(b)) hi = b else lo = a
        }
        return (lo + hi) / 2
    }

    /** Root of [g] between [inside] (g < 0) and [outside] (g > 0). */
    private fun contact(inside: Double, outside: Double, g: (Double) -> Double): Double {
        var a = inside; var b = outside
        repeat(40) { val mid = (a + b) / 2; if (g(mid) < 0) a = mid else b = mid }
        return (a + b) / 2
    }

    /** The umbral lunar eclipse at the full moon near [fullMoonJd], seen from ([lat], [lon]), or null. */
    fun lunar(fullMoonJd: Double, lat: Double, lon: Double): Eclipse? {
        val tMax = argMin(fullMoonJd - 0.3, fullMoonJd + 0.3) { shadow(it).d }
        val sh = shadow(tMax)
        val magnitude = (sh.umbra + sh.moonR - sh.d) / (2 * sh.moonR)
        if (magnitude <= 0) return null
        val partial = { t: Double -> shadow(t).let { it.d - it.umbra - it.moonR } }
        val begin = contact(tMax, tMax - 0.3, partial)
        val end = contact(tMax, tMax + 0.3, partial)
        var innerBegin: Double? = null; var innerEnd: Double? = null
        if (magnitude >= 1) {
            val total = { t: Double -> shadow(t).let { it.d - it.umbra + it.moonR } }
            innerBegin = contact(tMax, begin, total)
            innerEnd = contact(tMax, end, total)
        }
        val up = { t: Double ->
            val m = Astro.moonEquatorial(t)
            Astro.altitude(m, t, lat, lon) > 0.7275 * asin(6378.14 / m.distKm) / D2R - 34.0 / 60
        }
        return Eclipse(if (magnitude >= 1) EclipseKind.LUNAR_TOTAL else EclipseKind.LUNAR_PARTIAL,
            begin, tMax, end, innerBegin, innerEnd, magnitude, visibility(begin, end, up))
    }

    private class Disc(val d: Double, val sunR: Double, val moonR: Double)

    private fun disc(jd: Double, lat: Double, lon: Double): Disc {
        val s = Astro.sunEquatorial(jd)
        val m = Astro.topocentric(Astro.moonEquatorial(jd), jd, lat, lon)
        val sT = Astro.topocentric(s, jd, lat, lon)
        return Disc(Astro.separation(sT, m), 959.63 / 3600 / (s.distKm / AU), asin(1737.4 / m.distKm) / D2R)
    }

    /** The solar eclipse at the new moon near [newMoonJd] as seen from ([lat], [lon]), or null if none is seen. */
    fun solar(newMoonJd: Double, lat: Double, lon: Double): Eclipse? {
        // No eclipse anywhere on Earth unless the Moon passes within about 1.6° of the Sun's centre.
        if (Astro.separation(Astro.sunEquatorial(newMoonJd), Astro.moonEquatorial(newMoonJd)) > 1.6) return null
        val g = { t: Double -> disc(t, lat, lon).let { it.d - it.sunR - it.moonR } }
        val tMax = argMin(newMoonJd - 0.3, newMoonJd + 0.3) { disc(it, lat, lon).d }
        if (g(tMax) >= 0) return null
        val begin = contact(tMax, tMax - 0.3, g)
        val end = contact(tMax, tMax + 0.3, g)
        val dm = disc(tMax, lat, lon)
        val magnitude = (dm.sunR + dm.moonR - dm.d) / (2 * dm.sunR)
        val inner = { t: Double -> disc(t, lat, lon).let { it.d - kotlin.math.abs(it.sunR - it.moonR) } }
        var kind = EclipseKind.SOLAR_PARTIAL
        var innerBegin: Double? = null; var innerEnd: Double? = null
        if (inner(tMax) < 0) {
            kind = if (dm.moonR > dm.sunR) EclipseKind.SOLAR_TOTAL else EclipseKind.SOLAR_ANNULAR
            innerBegin = contact(tMax, begin, inner)
            innerEnd = contact(tMax, end, inner)
        }
        val up = { t: Double -> Astro.altitude(Astro.sunEquatorial(t), t, lat, lon) > -0.833 }
        val vis = visibility(begin, end, up)
        if (vis == Visibility.NONE) return null
        return Eclipse(kind, begin, tMax, end, innerBegin, innerEnd, magnitude, vis)
    }

    private fun visibility(begin: Double, end: Double, up: (Double) -> Boolean): Visibility {
        val samples = (0..60).map { up(begin + (end - begin) * it / 60) }
        return when { samples.all { it } -> Visibility.FULL; samples.any { it } -> Visibility.PARTLY; else -> Visibility.NONE }
    }

    /** All partial and total lunar eclipses and the solar eclipses seen from the place, between two Julian Days. */
    fun between(fromJd: Double, toJd: Double, lat: Double, lon: Double): List<Eclipse> {
        val out = mutableListOf<Eclipse>()
        for (nm in Astro.newMoons(fromJd - 15, toJd + 15)) {
            solar(nm, lat, lon)?.let(out::add)
            val full = Astro.solveElongation(180.0, nm + 10, nm + 20)
            lunar(full, lat, lon)?.let(out::add)
        }
        return out.filter { it.max in fromJd..toJd }.sortedBy { it.max }
    }
}
