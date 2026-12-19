package app.template.patches.wenote.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_WENOTE

@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks the Premium features.",
) {
    compatibleWith(COMPATIBILITY_WENOTE)

    execute {
        // The premium and paid flags answer true. Their writers (recomputed from the owned Play
        // products) are not touched. The cloudUser flag is left alone on purpose: WeNote Cloud
        // accounts are checked by the developer's cloud-storage server against the Play purchase
        // token, so a client-side flag would only open screens the server then refuses.
        PremiumUserGetterFingerprint.method.returnEarly(true)
        PaidUserGetterFingerprint.method.returnEarly(true)
    }
}
