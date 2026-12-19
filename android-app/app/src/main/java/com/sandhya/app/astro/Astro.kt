package com.sandhya.app.astro

import java.time.Instant
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Positional astronomy for the Panchang, after Jean Meeus, "Astronomical Algorithms" (2nd ed.).
 *  - Sun: chapter 25 (≈0.01°)
 *  - Moon: chapter 47 with the 60 largest longitude terms (≈10″)
 *  - Moon latitude and distance: chapter 47, 30 largest terms each (for moonrise)
 *  - Rise/set: altitude root-finding, h₀ = −0.833° for the Sun, 0.7275·π − 34′ for the Moon
 * Times are Julian Days (UT). Angles are degrees.
 */
object Astro {
    private const val D2R = PI / 180.0
    private const val J2000 = 2451545.0

    fun norm(deg: Double): Double { val x = deg % 360.0; return if (x < 0) x + 360.0 else x }

    fun jd(instant: Instant): Double = instant.toEpochMilli() / 86_400_000.0 + 2440587.5
    fun instant(jd: Double): Instant = Instant.ofEpochMilli(((jd - 2440587.5) * 86_400_000.0).toLong())

    /** ΔT (TT − UT) in days; ~69–72 s for 2020–2035 (Espenak–Meeus polynomial). */
    private fun deltaT(jdUt: Double): Double {
        val y = 2000.0 + (jdUt - J2000) / 365.25
        val t = y - 2000.0
        val seconds = 62.92 + 0.32217 * t + 0.005589 * t * t
        return seconds / 86400.0
    }

    private fun centuries(jdUt: Double) = (jdUt + deltaT(jdUt) - J2000) / 36525.0

    private fun nutationLon(t: Double): Double {
        val omega = 125.04452 - 1934.136261 * t
        return -0.00478 * sin(omega * D2R)
    }

    /** Apparent geocentric ecliptic longitude of the Sun (tropical, of date). */
    fun sunLongitude(jdUt: Double): Double {
        val t = centuries(jdUt)
        val l0 = 280.46646 + 36000.76983 * t + 0.0003032 * t * t
        val m = (357.52911 + 35999.05029 * t - 0.0001537 * t * t) * D2R
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(m) +
            (0.019993 - 0.000101 * t) * sin(2 * m) + 0.000289 * sin(3 * m)
        return norm(l0 + c - 0.00569 + nutationLon(t))
    }

