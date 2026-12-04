package app.chesscoach.patches

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val unlockSubscriptionPatch = bytecodePatch(
    name = "Unlock subscription",
    description = "Forces active subscription status and bypasses the proprietary signature check.",
) {
    compatibleWith(
        Compatibility(
            name = "Learn Chess with Dr. Wolf",
            packageName = "com.chess.chesscoach",
        )
    )

    execute {
        // 1. SubscriptionState.isSubscribed() & getHasProprietarySignature()
        mutableClassDefBy("Lcom/chess/chesscoach/SubscriptionState;").methods.apply {
            first { it.name == "isSubscribed" }.returnEarly(true)
            first { it.name == "getHasProprietarySignature" }.returnEarly(true)
        }

        // 2. SubscriptionStateCached.isReallySubscribed()
        mutableClassDefBy("Lcom/chess/chesscoach/purchases/SubscriptionStateCached;").methods
            .first { it.name == "isReallySubscribed" }
            .returnEarly(true)

        // 3. CoachEngine$SubscriptionStatus.isSubscribed()
        mutableClassDefBy("Lcom/chess/chesscoach/CoachEngine\$SubscriptionStatus;").methods
            .first { it.name == "isSubscribed" }
            .returnEarly(true)
    }
}
