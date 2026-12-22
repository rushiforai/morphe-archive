package com.blackdex.crunchyroll.patches.home

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeContinueWatchingClasses = removeBeforeExtend(
    "Ljs/e;",
    "Lpr/t2;",
    "Ld11/p;",
    "Lt11/h;",
    "Lxq0/a;"
)

@Suppress("unused")
val continueWatchingMenusPatch = patch(
    name = "Continue Watching Glass Menus & Filter",
    description = "Restyles Continue Watching overflow menus with dark glass (#F0191A1D) and minimal vector icons, persists Remove/Mark-as-Watched dismissals, hides empty headers, and clears on replay.",
    default = true
) {
    category(Constants.CATEGORY_UI)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, removeContinueWatchingClasses)
    extendWith("extensions/ov_continue_watching.mpe")

    execute { }
}
