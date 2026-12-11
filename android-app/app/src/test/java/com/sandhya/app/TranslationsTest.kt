package com.sandhya.app

import com.sandhya.app.astro.Names
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Every language must carry every string and term array the English source has, with the same format placeholders,
 * so a missing or mistyped translation fails the build instead of crashing or showing English at runtime.
 */
class TranslationsTest {
    private val res = File("src/main/res")
    private val languages = listOf("hi", "mr", "gu", "bn", "ta", "te", "kn")
    private val placeholder = Regex("%(\\d+\\$)?[sd]")

    /** Translations may leave out the Devanagari or English cross-reference that only the English UI shows. */
    private val mayDropArgs = setOf("today_belongs", "fest_sankranti_d")

    private class Strings(val strings: Map<String, String>, val arrays: Map<String, Int>)

    private fun load(dir: String): Strings {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(res, "$dir/strings.xml"))
        val strings = doc.getElementsByTagName("string").let { n ->
            (0 until n.length).map { n.item(it) }.filter { it.attributes.getNamedItem("translatable")?.nodeValue != "false" }
                .associate { it.attributes.getNamedItem("name").nodeValue to it.textContent }
        }
        val arrays = doc.getElementsByTagName("string-array").let { n ->
            (0 until n.length).map { n.item(it) }.filter { it.attributes.getNamedItem("translatable")?.nodeValue != "false" }
                .associate { a -> a.attributes.getNamedItem("name").nodeValue to (0 until a.childNodes.length).count { a.childNodes.item(it).nodeName == "item" } }
        }
        return Strings(strings, arrays)
    }

    @Test fun everyLanguageHasEveryStringWithMatchingPlaceholders() {
        val en = load("values")
        val problems = mutableListOf<String>()
        for (lang in languages) {
            val t = load("values-$lang")
            (en.strings.keys - t.strings.keys).forEach { problems += "$lang: missing string $it" }
            (en.arrays.keys - t.arrays.keys).forEach { problems += "$lang: missing array $it" }
            en.arrays.forEach { (k, n) -> t.arrays[k]?.let { if (it != n) problems += "$lang: array $k has $it items, English has $n" } }
            en.strings.forEach { (k, v) ->
                val tv = t.strings[k] ?: return@forEach
                val want = placeholder.findAll(v).map { it.value }.toSet()
                val got = placeholder.findAll(tv).map { it.value }.toSet()
                if (got != want && !(k in mayDropArgs && want.containsAll(got))) problems += "$lang: $k has $got, English has $want"
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** R.array.karana order must match Names.karana(): 7 movable karanas, then Kimstughna, Shakuni, Chatushpada, Naga. */
    @Test fun karanaIndexMatchesKaranaNames() {
        val order = listOf("Bava", "Balava", "Kaulava", "Taitila", "Garaja", "Vanija", "Vishti (Bhadra)", "Kimstughna", "Shakuni", "Chatushpada", "Naga")
        for (k in 0 until 60) assertEquals("k=$k", Names.karana(k), order[Names.karanaIndex(k)])
    }
}
