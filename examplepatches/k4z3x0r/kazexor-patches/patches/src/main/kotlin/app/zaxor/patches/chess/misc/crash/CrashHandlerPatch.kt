/*
 * Derived from quwi26/Quwis-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.misc.crash

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched
import org.w3c.dom.Element

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val CRASH_ACTIVITY = "app.zaxor.extension.chess.crash.CrashActivity"

private val crashHandlerResourcePatch = patch(
    description = "Adds the crash screen to the app.",
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("The manifest has no application element")
            val exists = document.getElementsByTagName("activity").let { activities ->
                (0 until activities.length).any {
                    (activities.item(it) as Element).getAttributeNS(ANDROID_NAMESPACE, "name") == CRASH_ACTIVITY
                }
            }
            if (exists) return@use

            application.appendChild(
                document.createElement("activity").apply {
                    setAttributeNS(ANDROID_NAMESPACE, "android:name", CRASH_ACTIVITY)
                    setAttributeNS(ANDROID_NAMESPACE, "android:exported", "false")
                    setAttributeNS(ANDROID_NAMESPACE, "android:theme", "@android:style/Theme.Material.NoActionBar")
                },
            )
        }
    }
}

/**
 * The extension installs the handler from MainApplication.onCreate; this patch only switches it on
 * and puts its screen in the manifest, so it can be left out.
 */
@Suppress("unused")
val crashHandlerPatch = patch(
    name = "Global Crash Handler",
    description = "Catches uncaught exceptions and displays a custom crash screen with details to report issues. " +
        "The crash screen does not work with root mounting; Android shows its own dialog instead.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, crashHandlerResourcePatch)

    execute {
        markFeaturePatched("crashHandlerPatched")
    }
}
