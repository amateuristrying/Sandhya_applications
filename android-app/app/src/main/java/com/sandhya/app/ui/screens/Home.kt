package com.sandhya.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandhya.app.astro.DayPanchang
import com.sandhya.app.astro.Names
import com.sandhya.app.astro.ObsKind
import com.sandhya.app.astro.Observance
import com.sandhya.app.astro.PanchangEngine
import com.sandhya.app.data.AppState
import com.sandhya.app.ui.components.Emblem
import com.sandhya.app.ui.components.Eyebrow
import com.sandhya.app.ui.components.G
import com.sandhya.app.ui.components.Gap
import com.sandhya.app.ui.components.Glyph
import com.sandhya.app.ui.components.HGap
import com.sandhya.app.ui.components.Hairline
import com.sandhya.app.ui.components.IconButton
import com.sandhya.app.ui.components.MoonPhase
import com.sandhya.app.ui.components.Paper
import com.sandhya.app.ui.components.Tag
import com.sandhya.app.ui.motion.pressable
import com.sandhya.app.ui.motion.reveal
import com.sandhya.app.ui.nav.Route
import com.sandhya.app.ui.theme.Palette
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private val timeFmt = DateTimeFormatter.ofPattern("h:mm a")
private const val PAGES = 2400
private const val MID = 1200

fun kindColor(p: Palette, o: Observance) = when (o.kind) {
    ObsKind.FESTIVAL -> p.accent
    ObsKind.EKADASHI -> p.gold
    ObsKind.SANKRANTI -> p.saffron
    ObsKind.VRAT -> p.saffron
    ObsKind.MONTHLY -> p.inkSoft
}

/** Home: sidebar + calendar + day sheet. */
@Composable
fun HomeScreen(state: AppState, onNavigate: (Route) -> Unit) {
    val scope = rememberCoroutineScope()
    val drawer = remember { Animatable(0f) }
    BackHandler(enabled = drawer.targetValue > 0f) { scope.launch { drawer.animateTo(0f, spring(0.85f, 380f)) } }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val fullW = maxWidth
        Paper {
            Sidebar(state, drawer.value) { route ->
                scope.launch {
                    drawer.animateTo(0f, spring(0.9f, 420f))
                    if (route != null) onNavigate(route)
                }
            }
        }
        val prog = drawer.value
        Box(
            Modifier.fillMaxSize()
                .graphicsLayer {
                    translationX = widthPx * 0.70f * prog
                    val s = 1f - 0.14f * prog
                    scaleX = s; scaleY = s
                    shadowElevation = 40f * prog
                    shape = RoundedCornerShape((34 * prog).dp)
                    clip = prog > 0f
                }
        ) {
            CalendarHome(state, onMenu = { scope.launch { drawer.animateTo(1f, spring(0.82f, 300f)) } })
            // Edge swipe to open, anywhere to close
            Box(
                Modifier.fillMaxHeight().width(if (prog > 0f) fullW else 18.dp)
                    .pointerInput(prog > 0f) {
                        detectHorizontalDragGestures(
                            onDragEnd = { scope.launch { drawer.animateTo(if (drawer.value > 0.4f) 1f else 0f, spring(0.85f, 360f)) } },
                        ) { _, dx -> scope.launch { drawer.snapTo((drawer.value + dx / (widthPx * 0.7f)).coerceIn(0f, 1f)) } }
                    }
                    .then(if (prog > 0f) Modifier.pressable(haptic = false, pressedScale = 1f) { scope.launch { drawer.animateTo(0f, spring(0.85f, 380f)) } } else Modifier)
            )
        }
    }
}

// ─── Sidebar ─────────────────────────────────────────────────────────────────

private data class NavItem(val g: G, val title: String, val sub: String, val route: Route)

private val NAV_ITEMS = listOf(
    NavItem(G.ALARM, "Alarms", "Wake to devotion", Route.ALARMS),
    NavItem(G.ASTRO, "Astro planning", "Colour & seva for today", Route.ASTRO),
    NavItem(G.FAST, "Fasting tracker", "Ekadashi, vrats & parana", Route.FASTING),
    NavItem(G.CHAT, "Talk with Sandhya AI", "Puja, mantras, festivals", Route.AI),
    NavItem(G.SETTINGS, "Settings", "Profile, theme, location", Route.SETTINGS),
)

