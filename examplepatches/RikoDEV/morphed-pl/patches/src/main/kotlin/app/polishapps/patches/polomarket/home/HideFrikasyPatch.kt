package app.polishapps.patches.polomarket.home

import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.polomarket.shared.HomeSection
import app.polishapps.patches.polomarket.shared.hideHomeSection
import app.polishapps.patches.polomarket.shared.homeSectionFilterPatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_POLOMARKET

@Suppress("unused")
val hideFrikasyPatch = resourcePatch(
    name = "Hide FriKasy",
    description = "Removes the FriKasy, FriKasowa oferta dnia and other loyalty campaign sections from the home screen.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    dependsOn(homeSectionFilterPatch)

    execute {
        hideHomeSection(HomeSection.LOYALTY_CAMPAIGNS)
    }
}
