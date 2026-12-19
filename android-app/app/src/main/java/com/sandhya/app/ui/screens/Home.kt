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
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import com.sandhya.app.R
import com.sandhya.app.astro.DayPanchang
import com.sandhya.app.astro.EclipseInfo
import com.sandhya.app.astro.EclipseKind
import com.sandhya.app.astro.Visibility
import com.sandhya.app.l10n.Fmt
import com.sandhya.app.l10n.Loc
import com.sandhya.app.l10n.currentLocale
import com.sandhya.app.l10n.isEnglishUi
import com.sandhya.app.l10n.placeName
import com.sandhya.app.l10n.str
import kotlin.math.floor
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

private const val PAGES = 2400
private const val MID = 1200

fun kindColor(p: Palette, o: Observance) = when (o.kind) {
    ObsKind.FESTIVAL -> p.accent
    ObsKind.EKADASHI -> p.gold
    ObsKind.SANKRANTI -> p.saffron
    ObsKind.VRAT -> p.saffron
    ObsKind.MONTHLY -> p.inkSoft
    ObsKind.CIVIC -> p.leaf
    ObsKind.ECLIPSE -> p.ink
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
            Sidebar(state, drawer.value.coerceIn(0f, 1f)) { route ->
                scope.launch {
                    drawer.animateTo(0f, spring(0.9f, 420f))
                    if (route != null) onNavigate(route)
                }
            }
        }
        // The closing spring can dip just below 0; a negative corner radius would crash the shape.
        val prog = drawer.value.coerceIn(0f, 1f)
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

private data class NavItem(val g: G, @StringRes val title: Int, @StringRes val sub: Int, val route: Route)

