package app.template.patches.monefy.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MONEFY
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_MONEFY)

    execute {
        // 1. Firebase Analytics, Sessions and Performance read as off in the bytecode, as the manifest
        //    switches would set them (no resource re-encode, rule 12). This build has no Crashlytics;
        //    Remote Config, Messaging and the billing / RevenueCat code are not touched.
        forceFirebaseManifestSwitches(
            app = "Monefy",
            analytics = true,
            crashlytics = false,
            sessions = true,
            performance = true,
        )

        // 2. Sentry: SentryAndroid.init is the only entry (SentryInitProvider.onCreate calls it; the
        //    app never does), so the SDK stays uninitialised: static Sentry calls then hit the
        //    no-op hub and the native crash handler (libsentry.so) is never started.
        SentryAndroidInitFingerprint.method.returnEarly()
    }
}
