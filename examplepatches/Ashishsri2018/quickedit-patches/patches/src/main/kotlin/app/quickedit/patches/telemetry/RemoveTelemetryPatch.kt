package app.quickedit.patches.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import app.quickedit.patches.shared.Constants.COMPATIBILITY_QUICKEDIT

private val TELEMETRY_COMPONENTS = setOf(
    "com.google.firebase.provider.FirebaseInitProvider",
    "com.google.firebase.components.ComponentDiscoveryService",
    "com.google.firebase.sessions.SessionLifecycleService",
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
    "com.facebook.ads.AudienceNetworkContentProvider",
)

private val TELEMETRY_PERMISSIONS = setOf(
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

internal object FirebaseInitProviderFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/provider/FirebaseInitProvider;",
    name = "onCreate",
    returnType = "Z"
)

internal object AnalyticsInitFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "getInstance",
    returnType = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    parameters = listOf("Landroid/content/Context;")
)

internal object AnalyticsLogEventFingerprint : Fingerprint(
    definingClass = "Lx4;",
    name = "C",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;")
)

internal object AudienceNetworkProviderFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/ads/AudienceNetworkContentProvider;",
    name = "onCreate",
    returnType = "Z"
)

@Suppress("unused")
val removeTelemetryPatch = patch(
    name = "Remove telemetry",
    description = "Disables Firebase Analytics, Crashlytics, Remote Config, Sessions and Installations, and Facebook Audience Network initialization.",
    default = true
) {
    compatibleWith(COMPATIBILITY_QUICKEDIT)

    execute {
        FirebaseInitProviderFingerprint.method.returnEarly(false)
        AnalyticsInitFingerprint.method.returnEarly(null)
        AnalyticsLogEventFingerprint.method.returnEarly()
        AudienceNetworkProviderFingerprint.method.returnEarly(false)

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission").toList()
                .filter { it.attribute("android:name").orEmpty() in TELEMETRY_PERMISSIONS }
                .forEach { it.remove() }

            for (tag in listOf("provider", "service", "receiver")) {
                manifest.elements(tag).toList()
                    .filter { it.attribute("android:name").orEmpty() in TELEMETRY_COMPONENTS }
                    .forEach { it.setAttribute("android:enabled", "false") }
            }
        }
    }
}
