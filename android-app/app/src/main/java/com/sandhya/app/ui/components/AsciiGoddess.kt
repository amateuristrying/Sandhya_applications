package com.sandhya.app.ui.components

import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.sandhya.app.R
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * The Devi rendered on-device as living ASCII.
 *
 * The source engraving (drawable-nodpi/goddess_source) is sampled into a character grid on the
 * device at the size it will be drawn. On first appearance every glyph scrambles and resolves
 * outward from her face; afterwards a slow diagonal light sweeps across the figure and the
 * stippled halo twinkles, so the image breathes without ever becoming busy.
 */
@Composable
fun AsciiGoddess(modifier: Modifier = Modifier, ink: Color, cols: Int = 120, playIntro: Boolean = true) {
    val context = LocalContext.current
    val source = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.goddess_source, BitmapFactory.Options().apply { inScaled = false })
    }
    val lum = remember(source) {
        val w = source.width; val h = source.height
        val px = IntArray(w * h).also { source.getPixels(it, 0, w, 0, 0, w, h) }
        FloatArray(w * h) { i -> val c = px[i]; ((c shr 16 and 255) * 0.3f + (c shr 8 and 255) * 0.59f + (c and 255) * 0.11f) / 255f } to (w to h)
    }
    val start = remember { System.currentTimeMillis() - if (playIntro) 0 else 10_000 }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) withFrameMillis { now = System.currentTimeMillis() } }

    val paint = remember {
        // Linear + subpixel text keeps glyph advances fractional. Without them a 8.65 px cell is drawn at 8 px,
        // every row comes out ~8% narrower than laid out and the figure drifts left of centre.
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.LINEAR_TEXT_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
    }
    // Grid is rebuilt only when the canvas size changes.
    val gridCache = remember { arrayOfNulls<Grid>(1) }

    Canvas(modifier) {
        val (values, dims) = lum
        val (iw, ih) = dims
        val grid = gridCache[0]?.takeIf { it.w == size.width && it.h == size.height }
            ?: buildGrid(values, iw, ih, size.width, size.height, cols, paint).also { gridCache[0] = it }
        val t = (now - start) / 1000f
        drawIntoCanvas { c ->
            val nc = c.nativeCanvas
            paint.textSize = grid.textSize
            val base = ink.toArgb()
            val buf = CharArray(grid.cols)
            for (layer in 0 until 3) {
                paint.color = base
                paint.alpha = when (layer) { 0 -> 95; 1 -> 175; else -> 255 }
                for (r in 0 until grid.rows) {
                    var any = false
                    for (cIdx in 0 until grid.cols) {
                        val i = r * grid.cols + cIdx
                        val target = grid.level[i]
                        var ch = ' '
                        if (target > 0) {
                            val reveal = grid.reveal[i]
                            var lvl = target
                            if (t < reveal) {
                                // scramble: random glyph, faint, flickering ~15 fps
                                val seed = (i * 7919 + (t * 15).toInt() * 104729)
                                lvl = 1 + abs(seed % (RAMP.length - 1))
                                if (layer != 0) { buf[cIdx] = ' '; continue }
                            } else {
                                // light sweep: a soft diagonal band every ~7s brightens the engraving
                                val phase = ((t - 2.6f) % 7f) / 7f
                                val bandPos = phase * 1.6f - 0.3f
                                val d = (grid.nx[i] * 0.6f + grid.ny[i] * 0.4f) - bandPos
                                if (t > 2.6f && abs(d) < 0.06f) lvl = min(RAMP.length - 1, lvl + 2)
                                // halo twinkle
                                if (grid.halo[i] && sin(t * 2.2f + grid.seed[i] * 6.28f) > 0.93f) lvl = min(RAMP.length - 1, lvl + 3)
                            }
                            val lay = when { lvl <= 3 -> 0; lvl <= 6 -> 1; else -> 2 }
                            if (lay == layer || (t < reveal && layer == 0)) { ch = RAMP[lvl]; any = true }
                        }
                        buf[cIdx] = ch
                    }
                    if (any) nc.drawText(buf, 0, grid.cols, grid.x0, grid.y0 + (r + 1) * grid.lineH, paint)
                }
            }
        }
    }
}

