package app.template.patches.smartwod.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_SMARTWOD
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_SMARTWOD)

    execute {
        // 1. React Native Firebase (analytics and crashlytics modules) sits on the native Firebase
        //    SDKs, so switching those off covers both the native and the JS callers: every
        //    logEvent / setUserProperty / crashlytics().log / recordError call still resolves its
        //    promise, the SDK just drops the data. Firebase Analytics (and the ad ID), Crashlytics
        //    and Sessions read as off, as the manifest switches would set them but in the bytecode
        //    (no resource re-encode, rule 12). Firebase Performance is not bundled. RevenueCat is
        //    the billing path and is left alone.
        forceFirebaseManifestSwitches(
            app = "SmartWOD Timer",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 2. With collection off, JS crashlytics().log / recordError still queue reports on disk;
        //    sendUnsentReports() is the explicit upload path, so it returns at once (void, no promise).
        RnCrashlyticsSendUnsentReportsFingerprint.method.returnEarly()
    }
}
