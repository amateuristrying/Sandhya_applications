package com.sandhya.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandhya.app.R
import com.sandhya.app.data.AppState
import com.sandhya.app.data.Profile
import com.sandhya.app.data.SignInMethod
import com.sandhya.app.ui.components.AsciiGoddess
import com.sandhya.app.ui.components.Emblem
import com.sandhya.app.ui.components.Eyebrow
import com.sandhya.app.ui.components.Field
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
import com.sandhya.app.ui.components.Segmented
import com.sandhya.app.ui.components.Wordmark
import com.sandhya.app.ui.motion.floating
import com.sandhya.app.ui.motion.reveal
import com.sandhya.app.ui.motion.shake
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif

@Composable
fun WelcomeScreen(onContinue: () -> Unit) {
    var help by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf(false) }
    // A language change recreates the screen; don't replay the goddess's intro when that happens.
    var introSeen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { introSeen = true }
    val playIntro = remember { !introSeen }
    Paper {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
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
                Gap(30.dp)
                InkButton(stringResource(R.string.welcome_continue), leading = G.MAIL, modifier = Modifier.reveal(2, step = 160, baseDelay = 1500, offsetY = 30.dp), onClick = onContinue)
                Gap(14.dp)
                Text(stringResource(R.string.welcome_privacy), textAlign = TextAlign.Center, style = sans(12.sp, pal.muted), modifier = Modifier.reveal(3, step = 160, baseDelay = 1500))
                Gap(18.dp)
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

@Composable
fun SignUpScreen(state: AppState, onBack: () -> Unit, onDone: () -> Unit) {
    var method by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<Int?>(null) }
    var shake by remember { mutableStateOf(0) }

    fun submit() {
        val emailOk = Regex("^[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}$").matches(email.trim())
        val digits = phone.filter { it.isDigit() }
        error = when {
            name.trim().length < 2 -> R.string.err_name
            method == 0 && !emailOk -> R.string.err_email
            method == 1 && digits.length !in 10..13 -> R.string.err_phone
            else -> null
        }
        if (error != null) { shake++; return }
        state.signUp(Profile(name.trim(), if (method == 0) SignInMethod.EMAIL else SignInMethod.PHONE, email.trim(), "+91 " + digits.takeLast(10)))
        onDone()
    }

    Paper {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 14.dp)) {
            Row(Modifier.padding(vertical = 6.dp)) { IconButton(G.BACK, onClick = onBack) }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
                Emblem(58.dp, Modifier.reveal(0, offsetY = 12.dp))
                Gap(18.dp)
                Text(stringResource(R.string.signup_title), style = serif(44.sp, pal.ink, lineHeight = 46.sp), modifier = Modifier.reveal(1, baseDelay = 80))
                Gap(8.dp)
                Text(stringResource(R.string.signup_sub), style = sans(15.sp, pal.inkSoft, lineHeight = 21.sp),
                    modifier = Modifier.reveal(2, baseDelay = 80))
                Gap(28.dp)
                Segmented(listOf(stringResource(R.string.email), stringResource(R.string.phone)), method, Modifier.reveal(3, baseDelay = 80)) { method = it; error = null }
                Gap(16.dp)
                Column(Modifier.reveal(4, baseDelay = 80).shake(shake)) {
                    Eyebrow(stringResource(R.string.your_name))
                    Gap(8.dp)
                    Field(name, { name = it; error = null }, stringResource(R.string.name_hint), leading = { Glyph(G.USER, 20.dp, pal.muted) })
                    Gap(16.dp)
                    AnimatedContent(method, transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(160)) }, label = "contact") { m ->
                        Column {
                            Eyebrow(stringResource(if (m == 0) R.string.email else R.string.mobile_number))
                            Gap(8.dp)
                            if (m == 0) Field(email, { email = it; error = null }, "you@example.com", keyboard = KeyboardType.Email,
                                leading = { Glyph(G.MAIL, 20.dp, pal.muted) })
                            else Field(phone, { phone = it.filter { c -> c.isDigit() || c == ' ' }.take(14); error = null }, "98765 43210",
                                keyboard = KeyboardType.Phone, leading = { Text("+91", style = sans(16.sp, pal.inkSoft, FontWeight.Medium)) })
                        }
                    }
                    AnimatedContent(error, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) }, label = "err") { e ->
                        Text(e?.let { stringResource(it) } ?: " ", style = sans(13.sp, pal.accent), modifier = Modifier.padding(top = 10.dp))
                    }
                }
            }
            Column(Modifier.padding(horizontal = 12.dp).padding(bottom = 14.dp)) {
                InkButton(stringResource(R.string.enter_sandhya), onClick = { submit() })
                Gap(10.dp)
                Text(stringResource(R.string.signup_privacy), style = sans(12.sp, pal.muted),
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

