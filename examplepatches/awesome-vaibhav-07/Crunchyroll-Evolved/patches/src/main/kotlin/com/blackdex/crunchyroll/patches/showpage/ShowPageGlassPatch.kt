package com.blackdex.crunchyroll.patches.showpage

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.featurePatch
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeShowPageClasses = removeBeforeExtend(
    "Lcom/crunchyroll/music/featuredmusic/FeaturedMusicLayout;",
    "Lcom/ellation/crunchyroll/presentation/showpage/ShowPageActivity;",
    "Lcom/ellation/crunchyroll/ui/showcta/ShowCtaKt;",
    "Lmr0/l0;",
    "Lqr0/s;"
)

/**
 * Hidden dependency patch that installs ShowPageActivity, episode list, season picker, and Featured Music hooks.
 */
internal val showPageHooksPatch = patch {
    dependsOn(liquidGlassExtensionPatch, removeShowPageClasses)
    extendWith("extensions/ov_show_page.mpe")

    execute { }
}

@Suppress("unused")
val showAmbientBackdropPatch = featurePatch(
    name = "Show Page Ambient Bokeh Backdrop",
    description = "Renders a blurred ambient poster backdrop with scroll-reactive blur behind Anime Details.",
    category = Constants.CATEGORY_SHOW,
    flagMethod = "isShowAmbientBackdrop",
    showPageHooksPatch,
)

@Suppress("unused")
val showHeaderGlassPatch = featurePatch(
    name = "Show Page Header & Overflow Circle",
    description = "Liquid Glass styling for the Show Page summary, top navigation pills, centered top-right overflow (⋮) circle, content tabs, and sticky ShowCta pill.",
    category = Constants.CATEGORY_SHOW,
    flagMethod = "isShowHeaderGlass",
    showPageHooksPatch,
)

@Suppress("unused")
val showEpisodeDubSubBadgesPatch = featurePatch(
    name = "Episode Dub/Sub Thumbnail Badges",
    description = "Adds compact dark translucent liquid-glass headphones/CC availability badges at the bottom-left corner of each episode thumbnail based on per-episode metadata.",
    category = Constants.CATEGORY_SHOW,
    flagMethod = "isShowEpisodeDubSubBadges",
    showPageHooksPatch,
)

@Suppress("unused")
val showSeasonPickerGlassPatch = featurePatch(
    name = "Show Page Season Picker & Episode Rows",
    description = "Applies Liquid Glass capsule styling to the season picker, Download All / sort toolbar pills, season navigation pills, and episode rows.",
    category = Constants.CATEGORY_SHOW,
    flagMethod = "isShowSeasonPickerGlass",
    showPageHooksPatch,
)

@Suppress("unused")
val showFeaturedMusicGlassPatch = featurePatch(
    name = "Show Page Featured Music Glass",
    description = "Applies rounded Liquid Glass styling to the Featured Music carousel on Anime Details.",
    category = Constants.CATEGORY_SHOW,
    flagMethod = "isShowFeaturedMusicGlass",
    showPageHooksPatch,
)
