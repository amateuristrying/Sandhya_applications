package com.sandhya.app.ui.screens

import androidx.annotation.StringRes
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.sandhya.app.R
import com.sandhya.app.l10n.Fmt
import com.sandhya.app.l10n.Loc
import com.sandhya.app.l10n.Txt
import com.sandhya.app.l10n.currentLocale
import com.sandhya.app.l10n.str

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandhya.app.astro.Observance
import com.sandhya.app.astro.PanchangEngine
import com.sandhya.app.data.AppState
import com.sandhya.app.ui.components.ConfettiLayer
import com.sandhya.app.ui.components.Eyebrow
import com.sandhya.app.ui.components.G
import com.sandhya.app.ui.components.Gap
import com.sandhya.app.ui.components.Glyph
import com.sandhya.app.ui.components.HGap
import com.sandhya.app.ui.components.InkButton
import com.sandhya.app.ui.components.OutlineButton
import com.sandhya.app.ui.components.PageHeader
import com.sandhya.app.ui.components.Paper
import com.sandhya.app.ui.components.Segmented
import com.sandhya.app.ui.components.SoftCard
import com.sandhya.app.ui.motion.CountUp
import com.sandhya.app.ui.motion.pop
import com.sandhya.app.ui.motion.pressable
import com.sandhya.app.ui.motion.reveal
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Fast kinds: the English key is what gets stored in the fast log; labels and descriptions come from resources. */
private data class FastType(val key: String, @StringRes val label: Int, @StringRes val desc: Int)

private val FAST_TYPES = listOf(
    FastType("Phalahar", R.string.fast_phalahar, R.string.fast_phalahar_d),
    FastType("Nirjala", R.string.fast_nirjala, R.string.fast_nirjala_d),
    FastType("Ekabhukta", R.string.fast_ekabhukta, R.string.fast_ekabhukta_d),
    FastType("Jala", R.string.fast_jala, R.string.fast_jala_d),
)

/** The stored (English) type shown in the app language; unknown values are shown as saved. */
@Composable
private fun fastTypeLabel(key: String): String = FAST_TYPES.firstOrNull { it.key == key }?.let { stringResource(it.label) } ?: key

