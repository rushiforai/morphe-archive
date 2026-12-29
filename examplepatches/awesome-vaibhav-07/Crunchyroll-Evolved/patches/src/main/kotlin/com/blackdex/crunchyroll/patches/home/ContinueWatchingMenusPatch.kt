package com.blackdex.crunchyroll.patches.home

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.featurePatch
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeContinueWatchingClasses = removeBeforeExtend(
    "Ljs/e;",
    "Lpr/t2;",
    "Ld11/p;",
    "Lt11/h;",
    "Lxq0/a;"
)

/**
 * Hidden dependency patch that installs Continue Watching menu and feed filter hooks.
 */
internal val continueWatchingHooksPatch = patch {
    dependsOn(liquidGlassExtensionPatch, removeContinueWatchingClasses)
    extendWith("extensions/ov_continue_watching.mpe")

    execute { }
}

@Suppress("unused")
val cwGlassMenusPatch = featurePatch(
    name = "Continue Watching Dark Glass Menus",
    description = "Restyles Continue Watching overflow menus with dark translucent glass (#F0191A1D) and minimal vector icons.",
    category = Constants.CATEGORY_HOME,
    flagMethod = "isCwGlassMenus",
    continueWatchingHooksPatch,
)

@Suppress("unused")
val cwDismissFilterPatch = featurePatch(
    name = "Continue Watching Remove/Watched Filter",
    description = "Persists Remove and Mark-as-Watched dismissals, hides empty Continue Watching headers, and clears automatically on replay.",
    category = Constants.CATEGORY_HOME,
    flagMethod = "isCwDismissFilter",
    continueWatchingHooksPatch,
)
