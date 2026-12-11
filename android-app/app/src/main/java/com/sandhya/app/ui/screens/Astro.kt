package com.sandhya.app.ui.screens

import androidx.compose.ui.res.stringResource
import com.sandhya.app.R
import com.sandhya.app.data.Verdict
import com.sandhya.app.l10n.Fmt
import com.sandhya.app.l10n.currentLocale
import com.sandhya.app.l10n.isEnglishUi
import com.sandhya.app.l10n.placeName
import com.sandhya.app.l10n.placeRegion
import com.sandhya.app.l10n.str
import com.sandhya.app.l10n.term

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimeInputDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandhya.app.astro.Astro
import com.sandhya.app.astro.Names
import com.sandhya.app.astro.PLACES
import com.sandhya.app.data.AppState
import com.sandhya.app.data.AstroProfile
import com.sandhya.app.data.CHANDRA_BALA
import com.sandhya.app.data.DAY_LORD
import com.sandhya.app.data.RASHI_LORD
import com.sandhya.app.ui.components.ChoiceRow
import com.sandhya.app.ui.components.Eyebrow
import com.sandhya.app.ui.components.G
import com.sandhya.app.ui.components.Gap
import com.sandhya.app.ui.components.Glyph
import com.sandhya.app.ui.components.HGap
import com.sandhya.app.ui.components.InkButton
import com.sandhya.app.ui.components.OutlineButton
import com.sandhya.app.ui.components.PageHeader
import com.sandhya.app.ui.components.Paper
import com.sandhya.app.ui.components.PaperSheet
import com.sandhya.app.ui.components.SoftCard
import com.sandhya.app.ui.components.Tag
import com.sandhya.app.ui.components.TextLink
import com.sandhya.app.ui.motion.pressable
import com.sandhya.app.ui.motion.reveal
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.floor

@Composable
fun AstroScreen(state: AppState, onBack: () -> Unit) {
    val p = pal
    var picking by remember { mutableStateOf(false) }
    Paper {
        Column(Modifier.fillMaxSize()) {
            PageHeader(stringResource(R.string.astro_title), stringResource(R.string.astro_sub), onBack)
            AnimatedContent(state.astro, transitionSpec = { (fadeIn(tween(450)) + scaleIn(tween(450), initialScale = 0.97f)) togetherWith fadeOut(tween(200)) }, label = "astro") { a ->
                if (a == null) RashiOnboarding(state) else Guidance(state, a) { picking = true }
            }
        }
    }
    if (picking) PaperSheet({ picking = false }) {
        Column(Modifier.padding(horizontal = 18.dp).padding(bottom = 20.dp)) {
            Text(stringResource(R.string.change_rashi), style = serif(28.sp, p.ink), modifier = Modifier.padding(horizontal = 8.dp))
            Gap(8.dp)
            RashiGrid(state.astro?.rashi) { state.saveAstro(AstroProfile(it, "chosen")); picking = false }
            Gap(10.dp)
            TextLink(stringResource(R.string.forget_rashi), modifier = Modifier.padding(horizontal = 8.dp)) { state.saveAstro(null); picking = false }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RashiOnboarding(state: AppState) {
    val p = pal
    var mode by remember { mutableStateOf(0) } // 0 choose, 1 birth details
    val date = rememberDatePickerState(initialSelectedDateMillis = LocalDate.of(1995, 1, 1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli())
    val time = rememberTimePickerState(6, 0, is24Hour = false)
    var place by remember { mutableStateOf(PLACES.first()) }
    var placeOpen by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text(stringResource(R.string.rashi_intro), style = sans(15.sp, p.inkSoft, lineHeight = 22.sp))
        Gap(18.dp)
        com.sandhya.app.ui.components.Segmented(listOf(stringResource(R.string.know_rashi), stringResource(R.string.from_birth)), mode) { mode = it }
        Gap(18.dp)
        AnimatedContent(mode, transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) }, label = "mode") { m ->
            if (m == 0) RashiGrid(null) { state.saveAstro(AstroProfile(it, "chosen")) }
            else Column {
                DatePicker(date, showModeToggle = false, title = null, headline = null,
                    colors = DatePickerDefaults.colors(containerColor = Color.Transparent, selectedDayContainerColor = p.ink, selectedDayContentColor = p.onInk,
                        todayDateBorderColor = p.accent, dayContentColor = p.ink, weekdayContentColor = p.muted, navigationContentColor = p.ink,
                        yearContentColor = p.ink, selectedYearContainerColor = p.ink, selectedYearContentColor = p.onInk, subheadContentColor = p.inkSoft))
                Eyebrow(stringResource(R.string.time_of_birth))
                Gap(8.dp)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimeInput(time, colors = TimeInputDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent, periodSelectorBorderColor = p.line, periodSelectorSelectedContainerColor = p.ink, periodSelectorSelectedContentColor = p.onInk, periodSelectorContainerColor = p.surface, periodSelectorContentColor = p.inkSoft, timeTextFieldColors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(focusedContainerColor = p.surface2, unfocusedContainerColor = p.surface2, focusedTextColor = p.ink, unfocusedTextColor = p.ink, focusedBorderColor = p.ink, unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent, cursorColor = p.accent)))
                }
                Eyebrow(stringResource(R.string.place_of_birth))
                Gap(8.dp)
                OutlineButton("${placeName(place)}, ${placeRegion(place)}", leading = G.PIN) { placeOpen = true }
                Gap(18.dp)
                InkButton(stringResource(R.string.find_rashi)) {
                    val day = date.selectedDateMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() } ?: return@InkButton
                    val instant = day.atTime(LocalTime.of(time.hour, time.minute)).atZone(place.zoneId).toInstant()
                    val r = floor(Astro.siderealMoon(Astro.jd(instant)) / 30).toInt()
                    state.saveAstro(AstroProfile(r, "birth"))
                }
                Gap(8.dp)
                Text(stringResource(R.string.rashi_calc_note), style = sans(11.sp, p.muted))
            }
        }
    }
    if (placeOpen) PaperSheet({ placeOpen = false }) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp).padding(bottom = 20.dp)) {
            PLACES.forEach { pl -> ChoiceRow(placeName(pl), placeRegion(pl), pl == place) { place = pl; placeOpen = false } }
        }
    }
}

