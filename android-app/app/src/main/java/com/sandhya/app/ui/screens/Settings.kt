package com.sandhya.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandhya.app.R
import com.sandhya.app.astro.PLACES
import com.sandhya.app.l10n.Fmt
import com.sandhya.app.l10n.Lang
import com.sandhya.app.l10n.currentLocale
import com.sandhya.app.l10n.placeName
import com.sandhya.app.l10n.placeRegion
import com.sandhya.app.ui.components.LanguageSheet
import com.sandhya.app.ui.components.currentLanguageLabel
import java.time.LocalTime
import com.sandhya.app.data.AppState
import com.sandhya.app.data.SignInMethod
import com.sandhya.app.data.ThemeMode
import com.sandhya.app.ui.components.ChoiceRow
import com.sandhya.app.ui.components.Eyebrow
import com.sandhya.app.ui.components.Field
import com.sandhya.app.ui.components.G
import com.sandhya.app.ui.components.Gap
import com.sandhya.app.ui.components.Glyph
import com.sandhya.app.ui.components.HGap
import com.sandhya.app.ui.components.Hairline
import com.sandhya.app.ui.components.InkButton
import com.sandhya.app.ui.components.PageHeader
import com.sandhya.app.ui.components.Paper
import com.sandhya.app.ui.components.PaperSheet
import com.sandhya.app.ui.components.SandhyaSwitch
import com.sandhya.app.ui.components.Segmented
import com.sandhya.app.ui.components.SoftCard
import com.sandhya.app.ui.components.TextLink
import com.sandhya.app.ui.motion.pressable
import com.sandhya.app.ui.motion.reveal
import com.sandhya.app.ui.theme.pal
import com.sandhya.app.ui.theme.sans
import com.sandhya.app.ui.theme.serif

private val SOCIALS = listOf("instagram" to "Instagram", "youtube" to "YouTube", "whatsapp" to "WhatsApp", "x" to "X (Twitter)")

