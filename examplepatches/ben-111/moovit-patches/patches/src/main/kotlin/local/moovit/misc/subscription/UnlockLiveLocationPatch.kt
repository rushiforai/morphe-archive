package local.moovit.misc.subscription

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import local.moovit.MOOVIT_COMPATIBILITY

@Suppress("unused")
val unlockLiveLocationPatch = patch(
    name = "Unlock live location",
    description = "Forces Moovit's live location subscription package state to active.",
    default = true,
) {
    compatibleWith(MOOVIT_COMPATIBILITY)

    execute {
        VehicleOnMapSubscriptionPackageCalculateStateMethod.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/moovit/app/subscription/premium/packages/SubscriptionPackageState;->ACTIVE:Lcom/moovit/app/subscription/premium/packages/SubscriptionPackageState;
                return-object v0
            """,
        )
    }
}