@Composable
fun FastingScreen(state: AppState, onBack: () -> Unit) {
    val p = pal
    val today = LocalDate.now()
    val locale = currentLocale()
    var burst by remember { mutableIntStateOf(0) }
    val upcoming by produceState<List<Observance>>(emptyList(), state.engine) {
        value = withContext(Dispatchers.Default) { state.engine.upcoming(today, 45).filter { it.fasting } }
    }
    val nextEkadashi = upcoming.firstOrNull { it.key == "ekadashi" }
    val parana by produceState<Loc?>(null, state.engine, nextEkadashi) {
        value = nextEkadashi?.let { withContext(Dispatchers.Default) { paranaWindow(state.engine, it.date) } }
    }
    val year = state.fastLog.filter { java.time.Instant.ofEpochMilli(it.startMs).atZone(java.time.ZoneId.systemDefault()).year == today.year }
    val hours = year.sumOf { (it.endMs - it.startMs) / 3_600_000.0 }

    Box {
        Paper {
            Column(Modifier.fillMaxSize()) {
                PageHeader(stringResource(R.string.fasting_title), stringResource(R.string.fasting_sub), onBack)
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
                    ActiveFastCard(state, upcoming.firstOrNull { it.date == today }) { burst++ }
                    Gap(16.dp)
                    Row(Modifier.reveal(1), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Stat(stringResource(R.string.fasts_in_year, Fmt.num(today.year, locale)), year.size.toDouble(), "", Modifier.weight(1f))
                        Stat(stringResource(R.string.hours_tapas), hours, stringResource(R.string.hours_suffix), Modifier.weight(1f))
                        Stat(stringResource(R.string.planned), state.observing.count { LocalDate.parse(it.substringAfter("@")) >= today }.toDouble(), "", Modifier.weight(1f))
                    }
                    if (nextEkadashi != null) {
                        Gap(16.dp)
                        SoftCard(Modifier.fillMaxWidth().reveal(2), color = p.gold.copy(alpha = 0.10f)) {
                            Eyebrow(stringResource(R.string.next_ekadashi), p.gold)
                            Gap(4.dp)
                            Text(nextEkadashi.name.str(), style = serif(26.sp, p.ink, FontWeight.SemiBold))
                            val n = java.time.temporal.ChronoUnit.DAYS.between(today, nextEkadashi.date).toInt()
                            Text(Fmt.date(nextEkadashi.date, "EEEEdMMMM", locale) + " · " + when (n) {
                                0 -> stringResource(R.string.day_today); 1 -> stringResource(R.string.day_tomorrow)
                                else -> pluralStringResource(R.plurals.in_days, n, n)
                            },
                                style = sans(13.sp, p.inkSoft))
                            parana?.let {
                                Gap(10.dp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Glyph(G.SUN, 18.dp, p.gold); HGap(8.dp)
                                    Text(stringResource(R.string.parana_line, it.str()), style = sans(13.sp, p.ink, FontWeight.Medium))
                                }
                            }
                        }
                    }
                    Gap(22.dp)
                    Eyebrow(stringResource(R.string.upcoming_vrats))
                    Gap(6.dp)
                    upcoming.forEachIndexed { i, o ->
                        val on = state.isObserving(o.key, o.date)
                        val bg by animateColorAsState(if (on) p.ink else p.surface, tween(220), label = "obs")
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 5.dp).reveal(i, step = 40, baseDelay = 150).clip(RoundedCornerShape(18.dp))
                                .background(p.surface).border(1.dp, p.line, RoundedCornerShape(18.dp))
                                .pressable(pressedScale = 0.98f) { state.toggleObserve(o.key, o.date) }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.widthIn(min = 46.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(Fmt.num(o.date.dayOfMonth, locale), style = serif(24.sp, p.ink, FontWeight.SemiBold, lineHeight = 24.sp))
                                Text(Fmt.date(o.date, "EEE", locale).uppercase(locale), style = sans(10.sp, p.muted, spacing = 1.sp))
                            }
                            HGap(12.dp)
                            Column(Modifier.weight(1f)) {
                                Text(o.name.str(), style = serif(18.sp, p.ink, FontWeight.Medium), maxLines = 1)
                                Text(o.description.str(), style = sans(12.sp, p.muted), maxLines = 2)
                            }
                            HGap(8.dp)
                            Box(Modifier.size(32.dp).pop(on, 1.2f).clip(CircleShape).background(bg).border(1.3.dp, p.ink, CircleShape), contentAlignment = Alignment.Center) {
                                if (on) Glyph(G.CHECK, 16.dp, p.onInk, stroke = 2.4f)
                            }
                        }
                    }
                    Gap(22.dp)
                    Eyebrow(stringResource(R.string.foods_title))
                    Gap(8.dp)
                    SoftCard(Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.usually_kept), style = serif(18.sp, p.leaf, FontWeight.SemiBold))
                        Text(stringResource(R.string.kept_list),
                            style = sans(13.sp, p.inkSoft, lineHeight = 19.sp))
                        Gap(10.dp)
                        Text(stringResource(R.string.usually_avoided), style = serif(18.sp, p.accent, FontWeight.SemiBold))
                        Text(stringResource(R.string.avoided_list),
                            style = sans(13.sp, p.inkSoft, lineHeight = 19.sp))
                        Gap(10.dp)
                        Text(stringResource(R.string.fasting_health_note),
                            style = sans(11.sp, p.muted, lineHeight = 16.sp))
                    }
                    if (state.fastLog.isNotEmpty()) {
                        Gap(22.dp)
                        Eyebrow(stringResource(R.string.your_fasts))
                        state.fastLog.take(10).forEach { f ->
                            val start = java.time.Instant.ofEpochMilli(f.startMs).atZone(java.time.ZoneId.systemDefault())
                            val mins = (f.endMs - f.startMs) / 60000
                            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Glyph(G.FLAME, 18.dp, p.saffron); HGap(10.dp)
                                Column(Modifier.weight(1f)) {
                                    Text(f.title, style = serif(17.sp, p.ink, FontWeight.Medium))
                                    Text("${Fmt.date(start, "dMMMhmma", locale)} · ${fastTypeLabel(f.type)}", style = sans(12.sp, p.muted))
                                }
                                Text(stringResource(R.string.duration_hm, mins / 60, mins % 60), style = sans(13.sp, p.ink, FontWeight.Medium))
                            }
                        }
                    }
                }
            }
        }
        ConfettiLayer(burst)
    }
}

@Composable
private fun Stat(label: String, value: Double, suffix: String, modifier: Modifier) {
    val p = pal
    SoftCard(modifier, padding = 14.dp) {
        CountUp(value, serif(30.sp, p.ink, FontWeight.SemiBold), suffix = suffix)
        Text(label, style = sans(11.sp, p.muted))
    }
}