@Composable
private fun Sidebar(state: AppState, progress: Float, onSelect: (Route?) -> Unit) {
    val p = pal
    val today = remember(state.engine) { mutableStateOf<DayPanchang?>(null) }
    LaunchedEffect(state.engine) { today.value = withContext(Dispatchers.Default) { state.engine.day(LocalDate.now()) } }
    Column(
        Modifier.fillMaxHeight().fillMaxWidth(0.7f).statusBarsPadding().navigationBarsPadding().padding(start = 26.dp, end = 8.dp, top = 28.dp, bottom = 20.dp)
            .graphicsLayer { alpha = progress; translationX = -60f * (1 - progress) },
    ) {
        Emblem(56.dp)
        Gap(16.dp)
        Text("Namaste,", style = serif(22.sp, p.inkSoft, italic = true))
        Text(state.profile?.name?.split(" ")?.first() ?: "friend", style = serif(36.sp, p.ink, FontWeight.Medium))
        today.value?.let { d ->
            Gap(6.dp)
            Text("${d.headline} · ${if (state.settings.purnimanta) d.purnimantaMonthName else d.month.name}", style = sans(13.sp, p.muted))
        }
        Gap(36.dp)
        NAV_ITEMS.forEachIndexed { i, item ->
            val local = ((progress - 0.15f - i * 0.08f) / 0.5f).coerceIn(0f, 1f)
            Row(
                Modifier.fillMaxWidth().graphicsLayer { alpha = local; translationX = -40f * (1 - local) }
                    .clip(RoundedCornerShape(18.dp)).pressable(pressedScale = 0.96f) { onSelect(item.route) }.padding(vertical = 13.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(p.surface2), contentAlignment = Alignment.Center) { Glyph(item.g, 22.dp, p.ink) }
                HGap(14.dp)
                Column {
                    Text(item.title, style = serif(21.sp, p.ink, FontWeight.Medium))
                    Text(item.sub, style = sans(12.sp, p.muted))
                }
            }
        }
        Box(Modifier.weight(1f))
        Text("Panchang for ${state.place.name}", style = sans(12.sp, p.muted))
        Text("Sandhya 1.0", style = sans(11.sp, p.muted.copy(alpha = 0.7f)))
    }
}

