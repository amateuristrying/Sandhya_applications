package com.sandhya.app.ui.nav

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.sandhya.app.ui.motion.Ease

enum class Route { WELCOME, HOME, ALARMS, ASTRO, FASTING, AI, SETTINGS }

class Navigator(initial: List<Route>) {
    constructor(start: Route) : this(listOf(start))
    var stack by mutableStateOf(initial); private set
    var forward by mutableStateOf(true); private set
    val current: Route get() = stack.last()
    fun push(r: Route) { forward = true; stack = stack + r }
    fun back(): Boolean { if (stack.size <= 1) return false; forward = false; stack = stack.dropLast(1); return true }
    fun reset(r: Route) { forward = r == Route.HOME; stack = listOf(r) }
}

/** Saved across Activity recreation (a language change recreates it), so the user stays on the same screen. */
@Composable
fun rememberNavigator(start: Route) = rememberSaveable(
    saver = Saver<Navigator, List<String>>(save = { n -> n.stack.map { it.name } }, restore = { names ->
        Navigator(names.mapNotNull { n -> Route.entries.firstOrNull { it.name == n } }.ifEmpty { listOf(Route.HOME) })
    })
) { Navigator(start) }

/** Page transitions: a soft shared-axis slide with cross-fade; entering Home blooms in from 92%. */
@Composable
fun RouteHost(nav: Navigator, content: @Composable (Route) -> Unit) {
    BackHandler(enabled = nav.stack.size > 1) { nav.back() }
    AnimatedContent(
        targetState = nav.current,
        transitionSpec = {
            when {
                targetState == Route.HOME && initialState == Route.WELCOME ->
                    (fadeIn(tween(700, 150)) + scaleIn(tween(900, 150, Ease.ExpoOut), initialScale = 0.92f)) togetherWith
                        (fadeOut(tween(350)) + scaleOut(tween(500), targetScale = 1.04f))
                nav.forward -> (slideInHorizontally(tween(620, easing = Ease.ExpoOut)) { it / 4 } + fadeIn(tween(420, 80))) togetherWith
                    (slideOutHorizontally(tween(620, easing = Ease.ExpoOut)) { -it / 8 } + fadeOut(tween(260)) + scaleOut(tween(620), targetScale = 0.96f))
                else -> (slideInHorizontally(tween(620, easing = Ease.ExpoOut)) { -it / 8 } + fadeIn(tween(420, 60)) + scaleIn(tween(620), initialScale = 0.96f)) togetherWith
                    (slideOutHorizontally(tween(560, easing = Ease.ExpoOut)) { it / 4 } + fadeOut(tween(260)))
            }
        },
        label = "routes",
    ) { content(it) }
}
