package app.aapam.patches.zee5.analytics

import app.aapam.patches.zee5.shared.AnalyticsTrackEventFingerprint
import app.aapam.patches.zee5.shared.CleverTapInitFingerprint
import app.aapam.patches.zee5.shared.Constants
import app.aapam.patches.zee5.shared.FirebaseInitFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Disables third-party analytics (CleverTap, Firebase, " +
        "Mixpanel, and videoanalytics) by short-circuiting central event " +
        "dispatch and preventing CleverTap and Firebase Analytics SDKs from " +
        "initializing. No tracking data or advertising ID (GAID) is sent.",
) {
    compatibleWith(Constants.COMPATIBILITY_ZEE5_TV)

    execute {
        // Short-circuit central analytics dispatch.
        AnalyticsTrackEventFingerprint.method.returnEarly()

        // Prevent CleverTap SDK initialization.
        CleverTapInitFingerprint.method.returnEarly()

        // Prevent Firebase Analytics initialization while keeping the super
        // constructor call intact so the ART verifier accepts the constructor.
        // findInstructionIndicesReversedOrThrow returns descending order, so
        // last() is the first <init> call (super.<init>()).
        val firebaseInit = FirebaseInitFingerprint.method
        val superCallIndex = firebaseInit
            .findInstructionIndicesReversedOrThrow(methodCall(name = "<init>"))
            .last()
        firebaseInit.addInstructions(superCallIndex + 1, "return-void\n")
    }
}
