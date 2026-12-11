package com.sandhya.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandhya.app.R
import com.sandhya.app.l10n.Lang
import com.sandhya.app.ui.motion.pressable
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif

/** The current language in its own script, e.g. "हिन्दी"; the phone's language shows as "अ / A". */
@Composable
fun currentLanguageLabel(): String = Lang.ALL.firstOrNull { it.tag == Lang.chosen() }?.native ?: "अ / A"

/** Small outlined pill that opens the language sheet (Welcome screen). */
@Composable
fun LanguagePill(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = pal
    Row(
        modifier.clip(RoundedCornerShape(50)).border(1.dp, p.line, RoundedCornerShape(50))
            .pressable(pressedScale = 0.94f, onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(currentLanguageLabel(), style = sans(14.sp, p.ink, FontWeight.Medium))
    }
}

/**
 * Every language shown in its own script, with its English name beneath. Choosing one hands it to AppCompat, which
 * stores it and recreates the screen in that language; it also appears in Android's per-app language settings.
 */
@Composable
fun LanguageSheet(onDismiss: () -> Unit) {
    val p = pal
    val ctx = LocalContext.current
    val chosen = Lang.chosen()
    PaperSheet(onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp).padding(bottom = 20.dp)) {
            Text(stringResource(R.string.language), style = serif(30.sp, p.ink), modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
            Text(stringResource(R.string.language_note), style = sans(13.sp, p.muted, lineHeight = 18.sp), modifier = Modifier.padding(horizontal = 8.dp))
            Gap(8.dp)
            ChoiceRow(stringResource(R.string.language_system), null, chosen.isEmpty()) { onDismiss(); Lang.choose(ctx, "") }
            Lang.ALL.forEach { l ->
                ChoiceRow(l.native, l.english.takeIf { it != l.native }, l.tag == chosen) { onDismiss(); Lang.choose(ctx, l.tag) }
            }
        }
    }
}
