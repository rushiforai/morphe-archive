package app.fyfix.patches.hidive.telemetry

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

/**
 * Official Firebase and Google Analytics opt-outs. HIDIVE ships all of these
 * flags switched on in its manifest, so flipping the existing entries is
 * enough and nothing new has to be added.
 */
private val MANIFEST_OVERRIDES = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
)

/**
 * These flags are read while the app starts, before any JavaScript runs, so
 * a manifest change is the only way to stop the automatic collection that
 * Firebase Analytics and Firebase Performance do on their own.
 */
@Suppress("unused")
val disableDataCollectionPatch = patch(
    name = "Disable data collection",
    description = "Switches off the Firebase Analytics, Firebase Performance and Google " +
        "Analytics collection and consent flags in the app manifest, so automatic events, " +
        "advertising IDs, consent signals and performance traces are no longer collected. " +
        "Playback, sign-in and push messaging through Firebase are left alone.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        document("AndroidManifest.xml").use { document ->
            val metaData = document.documentElement.getElementsByTagName("meta-data")

            for (index in 0 until metaData.length) {
                val node = metaData.item(index) as? Element ?: continue
                val override = MANIFEST_OVERRIDES[node.getAttribute("android:name")] ?: continue
                node.setAttribute("android:value", override)
            }
        }
    }
}
