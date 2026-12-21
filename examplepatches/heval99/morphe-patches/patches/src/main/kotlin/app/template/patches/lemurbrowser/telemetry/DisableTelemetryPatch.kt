package app.template.patches.lemurbrowser.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_LEMUR_BROWSER
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

/**
 * 1. The app's analytics gate answers false, as it does before the terms are accepted: Umeng events,
 *    home-tile click/exposure reports and preinstall reports stop, and the Firebase consent sync keeps
 *    Analytics collection off.
 * 2. Umeng never starts (preInit and both init overloads return at once).
 * 3. Firebase Analytics (deactivated, no ad ID), Crashlytics and Sessions read their switches as off.
 * 4. The first-party search and launch beacons return at once. The country lookup, the bootstrap
 *    config, sync and extension installs are untouched.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics, crash reporting and usage beacons.",
) {
    compatibleWith(COMPATIBILITY_LEMUR_BROWSER)

    execute {
        CanCollectAnalyticsFingerprint.method.returnEarly(false)

        UmengPreInitFingerprint.method.returnEarly()
        UmengInitFingerprint.method.returnEarly()
        UmengInitShortFingerprint.method.returnEarly()

        forceFirebaseManifestSwitches(
            app = "Lemur Browser",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        SearchBeaconFingerprint.method.returnEarly()
        LaunchBeaconFingerprint.method.returnEarly()
    }
}
