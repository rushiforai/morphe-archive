/*
 * Original patch for this bundle, 2026.
 *
 * The "find the SDK's collection gate structurally" approach is adapted from the Trakt,
 * nzb360 and SnoreLab "Disable tracking" patches in this repository.
 */

package dev.hyzor.patches.sparkle.tracking

import app.morphe.patcher.Fingerprint

/**
 * `i9.d0` — Firebase Crashlytics' `DataCollectionArbiter`, the class every collection decision
 * goes through.
 *
 * The class is R8 output and its package moves between builds (`i9.d0` in 2.4.0 and 2.4.1), so it is
 * located through its own log literal instead of the name. The literal occurs once in the APK
 * and only in this class's `b(Z)` logger.
 *
 * The selected method is `a()Z`, the arbiter's "is collection enabled" gate. 2.4.1's
 * `FirebaseCrashlytics.setCrashlyticsCollectionEnabled` is merged into `f5.a1.h(Z)` and the app
 * calls it both at startup and from the *Send diagnostic information* switch, so the manifest's
 * `firebase_crashlytics_collection_enabled=false` is not enough on its own: turning the switch
 * on writes the SDK preference and overrides the manifest on the next start. Forcing the gate
 * itself to `false` cannot be overridden at runtime.
 */
object CrashlyticsDataCollectionFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        strings = listOf("Crashlytics automatic data collection "),
    ),
    returnType = "Z",
    parameters = emptyList(),
)
