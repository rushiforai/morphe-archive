package app.flip.patches.voice

import app.flip.patches.voice.Constants.COMPATIBILITY_GOOGLE_VOICE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val EMERGENCY_PKG = "app.flip.emergency"

/**
 * Adds an in-app Patch settings menu (inside Voice > Settings and via a long-press app-icon
 * shortcut) to manage native Call Reliability for Patched Voice and Morphe MicroG 8, HyperOS
 * freezer/autostart exemptions, the Native Force-Stop Watchdog, test emergency number, call
 * recording, Debug log capture, and permissions live without repatching.
 */
@Suppress("unused")
val patchSettingsPatch = patch(
    name = "Patch settings",
    description = "Adds an in-app Patch settings menu (accessible inside Voice Settings and by long-pressing " +
        "the Voice app icon) with the Call Reliability & Morphe MicroG 8 health dashboard, one-tap Shizuku " +
        "exemption setup (Patched Voice + MicroG 8 + HyperOS freezer/autostart), Native Force-Stop Watchdog, " +
        "legacy cleanup, test emergency number, call recording / Debug log toggles, and permission checks.",
) {
    compatibleWith(COMPATIBILITY_GOOGLE_VOICE)

    dependsOn(gmsCoreSupportPatch, shizukuSupportPatch)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val application = manifest.elements("application").first()

            val existingPerms = manifest.elements("uses-permission")
                .mapNotNull { it.attribute("android:name") }
                .toSet()
            listOf(
                "android.permission.WAKE_LOCK",
                "android.permission.POST_NOTIFICATIONS",
                "android.permission.USE_FULL_SCREEN_INTENT",
            ).filterNot { it in existingPerms }.forEach { perm ->
                root.insertChild(application.index, "uses-permission") {
                    setAttribute("android:name", perm)
                }
            }

            val queries = root.children("queries").firstOrNull()
                ?: root.insertChild(application.index, "queries")
            val queriedPkgs = queries.children("package")
                .mapNotNull { it.attribute("android:name") }
                .toSet()
            listOf(VOICE_PACKAGE, GMS_PACKAGE)
                .filterNot { it in queriedPkgs }
                .forEach { pkg ->
                    queries.appendChild("package") {
                        setAttribute("android:name", pkg)
                    }
                }

            application.appendChild("meta-data") {
                setAttribute("android:name", "app.flip.patchsettings.ENABLED")
                setAttribute("android:value", "true")
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "app.flip.reliability.GMS_PACKAGE")
                setAttribute("android:value", GMS_PACKAGE)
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