    // Meeus Table 47.A — (D, M, M', F, Σl coefficient in 1e-6 degrees)
    private val moonTerms = arrayOf(
        intArrayOf(0, 0, 1, 0, 6288774), intArrayOf(2, 0, -1, 0, 1274027), intArrayOf(2, 0, 0, 0, 658314),
        intArrayOf(0, 0, 2, 0, 213618), intArrayOf(0, 1, 0, 0, -185116), intArrayOf(0, 0, 0, 2, -114332),
        intArrayOf(2, 0, -2, 0, 58793), intArrayOf(2, -1, -1, 0, 57066), intArrayOf(2, 0, 1, 0, 53322),
        intArrayOf(2, -1, 0, 0, 45758), intArrayOf(0, 1, -1, 0, -40923), intArrayOf(1, 0, 0, 0, -34720),
        intArrayOf(0, 1, 1, 0, -30383), intArrayOf(2, 0, 0, -2, 15327), intArrayOf(0, 0, 1, 2, -12528),
        intArrayOf(0, 0, 1, -2, 10980), intArrayOf(4, 0, -1, 0, 10675), intArrayOf(0, 0, 3, 0, 10034),
        intArrayOf(4, 0, -2, 0, 8548), intArrayOf(2, 1, -1, 0, -7888), intArrayOf(2, 1, 0, 0, -6766),
        intArrayOf(1, 0, -1, 0, -5163), intArrayOf(1, 1, 0, 0, 4987), intArrayOf(2, -1, 1, 0, 4036),
        intArrayOf(2, 0, 2, 0, 3994), intArrayOf(4, 0, 0, 0, 3861), intArrayOf(2, 0, -3, 0, 3665),
        intArrayOf(0, 1, -2, 0, -2689), intArrayOf(2, 0, -1, 2, -2602), intArrayOf(2, -1, -2, 0, 2390),
        intArrayOf(1, 0, 1, 0, -2348), intArrayOf(2, -2, 0, 0, 2236), intArrayOf(0, 1, 2, 0, -2120),
        intArrayOf(0, 2, 0, 0, -2069), intArrayOf(2, -2, -1, 0, 2048), intArrayOf(2, 0, 1, -2, -1773),
        intArrayOf(2, 0, 0, 2, -1595), intArrayOf(4, -1, -1, 0, 1215), intArrayOf(0, 0, 2, 2, -1110),
        intArrayOf(3, 0, -1, 0, -892), intArrayOf(2, 1, 1, 0, -810), intArrayOf(4, -1, -2, 0, 759),
        intArrayOf(0, 2, -1, 0, -713), intArrayOf(2, 2, -1, 0, -700), intArrayOf(2, 1, -2, 0, 691),
        intArrayOf(2, -1, 0, -2, 596), intArrayOf(4, 0, 1, 0, 549), intArrayOf(0, 0, 4, 0, 537),
        intArrayOf(4, -1, 0, 0, 520), intArrayOf(1, 0, -2, 0, -487), intArrayOf(2, 1, 0, -2, -399),
        intArrayOf(0, 0, 2, -2, -381), intArrayOf(1, 1, 1, 0, 351), intArrayOf(3, 0, -2, 0, -340),
        intArrayOf(4, 0, -3, 0, 330), intArrayOf(2, -1, 2, 0, 327), intArrayOf(0, 2, 1, 0, -323),
        intArrayOf(1, 1, -1, 0, 299), intArrayOf(2, 0, 3, 0, 294),
    )

    /** Apparent geocentric ecliptic longitude of the Moon (tropical, of date). */
    fun moonLongitude(jdUt: Double): Double {
        val t = centuries(jdUt)
        val t2 = t * t; val t3 = t2 * t; val t4 = t3 * t
        val lp = 218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0 - t4 / 65194000.0
        val d = 297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0 - t4 / 113065000.0
        val m = 357.5291092 + 35999.0502909 * t - 0.0001536 * t2 + t3 / 24490000.0
        val mp = 134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0 - t4 / 14712000.0
        val f = 93.2720950 + 483202.0175233 * t - 0.0036539 * t2 - t3 / 3526000.0 + t4 / 863310000.0
        val e = 1.0 - 0.002516 * t - 0.0000074 * t2
        var sum = 0.0
        for (term in moonTerms) {
            val arg = (term[0] * d + term[1] * m + term[2] * mp + term[3] * f) * D2R
            val eFactor = when (kotlin.math.abs(term[1])) { 1 -> e; 2 -> e * e; else -> 1.0 }
            sum += term[4] * eFactor * sin(arg)
        }
        val a1 = (119.75 + 131.849 * t) * D2R
        val a2 = (53.09 + 479264.290 * t) * D2R
        sum += 3958 * sin(a1) + 1962 * sin((lp - f) * D2R) + 318 * sin(a2)
        return norm(lp + sum / 1_000_000.0 + nutationLon(t))
    }

