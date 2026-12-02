package com.nth.patches.duolingo.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.duolingo.fingerprints.DuolingoSubscriberLevelFingerprint
import com.nth.patches.duolingo.shared.DuolingoConstants.COMPATIBILITY_DUOLINGO

@Suppress("unused")
val duolingoPremiumPatch = patch(
    name = "Unlock Duolingo Super / Max",
    description = "Unlocks Super or Max premium subscription status and keeps energy full.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)

    execute {
        // Force SubscriberLevel#hasSubscription() to always return true (1)
        DuolingoSubscriberLevelFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
    }
}
