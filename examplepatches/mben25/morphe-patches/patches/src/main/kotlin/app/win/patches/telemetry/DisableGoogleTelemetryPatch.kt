package app.win.patches.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.win.patches.shared.Constants.COMPATIBILITY_WIN
import app.win.patches.shared.resource.androidManifest
import app.win.patches.shared.resource.metaData
import app.win.patches.shared.resource.removeReceiver
import app.win.patches.shared.resource.removeService
import app.win.patches.shared.resource.removeUsesPermission

// ── Google / Firebase in WIN 3.2.1 ───────────────────────────────────────────
//
// Messaging (push), Remote Config (feature flags, incl. the Smartlook switch) and Installations
// are real dependencies, so ComponentDiscoveryService and its registrars stay. Instead:
//   - Analytics: every event goes through `Analytics.Companion.log*` → `FirebaseAnalytics.logEvent`
//     (10 call sites). logEvent is stubbed; the manifest flags stop the SDK's own automatic
//     events and the AppMeasurement receiver/services are dropped.
//   - Crashlytics: AndroidApplication.onCreate calls `setCrashlyticsCollectionEnabled(true)`,
//     overriding the manifest `false`, so both overloads are forced off.
//   - Performance, Sessions, FCM delivery metrics: their manifest kill switches. The Sessions
//     service stays declared (it is bound by the SDK; removing it risks a startup crash).
//   - Advertising ID / AdServices attribution permissions are dropped.

private const val CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"

private object LogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

private object SetCrashlyticsEnabledFingerprint : Fingerprint(
    definingClass = CRASHLYTICS,
    name = "setCrashlyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

private object SetCrashlyticsEnabledBoxedFingerprint : Fingerprint(
    definingClass = CRASHLYTICS,
    name = "setCrashlyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
)

private val disableGoogleTelemetryManifestPatch = resourcePatch {
    execute {
        androidManifest {
            metaData(
                "firebase_analytics_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false",
                "google_analytics_ssaid_collection_enabled" to "false",
                "google_analytics_default_allow_ad_personalization_signals" to "false",
                "firebase_crashlytics_collection_enabled" to "false",
                "firebase_performance_collection_deactivated" to "true",
                "firebase_sessions_enabled" to "false",
                "delivery_metrics_exported_to_big_query_enabled" to "false",
            )
            removeReceiver("""com\.google\.android\.gms\.measurement\..+Receiver""")
            removeService("""com\.google\.android\.gms\.measurement\..+Service""")
            removeUsesPermission(
                """com\.google\.android\.gms\.permission\.AD_ID""",
                """android\.permission\.ACCESS_ADSERVICES_.+""",
            )
        }
    }
}

@Suppress("unused")
val disableGoogleTelemetryPatch = bytecodePatch(
    name = "Disable Google Telemetry",
    description = "Blocks Firebase / Google Analytics events, Crashlytics, Performance Monitoring, " +
        "Sessions and FCM delivery metrics, and removes the Advertising ID and AdServices " +
        "attribution permissions. Push notifications and Remote Config keep working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WIN)

    dependsOn(disableGoogleTelemetryManifestPatch)

    execute {
        LogEventFingerprint.method.addInstruction(0, "return-void")
        SetCrashlyticsEnabledFingerprint.method.addInstruction(0, "const/4 p1, 0x0")
        // null = "use the manifest value", which is now false.
        SetCrashlyticsEnabledBoxedFingerprint.method.addInstruction(0, "const/4 p1, 0x0")
    }
}
