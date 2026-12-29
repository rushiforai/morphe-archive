package app.x70ny0.patches.noticiasaominuto

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.noOp

private const val COMPONENTS = "com.google.firebase.components:com.google.firebase"
private const val CRASHLYTICS_TREE = "Lcom/noticiasaominuto/core/log/CrashlyticsReportingTree;"
private const val FIREBASE_SENDER = "Lcom/noticiasaominuto/core/analytics/FirebaseSender;"
private const val EVENT = "Lcom/noticiasaominuto/core/analytics/Event;"
private const val THROWABLE = "Ljava/lang/Throwable;"

// The g and a method names are R8-shrunk, pinned to 2.0.7. The Crashlytics registrar and its
// DataTransport dependency are kept on purpose. CrashlyticsReportingTree.<init> runs at startup
// and looks up the Crashlytics component, throwing "FirebaseCrashlytics component is not
// present" if the registrar is gone, which would crash the app. So Crashlytics stays registered
// but is turned off by the collection flags, and the two app-side producers are no-opped:
// CrashlyticsReportingTree.g (the Timber forwarder) and FirebaseSender.a (the analytics event
// sender). The Analytics connector, Measurement and Sessions components are removed. Messaging
// and Installations stay, so push still works.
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
        "google_analytics_automatic_screen_reporting_enabled" to false,
    ),
)

@Suppress("unused")
val removeFirebasePatch = patch(
    name = "Remove Firebase and analytics",
    description = "Removes the Firebase Analytics connector, Measurement and Sessions " +
        "components, turns Firebase Analytics and Crashlytics collection off and silences " +
        "the app's crash forwarder and analytics event sender, so no analytics or crash data " +
        "is gathered or sent. Messaging and Installations stay, so OneSignal push keeps " +
        "working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOTICIASAOMINUTO)

    dependsOn(firebaseManifestPatch)

    execute {
        // The Timber tree forwards logs and non-fatals to Crashlytics. No-op it so nothing is
        // forwarded, while the tree still constructs because the Crashlytics component is kept.
        noOp(CRASHLYTICS_TREE, "g", "I", STRING, STRING, THROWABLE)

        // The Firebase analytics sender builds a Bundle and calls logEvent. No-op it so no event is
        // ever logged, whichever screen or action triggers it.
        noOp(FIREBASE_SENDER, "a", EVENT)
    }
}
