package app.x70ny0.patches.cm

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.manifestPatch

private const val COMPONENTS = "com.google.firebase.components:com.google.firebase"

// Firebase Messaging, Installations and the init provider stay, so FCM push still works. Only the
// analytics, crashlytics, sessions, measurement and datatransport components are removed.
private val firebaseManifestPatch = manifestPatch(
    remove = setOf(
        "$COMPONENTS.analytics.connector.internal.AnalyticsConnectorRegistrar",
        "$COMPONENTS.crashlytics.CrashlyticsRegistrar",
        "$COMPONENTS.crashlytics.FirebaseCrashlyticsKtxRegistrar",
        "$COMPONENTS.datatransport.TransportRegistrar",
        "$COMPONENTS.sessions.FirebaseSessionsRegistrar",
        "com.google.android.gms.measurement.AppMeasurementReceiver",
        "com.google.android.gms.measurement.AppMeasurementService",
        "com.google.android.gms.measurement.AppMeasurementJobService",
        "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
        "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
        "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
    ),
    addMetaData = mapOf(
        "firebase_analytics_collection_enabled" to false,
        "firebase_crashlytics_collection_enabled" to false,
        "google_analytics_adid_collection_enabled" to false,
        "google_analytics_ssaid_collection_enabled" to false,
    ),
)

@Suppress("unused")
val removeFirebasePatch = patch(
    name = "Remove Firebase and analytics",
    description = "Removes the Firebase Analytics, Crashlytics, Sessions, AppMeasurement and " +
        "DataTransport components and turns their collection off, so no analytics or crash " +
        "reports are gathered or sent. Messaging stays, so push notifications still work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CM)

    dependsOn(firebaseManifestPatch)
}