    // Meeus Table 47.B — (D, M, M', F, Σb coefficient in 1e-6 degrees)
    private val moonLatTerms = arrayOf(
        intArrayOf(0, 0, 0, 1, 5128122), intArrayOf(0, 0, 1, 1, 280602), intArrayOf(0, 0, 1, -1, 277693),
        intArrayOf(2, 0, 0, -1, 173237), intArrayOf(2, 0, -1, 1, 55413), intArrayOf(2, 0, -1, -1, 46271),
        intArrayOf(2, 0, 0, 1, 32573), intArrayOf(0, 0, 2, 1, 17198), intArrayOf(2, 0, 1, -1, 9266),
        intArrayOf(0, 0, 2, -1, 8822), intArrayOf(2, -1, 0, -1, 8216), intArrayOf(2, 0, -2, -1, 4324),
        intArrayOf(2, 0, 1, 1, 4200), intArrayOf(2, 1, 0, -1, -3359), intArrayOf(2, -1, -1, 1, 2463),
        intArrayOf(2, -1, 0, 1, 2211), intArrayOf(2, -1, -1, -1, 2065), intArrayOf(0, 1, -1, -1, -1870),
        intArrayOf(4, 0, -1, -1, 1828), intArrayOf(0, 1, 0, 1, -1794), intArrayOf(0, 0, 0, 3, -1749),
        intArrayOf(0, 1, -1, 1, -1565), intArrayOf(1, 0, 0, 1, -1491), intArrayOf(0, 1, 1, 1, -1475),
        intArrayOf(0, 1, 1, -1, -1410), intArrayOf(0, 1, 0, -1, -1344), intArrayOf(1, 0, 0, -1, -1335),
        intArrayOf(0, 0, 3, 1, 1107), intArrayOf(4, 0, 0, -1, 1021), intArrayOf(4, 0, -1, 1, 833),
    )

    // Meeus Table 47.A, distance column — (D, M, M', F, Σr coefficient in metres)
    private val moonDistTerms = arrayOf(
        intArrayOf(0, 0, 1, 0, -20905355), intArrayOf(2, 0, -1, 0, -3699111), intArrayOf(2, 0, 0, 0, -2955968),
        intArrayOf(0, 0, 2, 0, -569925), intArrayOf(0, 1, 0, 0, 48888), intArrayOf(0, 0, 0, 2, -3149),
        intArrayOf(2, 0, -2, 0, 246158), intArrayOf(2, -1, -1, 0, -152138), intArrayOf(2, 0, 1, 0, -170733),
        intArrayOf(2, -1, 0, 0, -204586), intArrayOf(0, 1, -1, 0, -129620), intArrayOf(1, 0, 0, 0, 108743),
        intArrayOf(0, 1, 1, 0, 104755), intArrayOf(2, 0, 0, -2, 10321), intArrayOf(0, 0, 1, -2, 79661),
        intArrayOf(4, 0, -1, 0, -34782), intArrayOf(0, 0, 3, 0, -23210), intArrayOf(4, 0, -2, 0, -21636),
        intArrayOf(2, 1, -1, 0, 24208), intArrayOf(2, 1, 0, 0, 30824), intArrayOf(1, 0, -1, 0, -8379),
        intArrayOf(1, 1, 0, 0, -16675), intArrayOf(2, -1, 1, 0, -12831), intArrayOf(2, 0, 2, 0, -10445),
        intArrayOf(4, 0, 0, 0, -11650), intArrayOf(2, 0, -3, 0, 14403), intArrayOf(0, 1, -2, 0, -7003),
        intArrayOf(2, -1, -2, 0, 10056), intArrayOf(1, 0, 1, 0, 6322), intArrayOf(2, -2, 0, 0, -9884),
    )

