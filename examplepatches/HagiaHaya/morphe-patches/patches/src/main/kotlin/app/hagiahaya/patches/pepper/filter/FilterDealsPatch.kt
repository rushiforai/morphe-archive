package app.hagiahaya.patches.pepper.filter

import app.hagiahaya.patches.pepper.api.processApiResponseData
import app.hagiahaya.patches.pepper.settings.addPatchedFeature
import app.hagiahaya.patches.pepper.settings.settingsPatch
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/DealFilterPatch;"

@Suppress("unused")
val filterDealsPatch = patch(
    name = "Filter deals",
    description = "Adds settings to hide deals and discussions from all lists by keyword, store, member, " +
        "category, highest price or lowest temperature.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "filterThreads")

        addPatchedFeature("filterDeals")

        processApiResponseData("$EXTENSION_CLASS->filterThreads")
    }
}
