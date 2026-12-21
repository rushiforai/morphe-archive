package app.ghostknow.patches.atvtools

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_ATVTOOLS

private const val ANALYTICS_ENABLED_KEY = "firebase_analytics_collection_enabled"
private const val CRASHLYTICS_ENABLED_KEY = "firebase_crashlytics_collection_enabled"

/**
 * Remove the app's data collection.
 *
 * atvTools reports data through Firebase Analytics and Crashlytics; this
 * patch switches both off and drops the reporting components:
 *
 * 1. **Collection-off meta-data** — the measurement and Crashlytics
 *    components read `firebase_analytics_collection_enabled` and
 *    `firebase_crashlytics_collection_enabled` from the application
 *    meta-data; both are added with value `false`, and the Google Analytics
 *    storage/user-data defaults are turned off as well, so no events are
 *    queued or sent and no crash reports are collected.
 *
 * 2. **Components** — the Analytics/Sessions registrars, the AppMeasurement
 *    services and the ACRA crash reporter are removed from the manifest.
 *
 * The patch fails fast with a clear error if the manifest shape changes.
 */
@Suppress("unused")
val removeDataCollectionPatch = patch(
    name = "Remove data collection",
    description = "Disables Firebase Analytics and Crashlytics collection (manifest meta-data) and drops the Analytics/Sessions components, the AppMeasurement services and the ACRA crash reporter from the manifest.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ATVTOOLS)
    execute {
        disableCollectorsInManifest()
    }
}

private fun disableCollectorsInManifest() {
    val manifest = resourceXmlOrNull("AndroidManifest.xml")
        ?: throw PatchException("AndroidManifest.xml not found.")
    manifest.use {
        val application = it.elements("application").firstOrNull()
            ?: throw PatchException("No <application> element in AndroidManifest.xml.")

        // Collection-off switches read from the application meta-data.
        application.appendChild("meta-data") {
            setAttribute("android:name", ANALYTICS_ENABLED_KEY)
            setAttribute("android:value", "false")
        }
        application.appendChild("meta-data") {
            setAttribute("android:name", CRASHLYTICS_ENABLED_KEY)
            setAttribute("android:value", "false")
        }
        application.appendChild("meta-data") {
            setAttribute("android:name", "google_analytics_default_allow_analytics_storage")
            setAttribute("android:value", "false")
        }
        application.appendChild("meta-data") {
            setAttribute("android:name", "google_analytics_default_allow_ad_storage")
            setAttribute("android:value", "false")
        }
        application.appendChild("meta-data") {
            setAttribute("android:name", "google_analytics_default_allow_ad_user_data")
            setAttribute("android:value", "false")
        }

        val removedExact = setOf(
            "com.google.android.gms.measurement.AppMeasurementReceiver",
            "com.google.android.gms.measurement.AppMeasurementService",
            "com.google.android.gms.measurement.AppMeasurementJobService",
            "com.google.firebase.sessions.SessionLifecycleService",
        )
        for (child in application.children.toList()) {
            val name = child.attribute("android:name")
            if (name != null && (removedExact.contains(name) || name.startsWith("org.acra."))) {
                child.remove()
                continue
            }
            // Drop the Analytics/Sessions registrars from the component discovery
            // service without touching the Crashlytics/Installations/Transport ones.
            if (child.tag == "service" && name == "com.google.firebase.components.ComponentDiscoveryService") {
                for (metaData in child.children.toList()) {
                    val metaDataName = metaData.attribute("android:name") ?: continue
                    if (metaDataName.contains(".analytics.") || metaDataName.contains(".sessions.")) {
                        metaData.remove()
                    }
                }
            }
        }
    }
}