private val NAV_ITEMS = listOf(
    NavItem(G.ALARM, R.string.nav_alarms, R.string.nav_alarms_sub, Route.ALARMS),
    NavItem(G.ASTRO, R.string.nav_astro, R.string.nav_astro_sub, Route.ASTRO),
    NavItem(G.FAST, R.string.nav_fasting, R.string.nav_fasting_sub, Route.FASTING),
    NavItem(G.CHAT, R.string.nav_ai, R.string.nav_ai_sub, Route.AI),
    NavItem(G.SETTINGS, R.string.nav_settings, R.string.nav_settings_sub, Route.SETTINGS),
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
        Text(stringResource(R.string.namaste), style = serif(22.sp, p.inkSoft, italic = true))
        Text(state.name?.split(" ")?.first() ?: stringResource(R.string.friend), style = serif(36.sp, p.ink, FontWeight.Medium))
        today.value?.let { d ->
            Gap(6.dp)
            Text("${d.headlineLoc.str()} · ${d.monthLoc(state.settings.purnimanta).str()}", style = sans(13.sp, p.muted))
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
                    Text(stringResource(item.title), style = serif(21.sp, p.ink, FontWeight.Medium))
                    Text(stringResource(item.sub), style = sans(12.sp, p.muted))
                }
            }
        }
        Box(Modifier.weight(1f))
        Text(stringResource(R.string.sidebar_place, placeName(state.place)), style = sans(12.sp, p.muted))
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
                    ) { Text(stringResource(R.string.today), style = sans(13.sp, if (isToday) p.ink else p.onInk, FontWeight.Medium)) }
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
    val locale = currentLocale()
    val months by produceState<Triple<Loc, Loc, Int>?>(null, engine, ym, purnimanta) {
        value = withContext(Dispatchers.Default) {
            val first = engine.day(ym.atDay(1)); val last = engine.day(ym.atEndOfMonth())
            Triple(first.monthLoc(purnimanta), last.monthLoc(purnimanta), last.vikramSamvat)
        }
    }
    val lunar = months?.let { (first, last, vs) ->
        val a = first.str(); val b = last.str()
        (if (a == b) a else "$a – $b") + " · " + stringResource(R.string.vikram_samvat, Fmt.num(vs, locale))
    } ?: ""
    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 6.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        AnimatedContent(ym, transitionSpec = {
            val d = if (targetState > initialState) 1 else -1
            (slideInVertically(tween(420)) { d * it / 2 } + fadeIn(tween(320))) togetherWith (slideOutVertically(tween(320)) { -d * it / 2 } + fadeOut(tween(200)))
        }, modifier = Modifier.weight(1f), label = "month") { m ->
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(Fmt.date(m, "LLLL", locale), style = serif(40.sp, p.ink, FontWeight.Medium))
                    HGap(8.dp)
                    Text(Fmt.num(m.year, locale), style = serif(24.sp, p.muted, FontWeight.Normal), modifier = Modifier.padding(bottom = 5.dp))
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
    val locale = currentLocale()
    val english = isEnglishUi()
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 4.dp)) {
        // Sunday first. English shows the Devanagari vara above the letter; other languages show their own short name.
        listOf("र", "सो", "मं", "बु", "गु", "शु", "श").forEachIndexed { i, dev ->
            val day = java.time.DayOfWeek.of(if (i == 0) 7 else i)
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                if (english) Text(dev, style = sans(10.sp, if (i == 0) p.accent else p.muted))
                Text(day.getDisplayName(if (english) java.time.format.TextStyle.NARROW else java.time.format.TextStyle.SHORT, locale),
                    style = sans(12.sp, if (i == 0) p.accent else p.inkSoft, FontWeight.Medium), maxLines = 1)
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
    val numColor = when { selected -> p.onInk; sunday || d?.holidays?.isNotEmpty() == true -> p.accent; else -> p.ink }
    val circle = minOf(h - 4.dp, 50.dp)
    Box(Modifier.size(circle).pressable(pressedScale = 0.9f, onClick = onClick), contentAlignment = Alignment.Center) {
        Box(Modifier.size(circle).graphicsLayer { scaleX = sel; scaleY = sel; alpha = sel }.clip(CircleShape).background(p.ink))
        if (today && !selected) Box(Modifier.size(circle).border(1.4.dp, p.accent, CircleShape))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(Fmt.num(date.dayOfMonth, currentLocale()), style = serif(20.sp, numColor, FontWeight.SemiBold, lineHeight = 20.sp))
            if (d != null) {
                when (d.tithi) {
                    15, 30 -> MoonPhase(if (d.tithi == 15) 1f else 0f, true, 9.dp, lit = if (selected) p.onInk else p.gold,
                        dark = if (selected) p.onInk.copy(alpha = 0.25f) else p.line)
                    else -> Text(stringResource(if (d.tithi <= 15) R.string.cell_shukla else R.string.cell_krishna, Fmt.num((d.tithi - 1) % 15 + 1, currentLocale())),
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
    val locale = currentLocale()
    val english = isEnglishUi()
    fun t(z: java.time.temporal.TemporalAccessor) = Fmt.time(z, locale)
    fun span(a: java.time.temporal.TemporalAccessor, b: java.time.temporal.TemporalAccessor) = "${t(a)} – ${t(b)}"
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
                    Text(Fmt.num(d.date.dayOfMonth, locale), style = serif(60.sp, p.ink, FontWeight.Medium, lineHeight = 60.sp))
                    HGap(14.dp)
                    Column(Modifier.weight(1f)) {
                        Text(Fmt.date(d.date, "EEEE", locale), style = serif(22.sp, p.ink))
                        // English adds the Devanagari vara; in Indic languages the weekday above already is the vara.
                        Text(if (english) "${Fmt.date(d.date, "MMMMy", locale)} · ${Names.varaDev(d.date.dayOfWeek)}" else Fmt.date(d.date, "MMMMy", locale), style = sans(13.sp, p.muted))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MoonPhase(d.moonIllumination.toFloat(), d.waxing, 34.dp)
                        Gap(3.dp)
                        Text(Fmt.percent(floor(d.moonIllumination * 100) / 100, locale), style = sans(10.sp, p.muted))
                    }
                }
                d.holidays.forEach { h ->
                    Gap(6.dp)
                    Text(stringResource(if (h.official) R.string.holiday_line else R.string.holiday_line_expected, h.name.str()),
                        style = sans(12.sp, p.accent, FontWeight.Medium))
                }
                Gap(14.dp)
                Eyebrow(stringResource(R.string.tithi_at_sunrise))
                Gap(2.dp)
                Text(d.headlineLoc.str(), style = serif(30.sp, p.ink, FontWeight.SemiBold))
                val until = stringResource(if (d.tithiEnds.toLocalDate() != d.date) R.string.tithi_until_next_day else R.string.tithi_until,
                    t(d.tithiEnds), Names.tithiLoc(d.nextTithi).str())
                Text(if (english) "${Names.pakshaDev(d.tithi)} ${Names.tithiDev(d.tithi)} · $until" else until,
                    style = sans(13.sp, p.inkSoft))
                Gap(12.dp)
                if (d.observances.isEmpty()) {
                    Text(stringResource(R.string.quiet_day, d.monthLoc(state.settings.purnimanta).str()),
                        style = serif(17.sp, p.inkSoft, italic = true))
                } else d.observances.forEachIndexed { i, o -> ObservanceCard(o, Modifier.reveal(i, step = 70)) }
            }
        }
        day?.let { d ->
            Gap(22.dp); Hairline(); Gap(18.dp)
            Eyebrow(stringResource(R.string.panchang))
            Gap(10.dp)
            InfoGrid(
                listOf(
                    stringResource(R.string.lbl_nakshatra) to "${Names.nakshatraLoc(d.nakshatra).str()}\n${stringResource(R.string.until_time, t(d.nakshatraEnds))}",
                    stringResource(R.string.lbl_yoga) to Names.yogaLoc(d.yoga).str(),
                    stringResource(R.string.lbl_karana) to Names.karanaLoc(d.karanaIndex).str(),
                    stringResource(R.string.lbl_paksha) to stringResource(R.string.paksha_value, d.pakshaLoc.str()),
                    stringResource(R.string.lbl_lunar_month) to stringResource(R.string.month_purnimanta, d.purnimantaMonthLoc.str()) + "\n" +
                        stringResource(R.string.month_amanta, d.month.loc.str()),
                    stringResource(R.string.lbl_samvat) to stringResource(R.string.samvat_vikram, Fmt.num(d.vikramSamvat, locale)) + "\n" +
                        (d.date.year - 78 - if (d.vikramSamvat == d.date.year + 56) 1 else 0).let { shaka ->
                            stringResource(R.string.samvat_shaka, Fmt.num(shaka, locale)) + " · " + Names.samvatsaraLoc(shaka).str()
                        },
                    stringResource(R.string.lbl_moon_in) to "${Names.rashiLoc(d.moonRashi).str()} ${Names.RASHI_GLYPH[d.moonRashi]}",
                    stringResource(R.string.lbl_sun_in) to "${Names.rashiLoc(d.sunRashi).str()} ${Names.RASHI_GLYPH[d.sunRashi]}",
                    stringResource(R.string.lbl_moonrise) to (d.moonrise?.let(::t) ?: stringResource(R.string.moon_none_today)),
                    stringResource(R.string.lbl_moonset) to (d.moonset?.let(::t) ?: stringResource(R.string.moon_none_today)),
                )
            )
            Gap(20.dp)
            Eyebrow(stringResource(R.string.sun_muhurta))
            Gap(10.dp)
            InfoGrid(
                listOf(
                    stringResource(R.string.lbl_sunrise) to t(d.sunrise),
                    stringResource(R.string.lbl_sunset) to t(d.sunset),
                    stringResource(R.string.lbl_brahma) to span(d.brahmaMuhurta.start, d.brahmaMuhurta.end),
                    stringResource(R.string.lbl_abhijit) to span(d.abhijit.start, d.abhijit.end),
                    stringResource(R.string.lbl_rahu) to span(d.rahuKaal.start, d.rahuKaal.end),
                    stringResource(R.string.lbl_yamaganda) to span(d.yamaganda.start, d.yamaganda.end),
                    stringResource(R.string.lbl_gulika) to span(d.gulika.start, d.gulika.end),
                    stringResource(R.string.lbl_day_length) to engine.durationText(d.sunrise, d.sunset).str(),
                ), warnKey = stringResource(R.string.lbl_rahu)
            )
        }
        if (upcoming.isNotEmpty()) {
            Gap(24.dp)
            Eyebrow(stringResource(R.string.coming_up))
            Gap(6.dp)
            upcoming.forEach { o ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).pressable(pressedScale = 0.98f) { onPick(o.date) }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.widthIn(min = 52.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Fmt.num(o.date.dayOfMonth, locale), style = serif(24.sp, p.ink, FontWeight.SemiBold, lineHeight = 24.sp))
                        Text(Fmt.date(o.date, "LLL", locale).uppercase(locale), style = sans(10.sp, p.muted, spacing = 1.sp))
                    }
                    HGap(12.dp)
                    Box(Modifier.size(8.dp).clip(CircleShape).background(kindColor(p, o)))
                    HGap(10.dp)
                    Column(Modifier.weight(1f)) {
                        Text(o.name.str(), style = serif(18.sp, p.ink, FontWeight.Medium), maxLines = 1)
                        Text(Fmt.date(o.date, "EEEE", locale).let { if (o.fasting) stringResource(R.string.with_vrat, it) else it }, style = sans(12.sp, p.muted))
                    }
                    Glyph(G.CHEVRON, 16.dp, p.muted)
                }
            }
        }
        Gap(18.dp)
        Text(stringResource(R.string.calc_footer, placeName(engine.place), engine.place.zone),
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
                Text(o.name.str(), style = serif(20.sp, p.ink, FontWeight.SemiBold), modifier = Modifier.weight(1f, fill = false))
                if (o.fasting) { HGap(8.dp); Tag(stringResource(R.string.tag_vrat), c) }
            }
            Gap(3.dp)
            Text(o.description.str(), style = sans(13.sp, p.inkSoft, lineHeight = 19.sp))
            o.eclipse?.let { e -> EclipseLines(e, o.date, c) }
            o.parana?.let {
                Gap(6.dp)
                val l = currentLocale()
                Text(stringResource(R.string.parana_line, "${Fmt.date(it.start, "EEEdMMM", l)}, ${Fmt.time(it.start, l)} – ${Fmt.time(it.end, l)}"),
                    style = sans(13.sp, p.ink, FontWeight.Medium))
            }
            o.moonrise?.let {
                Gap(6.dp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Glyph(G.MOON, 14.dp, c)
                    HGap(6.dp)
                    Text(stringResource(R.string.moonrise_at, Fmt.time(it, currentLocale())), style = sans(13.sp, p.ink, FontWeight.Medium))
                }
            }
        }
    }
}

