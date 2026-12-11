package com.sandhya.app.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimeInputDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.sandhya.app.R
import com.sandhya.app.alarm.AlarmScheduler
import com.sandhya.app.l10n.Fmt
import com.sandhya.app.l10n.currentLocale
import com.sandhya.app.l10n.placeName
import com.sandhya.app.data.Alarm
import com.sandhya.app.data.AppState
import com.sandhya.app.data.SONGS
import com.sandhya.app.data.Song
import com.sandhya.app.ui.components.Eyebrow
import com.sandhya.app.ui.components.Field
import com.sandhya.app.ui.components.G
import com.sandhya.app.ui.components.Gap
import com.sandhya.app.ui.components.Glyph
import com.sandhya.app.ui.components.HGap
import com.sandhya.app.ui.components.IconButton
import com.sandhya.app.ui.components.InkButton
import com.sandhya.app.ui.components.PageHeader
import com.sandhya.app.ui.components.Paper
import com.sandhya.app.ui.components.PaperSheet
import com.sandhya.app.ui.components.SandhyaSwitch
import com.sandhya.app.ui.components.SoftCard
import com.sandhya.app.ui.components.TextLink
import com.sandhya.app.ui.motion.pressable
import com.sandhya.app.ui.motion.reveal
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Monday-first single-letter (narrow) weekday names in the app language. */
@Composable
private fun dayLetters(): List<Pair<Int, String>> {
    val locale = currentLocale()
    return (1..7).map { it to java.time.DayOfWeek.of(it).getDisplayName(java.time.format.TextStyle.NARROW, locale) }
}

@Composable
fun AlarmsScreen(state: AppState, onBack: () -> Unit) {
    val p = pal
    val ctx = LocalContext.current
    val locale = currentLocale()
    val defaultLabel = stringResource(R.string.default_alarm_label)
    var editing by remember { mutableStateOf<Alarm?>(null) }
    var exactOk by remember { mutableStateOf(AlarmScheduler.canExact(ctx)) }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val tomorrow by produceState<com.sandhya.app.astro.DayPanchang?>(null, state.engine) {
        value = withContext(Dispatchers.Default) { state.engine.day(LocalDate.now().plusDays(1)) }
    }

    fun ensurePermissions() {
        if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        exactOk = AlarmScheduler.canExact(ctx)
    }

    Paper {
        Column(Modifier.fillMaxSize()) {
            PageHeader(stringResource(R.string.alarms_title), stringResource(R.string.alarms_sub), onBack) {
                IconButton(G.PLUS, bg = p.ink, tint = p.onInk) {
                    ensurePermissions()
                    editing = Alarm(state.nextAlarmId(), 5, 30, defaultLabel, SONGS.first().id, setOf(1, 2, 3, 4, 5, 6, 7), true)
                }
            }
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
                tomorrow?.let { d ->
                    Eyebrow(stringResource(R.string.sacred_tomorrow, placeName(state.place)))
                    Gap(10.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(
                            Triple(stringResource(R.string.lbl_brahma), d.brahmaMuhurta.start.toLocalTime(), G.LOTUS),
                            Triple(stringResource(R.string.lbl_sunrise), d.sunrise.toLocalTime(), G.SUN),
                            Triple(stringResource(R.string.lbl_sandhya_evening), d.sunset.toLocalTime().minusMinutes(15), G.MOON),
                        ).forEachIndexed { i, (label, t, g) ->
                            Column(
                                Modifier.weight(1f).reveal(i, step = 70).clip(RoundedCornerShape(20.dp)).background(p.surface)
                                    .border(1.dp, p.line, RoundedCornerShape(20.dp))
                                    .pressable {
                                        ensurePermissions()
                                        editing = Alarm(state.nextAlarmId(), t.hour, t.minute, label, if (i == 0) "bells" else "gayatri", emptySet(), true)
                                    }.padding(12.dp),
                            ) {
                                Glyph(g, 22.dp, p.accent)
                                Gap(8.dp)
                                Text(Fmt.time(t, locale), style = serif(20.sp, p.ink, FontWeight.SemiBold))
                                Text(label, style = sans(11.sp, p.muted))
                            }
                        }
                    }
                    Gap(24.dp)
                }
                if (!exactOk && Build.VERSION.SDK_INT >= 31) {
                    SoftCard(Modifier.fillMaxWidth(), color = p.saffron.copy(alpha = 0.10f)) {
                        Text(stringResource(R.string.exact_title), style = serif(19.sp, p.ink, FontWeight.SemiBold))
                        Text(stringResource(R.string.exact_body), style = sans(13.sp, p.inkSoft))
                        TextLink(stringResource(R.string.open_settings)) {
                            ctx.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}")))
                        }
                    }
                    Gap(18.dp)
                }
                Eyebrow(stringResource(R.string.your_alarms))
                Gap(8.dp)
                if (state.alarms.isEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Glyph(G.ALARM, 40.dp, p.muted)
                        Gap(10.dp)
                        Text(stringResource(R.string.no_alarms), style = serif(22.sp, p.ink))
                        Text(stringResource(R.string.no_alarms_hint), style = sans(13.sp, p.muted))
                    }
                }
                state.alarms.forEachIndexed { i, a ->
                    AlarmRow(a, Modifier.reveal(i, step = 60), onToggle = { state.upsertAlarm(a.copy(enabled = it)) }) { editing = a }
                }
                Gap(18.dp)
                Text(stringResource(R.string.tracks_note),
                    style = sans(11.sp, p.muted, lineHeight = 16.sp))
            }
        }
    }
    editing?.let { a ->
        AlarmEditor(a, isNew = state.alarms.none { it.id == a.id },
            onDismiss = { editing = null },
            onDelete = { state.deleteAlarm(a); editing = null },
            onSave = { state.upsertAlarm(it); editing = null })
    }
}

