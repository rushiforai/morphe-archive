package semicoloncolonel.mobilestream.patches.samsclub.ads

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.samsclub.shared.Constants
import semicoloncolonel.mobilestream.patches.walmart.shared.hideWalmartSponsoredListings

// Sam's Club 26.11.50 is built on Walmart's app platform, with the same ad
// flags and the same search result fragments, so this runs the Walmart
// patch's code. See WalmartAds.kt.
@Suppress("unused")
val hideSponsoredListingsPatch = bytecodePatch(
    name = "Hide sponsored listings",
    description = "Removes sponsored products from Sam's Club's search results and category pages, " +
        "and turns off sponsored carousels, banners, and video.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute { hideWalmartSponsoredListings() }
}
