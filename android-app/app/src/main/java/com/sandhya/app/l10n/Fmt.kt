package com.sandhya.app.l10n

import android.text.format.DateFormat
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.temporal.TemporalAccessor
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Locale-aware dates, times and numbers. Skeletons ("EEEE", "MMMMy", "jmm") are expanded to each language's own
 * pattern and word order, and digits follow the locale (Devanagari digits in Marathi, Bengali digits in Bengali,
 * as the platform's CLDR data prefers).
 */
object Fmt {
    private val cache = ConcurrentHashMap<Pair<String, Locale>, DateTimeFormatter>()

    fun formatter(skeleton: String, locale: Locale): DateTimeFormatter = cache.getOrPut(skeleton to locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
            .withDecimalStyle(DecimalStyle.of(locale))
    }

    fun date(t: TemporalAccessor, skeleton: String, locale: Locale): String = formatter(skeleton, locale).format(t)

    /** Clock time in the locale's preferred style (12-hour with its own AM/PM words across India). */
    fun time(t: TemporalAccessor, locale: Locale): String = date(t, "hmm", locale)

    fun num(n: Number, locale: Locale): String =
        NumberFormat.getIntegerInstance(locale).apply { isGroupingUsed = false }.format(n)

    fun percent(fraction: Double, locale: Locale): String = NumberFormat.getPercentInstance(locale).format(fraction)
}
