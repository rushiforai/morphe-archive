package app.template.patches.bizcal.misc.rating

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BUSINESSCALENDAR

@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt.",
) {
    compatibleWith(COMPATIBILITY_BUSINESSCALENDAR)

    execute {
        // The automatic "Rate us" dialog's first gate; nothing else reads it.
        ShowRateUsDialogFingerprint.method.returnEarly(false)
    }
}
