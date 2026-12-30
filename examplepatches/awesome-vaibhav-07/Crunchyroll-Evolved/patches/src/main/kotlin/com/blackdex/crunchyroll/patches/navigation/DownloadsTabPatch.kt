package com.blackdex.crunchyroll.patches.navigation

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeDownloadsTabClasses = removeBeforeExtend(
    "Ldu0/p\$a;",
    "Llt0/f3;",
    "Llt0/g3\$a;",
    "Llt0/s;",
    "Llt0/t\$a;",
    "Llt0/t;",
    "Lnn0/e0;"
)

@Suppress("unused")
val downloadsTabPatch = patch(
    name = "Bottom Bar Downloads Tab",
    description = "Adds the Downloads tab between Simulcasts and Account with full route wiring and the isOffline fragment argument crash fix.",
    default = true
) {
    category(Constants.CATEGORY_NAV)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, floatingNavBarHooksPatch, removeDownloadsTabClasses)
    extendWith("extensions/ov_downloads_tab.mpe")

    execute { }
}
