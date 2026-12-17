package app.morphe.patches.docubay.shared

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.pairip.bypass.bypassLicenseCheckPatch
import app.morphe.patches.docubay.shared.Constants.COMPATIBILITY_DOCUBAY
import app.morphe.patches.docubay.shared.Constants.COMPATIBILITY_DOCUBAY_TV

@Suppress("unused")
val bypassPairIPPatch =
    patch(
        name = "Bypass PairIP",
        description = "Bypasses PairIP checks.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_DOCUBAY, COMPATIBILITY_DOCUBAY_TV)

        dependsOn(bypassLicenseCheckPatch)
    }
