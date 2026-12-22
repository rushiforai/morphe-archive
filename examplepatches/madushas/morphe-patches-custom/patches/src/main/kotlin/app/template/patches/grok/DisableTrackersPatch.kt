package app.template.patches.grok

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

internal val GROK_TRACKER_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.braze.ui.BrazeWebViewActivity",
    "com.braze.ui.activities.ContentCardsActivity",
    "com.braze.push.NotificationTrampolineActivity",
    "com.braze.push.BrazePushReceiver",
    "com.braze.BrazeFlushPushDeliveryReceiver",
)

internal val GROK_FIREBASE_TRACKING_REGISTRARS = setOf(
    "com.google.firebase.components:com.google.firebase.perf.FirebasePerfKtxRegistrar",
    "com.google.firebase.components:com.google.firebase.perf.FirebasePerfRegistrar",
    "com.google.firebase.components:com.google.firebase.analytics.connector.internal.AnalyticsConnectorRegistrar",
)

private val GROK_AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

/** Disables first-party analytics, Mixpanel/session replay and marketing telemetry. */
@Suppress("unused")
val grokDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Disables Grok analytics, Mixpanel/session replay, Castle, Firebase and Braze " +
        "marketing telemetry by default, with runtime troubleshooting switches in Morphe Settings. " +
        "Removes advertising-ID permissions and analytics/performance registrars. Braze marketing " +
        "push is disabled; chat, login, uploads, support chat and non-Braze notifications stay intact. " +
        "Crashlytics registration remains available for app compatibility with collection disabled. " +
        "Manifest cleanup is static and cannot be restored by Pause.",
    default = true,
) {
    compatibleWith(GROK_COMPATIBILITY)
    dependsOn(grokTelemetryGuardPatch)

    execute {
        document("AndroidManifest.xml").use(::applyGrokTelemetry)
        enableGrokStatus("trackers")
        enableGrokStatus("sessionReplay")
    }
}

internal fun applyGrokTelemetry(document: Document) {
    var crashlyticsCollectionDeclared = false
    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        // Only real manifest components carry android:enabled; the AppsFlyer install
        // provider string is also a <queries><action> name and disabling that action is
        // both ineffective and a non-standard attribute write.
        if (element.tagName in setOf("activity", "activity-alias", "receiver", "service", "provider") &&
            element.getAttribute("android:name") in GROK_TRACKER_COMPONENTS
        ) {
            element.setAttribute("android:enabled", "false")
            if (element.tagName == "provider") element.setAttribute("android:exported", "false")
        }
        if (element.tagName == "meta-data" &&
            element.getAttribute("android:name") == "firebase_analytics_collection_enabled"
        ) {
            element.setAttribute("android:value", "false")
        }
        if (element.tagName == "meta-data" &&
            element.getAttribute("android:name") == "firebase_crashlytics_collection_enabled"
        ) {
            element.setAttribute("android:value", "false")
            crashlyticsCollectionDeclared = true
        }
    }
    if (!crashlyticsCollectionDeclared) {
        val application = document.getElementsByTagName("application").item(0)
        val metadata = document.createElement("meta-data")
        metadata.setAttribute("android:name", "firebase_crashlytics_collection_enabled")
        metadata.setAttribute("android:value", "false")
        application.appendChild(metadata)
    }
    val metadata = document.getElementsByTagName("meta-data")
    for (i in metadata.length - 1 downTo 0) {
        val element = metadata.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in GROK_FIREBASE_TRACKING_REGISTRARS) {
            element.parentNode.removeChild(element)
        }
    }
    val permissions = document.getElementsByTagName("uses-permission")
    for (i in permissions.length - 1 downTo 0) {
        val element = permissions.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in GROK_AD_PERMISSIONS) {
            element.parentNode.removeChild(element)
        }
    }
}
