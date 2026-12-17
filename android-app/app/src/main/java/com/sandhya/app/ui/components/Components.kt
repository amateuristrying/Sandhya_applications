package com.sandhya.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandhya.app.R
import com.sandhya.app.ui.motion.pressable
import com.sandhya.app.ui.motion.Ease
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif
import kotlin.random.Random

// ─── Paper ───────────────────────────────────────────────────────────────────

private var grainCache: ImageBitmap? = null

private fun grain(): ImageBitmap = grainCache ?: run {
    val size = 160
    val bmp = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
    val rnd = Random(7)
    for (y in 0 until size) for (x in 0 until size) {
        val v = rnd.nextInt(0, 255)
        val a = if (rnd.nextFloat() < 0.5f) rnd.nextInt(0, 16) else 0
        bmp.setPixel(x, y, android.graphics.Color.argb(a, v, v, v))
    }
    bmp.asImageBitmap().also { grainCache = it }
}

/** Cream (or night) paper with a fine, static grain — the texture of the reference design. */
@Composable
fun Paper(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val p = pal
    val g = remember { grain() }
    Box(
        modifier.fillMaxSize().background(p.bg).drawGrain(g, if (p.dark) 0.5f else 1f),
        content = content,
    )
}

private fun Modifier.drawGrain(g: ImageBitmap, alpha: Float) = this.drawBehind {
    val shader = android.graphics.BitmapShader(g.asAndroidBitmap(), android.graphics.Shader.TileMode.REPEAT, android.graphics.Shader.TileMode.REPEAT)
    drawRect(ShaderBrush(shader), alpha = alpha)
}

// ─── Brand ───────────────────────────────────────────────────────────────────

@Composable
fun Emblem(size: Dp, modifier: Modifier = Modifier, tint: Color = pal.ink) {
    Image(
        painterResource(R.drawable.emblem), contentDescription = stringResource(R.string.emblem_cd),
        modifier = modifier.size(size * (341f / 465f), size), colorFilter = ColorFilter.tint(tint),
    )
}

@Composable
fun Wordmark(emblemSize: Dp = 64.dp, textSize: Int = 44, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Emblem(emblemSize)
        Spacer(Modifier.width(10.dp))
        Text("Sandhya", style = serif(textSize.sp, pal.ink, FontWeight.Medium))
    }
}

// ─── Icons (hand-drawn line glyphs on a 24-unit grid) ───────────────────────

enum class G { MENU, BACK, HELP, ALARM, ASTRO, FAST, CHAT, SETTINGS, CLOSE, PLUS, CHECK, SUN, MOON, MAIL, PHONE, CHEVRON, SEND, PLAY, PAUSE, TRASH, PIN, BELL, USER, LINK, CAL, FLAME, LOTUS }

@Composable
fun Glyph(g: G, size: Dp = 24.dp, color: Color = pal.ink, modifier: Modifier = Modifier, stroke: Float = 1.7f) {
    Canvas(modifier.size(size)) { drawGlyph(g, color, stroke) }
}

