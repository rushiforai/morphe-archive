package app.polishapps.patches.biedronka.home

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.biedronka.shared.BIEDRONKA_EXTENSION
import app.polishapps.patches.biedronka.shared.filterHomeSections
import app.polishapps.patches.shared.Constants.COMPATIBILITY_BIEDRONKA

@Suppress("unused")
val hideExtraCarouselsPatch = bytecodePatch(
    name = "Hide extra carousels",
    description = "Removes the product and offer carousels from the home screen, except the first one, which holds the " +
        "Shakeomat. The coupons and offers screens are unchanged.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BIEDRONKA)

    extendWith(BIEDRONKA_EXTENSION)

    execute {
        filterHomeSections("hideExtraCarousels")
    }
}
