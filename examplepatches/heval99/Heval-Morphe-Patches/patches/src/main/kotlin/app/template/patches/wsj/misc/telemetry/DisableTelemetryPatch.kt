package app.template.patches.wsj.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_WSJ
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import app.template.patches.shared.requireNoBranchTargetAt

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_WSJ)

    execute {
        // 1. Every analytics/crash reporter behind the consent layer gets granted = false, so it takes
        // the app's own "consent declined" path. The parameter is overwritten inside the reporter rather
        // than at the consent component's call site: Comscore and Permutive pass the same register on to
        // ConsentManager.updateConsentValue, which must keep the user's real answer.
        // Left alone: Airship (push), OpenWeb (comments), Puzzlr, Statsig (feature flags), Braze and
        // Content Cards (in-app messages), the Piano component (it drives the paywall repository), the
        // advertising ID, Amazon TAM, Megaphone and Ozone (ad components).
        consentInitializeFingerprints.forEach { fingerprint ->
            val method = fingerprint.method
            method.requireNoBranchTargetAt(0, "Disable telemetry: forced consent")
            method.addInstructionChecked(0, "const/4 p1, 0x0")
        }

        // 2. Firebase Analytics, Crashlytics, Sessions and Performance read their manifest switches as
        // off. The manifest sets none, so Firebase would collect before the consent answer arrives.
        // Remote Config and Messaging are not touched.
        forceFirebaseManifestSwitches(
            app = "The Wall Street Journal",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
        )
    }
}
