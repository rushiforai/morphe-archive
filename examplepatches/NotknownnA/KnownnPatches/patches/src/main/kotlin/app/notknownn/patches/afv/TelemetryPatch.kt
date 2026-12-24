package app.notknownn.patches.afv

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.afv.Constants.AFV_VERSION_HINT
import app.notknownn.patches.afv.Constants.COMPATIBILITY_AFV

@Suppress("unused")
val afvTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables Firebase Analytics events and Crashlytics exception reporting.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AFV)

    execute {
        // ul/a: every analytics send path of the app. The constructor only stores the
        // FirebaseAnalytics instance and is left alone; the six event methods become no-ops.
        AnalyticsAdEventFingerprint.returnVoidEarly("ul/a.a")
        AnalyticsActionFingerprint.returnVoidEarly("ul/a.b")
        AnalyticsFileEventFingerprint.returnVoidEarly("ul/a.c")
        AnalyticsScreenEventFingerprint.returnVoidEarly("ul/a.d")
        AnalyticsConsentFingerprint.returnVoidEarly("ul/a.e")
        AnalyticsSessionFingerprint.returnVoidEarly("ul/a.f")

        // ah/d.b(Throwable)V: the Crashlytics recordException bridge. ah/d.a() is the service
        // locator and is left intact so callers keep their normal null-check path.
        CrashReporterRecordFingerprint.returnVoidEarly("ah/d.b")
    }
}

/**
 * Prepends `return-void` to the method resolved by this fingerprint.
 * Every target is a void event/sink method, so its remaining body is pure side effects.
 */
private fun Fingerprint.returnVoidEarly(label: String) {
    val method = methodOrNull
        ?: throw PatchException("Could not find the AFV telemetry method ($label). $AFV_VERSION_HINT")
    method.addInstructions(0, "return-void")
}
