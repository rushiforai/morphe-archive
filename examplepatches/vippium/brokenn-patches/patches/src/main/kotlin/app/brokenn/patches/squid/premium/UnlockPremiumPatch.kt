package app.brokenn.patches.squid.premium

import app.brokenn.patches.squid.shared.Constants.COMPATIBILITY_SQUID
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all features locked behind the subscription paywall.",
) {
    compatibleWith(COMPATIBILITY_SQUID)

    execute {
        PurchaseLookupFingerprint.method.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)
    }
}
