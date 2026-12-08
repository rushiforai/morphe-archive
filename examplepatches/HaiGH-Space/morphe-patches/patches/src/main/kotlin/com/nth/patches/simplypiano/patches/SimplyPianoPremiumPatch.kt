package com.nth.patches.simplypiano.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.simplypiano.fingerprints.SimplyPianoActiveSubscriptionFingerprint
import com.nth.patches.simplypiano.fingerprints.SimplyPianoPremiumCheckFingerprint
import com.nth.patches.simplypiano.shared.SimplyPianoConstants.COMPATIBILITY_SIMPLY_PIANO

@Suppress("unused")
val simplyPianoPremiumPatch = patch(
    name = "Unlock Simply Piano Premium",
    description = "Unlocks Pro / Premium subscription status, courses, and journey items without requiring an active subscription.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLY_PIANO)

    execute {
        // Force account manager premium check m0.H() to always return true (1)
        SimplyPianoPremiumCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // Force active subscription check m0.D() to always return true (1)
        SimplyPianoActiveSubscriptionFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )
    }
}
