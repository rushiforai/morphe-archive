package semicoloncolonel.mobilestream.patches.nytimes.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.nytimes.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Experimental. The app decides local access from booleans on the shared
// NYT entitlement object (NYTEntitlement / NYTEntitlementDetail). Every
// isEntitledForNews check reads that field. Rewriting the getter to return
// true makes the local lock state pass.
//
// The meter service (MeterServiceApi / MeterServiceResponse) is a separate
// system that still counts free page views. Forcing the entitlement does not
// reset the meter, and the server may still withhold the full article body.
// Marked experimental until confirmed on a device.
// ─────────────────────────────────────────────────────────────────────────────

internal object IsEntitledForNewsFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/android/subauth/core/auth/network/response/NYTEntitlement;",
    name = "isEntitledForNews",
    returnType = "Z",
    parameters = emptyList(),
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces the local isEntitledForNews check to " +
        "return true. The meter still counts free page views, and the server " +
        "may still withhold the full article body.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        IsEntitledForNewsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