fun DrawScope.drawGlyph(g: G, color: Color, strokeW: Float = 1.7f) {
    val s = size.width / 24f
    val st = Stroke(strokeW * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun path(b: Path.() -> Unit) = drawPath(Path().apply(b), color, style = st)
    fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(color, Offset(x1 * s, y1 * s), Offset(x2 * s, y2 * s), strokeW * s, StrokeCap.Round)
    fun circle(cx: Float, cy: Float, r: Float, fill: Boolean = false) =
        if (fill) drawCircle(color, r * s, Offset(cx * s, cy * s)) else drawCircle(color, r * s, Offset(cx * s, cy * s), style = st)
    when (g) {
        G.MENU -> { line(4f, 7f, 20f, 7f); line(4f, 12f, 16f, 12f); line(4f, 17f, 20f, 17f) }
        G.BACK -> path { moveTo(15f * s, 5f * s); lineTo(8f * s, 12f * s); lineTo(15f * s, 19f * s) }
        G.CHEVRON -> path { moveTo(9f * s, 5f * s); lineTo(16f * s, 12f * s); lineTo(9f * s, 19f * s) }
        G.HELP -> { circle(12f, 12f, 9.5f); path { moveTo(9.3f * s, 9.4f * s); cubicTo(9.3f * s, 6.4f * s, 14.8f * s, 6.4f * s, 14.8f * s, 9.4f * s); cubicTo(14.8f * s, 11.4f * s, 12f * s, 11.6f * s, 12f * s, 13.8f * s) }; circle(12f, 17f, 0.9f, true) }
        G.ALARM -> { circle(12f, 13f, 7.5f); line(12f, 13f, 12f, 9f); line(12f, 13f, 14.8f, 14.6f); line(4f, 6f, 7f, 3.6f); line(20f, 6f, 17f, 3.6f) }
        G.ASTRO -> { circle(12f, 12f, 3.2f); for (i in 0 until 8) { val a = Math.toRadians(i * 45.0); line(12f + 5.6f * kotlin.math.cos(a).toFloat(), 12f + 5.6f * kotlin.math.sin(a).toFloat(), 12f + 8.6f * kotlin.math.cos(a).toFloat(), 12f + 8.6f * kotlin.math.sin(a).toFloat()) } }
        G.FAST -> { path { moveTo(4f * s, 12f * s); lineTo(20f * s, 12f * s); cubicTo(20f * s, 17f * s, 16f * s, 20f * s, 12f * s, 20f * s); cubicTo(8f * s, 20f * s, 4f * s, 17f * s, 4f * s, 12f * s) }; path { moveTo(12f * s, 9f * s); cubicTo(10f * s, 7f * s, 12.5f * s, 5.5f * s, 11f * s, 3.5f * s) }; path { moveTo(15.5f * s, 9f * s); cubicTo(14f * s, 7.5f * s, 16f * s, 6f * s, 15f * s, 4.8f * s) } }
        G.CHAT -> { path { moveTo(5f * s, 5f * s); lineTo(19f * s, 5f * s); quadraticTo(21f * s, 5f * s, 21f * s, 7f * s); lineTo(21f * s, 15f * s); quadraticTo(21f * s, 17f * s, 19f * s, 17f * s); lineTo(10f * s, 17f * s); lineTo(6f * s, 20.5f * s); lineTo(6f * s, 17f * s); lineTo(5f * s, 17f * s); quadraticTo(3f * s, 17f * s, 3f * s, 15f * s); lineTo(3f * s, 7f * s); quadraticTo(3f * s, 5f * s, 5f * s, 5f * s) }; circle(8.5f, 11f, 0.9f, true); circle(12f, 11f, 0.9f, true); circle(15.5f, 11f, 0.9f, true) }
        G.SETTINGS -> { circle(12f, 12f, 3f); circle(12f, 12f, 7f); for (i in 0 until 8) { val a = Math.toRadians(i * 45.0 + 22.5); line(12f + 7f * kotlin.math.cos(a).toFloat(), 12f + 7f * kotlin.math.sin(a).toFloat(), 12f + 9.4f * kotlin.math.cos(a).toFloat(), 12f + 9.4f * kotlin.math.sin(a).toFloat()) } }
        G.CLOSE -> { line(6f, 6f, 18f, 18f); line(18f, 6f, 6f, 18f) }
        G.PLUS -> { line(12f, 5f, 12f, 19f); line(5f, 12f, 19f, 12f) }
        G.CHECK -> path { moveTo(5f * s, 12.5f * s); lineTo(10f * s, 17f * s); lineTo(19f * s, 7f * s) }
        G.SUN -> { circle(12f, 12f, 4f); for (i in 0 until 8) { val a = Math.toRadians(i * 45.0); line(12f + 6.5f * kotlin.math.cos(a).toFloat(), 12f + 6.5f * kotlin.math.sin(a).toFloat(), 12f + 9f * kotlin.math.cos(a).toFloat(), 12f + 9f * kotlin.math.sin(a).toFloat()) } }
        G.MOON -> path { moveTo(15.5f * s, 3.8f * s); cubicTo(9f * s, 4.5f * s, 6.5f * s, 12f * s, 10f * s, 16.5f * s); cubicTo(12.5f * s, 19.8f * s, 17.5f * s, 20.2f * s, 20.5f * s, 17.5f * s); cubicTo(14f * s, 17.8f * s, 11.5f * s, 9.5f * s, 15.5f * s, 3.8f * s) }
        G.MAIL -> { drawRoundRect(color, Offset(3f * s, 5.5f * s), Size(18f * s, 13f * s), CornerRadius(2f * s), style = st); path { moveTo(3.5f * s, 6.5f * s); lineTo(12f * s, 13f * s); lineTo(20.5f * s, 6.5f * s) } }
        G.PHONE -> { drawRoundRect(color, Offset(7f * s, 3f * s), Size(10f * s, 18f * s), CornerRadius(2.2f * s), style = st); line(10.5f, 18f, 13.5f, 18f) }
        G.SEND -> path { moveTo(4f * s, 12f * s); lineTo(20f * s, 4f * s); lineTo(14f * s, 20f * s); lineTo(11f * s, 13f * s); close() }
        G.PLAY -> path { moveTo(8f * s, 5.5f * s); lineTo(18.5f * s, 12f * s); lineTo(8f * s, 18.5f * s); close() }
        G.PAUSE -> { line(9f, 6f, 9f, 18f); line(15f, 6f, 15f, 18f) }
        G.TRASH -> { line(4.5f, 7f, 19.5f, 7f); path { moveTo(6.5f * s, 7f * s); lineTo(7.5f * s, 20f * s); lineTo(16.5f * s, 20f * s); lineTo(17.5f * s, 7f * s) }; path { moveTo(9.5f * s, 7f * s); lineTo(9.5f * s, 4f * s); lineTo(14.5f * s, 4f * s); lineTo(14.5f * s, 7f * s) } }
        G.PIN -> { path { moveTo(12f * s, 21f * s); cubicTo(6f * s, 14f * s, 5f * s, 11.5f * s, 5f * s, 9.5f * s); cubicTo(5f * s, 5.5f * s, 8f * s, 3f * s, 12f * s, 3f * s); cubicTo(16f * s, 3f * s, 19f * s, 5.5f * s, 19f * s, 9.5f * s); cubicTo(19f * s, 11.5f * s, 18f * s, 14f * s, 12f * s, 21f * s) }; circle(12f, 9.5f, 2.6f) }
        G.BELL -> { path { moveTo(6f * s, 16.5f * s); lineTo(6f * s, 11f * s); cubicTo(6f * s, 7f * s, 8.5f * s, 4.5f * s, 12f * s, 4.5f * s); cubicTo(15.5f * s, 4.5f * s, 18f * s, 7f * s, 18f * s, 11f * s); lineTo(18f * s, 16.5f * s) }; line(4.5f, 16.5f, 19.5f, 16.5f); line(10.5f, 19.5f, 13.5f, 19.5f) }
        G.USER -> { circle(12f, 8.5f, 3.8f); path { moveTo(4.5f * s, 20f * s); cubicTo(5.5f * s, 15f * s, 9f * s, 14f * s, 12f * s, 14f * s); cubicTo(15f * s, 14f * s, 18.5f * s, 15f * s, 19.5f * s, 20f * s) } }
        G.LINK -> { drawRoundRect(color, Offset(3f * s, 9f * s), Size(10f * s, 6f * s), CornerRadius(3f * s), style = st); drawRoundRect(color, Offset(11f * s, 9f * s), Size(10f * s, 6f * s), CornerRadius(3f * s), style = st) }
        G.CAL -> { drawRoundRect(color, Offset(3.5f * s, 5f * s), Size(17f * s, 15.5f * s), CornerRadius(2.5f * s), style = st); line(3.5f, 10f, 20.5f, 10f); line(8f, 3f, 8f, 6.5f); line(16f, 3f, 16f, 6.5f) }
        G.FLAME -> path { moveTo(12f * s, 21f * s); cubicTo(7f * s, 21f * s, 5.5f * s, 17f * s, 7f * s, 13.5f * s); cubicTo(8f * s, 11f * s, 10.5f * s, 10f * s, 10f * s, 6f * s); cubicTo(13.5f * s, 7.5f * s, 15f * s, 10.5f * s, 14.5f * s, 13f * s); cubicTo(16f * s, 12.5f * s, 16.5f * s, 11f * s, 16.5f * s, 10f * s); cubicTo(18.5f * s, 13f * s, 18.5f * s, 21f * s, 12f * s, 21f * s) }
        G.LOTUS -> { path { moveTo(12f * s, 18f * s); cubicTo(9f * s, 15f * s, 9f * s, 9f * s, 12f * s, 5f * s); cubicTo(15f * s, 9f * s, 15f * s, 15f * s, 12f * s, 18f * s) }; path { moveTo(12f * s, 18f * s); cubicTo(7f * s, 18f * s, 4f * s, 14f * s, 4f * s, 10f * s); cubicTo(7f * s, 10.5f * s, 9.5f * s, 12.5f * s, 10.5f * s, 15f * s) }; path { moveTo(12f * s, 18f * s); cubicTo(17f * s, 18f * s, 20f * s, 14f * s, 20f * s, 10f * s); cubicTo(17f * s, 10.5f * s, 14.5f * s, 12.5f * s, 13.5f * s, 15f * s) } }
    }
}

@Composable
fun IconButton(g: G, modifier: Modifier = Modifier, size: Dp = 44.dp, tint: Color = pal.ink, bg: Color = Color.Transparent, onClick: () -> Unit) {
    Box(modifier.size(size).clip(CircleShape).background(bg).pressable(pressedScale = 0.88f, onClick = onClick), contentAlignment = Alignment.Center) {
        Glyph(g, size * 0.55f, tint)
    }
}

// ─── Buttons ─────────────────────────────────────────────────────────────────

/** The main button. Disabled, it is a quiet outline; when it becomes enabled, ink spreads out from its centre to fill it. */
@Composable
fun InkButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, leading: G? = null, height: Dp = 60.dp, onClick: () -> Unit) {
    val p = pal
    val fill by animateFloatAsState(if (enabled) 1f else 0f, tween(650, easing = Ease.ExpoOut), label = "inkFill")
    val fg by animateColorAsState(if (enabled) p.onInk else p.muted, tween(300), label = "inkFg")
    val shape = RoundedCornerShape(50)
    Row(
        modifier.fillMaxWidth().height(height).clip(shape)
            .border(1.dp, p.ink.copy(alpha = 0.22f * (1f - fill)), shape)
            .drawBehind {
                if (fill > 0.001f) {
                    val w = size.width * fill
                    val h = size.height * (0.5f + 0.5f * fill)
                    drawRoundRect(p.ink, Offset((size.width - w) / 2f, (size.height - h) / 2f), Size(w, h), CornerRadius(h / 2f))
                }
            }
            .pressable(enabled = enabled, pressedScale = 0.97f, onClick = onClick).padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (leading != null) {
            Glyph(leading, 22.dp, fg)
            Box(Modifier.padding(horizontal = 16.dp).width(1.dp).height(26.dp).background(fg.copy(alpha = 0.5f)))
        }
        Text(text, style = sans(17.sp, fg, FontWeight.Normal, spacing = 0.2.sp))
    }
}