@Composable
private fun EclipseLines(e: EclipseInfo, day: LocalDate, accent: androidx.compose.ui.graphics.Color) {
    val p = pal
    val l = currentLocale()
    // Times on another day than the card's carry their weekday, e.g. the end of an eclipse after midnight.
    fun t(z: java.time.ZonedDateTime) = if (z.toLocalDate() == day) Fmt.time(z, l) else "${Fmt.date(z, "EEE", l)} ${Fmt.time(z, l)}"
    val city = placeName(e.place)
    val lines = buildList {
        add(stringResource(R.string.eclipse_times, t(e.begin), t(e.max), t(e.end)))
        e.inner?.let { add(stringResource(if (e.kind == EclipseKind.SOLAR_ANNULAR) R.string.eclipse_annular else R.string.eclipse_total, t(it.start), t(it.end))) }
        add(stringResource(R.string.eclipse_magnitude, String.format(l, "%.2f", e.magnitude)))
        add(stringResource(when (e.visibility) {
            Visibility.FULL -> R.string.eclipse_visible; Visibility.PARTLY -> R.string.eclipse_partly; Visibility.NONE -> R.string.eclipse_not_visible
        }, city))
        e.sutak?.let { add(stringResource(R.string.eclipse_sutak, t(it))) }
    }
    Gap(6.dp)
    lines.forEachIndexed { i, line ->
        Text(line, style = sans(13.sp, if (i == 0) p.ink else p.inkSoft, if (i == 0) FontWeight.Medium else FontWeight.Normal, lineHeight = 18.sp))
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
