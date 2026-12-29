package com.blackdex.crunchyroll.patches.navigation

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeDownloadsTabClasses = removeBeforeExtend(
    "Lit0/t;",
    "Lit0/u;",
    "Lit0/u\$a;",
    "Lit0/h3;",
    "Lit0/i3\$a;",
    "Lau0/q\$a;",
    "Lkn0/g0;",
    "Ll41/a;"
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