@Composable
private fun AlarmRow(a: Alarm, modifier: Modifier, onToggle: (Boolean) -> Unit, onClick: () -> Unit) {
    val p = pal
    val ink by animateColorAsState(if (a.enabled) p.ink else p.muted, tween(250), label = "alarm")
    val t = LocalTime.of(a.hour, a.minute)
    val song = SONGS.firstOrNull { it.id == a.songId }
    val next = if (a.enabled) AlarmScheduler.nextTrigger(a) else null
    val locale = currentLocale()
    // Split the localized time into clock and day-period so the period can sit smaller beside it, in either order.
    val full = Fmt.time(t, locale)
    val period = Fmt.date(t, "a", locale)
    val clock = full.replace(period, "").trim()
    SoftCard(modifier.fillMaxWidth().padding(vertical = 6.dp).pressable(pressedScale = 0.98f, onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(clock, style = serif(44.sp, ink, FontWeight.Medium, lineHeight = 44.sp))
                    HGap(4.dp)
                    Text(period, style = sans(14.sp, ink), modifier = Modifier.padding(bottom = 6.dp))
                }
                Text(a.label, style = sans(14.sp, ink, FontWeight.Medium))
                Text("♪ ${song?.let { stringResource(it.title) } ?: "—"}", style = sans(12.sp, p.muted))
            }
            SandhyaSwitch(a.enabled, onToggle)
        }
        Gap(10.dp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            dayLetters().forEach { (d, l) ->
                Text(l, style = sans(12.sp, if (d in a.days) p.accent else p.line, FontWeight.SemiBold), modifier = Modifier.width(16.dp))
            }
            Box(Modifier.weight(1f))
            if (next != null) Text(untilText(next), style = sans(11.sp, p.muted))
        }
    }
}

