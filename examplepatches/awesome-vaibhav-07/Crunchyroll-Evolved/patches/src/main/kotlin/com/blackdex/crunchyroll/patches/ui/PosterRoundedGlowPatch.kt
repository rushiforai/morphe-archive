package com.blackdex.crunchyroll.patches.ui

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removePosterClasses = removeBeforeExtend(
    "Lat0/z;",
    "Lbw0/n;",
    "Lcom/ellation/crunchyroll/ui/badges/CardBadgesKt;",
    "Lep0/c0;",
    "Lgl0/k0;",
    "Lhr0/g;",
    "Lhs/c;",
    "Lks/i;",
    "Lls/c;",
    "Lms/d;",
    "Lms0/k;",
    "Lns/m;",
    "Lnt/i2;",
    "Lnt/x9;",
    "Los/g;",
    "Luj0/s1;",
    "Luj0/w1;",
    "Lyr/k;",
    "Lzr/e;"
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
