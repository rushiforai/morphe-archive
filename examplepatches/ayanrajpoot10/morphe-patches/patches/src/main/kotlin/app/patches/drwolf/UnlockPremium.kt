package app.patches.drwolf

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private fun unlockPremium() {
    SubscriptionIsSubscribed.match().method.returnEarly(true)
    SubscriptionHasProprietarySignature.match().method.returnEarly(true)
}

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks premium coaching and lessons, and removes subscription prompts.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)
    execute { unlockPremium() }
}
