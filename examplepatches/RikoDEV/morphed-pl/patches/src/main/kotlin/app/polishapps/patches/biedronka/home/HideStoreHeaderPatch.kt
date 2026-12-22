package app.polishapps.patches.biedronka.home

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.biedronka.shared.BIEDRONKA_EXTENSION
import app.polishapps.patches.biedronka.shared.filterHomeSections
import app.polishapps.patches.shared.Constants.COMPATIBILITY_BIEDRONKA

@Suppress("unused")
val hideStoreHeaderPatch = bytecodePatch(
    name = "Hide store header",
    description = "Removes the store section (your store, opening hours) from the home screen.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BIEDRONKA)

    extendWith(BIEDRONKA_EXTENSION)

    execute {
        filterHomeSections("hideStore")
    }
}
