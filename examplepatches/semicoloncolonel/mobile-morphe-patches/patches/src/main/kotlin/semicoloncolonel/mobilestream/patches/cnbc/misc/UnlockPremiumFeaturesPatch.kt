package semicoloncolonel.mobilestream.patches.cnbc.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.cnbc.shared.Constants

// Experimental. Forces the local CNBC Plus / pro checks to return true,
// and forces content lock flags so a full body that is already on-device
// is not hidden behind a local paywall.
// Server-side withholding of the body still cannot be bypassed.
//
// Only concrete methods are forced. Abstract / interface methods are skipped.
// No version targets.

private val IsProUserFingerprint = Fingerprint(
    name = "isProUser",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val HasPlusAccessFingerprint = Fingerprint(
    name = "hasPlusAccess",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val IsLockedContentFingerprint = Fingerprint(
    name = "isLockedContent",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val IsPremiumContentFingerprint = Fingerprint(
    name = "isPremiumContent",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val unlockPremiumFeaturesPatch = bytecodePatch(
    default = false,
    name = "Unlock premium features",
    description = "Experimental. Forces local pro / plus checks to true and " +
        "content lock flags so a full body already on-device is not hidden. " +
        "Server-side withholding still applies.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        IsProUserFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        HasPlusAccessFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        // Force locked content to unlocked.
        IsLockedContentFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        // Force premium content flag true so the UI treats it as available.
        IsPremiumContentFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
