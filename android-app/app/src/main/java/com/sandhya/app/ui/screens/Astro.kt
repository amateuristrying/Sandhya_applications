package com.sandhya.app.ui.screens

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
            PageHeader("Astro planning", "Small, steady remedies for today", onBack)
            AnimatedContent(state.astro, transitionSpec = { (fadeIn(tween(450)) + scaleIn(tween(450), initialScale = 0.97f)) togetherWith fadeOut(tween(200)) }, label = "astro") { a ->
                if (a == null) RashiOnboarding(state) else Guidance(state, a) { picking = true }
            }
        }
    }
    if (picking) PaperSheet({ picking = false }) {
        Column(Modifier.padding(horizontal = 18.dp).padding(bottom = 20.dp)) {
            Text("Change rashi", style = serif(28.sp, p.ink), modifier = Modifier.padding(horizontal = 8.dp))
            Gap(8.dp)
            RashiGrid(state.astro?.rashi) { state.saveAstro(AstroProfile(it, "chosen")); picking = false }
            Gap(10.dp)
            TextLink("Forget my rashi", modifier = Modifier.padding(horizontal = 8.dp)) { state.saveAstro(null); picking = false }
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
        Text("Your rashi (moon sign) personalises the colour, seva and caution Sandhya suggests each day.", style = sans(15.sp, p.inkSoft, lineHeight = 22.sp))
        Gap(18.dp)
        com.sandhya.app.ui.components.Segmented(listOf("I know my rashi", "From birth details"), mode) { mode = it }
        Gap(18.dp)
        AnimatedContent(mode, transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) }, label = "mode") { m ->
            if (m == 0) RashiGrid(null) { state.saveAstro(AstroProfile(it, "chosen")) }
            else Column {
                DatePicker(date, showModeToggle = false, title = null, headline = null,
                    colors = DatePickerDefaults.colors(containerColor = Color.Transparent, selectedDayContainerColor = p.ink, selectedDayContentColor = p.onInk,
                        todayDateBorderColor = p.accent, dayContentColor = p.ink, weekdayContentColor = p.muted, navigationContentColor = p.ink,
                        yearContentColor = p.ink, selectedYearContainerColor = p.ink, selectedYearContentColor = p.onInk, subheadContentColor = p.inkSoft))
                Eyebrow("Time of birth")
                Gap(8.dp)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimeInput(time, colors = TimeInputDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent, periodSelectorBorderColor = p.line, periodSelectorSelectedContainerColor = p.ink, periodSelectorSelectedContentColor = p.onInk, periodSelectorContainerColor = p.surface, periodSelectorContentColor = p.inkSoft, timeTextFieldColors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(focusedContainerColor = p.surface2, unfocusedContainerColor = p.surface2, focusedTextColor = p.ink, unfocusedTextColor = p.ink, focusedBorderColor = p.ink, unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent, cursorColor = p.accent)))
                }
                Eyebrow("Place of birth (nearest)")
                Gap(8.dp)
                OutlineButton("${place.name}, ${place.region}", leading = G.PIN) { placeOpen = true }
                Gap(18.dp)
                InkButton("Find my rashi") {
                    val day = date.selectedDateMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() } ?: return@InkButton
                    val instant = day.atTime(LocalTime.of(time.hour, time.minute)).atZone(place.zoneId).toInstant()
                    val r = floor(Astro.siderealMoon(Astro.jd(instant)) / 30).toInt()
                    state.saveAstro(AstroProfile(r, "birth"))
                }
                Gap(8.dp)
                Text("Calculated from the Moon's sidereal position at your birth (Lahiri).", style = sans(11.sp, p.muted))
            }
        }
    }
    if (placeOpen) PaperSheet({ placeOpen = false }) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp).padding(bottom = 20.dp)) {
            PLACES.forEach { pl -> ChoiceRow(pl.name, pl.region, pl == place) { place = pl; placeOpen = false } }
        }
    }
}