@Composable
private fun RashiGrid(selected: Int?, onPick: (Int) -> Unit) {
    val p = pal
    val english = isEnglishUi()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        (0 until 12).chunked(3).forEachIndexed { row, idxs ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                idxs.forEach { i ->
                    val on = i == selected
                    Column(
                        Modifier.weight(1f).reveal(row * 3 + idxs.indexOf(i), step = 35).clip(RoundedCornerShape(20.dp))
                            .background(if (on) p.ink else p.surface).border(1.dp, p.line, RoundedCornerShape(20.dp))
                            .pressable(pressedScale = 0.94f) { onPick(i) }.padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(Names.RASHI_GLYPH[i], style = sans(22.sp, if (on) p.onInk else p.accent))
                        Text(Names.rashiLoc(i).str(), style = serif(18.sp, if (on) p.onInk else p.ink, FontWeight.SemiBold))
                        Text(if (english) "${Names.RASHI_DEV[i]} · ${Names.RASHI_EN[i]}" else Names.RASHI_EN[i], style = sans(10.sp, if (on) p.onInk.copy(alpha = 0.7f) else p.muted))
                    }
                }
            }
        }
    }
}

@Composable
private fun Guidance(state: AppState, a: AstroProfile, onChange: () -> Unit) {
    val p = pal
    val today = LocalDate.now()
    val d by produceState<com.sandhya.app.astro.DayPanchang?>(null, state.engine) { value = withContext(Dispatchers.Default) { state.engine.day(today) } }
    val lord = DAY_LORD.getValue(today.dayOfWeek)
    val (rashiLordIdx, rashiColor) = RASHI_LORD[a.rashi]
    val rashiLord = term(R.array.graha, rashiLordIdx)
    val locale = currentLocale()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(Modifier.reveal(0), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).clip(CircleShape).background(p.ink), contentAlignment = Alignment.Center) {
                Text(Names.RASHI_GLYPH[a.rashi], style = sans(26.sp, p.onInk))
            }
            HGap(14.dp)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.rashi_title, Names.rashiLoc(a.rashi).str()), style = serif(26.sp, p.ink, FontWeight.SemiBold))
                Text(stringResource(R.string.rashi_ruled, Names.RASHI_EN[a.rashi], rashiLord), style = sans(13.sp, p.muted))
            }
            TextLink(stringResource(R.string.change), onClick = onChange)
        }
        Gap(20.dp)
        // Colour of the day
        SoftCard(Modifier.fillMaxWidth().reveal(1)) {
            Eyebrow(stringResource(R.string.wear_today, Fmt.date(today, "EEEE", locale)))
            Gap(12.dp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                lord.colors.forEachIndexed { i, (_, c) ->
                    Box(Modifier.padding(end = 8.dp).size(if (i == 0) 64.dp else 44.dp).clip(CircleShape).background(Color(c)).border(1.dp, p.line, CircleShape))
                }
                Box(Modifier.size(30.dp).clip(CircleShape).background(Color(rashiColor.second)).border(1.dp, p.line, CircleShape))
            }
            Gap(12.dp)
            Text(stringResource(R.string.colours_or, stringResource(lord.colors.first().first), stringResource(lord.colors.last().first).lowercase(locale)), style = serif(26.sp, p.ink, FontWeight.SemiBold))
            Text(stringResource(R.string.today_belongs, term(R.array.graha, lord.graha), lord.dev, stringResource(rashiColor.first).lowercase(locale), rashiLord),
                style = sans(14.sp, p.inkSoft, lineHeight = 20.sp))
        }
        Gap(14.dp)
        // Chandra bala
        d?.let { day ->
            val house = (day.moonRashi - a.rashi + 12) % 12 + 1
            val (verdict, text) = CHANDRA_BALA.getValue(house)
            val c = when (verdict) { Verdict.FAVOURABLE -> p.leaf; Verdict.CAUTION -> p.accent; else -> p.saffron }
            SoftCard(Modifier.fillMaxWidth().reveal(2)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Eyebrow(stringResource(R.string.chandra_bala), modifier = Modifier.weight(1f))
                    Tag(stringResource(verdict.label), c)
                }
                Gap(8.dp)
                Text(stringResource(R.string.moon_from_you, Names.rashiLoc(day.moonRashi).str(), term(R.array.house_ordinal, house - 1)), style = serif(22.sp, p.ink, FontWeight.SemiBold))
                Text(stringResource(text), style = sans(14.sp, p.inkSoft, lineHeight = 20.sp))
            }
            Gap(14.dp)
        }
        // Seva
        SoftCard(Modifier.fillMaxWidth().reveal(3)) {
            Eyebrow(stringResource(R.string.seva_today))
            Gap(8.dp)
            Row {
                Glyph(G.LOTUS, 24.dp, p.accent)
                HGap(12.dp)
                Text(stringResource(lord.seva), style = serif(19.sp, p.ink, lineHeight = 24.sp))
            }
            d?.let { day ->
                val house = (day.moonRashi - a.rashi + 12) % 12 + 1
                if (house in listOf(4, 8, 12)) {
                    Gap(10.dp)
                    Text(stringResource(R.string.moon_house_remedy, term(R.array.house_ordinal, house - 1)),
                        style = sans(13.sp, p.inkSoft, lineHeight = 19.sp))
                }
            }
        }
        Gap(14.dp)
        Row(Modifier.reveal(4), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SoftCard(Modifier.weight(1f)) {
                Eyebrow(stringResource(R.string.mantra_108))
                Gap(6.dp)
                Text(term(R.array.graha_mantra, lord.graha), style = serif(20.sp, p.ink, FontWeight.SemiBold, italic = true))
            }
            SoftCard(Modifier.weight(0.6f)) {
                Eyebrow(stringResource(R.string.number))
                Gap(6.dp)
                Text(Fmt.num(lord.number, locale), style = serif(34.sp, p.accent, FontWeight.SemiBold))
            }
        }
        Gap(20.dp)
        Eyebrow(stringResource(R.string.week_colours))
        Gap(10.dp)
        Row(Modifier.reveal(5), horizontalArrangement = Arrangement.SpaceBetween) {
            (0 until 7).forEach { i ->
                val day = today.plusDays(i.toLong())
                val g = DAY_LORD.getValue(day.dayOfWeek)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(if (i == 0) 38.dp else 30.dp).clip(CircleShape).background(Color(g.colors.first().second)).border(1.dp, p.line, CircleShape))
                    Gap(4.dp)
                    Text(Fmt.date(day, "EEE", locale), style = sans(11.sp, if (i == 0) p.ink else p.muted, FontWeight.Medium))
                }
            }
        }
        Gap(22.dp)
        Text(stringResource(R.string.astro_disclaimer),
            style = sans(11.sp, p.muted, lineHeight = 16.sp))
        Gap(10.dp)
        Box(Modifier.height(10.dp))
    }
}

