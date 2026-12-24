package semicoloncolonel.mobilestream.patches.paramount.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.paramount.shared.Constants

// Forces the local isSubscribed check to return true so premium upsells and
// limited-access redirects are not shown. Only concrete methods are forced.

private val IsSubscribedFingerprint = Fingerprint(
    name = "isSubscribed",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val hidePremiumUpsellsPatch = bytecodePatch(
    default = false,
    name = "Hide premium upsells",
    description = "Forces the local isSubscribed check to return true so premium upsells are not shown.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        IsSubscribedFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
