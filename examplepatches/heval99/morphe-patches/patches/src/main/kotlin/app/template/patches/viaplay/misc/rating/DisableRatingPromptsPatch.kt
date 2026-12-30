package app.template.patches.viaplay.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VIAPLAY

internal const val VIAPLAY_REVIEW = "requestInAppReview (%s)"

// Asks Google Play for the rating dialog (wgh.b); its two callers, on the start and the product page, get no answer.
internal object RequestReviewFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "L", "L"),
    strings = listOf(VIAPLAY_REVIEW),
)

@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the prompt to rate the app.",
) {
    compatibleWith(COMPATIBILITY_VIAPLAY)

    execute { RequestReviewFingerprint.method.returnEarly() }
}
