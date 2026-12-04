package app.fyfix.patches.vneditor.tracking

import app.morphe.patcher.patch.resourcePatch
import app.fyfix.patches.vneditor.shared.Constants.COMPATIBILITY_VN
import org.w3c.dom.Element

private val TRACKING_RECEIVER_PREFIXES = listOf(
    "com.google.android.gms.measurement",
    "com.google.firebase.analytics",
    "com.google.android.gms.analytics",
    "com.appsflyer",
    "com.facebook.appevents",
    "com.facebook.ads",
    "com.adjust.sdk",
    "com.umeng",
    "com.tencent.bugly",
    "io.sentry",
    "com.mixpanel.android",
    "com.amplitude",
    "com.applovin",
    "com.bytedance",
    "com.ironsource",
    "com.unity3d",
    "com.vungle",
    "com.chartboost",
    "com.tapjoy",
    "com.inmobi",
    "com.mbridge",
    "com.mopub",
    "com.yandex.metrica",
    "com.kochava",
    "com.singular",
    "com.tenjin",
    "io.branch",
    "com.airbridge",
)

private val ANALYTICS_OPT_OUTS = listOf(
    "firebase_analytics_collection_enabled",
    "google_analytics_automatic_screen_reporting_enabled",
    "google_analytics_adid_collection_enabled",
    "google_analytics_ssaid_collection_enabled",
)

/**
 * Crash-safe manifest hardening: only opt-outs and broadcast receivers are
 * touched. Activities and services are left alone so nothing that the app
 * starts explicitly can throw because of this patch.
 */
@Suppress("unused")
val manifestTrackingPatch = resourcePatch(
    name = "Reduce tracking (manifest opt-outs)",
    description = "Adds first-party analytics collection opt-outs and disables tracking " +
        "broadcast receivers declared in the manifest. Activities and services are " +
        "left untouched, so this patch cannot crash the app.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VN)

    execute {
        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement

            // 1. Official Firebase / Google Analytics collection opt-outs.
            val existingMetaNames = mutableSetOf<String>()
            val metaNodes = root.getElementsByTagName("meta-data")
            for (i in 0 until metaNodes.length) {
                val meta = metaNodes.item(i) as? Element ?: continue
                existingMetaNames += meta.getAttribute("android:name")
            }
            ANALYTICS_OPT_OUTS.filterNot { it in existingMetaNames }.forEach { name ->
                root.appendChild(
                    document.createElement("meta-data").apply {
                        setAttribute("android:name", name)
                        setAttribute("android:value", "false")
                    }
                )
            }

            // 2. Disable tracking broadcast receivers.
            val children = root.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i) as? Element ?: continue
                if (node.nodeName != "receiver") continue
                val name = node.getAttribute("android:name")
                if (TRACKING_RECEIVER_PREFIXES.any { name.startsWith(it) }) {
                    node.setAttribute("android:enabled", "false")
                }
            }
        }
    }
}
