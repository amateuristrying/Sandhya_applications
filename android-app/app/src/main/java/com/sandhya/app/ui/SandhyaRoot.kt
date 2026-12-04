package com.sandhya.app.ui

import androidx.compose.runtime.Composable
import com.sandhya.app.data.AppState
import com.sandhya.app.ui.nav.Route
import com.sandhya.app.ui.nav.RouteHost
import com.sandhya.app.ui.nav.rememberNavigator
import com.sandhya.app.ui.screens.AiScreen
import com.sandhya.app.ui.screens.AlarmsScreen
import com.sandhya.app.ui.screens.AstroScreen
import com.sandhya.app.ui.screens.FastingScreen
import com.sandhya.app.ui.screens.HomeScreen
import com.sandhya.app.ui.screens.SettingsScreen
import com.sandhya.app.ui.screens.SignUpScreen
import com.sandhya.app.ui.screens.WelcomeScreen

@Composable
fun SandhyaRoot(state: AppState) {
    val nav = rememberNavigator(if (state.profile != null) Route.HOME else Route.WELCOME)
    RouteHost(nav) { route ->
        when (route) {
            Route.WELCOME -> WelcomeScreen { nav.push(Route.SIGNUP) }
            Route.SIGNUP -> SignUpScreen(state, onBack = { nav.back() }) { nav.reset(Route.HOME) }
            Route.HOME -> HomeScreen(state) { nav.push(it) }
            Route.ALARMS -> AlarmsScreen(state) { nav.back() }
            Route.ASTRO -> AstroScreen(state) { nav.back() }
            Route.FASTING -> FastingScreen(state) { nav.back() }
            Route.AI -> AiScreen(state) { nav.back() }
            Route.SETTINGS -> SettingsScreen(state, onBack = { nav.back() }, onSignedOut = { nav.reset(Route.WELCOME) })
        }
    }
}
