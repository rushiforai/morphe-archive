package local.moovit.misc.subscription

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import local.moovit.MOOVIT_COMPATIBILITY

@Suppress("unused")
val unlockAdFreePatch = patch(
    name = "Unlock ad-free",
    description = "Forces Moovit's ad-free subscription package state to active.",
    default = true,
) {
    compatibleWith(MOOVIT_COMPATIBILITY)

    execute {
        AdFreeSubscriptionPackageCalculateStateMethod.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/moovit/app/subscription/premium/packages/SubscriptionPackageState;->ACTIVE:Lcom/moovit/app/subscription/premium/packages/SubscriptionPackageState;
                return-object v0
            """,
        )
    }
}
