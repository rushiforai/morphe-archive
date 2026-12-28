package app.x70ny0.patches.observador

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.PROMISE
import app.x70ny0.patches.shared.READABLE_MAP
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.noOp
import app.x70ny0.patches.shared.resolveNull

private const val ANALYTICS = "Lio/invertase/firebase/analytics/NativeRNFBTurboAnalytics;"
private const val CRASHLYTICS = "Lio/invertase/firebase/crashlytics/NativeRNFBTurboCrashlytics;"

private const val COMPONENTS = "com.google.firebase.components:com.google.firebase"

// Firebase Messaging, Installations, the Firebase app registrar and the common registrar stay, the
// app uses push and the remaining Firebase wrapper needs them. Analytics, Crashlytics, Sessions,
// Measurement and DataTransport are removed.
private val firebaseManifestPatch = manifestPatch(
    remove = setOf(
        "$COMPONENTS.analytics.connector.internal.AnalyticsConnectorRegistrar",
        "$COMPONENTS.crashlytics.CrashlyticsRegistrar",
        "$COMPONENTS.crashlytics.FirebaseCrashlyticsKtxRegistrar",
        "$COMPONENTS.crashlytics.ndk.CrashlyticsNdkRegistrar",
        "$COMPONENTS.datatransport.TransportRegistrar",
        "$COMPONENTS.sessions.FirebaseSessionsRegistrar",
        "com.google.android.gms.measurement.AppMeasurementJobService",
        "com.google.android.gms.measurement.AppMeasurementReceiver",
        "com.google.android.gms.measurement.AppMeasurementService",
        "com.google.firebase.sessions.SessionLifecycleService",
        "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
        "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
        "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
        "backend:com.google.android.datatransport.cct.CctBackendFactory",
        "firebase_analytics_collection_enabled",
        "firebase_analytics_collection_deactivated",
        "firebase_crashlytics_collection_enabled",
        "google_analytics_adid_collection_enabled",
        "google_analytics_ssaid_collection_enabled",
        "google_analytics_automatic_screen_reporting_enabled",
        "google_analytics_default_allow_analytics_storage",
        "google_analytics_default_allow_ad_storage",
        "google_analytics_default_allow_ad_user_data",
        "google_analytics_default_allow_ad_personalization_signals",
        "app_data_collection_default_enabled",
        "delivery_metrics_exported_to_big_query_enabled",
    ),
    addMetaData = mapOf(
        "firebase_analytics_collection_enabled" to false,
        "firebase_analytics_collection_deactivated" to true,
        "firebase_crashlytics_collection_enabled" to false,
    ),
)

@Suppress("unused")
val removeFirebasePatch = patch(
    name = "Remove Firebase and analytics",
    description = "Neutralises Firebase Analytics, Crashlytics, Sessions, Measurement and " +
        "DataTransport, so no analytics or crash reports are collected or sent. Messaging stays " +
        "so push keeps working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OBSERVADOR)

    dependsOn(firebaseManifestPatch)

    execute {
        // Analytics: Every call from JavaScript resolves with null and does nothing.
        resolveNull(ANALYTICS, "getAppInstanceId", PROMISE)
        resolveNull(ANALYTICS, "getSessionId", PROMISE)
        resolveNull(ANALYTICS, "initiateOnDeviceConversionMeasurementWithEmailAddress", STRING, PROMISE)
        resolveNull(ANALYTICS, "initiateOnDeviceConversionMeasurementWithHashedEmailAddress", STRING, PROMISE)
        resolveNull(ANALYTICS, "initiateOnDeviceConversionMeasurementWithHashedPhoneNumber", STRING, PROMISE)
        resolveNull(ANALYTICS, "initiateOnDeviceConversionMeasurementWithPhoneNumber", STRING, PROMISE)
        resolveNull(ANALYTICS, "logEvent", STRING, READABLE_MAP, PROMISE)
        resolveNull(ANALYTICS, "logTransaction", STRING, PROMISE)
        resolveNull(ANALYTICS, "resetAnalyticsData", PROMISE)
        resolveNull(ANALYTICS, "setAnalyticsCollectionEnabled", "Z", PROMISE)
        resolveNull(ANALYTICS, "setConsent", READABLE_MAP, PROMISE)
        resolveNull(ANALYTICS, "setDefaultEventParameters", READABLE_MAP, PROMISE)
        resolveNull(ANALYTICS, "setSessionTimeoutDuration", "D", PROMISE)
        resolveNull(ANALYTICS, "setUserId", STRING, PROMISE)
        resolveNull(ANALYTICS, "setUserProperties", READABLE_MAP, PROMISE)
        resolveNull(ANALYTICS, "setUserProperty", STRING, STRING, PROMISE)

        // Crashlytics: Nothing is recorded or sent, collection always reported as off.
        resolveNull(CRASHLYTICS, "checkForUnsentReports", PROMISE)
        resolveNull(CRASHLYTICS, "crashWithStackPromise", READABLE_MAP, PROMISE)
        resolveNull(CRASHLYTICS, "deleteUnsentReports", PROMISE)
        resolveNull(CRASHLYTICS, "didCrashOnPreviousExecution", PROMISE)
        resolveNull(CRASHLYTICS, "logPromise", STRING, PROMISE)
        resolveNull(CRASHLYTICS, "recordErrorPromise", READABLE_MAP, PROMISE)
        resolveNull(CRASHLYTICS, "setAttribute", STRING, STRING, PROMISE)
        resolveNull(CRASHLYTICS, "setAttributes", READABLE_MAP, PROMISE)
        resolveNull(CRASHLYTICS, "setCrashlyticsCollectionEnabled", "Z", PROMISE)
        resolveNull(CRASHLYTICS, "setUserId", STRING, PROMISE)
        noOp(CRASHLYTICS, "crash")
        noOp(CRASHLYTICS, "log", STRING)
        noOp(CRASHLYTICS, "recordError", READABLE_MAP)
        noOp(CRASHLYTICS, "sendUnsentReports")
    }
}
