package com.sandhya.app.astro

import com.sandhya.app.R
import com.sandhya.app.l10n.Loc
import com.sandhya.app.l10n.Term
import com.sandhya.app.l10n.Txt
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.floor

data class Place(val id: String, val name: String, val region: String, val lat: Double, val lon: Double, val zone: String) {
    val zoneId: ZoneId get() = ZoneId.of(zone)
    /** City and region in the app language (R.array.place_name / place_region follow the order of [PLACES]). */
    val nameLoc: Loc get() = Term(R.array.place_name, PLACES.indexOfFirst { it.id == id })
    val regionLoc: Loc get() = Term(R.array.place_region, PLACES.indexOfFirst { it.id == id })
}

val PLACES = listOf(
    Place("ujjain", "Ujjain", "Madhya Pradesh", 23.1765, 75.7885, "Asia/Kolkata"),
    Place("delhi", "New Delhi", "Delhi", 28.6139, 77.2090, "Asia/Kolkata"),
    Place("mumbai", "Mumbai", "Maharashtra", 19.0760, 72.8777, "Asia/Kolkata"),
    Place("varanasi", "Varanasi", "Uttar Pradesh", 25.3176, 82.9739, "Asia/Kolkata"),
    Place("kolkata", "Kolkata", "West Bengal", 22.5726, 88.3639, "Asia/Kolkata"),
    Place("chennai", "Chennai", "Tamil Nadu", 13.0827, 80.2707, "Asia/Kolkata"),
    Place("bengaluru", "Bengaluru", "Karnataka", 12.9716, 77.5946, "Asia/Kolkata"),
    Place("hyderabad", "Hyderabad", "Telangana", 17.3850, 78.4867, "Asia/Kolkata"),
    Place("ahmedabad", "Ahmedabad", "Gujarat", 23.0225, 72.5714, "Asia/Kolkata"),
    Place("pune", "Pune", "Maharashtra", 18.5204, 73.8567, "Asia/Kolkata"),
    Place("jaipur", "Jaipur", "Rajasthan", 26.9124, 75.7873, "Asia/Kolkata"),
    Place("haridwar", "Haridwar", "Uttarakhand", 29.9457, 78.1642, "Asia/Kolkata"),
    Place("kathmandu", "Kathmandu", "Nepal", 27.7172, 85.3240, "Asia/Kathmandu"),
    Place("london", "London", "United Kingdom", 51.5074, -0.1278, "Europe/London"),
    Place("newyork", "New York", "United States", 40.7128, -74.0060, "America/New_York"),
    Place("toronto", "Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
    Place("dubai", "Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
    Place("singapore", "Singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
    Place("sydney", "Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
)

/** An amānta lunar month: new moon to new moon. index 0 = Chaitra. */
data class LunarMonth(val startJd: Double, val endJd: Double, val index: Int, val adhika: Boolean) {
    val name: String get() = (if (adhika) "Adhika " else "") + Names.MONTHS[index]
    val loc: Loc get() = Names.monthLoc(index, adhika)
}

/** [CIVIC]: national days and other faiths' festivals. [ECLIPSE]: lunar and solar eclipses. */
enum class ObsKind { FESTIVAL, VRAT, EKADASHI, SANKRANTI, MONTHLY, CIVIC, ECLIPSE }

/**
 * Which panchang tradition decides a festival when the classical texts allow two days.
 * [MAHARASHTRA] follows the Marathi almanacs (Date, Soman, Ruikar and the popular wall calendars);
 * [ALL_INDIA] follows the national drik panchangs. Only Lakshmi Pujan differs so far.
 */
enum class Convention {
    MAHARASHTRA, ALL_INDIA;

    companion object {
        /** The tradition a city's own almanacs follow, used until the person picks one in Settings. */
        fun forPlace(place: Place): Convention = if (place.region == "Maharashtra") MAHARASHTRA else ALL_INDIA
    }
}

/** A festival or vrat. [name] and [description] are resolved in the app language when shown. */
data class Observance(
    val key: String,
    val name: Loc,
    val date: LocalDate,
    val kind: ObsKind,
    val description: Loc,
    val fasting: Boolean = false,
    /** For vrats broken at moonrise (Sankashti, Karva Chauth): that evening's moonrise in the engine's city. */
    val moonrise: ZonedDateTime? = null,
    /** For Ekadashi: the window for breaking the fast the next morning. */
    val parana: TimeSpan? = null,
    /** For an eclipse: its local times and visibility. */
    val eclipse: EclipseInfo? = null,
)

/** An eclipse as seen from the engine's city, with the traditional sutak start when it is visible there. */
data class EclipseInfo(
    val kind: EclipseKind,
    val begin: ZonedDateTime, val max: ZonedDateTime, val end: ZonedDateTime,
    val inner: TimeSpan?,
    val magnitude: Double,
    val visibility: Visibility,
    val sutak: ZonedDateTime?,
    val place: Place,
)

/** A public holiday: from the government's published list when [official], otherwise projected from Sandhya's own dates. */
data class Holiday(val key: String, val name: Loc, val date: LocalDate, val official: Boolean)

data class TimeSpan(val start: ZonedDateTime, val end: ZonedDateTime)

data class DayPanchang(
    val date: LocalDate,
    val sunrise: ZonedDateTime,
    val sunset: ZonedDateTime,
    val moonrise: ZonedDateTime?, // null on the one day a month the Moon does not rise (or set) before midnight
    val moonset: ZonedDateTime?,
    val tithi: Int,               // 1..30 at sunrise
    val tithiEnds: ZonedDateTime,
    val nextTithi: Int,
    val nakshatra: Int,           // 0..26 at sunrise
    val nakshatraEnds: ZonedDateTime,
    val yoga: Int,
    val karana: String,
    val karanaIndex: Int,
    val month: LunarMonth,        // amānta month at sunrise
    val moonIllumination: Double,
    val waxing: Boolean,
    val moonRashi: Int,
    val sunRashi: Int,
    val rahuKaal: TimeSpan,
    val yamaganda: TimeSpan,
    val gulika: TimeSpan,
    val abhijit: TimeSpan,
    val brahmaMuhurta: TimeSpan,
    val vikramSamvat: Int,
    val observances: List<Observance>,
    val holidays: List<Holiday> = emptyList(),
) {
    val paksha: String get() = Names.paksha(tithi)
    val tithiName: String get() = Names.tithiName(tithi)
    /** Pūrṇimānta month (North India): the Krishna paksha belongs to the following month. */
    val purnimantaMonthName: String
        get() = if (tithi > 15 && !month.adhika) Names.MONTHS[(month.index + 1) % 12] else month.name
    val headline: String get() = "$paksha $tithiName".let { if (tithi == 15 || tithi == 30) tithiName else it }

    // Same values in the app language's script.
    val headlineLoc: Loc get() = Names.headlineLoc(tithi)
    val pakshaLoc: Loc get() = Names.pakshaLoc(tithi)
    val purnimantaMonthLoc: Loc
        get() = if (tithi > 15 && !month.adhika) Names.monthLoc((month.index + 1) % 12) else month.loc
    fun monthLoc(purnimanta: Boolean): Loc = if (purnimanta) purnimantaMonthLoc else month.loc
}

/**
 * Hindu calendar engine for a place. Day = civil day in the place's time zone; the
 * tithi, nakshatra, yoga and karana are those prevailing at local sunrise (udaya tithi).
 */
class PanchangEngine(val place: Place, val convention: Convention = Convention.forPlace(place)) {
    private val zone = place.zoneId
    private val sunCache = HashMap<LocalDate, Pair<Double, Double>>()
    private val moonriseCache = HashMap<LocalDate, Double>()
    private val dayCache = HashMap<LocalDate, DayPanchang>()
    private val yearCache = HashMap<Int, List<Observance>>()
    private val holidayCache = HashMap<Int, List<Holiday>>()
    private val monthsCache = mutableListOf<LunarMonth>()

    private fun localMidnightJd(d: LocalDate) = Astro.jd(d.atStartOfDay(zone).toInstant())
    fun zdt(jd: Double): ZonedDateTime = Astro.instant(jd).atZone(zone)

    /** (sunrise, sunset) JD for a civil date. Falls back to 6:00/18:00 in polar edge cases. */
    @Synchronized
    fun sunTimes(d: LocalDate): Pair<Double, Double> = sunCache.getOrPut(d) {
        val mid = localMidnightJd(d)
        val rise = Astro.sunCrossing(mid, place.lat, place.lon, rising = true)?.takeIf { it < mid + 1 } ?: (mid + 0.25)
        val set = Astro.sunCrossing(rise, place.lat, place.lon, rising = false)?.takeIf { it < mid + 1.05 } ?: (mid + 0.75)
        rise to set
    }

    /** (moonrise, moonset) JD within the civil date, either null when it does not happen that day. */
    fun moonTimes(d: LocalDate): Pair<Double?, Double?> {
        val mid = localMidnightJd(d)
        val len = localMidnightJd(d.plusDays(1)) - mid
        return Astro.moonCrossing(mid, place.lat, place.lon, rising = true, withinDays = len) to
            Astro.moonCrossing(mid, place.lat, place.lon, rising = false, withinDays = len)
    }

    /**
     * The first moonrise after sunset on [d]: the evening rise at which Sankashti and Karva Chauth are broken, even
     * when it falls after midnight (late summer evenings far from the equator). Two hours after sunset if the Moon
     * stays down all night, which cannot happen in the Krishna paksha these vrats fall in.
     */
    @Synchronized
    fun eveningMoonrise(d: LocalDate): Double = moonriseCache.getOrPut(d) {
        val set = sunTimes(d).second
        Astro.moonCrossing(set, place.lat, place.lon, rising = true, withinDays = 0.75) ?: (set + 120.0 / 1440)
    }

    // ── Lunar months ────────────────────────────────────────────────────────

    @Synchronized
    private fun ensureMonths(fromJd: Double, toJd: Double) {
        val have = monthsCache.isNotEmpty() && monthsCache.first().startJd <= fromJd && monthsCache.last().endJd >= toJd
        if (have) return
        val start = minOf(fromJd, monthsCache.firstOrNull()?.startJd ?: fromJd) - 32
        val end = maxOf(toJd, monthsCache.lastOrNull()?.endJd ?: toJd) + 32
        val nms = Astro.newMoons(start, end)
        monthsCache.clear()
        for (i in 0 until nms.size - 1) {
            val a = nms[i]; val b = nms[i + 1]
            val signA = floor(Astro.siderealSun(a) / 30).toInt()
            val signB = floor(Astro.siderealSun(b) / 30).toInt()
            // Named for the sign the Sun is in at the opening new moon; no sankrānti inside → adhika.
            monthsCache += LunarMonth(a, b, (signA + 1) % 12, adhika = signA == signB)
        }
    }

    fun lunarMonthAt(jd: Double): LunarMonth {
        ensureMonths(jd - 1, jd + 1)
        return monthsCache.first { jd >= it.startJd && jd < it.endJd }
    }

    fun lunarMonthsBetween(fromJd: Double, toJd: Double): List<LunarMonth> {
        ensureMonths(fromJd, toJd)
        return monthsCache.filter { it.endJd > fromJd && it.startJd < toJd }
    }

    // ── Day ─────────────────────────────────────────────────────────────────

    fun tithiAt(jd: Double) = floor(Astro.elongation(jd) / 12).toInt() + 1

    private fun nakshatraEnd(fromJd: Double): Double {
        val span = 360.0 / 27
        val start = Astro.siderealMoon(fromJd)
        val target = (floor(start / span) + 1) * span
        var lo = fromJd; var hi = fromJd + 1.4
        repeat(40) {
            val mid = (lo + hi) / 2
            val travelled = Astro.norm(Astro.siderealMoon(mid) - start)
            if (travelled < target - start) lo = mid else hi = mid
        }
        return (lo + hi) / 2
    }

    private fun segment(rise: Double, set: Double, index1: Int): TimeSpan {
        val part = (set - rise) / 8
        return TimeSpan(zdt(rise + part * (index1 - 1)), zdt(rise + part * index1))
    }

    @Synchronized
    fun day(d: LocalDate): DayPanchang = dayCache[d] ?: computeDay(d).also { dayCache[d] = it }

    private fun computeDay(d: LocalDate): DayPanchang {
        val (rise, set) = sunTimes(d)
        val t = tithiAt(rise + 1e-4)
        val tithiEnd = Astro.solveElongation((t % 30) * 12.0, rise, rise + 1.3)
        val nak = floor(Astro.siderealMoon(rise) / (360.0 / 27)).toInt()
        val yoga = floor(Astro.norm(Astro.siderealSun(rise) + Astro.siderealMoon(rise)) / (360.0 / 27)).toInt()
        val elong = Astro.elongation(rise)
        val dow = d.dayOfWeek
        val rahuIdx = mapOf(DayOfWeek.MONDAY to 2, DayOfWeek.SATURDAY to 3, DayOfWeek.FRIDAY to 4, DayOfWeek.WEDNESDAY to 5,
            DayOfWeek.THURSDAY to 6, DayOfWeek.TUESDAY to 7, DayOfWeek.SUNDAY to 8).getValue(dow)
        val yamaIdx = mapOf(DayOfWeek.SUNDAY to 5, DayOfWeek.MONDAY to 4, DayOfWeek.TUESDAY to 3, DayOfWeek.WEDNESDAY to 2,
            DayOfWeek.THURSDAY to 1, DayOfWeek.FRIDAY to 7, DayOfWeek.SATURDAY to 6).getValue(dow)
        val gulikaIdx = mapOf(DayOfWeek.SUNDAY to 7, DayOfWeek.MONDAY to 6, DayOfWeek.TUESDAY to 5, DayOfWeek.WEDNESDAY to 4,
            DayOfWeek.THURSDAY to 3, DayOfWeek.FRIDAY to 2, DayOfWeek.SATURDAY to 1).getValue(dow)
        val noon = (rise + set) / 2
        val muhurta = (set - rise) / 15
        val month = lunarMonthAt(rise)
        val (moonrise, moonset) = moonTimes(d)
        return DayPanchang(
            date = d,
            sunrise = zdt(rise), sunset = zdt(set),
            moonrise = moonrise?.let(::zdt), moonset = moonset?.let(::zdt),
            tithi = t, tithiEnds = zdt(tithiEnd), nextTithi = t % 30 + 1,
            nakshatra = nak, nakshatraEnds = zdt(nakshatraEnd(rise)),
            yoga = yoga,
            karana = Names.karana(floor(elong / 6).toInt()),
            karanaIndex = Names.karanaIndex(floor(elong / 6).toInt()),
            month = month,
            moonIllumination = Astro.illumination(rise),
            waxing = elong < 180,
            moonRashi = floor(Astro.siderealMoon(rise) / 30).toInt(),
            sunRashi = floor(Astro.siderealSun(rise) / 30).toInt(),
            rahuKaal = segment(rise, set, rahuIdx),
            yamaganda = segment(rise, set, yamaIdx),
            gulika = segment(rise, set, gulikaIdx),
            abhijit = TimeSpan(zdt(noon - muhurta / 2), zdt(noon + muhurta / 2)),
            brahmaMuhurta = TimeSpan(zdt(rise - 96.0 / 1440), zdt(rise - 48.0 / 1440)),
            vikramSamvat = vikramSamvat(d),
            observances = observancesOn(d),
            holidays = holidaysForYear(d.year).filter { it.date == d },
        )
    }

    fun month(ym: YearMonth): List<DayPanchang> = (1..ym.lengthOfMonth()).map { day(ym.atDay(it)) }

    private fun vikramSamvat(d: LocalDate): Int {
        val chaitra = observancesForYear(d.year).firstOrNull { it.key == "nava_varsha" }?.date
        return if (chaitra != null && !d.isBefore(chaitra)) d.year + 57 else d.year + 56
    }

    // ── Observances ─────────────────────────────────────────────────────────

    fun observancesOn(d: LocalDate): List<Observance> = observancesForYear(d.year).filter { it.date == d }

    fun upcoming(from: LocalDate, days: Int): List<Observance> =
        (observancesForYear(from.year) + if (from.plusDays(days.toLong()).year != from.year) observancesForYear(from.year + 1) else emptyList())
            .filter { !it.date.isBefore(from) && it.date.isBefore(from.plusDays(days.toLong())) }
            .sortedBy { it.date }

    fun findNext(key: String, from: LocalDate): Observance? =
        (observancesForYear(from.year) + observancesForYear(from.year + 1)).filter { it.key == key && !it.date.isBefore(from) }.minByOrNull { it.date }

    @Synchronized
    fun observancesForYear(year: Int): List<Observance> = yearCache.getOrPut(year) { Festivals.compute(this, year) }

    /** Public holidays for the city's holiday list (none outside India). */
    @Synchronized
    fun holidaysForYear(year: Int): List<Holiday> = holidayCache.getOrPut(year) { OfficialHolidays.forYear(this, year) }

    // ── Kāla-based day selection ────────────────────────────────────────────

    enum class Kala { SUNRISE, MADHYAHNA, APARAHNA, PRADOSH, EVENING, MOONRISE, NISHITA }

    fun kalaJd(d: LocalDate, k: Kala): Double {
        val (rise, set) = sunTimes(d)
        return when (k) {
            Kala.SUNRISE -> rise + 1.0 / 1440
            Kala.MADHYAHNA -> (rise + set) / 2
            Kala.APARAHNA -> rise + (set - rise) * 0.7
            Kala.PRADOSH -> set + 48.0 / 1440
            Kala.EVENING -> set + 120.0 / 1440
            Kala.MOONRISE -> eveningMoonrise(d)
            Kala.NISHITA -> (set + sunTimes(d.plusDays(1)).first) / 2
        }
    }

    fun civilDate(jd: Double): LocalDate = zdt(jd).toLocalDate()

    /** Start/end JD of tithi [t] (1..30) inside lunar month [m]. */
    fun tithiWindow(m: LunarMonth, t: Int): Pair<Double, Double> {
        val start = if (t == 1) m.startJd else Astro.solveElongation((t - 1) * 12.0, m.startJd, m.endJd)
        val end = if (t == 30) m.endJd else Astro.solveElongation(t * 12.0, m.startJd, m.endJd)
        return start to end
    }

    /**
     * Civil day on which a tithi is observed: the first day whose [kala] falls inside the tithi.
     * If the tithi never touches that moment (kṣaya), the day on which it begins; for moonrise vrats, the day
     * it is current at sunrise (the later day, as Drik Panchang placed Sankashti in Feb 2027, Jan and May 2028,
     * Apr 2030, May and Aug 2031).
     */
    fun observedDay(window: Pair<Double, Double>, kala: Kala): LocalDate {
        val (s, e) = window
        var d = civilDate(s).minusDays(1)
        val last = civilDate(e).plusDays(1)
        while (!d.isAfter(last)) {
            val k = kalaJd(d, kala)
            if (k >= s && k < e) return d
            d = d.plusDays(1)
        }
        if (kala == Kala.MOONRISE) return observedDay(window, Kala.SUNRISE)
        val rise = sunTimes(civilDate(s)).first
        return if (s < rise) civilDate(s).minusDays(1) else civilDate(s)
    }

    /**
     * Shraddha day for a tithi: the day whose aparahna (the fourth fifth of daylight) it overlaps most, the earlier
     * on a tie, as Drik Panchang lists Pitru Paksha for Mumbai (2027: Trayodashi on 28 Sep with 14 minutes of
     * aparahna). If it touches no aparahna, the aparahna-instant rule decides.
     */
    fun aparahnaDay(window: Pair<Double, Double>): LocalDate {
        val (s, e) = window
        var best: LocalDate? = null
        var most = 0.0
        var d = civilDate(s).minusDays(1)
        while (!d.isAfter(civilDate(e).plusDays(1))) {
            val (rise, set) = sunTimes(d)
            val overlap = minOf(e, rise + (set - rise) * 0.8) - maxOf(s, rise + (set - rise) * 0.6)
            if (overlap > most) { most = overlap; best = d }
            d = d.plusDays(1)
        }
        return best ?: observedDay(window, Kala.APARAHNA)
    }

    /**
     * Lakshmi Pujan as the Marathi almanacs place it. [first] is the first evening Amāvāsyā covers pradosh.
     * When Amāvāsyā is also current at the next sunrise and lasts beyond 3½ prahar (seven-eighths) of that
     * day, they keep the puja on that second day (Dharmasindhu, as Date Panchang explained for 1 Nov 2024 and
     * 21 Oct 2025, when Kalnirnay and the other Marathi panchangs agreed and the national drik panchangs
     * chose the day before).
     */
    fun lakshmiPujanSecondDay(window: Pair<Double, Double>, first: LocalDate): LocalDate {
        val next = first.plusDays(1)
        val (rise, set) = sunTimes(next)
        return if (window.first <= rise && window.second >= rise + (set - rise) * 7 / 8) next else first
    }

    // ── Ekadashi ────────────────────────────────────────────────────────────

    /** Civil days whose sunrise falls in [a, b). */
    private fun sunrisesIn(a: Double, b: Double): List<LocalDate> =
        generateSequence(civilDate(a).minusDays(1)) { it.plusDays(1) }.takeWhile { !it.isAfter(civilDate(b).plusDays(1)) }
            .filter { sunTimes(it).first.let { r -> r >= a && r < b } }.toList()

    /** Arunodaya: four ghatis (96 minutes) before sunrise. */
    private fun arunodaya(d: LocalDate) = sunTimes(d).first - 96.0 / 1440

    /**
     * The Smarta and the Vaishnava (Bhagavat) fast for Ekadashi [t] (11 or 26) of month [m], as Drik Panchang places
     * them for Mumbai in 2026–2028; the two are the same day most months.
     *  - Smarta: the day Ekadashi is current at sunrise. If it touches no sunrise, or if Dwadashi is gone by the next
     *    sunrise (no Dwadashi left for parana), the day before, when Ekadashi runs through the day. If it covers two
     *    sunrises, the second.
     *  - Vaishnava: the first day whose arunodaya falls in Ekadashi (Ekadashi touched by Dashami at dawn is rejected),
     *    else the next day. When Dwadashi covers two sunrises (Vanjuli Mahadwadashi), the first of them.
     */
    fun ekadashiDays(m: LunarMonth, t: Int): Pair<LocalDate, LocalDate> {
        val (s, e) = tithiWindow(m, t)
        val (ds, de) = tithiWindow(m, t + 1)
        val udaya = sunrisesIn(s, e)
        val smarta = when {
            udaya.size >= 2 -> udaya[1]
            udaya.size == 1 -> udaya[0].let { d -> if (sunTimes(d.plusDays(1)).first < de) d else d.minusDays(1) }
            else -> civilDate(s)
        }
        val dawn = generateSequence(civilDate(s).minusDays(1)) { it.plusDays(1) }.takeWhile { !it.isAfter(civilDate(e).plusDays(1)) }
            .filter { arunodaya(it).let { a -> a >= s && a < e } }.toList()
        var vaishnava = when { dawn.size >= 2 -> dawn[1]; dawn.size == 1 -> dawn[0]; else -> civilDate(e) }
        sunrisesIn(ds, de).takeIf { it.size >= 2 }?.let { vaishnava = it[0] }
        return smarta to maxOf(smarta, vaishnava)
    }

    /**
     * Ekadashi parana on the day after [fastDay], within Dwadashi and never during Hari Vasara (its first quarter):
     * in pratahkal (the first fifth of the day) when that is clear, otherwise after madhyahna (the fourth fifth),
     * as Drik Panchang advises. Null when Dwadashi is not current that day or neither window is open.
     */
    fun parana(fastDay: LocalDate): TimeSpan? {
        val next = fastDay.plusDays(1)
        val (rise, set) = sunTimes(next)
        val m = lunarMonthAt(rise)
        val t = tithiAt(rise)
        val dwadashi = if (t == 12 || t == 27) t else if (t == 11 || t == 26) t + 1 else return null
        val (ds, de) = tithiWindow(m, dwadashi)
        val hariVasaraEnd = ds + (de - ds) / 4
        val fifth = (set - rise) / 5
        for ((from, to) in listOf(rise to rise + fifth, rise + 3 * fifth to rise + 4 * fifth)) {
            val start = maxOf(from, hariVasaraEnd, ds)
            val end = minOf(to, de)
            if (end > start) return TimeSpan(zdt(start), zdt(end))
        }
        return null
    }

    // ── Nakshatra windows ───────────────────────────────────────────────────

    /** First instant after [fromJd] at which the sidereal Moon reaches [targetDeg]. */
    private fun moonReaches(targetDeg: Double, fromJd: Double): Double {
        fun past(jd: Double) = Astro.norm(Astro.siderealMoon(jd) - targetDeg)
        var a = fromJd
        var pa = past(a)
        while (true) {
            val b = a + 0.25
            val pb = past(b)
            if (pb < pa) { // wrapped through the target
                var lo = a; var hi = b
                repeat(36) { val mid = (lo + hi) / 2; if (past(mid) < 180) hi = mid else lo = mid }
                return (lo + hi) / 2
            }
            a = b; pa = pb
        }
    }

    /** The next span of nakshatra [n] (0 = Ashwini) after [fromJd]. */
    fun nakshatraWindowAfter(n: Int, fromJd: Double): Pair<Double, Double> {
        val span = 360.0 / 27
        val start = moonReaches(n * span, fromJd)
        return start to moonReaches(((n + 1) % 27) * span, start + 0.01)
    }

    fun nakshatraAt(jd: Double) = floor(Astro.siderealMoon(jd) / (360.0 / 27)).toInt()

    fun durationText(a: ZonedDateTime, b: ZonedDateTime): Loc {
        val m = Duration.between(a, b).toMinutes()
        return Txt(R.string.duration_hm, m / 60, m % 60)
    }
}