@Composable
fun OutlineButton(text: String, modifier: Modifier = Modifier, leading: G? = null, height: Dp = 56.dp, onClick: () -> Unit) {
    val p = pal
    Row(
        modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).border(1.6.dp, p.ink, RoundedCornerShape(50))
            .pressable(pressedScale = 0.97f, onClick = onClick).padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (leading != null) {
            Glyph(leading, 22.dp, p.ink)
            Box(Modifier.padding(horizontal = 14.dp).width(1.dp).height(24.dp).background(p.ink.copy(alpha = 0.6f)))
        }
        Text(text, style = sans(16.sp, p.ink))
    }
}

@Composable
fun TextLink(text: String, color: Color = pal.accent, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Text(text, style = sans(14.sp, color, FontWeight.Medium), modifier = modifier.pressable(pressedScale = 0.95f, onClick = onClick).padding(vertical = 6.dp))
}

// ─── Surfaces ────────────────────────────────────────────────────────────────

@Composable
fun SoftCard(modifier: Modifier = Modifier, padding: Dp = 18.dp, color: Color = pal.surface, content: @Composable ColumnScope.() -> Unit) {
    val p = pal
    Column(
        modifier.clip(RoundedCornerShape(24.dp)).background(color).border(1.dp, p.line.copy(alpha = 0.7f), RoundedCornerShape(24.dp)).padding(padding),
        content = content,
    )
}

