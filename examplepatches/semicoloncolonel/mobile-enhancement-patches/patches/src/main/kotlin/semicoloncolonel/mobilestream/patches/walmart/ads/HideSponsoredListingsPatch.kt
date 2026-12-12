package semicoloncolonel.mobilestream.patches.walmart.ads

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.walmart.shared.Constants
import semicoloncolonel.mobilestream.patches.walmart.shared.hideWalmartSponsoredListings

// See WalmartAds.kt for what this changes.
@Suppress("unused")
val hideSponsoredListingsPatch = bytecodePatch(
    name = "Hide sponsored listings",
    description = "Removes sponsored products from Walmart's search results and category pages, " +
        "and turns off sponsored carousels, banners, and video.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute { hideWalmartSponsoredListings() }
}
