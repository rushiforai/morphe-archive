package app.template.patches.lwpplus.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_LWPPLUS
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting. The ad SDK's own tracking stops with Disable ads.",
) {
    compatibleWith(COMPATIBILITY_LWPPLUS)

    execute {
        // Firebase Analytics (and the ad ID), Crashlytics and Sessions read as off, as the manifest
        // switches would set them but in the bytecode (no resource re-encode, rule 12). The build has
        // no Firebase Performance. The app's own analytics wrapper is not patched (its log text is
        // shared with other wrappers, so it has no unique anchor); its events end in Firebase
        // Analytics, which is off. The signing-certificate check that gates extra crash data is left
        // alone (Crashlytics no longer sends reports). AppMetrica arrives inside the Yandex ads SDK;
        // Disable ads stops that SDK's startup provider.
        forceFirebaseManifestSwitches(
            app = "LWP+",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )
    }
}
