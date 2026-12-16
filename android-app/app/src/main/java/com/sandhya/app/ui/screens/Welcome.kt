package com.sandhya.app.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandhya.app.R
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
import com.sandhya.app.ui.motion.floating
import com.sandhya.app.ui.motion.reveal
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif

/** The first screen: the goddess, the wordmark and one button straight into the app. There is no sign-up. */
@Composable
fun WelcomeScreen(onEnter: () -> Unit) {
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
                InkButton(stringResource(R.string.enter_sandhya), modifier = Modifier.reveal(2, step = 160, baseDelay = 1500, offsetY = 30.dp), onClick = onEnter)
                Gap(30.dp)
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
