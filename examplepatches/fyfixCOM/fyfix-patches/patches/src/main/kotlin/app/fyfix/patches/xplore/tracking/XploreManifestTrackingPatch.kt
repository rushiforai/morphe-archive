package app.fyfix.patches.xplore.tracking

import app.morphe.patcher.patch.resourcePatch
import app.fyfix.patches.shared.compat.AppCompatibilities
import org.w3c.dom.Element

/**
 * Manifest-level analytics / ad-SDK opt-outs for X-plore.
 *
 * X-plore auto-starts Google Mobile Ads and the Firebase measurement stack from
 * the manifest: the Mobile Ads init provider, the Analytics for Firebase
 * measurement receiver/service and the Data Transport upload scheduler. This
 * patch turns those off and adds the official Firebase collection opt-outs.
 *
 * Crash-safe by construction: only `<meta-data>` is added and `android:enabled`
 * is flipped on a fixed allow-list of broadcast receivers and SDK init content
 * providers. Activities and services are left alone, so nothing the app starts
 * explicitly can fail because of this patch.
 */
private val ANALYTICS_OPT_OUTS = listOf(
    "firebase_analytics_collection_enabled",
    "firebase_crashlytics_collection_enabled",
    "google_analytics_adid_collection_enabled",
    "google_analytics_automatic_screen_reporting_enabled",
    "google_analytics_default_allow_ad_personalization_signals"
)

/** Receivers that only exist to report usage or schedule telemetry uploads. */
private val TRACKING_RECEIVERS = setOf(
    // Google Analytics for Firebase.
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    // Google Data Transport: schedules Firebase uploads.
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver"
)

/** SDK init providers that start ad SDKs at process start. */
private val TRACKING_PROVIDERS = setOf(
    // Google Mobile Ads.
    "com.google.android.gms.ads.MobileAdsInitProvider"
)

@Suppress("unused")
val xploreManifestTrackingPatch = resourcePatch(
    name = "X-plore Reduce Tracking (manifest opt-outs)",
    description = "Disables the Google Mobile Ads init provider, the Analytics " +
        "for Firebase measurement receiver and the Data Transport upload " +
        "scheduler, and adds the Firebase Analytics / Crashlytics collection " +
        "opt-outs. Activities and services are left untouched, so this patch " +
        "cannot crash the app.",
    default = true,
) {
    compatibleWith(AppCompatibilities.XPLORE)

    execute {
        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement

            // Receivers, providers and meta-data all live under <application>.
            val application = root.getElementsByTagName("application").item(0) as? Element
                ?: return@use

            // 1. Official Firebase Analytics / Crashlytics collection opt-outs.
            val existingMetaNames = mutableSetOf<String>()
            val metaNodes = application.getElementsByTagName("meta-data")
            for (i in 0 until metaNodes.length) {
                val meta = metaNodes.item(i) as? Element ?: continue
                existingMetaNames += meta.getAttribute("android:name")
            }
            ANALYTICS_OPT_OUTS.filterNot { it in existingMetaNames }.forEach { name ->
                application.appendChild(
                    document.createElement("meta-data").apply {
                        setAttribute("android:name", name)
                        setAttribute("android:value", "false")
                    }
                )
            }

            // 2. Disable the allow-listed tracking receivers and SDK init providers.
            val children = application.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i) as? Element ?: continue
                val name = node.getAttribute("android:name")
                if (name.isEmpty()) continue
                val disabled = when (node.nodeName) {
                    "receiver" -> name in TRACKING_RECEIVERS
                    "provider" -> name in TRACKING_PROVIDERS
                    else -> false
                }
                if (disabled) {
                    node.setAttribute("android:enabled", "false")
                }
            }
        }
    }
}
