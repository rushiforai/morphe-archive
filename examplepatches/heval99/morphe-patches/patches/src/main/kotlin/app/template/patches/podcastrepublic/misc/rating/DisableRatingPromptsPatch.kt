package app.template.patches.podcastrepublic.misc.rating

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.castbox.misc.rating.disableCastboxRater
import app.template.patches.shared.Constants.COMPATIBILITY_PODCASTREPUBLIC

@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating and share prompts.",
) {
    compatibleWith(COMPATIBILITY_PODCASTREPUBLIC)

    execute {
        // 1. The rater, same code as Castbox: the gate answers "not due" (activity-created and
        // timer paths) and the dialog returns at once (BaseActivity.onResume path).
        disableCastboxRater()

        // 2. The automatic "share this podcast" dialog and pop-up return at once.
        listOf(
            PlayerShareDialogFingerprint,
            PlayerSharePopupFingerprint,
            DrawerShareDialogFingerprint,
            DrawerSharePopupFingerprint,
        ).forEach { it.method.returnEarly() }
    }
}
