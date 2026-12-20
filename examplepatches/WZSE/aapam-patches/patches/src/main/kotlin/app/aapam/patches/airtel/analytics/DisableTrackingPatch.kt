package app.aapam.patches.airtel.analytics

import app.aapam.patches.airtel.shared.AddWifiParamsFingerprint
import app.aapam.patches.airtel.shared.AnalyticsLogEvent3Fingerprint
import app.aapam.patches.airtel.shared.AnalyticsLogEvent4Fingerprint
import app.aapam.patches.airtel.shared.Constants
import app.aapam.patches.airtel.shared.GetWifiCapabilitiesFingerprint
import app.aapam.patches.airtel.shared.GetWifiSsidFingerprint
import app.aapam.patches.airtel.shared.LogCrashlyticsFingerprint
import app.aapam.patches.airtel.shared.LogTrackingPixelEventFingerprint
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import org.w3c.dom.Element

private val FIREBASE_DISABLE_FLAGS = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
)

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking and telemetry",
    description = "Disables Wynk/Xstream analytics events, tracking pixels, Wi-Fi SSID/scan " +
        "harvesting, and Firebase Analytics/Crashlytics telemetry.",
) {
    compatibleWith(Constants.COMPATIBILITY_AIRTEL_TV)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element

            val existing = HashMap<String, Element>()
            val metaDataNodes = doc.getElementsByTagName("meta-data")
            for (i in 0 until metaDataNodes.length) {
                val element = metaDataNodes.item(i) as Element
                existing[element.getAttribute("android:name")] = element
            }

            FIREBASE_DISABLE_FLAGS.forEach { (name, value) ->
                val current = existing[name]
                if (current != null) {
                    current.setAttribute("android:value", value)
                } else {
                    application.appendChild(
                        doc.createElement("meta-data").apply {
                            setAttribute("android:name", name)
                            setAttribute("android:value", value)
                        },
                    )
                }
            }
        }

        listOf(
            AnalyticsLogEvent3Fingerprint,
            AnalyticsLogEvent4Fingerprint,
            LogTrackingPixelEventFingerprint,
            AddWifiParamsFingerprint,
            LogCrashlyticsFingerprint,
        ).forEach { it.method.returnEarly() }

        listOf(
            GetWifiSsidFingerprint,
            GetWifiCapabilitiesFingerprint,
        ).forEach { it.method.returnEarly(null) }
    }
}
