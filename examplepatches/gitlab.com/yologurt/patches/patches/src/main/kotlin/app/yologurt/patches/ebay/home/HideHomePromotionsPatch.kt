package app.yologurt.patches.ebay.home

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.yologurt.patches.ebay.shared.Constants.COMPATIBILITY_EBAY

/**
 * Removes eBay's promo cards from Home: the colored card with a headline and one button
 * ("Wow-worthy gifts are on Live"), and the one with buttons and a fine-print link
 * ("Earn 3% rewards", "Apply now", "Learn more"). Also removes the pills under the search bar whose whole label
 * is in the option. Banners with a photo are a different module and stay.
 */
@Suppress("unused")
val hideHomePromotionsPatch = patch(
    name = "Hide Home promotions",
    description = "Removes eBay's promo cards from Home, and the pills you choose under the search bar (Holiday Gifting by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EBAY)
    category("Other")

    val pillsOption = stringOption(
        key = "pills",
        default = "Holiday Gifting",
        title = "Pills to hide",
        description = "Labels of the pills under the search bar to hide, separated by commas. " +
            "Each must match a pill's whole label (case is ignored). Leave blank to keep all pills.",
    )

    execute {
        dropHomeModules(
            listOf(
                "${FRAGMENTS}DsBannerColorModuleFragment;",
                "${FRAGMENTS}DsBannerMultiCtaModuleFragment;",
            )
        )

        val labels = pillsOption.value.orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }
        addHomePillRule(live = false, labels = labels)
    }
}
