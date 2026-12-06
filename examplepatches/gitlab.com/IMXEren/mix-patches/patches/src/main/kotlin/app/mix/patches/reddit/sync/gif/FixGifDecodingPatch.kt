/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.gif

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val GIF_TRAILER = 0x3b

@Suppress("unused")
val fixGifDecodingPatch = patch(
    name = "Fix GIF decoding",
    description = "Opens GIFs with a stray byte between frames, which the image viewer fails to load.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        GifBlocksFingerprint.method.apply {
            // The block loop accepts only the image, extension and trailer codes, and anything else
            // marks the whole file a format error. Browsers skip a 0x00 there.
            val trailerCheck = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CONST_16 && (this as NarrowLiteralInstruction).narrowLiteral == GIF_TRAILER
            } + 1
            val code = getInstruction<TwoRegisterInstruction>(trailerCheck).registerA
            val loop = indexOfFirstInstructionOrThrow { opcode == Opcode.IF_NEZ }
            addInstructions(
                trailerCheck + 1,
                "if-eqz v$code, :next_block",
                ExternalLabel("next_block", getInstruction(loop)),
            )
        }
    }
}
