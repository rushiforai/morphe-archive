package app.fyfix.patches.grindr.tracking

import app.morphe.patcher.patch.resourcePatch
import app.fyfix.internal.util.asSequence
import app.fyfix.internal.util.removeFromParent
import app.fyfix.patches.grindr.shared.Constants.COMPATIBILITY_GRINDR
import org.w3c.dom.Element

/**
 * Manifest-level analytics / ad-SDK opt-outs for Grindr.
 *
 * Grindr auto-starts a number of measurement and ad SDKs from the manifest: the
 * Google Mobile Ads, AppLovin, Meta Audience Network, Facebook, bidmachine and
 * Vungle init providers, the AppsFlyer install receiver, the Braze push
 * receivers and the Unity Ads startup initializer that `androidx.startup` runs
 * at process start. This patch turns those off and adds the official Firebase
 * collection opt-outs.
 *
 * Crash-safe by construction: only `<meta-data>` is added or removed, and
 * `android:enabled` is flipped on a fixed allow-list of broadcast receivers and
 * SDK init content providers. Activities and services are left alone, so
 * nothing the app starts explicitly can fail because of this patch.
 */
private val ANALYTICS_OPT_OUTS = listOf(
    "firebase_analytics_collection_enabled",
    "firebase_crashlytics_collection_enabled",
    "google_analytics_adid_collection_enabled",
    "google_analytics_automatic_screen_reporting_enabled",
    "google_analytics_default_allow_ad_personalization_signals"
)

/** Receivers that only exist to report usage, attribution or push telemetry. */
private val TRACKING_RECEIVERS = setOf(
    // Google Analytics for Firebase.
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    // Google Data Transport: schedules Firebase uploads.
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
    // AppsFlyer install attribution.
    "com.appsflyer.MultipleInstallBroadcastReceiver",
    // Braze push telemetry.
    "com.braze.push.BrazePushReceiver",
    "com.braze.BrazeFlushPushDeliveryReceiver"
)

/** SDK init providers that start ad / measurement SDKs at process start. */
private val TRACKING_PROVIDERS = setOf(
    // Google Mobile Ads.
    "com.google.android.gms.ads.MobileAdsInitProvider",
    // AppLovin MAX.
    "com.applovin.sdk.AppLovinInitProvider",
    // Meta Audience Network.
    "com.facebook.ads.AudienceNetworkContentProvider",
    // Meta SDK.
    "com.facebook.internal.FacebookInitProvider",
    // bidmachine.
    "io.bidmachine.BidMachineInitProvider",
    // Vungle.
    "com.vungle.ads.VungleProvider"
)

/**
 * Ad-SDK initializers registered with `androidx.startup`. Removing the
 * `<meta-data>` entries stops `InitializationProvider` from constructing them.
 */
private val AD_SDK_INITIALIZERS = setOf(
    "com.unity3d.services.core.configuration.AdsSdkInitializer"
)

private const val STARTUP_PROVIDER = "androidx.startup.InitializationProvider"

@Suppress("unused")
val grindrManifestTrackingPatch = resourcePatch(
    name = "Grindr Reduce Tracking (manifest opt-outs)",
    description = "Disables the Google Mobile Ads, AppLovin, Meta Audience " +
        "Network, Facebook, bidmachine and Vungle init providers, the AppsFlyer " +
        "install receiver and the Braze push receivers, removes the Unity Ads " +
        "startup initializer, and adds the Firebase Analytics / Crashlytics " +
        "collection opt-outs. Activities and services are left untouched, so " +
        "this patch cannot crash the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GRINDR)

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

            // 3. Drop the ad-SDK startup initializers from androidx.startup.
            val startupProviders = children
                .asSequence()
                .filterIsInstance<Element>()
                .filter { it.nodeName == "provider" && it.getAttribute("android:name") == STARTUP_PROVIDER }
                .toList()
            startupProviders.forEach { provider ->
                val removable = mutableListOf<Element>()
                val metaChildren = provider.childNodes
                for (i in 0 until metaChildren.length) {
                    val node = metaChildren.item(i) as? Element ?: continue
                    if (node.nodeName != "meta-data") continue
                    if (node.getAttribute("android:name") in AD_SDK_INITIALIZERS) {
                        removable += node
                    }
                }
                removable.forEach { it.removeFromParent() }
            }
        }
    }
}
