package app.crack.patches.telemetry

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Element

/**
 * Manifest flags that the SDKs read when the app starts, before any JavaScript runs.
 *
 * - Firebase Analytics, Performance Monitoring, and Sessions read their `firebase_*` flags.
 *   `firebase_analytics_collection_deactivated` cannot be turned back on at runtime.
 * - React Native Firebase's Crashlytics init provider calls `setCrashlyticsCollectionEnabled` with
 *   `rnfirebase_crashlytics_auto_collection_enabled`, which defaults to true and overrides
 *   `firebase_crashlytics_collection_enabled`.
 * - The Facebook SDK logs app events and collects the advertising ID unless these say otherwise.
 *   Facebook login still works.
 */
private val MANIFEST_FLAGS = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_sessions_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "rnfirebase_crashlytics_auto_collection_enabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

private val AUTO_START_TRACKING = Regex(""""autoStartTrackingEnabled"\s*:\s*true""")

/**
 * Stops Crack from sending analytics events, crash reports, and install attribution to Firebase,
 * Mixpanel, Sentry, Airbridge, Facebook, and Wrtn's event gateway.
 *
 * Every build applies it, so it has no name and is never offered on its own: the Palace patch, which
 * every patch pulls in, depends on it, and runs the plugin it embeds.
 */
val disableTelemetryPatch = patch {
    compatibleWith(COMPATIBILITY_CRACK)

    execute {
        embedPalacePlugin("disable-telemetry")

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val metaData = application.getElementsByTagName("meta-data")
            val existing = (0 until metaData.length).map { metaData.item(it) as Element }
                .associateBy { it.getAttribute("android:name") }

            MANIFEST_FLAGS.forEach { (name, value) ->
                val element = existing[name] ?: document.createElement("meta-data").also {
                    it.setAttribute("android:name", name)
                    application.appendChild(it)
                }
                element.setAttribute("android:value", value)
            }
        }

        // Airbridge starts in MainApplication.onCreate with the options in this file, and sends the
        // install and session events as soon as tracking starts. With tracking off the SDK stays
        // enabled, so the device UUID that login asks it for still arrives.
        val airbridgeJson = resourceFile("assets/airbridge.json")
        val json = airbridgeJson.readText()
        if (!AUTO_START_TRACKING.containsMatchIn(json)) {
            throw PatchException("assets/airbridge.json does not turn on autoStartTrackingEnabled")
        }
        airbridgeJson.writeText(json.replace(AUTO_START_TRACKING, "\"autoStartTrackingEnabled\": false"))
    }
}
