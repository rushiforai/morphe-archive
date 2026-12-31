package app.jc3901.patches.expedia.sponsored

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.filterBooleanReturns
import app.jc3901.patches.expedia.shared.methodOf
import app.jc3901.patches.expedia.shared.methodsOf
import app.jc3901.patches.expedia.shared.homeCardsPatch
import app.jc3901.patches.expedia.shared.returnEarlyIfOn
import app.morphe.patcher.patch.bytecodePatch

private const val KEY = "hide_sponsored"

private const val HOME_ADS = "Lcom/expedia/homecontainer/view/composer/sponsoredcontent/"
private const val PRODUCT_ADS = "Lcom/expedia/productdetails/presentation/components/sponsoredcontent/"

@Suppress("unused")
val hideSponsoredContentPatch = bytecodePatch(
    name = "Hide sponsored content",
    description = "Hides the ads Expedia shows for its advertisers: the sponsored banners, video showcases, " +
            "partner galleries and sponsored listings on the home screen, the sponsored carousels and galleries " +
            "on hotel and other product pages, the sponsored tile in the Trips list and the partner gallery in trip " +
            "details. Can be switched off in " +
            "Patch settings.",
    default = true
) {
    category("Shopping")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(homeCardsPatch)

    execute {
        addSetting(KEY)

        // Home screen: the ad cards are taken out of the home screen's list (homeCardsPatch), and
        // each ad block's composable returns before it starts its group, in case one is drawn
        // somewhere else.
        methodOf("${HOME_ADS}SponsoredContentMultiListingAdComposerKt;", "SponsoredContentMultiListingAdComposer")
            .returnEarlyIfOn(KEY)
        methodOf("${HOME_ADS}SponsoredContentVideoShowcaseComposerKt;", "SponsoredContentVideoShowcaseComposer")
            .returnEarlyIfOn(KEY)
        methodOf("${HOME_ADS}MarqueeCardComposerKt;", "MarqueeCardComposer").returnEarlyIfOn(KEY)
        // Kotlin names this one with a hash suffix (it takes an inline class), so find it by prefix.
        mutableClassDefBy("${HOME_ADS}SponsoredContentPartnerGalleryComposerKt;").methods
            .single { it.name.startsWith("SponsoredContentPartnerGalleryComposer-") }
            .returnEarlyIfOn(KEY)

        // Hotel and other product pages: the page asks each component whether it is enabled, so
        // the ad components say no and are left out of the page.
        for (component in listOf("SponsoredTravelCarouselAd", "SponsoredContextualCarouselAd", "SponsoredPartnerGalleryAd")) {
            methodOf("$PRODUCT_ADS$component;", "isEnabled").filterBooleanReturns("showSponsored")
        }

        // Trips list: the sponsored tile (added in Expedia 2026.50). Older versions don't have it.
        mutableClassDefByOrNull("Lcom/expedia/trips/template/block/catalog/TripSponsoredTileBlock;")
            ?.methods?.single { it.name == "compose" && it.returnType == "V" }
            ?.returnEarlyIfOn(KEY)

        // Trip details: the partner gallery block.
        methodsOf("Lcom/expedia/tripitemdetails/components/SponsoredContentPartnerGalleryBlockComposer;", "Compose")
            .forEach { it.returnEarlyIfOn(KEY) }
    }
}
