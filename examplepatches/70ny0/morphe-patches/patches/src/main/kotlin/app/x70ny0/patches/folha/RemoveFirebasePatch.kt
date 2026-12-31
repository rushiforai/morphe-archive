package app.x70ny0.patches.folha

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.manifestPatch

private const val COMPONENTS = "com.google.firebase.components:com.google.firebase"

// Firebase ships Analytics, Crashlytics, Messaging, Remote Config, Installations, Sessions and
// DataTransport. This patch removes the Analytics connector, the Sessions registrar and its
// service, and the three Measurement components, and turns Firebase Analytics and Crashlytics
// collection off through manifest flags. firebase_analytics_collection_deactivated makes
// FirebaseAnalytics ignore every logEvent the app's AnalyticsHelper still calls, so the Analytics
// registrar is left in place and nothing crashes looking it up. Crashlytics also stays registered
// so its startup component lookup succeeds, but collects nothing. Messaging, Installations and
// Remote Config stay, so FCM push and Remote Config keep working. Remote Config loses only its
// Analytics-based personalization, which the app does not need to read config values.
private val firebaseManifestPatch = manifestPatch(
    remove = setOf(
        "$COMPONENTS.analytics.connector.internal.AnalyticsConnectorRegistrar",
        "$COMPONENTS.sessions.FirebaseSessionsRegistrar",
        "com.google.firebase.sessions.SessionLifecycleService",
        "com.google.android.gms.measurement.AppMeasurementReceiver",
        "com.google.android.gms.measurement.AppMeasurementService",
        "com.google.android.gms.measurement.AppMeasurementJobService",
    ),
    addMetaData = mapOf(
        "firebase_analytics_collection_enabled" to false,
        "firebase_analytics_collection_deactivated" to true,
        "firebase_crashlytics_collection_enabled" to false,
        "google_analytics_adid_collection_enabled" to false,
        "google_analytics_ssaid_collection_enabled" to false,
    ),
)

@Suppress("unused")
val removeFirebasePatch = patch(
    name = "Remove Firebase and analytics",
    description = "Removes the Firebase Analytics connector, Measurement and Sessions components " +
        "and turns Firebase Analytics and Crashlytics collection off, so no analytics or crash " +
        "data is gathered or sent. Messaging, Installations and Remote Config stay, so push " +
        "notifications and Remote Config keep working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOLHA)

    dependsOn(firebaseManifestPatch)
}
