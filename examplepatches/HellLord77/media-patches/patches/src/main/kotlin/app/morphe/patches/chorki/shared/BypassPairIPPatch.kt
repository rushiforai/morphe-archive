package app.morphe.patches.chorki.shared

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.pairip.bypass.bypassLicenseCheckPatch
import app.morphe.patches.chorki.shared.Constants.COMPATIBILITY_CHORKI

@Suppress("unused")
val bypassPairIPPatch =
    patch(
        name = "Bypass PairIP",
        description = "Bypasses PairIP checks.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_CHORKI)

        dependsOn(bypassLicenseCheckPatch)
    }
