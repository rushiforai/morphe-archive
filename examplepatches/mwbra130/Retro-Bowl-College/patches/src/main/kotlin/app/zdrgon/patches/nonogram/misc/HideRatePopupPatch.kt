package app.zdrgon.patches.nonogram.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.nonogram.shared.Constants.COMPATIBILITY_NONOGRAM

@Suppress("unused")
val hideRatePopupPatch = bytecodePatch(
    name = "Hide rate pop-up",
    description = "Stops the pop-up that asks you to rate the game from appearing. Nonogram.com sometimes shows a 'rate this game' pop-up after puzzles; with this on, that pop-up is never shown — both the game's own rating dialog and the Google Play rating sheet are blocked at the point where the game asks for them to open. Nothing else changes: the game plays exactly the same, and you can still rate the game yourself from its Play Store page whenever you want.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NONOGRAM)

    execute {

        RateDialogShowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )
        RateDialogShowParamsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        ShowRateUsDialogFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent()
        )
    }
}
