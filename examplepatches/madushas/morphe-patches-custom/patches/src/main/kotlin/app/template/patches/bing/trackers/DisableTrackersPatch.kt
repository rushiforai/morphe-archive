package app.template.patches.bing.trackers

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.BING_COMPATIBILITY
import app.template.patches.shared.returnVoid
import org.w3c.dom.Document
import org.w3c.dom.Element

private val TRACKER_COMPONENTS = setOf(
    "com.adjust.sdk.AdjustReferrerReceiver",
    "com.adjust.sdk.SystemLifecycleContentProvider",
)

private val OPT_OUTS = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
)

private val ADVERTISING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

/** Stops Microsoft, Adjust and Firebase telemetry while preserving functional Firebase services. */
@Suppress("unused")
val bingDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Stops Microsoft Aria records and Adjust initialization, events, third-party " +
        "sharing and ad-revenue uploads. Disables the Adjust install-referrer receiver, strips " +
        "advertising permissions and applies Firebase analytics/Crashlytics opt-outs. Firebase " +
        "core, notifications and account features are preserved.",
    default = true,
) {
    compatibleWith(BING_COMPATIBILITY)

    execute {
        microsoftTelemetrySink.method.returnVoid()
        adjustInitialization.method.returnVoid()
        adjustEventSink.method.returnVoid()
        adjustThirdPartySharingSink.method.returnVoid()
        adjustAdRevenueSink.method.returnVoid()

        document("AndroidManifest.xml").use(::applyBingManifestPrivacy)
    }
}

/** Idempotent so repeated resource passes cannot leave duplicate or conflicting meta-data. */
internal fun applyBingManifestPrivacy(document: Document) {
    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in TRACKER_COMPONENTS) {
            element.setAttribute("android:enabled", "false")
            if (element.tagName == "provider") element.setAttribute("android:exported", "false")
        }
    }

    val metadata = document.getElementsByTagName("meta-data")
    val oldOptOuts = (0 until metadata.length)
        .map { metadata.item(it) as? Element }
        .filterNotNull()
        .filter { it.getAttribute("android:name") in OPT_OUTS }
    oldOptOuts.forEach { it.parentNode.removeChild(it) }

    val application = document.getElementsByTagName("application").item(0) as Element
    for ((name, value) in OPT_OUTS) {
        val element = document.createElement("meta-data")
        element.setAttribute("android:name", name)
        element.setAttribute("android:value", value)
        application.appendChild(element)
    }

    for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
        val permissions = document.getElementsByTagName(tag)
        for (i in permissions.length - 1 downTo 0) {
            val element = permissions.item(i) as? Element ?: continue
            if (element.getAttribute("android:name") in ADVERTISING_PERMISSIONS) {
                element.parentNode.removeChild(element)
            }
        }
    }
}
