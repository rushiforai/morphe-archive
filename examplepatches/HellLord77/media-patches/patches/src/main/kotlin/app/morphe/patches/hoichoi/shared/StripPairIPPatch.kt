package app.morphe.patches.hoichoi.shared

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.pairip.strip.stripPairIPPatch
import app.morphe.patches.hoichoi.shared.Constants.COMPATIBILITY_HOICHOI
import app.morphe.patches.hoichoi.shared.Constants.COMPATIBILITY_HOICHOI_TV

@Suppress("unused")
val stripPairIPPatch =
    patch(
        name = "Strip PairIP",
        description = "Strips PairIP checks.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_HOICHOI, COMPATIBILITY_HOICHOI_TV)

        dependsOn(stripPairIPPatch)
    }