@Composable
private fun RashiGrid(selected: Int?, onPick: (Int) -> Unit) {
    val p = pal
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
                        Text(Names.RASHI[i], style = serif(18.sp, if (on) p.onInk else p.ink, FontWeight.SemiBold))
                        Text("${Names.RASHI_DEV[i]} · ${Names.RASHI_EN[i]}", style = sans(10.sp, if (on) p.onInk.copy(alpha = 0.7f) else p.muted))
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
    val (rashiLord, rashiColor) = RASHI_LORD[a.rashi]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(Modifier.reveal(0), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).clip(CircleShape).background(p.ink), contentAlignment = Alignment.Center) {
                Text(Names.RASHI_GLYPH[a.rashi], style = sans(26.sp, p.onInk))
            }
            HGap(14.dp)
            Column(Modifier.weight(1f)) {
                Text("${Names.RASHI[a.rashi]} rashi", style = serif(26.sp, p.ink, FontWeight.SemiBold))
                Text("${Names.RASHI_EN[a.rashi]} · ruled by $rashiLord", style = sans(13.sp, p.muted))
            }
            TextLink("Change", onClick = onChange)
        }
        Gap(20.dp)
        // Colour of the day
        SoftCard(Modifier.fillMaxWidth().reveal(1)) {
            Eyebrow("Wear today · ${today.format(DateTimeFormatter.ofPattern("EEEE"))}")
            Gap(12.dp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                lord.colors.forEachIndexed { i, (_, c) ->
                    Box(Modifier.padding(end = 8.dp).size(if (i == 0) 64.dp else 44.dp).clip(CircleShape).background(Color(c)).border(1.dp, p.line, CircleShape))
                }
                Box(Modifier.size(30.dp).clip(CircleShape).background(Color(rashiColor.second)).border(1.dp, p.line, CircleShape))
            }
            Gap(12.dp)
            Text("${lord.colors.first().first}, or ${lord.colors.last().first.lowercase()}", style = serif(26.sp, p.ink, FontWeight.SemiBold))
            Text("Today belongs to ${lord.name} (${lord.dev}). Add a touch of ${rashiColor.first.lowercase()} for your lord $rashiLord.",
                style = sans(14.sp, p.inkSoft, lineHeight = 20.sp))
        }
        Gap(14.dp)
        // Chandra bala
        d?.let { day ->
            val house = (day.moonRashi - a.rashi + 12) % 12 + 1
            val (verdict, text) = CHANDRA_BALA.getValue(house)
            val c = when { verdict.startsWith("Fav") -> p.leaf; verdict == "Caution" -> p.accent; else -> p.saffron }
            SoftCard(Modifier.fillMaxWidth().reveal(2)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Eyebrow("Chandra bala", modifier = Modifier.weight(1f))
                    Tag(verdict, c)
                }
                Gap(8.dp)
                Text("Moon in ${Names.RASHI[day.moonRashi]} — ${ordinal(house)} from you", style = serif(22.sp, p.ink, FontWeight.SemiBold))
                Text(text, style = sans(14.sp, p.inkSoft, lineHeight = 20.sp))
            }
            Gap(14.dp)
        }
        // Seva
        SoftCard(Modifier.fillMaxWidth().reveal(3)) {
            Eyebrow("Seva for today")
            Gap(8.dp)
            Row {
                Glyph(G.LOTUS, 24.dp, p.accent)
                HGap(12.dp)
                Text(lord.seva, style = serif(19.sp, p.ink, lineHeight = 24.sp))
            }
            d?.let { day ->
                val house = (day.moonRashi - a.rashi + 12) % 12 + 1
                if (house in listOf(4, 8, 12)) {
                    Gap(10.dp)
                    Text("Because the Moon is in your ${ordinal(house)} house, offer water or milk to a Shivling and feed a stray animal before noon.",
                        style = sans(13.sp, p.inkSoft, lineHeight = 19.sp))
                }
            }
        }
        Gap(14.dp)
        Row(Modifier.reveal(4), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SoftCard(Modifier.weight(1f)) {
                Eyebrow("Mantra · 108×")
                Gap(6.dp)
                Text(lord.mantra, style = serif(20.sp, p.ink, FontWeight.SemiBold, italic = true))
            }
            SoftCard(Modifier.weight(0.6f)) {
                Eyebrow("Number")
                Gap(6.dp)
                Text("${lord.number}", style = serif(34.sp, p.accent, FontWeight.SemiBold))
            }
        }
        Gap(20.dp)
        Eyebrow("This week's colours")
        Gap(10.dp)
        Row(Modifier.reveal(5), horizontalArrangement = Arrangement.SpaceBetween) {
            (0 until 7).forEach { i ->
                val day = today.plusDays(i.toLong())
                val g = DAY_LORD.getValue(day.dayOfWeek)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(if (i == 0) 38.dp else 30.dp).clip(CircleShape).background(Color(g.colors.first().second)).border(1.dp, p.line, CircleShape))
                    Gap(4.dp)
                    Text(day.format(DateTimeFormatter.ofPattern("EEE")), style = sans(11.sp, if (i == 0) p.ink else p.muted, FontWeight.Medium))
                }
            }
        }
        Gap(22.dp)
        Text("Traditional guidance drawn from the weekday lords and Chandra bala — offered as practice, not prediction.",
            style = sans(11.sp, p.muted, lineHeight = 16.sp))
        Gap(10.dp)
        Box(Modifier.height(10.dp))
    }
}

private fun ordinal(n: Int) = "$n" + when { n in 11..13 -> "th"; n % 10 == 1 -> "st"; n % 10 == 2 -> "nd"; n % 10 == 3 -> "rd"; else -> "th" }