// ─── Calendar + sheet ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarHome(state: AppState, onMenu: () -> Unit) {
    val p = pal
    val engine = state.engine
    val scope = rememberCoroutineScope()
    val thisMonth = remember { YearMonth.now() }
    val pager = rememberPagerState(initialPage = MID) { PAGES }
    var selected by remember { mutableStateOf(LocalDate.now()) }
    val visible = thisMonth.plusMonths((pager.currentPage - MID).toLong())
    val screenH = LocalConfiguration.current.screenHeightDp.dp
    val peek = screenH * 0.34f
    val sheet = rememberBottomSheetScaffoldState(rememberStandardBottomSheetState(initialValue = SheetValue.PartiallyExpanded, skipHiddenState = true))

    fun goTo(date: LocalDate) {
        selected = date
        val target = MID + ChronoUnit.MONTHS.between(thisMonth, YearMonth.from(date)).toInt()
        scope.launch { pager.animateScrollToPage(target) }
    }

    BottomSheetScaffold(
        scaffoldState = sheet,
        sheetPeekHeight = peek,
        sheetContainerColor = p.surface,
        sheetShadowElevation = 18.dp,
        sheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        sheetDragHandle = { Box(Modifier.padding(top = 12.dp, bottom = 4.dp).size(44.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(p.line)) },
        containerColor = Color.Transparent,
        sheetContent = {
            // When fully raised, keep the sheet's content clear of the status bar.
            val expanded = sheet.bottomSheetState.targetValue == SheetValue.Expanded
            val top by androidx.compose.animation.core.animateDpAsState(
                if (expanded) androidx.compose.foundation.layout.WindowInsets.statusBars.asPaddingValues().calculateTopPadding() else 0.dp, label = "sheetTop")
            Box(Modifier.padding(top = top)) { DaySheet(state, selected, onPick = { goTo(it) }) }
        },
    ) {
        Paper {
            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                // Top bar
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(G.MENU, onClick = onMenu)
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Emblem(26.dp); HGap(6.dp)
                            Text("Sandhya", style = serif(24.sp, p.ink, FontWeight.Medium))
                        }
                    }
                    val isToday = selected == LocalDate.now() && visible == thisMonth
                    val bg by animateColorAsState(if (isToday) Color.Transparent else p.ink, tween(250), label = "today")
                    Box(
                        Modifier.clip(RoundedCornerShape(50)).background(bg).border(1.dp, p.ink, RoundedCornerShape(50))
                            .pressable(pressedScale = 0.92f) { goTo(LocalDate.now()) }.padding(horizontal = 14.dp, vertical = 7.dp)
                    ) { Text("Today", style = sans(13.sp, if (isToday) p.ink else p.onInk, FontWeight.Medium)) }
                }
                // Month header
                MonthHeader(engine, visible, state.settings.purnimanta,
                    onPrev = { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
                    onNext = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } })
                WeekdayRow()
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(bottom = peek - 14.dp)) {
                    val cellH = (maxHeight / 6).coerceAtMost(64.dp)
                    HorizontalPager(pager, beyondViewportPageCount = 1, modifier = Modifier.fillMaxSize()) { page ->
                        val ym = thisMonth.plusMonths((page - MID).toLong())
                        MonthGrid(engine, ym, selected, cellH) { selected = it }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(engine: PanchangEngine, ym: YearMonth, purnimanta: Boolean, onPrev: () -> Unit, onNext: () -> Unit) {
    val p = pal
    val lunar by produceState("", engine, ym, purnimanta) {
        value = withContext(Dispatchers.Default) {
            val first = engine.day(ym.atDay(1)); val last = engine.day(ym.atEndOfMonth())
            val a = if (purnimanta) first.purnimantaMonthName else first.month.name
            val b = if (purnimanta) last.purnimantaMonthName else last.month.name
            (if (a == b) a else "$a – $b") + " · Vikram Samvat ${last.vikramSamvat}"
        }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 6.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        AnimatedContent(ym, transitionSpec = {
            val d = if (targetState > initialState) 1 else -1
            (slideInVertically(tween(420)) { d * it / 2 } + fadeIn(tween(320))) togetherWith (slideOutVertically(tween(320)) { -d * it / 2 } + fadeOut(tween(200)))
        }, modifier = Modifier.weight(1f), label = "month") { m ->
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(m.month.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH), style = serif(40.sp, p.ink, FontWeight.Medium))
                    HGap(8.dp)
                    Text("${m.year}", style = serif(24.sp, p.muted, FontWeight.Normal), modifier = Modifier.padding(bottom = 5.dp))
                }
                Text(lunar, style = sans(12.sp, p.inkSoft), maxLines = 1)
            }
        }
        IconButton(G.BACK, size = 40.dp, onClick = onPrev)
        IconButton(G.CHEVRON, size = 40.dp, onClick = onNext)
    }
}

@Composable
private fun WeekdayRow() {
    val p = pal
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 4.dp)) {
        listOf("S" to "र", "M" to "सो", "T" to "मं", "W" to "बु", "T" to "गु", "F" to "शु", "S" to "श").forEachIndexed { i, (en, dev) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(dev, style = sans(10.sp, if (i == 0) p.accent else p.muted))
                Text(en, style = sans(12.sp, if (i == 0) p.accent else p.inkSoft, FontWeight.Medium))
            }
        }
    }
}

@Composable
private fun MonthGrid(engine: PanchangEngine, ym: YearMonth, selected: LocalDate, cellH: Dp, onSelect: (LocalDate) -> Unit) {
    val days by produceState<List<DayPanchang>?>(null, engine, ym) { value = withContext(Dispatchers.Default) { engine.month(ym) } }
    val lead = ym.atDay(1).dayOfWeek.value % 7 // Sunday-first
    val today = LocalDate.now()
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        val total = lead + ym.lengthOfMonth()
        val rows = (total + 6) / 7
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth().height(cellH)) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c - lead + 1
                    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        if (idx in 1..ym.lengthOfMonth()) {
                            val date = ym.atDay(idx)
                            DayCell(date, days?.getOrNull(idx - 1), date == selected, date == today, c == 0, cellH) { onSelect(date) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, d: DayPanchang?, selected: Boolean, today: Boolean, sunday: Boolean, h: Dp, onClick: () -> Unit) {
    val p = pal
    val sel by animateFloatAsState(if (selected) 1f else 0f, spring(0.55f, 500f), label = "sel")
    val numColor = when { selected -> p.onInk; sunday -> p.accent; else -> p.ink }
    val circle = minOf(h - 4.dp, 50.dp)
    Box(Modifier.size(circle).pressable(pressedScale = 0.9f, onClick = onClick), contentAlignment = Alignment.Center) {
        Box(Modifier.size(circle).graphicsLayer { scaleX = sel; scaleY = sel; alpha = sel }.clip(CircleShape).background(p.ink))
        if (today && !selected) Box(Modifier.size(circle).border(1.4.dp, p.accent, CircleShape))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${date.dayOfMonth}", style = serif(20.sp, numColor, FontWeight.SemiBold, lineHeight = 20.sp))
            if (d != null) {
                when (d.tithi) {
                    15, 30 -> MoonPhase(if (d.tithi == 15) 1f else 0f, true, 9.dp, lit = if (selected) p.onInk else p.gold,
                        dark = if (selected) p.onInk.copy(alpha = 0.25f) else p.line)
                    else -> Text("${if (d.tithi <= 15) "S" else "K"}${(d.tithi - 1) % 15 + 1}",
                        style = sans(9.sp, if (selected) p.onInk.copy(alpha = 0.8f) else p.muted, lineHeight = 10.sp))
                }
            }
        }
        if (d != null && d.observances.isNotEmpty()) {
            val top = d.observances.minBy { it.kind.ordinal }
            Box(
                Modifier.align(Alignment.TopEnd).padding(top = 3.dp, end = 3.dp).size(7.dp).clip(CircleShape)
                    .background(if (selected) p.onInk else kindColor(p, top))
            )
        }
    }
}

