package app.fyfix.patches.hidive.telemetry

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.fyfix.patches.hidive.shared.Fingerprints.AppsFlyerStartSdkFingerprint
import app.fyfix.patches.hidive.shared.Fingerprints.MParticleInitFingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Stops the two native analytics and attribution SDKs that HIDIVE starts
 * itself. Both entry points are in app or React Native bridge code, so the
 * JavaScript side still gets its callbacks and nothing waits on a result.
 */
@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics & tracking",
    description = "Stops mParticle and AppsFlyer from starting, so sessions, installs and " +
        "in-app events are no longer reported. Firebase and Google Analytics are covered by " +
        "the 'Disable data collection' patch, and trackers that run inside the app's " +
        "JavaScript bundle are not covered.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        // mParticle: the app calls MParticleIntegration.initMParticle from onCreate.
        MParticleInitFingerprint.method.returnEarly()

        // AppsFlyer: without start() no session or install event is ever sent.
        AppsFlyerStartSdkFingerprint.method.returnEarly()
    }
}
