package app.template.patches.onefootball.misc.rating

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ONEFOOTBALL

// 2026-12-20, 15.155.0: ShowReviewReminder.onStart is the only caller of Review.reachedThreshold and
// the only place that shows ReviewBottomSheetDialogFragment ("Rate OneFootball"). It returns at once,
// so the sheet never shows (and the launch counter is no longer counted down). The app has no Play
// In-App Review call.
@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt.",
) {
    compatibleWith(COMPATIBILITY_ONEFOOTBALL)

    execute {
        val onStart = ShowReviewReminderFingerprint.method
        if (onStart.implementation == null) {
            throw PatchException("Disable rating prompts: ShowReviewReminder.onStart has no code")
        }
        onStart.returnEarly()
    }
}
