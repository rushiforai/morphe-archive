package app.yologurt.patches.ebay.home

import app.morphe.patcher.patch.patch
import app.yologurt.patches.ebay.shared.Constants.COMPATIBILITY_EBAY

/**
 * Removes eBay Live from Home: the eBay Live pill under the search bar, and the Live modules
 * (carousels, personalized carousel, avatar carousel, hero event, countdown banner). The pill is matched by the Live icon
 * and theme eBay gives only to it, or its "eBay Live" label. The modules are dropped before they
 * are laid out, so they leave no gap.
 */
@Suppress("unused")
val hideLiveOnHomePatch = patch(
    name = "Hide eBay Live on Home",
    description = "Removes the eBay Live pill under the search bar and the Live carousels and banners from Home, without leaving a gap.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EBAY)
    category("Other")

    execute {
        addHomePillRule(live = true, labels = listOf("eBay Live"))

        dropHomeModules(
            listOf(
                "${FRAGMENTS}LiveEventsCarouselModuleFragment;",
                "${FRAGMENTS}PersonalizedLiveEventCarouselModuleFragment;",
                "${FRAGMENTS}LiveEventsAvatarCarouselFragment;",
                "${FRAGMENTS}HeroLiveEventModuleFragment;",
                "${FRAGMENTS}LiveEventCountdownBannerModuleFragment;",
            )
        )
    }
}
