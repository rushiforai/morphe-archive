package com.turboready.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import com.turboready.data.Prefs
import com.turboready.engine.UiVisibility
import com.turboready.service.MonitorService
import kotlinx.coroutines.launch

/**
 * Full dashboard. Fully resizable, so a head unit's split-screen picks it up like any app:
 * swipe it into the pane where the music player was and it shows everything, while the
 * floating badge hides itself until you swipe back.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            Prefs.flow.collect { s ->
                TR.accent.value = Color(s.theme.cold)
                if (s.keepScreenOn) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
        setContent {
            TurboTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Dashboard(onSettings = { startActivity(Intent(this, SettingsActivity::class.java)) })
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        UiVisibility.dashboardVisible.value = true
        val s = Prefs.current
        if (s.serviceEnabled && !MonitorService.running.value && (!s.overlayEnabled || Settings.canDrawOverlays(this))) {
            MonitorService.start(this)
        }
    }

    override fun onStop() {
        UiVisibility.dashboardVisible.value = false
        super.onStop()
    }
}
