package app.template.patches.futbin.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FUTBIN
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_FUTBIN)

    execute {
        // 1. Firebase Analytics (deactivated, no ad ID) and Crashlytics (no automatic collection) read
        // their manifest switches as off, in the bytecode (no resource re-encode, rule 12). The app turns
        // Analytics collection on after the OneTrust answer ("OneTrust -> setupCrashlytics()"), but the
        // deactivated flag wins over that call. Sessions and Performance are not bundled.
        forceFirebaseManifestSwitches(
            app = "Futbin",
            analytics = true,
            crashlytics = true,
            sessions = false,
            performance = false,
        )

        // 2. comScore: the app's starter returns before it configures and starts the SDK. The SDK itself
        // is not touched. OneSignal (price alerts and push) is left alone.
        ComScoreStartFingerprint.method.returnEarly()
    }
}
