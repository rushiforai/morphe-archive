/** Copyright 2026 De-Vanced https://github.com/RookieEnough/De-Vanced/pull/114 */
package app.morphe.extension.shared.patches

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.patches.avatar.AccountSelection
import app.morphe.extension.shared.patches.avatar.ActiveAccount
import app.morphe.extension.shared.patches.avatar.AvatarStore
import app.morphe.extension.shared.patches.avatar.AvatarSurfaces
import app.morphe.extension.shared.patches.avatar.AvatarViews
import app.morphe.extension.shared.patches.avatar.AvatarWindows
import app.morphe.extension.shared.patches.avatar.ScanMode
import java.io.File

/**
 * Draws the signed-in GmsCore account's real profile picture into Photos' account discs: the
 * toolbar disc, the account menu's large and switch-row discs, and the account chooser rows.
 */
object GooglePhotosAccountAvatar {
    private const val PHOTOS_PACKAGE = "com.google.android.apps.photos"
    private const val PHENOTYPE_PREFS = "com.google.android.apps.photos.phenotype"
    private const val BLUE_RING_FLAG = "45781251"
    private const val ONE_GOOGLE_PREFIX = "com.google.android.libraries.onegoogle#"

    // Photos lays its toolbar out in stages after onCreate; each scan catches a later stage.
    private val startupScanDelaysMillis = listOf(100L, 300L, 600L, 1_200L, 2_000L)

    @Volatile private var bridge: Bridge = Bridge.Idle

    @JvmStatic
    fun install(activity: Activity) {
        Logger.printInfo { "Installing the Google Photos account avatar bridge" }
        runCatching {
            AccountSelection.accounts(activity).forEach { AvatarStore.cached(activity, it.name) }
        }
        AccountSelection.restore(activity)
        Utils.runOnBackgroundThread { syncOneGoogleFlags(activity) }
        if (bridge == Bridge.Idle) {
            bridge = startBridge(activity)
        }
        // The decor view is touched only after onCreate returns: creating it earlier breaks
        // requestFeature() on Android 15 and 16.
        Utils.runOnMainThread { attach(activity) }
        startupScanDelaysMillis.forEach { delay ->
            Utils.runOnMainThreadDelayed(
                { AvatarWindows.scanAll(activity, ScanMode.FORCED) },
                delay,
            )
        }
    }

    @JvmStatic
    fun isBlueRingEnabled(context: Context?): Boolean =
        context == null ||
            runCatching {
                    context
                        .getSharedPreferences(PHENOTYPE_PREFS, Context.MODE_PRIVATE)
                        .getBoolean(BLUE_RING_FLAG, true)
                }
                .getOrDefault(true)

    /** Deletes OneGoogle flag files older builds wrote, so Photos' own defaults apply. */
    @JvmStatic
    fun syncOneGoogleFlags(context: Context?) {
        if (context == null) return
        runCatching {
                val sharedDir = File(context.filesDir, "phenotype/shared")
                listOf(context.packageName, PHOTOS_PACKAGE)
                    .map { "$ONE_GOOGLE_PREFIX$it.pb" }
                    .map { File(sharedDir, it) }
                    .filter { it.exists() }
                    .forEach { file ->
                        val isDeleted = file.delete()
                        Logger.printInfo {
                            "Purged legacy OneGoogle pb file: ${file.name} (deleted=$isDeleted)"
                        }
                    }
            }
            .onFailure {
                Logger.printException({ "Could not purge legacy OneGoogle phenotype flags" }, it)
            }
    }

    private fun startBridge(activity: Activity): Bridge.Running {
        activity.application?.registerActivityLifecycleCallbacks(WindowTracker())
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            if (key == AccountSelection.NATIVE_ACTIVE_KEY) onNativeAccountChanged(activity, prefs)
        }
        runCatching {
            (activity.applicationContext ?: activity)
                .getSharedPreferences(AccountSelection.NATIVE_PREFS, Context.MODE_PRIVATE)
                .registerOnSharedPreferenceChangeListener(listener)
        }
        return Bridge.Running(listener)
    }

    private fun onNativeAccountChanged(activity: Activity, prefs: SharedPreferences) {
        val account = AccountSelection.nativeFrom(prefs)
        if (account != ActiveAccount.Unknown) {
            AccountSelection.active = account
            Logger.printInfo { "Native account key switched to: $account" }
        }
        AvatarViews.forgetApplied()
        Utils.runOnMainThread { AvatarWindows.scanAll(activity, ScanMode.FORCED) }
    }

    private fun attach(activity: Activity) {
        if (activity.isFinishing || activity.isDestroyed) return
        runCatching {
                val decor = activity.window.decorView
                AvatarWindows.observe(activity, decor)
                AvatarStore.prefetch(activity) { AvatarSurfaces.refresh(activity, decor) }
                AvatarWindows.scanAll(activity, ScanMode.FORCED)
            }
            .onFailure {
                Logger.printException(
                    { "Error in deferred avatar bridge window initialization" },
                    it,
                )
            }
    }

    private sealed interface Bridge {
        data object Idle : Bridge

        /** SharedPreferences holds change listeners weakly; this keeps the account one alive. */
        data class Running(
            val accountListener: SharedPreferences.OnSharedPreferenceChangeListener
        ) : Bridge
    }

    /** Observes each activity's window as it starts, and rescans when one resumes. */
    private class WindowTracker : Application.ActivityLifecycleCallbacks {
        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
            runCatching {
                activity.window?.peekDecorView()?.let { AvatarWindows.observe(activity, it) }
            }
        }

        override fun onActivityStarted(activity: Activity) {
            runCatching { AvatarWindows.observe(activity, activity.window.decorView) }
        }

        override fun onActivityResumed(activity: Activity) {
            runCatching {
                AvatarWindows.observe(activity, activity.window.decorView)
                AvatarWindows.scanAll(activity, ScanMode.FORCED)
            }
        }

        override fun onActivityPaused(activity: Activity) = Unit

        override fun onActivityStopped(activity: Activity) = Unit

        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

        override fun onActivityDestroyed(activity: Activity) = Unit
    }
}
