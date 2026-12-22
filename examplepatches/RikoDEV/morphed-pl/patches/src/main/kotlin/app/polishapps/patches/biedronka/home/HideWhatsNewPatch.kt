package app.polishapps.patches.biedronka.home

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.biedronka.shared.BIEDRONKA_EXTENSION
import app.polishapps.patches.biedronka.shared.filterHomeSections
import app.polishapps.patches.shared.Constants.COMPATIBILITY_BIEDRONKA

@Suppress("unused")
val hideWhatsNewPatch = bytecodePatch(
    name = "Hide what's new",
    description = "Removes the What's new section from the home screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BIEDRONKA)

    extendWith(BIEDRONKA_EXTENSION)

    execute {
        filterHomeSections("hideWhatsNew")
    }
}
