package app.morphe.patches.nicovideo.player

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Smooth comment rendering, v2.
 *
 * How comment motion actually works in this app (all verified in DEX):
 * the CommentCanvas (Compose) draws comments laid out by the renderer
 * (c11/pe0/at1). After each draw, an OnDrawFinish callback schedules the
 * next position update on a Handler with
 *     postDelayed(updateRunnable, 8 - drawElapsedMs)
 * i.e. it pads every cycle to 8 ms measured from the END of the draw.
 * The padded request then still has to wait for the next vsync to be
 * presented, so whenever the padding pushes the request past a vsync
 * boundary a whole frame is dropped: the effective comment rate degrades
 * to roughly half the display rate with judder (about 60 fps at 120 Hz,
 * about 30 fps at 60 Hz).
 *
 * v1 of this patch throttled a different ticker (the player UI position
 * state used by the seek bar), which does not drive the comment loop and
 * had no visible effect.
 *
 * v2 changes the pacer budget from 8 ms to 0 ms: the next update is
 * requested immediately after each draw, and the Compose frame clock /
 * vsync becomes the only pacing, so comments update every display frame.
 */
@Suppress("unused")
val smoothCommentRenderingPatch = patch(
    name = "Smooth comment rendering",
    description = "Makes the scrolling of comments smoother.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    execute {
        val method = DrawFinishPacerFingerprint.method
        val instructions = method.implementation!!.instructions
        val anchor = instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            reference?.definingClass ==
                "Ljp/nicovideo/android/ui/widget/video/NicoVideoPlayerView;" &&
                reference.name == "x"
        }
        if (anchor < 0) throw PatchException("pacer anchor (NicoVideoPlayerView.x) not found")
        val index = (anchor..minOf(anchor + 40, instructions.size - 1)).firstOrNull { i ->
            val instruction = instructions[i]
            instruction.opcode == Opcode.CONST_WIDE_16 &&
                (instruction as WideLiteralInstruction).wideLiteral == 8L
        } ?: throw PatchException("pacer budget const-wide/16 8 not found near anchor")
        val register = (instructions[index] as OneRegisterInstruction).registerA
        method.replaceInstruction(index, "const-wide/16 v$register, 0x0")
    }
}
