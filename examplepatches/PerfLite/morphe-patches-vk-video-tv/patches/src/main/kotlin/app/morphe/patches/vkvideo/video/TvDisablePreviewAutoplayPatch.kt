package app.morphe.patches.vkvideo.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO

internal object TvVideoResourceTrailerFingerprint : Fingerprint(
    definingClass = "Lcom/vk/tv/data/common/TvVideoResource;",
    returnType = "Lcom/vk/tv/data/common/TvTrailerFile;",
    parameters = emptyList()
)

@Suppress("unused")
val tvDisablePreviewAutoplayPatch = bytecodePatch(
    name = "Disable TV preview autoplay",
    description = "Disables automatic video preview/trailer playback on focused tiles in VK Video TV."
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)

    execute {
        TvVideoResourceTrailerFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}
