package com.blackdex.crunchyroll.patches.ui

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removePosterClasses = removeBeforeExtend(
    "Lbp0/b0;",
    "Ldl0/k0;",
    "Lhs/c;",
    "Lks/h;",
    "Lls/d;",
    "Lms/c;",
    "Lns/m;",
    "Los/d;",
    "Lyr/h;",
    "Lzr/c;",
    "Lrj0/c2;",
    "Lrj0/y1;",
    "Lmt/k2;",
    "Lmt/da;",
    "Ler0/g;",
    "Ljs0/m;",
    "Lxs0/m;",
    "Lyv0/g;",
    "Lcom/ellation/crunchyroll/ui/badges/CardBadgesKt;"
)

@Suppress("unused")
val posterRoundedGlowPatch = patch(
    name = "18dp Rounded Posters & Glass Edge Glow",
    description = "Adds frosted two-pass glass edge glow (PosterGlowDrawer + clipPoster) and standardizes 18dp rounded corners across Home, Continue Watching, Browse, Watchlist, Downloads, History, Manga, and Search cards while keeping hero banners untouched.",
    default = true
) {
    category(Constants.CATEGORY_HOME)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, removePosterClasses)
    extendWith("extensions/ov_posters.mpe")

    execute { }
}
