package app.template.patches.hamropatro.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO

@Suppress("unused")
val disableAllAdPlacementsPatch = patch(
    name = "Disable all ad placements",
    description = "Returns an empty ad unit for every Hamro Patro ad placement, covering the " +
        "banner, fullscreen, native and roadblock getters at once. Rewarded and ad-for-content " +
        "flows stop working, and hardcoded ad units are not covered.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        AdPlacementLookupFingerprint.method.returnEarly("")
    }
}
