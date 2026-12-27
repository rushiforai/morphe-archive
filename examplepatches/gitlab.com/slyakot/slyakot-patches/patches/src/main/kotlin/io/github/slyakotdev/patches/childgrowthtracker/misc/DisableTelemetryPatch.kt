package io.github.slyakotdev.patches.childgrowthtracker.misc

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import io.github.slyakotdev.patches.childgrowthtracker.shared.Constants.COMPATIBILITY_CHILD_GROWTH_TRACKER
import io.github.slyakotdev.patches.childgrowthtracker.shared.overrideBooleanPreferences

private val ADVERTISING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Keeps app analytics and crash reports switched off (both are on by default) and removes " +
        "the advertising ID and ad measurement permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHILD_GROWTH_TRACKER)

    dependsOn(installValidationBypassPatch)

    execute {
        // The app applies these two values to Firebase Analytics and Crashlytics at every start.
        overrideBooleanPreferences(false, "enable_analytics", "enable_crashlytics")

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission")
                .filter { it.attribute("android:name") in ADVERTISING_PERMISSIONS }
                .toList()
                .forEach { it.remove() }

            val application = manifest.elements("application").first()
            mapOf(
                "firebase_analytics_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false",
            ).forEach { (name, value) ->
                application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                }
            }
        }
    }
}
