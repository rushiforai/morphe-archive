package app.stylus.patches.vlc.scaling

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.stylus.patches.vlc.shared.Constants.COMPATIBILITY_VLC
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS =
    "Lapp/stylus/extension/vlc/patches/DecoupleSubtitleScalingPatch;"

@Suppress("unused")
val decoupleSubtitleScalingVlcPatch = patch(
    name = "Decouple subtitle scaling",
    description = "Prevents subtitles from resizing or moving off-screen when changing the video " +
        "aspect ratio or crop mode.",
    default = false,
) {
    category("Video")
    compatibleWith(COMPATIBILITY_VLC)
    extendWith("extensions/extension.mpe")

    execute {
        val method = UpdateVideoSurfacesFingerprint.method
        val calls = mutableListOf<Int>()
        UpdateVideoSurfacesFingerprint.matchAllMethodIndicesForEach { index -> calls.add(index) }
        if (calls.size != 2) throw PatchException("Expected two VLC subtitle layout calls.")

        // Morphe visits calls in reverse order. Check that the null guard and the call
        // both refer to the subtitle field before replacing the shared video layout.
        val instructions = method.implementation!!.instructions
        for (index in calls) {
            val read = instructions.getOrNull(index - 2)
            val guard = instructions.getOrNull(index - 1)
            val call = instructions[index] as FiveRegisterInstruction
            if (read !is TwoRegisterInstruction || !subtitleSurfaceRead.matches(method, read) ||
                guard !is OneRegisterInstruction || !subtitleNullCheck.matches(method, guard) ||
                read.registerA != guard.registerA || read.registerA != call.registerC
            ) {
                throw PatchException("Unexpected VLC subtitle surface access.")
            }

            val surface = call.registerC
            // Reuse the field receiver unless iget-object overwrote it with the surface.
            val helper = if (read.registerB == surface) "p0" else "v${read.registerB}"
            method.removeInstruction(index)
            method.addInstructions(
                index,
                """
                    iget t0, $helper, $VIDEO_HELPER->mVideoVisibleWidth:I
                    iget t1, $helper, $VIDEO_HELPER->mVideoVisibleHeight:I
                    iget t2, $helper, $VIDEO_HELPER->mVideoSarNum:I
                    iget t3, $helper, $VIDEO_HELPER->mVideoSarDen:I
                    invoke-static { v$surface, t0, t1, t2, t3 }, $EXTENSION_CLASS->fit(Landroid/view/SurfaceView;IIII)V
                """.trimIndent(),
            )
        }
    }
}
