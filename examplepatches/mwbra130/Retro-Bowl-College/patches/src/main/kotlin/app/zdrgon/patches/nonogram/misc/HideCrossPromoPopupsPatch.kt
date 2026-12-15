package app.zdrgon.patches.nonogram.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.nonogram.shared.Constants.COMPATIBILITY_NONOGRAM

@Suppress("unused")
val hideCrossPromoPopupsPatch = bytecodePatch(
    name = "Hide cross-promo pop-ups",
    description = "Stops the full-screen pop-ups that advertise other Easybrain games from appearing. These house ads for the maker's other apps pop up over the game on their own screen; with this on, they are never shown — both the regular promo and the rewarded promo offer are blocked at the point where the game asks for them to open. Pop-ups that are part of the game itself, like results and event screens, are not affected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NONOGRAM)

    execute {

        CrossPromoShowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )
        CrossPromoShowRewardedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )
    }
}
