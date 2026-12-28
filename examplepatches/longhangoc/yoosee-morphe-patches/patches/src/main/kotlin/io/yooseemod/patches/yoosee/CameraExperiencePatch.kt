package io.yooseemod.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.yooseemod.patches.shared.Constants.COMPATIBILITY_YOOSEE
import io.yooseemod.patches.shared.Constants.EXTENSION_CLASS

@Suppress("unused")
val cameraExperiencePatch = patch(
    name = "Yoosee Camera & Player Enhancements",
    description = "Removes the Yoosee logo watermark from camera snapshots/recordings, keeps the screen awake while viewing cameras, and removes FLAG_SECURE screenshot restrictions. Controlled from in-app Mod Settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOOSEE)

    dependsOn(yooseeModSettingsPatch)

    execute {
        // Return an empty FFmpeg watermark filter string when watermark removal is enabled.
        WaterMarkConfigBuildFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->isRemoveWatermark()Z
                move-result v0
                if-eqz v0, :skip_morphe_watermark
                const-string v0, ""
                return-object v0
                :skip_morphe_watermark
                nop
            """
        )
    }
}
