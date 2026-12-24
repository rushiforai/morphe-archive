package semicoloncolonel.mobilestream.patches.hinge.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.hinge.shared.Constants

// Forces the local isSubscriber and isPaidUser checks to return true so
// premium upsells and paywall sheets are not shown. Only concrete methods
// are forced.

private val IsSubscriberFingerprint = Fingerprint(
    name = "isSubscriber",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

private val IsPaidUserFingerprint = Fingerprint(
    name = "isPaidUser",
    returnType = "Z",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val hidePremiumUpsellsPatch = bytecodePatch(
    default = false,
    name = "Hide premium upsells",
    description = "Forces the local isSubscriber and isPaidUser checks to return true so premium upsells are not shown.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        IsSubscriberFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        IsPaidUserFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
