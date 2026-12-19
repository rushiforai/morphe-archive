package app.morphe.patches.vkvideo.ad

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO

internal object TvPlayerAdsDelegateCanShowAdFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "TvPlayerAdsDelegate.kt" },
    returnType = "Z",
    parameters = listOf("Lcom/vk/dto/common/AdSection;", "Ljava/lang/Float;")
)

internal object TvPlayerAdsDelegateStartAdFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "TvPlayerAdsDelegate.kt" },
    returnType = "V",
    parameters = listOf("Lcom/vk/dto/common/AdSection;")
)

@Suppress("unused")
val tvVideoAdsPatch = bytecodePatch(
    name = "Disable TV video ads",
    description = "Disables pre-roll, mid-roll, and post-roll video ads in VK Video TV."
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)

    execute {
        TvPlayerAdsDelegateCanShowAdFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        TvPlayerAdsDelegateStartAdFingerprint.method.addInstructions(
            0,
            "return-void"
        )
    }
}