@Composable
private fun untilText(next: LocalDateTime): String {
    val d = Duration.between(LocalDateTime.now(), next)
    val h = d.toHours(); val m = d.toMinutes() % 60
    return if (h > 0) stringResource(R.string.in_hm, h, m) else stringResource(R.string.in_m, m)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlarmEditor(a: Alarm, isNew: Boolean, onDismiss: () -> Unit, onDelete: () -> Unit, onSave: (Alarm) -> Unit) {
    val p = pal
    val tp = rememberTimePickerState(a.hour, a.minute, is24Hour = false)
    var label by remember { mutableStateOf(a.label) }
    var song by remember { mutableStateOf(a.songId) }
    var days by remember { mutableStateOf(a.days) }
    var playing by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(playing) { if (playing != null) { kotlinx.coroutines.delay(4000); playing = null } }

    PaperSheet(onDismiss) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(if (isNew) R.string.new_alarm else R.string.edit_alarm), style = serif(30.sp, p.ink), modifier = Modifier.weight(1f))
                if (!isNew) IconButton(G.TRASH, tint = p.accent, onClick = onDelete)
            }
            Gap(10.dp)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TimeInput(
                    tp,
                    colors = TimeInputDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent, periodSelectorBorderColor = p.line, periodSelectorSelectedContainerColor = p.ink, periodSelectorSelectedContentColor = p.onInk, periodSelectorContainerColor = p.surface, periodSelectorContentColor = p.inkSoft, timeTextFieldColors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(focusedContainerColor = p.surface2, unfocusedContainerColor = p.surface2, focusedTextColor = p.ink, unfocusedTextColor = p.ink, focusedBorderColor = p.ink, unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent, cursorColor = p.accent)),
                )
            }
            Eyebrow(stringResource(R.string.repeat))
            Gap(8.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                dayLetters().forEach { (d, l) ->
                    val on = d in days
                    val bg by animateColorAsState(if (on) p.ink else p.surface2, tween(200), label = "day")
                    Box(Modifier.size(38.dp).clip(CircleShape).background(bg).pressable(pressedScale = 0.88f) { days = if (on) days - d else days + d },
                        contentAlignment = Alignment.Center) { Text(l, style = sans(14.sp, if (on) p.onInk else p.inkSoft, FontWeight.Medium)) }
                }
            }
            Text(stringResource(if (days.isEmpty()) R.string.rings_once else if (days.size == 7) R.string.every_day else R.string.selected_days), style = sans(12.sp, p.muted), modifier = Modifier.padding(top = 6.dp))
            Gap(18.dp)
            Eyebrow(stringResource(R.string.label))
            Gap(8.dp)
            Field(label, { label = it }, stringResource(R.string.default_alarm_label))
            Gap(18.dp)
            Eyebrow(stringResource(R.string.wake_to))
            Gap(6.dp)
            SONGS.forEach { s -> SongRow(s, s.id == song, playing == s.id, onPlay = { playing = if (playing == s.id) null else s.id }) { song = s.id } }
            Gap(18.dp)
            InkButton(stringResource(R.string.save_alarm)) {
                onSave(a.copy(hour = tp.hour, minute = tp.minute, label = label.trim(), songId = song, days = days, enabled = true))
            }
        }
    }
}

@Composable
private fun SongRow(s: Song, selected: Boolean, playing: Boolean, onPlay: () -> Unit, onSelect: () -> Unit) {
    val p = pal
    val bg by animateColorAsState(if (selected) p.surface2 else androidx.compose.ui.graphics.Color.Transparent, tween(200), label = "song")
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(bg).pressable(pressedScale = 0.98f, onClick = onSelect)
            .padding(horizontal = 10.dp, vertical = 10.dp).animateContentSize(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(if (playing) p.accent else p.surface).border(1.dp, p.line, CircleShape)
            .pressable(pressedScale = 0.85f, onClick = onPlay), contentAlignment = Alignment.Center) {
            Glyph(if (playing) G.PAUSE else G.PLAY, 16.dp, if (playing) p.onInk else p.ink)
        }
        HGap(12.dp)
        Column(Modifier.weight(1f)) {
            Text(stringResource(s.title), style = serif(18.sp, p.ink, FontWeight.Medium))
            if (playing) Equalizer() else Text("${stringResource(s.subtitle)} · ${s.minutes}", style = sans(12.sp, p.muted))
        }
        if (selected) Glyph(G.CHECK, 20.dp, p.accent, stroke = 2.2f)
    }
}

/** Animated bars shown while previewing (placeholder until audio ships). */
@Composable
private fun Equalizer() {
    val p = pal
    val t = rememberInfiniteTransition(label = "eq")
    Row(Modifier.height(16.dp), verticalAlignment = Alignment.Bottom) {
        repeat(14) { i ->
            val h by t.animateFloat(0.2f, 1f, infiniteRepeatable(tween(300 + (i * 97) % 380), RepeatMode.Reverse), label = "b$i")
            Box(Modifier.padding(end = 2.dp).width(3.dp).height((16 * h).dp).clip(RoundedCornerShape(2.dp)).background(p.accent.copy(alpha = 0.8f)))
        }
        HGap(6.dp)
        Text(stringResource(R.string.preview), style = sans(11.sp, p.muted))
    }
}
