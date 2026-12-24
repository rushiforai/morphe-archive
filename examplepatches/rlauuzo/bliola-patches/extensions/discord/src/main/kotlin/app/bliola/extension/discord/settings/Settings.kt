// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Settings")

package app.bliola.extension.discord.settings

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import app.bliola.extension.discord.layout.icon
import app.bliola.extension.discord.phoenix.onSharePage
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.background
import app.reseam.discord.phoenix.ui.role
import app.reseam.discord.phoenix.ui.text
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.view

private const val ENTRY = "bliola-menu"
private const val SHARE_PAGE = "com.discord.nativeapp.ShareActivity"
private val GEAR = icon("ic_mana_settings")

/** Set before Phoenix starts. */
internal lateinit var application: Application
    private set

@Volatile
private var preferences: SharedPreferences? = null
private val main = Handler(Looper.getMainLooper())
private var menuHost: Activity? = null

private val board = SwitchBoard(
    read = { key -> preferences?.takeIf { it.contains(key) }?.getBoolean(key, false) },
    // The menu's restart kills the process, which can drop a write that apply() has queued.
    write = { key, on -> preferences?.edit()?.putBoolean(key, on)?.commit() },
    refresh = Views::refresh
)

/** The bridge patch calls this when Discord attaches its application, before crash reporting or Phoenix start. */
fun attach(app: Application) {
    if (preferences != null) return
    application = app
    preferences = app.getSharedPreferences("bliola", Context.MODE_PRIVATE)
    app.registerActivityLifecycleCallbacks(Foreground)
    registerEarlyFeatures()
}

/** Switch patches add a call here to each feature that acts before Phoenix starts, and to the others in GuestRuntime. */
fun registerEarlyFeatures() {
}

/** Whether the phone is in dark mode. */
internal fun isNight(): Boolean =
    (application.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

/** A switch patch calls this where it registers a feature, then passes the switch to it. */
fun addSwitch(key: String, group: String, label: String, description: String, default: Boolean, applies: Applies) =
    board.add(key, group, label, description, default, applies)

/** The settings patch calls this in registerFeatures. A button beside the settings button on your profile opens the menu. */
fun addEntry() {
    val settingsButton = view { has(View::role, "button"); within(view { accessibilityId("you-nav") }); contains(GEAR) }
    var sourceId = 0
    var sourceProps: List<Map<String, WireValue>>? = null
    // phoenix-runtime remakes a copy only when its anchor changes, not when a theme updates its children.
    Views.edit(settingsButton) {
        val snapshot = (listOf(this) + findAll(view { })).map { it.props }
        if (id == sourceId && sourceProps != null && sourceProps != snapshot) {
            sourceProps = snapshot
            Views.refresh()
        } else {
            sourceId = id
            sourceProps = snapshot
        }
    }
    Views.clone(settingsButton) { button ->
        edit(button) {
            accessibilityId = ENTRY
            accessibilityLabel = "Bliola"
        }
        edit(view { kind("text") }) { text = "Bliola" }
        edit(view { }) { if (accessibilityLabel != null) accessibilityLabel = "Bliola" }
        edit(GEAR) { uri = "res://ic_bliola" }
    }
    Views.on(view { accessibilityId(ENTRY) }, "press") { button, _ ->
        val theme = Theme.of(button.ancestors.map { it.background }.toList(), isNight())
        main.post {
            val activity = Foreground.activity ?: return@post
            if (menuHost != null) return@post
            Menu(activity, board, theme).show { menuHost = null }
            menuHost = activity
        }
        // The copy keeps the press of Discord's settings button, which would open them over the menu.
        false
    }
}

/** The activity in front, which the menu opens over. Only the main thread uses it. */
private object Foreground : Application.ActivityLifecycleCallbacks {
    var activity: Activity? = null
        private set

    override fun onActivityResumed(activity: Activity) {
        this.activity = activity
    }

    override fun onActivityPaused(activity: Activity) {
        if (this.activity === activity) this.activity = null
    }

    // The activity that starts Discord's process also starts Phoenix, before the callback below. Android 9 and older lack
    // this one, so there a share that starts Discord gets no mark.
    override fun onActivityPreCreated(activity: Activity, savedInstanceState: Bundle?) = onActivityCreated(activity, savedInstanceState)

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        onSharePage.set(activity.javaClass.name == SHARE_PAGE)
    }

    override fun onActivityStarted(activity: Activity) = onSharePage.set(false)

    override fun onActivityStopped(activity: Activity) {}

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

    override fun onActivityDestroyed(activity: Activity) {
        // An activity that finishes while it is created never starts.
        onSharePage.set(false)
        if (menuHost === activity) menuHost = null
    }
}
