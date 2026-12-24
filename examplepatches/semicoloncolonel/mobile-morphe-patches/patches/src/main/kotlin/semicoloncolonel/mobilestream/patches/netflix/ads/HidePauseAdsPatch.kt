package semicoloncolonel.mobilestream.patches.netflix.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.netflix.shared.Constants

// Forces pause-ad entry points to return early so the pause screen does not
// show an ad. Based on PauseAdsPlaybackAdQuery / ModularPauseAdsScreen in the
// 9.x DEX. Only concrete methods are touched.

private val PauseAdsQueryFingerprint = Fingerprint(
    name = "PauseAdsPlaybackAdQuery",
    custom = { method, _ -> method.implementation != null },
)

private val ModularPauseAdsFingerprint = Fingerprint(
    name = "ModularPauseAdsScreen",
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val hidePauseAdsPatch = bytecodePatch(
    default = false,
    name = "Hide pause ads",
    description = "Stops the pause screen from showing an ad.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        PauseAdsQueryFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        ModularPauseAdsFingerprint.methodOrNull?.addInstructions(0, "return-void")
    }
}
