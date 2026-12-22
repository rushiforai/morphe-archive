package app.sigstick.patches.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.sigstick.patches.shared.Constants.COMPATIBILITY_SIGSTICK
import app.sigstick.patches.shared.resource.androidManifest
import app.sigstick.patches.shared.resource.metaData
import app.sigstick.patches.shared.resource.removeReceiver
import app.sigstick.patches.shared.resource.removeService
import app.sigstick.patches.shared.resource.removeUsesPermission

// ── What SigStick reports (5.25.0, unchanged in 5.28.1) ──────────────────────
//
// Firebase Auth (anonymous account), Remote Config and Messaging are real
// app dependencies, so ComponentDiscoveryService and the shared registrars stay. Crashlytics
// also stays registered: the app calls `FirebaseCrashlytics.getInstance()` in 10 places and
// its registrar requires Sessions, so removing either would crash at startup. Instead:
//   - Analytics: every app call site goes through `FirebaseAnalytics.logEvent`; stubbing it
//     covers both the Kotlin UI and the Flutter editor, and the
//     manifest flags plus the AppMeasurement receivers/services stop the SDK on its own.
//   - Crashlytics: the manifest ships `firebase_crashlytics_collection_enabled=true` and the
//     Flutter plugin can re-enable it at runtime, so the flag goes false and
//     `setCrashlyticsCollectionEnabled` is forced false (null = "use the manifest" = false).
//   - Sessions, In-App Messaging, FCM delivery metrics: their manifest kill switches.
//   - Advertising ID / AdServices attribution permissions are dropped.

// 5.28.1 is R8-shrunk: setUserId / setUserProperty / setDefaultEventParameters and the
// `(Z)` Crashlytics overload are gone (nothing called them), leaving one method each.

/**
 * `FirebaseAnalytics.logEvent(String, Bundle)` — R8 kept the class name but renamed it to
 * `a(Bundle, String)V`; it is the only caller of `zzfb.zzh`, so all 109 app call sites pass
 * through it.
 */
private object LogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
)

/**
 * `FirebaseCrashlytics.setCrashlyticsCollectionEnabled(Boolean)` (R8: `mh/c.b`), called by the
 * Flutter Crashlytics plugin. The only `(Boolean)V` method that writes the
 * `firebase_crashlytics_collection_enabled` pref.
 */
private object SetCrashlyticsCollectionEnabledFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
    strings = listOf("firebase_crashlytics_collection_enabled"),
)

private val disableTelemetryManifestPatch = resourcePatch {
    execute {
        androidManifest {
            metaData(
                "firebase_analytics_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false",
                "google_analytics_ssaid_collection_enabled" to "false",
                "google_analytics_default_allow_ad_personalization_signals" to "false",
                "firebase_crashlytics_collection_enabled" to "false",
                "firebase_sessions_enabled" to "false",
                "firebase_inapp_messaging_auto_data_collection_enabled" to "false",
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
val disableAllTelemetryPatch = bytecodePatch(
    name = "Disable All Telemetry",
    description = "Blocks Firebase / Google Analytics events, Crashlytics, Sessions, In-App " +
        "Messaging and FCM delivery metrics, and removes the Advertising ID and AdServices " +
        "attribution permissions. Sign-in, Remote Config and push keep working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SIGSTICK)

    dependsOn(disableTelemetryManifestPatch)

    execute {
        LogEventFingerprint.method.addInstruction(0, "return-void")
        SetCrashlyticsCollectionEnabledFingerprint.method.addInstruction(0, "const/4 p1, 0x0")
    }
}
