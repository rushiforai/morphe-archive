package io.github.kvmy666.gboardplus.extension.settings

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.ViewGroup
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs

/**
 * Mount-safe host for the Gboard+ settings screen.
 *
 * Mount mode (and Morphe root installs) keep the ORIGINAL parsed manifest, so a component the
 * patch adds to `AndroidManifest.xml` is invisible to `PackageManager`: starting
 * [GbpSettingsActivity] by name fails with "Activity class ... does not exist". Gboard already
 * declares an exported, mount-safe `SettingsActivity`, and `res/xml/method.xml` names it as the
 * IME's `settingsActivity`. The patch `P1SettingsHostPatch` inserts [onSettingsActivityCreate]
 * right after that Activity's `super.onCreate`, and the same entry opens it with
 * [ACTION_OPEN_SETTINGS]. The overlay is added on top of the existing content, never with
 * `setContentView`, so the stock `PreferenceHeaderFragment` keeps its container.
 */
object GbpSettingsHost {
    /** The existing, original-manifest settings Activity this host layers onto. */
    const val SETTINGS_ACTIVITY_CLASS =
        "com.google.android.apps.inputmethod.latin.preference.SettingsActivity"

    /** The explicit action that asks the host Activity to show the Gboard+ screen. */
    const val ACTION_OPEN_SETTINGS = "io.github.kvmy666.gboardplus.action.OPEN_SETTINGS"

    /** Extra form of the same request, for callers that cannot set the action. */
    const val EXTRA_OPEN_SETTINGS = "io.github.kvmy666.gboardplus.extra.OPEN_SETTINGS"

    /** Tag on the injected overlay root, so a second create is a no-op. */
    const val TAG_OVERLAY = "gbp:settings_overlay"

    /**
     * Called from Gboard's `SettingsActivity.onCreate` after `super`.
     *
     * Only an explicit [ACTION_OPEN_SETTINGS] intent (or [EXTRA_OPEN_SETTINGS]) grows the
     * overlay; a normal settings launch is left untouched. The overlay is a child of
     * `android.R.id.content` above the stock fragment, so both survive. Every failure is logged
     * once and swallowed, leaving the stock settings usable.
     */
    @JvmStatic
    fun onSettingsActivityCreate(activity: Activity) {
        try {
            val intent: Intent = activity.intent ?: return
            if (intent.action != ACTION_OPEN_SETTINGS && !intent.hasExtra(EXTRA_OPEN_SETTINGS)) return

            GbpPrefs.ensureDefaults(activity)

            val content = activity.findViewById<ViewGroup>(android.R.id.content) ?: return
            if (content.findViewWithTag<View>(TAG_OVERLAY) != null) return

            content.addView(
                GbpSettingsView.create(activity),
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                ),
            )
            GbpLog.once("settings:host", "settings hosted in ${activity.javaClass.simpleName}")
        } catch (t: Throwable) {
            GbpLog.once("settings:host:error", "settings host failed ${t.javaClass.simpleName}")
        }
    }

    /** Open the mount-safe settings Activity from the keyboard (clipboard long-press). */
    @JvmStatic
    fun open(service: InputMethodService) {
        try {
            service.startActivity(intent(service))
            GbpLog.once("settings:open", "settings open requested")
        } catch (t: Throwable) {
            GbpLog.once("settings:open:error", "settings open failed ${t.javaClass.simpleName}")
        }
    }

    /** The explicit intent that opens the original `SettingsActivity` with the host action. */
    @JvmStatic
    fun intent(context: Context): Intent =
        Intent(ACTION_OPEN_SETTINGS)
            .setClassName(context.packageName, SETTINGS_ACTIVITY_CLASS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
