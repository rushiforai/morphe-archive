package app.x70ny0.patches.expresso

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.BOOLEAN
import app.x70ny0.patches.shared.PROMISE
import app.x70ny0.patches.shared.READABLE_MAP
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.noOp
import app.x70ny0.patches.shared.resolveNull
import app.x70ny0.patches.shared.returnFalse

private const val ANALYTICS_MODULE = "Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;"
private const val CRASHLYTICS_MODULE = "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsModule;"
private const val CRASHLYTICS_PROVIDER =
    "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsInitProvider;"

// ce/d is the Firebase DataTransport job scheduler (obfuscated, pinned to 7.0.4).
private const val TRANSPORT_SCHEDULER = "Lce/d;"
private const val TRANSPORT_CONTEXT = "Lvd/p;"

private const val COMPONENTS = "com.google.firebase.components:com.google.firebase"

// The React Native Firebase app registrar and the common Firebase registrars stay, the remaining
// Firebase wrapper needs them.
private val firebaseManifestPatch = manifestPatch(
    remove = setOf(
        "$COMPONENTS.abt.component.AbtRegistrar",
        "$COMPONENTS.analytics.connector.internal.AnalyticsConnectorRegistrar",
        "$COMPONENTS.crashlytics.CrashlyticsRegistrar",
        "$COMPONENTS.crashlytics.FirebaseCrashlyticsKtxRegistrar",
        "$COMPONENTS.crashlytics.ndk.CrashlyticsNdkRegistrar",
        "$COMPONENTS.datatransport.TransportRegistrar",
        "$COMPONENTS.installations.FirebaseInstallationsKtxRegistrar",
        "$COMPONENTS.installations.FirebaseInstallationsRegistrar",
        "$COMPONENTS.messaging.FirebaseMessagingKtxRegistrar",
        "$COMPONENTS.messaging.FirebaseMessagingRegistrar",
        "$COMPONENTS.remoteconfig.FirebaseRemoteConfigKtxRegistrar",
        "$COMPONENTS.remoteconfig.RemoteConfigRegistrar",
        "$COMPONENTS.sessions.FirebaseSessionsRegistrar",
        "com.google.android.gms.measurement.AppMeasurementReceiver",
        "com.google.android.gms.measurement.AppMeasurementService",
        "com.google.android.gms.measurement.AppMeasurementJobService",
        "com.google.firebase.messaging.FirebaseMessagingService",
        "com.google.firebase.iid.FirebaseInstanceIdReceiver",
        "com.google.firebase.sessions.SessionLifecycleService",
        "io.invertase.firebase.crashlytics.ReactNativeFirebaseCrashlyticsInitProvider",
        "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
        "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
        "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
        "google_analytics_default_allow_analytics_storage",
        "google_analytics_default_allow_ad_storage",
        "google_analytics_default_allow_ad_user_data",
        "google_analytics_default_allow_ad_personalization_signals",
        "firebase_analytics_collection_enabled",
        "firebase_analytics_collection_deactivated",
        "google_analytics_adid_collection_enabled",
        "google_analytics_ssaid_collection_enabled",
        "google_analytics_automatic_screen_reporting_enabled",
        "firebase_crashlytics_collection_enabled",
        "app_data_collection_default_enabled",
    ),
)

@Suppress("unused")
val removeFirebasePatch = patch(
    name = "Remove Firebase and analytics",
    description = "Neutralises Firebase Analytics, Crashlytics, Messaging, Sessions, " +
        "Installations, Remote Config and DataTransport, so no analytics, crash reports or push " +
        "tokens are collected or sent.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EXPRESSO)

    dependsOn(firebaseManifestPatch)

    execute {
        // Analytics: Every call from JavaScript resolves with null and does nothing.
        resolveNull(ANALYTICS_MODULE, "getAppInstanceId", PROMISE)
        resolveNull(ANALYTICS_MODULE, "getSessionId", PROMISE)
        resolveNull(ANALYTICS_MODULE, "logEvent", STRING, READABLE_MAP, PROMISE)
        resolveNull(ANALYTICS_MODULE, "resetAnalyticsData", PROMISE)
        resolveNull(ANALYTICS_MODULE, "setAnalyticsCollectionEnabled", BOOLEAN, PROMISE)
        resolveNull(ANALYTICS_MODULE, "setConsent", READABLE_MAP, PROMISE)
        resolveNull(ANALYTICS_MODULE, "setDefaultEventParameters", READABLE_MAP, PROMISE)
        resolveNull(ANALYTICS_MODULE, "setSessionTimeoutDuration", "D", PROMISE)
        resolveNull(ANALYTICS_MODULE, "setUserId", STRING, PROMISE)
        resolveNull(ANALYTICS_MODULE, "setUserProperties", READABLE_MAP, PROMISE)
        resolveNull(ANALYTICS_MODULE, "setUserProperty", STRING, STRING, PROMISE)

        // Crashlytics: Never initialised, collection always reported as off.
        returnFalse(CRASHLYTICS_PROVIDER, "onCreate")
        returnFalse(CRASHLYTICS_PROVIDER, "a")
        returnFalse(CRASHLYTICS_PROVIDER, "b")
        returnFalse(CRASHLYTICS_PROVIDER, "c")

        resolveNull(CRASHLYTICS_MODULE, "checkForUnsentReports", PROMISE)
        resolveNull(CRASHLYTICS_MODULE, "crashWithStackPromise", READABLE_MAP, PROMISE)
        resolveNull(CRASHLYTICS_MODULE, "didCrashOnPreviousExecution", PROMISE)
        resolveNull(CRASHLYTICS_MODULE, "logPromise", STRING, PROMISE)
        resolveNull(CRASHLYTICS_MODULE, "recordErrorPromise", READABLE_MAP, PROMISE)
        resolveNull(CRASHLYTICS_MODULE, "setAttribute", STRING, STRING, PROMISE)
        resolveNull(CRASHLYTICS_MODULE, "setAttributes", READABLE_MAP, PROMISE)
        resolveNull(CRASHLYTICS_MODULE, "setCrashlyticsCollectionEnabled", BOOLEAN, PROMISE)
        resolveNull(CRASHLYTICS_MODULE, "setUserId", STRING, PROMISE)
        noOp(CRASHLYTICS_MODULE, "crash")
        noOp(CRASHLYTICS_MODULE, "deleteUnsentReports")
        noOp(CRASHLYTICS_MODULE, "log", STRING)
        noOp(CRASHLYTICS_MODULE, "recordError", READABLE_MAP)
        noOp(CRASHLYTICS_MODULE, "sendUnsentReports")

        // DataTransport: Queued telemetry jobs are never scheduled.
        noOp(TRANSPORT_SCHEDULER, "a", TRANSPORT_CONTEXT, "I", "Z")
        noOp(TRANSPORT_SCHEDULER, "b", TRANSPORT_CONTEXT, "I")
    }
}
