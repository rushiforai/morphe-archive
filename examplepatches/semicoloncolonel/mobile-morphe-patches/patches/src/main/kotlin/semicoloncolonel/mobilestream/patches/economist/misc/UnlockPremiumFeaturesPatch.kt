package semicoloncolonel.mobilestream.patches.economist.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.economist.shared.Constants

// Experimental. Forces local isPremium and isSubscribed checks to return true.
// Only concrete methods are forced. Server-side withholding still applies.

private val IsPremiumFingerprint = Fingerprint(
    name = "isPremium",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val IsSubscribedFingerprint = Fingerprint(
    name = "isSubscribed",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces local isPremium and isSubscribed checks " +
        "to return true. Server-side content may still be withheld.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        IsPremiumFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        IsSubscribedFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
