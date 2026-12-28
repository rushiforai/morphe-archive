package app.polishapps.patches.polomarket.home

import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.polomarket.shared.HomeSection
import app.polishapps.patches.polomarket.shared.hideHomeSection
import app.polishapps.patches.polomarket.shared.homeSectionFilterPatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_POLOMARKET

@Suppress("unused")
val hideRecipesPatch = resourcePatch(
    name = "Hide recipes",
    description = "Removes the recipe sections from the home screen. They stay in the menu under \"Na szlaku smaku\".",
    default = true,
) {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    dependsOn(homeSectionFilterPatch)

    execute {
        hideHomeSection(HomeSection.RECIPES)
    }
}
