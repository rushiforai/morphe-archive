package com.blackdex.crunchyroll.patches.showpage

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeShowPageClasses = removeBeforeExtend(
    "Lcom/crunchyroll/music/featuredmusic/FeaturedMusicLayout;",
    "Lcom/ellation/crunchyroll/presentation/showpage/ShowPageActivity;",
    "Lcom/ellation/crunchyroll/ui/showcta/ShowCtaKt;",
    "Lmr0/l0;",
    "Lqr0/s;"
)

@Suppress("unused")
val showPageGlassPatch = patch(
    name = "Show Page, Episodes, Season Picker & Music Glass",
    description = "Liquid Glass Anime Details redesign: ambient bokeh poster backdrop with scroll blur, centered top-right overflow glass circle, episode Dub/Sub availability indicators (bottom-left thumbnail badge), season picker dialog, ShowCta pill, and Featured Music carousel.",
    default = true
) {
    category(Constants.CATEGORY_UI)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, removeShowPageClasses)
    extendWith("extensions/ov_show_page.mpe")

    execute { }
}