// ─── Day sheet ───────────────────────────────────────────────────────────────

@Composable
private fun DaySheet(state: AppState, date: LocalDate, onPick: (LocalDate) -> Unit) {
    val p = pal
    val engine = state.engine
    val day by produceState<DayPanchang?>(null, engine, date) { value = withContext(Dispatchers.Default) { engine.day(date) } }
    val upcoming by produceState<List<Observance>>(emptyList(), engine, date) {
        value = withContext(Dispatchers.Default) { engine.upcoming(date.plusDays(1), 60).filter { it.kind != ObsKind.MONTHLY || it.fasting }.take(8) }
    }
    Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 30.dp)) {
        AnimatedContent(day, transitionSpec = { (fadeIn(tween(350)) + slideInVertically(tween(420)) { it / 6 }) togetherWith fadeOut(tween(160)) },
            contentKey = { it?.date }, label = "day") { d ->
            if (d == null) Box(Modifier.fillMaxWidth().height(180.dp))
            else Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${d.date.dayOfMonth}", style = serif(60.sp, p.ink, FontWeight.Medium, lineHeight = 60.sp))
                    HGap(14.dp)
                    Column(Modifier.weight(1f)) {
                        Text(d.date.format(DateTimeFormatter.ofPattern("EEEE")), style = serif(22.sp, p.ink))
                        Text("${d.date.format(DateTimeFormatter.ofPattern("MMMM yyyy"))} · ${Names.varaDev(d.date.dayOfWeek)}", style = sans(13.sp, p.muted))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MoonPhase(d.moonIllumination.toFloat(), d.waxing, 34.dp)
                        Gap(3.dp)
                        Text("${(d.moonIllumination * 100).toInt()}%", style = sans(10.sp, p.muted))
                    }
                }
                Gap(14.dp)
                Eyebrow("Tithi at sunrise")
                Gap(2.dp)
                Text(d.headline, style = serif(30.sp, p.ink, FontWeight.SemiBold))
                Text("${Names.pakshaDev(d.tithi)} ${Names.tithiDev(d.tithi)} · until ${d.tithiEnds.format(timeFmt)}${if (d.tithiEnds.toLocalDate() != d.date) " (next day)" else ""}, then ${Names.tithiName(d.nextTithi)}",
                    style = sans(13.sp, p.inkSoft))
                Gap(12.dp)
                if (d.observances.isEmpty()) {
                    Text("${if (state.settings.purnimanta) d.purnimantaMonthName else d.month.name} masa · a quiet day for steady practice.",
                        style = serif(17.sp, p.inkSoft, italic = true))
                } else d.observances.forEachIndexed { i, o -> ObservanceCard(o, Modifier.reveal(i, step = 70)) }
            }
        }
        day?.let { d ->
            Gap(22.dp); Hairline(); Gap(18.dp)
            Eyebrow("Panchang")
            Gap(10.dp)
            InfoGrid(
                listOf(
                    "Nakshatra" to "${Names.NAKSHATRA[d.nakshatra]}\nuntil ${d.nakshatraEnds.format(timeFmt)}",
                    "Yoga" to Names.YOGA[d.yoga],
                    "Karana" to d.karana,
                    "Paksha" to "${d.paksha} paksha",
                    "Lunar month" to "${d.purnimantaMonthName} (pūrṇimānta)\n${d.month.name} (amānta)",
                    "Samvat" to "Vikram ${d.vikramSamvat}\nShaka ${d.date.year - 78 - if (d.vikramSamvat == d.date.year + 56) 1 else 0}",
                    "Moon in" to "${Names.RASHI[d.moonRashi]} ${Names.RASHI_GLYPH[d.moonRashi]}",
                    "Sun in" to "${Names.RASHI[d.sunRashi]} ${Names.RASHI_GLYPH[d.sunRashi]}",
                )
            )
            Gap(20.dp)
            Eyebrow("Sun & muhurta")
            Gap(10.dp)
            InfoGrid(
                listOf(
                    "Sunrise" to d.sunrise.format(timeFmt),
                    "Sunset" to d.sunset.format(timeFmt),
                    "Brahma muhurta" to "${d.brahmaMuhurta.start.format(timeFmt)} – ${d.brahmaMuhurta.end.format(timeFmt)}",
                    "Abhijit" to "${d.abhijit.start.format(timeFmt)} – ${d.abhijit.end.format(timeFmt)}",
                    "Rahu kaal" to "${d.rahuKaal.start.format(timeFmt)} – ${d.rahuKaal.end.format(timeFmt)}",
                    "Yamaganda" to "${d.yamaganda.start.format(timeFmt)} – ${d.yamaganda.end.format(timeFmt)}",
                    "Gulika" to "${d.gulika.start.format(timeFmt)} – ${d.gulika.end.format(timeFmt)}",
                    "Day length" to engine.durationText(d.sunrise, d.sunset),
                ), warnKey = "Rahu kaal"
            )
        }
        if (upcoming.isNotEmpty()) {
            Gap(24.dp)
            Eyebrow("Coming up")
            Gap(6.dp)
            upcoming.forEach { o ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).pressable(pressedScale = 0.98f) { onPick(o.date) }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.widthIn(min = 52.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${o.date.dayOfMonth}", style = serif(24.sp, p.ink, FontWeight.SemiBold, lineHeight = 24.sp))
                        Text(o.date.format(DateTimeFormatter.ofPattern("MMM")).uppercase(), style = sans(10.sp, p.muted, spacing = 1.sp))
                    }
                    HGap(12.dp)
                    Box(Modifier.size(8.dp).clip(CircleShape).background(kindColor(p, o)))
                    HGap(10.dp)
                    Column(Modifier.weight(1f)) {
                        Text(o.name, style = serif(18.sp, p.ink, FontWeight.Medium), maxLines = 1)
                        Text(o.date.format(DateTimeFormatter.ofPattern("EEEE")) + if (o.fasting) " · vrat" else "", style = sans(12.sp, p.muted))
                    }
                    Glyph(G.CHEVRON, 16.dp, p.muted)
                }
            }
        }
        Gap(18.dp)
        Text("Calculated on your phone for ${engine.place.name} (${engine.place.zone}) · Lahiri ayanamsha · udaya tithi",
            style = sans(11.sp, p.muted), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun ObservanceCard(o: Observance, modifier: Modifier = Modifier) {
    val p = pal
    val c = kindColor(p, o)
    Row(modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(18.dp)).background(c.copy(alpha = 0.08f)).padding(14.dp)) {
        Box(Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(c))
        HGap(12.dp)
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(o.name, style = serif(20.sp, p.ink, FontWeight.SemiBold), modifier = Modifier.weight(1f, fill = false))
                if (o.fasting) { HGap(8.dp); Tag("Vrat", c) }
            }
            Gap(3.dp)
            Text(o.description, style = sans(13.sp, p.inkSoft, lineHeight = 19.sp))
        }
    }
}

@Composable
private fun InfoGrid(items: List<Pair<String, String>>, warnKey: String? = null) {
    val p = pal
    items.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            row.forEach { (k, v) ->
                Column(Modifier.weight(1f)) {
                    Text(k, style = sans(11.sp, if (k == warnKey) p.accent else p.muted, FontWeight.Medium))
                    Text(v, style = serif(17.sp, p.ink, FontWeight.Medium, lineHeight = 20.sp))
                }
            }
            if (row.size == 1) Box(Modifier.weight(1f))
        }
    }
}
