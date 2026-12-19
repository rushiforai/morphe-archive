package app.morphe.patches.vkvideo.ad

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO

internal object InstreamAdAutoplayPrerollFingerprint : Fingerprint(
    definingClass = "Lcom/vk/dto/common/InstreamAd;",
    name = "d1",
    returnType = "Z",
    parameters = emptyList()
)

internal object InstreamAdCanPlayFingerprint : Fingerprint(
    definingClass = "Lcom/vk/dto/common/InstreamAd;",
    name = "e1",
    returnType = "Z",
    parameters = emptyList()
)

internal object VideoAdLayoutBindFingerprint : Fingerprint(
    definingClass = "Lcom/vk/libvideo/ad/VideoAdLayout;",
    name = "bind",
    returnType = "V"
)

@Suppress("unused")
val tvInstreamAdPatch = bytecodePatch(
    name = "Disable instream ad data & overlay",
    description = "Forces InstreamAd.canPlay/autoplayPreroll to false and disables VideoAdLayout overlay binding in VK Video TV."
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)

    execute {
        val returnFalse = """
            const/4 v0, 0x0
            return v0
        """
        InstreamAdAutoplayPrerollFingerprint.method.addInstructions(0, returnFalse)
        InstreamAdCanPlayFingerprint.method.addInstructions(0, returnFalse)
        VideoAdLayoutBindFingerprint.method.addInstructions(0, "return-void")
    }
}
