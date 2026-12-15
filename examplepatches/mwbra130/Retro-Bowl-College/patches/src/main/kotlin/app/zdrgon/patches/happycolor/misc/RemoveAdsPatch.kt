package app.zdrgon.patches.happycolor.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.happycolor.shared.Constants.COMPATIBILITY_HAPPY_COLOR

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Stops banner, full-screen and app-open ads from loading. Rewarded ads for hints still work.",
    default = true
) {
    compatibleWith(COMPATIBILITY_HAPPY_COLOR)

    execute {
        MaxAdViewLoadFingerprint.method.addInstructions(0, "return-void")
        MaxInterstitialLoadFingerprint.method.addInstructions(0, "return-void")
        MaxAppOpenLoadFingerprint.method.addInstructions(0, "return-void")
    }
}
