package app.polishapps.patches.openfm.tv

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.openfm.shared.enableWebFilter
import app.polishapps.patches.openfm.shared.webFilterPatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_OPEN_FM

@Suppress("unused")
val removeTvPatch = bytecodePatch(
    name = "Remove TV",
    description = "Removes the TV channels: the home page carousel, the TV button in the header, the " +
        "menu and footer links and the Pilot WP promos. A link to the TV page opens the home page.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPEN_FM)

    dependsOn(webFilterPatch)

    execute {
        enableWebFilter("removeTv")
    }
}