@Composable
private fun ActiveFastCard(state: AppState, todayVrat: Observance?, onComplete: () -> Unit) {
    val p = pal
    var type by remember { mutableIntStateOf(0) }
    val locale = currentLocale()
    val personal = stringResource(R.string.personal_vrat)
    val todayVratName = todayVrat?.name?.str()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.activeFast) { while (state.activeFast != null) { now = System.currentTimeMillis(); delay(1000) } }
    SoftCard(Modifier.fillMaxWidth().reveal(0), padding = 20.dp) {
        AnimatedContent(state.activeFast, transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) }, label = "fast") { f ->
            if (f == null) Column {
                Eyebrow(if (todayVratName != null) stringResource(R.string.today_vrat, todayVratName) else stringResource(R.string.begin_a_fast))
                Gap(6.dp)
                Text(stringResource(if (todayVrat != null) R.string.keep_todays_vrat else R.string.set_intention), style = serif(28.sp, p.ink, FontWeight.SemiBold))
                Gap(14.dp)
                Segmented(FAST_TYPES.map { stringResource(it.label) }, type) { type = it }
                Text(stringResource(FAST_TYPES[type].desc), style = sans(12.sp, p.muted), modifier = Modifier.padding(top = 8.dp, start = 6.dp))
                Gap(16.dp)
                InkButton(stringResource(R.string.begin_fast), leading = G.FLAME) { state.beginFast(todayVratName ?: personal, FAST_TYPES[type].key) }
            } else Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                val elapsed = (now - f.startMs).coerceAtLeast(0)
                val h = elapsed / 3_600_000; val m = elapsed / 60_000 % 60; val s = elapsed / 1000 % 60
                Eyebrow("${fastTypeLabel(f.type)} · ${f.title}")
                Gap(14.dp)
                Box(contentAlignment = Alignment.Center) {
                    val frac = ((elapsed / 3_600_000.0) / 24.0).toFloat().coerceIn(0f, 1f)
                    Canvas(Modifier.size(190.dp)) {
                        val sw = 10.dp.toPx()
                        val d = size.width - sw
                        drawArc(p.line, 0f, 360f, false, Offset(sw / 2, sw / 2), Size(d, d), style = Stroke(sw))
                        drawArc(p.saffron, -90f, 360f * frac, false, Offset(sw / 2, sw / 2), Size(d, d), style = Stroke(sw, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(String.format(locale, "%d:%02d:%02d", h, m, s), style = serif(40.sp, p.ink, FontWeight.SemiBold))
                        Text(stringResource(R.string.of_24h), style = sans(11.sp, p.muted))
                    }
                }
                Gap(18.dp)
                InkButton(stringResource(R.string.break_fast)) { state.endFast(keep = true); onComplete() }
                Gap(8.dp)
                OutlineButton(stringResource(R.string.cancel), height = 48.dp) { state.endFast(keep = false) }
            }
        }
    }
}

/** Ekadashi parana: next day after sunrise and after Hari Vasara (first quarter of Dwadashi), before Dwadashi ends. */
fun paranaWindow(engine: PanchangEngine, ekadashiDay: LocalDate): Loc? {
    val next = ekadashiDay.plusDays(1)
    val rise = engine.sunTimes(next).first
    val m = engine.lunarMonthAt(rise)
    val t = engine.tithiAt(rise)
    val dwadashi = if (t == 12 || t == 27) t else if (t == 11 || t == 26) t + 1 else return null
    val (ds, de) = engine.tithiWindow(m, dwadashi)
    val hariVasaraEnd = ds + (de - ds) / 4
    val start = maxOf(rise, hariVasaraEnd)
    val end = minOf(de, rise + (engine.sunTimes(next).second - rise) * 0.4)
    if (end <= start) return Txt(R.string.parana_after_sunrise, DateLoc(next, "dMMM"))
    return ParanaLoc(next, engine.zdt(start), engine.zdt(end))
}

/** A date formatted with the app language's own pattern for [skeleton]. */
private class DateLoc(val t: java.time.temporal.TemporalAccessor, val skeleton: String) : Loc {
    override fun resolve(r: android.content.res.Resources) = Fmt.date(t, skeleton, r.configuration.locales[0])
}

private class ParanaLoc(val day: LocalDate, val from: java.time.ZonedDateTime, val to: java.time.ZonedDateTime) : Loc {
    override fun resolve(r: android.content.res.Resources): String {
        val l = r.configuration.locales[0]
        return "${Fmt.date(day, "EEEdMMM", l)}, ${Fmt.time(from, l)} – ${Fmt.time(to, l)}"
    }
}