    /** Moon's geocentric ecliptic latitude (degrees) and distance (km), Meeus ch. 47. */
    private fun moonLatDist(jdUt: Double): Pair<Double, Double> {
        val t = centuries(jdUt)
        val t2 = t * t; val t3 = t2 * t; val t4 = t3 * t
        val lp = 218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0 - t4 / 65194000.0
        val d = 297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0 - t4 / 113065000.0
        val m = 357.5291092 + 35999.0502909 * t - 0.0001536 * t2 + t3 / 24490000.0
        val mp = 134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0 - t4 / 14712000.0
        val f = 93.2720950 + 483202.0175233 * t - 0.0036539 * t2 - t3 / 3526000.0 + t4 / 863310000.0
        val e = 1.0 - 0.002516 * t - 0.0000074 * t2
        fun ef(mCoef: Int) = when (kotlin.math.abs(mCoef)) { 1 -> e; 2 -> e * e; else -> 1.0 }
        var b = 0.0
        for (k in moonLatTerms) b += k[4] * ef(k[1]) * sin((k[0] * d + k[1] * m + k[2] * mp + k[3] * f) * D2R)
        val a1 = (119.75 + 131.849 * t) * D2R
        val a3 = (313.45 + 481266.484 * t) * D2R
        b += -2235 * sin(lp * D2R) + 382 * sin(a3) + 175 * sin(a1 - f * D2R) + 175 * sin(a1 + f * D2R) +
            127 * sin((lp - mp) * D2R) - 115 * sin((lp + mp) * D2R)
        var r = 0.0
        for (k in moonDistTerms) r += k[4] * ef(k[1]) * cos((k[0] * d + k[1] * m + k[2] * mp + k[3] * f) * D2R)
        return b / 1_000_000.0 to 385000.56 + r / 1000.0
    }

    /** Lahiri (Chitrapaksha) ayanamsha: 23°51′11″ at J2000, precessing ≈50.29″/year. */
    fun ayanamsha(jdUt: Double): Double = 23.85306 + (jdUt - J2000) / 365.25 * 0.0139694

    fun siderealSun(jdUt: Double) = norm(sunLongitude(jdUt) - ayanamsha(jdUt))
    fun siderealMoon(jdUt: Double) = norm(moonLongitude(jdUt) - ayanamsha(jdUt))

    /** Moon − Sun, 0..360 (drives tithi and karana). */
    fun elongation(jdUt: Double) = norm(moonLongitude(jdUt) - sunLongitude(jdUt))

    /** Fraction of the Moon's disc lit (0 new … 1 full). */
    fun illumination(jdUt: Double) = (1 - cos(elongation(jdUt) * D2R)) / 2

    // ── Rise / set ──────────────────────────────────────────────────────────

    private fun sunAltitude(jdUt: Double, latDeg: Double, lonDeg: Double): Double {
        val t = centuries(jdUt)
        val lambda = sunLongitude(jdUt) * D2R
        val eps = (23.439291 - 0.0130042 * t) * D2R
        val ra = atan2(cos(eps) * sin(lambda), cos(lambda))
        val dec = asin(sin(eps) * sin(lambda))
        val gmst = norm(280.46061837 + 360.98564736629 * (jdUt - J2000))
        val ha = (gmst + lonDeg) * D2R - ra
        val lat = latDeg * D2R
        return asin(sin(lat) * sin(dec) + cos(lat) * cos(dec) * cos(ha)) / D2R
    }

    /**
     * Next time after [fromJd] when the Sun crosses h₀ = −0.833°, rising (or setting).
     * Scans in 10-minute steps then bisects; returns null in polar day/night.
     */
    fun sunCrossing(fromJd: Double, lat: Double, lon: Double, rising: Boolean): Double? {
        val h0 = -0.833
        val step = 10.0 / 1440.0
        var a = fromJd
        var fa = sunAltitude(a, lat, lon) - h0
        var i = 0
        while (i < 160) { // ~26.6 hours
            val b = a + step
            val fb = sunAltitude(b, lat, lon) - h0
            val crosses = if (rising) fa < 0 && fb >= 0 else fa > 0 && fb <= 0
            if (crosses) {
                var lo = a; var hi = b
                repeat(30) {
                    val mid = (lo + hi) / 2
                    val fm = sunAltitude(mid, lat, lon) - h0
                    if ((fm < 0) == rising) lo = mid else hi = mid
                }
                return (lo + hi) / 2
            }
            a = b; fa = fb; i++
        }
        return null
    }

