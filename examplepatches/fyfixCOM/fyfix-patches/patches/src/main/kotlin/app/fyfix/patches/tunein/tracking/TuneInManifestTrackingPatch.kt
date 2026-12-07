package app.fyfix.patches.tunein.tracking

import app.morphe.patcher.patch.resourcePatch
import app.fyfix.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN
import org.w3c.dom.Element

/**
 * First-party and third-party analytics opt-outs declared in the manifest.
 *
 * Crash-safe by construction: only `<meta-data>` opt-outs are added and
 * `android:enabled` is flipped on a fixed allow-list of broadcast receivers
 * and SDK init content providers. Activities and services are left alone, so
 * nothing the app starts explicitly can fail because of this patch.
 */
private val ANALYTICS_OPT_OUTS = listOf(
    "firebase_analytics_collection_enabled",
    "google_analytics_automatic_screen_reporting_enabled",
    "google_analytics_adid_collection_enabled",
    "google_analytics_ssaid_collection_enabled"
)

/** Receivers that only exist to report usage, attribution or push delivery. */
private val TRACKING_RECEIVERS = setOf(
    // Google Analytics for Firebase.
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    // Braze push and content-card delivery.
    "com.braze.push.BrazePushReceiver",
    "com.braze.BrazeFlushPushDeliveryReceiver",
    // Meta background token refresh.
    "com.facebook.CurrentAccessTokenExpirationBroadcastReceiver",
    // TuneIn's own usage and install-attribution receivers.
    "tunein.analytics.ForegroundBroadcastReceiver",
    "tunein.intents.CampaignInstallTrackingReceiver"
)

/** SDK init providers that start ad / measurement / crash SDKs at process start. */
private val TRACKING_PROVIDERS = setOf(
    // Google Mobile Ads.
    "com.google.android.gms.ads.MobileAdsInitProvider",
    // Meta Audience Network and Facebook SDK.
    "com.facebook.ads.AudienceNetworkContentProvider",
    "com.facebook.internal.FacebookInitProvider",
    // Bugsnag crash reporting.
    "com.bugsnag.android.internal.BugsnagContentProvider",
    // Mintegral / MBridge lifecycle.
    "com.mbridge.msdk.config.component.status.MBComponentLifecycleProvider",
    // MobileFuse.
    "com.mobilefuse.sdk.MobileFuseSdkInitProvider",
    // AppLovin MAX.
    "com.applovin.sdk.AppLovinInitProvider",
    // Vungle / Liftoff.
    "com.vungle.ads.VungleProvider"
)

@Suppress("unused")
val tuneInManifestTrackingPatch = resourcePatch(
    name = "TuneIn Reduce Tracking (manifest opt-outs)",
    description = "Adds Firebase analytics collection opt-outs and disables the " +
        "tracking receivers and ad/analytics SDK init providers declared in the " +
        "manifest. Activities and services are left untouched, so this patch " +
        "cannot crash the app.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    execute {
        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement

            // Receivers, providers and meta-data all live under <application>.
            val application = root.getElementsByTagName("application").item(0) as? Element
                ?: return@use

            // 1. Official Firebase / Google Analytics collection opt-outs.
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
