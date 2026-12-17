package com.sandhya.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandhya.app.R
import com.sandhya.app.data.NAME_MAX
import com.sandhya.app.ui.components.AsciiGoddess
import com.sandhya.app.ui.components.Emblem
import com.sandhya.app.ui.components.G
import com.sandhya.app.ui.components.Gap
import com.sandhya.app.ui.components.Glyph
import com.sandhya.app.ui.components.HGap
import com.sandhya.app.ui.components.IconButton
import com.sandhya.app.ui.components.InkButton
import com.sandhya.app.ui.components.LanguagePill
import com.sandhya.app.ui.components.LanguageSheet
import com.sandhya.app.ui.components.Paper
import com.sandhya.app.ui.components.PaperSheet
import com.sandhya.app.ui.components.Wordmark
import com.sandhya.app.ui.motion.Ease
import com.sandhya.app.ui.motion.floating
import com.sandhya.app.ui.motion.reveal
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif

/**
 * The goddess screen, shown every time Sandhya starts. On a first visit it asks for a name, and Enter Sandhya fills with
 * ink once one is typed. After that it greets the person by name, with the button ready.
 */
@Composable
fun WelcomeScreen(savedName: String?, playIntro: Boolean, onEnter: (String) -> Unit) {
    var help by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf(false) }
    // Saved, so a half-typed name survives the recreation a language change causes.
    var typed by rememberSaveable { mutableStateOf("") }
    val name = savedName ?: typed.trim()
    val ready = name.isNotEmpty()
    val focus = LocalFocusManager.current
    val enter = { if (ready) { focus.clearFocus(); onEnter(name) } }
    Paper {
        // imePadding lifts the name line and the button above the keyboard; the goddess gives up the room.
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(G.HELP, Modifier.reveal(0, baseDelay = 1800)) { help = true }
                Box(Modifier.weight(1f))
                LanguagePill(Modifier.reveal(0, baseDelay = 1800)) { language = true }
            }
            // Full width less a 20 dp margin each side; AsciiGoddess fits the art inside and centres it on both axes.
            AsciiGoddess(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp).floating(3.dp, 6000), ink = pal.ink, playIntro = playIntro)
            Column(Modifier.fillMaxWidth().padding(horizontal = 26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Wordmark(emblemSize = 70.dp, textSize = 48, modifier = Modifier.reveal(0, baseDelay = 1500, offsetY = 18.dp, duration = 900))
                Gap(6.dp)
                Text(stringResource(R.string.welcome_tagline), style = serif(23.sp, pal.inkSoft, FontWeight.Normal, italic = true),
                    modifier = Modifier.reveal(1, step = 160, baseDelay = 1500))
                Gap(18.dp)
                if (savedName != null) WelcomeBack(savedName, Modifier.reveal(2, step = 160, baseDelay = 1500))
                else NameField(typed, { typed = it.take(NAME_MAX) }, onDone = { if (ready) enter() else focus.clearFocus() },
                    modifier = Modifier.reveal(2, step = 160, baseDelay = 1500))
                Gap(16.dp)
                InkButton(stringResource(R.string.enter_sandhya), enabled = ready,
                    modifier = Modifier.reveal(3, step = 160, baseDelay = 1500, offsetY = 30.dp), onClick = enter)
                Gap(28.dp)
            }
        }
    }
    if (language) LanguageSheet { language = false }
    if (help) PaperSheet({ help = false }) {
        Column(Modifier.padding(horizontal = 26.dp).padding(bottom = 28.dp)) {
            Emblem(54.dp)
            Gap(14.dp)
            Text(stringResource(R.string.help_title), style = serif(30.sp, pal.ink))
            Gap(8.dp)
            Text(stringResource(R.string.help_body),
                style = sans(15.sp, pal.inkSoft, lineHeight = 22.sp))
            Gap(16.dp)
            listOf(G.CAL to R.string.help_f1, G.ALARM to R.string.help_f2, G.ASTRO to R.string.help_f3, G.FAST to R.string.help_f4,
                G.CHAT to R.string.help_f5).forEach { (g, t) ->
                Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Glyph(g, 22.dp, pal.accent); HGap(14.dp); Text(stringResource(t), style = sans(15.sp, pal.ink))
                }
            }
        }
    }
}

/** Height of the name line, and of the "Welcome back" line that takes its place, so the button never moves. */
private val NameSlot = 70.dp

/**
 * The name line. "May we know your name?" rests on a hairline; on focus it floats up into a small caption and the name
 * is written in its place, while the line warms to the accent colour.
 */
@Composable
private fun NameField(value: String, onChange: (String) -> Unit, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val p = pal
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val active = focused || value.isNotEmpty()
    val lift by animateFloatAsState(if (active) 1f else 0f, tween(480, easing = Ease.ExpoOut), label = "nameLift")
    val line by animateColorAsState(if (active) p.accent else p.ink.copy(alpha = 0.25f), tween(320), label = "nameLine")
    BasicTextField(
        value = value, onValueChange = onChange, singleLine = true,
        textStyle = serif(26.sp, p.ink, FontWeight.Medium).copy(textAlign = TextAlign.Center),
        cursorBrush = SolidColor(p.accent), interactionSource = interaction,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(NameSlot - 1.dp)) {
                    Text(
                        stringResource(R.string.name_ask), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                        style = serif(19.sp, p.muted, FontWeight.Normal, italic = true),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp).graphicsLayer {
                            translationY = -lift * 36.dp.toPx()
                            scaleX = 1f - 0.3f * lift
                            scaleY = scaleX
                        },
                    )
                    Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(46.dp), contentAlignment = Alignment.Center) { inner() }
                }
                Box(Modifier.fillMaxWidth(0.8f).height(1.dp).background(line))
            }
        },
    )
}

/** "Welcome back, Asha" for a returning visitor, with the name in full ink. */
@Composable
private fun WelcomeBack(name: String, modifier: Modifier = Modifier) {
    val p = pal
    val line = stringResource(R.string.welcome_back, name)
    val at = line.lastIndexOf(name)
    Box(modifier.fillMaxWidth().height(NameSlot), contentAlignment = Alignment.Center) {
        Text(
            buildAnnotatedString {
                append(line)
                if (at >= 0) addStyle(SpanStyle(color = p.ink, fontWeight = FontWeight.SemiBold), at, at + name.length)
            },
            style = serif(24.sp, p.inkSoft, FontWeight.Normal), textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
    }
}
