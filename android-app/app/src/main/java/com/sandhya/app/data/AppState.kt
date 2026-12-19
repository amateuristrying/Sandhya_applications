package com.sandhya.app.data

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.sandhya.app.alarm.AlarmScheduler
import com.sandhya.app.astro.Convention
import com.sandhya.app.astro.PLACES
import com.sandhya.app.astro.PanchangEngine
import com.sandhya.app.astro.Place
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

enum class ThemeMode { LIGHT, DARK, SYSTEM }

/** Longest name the welcome screen and Settings accept. */
const val NAME_MAX = 40

data class Settings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val placeId: String = "ujjain",
    val purnimanta: Boolean = true,
    /** Festival-date tradition the person picked; null follows the city ([Convention.forPlace]). */
    val convention: Convention? = null,
    val festivalReminders: Boolean = false,
    val socials: Map<String, String> = emptyMap(),
)

data class Alarm(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String,
    val songId: String,
    val days: Set<Int>,     // 1 = Monday … 7 = Sunday; empty = once
    val enabled: Boolean,
)

data class AstroProfile(val rashi: Int, val source: String) // "chosen" or "birth"

data class FastLog(val id: Long, val title: String, val type: String, val startMs: Long, val endMs: Long)
data class ActiveFast(val title: String, val type: String, val startMs: Long)

/** All user state; persisted as JSON in SharedPreferences (nothing leaves the device). */
/** The Panchang engine for the chosen city and festival tradition. */
fun engineFor(s: Settings): PanchangEngine {
    val place = PLACES.firstOrNull { it.id == s.placeId } ?: PLACES.first()
    return PanchangEngine(place, s.convention ?: Convention.forPlace(place))
}

/** [engineFor] from the saved settings JSON, for code that runs without the app open (alarms, boot). */
fun engineFor(saved: JSONObject?): PanchangEngine {
    val place = PLACES.firstOrNull { it.id == saved?.optString("placeId") } ?: PLACES.first()
    val c = Convention.entries.firstOrNull { it.name == saved?.optString("convention") }
    return PanchangEngine(place, c ?: Convention.forPlace(place))
}

