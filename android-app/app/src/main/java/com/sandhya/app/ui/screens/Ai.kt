package com.sandhya.app.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.sandhya.app.R
import com.sandhya.app.ai.LocalSandhya
import com.sandhya.app.l10n.Lang
import com.sandhya.app.data.AppState
import com.sandhya.app.ui.components.Emblem
import com.sandhya.app.ui.components.Field
import com.sandhya.app.ui.components.G
import com.sandhya.app.ui.components.Gap
import com.sandhya.app.ui.components.Glyph
import com.sandhya.app.ui.components.HGap
import com.sandhya.app.ui.components.PageHeader
import com.sandhya.app.ui.components.Paper
import com.sandhya.app.ui.motion.pressable
import com.sandhya.app.ui.motion.reveal
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class Msg(val id: Long, val fromUser: Boolean, val text: String)


@Composable
fun AiScreen(state: AppState, onBack: () -> Unit) {
    val p = pal
    val ctx = LocalContext.current
    val brain = remember(state.engine, ctx) { LocalSandhya(state.engine, ctx.resources, Lang.english(ctx)) }
    val first = state.profile?.name?.split(" ")?.first() ?: stringResource(R.string.friend)
    val greeting = stringResource(R.string.ai_greeting, first)
    var messages by remember { mutableStateOf(listOf(Msg(0, false, greeting))) }
    // Chips show the question in the app language but ask the curated library in English, which it understands.
    val suggestions = stringArrayResource(R.array.ai_suggestions)
    val suggestionQueries = remember(ctx) { Lang.english(ctx).getStringArray(R.array.ai_suggestions) }
    var input by remember { mutableStateOf("") }
    var thinking by remember { mutableStateOf(false) }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(messages.size, thinking) { list.animateScrollToItem(messages.size) }

    fun send(t: String, query: String = t) {
        val q = t.trim(); if (q.isEmpty() || thinking) return
        messages = messages + Msg(System.nanoTime(), true, q); input = ""; thinking = true
        scope.launch {
            val r = withContext(Dispatchers.Default) { brain.reply(messages.map { it.fromUser to it.text }, query.trim()) }
            delay(450)
            messages = messages + Msg(System.nanoTime(), false, r); thinking = false
        }
    }

    Paper {
        Column(Modifier.fillMaxSize().imePadding()) {
            PageHeader(stringResource(R.string.ai_title), stringResource(R.string.ai_sub), onBack)
            LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), state = list) {
                items(messages, key = { it.id }) { m -> Bubble(m) }
                item { if (thinking) Typing() else Gap(6.dp) }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                suggestions.forEachIndexed { i, s ->
                    Box(Modifier.clip(RoundedCornerShape(50)).border(1.dp, p.line, RoundedCornerShape(50)).background(p.surface)
                        .pressable(pressedScale = 0.94f) { send(s, suggestionQueries.getOrElse(i) { s }) }.padding(horizontal = 14.dp, vertical = 9.dp)) {
                        Text(s, style = sans(13.sp, p.inkSoft))
                    }
                }
            }
            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Field(input, { input = it }, stringResource(R.string.ask_hint), Modifier.weight(1f), onDone = { send(input) })
                HGap(10.dp)
                Box(Modifier.size(52.dp).clip(CircleShape).background(if (input.isBlank()) p.line else p.ink)
                    .pressable(enabled = input.isNotBlank(), pressedScale = 0.88f) { send(input) }, contentAlignment = Alignment.Center) {
                    Glyph(G.SEND, 20.dp, p.onInk)
                }
            }
            Text(stringResource(R.string.ai_disclaimer),
                style = sans(10.sp, p.muted), modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp))
        }
    }
}

@Composable
private fun Bubble(m: Msg) {
    val p = pal
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).reveal(0, offsetY = 14.dp, duration = 420),
        horizontalArrangement = if (m.fromUser) Arrangement.End else Arrangement.Start, verticalAlignment = Alignment.Top) {
        if (!m.fromUser) { Box(Modifier.padding(top = 4.dp)) { Emblem(26.dp) }; HGap(8.dp) }
        Box(
            Modifier.widthIn(max = 300.dp)
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = if (m.fromUser) 22.dp else 6.dp, bottomEnd = if (m.fromUser) 6.dp else 22.dp))
                .background(if (m.fromUser) p.ink else p.surface).then(if (m.fromUser) Modifier else Modifier.border(1.dp, p.line,
                    RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 6.dp, bottomEnd = 22.dp)))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(rich(m.text), style = if (m.fromUser) sans(15.sp, p.onInk, lineHeight = 21.sp) else serif(17.sp, p.ink, lineHeight = 23.sp))
        }
    }
}

@Composable
private fun Typing() {
    val p = pal
    val t = rememberInfiniteTransition(label = "typing")
    Row(Modifier.padding(start = 34.dp, top = 6.dp, bottom = 6.dp).clip(RoundedCornerShape(18.dp)).background(p.surface).padding(horizontal = 16.dp, vertical = 14.dp)) {
        repeat(3) { i ->
            val y by t.animateFloat(0f, -5f, infiniteRepeatable(tween(380, delayMillis = i * 130), RepeatMode.Reverse), label = "d$i")
            Box(Modifier.padding(horizontal = 3.dp).graphicsLayer { translationY = y * density }.size(7.dp).clip(CircleShape).background(p.muted))
        }
    }
}

/** Minimal markdown: **bold** and *italic*. */
private fun rich(s: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < s.length) {
        when {
            s.startsWith("**", i) -> { val e = s.indexOf("**", i + 2); if (e < 0) { append(s.substring(i)); i = s.length } else { withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(s.substring(i + 2, e)) }; i = e + 2 } }
            (s[i] == '*' || s[i] == '_') && i + 1 < s.length && s[i + 1] != ' ' -> {
                val e = s.indexOf(s[i], i + 1)
                if (e < 0) { append(s[i]); i++ } else { withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(s.substring(i + 1, e)) }; i = e + 1 }
            }
            else -> { append(s[i]); i++ }
        }
    }
}
