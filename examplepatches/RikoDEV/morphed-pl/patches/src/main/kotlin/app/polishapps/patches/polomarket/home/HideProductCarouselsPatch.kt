package app.polishapps.patches.polomarket.home

import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.polomarket.shared.HomeSection
import app.polishapps.patches.polomarket.shared.hideHomeSection
import app.polishapps.patches.polomarket.shared.homeSectionFilterPatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_POLOMARKET

@Suppress("unused")
val hideProductCarouselsPatch = resourcePatch(
    name = "Hide product carousels",
    description = "Removes the product carousels (weekly hits, offers with the app or POLOkarta) from the home screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    dependsOn(homeSectionFilterPatch)

    execute {
        hideHomeSection(HomeSection.PRODUCTS)
    }
}
