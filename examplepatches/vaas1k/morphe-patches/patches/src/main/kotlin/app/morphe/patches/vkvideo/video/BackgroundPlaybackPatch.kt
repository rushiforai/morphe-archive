package app.morphe.patches.vkvideo.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO
import app.morphe.patches.vkvideo.shared.references

internal object VideoPremiumBackgroundExemptFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "VideoPremiumBackgroundInteractorImpl.kt" &&
            !classDef.type.contains("\$") &&
            method.references("Lcom/vk/bridges/ProfileType;->RELATED:")
    },
    returnType = "Z",
    parameters = emptyList()
)

@Suppress("unused")
val backgroundPlaybackPatch = bytecodePatch(
    name = "Unlimited background playback",
    description = "Removes the 30-minute daily limit and subscription paywall for background video playback.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)

    execute {
        val method = VideoPremiumBackgroundExemptFingerprint.methodOrNull
        if (method == null) {
            println("WARNING: VideoPremiumBackgroundInteractorImpl exemption check not found - background limit not removed")
            return@execute
        }

        method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
        println("BackgroundPlaybackPatch: disabled 30-minute background playback limit in ${method.definingClass}->${method.name}()")
    }
}
