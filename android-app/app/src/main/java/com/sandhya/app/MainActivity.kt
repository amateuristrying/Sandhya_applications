package com.sandhya.app

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.sandhya.app.alarm.AlarmScheduler
import com.sandhya.app.data.AppState
import com.sandhya.app.data.ThemeMode
import com.sandhya.app.ui.SandhyaRoot
import com.sandhya.app.ui.theme.SandhyaTheme

/** AppCompatActivity (not ComponentActivity) so AppCompat can apply the per-app language on Android 12 and below. */
class MainActivity : AppCompatActivity() {
    private val state: AppState by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        splash.setOnExitAnimationListener { provider ->
            val fade = ObjectAnimator.ofFloat(provider.view, View.ALPHA, 1f, 0f).apply { duration = 420; interpolator = DecelerateInterpolator() }
            val scale = ObjectAnimator.ofFloat(provider.iconView, View.SCALE_X, 1f, 1.12f).apply { duration = 420 }
            val scaleY = ObjectAnimator.ofFloat(provider.iconView, View.SCALE_Y, 1f, 1.12f).apply { duration = 420 }
            fade.doOnEnd { provider.remove() }
            fade.start(); scale.start(); scaleY.start()
        }
        super.onCreate(savedInstanceState)
        AlarmScheduler.ensureChannels(this)
        setContent {
            val dark = when (state.settings.theme) {
                ThemeMode.LIGHT -> false; ThemeMode.DARK -> true; ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            LaunchedEffect(dark) {
                val bar = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bar, navigationBarStyle = bar)
            }
            SandhyaTheme(dark) { SandhyaRoot(state) }
        }
    }
}
