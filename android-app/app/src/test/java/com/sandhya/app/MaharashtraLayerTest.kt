package com.sandhya.app

import com.sandhya.app.astro.Convention
import com.sandhya.app.astro.PLACES
import com.sandhya.app.astro.PanchangEngine
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Ekadashi (Smarta and Bhagavat), Pitru Paksha shraddha days and Jyeshtha Gauri for Mumbai, checked by hand
 * against Drik Panchang's Mumbai pages (geoname-id 1275339): vrats/ekadashidates.html 2026–2028,
 * shraddha/pitru-paksha-shraddha-dates.html 2026–2027 and marathi/festivals/gauri-puja 2025–2028.
 */
class MaharashtraLayerTest {
    private val mumbai = PanchangEngine(PLACES.first { it.id == "mumbai" })

    private fun dates(year: Int, key: String) = mumbai.observancesForYear(year).filter { it.key == key }.map { it.date.toString().substring(5) }

    private val misses = mutableListOf<String>()
    private fun expect(what: String, want: List<String>, got: List<String>) {
        if (want != got) misses += "$what\n    want $want\n    got  $got"
    }
    private fun verdict() = assertTrue(misses.joinToString("\n", prefix = "\n"), misses.isEmpty())

    @Test fun ekadashi() {
        val smarta = mapOf(
            2026 to "01-14 01-29 02-13 02-27 03-15 03-29 04-13 04-27 05-13 05-27 06-11 06-25 07-10 07-25 08-09 08-23 09-07 09-22 10-06 10-22 11-05 11-20 12-04 12-20",
            2027 to "01-03 01-18 02-02 02-17 03-04 03-18 04-02 04-17 05-02 05-16 06-01 06-14 06-30 07-14 07-29 08-12 08-28 09-11 09-26 10-11 10-25 11-10 11-24 12-09 12-23",
            2028 to "01-08 01-22 02-06 02-20 03-07 03-21 04-05 04-20 05-05 05-20 06-03 06-18 07-02 07-18 08-01 08-16 08-30 09-15 09-29 10-14 10-28 11-12 11-27 12-12 12-27",
        )
        // Drik's second-day "Vaishnava" (and "Gauna") entries; every other month the two traditions agree.
        val bhagavat = mapOf(
            2026 to "07-11 11-21",
            2027 to "01-19 07-30 10-26",
            2028 to "02-07 02-21 04-06 08-17 10-29 11-13",
        )
        for (y in 2026..2028) {
            expect("$y Smarta", smarta.getValue(y).split(" "), dates(y, "ekadashi"))
            expect("$y Bhagavat", bhagavat.getValue(y).split(" "), dates(y, "ekadashi_bhagavat"))
        }
        verdict()
    }

    @Test fun shraddha() {
        val want = mapOf( // tithi 15 (Purnima) … 29 (Chaturdashi), then Bharani, Magha, Sarva Pitru Amavasya
            2026 to "09-26 09-27 09-28 09-29 09-30 09-30 10-01 10-02 10-03 10-04 10-05 10-06 10-07 10-08 10-09 | 09-29 10-07 10-10",
            2027 to "09-15 09-16 09-17 09-18 09-19 09-20 09-21 09-22 09-23 09-24 09-25 09-26 09-27 09-28 09-28 | 09-20 09-27 09-29",
        )
        for ((y, line) in want) {
            val (tithis, rest) = line.split(" | ")
            expect("$y tithi shraddha", tithis.split(" "), (15..29).map { dates(y, "shraddha_$it").single() })
            expect("$y Bharani/Magha/Amavasya", rest.split(" "),
                listOf("shraddha_bharani", "shraddha_magha", "mahalaya").map { dates(y, it).single() })
        }
        verdict()
    }

    @Test fun jyeshthaGauri() {
        expect("avahan", listOf("2025-08-31", "2026-09-17", "2027-09-07", "2028-08-27"),
            (2025..2028).map { y -> "$y-" + dates(y, "gauri_avahan").single() })
        expect("pujan", listOf("2026-09-18", "2027-09-08"), (2026..2027).map { y -> "$y-" + dates(y, "gauri_pujan").single() })
        expect("visarjan", listOf("2026-09-19", "2027-09-09"), (2026..2027).map { y -> "$y-" + dates(y, "gauri_visarjan").single() })
        verdict()
    }

    @Test fun regionalDatesOnlyUnderMaharashtra() {
        val delhi = PanchangEngine(PLACES.first { it.id == "delhi" })
        val keys = delhi.observancesForYear(2027).map { it.key }.toSet()
        for (k in listOf("gauri_avahan", "pola", "vasubaras", "champa_shashti", "margashirsha_guruvar", "gopalkala", "shiv_jayanti"))
            assertTrue("$k shown in Delhi", k !in keys)
        assertTrue(PanchangEngine(PLACES.first { it.id == "delhi" }, Convention.MAHARASHTRA).observancesForYear(2027).any { it.key == "pola" })
    }

    /** Shaka 1945–1948 were Shobhakrit, Krodhi, Vishvavasu and Parabhava (Gudi Padwa 2023–2026). */
    @Test fun samvatsaraNames() {
        val doc = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(java.io.File("src/main/res/values/strings.xml"))
        val arr = doc.getElementsByTagName("string-array").let { n -> (0 until n.length).map { n.item(it) } }
            .first { it.attributes.getNamedItem("name").nodeValue == "samvatsara" }
            .let { a -> (0 until a.childNodes.length).map { a.childNodes.item(it) }.filter { it.nodeName == "item" }.map { it.textContent } }
        val got = (1945..1948).map { arr[(com.sandhya.app.astro.Names.samvatsaraLoc(it) as com.sandhya.app.l10n.Term).index] }
        expect("samvatsara", listOf("Shobhakrit", "Krodhi", "Vishvavasu", "Parabhava"), got)
        verdict()
    }

    /** Maharashtra dates for 2023–2031 in Mumbai, printed for a check against a Marathi almanac. */
    @Test fun printMaharashtraDates() {
        val keys = listOf("pola", "gopalkala", "vasubaras", "tulsi_vivah", "champa_shashti", "shiv_jayanti_tithi", "sharad_purnima",
            "shravan_somvar", "margashirsha_guruvar")
        for (y in 2023..2031) {
            val obs = mumbai.observancesForYear(y)
            println("$y  " + keys.joinToString("  ") { k -> "$k " + obs.filter { it.key == k }.joinToString(",") { it.date.toString().substring(5) } })
        }
        val p = mumbai.parana(LocalDate.of(2026, 12, 20))
        println("parana after 2026-12-20: ${p?.start} – ${p?.end}")
    }
}
