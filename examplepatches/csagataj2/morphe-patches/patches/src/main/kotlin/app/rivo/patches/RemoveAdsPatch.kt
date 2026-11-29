package app.rivo.patches

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rivo.patches.shared.Constants.COMPATIBILITY_RIVO

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner and post-call ads from Rivo.",
    default = true
) {
    compatibleWith(COMPATIBILITY_RIVO)

    dependsOn(bypassPairipPatch)

    execute {
        // The app keeps Pro customizations unlocked while ads are enabled,
        // so hiding ads alone does not downgrade the free tier.
        RivoAdsGateFingerprint.method.returnEarly(false)
    }
}
