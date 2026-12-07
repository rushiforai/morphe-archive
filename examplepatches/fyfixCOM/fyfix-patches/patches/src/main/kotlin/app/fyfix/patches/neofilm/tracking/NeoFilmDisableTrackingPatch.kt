package app.fyfix.patches.neofilm.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.fyfix.patches.neofilm.shared.Constants.COMPATIBILITY_NEOFILM

/**
 * NeoFilm bundles Firebase Crashlytics (renamed to `Ly7/...` by the shrinker)
 * and turns crash collection on by itself at start-up, and it reports camera
 * and DataStore failures through a small in-app helper.
 *
 * - `Lu7/c;->b()V` is the Crashlytics "collection enabled" switch: it writes
 *   `firebase_crashlytics_collection_enabled = true` and syncs the setting.
 *   Stubbing it leaves collection off, so no reports or sessions are uploaded.
 * - `La7/c9;->b(...)` / `La7/c9;->c(...)` are the app's own non-fatal error and
 *   event reporting helpers, used by the camera pipeline, `BayerTelemetry` and
 *   the DataStore safety wrapper.
 *
 * Only `void` methods are stubbed (`return-void`), so no patched method can end
 * up with a mismatched return type. Every lookup is guarded by a fingerprint,
 * so a build without these classes is skipped instead of failing.
 */
internal object CrashlyticsCollectionOverrideFingerprint : Fingerprint(
    definingClass = "Lu7/c;",
    name = "b",
    returnType = "V",
    parameters = emptyList(),
)

internal object ReportNonFatalFingerprint : Fingerprint(
    definingClass = "La7/c9;",
    name = "b",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Throwable;"),
)

internal object ReportEventFingerprint : Fingerprint(
    definingClass = "La7/c9;",
    name = "c",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

@Suppress("unused")
val neoFilmDisableTrackingPatch = bytecodePatch(
    name = "NeoFilm Disable Crash Reporting",
    description = "Stops NeoFilm from force-enabling Firebase Crashlytics " +
        "collection and from reporting camera and DataStore failures. SDKs not " +
        "bundled in the app are skipped safely.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NEOFILM)

    execute {
        CrashlyticsCollectionOverrideFingerprint.method.returnEarly()

        ReportNonFatalFingerprint.method.returnEarly()

        ReportEventFingerprint.method.returnEarly()
    }
}
