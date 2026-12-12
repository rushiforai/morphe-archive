package semicoloncolonel.mobilestream.patches.theathletic.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.returnUnitSmali
import semicoloncolonel.mobilestream.patches.theathletic.shared.Constants

// The Athletic 13.160.0 renames Google Play's review classes, so the shared
// "Hide rating prompt" has no call to match here. The main screen asks Play
// for the review sheet from one coroutine step, which logs "Attempting to
// solicit app rating" first. That step returns at once.
internal object SolicitRatingFingerprint : Fingerprint(
    strings = listOf("Attempting to solicit app rating"),
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val hideRatingPromptPatch = bytecodePatch(
    name = "Hide rating prompt",
    description = "Stops Google Play's rate-this-app sheet.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        SolicitRatingFingerprint.method.addInstructions(0, returnUnitSmali())
    }
}
