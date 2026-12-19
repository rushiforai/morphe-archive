// Adapted under GPLv3 from https://github.com/sjshb57/Morphe-Patches
package app.trespssr.patches.batteryguru.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.trespssr.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable Analytics",
    description = "Disables Firebase Analytics collection and selected analytics initialization and reporting methods.",
    default = true,
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Privacy")
    execute {
        Fingerprint(
            returnType = "V",
            strings = listOf("google_analytics_deferred_deep_link_enabled", "previous_os_version"),
        ).matchAll().single().method.returnEarly()
        Fingerprint(
            returnType = "V",
            strings = listOf("runtime_google_app_id", "com.google.android.gms.measurement.prefs"),
        ).matchAll().single().method.returnEarly()
        Fingerprint(
            returnType = "V",
            strings = listOf(
                "google_analytics_adid_collection_enabled",
                "ADID collection is disabled from Manifest. Skipping",
            ),
        ).matchAll().single().method.returnEarly()
        Fingerprint(
            returnType = "Z",
            strings = listOf("firebase_analytics_collection_deactivated"),
        ).matchAll().single().method.returnEarly(true)
        Fingerprint(
            returnType = "Z",
            strings = listOf("google_analytics_automatic_screen_reporting_enabled"),
        ).matchAll().single().method.returnEarly(false)
    }
}
