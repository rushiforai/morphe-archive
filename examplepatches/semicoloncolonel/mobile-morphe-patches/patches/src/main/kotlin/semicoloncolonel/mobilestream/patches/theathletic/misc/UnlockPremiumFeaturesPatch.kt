package semicoloncolonel.mobilestream.patches.theathletic.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.theathletic.shared.Constants

// Experimental. Forces local content-access and paywall flags so a body that
// is already on-device is not hidden behind a subscription overlay that blocks
// scrolling.
//
// Forces: hitPaywall/hitSoftPaywall/showPaywall → false, isSubscribed,
// getAllowContentAccess, and isSuppressed → true, and makes onPaywallShown a no-op.
// Only concrete methods are forced. Server-side withholding still applies.

private val HitPaywallFingerprint = Fingerprint(
    name = "hitPaywall",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val HitSoftPaywallFingerprint = Fingerprint(
    name = "hitSoftPaywall",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val ShowPaywallFingerprint = Fingerprint(
    name = "showPaywall",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val IsSubscribedFingerprint = Fingerprint(
    name = "isSubscribed",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val GetAllowContentAccessFingerprint = Fingerprint(
    name = "getAllowContentAccess",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val IsSuppressedFingerprint = Fingerprint(
    name = "isSuppressed",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val OnPaywallShownFingerprint = Fingerprint(
    name = "onPaywallShown",
    returnType = "V",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces local paywall flags false, isSubscribed " +
        "and isSuppressed true, so a downloaded article is not blocked by a subscription overlay.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        HitPaywallFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        HitSoftPaywallFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        ShowPaywallFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        IsSubscribedFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        GetAllowContentAccessFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        IsSuppressedFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        OnPaywallShownFingerprint.methodOrNull?.addInstructions(0, "return-void")
    }
}
