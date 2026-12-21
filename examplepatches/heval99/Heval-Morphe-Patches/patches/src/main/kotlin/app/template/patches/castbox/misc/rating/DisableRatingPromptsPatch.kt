package app.template.patches.castbox.misc.rating

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_CASTBOX

/**
 * The Castbox code base's rater (shared with Podcast Republic): the gate always answers "not due",
 * so neither the timer nor the Play in-app review request it leads to starts, and the dialog
 * itself returns at once for the direct BaseActivity.onResume path.
 */
internal fun BytecodePatchContext.disableCastboxRater() {
    RaterGateFingerprint.method.returnEarly(false)
    RaterShowFingerprint.method.returnEarly()
}

@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt.",
) {
    compatibleWith(COMPATIBILITY_CASTBOX)

    execute {
        disableCastboxRater()
    }
}
