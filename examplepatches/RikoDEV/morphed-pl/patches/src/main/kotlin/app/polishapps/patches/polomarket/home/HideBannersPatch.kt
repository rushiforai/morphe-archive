package app.polishapps.patches.polomarket.home

import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.polomarket.shared.HomeSection
import app.polishapps.patches.polomarket.shared.hideHomeSection
import app.polishapps.patches.polomarket.shared.homeSectionFilterPatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_POLOMARKET

@Suppress("unused")
val hideBannersPatch = resourcePatch(
    name = "Hide promo banners",
    description = "Removes the promotional and partner offer banners from the home screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    dependsOn(homeSectionFilterPatch)

    execute {
        hideHomeSection(HomeSection.BANNERS)
    }
}
