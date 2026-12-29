/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/tiktok/interaction/speed/PlaybackSpeedPatch.kt
 */
package app.morphe.patches.tiktok.interaction.speed

import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.tiktok.misc.extension.sharedExtensionPatch
import app.morphe.patches.tiktok.shared.OnRenderFirstFrameFingerprint
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val playbackSpeedPatch = bytecodePatch(
    name = "Playback speed",
    description = "Enables playback-speed controls for all videos and remembers the selected speed between videos.",
    default = true,
) {
    dependsOn(sharedExtensionPatch)

    compatibleWith(*AppCompatibilities.tiktok4643())

    execute {
        // Use the exact native call made by the speed menu. Other (F)V methods
        // on this controller perform seeks or deliver progress notifications.
        val firstFrame = OnRenderFirstFrameFingerprint.method
        val selection = GetSpeedFingerprint.method
        val (index, setter, speedRegister) = selection.implementation!!.instructions
            .withIndex()
            .mapNotNull { (index, instruction) ->
                if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
                val call = instruction as? FiveRegisterInstruction ?: return@mapNotNull null
                val target = instruction.getReference<MethodReference>() ?: return@mapNotNull null
                if (call.registerCount != 2 || target.definingClass != firstFrame.definingClass ||
                    target.returnType != "V" || target.parameterTypes.singleOrNull()?.toString() != "F"
                ) return@mapNotNull null
                Triple(index, target, call.registerD)
            }
            .singleOrNull() ?: error("Expected one native PlayerController speed call in onFeedSpeedSelectedEvent")

        // Remember the value actually passed to the player. There can be several float producers.
        selection.addInstruction(
            index,
            "invoke-static/range {v$speedRegister .. v$speedRegister}, " +
                "Lapp/morphe/extension/tiktok/speed/PlaybackSpeedPatch;->rememberPlaybackSpeed(F)V",
        )
        firstFrame.addInstructions(
            0,
            """
                invoke-static {}, Lapp/morphe/extension/tiktok/speed/PlaybackSpeedPatch;->getPlaybackSpeed()F
                move-result v0
                invoke-virtual {p0, v0}, ${setter.definingClass}->${setter.name}(F)V
            """,
        )
    }
}