@Composable
fun SettingsScreen(state: AppState, onBack: () -> Unit, onSignedOut: () -> Unit) {
    val p = pal
    val s = state.settings
    var editProfile by remember { mutableStateOf(false) }
    var placeOpen by remember { mutableStateOf(false) }
    var social by remember { mutableStateOf<Pair<String, String>?>(null) }
    var confirmOut by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf(false) }
    val locale = currentLocale()
    val notif = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    Paper {
        Column(Modifier.fillMaxSize()) {
            PageHeader(stringResource(R.string.settings_title), stringResource(R.string.settings_sub), onBack)
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
                state.profile?.let { pr ->
                    SoftCard(Modifier.fillMaxWidth().reveal(0).pressable(pressedScale = 0.98f) { editProfile = true }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(58.dp).clip(CircleShape).background(p.ink), contentAlignment = Alignment.Center) {
                                Text(pr.initial, style = serif(28.sp, p.onInk, FontWeight.SemiBold))
                            }
                            HGap(14.dp)
                            Column(Modifier.weight(1f)) {
                                Text(pr.name, style = serif(24.sp, p.ink, FontWeight.SemiBold))
                                Text(pr.contact, style = sans(13.sp, p.muted))
                            }
                            Glyph(G.CHEVRON, 18.dp, p.muted)
                        }
                    }
                }
                Section(stringResource(R.string.language), 1) {
                    Row(Modifier.fillMaxWidth().pressable(pressedScale = 0.98f) { language = true }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("अ", style = serif(24.sp, p.accent, FontWeight.SemiBold)); HGap(12.dp)
                        Column(Modifier.weight(1f)) {
                            Text(currentLanguageLabel().takeUnless { Lang.chosen().isEmpty() } ?: stringResource(R.string.language_system),
                                style = sans(15.sp, p.ink, FontWeight.Medium))
                            Text(stringResource(R.string.language_sub), style = sans(12.sp, p.muted))
                        }
                        Glyph(G.CHEVRON, 16.dp, p.muted)
                    }
                }
                Section(stringResource(R.string.appearance), 2) {
                    Segmented(listOf(stringResource(R.string.theme_light), stringResource(R.string.theme_dark), stringResource(R.string.theme_system)), s.theme.ordinal) { state.updateSettings(s.copy(theme = ThemeMode.entries[it])) }
                }
                Section(stringResource(R.string.panchang), 3) {
                    Row(Modifier.fillMaxWidth().pressable(pressedScale = 0.98f) { placeOpen = true }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Glyph(G.PIN, 22.dp, p.accent); HGap(12.dp)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.location), style = sans(15.sp, p.ink, FontWeight.Medium))
                            Text("${placeName(state.place)}, ${placeRegion(state.place)} · ${state.place.zone}", style = sans(12.sp, p.muted))
                        }
                        Glyph(G.CHEVRON, 16.dp, p.muted)
                    }
                    Gap(12.dp)
                    Text(stringResource(R.string.month_system), style = sans(15.sp, p.ink, FontWeight.Medium))
                    Text(stringResource(R.string.month_system_desc), style = sans(12.sp, p.muted))
                    Gap(10.dp)
                    Segmented(listOf(stringResource(R.string.purnimanta), stringResource(R.string.amanta)), if (s.purnimanta) 0 else 1) { state.updateSettings(s.copy(purnimanta = it == 0)) }
                }
                Section(stringResource(R.string.notifications), 4) {
                    ToggleRow(G.BELL, stringResource(R.string.fest_reminders), stringResource(R.string.fest_reminders_sub, Fmt.time(LocalTime.of(6, 30), locale)), s.festivalReminders) {
                        if (it && Build.VERSION.SDK_INT >= 33) notif.launch(Manifest.permission.POST_NOTIFICATIONS)
                        state.updateSettings(s.copy(festivalReminders = it))
                    }
                }
                Section(stringResource(R.string.connected_accounts), 5) {
                    SOCIALS.forEachIndexed { i, (id, name) ->
                        if (i > 0) Hairline(Modifier.padding(vertical = 4.dp))
                        val handle = s.socials[id]
                        Row(Modifier.fillMaxWidth().pressable(pressedScale = 0.98f) { social = id to name }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Glyph(G.LINK, 22.dp, if (handle != null) p.leaf else p.muted); HGap(12.dp)
                            Column(Modifier.weight(1f)) {
                                Text(name, style = sans(15.sp, p.ink, FontWeight.Medium))
                                Text(handle?.let { "@$it" } ?: stringResource(R.string.not_connected), style = sans(12.sp, if (handle != null) p.leaf else p.muted))
                            }
                            Text(stringResource(if (handle != null) R.string.edit else R.string.connect), style = sans(13.sp, p.accent, FontWeight.Medium))
                        }
                    }
                }
                Section(stringResource(R.string.about), 6) {
                    Text(stringResource(R.string.about_body),
                        style = sans(13.sp, p.inkSoft, lineHeight = 19.sp))
                    Gap(8.dp)
                    Text(stringResource(R.string.version, appVersion()), style = sans(12.sp, p.muted))
                }
                Gap(18.dp)
                TextLink(stringResource(R.string.sign_out), modifier = Modifier.align(Alignment.CenterHorizontally)) { confirmOut = true }
                Gap(20.dp)
            }
        }
    }

    if (editProfile) state.profile?.let { pr ->
        var name by remember { mutableStateOf(pr.name) }
        var email by remember { mutableStateOf(pr.email) }
        var phone by remember { mutableStateOf(pr.phone) }
        PaperSheet({ editProfile = false }) {
            Column(Modifier.padding(horizontal = 22.dp).padding(bottom = 22.dp)) {
                Text(stringResource(R.string.your_profile), style = serif(30.sp, p.ink))
                Gap(14.dp)
                Eyebrow(stringResource(R.string.name)); Gap(6.dp); Field(name, { name = it }, stringResource(R.string.name))
                Gap(12.dp)
                Eyebrow(stringResource(R.string.email)); Gap(6.dp); Field(email, { email = it }, "you@example.com", keyboard = KeyboardType.Email)
                Gap(12.dp)
                Eyebrow(stringResource(R.string.phone)); Gap(6.dp); Field(phone, { phone = it }, "+91 98765 43210", keyboard = KeyboardType.Phone)
                Gap(18.dp)
                InkButton(stringResource(R.string.save)) {
                    state.signUp(pr.copy(name = name.trim().ifBlank { pr.name }, email = email.trim(), phone = phone.trim(),
                        method = if (email.isNotBlank() && pr.method == SignInMethod.EMAIL || phone.isBlank()) SignInMethod.EMAIL else pr.method))
                    editProfile = false
                }
            }
        }
    }
    if (placeOpen) PaperSheet({ placeOpen = false }) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp).padding(bottom = 20.dp)) {
            Text(stringResource(R.string.panchang_location), style = serif(28.sp, p.ink), modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
            Text(stringResource(R.string.panchang_location_sub), style = sans(13.sp, p.muted), modifier = Modifier.padding(horizontal = 8.dp))
            Gap(8.dp)
            PLACES.forEach { pl -> ChoiceRow(placeName(pl), "${placeRegion(pl)} · ${pl.zone}", pl.id == s.placeId) { state.updateSettings(s.copy(placeId = pl.id)); placeOpen = false } }
        }
    }
    social?.let { (id, name) ->
        var handle by remember(id) { mutableStateOf(s.socials[id] ?: "") }
        PaperSheet({ social = null }) {
            Column(Modifier.padding(horizontal = 22.dp).padding(bottom = 22.dp)) {
                Text(stringResource(R.string.connect_title, name), style = serif(30.sp, p.ink))
                Text(stringResource(R.string.connect_body), style = sans(13.sp, p.muted))
                Gap(14.dp)
                Field(handle, { handle = it.removePrefix("@").trim() }, "your_handle", leading = { Text("@", style = sans(16.sp, p.inkSoft)) })
                Gap(18.dp)
                InkButton(stringResource(R.string.save)) {
                    state.updateSettings(s.copy(socials = if (handle.isBlank()) s.socials - id else s.socials + (id to handle)))
                    social = null
                }
                if (s.socials[id] != null) {
                    Gap(6.dp)
                    TextLink(stringResource(R.string.disconnect), modifier = Modifier.align(Alignment.CenterHorizontally)) { state.updateSettings(s.copy(socials = s.socials - id)); social = null }
                }
            }
        }
    }
    if (language) LanguageSheet { language = false }
    if (confirmOut) PaperSheet({ confirmOut = false }) {
        Column(Modifier.padding(horizontal = 22.dp).padding(bottom = 22.dp)) {
            Text(stringResource(R.string.sign_out_q), style = serif(30.sp, p.ink))
            Text(stringResource(R.string.sign_out_body), style = sans(14.sp, p.inkSoft))
            Gap(18.dp)
            InkButton(stringResource(R.string.sign_out)) { confirmOut = false; state.signOut(); onSignedOut() }
        }
    }
}

@Composable
private fun Section(title: String, i: Int, content: @Composable ColumnScope.() -> Unit) {
    Gap(22.dp)
    Eyebrow(title, modifier = Modifier.reveal(i, step = 60))
    Gap(8.dp)
    SoftCard(Modifier.fillMaxWidth().reveal(i, step = 60), content = content)
}

@Composable
private fun ToggleRow(g: G, title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = pal
    Row(verticalAlignment = Alignment.CenterVertically) {
        Glyph(g, 22.dp, p.accent); HGap(12.dp)
        Column(Modifier.weight(1f)) {
            Text(title, style = sans(15.sp, p.ink, FontWeight.Medium))
            Text(sub, style = sans(12.sp, p.muted))
        }
        SandhyaSwitch(checked, onChange)
    }
}


@Composable
private fun appVersion(): String {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    return remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "1.0" }
}
