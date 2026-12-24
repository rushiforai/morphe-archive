package io.github.slyakotdev.patches.codewords.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.codewords.shared.Constants.COMPATIBILITY_CODEWORDS

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes all ads in Codewords 4.12: the main-screen and puzzle-list " +
        "banners, full-screen interstitials between games and app-open ads. Makes the " +
        "app report the \"remove_all_ads\" purchase as owned, which is the state its ad " +
        "manager checks before loading or showing any ad.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CODEWORDS)

    execute {
        // `Luu;->j()Z` is the remove_all_ads purchase check behind the ad manager's
        // "has purchased no ads" gate (`Le5;->i()Z`). Always returning true suppresses
        // banner display, interstitials and app-open ads through the app's own logic.
        val removeAllAds = RemoveAllAdsPurchasedFingerprint.matchOrNull()?.method
            ?: error("Could not locate the remove-all-ads check (Luu;->j) in this Codewords version")

        removeAllAds.addInstructions(
            0,
            """
                const/4 t0, 0x1
                return t0
            """,
        )
    }
}