@Composable
fun Eyebrow(text: String, color: Color = pal.muted, modifier: Modifier = Modifier) {
    Text(text.uppercase(), style = sans(11.sp, color, FontWeight.Medium, spacing = 1.6.sp), modifier = modifier)
}

@Composable
fun Hairline(modifier: Modifier = Modifier) = Box(modifier.fillMaxWidth().height(1.dp).background(pal.line))

@Composable
fun Gap(h: Dp) = Spacer(Modifier.height(h))

@Composable
fun HGap(w: Dp) = Spacer(Modifier.width(w))

@Composable
fun Tag(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, style = sans(11.sp, color, FontWeight.Medium))
    }
}

/** Page header with back arrow and serif title — used by the drawer destinations. */
@Composable
fun PageHeader(title: String, subtitle: String, onBack: () -> Unit, trailing: @Composable RowScope.() -> Unit = {}) {
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp).padding(top = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(G.BACK, onClick = onBack)
            Box(Modifier.weight(1f))
            trailing()
        }
        Column(Modifier.padding(horizontal = 12.dp)) {
            Text(title, style = serif(38.sp, pal.ink, FontWeight.Medium, lineHeight = 42.sp))
            Text(subtitle, style = serif(17.sp, pal.inkSoft, FontWeight.Normal, italic = true))
        }
    }
}

// ─── Controls ────────────────────────────────────────────────────────────────

