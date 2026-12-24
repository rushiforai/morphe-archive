package app.x70ny0.patches.publico

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.BOOLEAN
import app.x70ny0.patches.shared.PROMISE
import app.x70ny0.patches.shared.READABLE_MAP
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.method
import app.x70ny0.patches.shared.noOp
import app.x70ny0.patches.shared.resolveNull
import app.x70ny0.patches.shared.returnFalse

private const val ANALYTICS_MODULE = "Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;"
private const val CRASHLYTICS_MODULE = "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsModule;"
private const val CRASHLYTICS_PROVIDER =
    "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsInitProvider;"
private const val MESSAGING_MODULE = "Lio/invertase/firebase/messaging/ReactNativeFirebaseMessagingModule;"

private const val COMPONENTS = "com.google.firebase.components:com.google.firebase"

// Every Firebase registrar in the manifest that is not needed by the React Native Firebase app,
// plus the measurement, messaging, sessions and DataTransport components and their collection
// flags. The React Native Firebase app registrar and the common registrars stay.
private val firebaseManifestPatch = manifestPatch(
    remove = setOf(
        "android.permission.ACCESS_ADSERVICES_AD_ID",
        "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
        "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        "com.google.android.gms.permission.AD_ID",
        "$COMPONENTS.abt.component.AbtRegistrar",
        "$COMPONENTS.analytics.connector.internal.AnalyticsConnectorRegistrar",
        "$COMPONENTS.crashlytics.CrashlyticsRegistrar",
        "$COMPONENTS.crashlytics.FirebaseCrashlyticsKtxRegistrar",
        "$COMPONENTS.crashlytics.ndk.CrashlyticsNdkRegistrar",
        "$COMPONENTS.datatransport.TransportRegistrar",
        "$COMPONENTS.inappmessaging.display.FirebaseInAppMessagingDisplayKtxRegistrar",
        "$COMPONENTS.inappmessaging.display.FirebaseInAppMessagingDisplayRegistrar",
        "$COMPONENTS.inappmessaging.FirebaseInAppMessagingKtxRegistrar",
        "$COMPONENTS.inappmessaging.FirebaseInAppMessagingRegistrar",
        "$COMPONENTS.installations.FirebaseInstallationsKtxRegistrar",
        "$COMPONENTS.installations.FirebaseInstallationsRegistrar",
        "$COMPONENTS.messaging.FirebaseMessagingKtxRegistrar",
        "$COMPONENTS.messaging.FirebaseMessagingRegistrar",
        "$COMPONENTS.sessions.FirebaseSessionsRegistrar",
        "com.google.android.gms.measurement.AppMeasurementReceiver",
        "com.google.android.gms.measurement.AppMeasurementService",
        "com.google.android.gms.measurement.AppMeasurementJobService",
        "com.google.firebase.messaging.FirebaseMessagingService",
        "com.google.firebase.iid.FirebaseInstanceIdReceiver",
        "com.google.firebase.messaging.default_notification_channel_id",
        "com.google.firebase.messaging.default_notification_color",
        "com.google.firebase.messaging.default_notification_icon",
        "com.google.firebase.sessions.SessionLifecycleService",
        "io.invertase.firebase.crashlytics.ReactNativeFirebaseCrashlyticsInitProvider",
        "io.invertase.firebase.messaging.ReactNativeFirebaseMessagingHeadlessService",
        "io.invertase.firebase.messaging.ReactNativeFirebaseMessagingReceiver",
        "io.invertase.firebase.messaging.ReactNativeFirebaseMessagingService",
        "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
        "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
        "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
        "google_analytics_default_allow_analytics_storage",
        "google_analytics_default_allow_ad_storage",
        "google_analytics_default_allow_ad_user_data",
        "google_analytics_default_allow_ad_personalization_signals",
        "firebase_analytics_collection_enabled",
        "firebase_analytics_collection_deactivated",
        "firebase_crashlytics_collection_enabled",
        "firebase_messaging_auto_init_enabled",
        "firebase_messaging_notification_delegation_enabled",
        "google_analytics_adid_collection_enabled",
        "google_analytics_ssaid_collection_enabled",
        "google_analytics_automatic_screen_reporting_enabled",
        "in_app_messaging_auto_collection_enabled",
        "app_data_collection_default_enabled",
    ),
)

@Suppress("unused")
val removeFirebasePatch = patch(
    name = "Remove Firebase and analytics",
    description = "Neutralises Firebase Analytics, Crashlytics, Messaging, In-App Messaging, " +
        "Sessions and DataTransport, so no analytics, crash reports or push tokens are collected " +
        "or sent.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PUBLICO)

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

        // Crashlytics: Never initialised.
        returnFalse(CRASHLYTICS_PROVIDER, "onCreate")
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

        // Messaging: No push token is ever handed out, every call resolves with null.
        method(MESSAGING_MODULE, "getConstants", "Ljava/util/Map;").addInstructions(
            0,
            """
                new-instance v0, Ljava/util/HashMap;
                invoke-direct { v0 }, Ljava/util/HashMap;-><init>()V
                return-object v0
            """.trimIndent(),
        )
        resolveNull(MESSAGING_MODULE, "deleteToken", STRING, STRING, PROMISE)
        resolveNull(MESSAGING_MODULE, "getInitialNotification", PROMISE)
        resolveNull(MESSAGING_MODULE, "getToken", STRING, STRING, PROMISE)
        resolveNull(MESSAGING_MODULE, "hasPermission", PROMISE)
        resolveNull(MESSAGING_MODULE, "isNotificationDelegationEnabled", PROMISE)
        resolveNull(MESSAGING_MODULE, "sendMessage", READABLE_MAP, PROMISE)
        resolveNull(MESSAGING_MODULE, "setAutoInitEnabled", BOOLEAN, PROMISE)
        resolveNull(MESSAGING_MODULE, "setDeliveryMetricsExportToBigQuery", BOOLEAN, PROMISE)
        resolveNull(MESSAGING_MODULE, "setNotificationDelegationEnabled", BOOLEAN, PROMISE)
        resolveNull(MESSAGING_MODULE, "subscribeToTopic", STRING, PROMISE)
        resolveNull(MESSAGING_MODULE, "unsubscribeFromTopic", STRING, PROMISE)
    }
}