    /**
     * Moon's altitude above the altitude at which its upper limb touches the horizon, with refraction and parallax:
     * h₀ = 0.7275·π − 0°34′ (Meeus ch. 15), π being the horizontal parallax. Zero at moonrise and moonset.
     */
    private fun moonAboveHorizon(jdUt: Double, latDeg: Double, lonDeg: Double): Double {
        val t = centuries(jdUt)
        val lambda = moonLongitude(jdUt) * D2R
        val (betaDeg, distKm) = moonLatDist(jdUt)
        val beta = betaDeg * D2R
        val eps = (23.439291 - 0.0130042 * t) * D2R
        val ra = atan2(sin(lambda) * cos(eps) - kotlin.math.tan(beta) * sin(eps), cos(lambda))
        val dec = asin(sin(beta) * cos(eps) + cos(beta) * sin(eps) * sin(lambda))
        val gmst = norm(280.46061837 + 360.98564736629 * (jdUt - J2000))
        val ha = (gmst + lonDeg) * D2R - ra
        val lat = latDeg * D2R
        val alt = asin(sin(lat) * sin(dec) + cos(lat) * cos(dec) * cos(ha)) / D2R
        val h0 = 0.7275 * asin(6378.14 / distKm) / D2R - 34.0 / 60
        return alt - h0
    }

    /**
     * Next moonrise (or moonset) after [fromJd] within [withinDays], or null when the Moon does not rise (set)
     * in that span, as happens once a month. Scans in 10-minute steps then bisects.
     */
    fun moonCrossing(fromJd: Double, lat: Double, lon: Double, rising: Boolean, withinDays: Double = 1.0): Double? {
        val step = 10.0 / 1440.0
        fun f(jd: Double) = moonAboveHorizon(jd, lat, lon)
        var a = fromJd
        var fa = f(a)
        while (a < fromJd + withinDays) {
            val b = minOf(a + step, fromJd + withinDays)
            val fb = f(b)
            val crosses = if (rising) fa < 0 && fb >= 0 else fa > 0 && fb <= 0
            if (crosses) {
                var lo = a; var hi = b
                repeat(25) {
                    val mid = (lo + hi) / 2
                    if ((f(mid) < 0) == rising) lo = mid else hi = mid
                }
                return (lo + hi) / 2
            }
            a = b; fa = fb
        }
        return null
    }

    // ── Equatorial positions (for eclipses and crescent visibility) ────────

    /** Geocentric right ascension and declination (degrees) and distance (km) of date. */
    data class Equ(val ra: Double, val dec: Double, val distKm: Double)

    private fun toEquatorial(lambdaDeg: Double, betaDeg: Double, t: Double): Pair<Double, Double> {
        val lambda = lambdaDeg * D2R; val beta = betaDeg * D2R
        val eps = (23.439291 - 0.0130042 * t) * D2R
        val ra = atan2(sin(lambda) * cos(eps) - kotlin.math.tan(beta) * sin(eps), cos(lambda))
        val dec = asin(sin(beta) * cos(eps) + cos(beta) * sin(eps) * sin(lambda))
        return norm(ra / D2R) to dec / D2R
    }

    fun sunEquatorial(jdUt: Double): Equ {
        val t = centuries(jdUt)
        val e = 0.016708634 - 0.000042037 * t
        val m = (357.52911 + 35999.05029 * t) * D2R
        val c = (1.914602 - 0.004817 * t) * sin(m) + 0.019993 * sin(2 * m) + 0.000289 * sin(3 * m)
        val nu = m + c * D2R
        val rAu = 1.000001018 * (1 - e * e) / (1 + e * cos(nu))
        val (ra, dec) = toEquatorial(sunLongitude(jdUt), 0.0, t)
        return Equ(ra, dec, rAu * 149_597_870.7)
    }

    fun moonEquatorial(jdUt: Double): Equ {
        val (beta, dist) = moonLatDist(jdUt)
        val (ra, dec) = toEquatorial(moonLongitude(jdUt), beta, centuries(jdUt))
        return Equ(ra, dec, dist)
    }

