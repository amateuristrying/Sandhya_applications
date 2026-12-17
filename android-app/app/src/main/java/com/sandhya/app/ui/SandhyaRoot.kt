package com.sandhya.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sandhya.app.data.AppState
import com.sandhya.app.ui.nav.NavModel
import com.sandhya.app.ui.nav.Route
import com.sandhya.app.ui.nav.RouteHost
import com.sandhya.app.ui.screens.AiScreen
import com.sandhya.app.ui.screens.AlarmsScreen
import com.sandhya.app.ui.screens.AstroScreen
import com.sandhya.app.ui.screens.FastingScreen
import com.sandhya.app.ui.screens.HomeScreen
import com.sandhya.app.ui.screens.SettingsScreen
import com.sandhya.app.ui.screens.WelcomeScreen

@Composable
fun SandhyaRoot(state: AppState) {
    val model: NavModel = viewModel()
    val nav = model.nav
    val playIntro = remember { !model.introPlayed }
    LaunchedEffect(Unit) { model.introPlayed = true }
    RouteHost(nav) { route ->
        when (route) {
            Route.WELCOME -> WelcomeScreen(state.name, playIntro) { name -> state.saveName(name); nav.reset(Route.HOME) }
            Route.HOME -> HomeScreen(state) { nav.push(it) }
            Route.ALARMS -> AlarmsScreen(state) { nav.back() }
            Route.ASTRO -> AstroScreen(state) { nav.back() }
            Route.FASTING -> FastingScreen(state) { nav.back() }
            Route.AI -> AiScreen(state) { nav.back() }
            Route.SETTINGS -> SettingsScreen(state) { nav.back() }
        }
    }
}
