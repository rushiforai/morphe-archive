package app.flip.patches.voice

import app.flip.patches.voice.Constants.COMPATIBILITY_GOOGLE_VOICE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val EMERGENCY_PKG = "app.flip.emergency"

/**
 * Adds an in-app Patch settings menu (inside Voice > Settings and via a long-press app-icon
 * shortcut) so features like Stock Voice relay, test emergency number, call recording, and
 * Debug log capture can be configured live without repatching.
 */
@Suppress("unused")
val patchSettingsPatch = patch(
    name = "Patch settings",
    description = "Adds an in-app Patch settings menu (accessible inside Voice Settings and by long-pressing " +
        "the Voice app icon) to manage the Stock Voice relay and Morphe MicroG 8 health check, clean up old " +
        "MicroG 7 exemptions, configure a test emergency number, toggle call recording / Debug log, and check permissions.",
) {
    compatibleWith(COMPATIBILITY_GOOGLE_VOICE)

    dependsOn(gmsCoreSupportPatch, shizukuSupportPatch)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()

            application.appendChild("meta-data") {
                setAttribute("android:name", "app.flip.patchsettings.ENABLED")
                setAttribute("android:value", "true")
            }

            val activityName = "$EMERGENCY_PKG.PatchSettingsActivity"
            val hasActivity = manifest.elements("activity")
                .any { it.attribute("android:name") == activityName }
            if (!hasActivity) {
                application.appendChild("activity") {
                    setAttribute("android:name", activityName)
                    setAttribute("android:exported", "true")
                    setAttribute("android:label", "Patch settings")
                    setAttribute("android:launchMode", "singleTop")
                    setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                }
            }
        }
    }
}
