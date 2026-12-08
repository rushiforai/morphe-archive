package app.morphe.patches.pokecardex.plus

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.pokecardex.shared.Constants.COMPATIBILITY_POKECARDEX

@Suppress("unused")
val unlockPlusPatch = patch(
    name = "Unlock Plus",
    description = "Unlocks Pokecardex Plus, including unlimited scans",
) {
    compatibleWith(COMPATIBILITY_POKECARDEX)

    execute {
        // Return EntitlementStatus(isPro = false, isPlus = true,
        // periodType = null, isFromIos = false), the same status the app's
        // own unminified debug build returns. Plus also turns off scan
        // counting and the free scan limit.
        EntitlementStatusFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lcom/application/pokecardex/billing/EntitlementStatus;
                const/4 v1, 0x0
                const/4 v2, 0x1
                const/4 v3, 0x0
                invoke-direct {v0, v1, v2, v3, v1}, Lcom/application/pokecardex/billing/EntitlementStatus;-><init>(ZZLcom/revenuecat/purchases/PeriodType;Z)V
                return-object v0
            """
        )
    }
}