class AppState(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("sandhya", Context.MODE_PRIVATE)

    /** The name given on the welcome screen, or null before the first visit. It never leaves the phone. */
    var name by mutableStateOf<String?>(null); private set
    var settings by mutableStateOf(Settings()); private set
    var alarms by mutableStateOf<List<Alarm>>(emptyList()); private set
    var astro by mutableStateOf<AstroProfile?>(null); private set
    var observing by mutableStateOf<Set<String>>(emptySet()); private set   // "key@date" vrats the user plans to keep
    var fastLog by mutableStateOf<List<FastLog>>(emptyList()); private set
    var activeFast by mutableStateOf<ActiveFast?>(null); private set

    var engine by mutableStateOf(PanchangEngine(PLACES.first())); private set
    val place: Place get() = engine.place

    init { load() }

    private fun load() {
        // 1.0.0 kept a profile (name, email, phone) and 1.0.1 only an "entered" flag. Keep the 1.0.0 name, so those
        // people are welcomed back by it, and drop the rest: the email and phone are not used anywhere.
        prefs.getString("profile", null)?.let { s ->
            val old = runCatching { JSONObject(s).optString("name").trim().take(NAME_MAX) }.getOrDefault("")
            prefs.edit().apply { if (old.isNotEmpty() && !prefs.contains("name")) putString("name", old) }.remove("profile").apply()
        }
        if (prefs.contains("entered")) prefs.edit().remove("entered").apply()
        name = prefs.getString("name", null)?.takeIf { it.isNotBlank() }
        prefs.getString("settings", null)?.let { s ->
            val o = JSONObject(s)
            val soc = o.optJSONObject("socials")
            settings = Settings(
                theme = runCatching { ThemeMode.valueOf(o.optString("theme")) }.getOrDefault(ThemeMode.SYSTEM),
                placeId = o.optString("placeId", "ujjain"),
                purnimanta = o.optBoolean("purnimanta", true),
                convention = Convention.entries.firstOrNull { it.name == o.optString("convention") },
                festivalReminders = o.optBoolean("festivalReminders", false),
                socials = soc?.keys()?.asSequence()?.associateWith { soc.optString(it) } ?: emptyMap(),
            )
        }
        alarms = prefs.getString("alarms", null)?.let { s ->
            val a = JSONArray(s)
            List(a.length()) { i ->
                val o = a.getJSONObject(i)
                val d = o.optJSONArray("days")
                Alarm(o.getInt("id"), o.getInt("hour"), o.getInt("minute"), o.optString("label"), o.optString("songId"),
                    if (d == null) emptySet() else List(d.length()) { d.getInt(it) }.toSet(), o.optBoolean("enabled", true))
            }
        } ?: emptyList()
        astro = prefs.getString("astro", null)?.let { JSONObject(it).let { o -> AstroProfile(o.getInt("rashi"), o.optString("source")) } }
        observing = prefs.getStringSet("observing", emptySet())!!.toSet()
        fastLog = prefs.getString("fastLog", null)?.let { s ->
            val a = JSONArray(s)
            List(a.length()) { i -> a.getJSONObject(i).let { FastLog(it.getLong("id"), it.optString("title"), it.optString("type"), it.getLong("start"), it.getLong("end")) } }
        } ?: emptyList()
        activeFast = prefs.getString("activeFast", null)?.let { JSONObject(it).let { o -> ActiveFast(o.optString("title"), o.optString("type"), o.getLong("start")) } }
        engine = engineFor(settings)
    }

    // ── Name ──
    fun saveName(n: String) {
        val clean = n.trim().take(NAME_MAX)
        if (clean.isEmpty() || clean == name) return
        name = clean
        prefs.edit().putString("name", clean).apply()
    }

    // ── Settings ──
    fun updateSettings(s: Settings) {
        val engineChanged = s.placeId != settings.placeId || s.convention != settings.convention
        settings = s
        prefs.edit().putString("settings", JSONObject().apply {
            put("theme", s.theme.name); put("placeId", s.placeId); put("purnimanta", s.purnimanta)
            s.convention?.let { put("convention", it.name) }
            put("festivalReminders", s.festivalReminders)
            put("socials", JSONObject().apply { s.socials.forEach { (k, v) -> put(k, v) } })
        }.toString()).apply()
        if (engineChanged) engine = engineFor(s)
        AlarmScheduler.syncFestivalReminders(getApplication(), engine, s.festivalReminders)
    }

    // ── Alarms ──
    private fun saveAlarms(list: List<Alarm>) {
        alarms = list.sortedBy { it.hour * 60 + it.minute }
        prefs.edit().putString("alarms", JSONArray().apply {
            alarms.forEach { a ->
                put(JSONObject().put("id", a.id).put("hour", a.hour).put("minute", a.minute).put("label", a.label)
                    .put("songId", a.songId).put("days", JSONArray(a.days.toList())).put("enabled", a.enabled))
            }
        }.toString()).apply()
    }

    fun upsertAlarm(a: Alarm) {
        saveAlarms(alarms.filter { it.id != a.id } + a)
        AlarmScheduler.schedule(getApplication(), a)
    }

    fun deleteAlarm(a: Alarm) {
        AlarmScheduler.cancel(getApplication(), a.id)
        saveAlarms(alarms.filter { it.id != a.id })
    }

    fun nextAlarmId(): Int = (alarms.maxOfOrNull { it.id } ?: 100) + 1

    // ── Astro ──
    fun saveAstro(a: AstroProfile?) {
        astro = a
        if (a == null) prefs.edit().remove("astro").apply()
        else prefs.edit().putString("astro", JSONObject().put("rashi", a.rashi).put("source", a.source).toString()).apply()
    }

    // ── Fasting ──
    fun toggleObserve(key: String, date: LocalDate) {
        val id = "$key@$date"
        observing = if (id in observing) observing - id else observing + id
        prefs.edit().putStringSet("observing", observing).apply()
    }

    fun isObserving(key: String, date: LocalDate) = "$key@$date" in observing

    fun beginFast(title: String, type: String) {
        val f = ActiveFast(title, type, System.currentTimeMillis())
        activeFast = f
        prefs.edit().putString("activeFast", JSONObject().put("title", f.title).put("type", f.type).put("start", f.startMs).toString()).apply()
    }

    fun endFast(keep: Boolean) {
        val f = activeFast ?: return
        if (keep) {
            fastLog = listOf(FastLog(System.currentTimeMillis(), f.title, f.type, f.startMs, System.currentTimeMillis())) + fastLog
            prefs.edit().putString("fastLog", JSONArray().apply {
                fastLog.forEach { put(JSONObject().put("id", it.id).put("title", it.title).put("type", it.type).put("start", it.startMs).put("end", it.endMs)) }
            }.toString()).apply()
        }
        activeFast = null
        prefs.edit().remove("activeFast").apply()
    }
}