private const val RAMP = " .,:;-=+*#%@"

private class Grid(
    val w: Float, val h: Float, val cols: Int, val rows: Int, val textSize: Float, val lineH: Float, val x0: Float, val y0: Float,
    val level: IntArray, val reveal: FloatArray, val nx: FloatArray, val ny: FloatArray, val halo: BooleanArray, val seed: FloatArray,
)

private fun buildGrid(lum: FloatArray, iw: Int, ih: Int, w: Float, h: Float, colsWanted: Int, paint: Paint): Grid {
    // Size the font so the figure fits both width and height (monospace cells are ~0.6 × 1.0 em).
    paint.textSize = 100f
    val charAspect = paint.measureText("M") / 100f       // width per unit text size
    val imgAspect = ih.toFloat() / iw
    // With line height = text size, rows depend only on columns; then fit to whichever side binds.
    val cols = colsWanted
    val rows = (cols * charAspect * imgAspect).toInt().coerceAtLeast(1)
    val textSize = min(w / (cols * charAspect), h / rows)
    val lineFactor = 1.0f
    val lineH = textSize * lineFactor
    // Centre on the width the row will really occupy at this size, not the estimate above.
    paint.textSize = textSize
    val gridW = paint.measureText(CharArray(cols) { 'M' }, 0, cols)
    val gridH = rows * lineH
    val x0 = (w - gridW) / 2
    // Row r is drawn on baseline y0 + (r + 1) · lineH, so the ink runs from the first baseline minus the ascent
    // to the last baseline plus the descent. Centre that span, not the cells.
    val inkH = gridH - lineH - paint.ascent() + paint.descent()
    val y0 = (h - inkH) / 2 - lineH - paint.ascent()
    val n = cols * rows
    val level = IntArray(n); val reveal = FloatArray(n); val nx = FloatArray(n); val ny = FloatArray(n)
    val halo = BooleanArray(n); val seed = FloatArray(n)
    val rnd = Random(11)
    val faceX = 0.5f; val faceY = 0.24f   // her face, in normalised image space
    for (r in 0 until rows) for (c in 0 until cols) {
        val i = r * cols + c
        val u0 = c.toFloat() / cols; val v0 = r.toFloat() / rows
        val u1 = (c + 1f) / cols; val v1 = (r + 1f) / rows
        var sum = 0f; var cnt = 0
        val xa = (u0 * iw).toInt(); val xb = max(xa + 1, (u1 * iw).toInt())
        val ya = (v0 * ih).toInt(); val yb = max(ya + 1, (v1 * ih).toInt())
        for (y in ya until min(yb, ih)) for (x in xa until min(xb, iw)) { sum += lum[y * iw + x]; cnt++ }
        val l = if (cnt > 0) sum / cnt else 1f
        val dark = (1f - l).coerceIn(0f, 1f)
        // gentle curve so mid-tones read as stipple rather than solid blocks
        val lv = if (dark < 0.06f) 0 else (1 + (Math.pow(dark.toDouble(), 1.3) * (RAMP.length - 2)).toInt()).coerceAtMost(RAMP.length - 1)
        level[i] = lv
        nx[i] = u0; ny[i] = v0
        val dist = hypot(u0 - faceX, (v0 - faceY) * 1.1f)
        reveal[i] = 0.25f + dist * 2.1f + rnd.nextFloat() * 0.45f
        halo[i] = v0 < 0.42f && lv in 1..4 && hypot(u0 - 0.5f, v0 - 0.2f) > 0.16f
        seed[i] = rnd.nextFloat()
    }
    return Grid(w, h, cols, rows, textSize, lineH, x0, y0, level, reveal, nx, ny, halo, seed)
}
