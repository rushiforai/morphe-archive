package app.template.patches.fishingpoints.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FISHINGPOINTS

internal const val RATE_ELIGIBLE = "rate eligible"
internal const val REVIEW_FACTORY = "Lcom/google/android/play/core/review/ReviewManagerFactory;"

/** Asks "is a rating due?" after a catch, a saved location or a start, then shows the app's own star dialog or Play's sheet. */
internal object RatingCheckFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroidx/fragment/app/FragmentManager;", "Landroid/app/Activity;"),
    filters = listOf(string(RATE_ELIGIBLE)),
)

/** Opens Play's rating sheet. The main screen also calls it directly, some time after the star dialog. */
internal object PlayReviewFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Z"),
    filters = listOf(methodCall(definingClass = REVIEW_FACTORY, name = "create")),
)

// 2026-12-26, 4.8.3: both are in one class. "Rate" in About and in the side menu are the user's own taps and stay.
@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the prompts to rate the app.",
) {
    compatibleWith(COMPATIBILITY_FISHINGPOINTS)

    execute {
        if (RatingCheckFingerprint.classDef.type != PlayReviewFingerprint.classDef.type) {
            throw PatchException("Disable rating prompts: the check and the Play sheet are no longer in one class")
        }
        RatingCheckFingerprint.method.returnEarly()
        PlayReviewFingerprint.method.returnEarly()
    }
}
