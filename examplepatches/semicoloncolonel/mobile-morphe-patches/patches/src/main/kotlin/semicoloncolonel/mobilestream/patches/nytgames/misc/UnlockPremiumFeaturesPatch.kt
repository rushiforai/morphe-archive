package semicoloncolonel.mobilestream.patches.nytgames.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.nytgames.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Experimental. GameAvailabilityCalculator decides AVAILABLE vs LOCKED by
// calling EntitlementStatus.b(). That returns a field on the subscribed
// variants and false on the others. Companion.a(ZZZ) is the single place
// that builds the status, so rewriting it to always emit
// RegisteredSubscribed(true) makes every local lock check pass.
//
// Whether the puzzle grids themselves come down still depends on the server.
// Marked experimental until that is confirmed on a device.
// ─────────────────────────────────────────────────────────────────────────────

internal object BuildEntitlementStatusFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/games/integrations/subauth/EntitlementStatus\$Companion;",
    name = "a",
    returnType = "Lcom/nytimes/games/integrations/subauth/EntitlementStatus;",
    parameters = listOf("Z", "Z", "Z"),
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces the local entitlement status to " +
        "subscribed so puzzle lock states resolve to available. Puzzle " +
        "content may still be withheld by the server.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        BuildEntitlementStatusFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                new-instance v1, Lcom/nytimes/games/integrations/subauth/EntitlementStatus${'$'}RegisteredSubscribed;
                invoke-direct {v1, v0}, Lcom/nytimes/games/integrations/subauth/EntitlementStatus${'$'}RegisteredSubscribed;-><init>(Z)V
                return-object v1
            """,
        )
    }
}
