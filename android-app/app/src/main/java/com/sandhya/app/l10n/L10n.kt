package com.sandhya.app.l10n

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.LocaleListCompat
import java.util.Locale

/**
 * Text that is resolved against the app's language only when it is shown. The Panchang engine and festival rules
 * produce these instead of finished strings, so they stay free of Android and never go stale after a language switch.
 */
fun interface Loc {
    fun resolve(r: Resources): String
}

/** A string resource; args may themselves be [Loc]s and are resolved first. */
class Txt(@StringRes val id: Int, vararg val args: Any) : Loc {
    override fun resolve(r: Resources): String =
        if (args.isEmpty()) r.getString(id)
        else r.getString(id, *Array(args.size) { i -> args[i].let { if (it is Loc) it.resolve(r) else it } })
}

/** One entry of a string-array: Sanskrit terms (tithi, nakshatra, rashi…) kept in each language's own script. */
class Term(@ArrayRes val array: Int, val index: Int) : Loc {
    override fun resolve(r: Resources): String = r.getStringArray(array)[index]
}

@Composable
@ReadOnlyComposable
fun Loc.str(): String {
    LocalConfiguration.current // re-read when the language changes
    return resolve(LocalContext.current.resources)
}

@Composable
@ReadOnlyComposable
fun term(@ArrayRes array: Int, index: Int): String = Term(array, index).str()

@Composable
@ReadOnlyComposable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

/** True when the UI language is English, where we also show Devanagari alongside the transliteration. */
@Composable
@ReadOnlyComposable
fun isEnglishUi(): Boolean = currentLocale().language == "en"

data class Language(val tag: String, val native: String, val english: String)

/**
 * The app language, stored by AppCompat's per-app locale support: on Android 13+ the system keeps it (and lists it
 * under Settings › Apps › Sandhya › Language); below 13 AppCompat persists it for us. We also mirror it to our own
 * prefs so alarms and notifications, which run without an Activity, can speak the same language.
 */
object Lang {
    val ALL = listOf(
        Language("en", "English", "English"),
        Language("hi", "हिन्दी", "Hindi"),
        Language("mr", "मराठी", "Marathi"),
        Language("gu", "ગુજરાતી", "Gujarati"),
        Language("bn", "বাংলা", "Bengali"),
        Language("ta", "தமிழ்", "Tamil"),
        Language("te", "తెలుగు", "Telugu"),
        Language("kn", "ಕನ್ನಡ", "Kannada"),
    )

    private const val PREFS = "sandhya"
    private const val KEY = "language"

    /** The chosen language tag, or "" to follow the phone. */
    fun chosen(): String = AppCompatDelegate.getApplicationLocales().get(0)?.language
        ?.takeIf { tag -> ALL.any { it.tag == tag } } ?: ""

    fun choose(ctx: Context, tag: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, tag).apply()
        AppCompatDelegate.setApplicationLocales(
            if (tag.isEmpty()) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag)
        )
    }

    /** Resources in the app language for code that runs outside an Activity. */
    fun resources(ctx: Context): Resources {
        if (Build.VERSION.SDK_INT >= 33) return ctx.resources // the system applies the per-app locale to every context
        val tag = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "") ?: ""
        if (tag.isEmpty()) return ctx.resources
        return withLocale(ctx, Locale.forLanguageTag(tag))
    }

    /** English resources: the curated AI library and festival matching understand English names. */
    fun english(ctx: Context): Resources = withLocale(ctx, Locale.ENGLISH)

    private fun withLocale(ctx: Context, locale: Locale): Resources {
        val conf = Configuration(ctx.resources.configuration).apply { setLocale(locale) }
        return ctx.createConfigurationContext(conf).resources
    }
}
