package app.morphe.patches.kabbik.shared

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.pairip.bypass.bypassLicenseCheckPatch
import app.morphe.patches.kabbik.shared.Constants.COMPATIBILITY_KABBIK

@Suppress("unused")
val bypassPairIPPatch =
    patch(
        name = "Bypass PairIP",
        description = "Bypasses PairIP checks.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_KABBIK)

        dependsOn(bypassLicenseCheckPatch)
    }
