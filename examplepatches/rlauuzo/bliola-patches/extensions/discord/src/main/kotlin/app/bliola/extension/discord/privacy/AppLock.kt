// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("AppLock")
@file:Suppress("DEPRECATION")

package app.bliola.extension.discord.privacy

import android.app.Activity
import android.app.Application
import android.app.KeyguardManager
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.application

private const val LOCK_SCREEN = "bliola-lock"

/** Long enough to copy a code or pick a photo in another app, short enough that a phone put down is locked. */
internal const val GRACE_PERIOD = 30_000L

/** Discord's activities that show chats. Phoenix swaps each of React Native's for its own as Android makes it. */
private val CHAT_SCREENS = setOf(
    "com.discord.main.MainActivity",
    "com.discord.nativeapp.MainActivity",
    "com.discord.share.ShareActivity",
    "com.discord.nativeapp.ShareActivity"
)

private lateinit var keyguard: KeyguardManager
private lateinit var appLock: Switch
private val lock = LockState()

private val enabled get() = appLock.enabled && keyguard.isDeviceSecure

// An early feature, as the lock must be ready before any activity, and the share page can run without Phoenix.
fun appLock(switch: Switch) {
    keyguard = application.getSystemService(KeyguardManager::class.java)
    switch.unavailableReason = { if (keyguard.isDeviceSecure) null else "Set a screen lock on your phone first." }
    switch.onWhileUnavailable = false
    appLock = switch
    application.registerActivityLifecycleCallbacks(LockedActivities)
}

/** The patch calls this as Discord opens a dialog, such as one of Phoenix's sheets. */
fun onDialog() = LockScreen.raise()

/** [LockScreen] calls this once the user passed the phone's screen lock. */
internal fun unlock(activity: Activity) {
    lock.unlock()
    showLock(activity)
}

private fun showLock(activity: Activity) {
    val fragments = activity.fragmentManager
    val shown = fragments.findFragmentByTag(LOCK_SCREEN)
    if (lock.locked && shown == null) {
        // Now, as the activity's window is about to show.
        fragments.beginTransaction().add(LockScreen(), LOCK_SCREEN).commitNowAllowingStateLoss()
    } else if (!lock.locked && shown != null) {
        fragments.beginTransaction().remove(shown).commitAllowingStateLoss()
    }
}

/**
 * Keeps the activity out of the picture Android saves for recents while the lock is on. The user can still take
 * screenshots. Android 7 has no such call.
 */
private fun Activity.hideInRecents() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        setRecentsScreenshotEnabled(!enabled)
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        // The same call before Android 13 made it public. A phone maker's Android may lack it, and this runs as
        // Discord opens, with the lock off too.
        runCatching { Activity::class.java.getMethod("setDisablePreviewScreenshots", Boolean::class.java).invoke(this, enabled) }
            .onFailure { Log.w("Bliola", "app lock: cannot hide the screen in recent apps", it) }
    }
}

/** Whether chats are locked. The times it takes are milliseconds of one clock that runs while the phone sleeps. */
internal class LockState {
    var locked = true
        private set
    private var visible = 0
    private var leftAt: Long? = null

    /** Call it for every activity of the app. [enabled] is whether the lock is on and the phone can ask for it. */
    fun onStarted(now: Long, enabled: Boolean) {
        visible++
        val expired = leftAt?.let { now - it >= GRACE_PERIOD } ?: false
        locked = enabled && (locked || expired)
        leftAt = null
    }

    /** Call it for every activity of the app. [recreating] is whether Android stops it only to start it anew. */
    fun onStopped(now: Long, recreating: Boolean) {
        visible--
        if (visible == 0 && !recreating) leftAt = now
    }

    fun unlock() {
        locked = false
    }
}

private object LockedActivities : Application.ActivityLifecycleCallbacks {
    private val Activity.showsChats get() = javaClass.name in CHAT_SCREENS

    override fun onActivityStarted(activity: Activity) {
        lock.onStarted(SystemClock.elapsedRealtime(), enabled)
        if (!activity.showsChats) return
        showLock(activity)
        // Early, as Android can take the picture before it pauses the activity.
        activity.hideInRecents()
    }

    override fun onActivityStopped(activity: Activity) =
        lock.onStopped(SystemClock.elapsedRealtime(), activity.isChangingConfigurations)

    // Again here, as the switch can change while the activity is open.
    override fun onActivityPaused(activity: Activity) {
        if (activity.showsChats) activity.hideInRecents()
    }

    override fun onActivityResumed(activity: Activity) {}

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

    override fun onActivityDestroyed(activity: Activity) {}
}
