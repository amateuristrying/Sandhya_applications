package com.sandhya.app.ui.screens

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

private val FAST_TYPES = listOf(
    "Phalahar" to "Fruit, milk, nuts and vrat flours",
    "Nirjala" to "No food or water",
    "Ekabhukta" to "One sattvic meal",
    "Jala" to "Water only",
)

@Composable
fun FastingScreen(state: AppState, onBack: () -> Unit) {
    val p = pal
    val today = LocalDate.now()
    var burst by remember { mutableIntStateOf(0) }
    val upcoming by produceState<List<Observance>>(emptyList(), state.engine) {
        value = withContext(Dispatchers.Default) { state.engine.upcoming(today, 45).filter { it.fasting } }
    }
    val nextEkadashi = upcoming.firstOrNull { it.key == "ekadashi" }
    val parana by produceState<String?>(null, state.engine, nextEkadashi) {
        value = nextEkadashi?.let { withContext(Dispatchers.Default) { paranaWindow(state.engine, it.date) } }
    }
    val year = state.fastLog.filter { java.time.Instant.ofEpochMilli(it.startMs).atZone(java.time.ZoneId.systemDefault()).year == today.year }
    val hours = year.sumOf { (it.endMs - it.startMs) / 3_600_000.0 }

    Box {
        Paper {
            Column(Modifier.fillMaxSize()) {
                PageHeader("Fasting tracker", "Upavasa — to dwell near the divine", onBack)
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
                    ActiveFastCard(state, upcoming.firstOrNull { it.date == today }) { burst++ }
                    Gap(16.dp)
                    Row(Modifier.reveal(1), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Stat("Fasts in ${today.year}", year.size.toDouble(), "", Modifier.weight(1f))
                        Stat("Hours of tapas", hours, "h", Modifier.weight(1f))
                        Stat("Planned", state.observing.count { LocalDate.parse(it.substringAfter("@")) >= today }.toDouble(), "", Modifier.weight(1f))
                    }
                    if (nextEkadashi != null) {
                        Gap(16.dp)
                        SoftCard(Modifier.fillMaxWidth().reveal(2), color = p.gold.copy(alpha = 0.10f)) {
                            Eyebrow("Next Ekadashi", p.gold)
                            Gap(4.dp)
                            Text(nextEkadashi.name, style = serif(26.sp, p.ink, FontWeight.SemiBold))
                            Text(nextEkadashi.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")) + " · " + java.time.temporal.ChronoUnit.DAYS.between(today, nextEkadashi.date).let { n -> when (n) { 0L -> "today"; 1L -> "tomorrow"; else -> "in $n days" } },
                                style = sans(13.sp, p.inkSoft))
                            parana?.let {
                                Gap(10.dp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Glyph(G.SUN, 18.dp, p.gold); HGap(8.dp)
                                    Text("Parana (break fast): $it", style = sans(13.sp, p.ink, FontWeight.Medium))
                                }
                            }
                        }
                    }
                    Gap(22.dp)
                    Eyebrow("Upcoming vrats · tap to plan")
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
                                Text("${o.date.dayOfMonth}", style = serif(24.sp, p.ink, FontWeight.SemiBold, lineHeight = 24.sp))
                                Text(o.date.format(DateTimeFormatter.ofPattern("EEE")).uppercase(), style = sans(10.sp, p.muted, spacing = 1.sp))
                            }
                            HGap(12.dp)
                            Column(Modifier.weight(1f)) {
                                Text(o.name, style = serif(18.sp, p.ink, FontWeight.Medium), maxLines = 1)
                                Text(o.description, style = sans(12.sp, p.muted), maxLines = 2)
                            }
                            HGap(8.dp)
                            Box(Modifier.size(32.dp).pop(on, 1.2f).clip(CircleShape).background(bg).border(1.3.dp, p.ink, CircleShape), contentAlignment = Alignment.Center) {
                                if (on) Glyph(G.CHECK, 16.dp, p.onInk, stroke = 2.4f)
                            }
                        }
                    }
                    Gap(22.dp)
                    Eyebrow("Foods for a vrat")
                    Gap(8.dp)
                    SoftCard(Modifier.fillMaxWidth()) {
                        Text("Usually kept", style = serif(18.sp, p.leaf, FontWeight.SemiBold))
                        Text("Fruits, milk, curd, paneer, makhana, nuts, sabudana, potato & sweet potato, kuttu · singhara · rajgira · samak flours, sendha namak, ghee.",
                            style = sans(13.sp, p.inkSoft, lineHeight = 19.sp))
                        Gap(10.dp)
                        Text("Usually avoided", style = serif(18.sp, p.accent, FontWeight.SemiBold))
                        Text("Rice, wheat and other grains, lentils, onion, garlic, regular salt, alcohol and non-vegetarian food.",
                            style = sans(13.sp, p.inkSoft, lineHeight = 19.sp))
                        Gap(10.dp)
                        Text("Customs differ by family and region. If you are pregnant, diabetic, on medication or unwell, choose a gentle fast and check with your doctor.",
                            style = sans(11.sp, p.muted, lineHeight = 16.sp))
                    }
                    if (state.fastLog.isNotEmpty()) {
                        Gap(22.dp)
                        Eyebrow("Your fasts")
                        state.fastLog.take(10).forEach { f ->
                            val start = java.time.Instant.ofEpochMilli(f.startMs).atZone(java.time.ZoneId.systemDefault())
                            val mins = (f.endMs - f.startMs) / 60000
                            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Glyph(G.FLAME, 18.dp, p.saffron); HGap(10.dp)
                                Column(Modifier.weight(1f)) {
                                    Text(f.title, style = serif(17.sp, p.ink, FontWeight.Medium))
                                    Text("${start.format(DateTimeFormatter.ofPattern("d MMM, h:mm a"))} · ${f.type}", style = sans(12.sp, p.muted))
                                }
                                Text("${mins / 60}h ${mins % 60}m", style = sans(13.sp, p.ink, FontWeight.Medium))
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
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.activeFast) { while (state.activeFast != null) { now = System.currentTimeMillis(); delay(1000) } }
    SoftCard(Modifier.fillMaxWidth().reveal(0), padding = 20.dp) {
        AnimatedContent(state.activeFast, transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) }, label = "fast") { f ->
            if (f == null) Column {
                Eyebrow(if (todayVrat != null) "Today · ${todayVrat.name}" else "Begin a fast")
                Gap(6.dp)
                Text(if (todayVrat != null) "Keep today's vrat" else "Set an intention", style = serif(28.sp, p.ink, FontWeight.SemiBold))
                Gap(14.dp)
                Segmented(FAST_TYPES.map { it.first }, type) { type = it }
                Text(FAST_TYPES[type].second, style = sans(12.sp, p.muted), modifier = Modifier.padding(top = 8.dp, start = 6.dp))
                Gap(16.dp)
                InkButton("Begin fast", leading = G.FLAME) { state.beginFast(todayVrat?.name ?: "Personal vrat", FAST_TYPES[type].first) }
            } else Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                val elapsed = (now - f.startMs).coerceAtLeast(0)
                val h = elapsed / 3_600_000; val m = elapsed / 60_000 % 60; val s = elapsed / 1000 % 60
                Eyebrow("${f.type} · ${f.title}")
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
                        Text("%d:%02d:%02d".format(h, m, s), style = serif(40.sp, p.ink, FontWeight.SemiBold))
                        Text("of a 24-hour day", style = sans(11.sp, p.muted))
                    }
                }
                Gap(18.dp)
                InkButton("Break fast — I completed it") { state.endFast(keep = true); onComplete() }
                Gap(8.dp)
                OutlineButton("Cancel", height = 48.dp) { state.endFast(keep = false) }
            }
        }
    }
}

/** Ekadashi parana: next day after sunrise and after Hari Vasara (first quarter of Dwadashi), before Dwadashi ends. */
fun paranaWindow(engine: PanchangEngine, ekadashiDay: LocalDate): String? {
    val next = ekadashiDay.plusDays(1)
    val rise = engine.sunTimes(next).first
    val m = engine.lunarMonthAt(rise)
    val t = engine.tithiAt(rise)
    val dwadashi = if (t == 12 || t == 27) t else if (t == 11 || t == 26) t + 1 else return null
    val (ds, de) = engine.tithiWindow(m, dwadashi)
    val hariVasaraEnd = ds + (de - ds) / 4
    val start = maxOf(rise, hariVasaraEnd)
    val end = minOf(de, rise + (engine.sunTimes(next).second - rise) * 0.4)
    if (end <= start) return "after sunrise on ${next.format(DateTimeFormatter.ofPattern("d MMM"))}"
    val f = DateTimeFormatter.ofPattern("h:mm a")
    return "${next.format(DateTimeFormatter.ofPattern("EEE d MMM"))}, ${engine.zdt(start).format(f)} – ${engine.zdt(end).format(f)}"
}