@Composable
fun SandhyaSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = pal
    val x by animateDpAsState(if (checked) 20.dp else 0.dp, spring(0.6f, 500f), label = "sw")
    val track by animateColorAsState(if (checked) p.ink else p.line, tween(220), label = "swt")
    Box(Modifier.size(48.dp, 28.dp).clip(RoundedCornerShape(50)).background(track).pressable(pressedScale = 0.92f) { onChange(!checked) }.padding(3.dp)) {
        Box(Modifier.offset(x = x).size(22.dp).clip(CircleShape).background(if (checked) p.onInk else p.surface))
    }
}

/** Segmented control with a sliding ink pill. */
@Composable
fun Segmented(options: List<String>, selected: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    val p = pal
    BoxWithConstraints(modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(50)).background(p.surface2).padding(4.dp)) {
        val w = maxWidth / options.size
        val x by animateDpAsState(w * selected, spring(0.75f, 420f), label = "seg")
        Box(Modifier.offset(x = x).width(w).fillMaxHeight().clip(RoundedCornerShape(50)).background(p.ink))
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { i, o ->
                val c by animateColorAsState(if (i == selected) p.onInk else p.inkSoft, tween(220), label = "segc")
                Box(Modifier.weight(1f).fillMaxHeight().pressable(pressedScale = 0.96f) { onSelect(i) }, contentAlignment = Alignment.Center) {
                    // One line, shrinking to fit, so long Tamil or Telugu words never wrap inside the pill.
                    BasicText(o, Modifier.padding(horizontal = 6.dp), style = sans(14.sp, c, FontWeight.Medium), maxLines = 1,
                        autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 14.sp, stepSize = 0.5.sp))
                }
            }
        }
    }
}

@Composable
fun Field(
    value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier,
    keyboard: KeyboardType = KeyboardType.Text, leading: @Composable (() -> Unit)? = null, singleLine: Boolean = true,
    style: TextStyle? = null, onDone: (() -> Unit)? = null,
) {
    val p = pal
    val ts = style ?: sans(16.sp, p.ink)
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(p.surface).border(1.dp, p.line, RoundedCornerShape(18.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) { leading(); HGap(10.dp) }
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = singleLine, textStyle = ts,
            cursorBrush = SolidColor(p.accent),
            keyboardOptions = KeyboardOptions(keyboardType = keyboard, imeAction = if (onDone != null) ImeAction.Send else ImeAction.Done),
            keyboardActions = KeyboardActions(onSend = { onDone?.invoke() }),
            modifier = Modifier.weight(1f),
            decorationBox = { inner -> Box { if (value.isEmpty()) Text(placeholder, style = ts.copy(color = p.muted)); inner() } },
        )
    }
}

/** Bottom sheet in paper colours with a drag handle. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val p = pal
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = p.bg,
        scrimColor = Color.Black.copy(alpha = 0.32f),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = { Box(Modifier.padding(top = 12.dp, bottom = 6.dp).size(42.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(p.line)) },
    ) { Column(Modifier.navigationBarsPadding().imePadding(), content = content) }
}

/** Selectable row used in lists and pickers. */
@Composable
fun ChoiceRow(title: String, subtitle: String? = null, selected: Boolean, onClick: () -> Unit) {
    val p = pal
    val bg by animateColorAsState(if (selected) p.surface2 else Color.Transparent, tween(200), label = "cr")
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(bg).pressable(pressedScale = 0.98f, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = sans(16.sp, p.ink, if (selected) FontWeight.Medium else FontWeight.Normal))
            if (subtitle != null) Text(subtitle, style = sans(12.sp, p.muted))
        }
        if (selected) Glyph(G.CHECK, 20.dp, p.accent, stroke = 2.2f)
    }
}

/** Little moon showing the current phase (lit fraction, waxing/waning). */
@Composable
fun MoonPhase(illum: Float, waxing: Boolean, size: Dp, lit: Color = pal.gold, dark: Color = pal.line, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2
        val c = Offset(r, r)
        drawCircle(dark, r, c)
        // Lit half on the bright limb (right when waxing, left when waning) …
        drawArc(lit, if (waxing) -90f else 90f, 180f, useCenter = true, topLeft = Offset.Zero, size = Size(2 * r, 2 * r))
        // … then the terminator: an ellipse that adds light past half, or shadow before it.
        val ew = r * kotlin.math.abs(1f - 2f * illum)
        drawOval(if (illum > 0.5f) lit else dark, topLeft = Offset(c.x - ew, 0f), size = Size(2 * ew, 2 * r))
    }
}


/** Marigold-petal burst over the page; fires when [trigger] increments. */
@Composable
fun ConfettiLayer(trigger: Int) = com.sandhya.app.ui.motion.ConfettiBurst(trigger)
