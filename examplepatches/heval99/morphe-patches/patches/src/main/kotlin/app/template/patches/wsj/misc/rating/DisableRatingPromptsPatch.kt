package app.template.patches.wsj.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_WSJ

// The app's only Play In-App Review request is Airship's RateAppActivity (requestReviewFlow, then
// launchReviewFlow or Airship's own rate dialog), started by the Airship rate-app action that a push
// or an in-app message button can carry. The app's own code never asks for a review (the Play KTX
// requestReview coroutine it bundles is never constructed). acceptsArguments decides whether the
// action runs at all.
internal object RateAppActionAcceptsArgumentsFingerprint : Fingerprint(
    definingClass = "Lcom/urbanairship/actions/RateAppAction;",
    name = "acceptsArguments",
    returnType = "Z",
    parameters = listOf("Lcom/urbanairship/actions/ActionArguments;"),
)

/** The rate-app action rejects every situation, so neither the Play sheet nor Airship's dialog opens. */
@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt.",
) {
    compatibleWith(COMPATIBILITY_WSJ)

    execute {
        RateAppActionAcceptsArgumentsFingerprint.method.returnEarly(false)
    }
}
