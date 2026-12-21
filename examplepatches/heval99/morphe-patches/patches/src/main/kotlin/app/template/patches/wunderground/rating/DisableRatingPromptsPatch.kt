package app.template.patches.wunderground.rating

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_WUNDERGROUND

@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt.",
) {
    compatibleWith(COMPATIBILITY_WUNDERGROUND)

    execute {
        // The initial smart-ratings dialog returns at once, so its rate-us and feedback follow-ups
        // never open either. displaySmartRatings still bumps the launch counter afterwards; that
        // counter only feeds this dialog's eligibility.
        ShowInitialRatingDialogFingerprint.method.returnEarly()
    }
}
