package app.template.patches.tv2play.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_TV2PLAY

// InAppReviewHelper.requestReview(Activity) (kept name) is the app's only Play In-App Review entry:
// MainActivity.showRatingDialog() calls it when the rating use case asks for a prompt, and it
// requests the review flow and launches it when the task completes. There is no app-side dialog.
internal object InAppReviewRequestFingerprint : Fingerprint(
    definingClass = "Ldk/tv2/tv2play/utils/review/InAppReviewHelper;",
    name = "requestReview",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/google/android/play/core/review/ReviewManager;", name = "requestReviewFlow"),
    ),
)

/**
 * requestReview returns at once, so the Play review flow is never requested and no completion
 * listener is left pending. The in-app update prompt is not touched.
 */
@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt.",
) {
    compatibleWith(COMPATIBILITY_TV2PLAY)

    execute {
        InAppReviewRequestFingerprint.method.returnEarly()
    }
}