    /** Greenwich mean sidereal time, degrees. */
    fun gmst(jdUt: Double) = norm(280.46061837 + 360.98564736629 * (jdUt - J2000))

    /** Geocentric altitude (degrees, no refraction) of a body at [e] for an observer. */
    fun altitude(e: Equ, jdUt: Double, latDeg: Double, lonDeg: Double): Double {
        val ha = (gmst(jdUt) + lonDeg - e.ra) * D2R
        val lat = latDeg * D2R; val dec = e.dec * D2R
        return asin(sin(lat) * sin(dec) + cos(lat) * cos(dec) * cos(ha)) / D2R
    }

    /** Position of [e] as seen from the observer's place on the Earth's surface (Meeus ch. 40). */
    fun topocentric(e: Equ, jdUt: Double, latDeg: Double, lonDeg: Double): Equ {
        val lat = latDeg * D2R
        val u = kotlin.math.atan(0.99664719 * kotlin.math.tan(lat))
        val rhoSin = 0.99664719 * sin(u); val rhoCos = cos(u)
        val sinPi = 6378.14 / e.distKm
        val h = (gmst(jdUt) + lonDeg - e.ra) * D2R
        val dec = e.dec * D2R
        val dRa = atan2(-rhoCos * sinPi * sin(h), cos(dec) - rhoCos * sinPi * cos(h))
        val decT = atan2((sin(dec) - rhoSin * sinPi) * cos(dRa), cos(dec) - rhoCos * sinPi * cos(h))
        // Distance from the observer, from the parallax-shifted direction (accurate to well under 0.1%).
        val alt = altitude(e, jdUt, latDeg, lonDeg) * D2R
        return Equ(norm(e.ra + dRa / D2R), decT / D2R, e.distKm - 6378.14 * sin(alt))
    }

    /** Angular distance between two positions, degrees. */
    fun separation(a: Equ, b: Equ): Double {
        val d1 = a.dec * D2R; val d2 = b.dec * D2R; val dra = (a.ra - b.ra) * D2R
        val x = cos(d1) * sin(d2) - sin(d1) * cos(d2) * cos(dra)
        val y = cos(d2) * sin(dra)
        val z = sin(d1) * sin(d2) + cos(d1) * cos(d2) * cos(dra)
        return atan2(kotlin.math.sqrt(x * x + y * y), z) / D2R
    }

    /** Solves elongation(jd) = target (deg) within [lo, hi] where it increases monotonically. */
    fun solveElongation(target: Double, lo0: Double, hi0: Double): Double {
        var lo = lo0; var hi = hi0
        val ref = elongation(lo0)
        fun progressed(jd: Double): Double { // degrees travelled since lo0, unwrapped
            val e = norm(elongation(jd) - ref)
            return if (e > 300 && jd - lo0 < 2) e - 360 else e
        }
        val goal = norm(target - ref)
        repeat(40) {
            val mid = (lo + hi) / 2
            if (progressed(mid) < goal) lo = mid else hi = mid
        }
        return (lo + hi) / 2
    }

    /** New moons (elongation = 0) in [startJd, endJd). */
    fun newMoons(startJd: Double, endJd: Double): List<Double> {
        val out = mutableListOf<Double>()
        var a = startJd
        var ea = elongation(a)
        while (a < endJd) {
            val b = a + 0.5
            val eb = elongation(b)
            if (eb < ea) { // wrapped past 360 → 0
                out += solveElongation(0.0, a, b)
            }
            a = b; ea = eb
        }
        return out
    }

    /** Instant the sidereal Sun enters [signIndex] (0 = Mesha) between lo and hi. */
    fun solveSankranti(signIndex: Int, lo0: Double, hi0: Double): Double {
        var lo = lo0; var hi = hi0
        val target = signIndex * 30.0
        repeat(40) {
            val mid = (lo + hi) / 2
            val d = norm(siderealSun(mid) - target)
            if (d > 180) lo = mid else hi = mid
        }
        return (lo + hi) / 2
    }

}
