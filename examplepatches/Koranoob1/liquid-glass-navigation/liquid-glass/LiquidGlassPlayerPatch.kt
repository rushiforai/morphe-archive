package app.morphe.patches.youtube.layout.buttons.overlay

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

/** Not shown in Manager: part of the "Liquid Glass UI" patch. The official patch finds the buttons and the video. */
val liquidGlassPlayerPatch = patch(
    description = "Draws the video player buttons as Liquid Glass."
) {
    dependsOn(glassPlayerControlButtonsPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded("Lapp/morphe/extension/youtube/patches/LiquidGlassPlayer;")

        // V12.37: tells when a frame of the video is given to the screen, so that the glass changes together with it.
        // The official Ambient mode patch follows the same call in the same way.
        try {
            methodCall(smali = "Landroid/media/MediaCodec;->releaseOutputBuffer(IJ)V").matchAllMethodIndicesForEach { index ->
                val instruction = getInstruction(index)
                val registers = instruction.registersUsed
                val invoke = if (instruction is RegisterRangeInstruction) {
                    "invoke-static/range { v${registers.first()} .. v${registers.last()} }"
                } else {
                    "invoke-static { ${registers.joinToString { "v$it" }} }"
                }
                addInstruction(
                    index + 1,
                    "$invoke, Lapp/morphe/extension/youtube/patches/LiquidGlassVideo;->" +
                            "onFrame(Landroid/media/MediaCodec;IJ)V"
                )
            }
        } catch (_: PatchException) {
            // Not in this version of the app. The video behind the glass is then copied at times.
        }
    }
}
