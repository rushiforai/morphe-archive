package app.template.patches.wenote.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_WENOTE

internal const val WENOTE_MAIN = "Lcom/yocto/wenote/MainActivity;"
internal const val WENOTE_RATER = "APP_RATER_DIALOG_FRAGMENT"
internal val WENOTE_AFTER_SAVE = listOf("PROMOTE_SYNC_DIALOG_FRAGMENT", "cloud_sync_after_save_dialog")

// Shows the rating dialog and says whether it did (h9.X.p); asked after a save and at the end of the introduction.
internal object RatingDialogFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(WENOTE_MAIN, "Z"),
    strings = listOf(WENOTE_RATER),
)

// Runs after a note is saved: the rating dialog, or else the cloud sync reminder.
internal object AfterSaveFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(WENOTE_MAIN),
    strings = WENOTE_AFTER_SAVE,
)

// 2026-12-23, 6.95: without the second step the cloud sync reminder would take the rating dialog's place.
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Removes the rating prompt and the cloud sync reminder.",
) {
    compatibleWith(COMPATIBILITY_WENOTE)

    execute {
        RatingDialogFingerprint.method.returnEarly(false)
        AfterSaveFingerprint.method.returnEarly()
    }
}
