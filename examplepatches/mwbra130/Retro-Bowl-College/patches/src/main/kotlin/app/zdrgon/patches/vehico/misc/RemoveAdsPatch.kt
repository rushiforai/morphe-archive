package app.zdrgon.patches.vehico.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.vehico.shared.Constants.COMPATIBILITY_VEHICO

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Stops banner and interstitial ads from loading, including the Ad Manager banner.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VEHICO)

    execute {
        BannerLoadFingerprint.method.addInstructions(0, "return-void")
        AdManagerBannerLoadFingerprint.method.addInstructions(0, "return-void")
        InterstitialLoadFingerprint.method.addInstructions(0, "return-void")
    }
}
