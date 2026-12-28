package app.polishapps.patches.polomarket.home

import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.polomarket.shared.HomeSection
import app.polishapps.patches.polomarket.shared.hideHomeSection
import app.polishapps.patches.polomarket.shared.homeSectionFilterPatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_POLOMARKET

@Suppress("unused")
val hideLeafletsPatch = resourcePatch(
    name = "Hide leaflets",
    description = "Removes the leaflet carousel from the home screen. The leaflets tab stays.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    dependsOn(homeSectionFilterPatch)

    execute {
        hideHomeSection(HomeSection.LEAFLETS)
    }
}
