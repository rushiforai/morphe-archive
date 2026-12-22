package app.polishapps.patches.biedronka.home

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.biedronka.shared.BIEDRONKA_EXTENSION
import app.polishapps.patches.biedronka.shared.filterHomeSections
import app.polishapps.patches.shared.Constants.COMPATIBILITY_BIEDRONKA

@Suppress("unused")
val hideSponsoredAdsPatch = bytecodePatch(
    name = "Hide sponsored ads",
    description = "Removes the sponsored ad slot from the home screen. Its ad request and impression tracking are never made.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BIEDRONKA)

    extendWith(BIEDRONKA_EXTENSION)

    execute {
        filterHomeSections("hideSponsoredAds")
    }
}
