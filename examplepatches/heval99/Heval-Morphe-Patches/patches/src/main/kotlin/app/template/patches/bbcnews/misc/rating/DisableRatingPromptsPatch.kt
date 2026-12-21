package app.template.patches.bbcnews.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BBCNEWS

// The React Native module AppRatingManager (its name is fixed by the TurboModule spec
// NativeAppRatingManagerSpec) is the app's only Play In-App Review entry. The JS side decides when
// to ask (visit and day counters, recorded prompt timestamps) and calls requestInAppReview, which
// requests the review flow and launches it when the task completes. It returns no value and takes no
// promise or callback, and the stock method already returns at once for Detox test builds.
internal object RequestInAppReviewFingerprint : Fingerprint(
    definingClass = "Lcom/mobile/apprating/AppRatingManager;",
    name = "requestInAppReview",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lcom/facebook/react/bridge/ReactContext;", name = "getCurrentActivity"),
    ),
)

/**
 * requestInAppReview returns at once, so the Play review sheet is never requested. requestReview,
 * which opens the app's Play Store page, stays stock.
 */
@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt.",
) {
    compatibleWith(COMPATIBILITY_BBCNEWS)

    execute {
        RequestInAppReviewFingerprint.method.returnEarly()
    }
}
