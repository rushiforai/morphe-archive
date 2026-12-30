package io.gitlab.resurfacegroup.patches.ninegag

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/*
 * GIFs are videos without sound, played by the same player. Its controls have a mode for videos and one
 * for GIFs, which hides the time bar. The patch uses the mode for videos in both cases.
 */

/** Chooses the mode: loads it for videos at the first field access, for GIFs at the second one. */
private object SetControlsModeFingerprint : Fingerprint(
    definingClass = "Lcom/under9/android/lib/widget/uiv/v3/ui/SeekablePlaybackControlView;",
    returnType = "V",
    parameters = listOf(),
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.IGET_BOOLEAN,
        Opcode.IF_NEZ,
        Opcode.GOTO,
        Opcode.SGET_OBJECT,
        Opcode.GOTO,
        Opcode.SGET_OBJECT,
    ),
)

@Suppress("unused")
val gifControlsPatch = patch(
    name = "GIF controls",
    description = "Shows the time bar of videos on GIFs too, to pause and seek them.",
) {
    compatibleWith(NINEGAG)

    execute {
        SetControlsModeFingerprint.method.apply {
            val (videoIndex, gifIndex) = SetControlsModeFingerprint.instructionMatches
                .map { it.index }
                .filter { getInstruction(it).opcode == Opcode.SGET_OBJECT }
            val videoMode = getInstruction<ReferenceInstruction>(videoIndex).reference
            val register = getInstruction<OneRegisterInstruction>(gifIndex).registerA
            replaceInstruction(gifIndex, "sget-object v$register, $videoMode")
        }
    }
}
