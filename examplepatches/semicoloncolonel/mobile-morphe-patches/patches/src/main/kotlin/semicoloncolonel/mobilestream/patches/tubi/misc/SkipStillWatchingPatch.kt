package semicoloncolonel.mobilestream.patches.tubi.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import semicoloncolonel.mobilestream.patches.tubi.shared.Constants

// Tubi 10.48.0 asks "Are you still watching?" (auto_play_prompt_message)
// before it autoplays the next title. The autoplay handler receives an
// AutoplayNextContentState.Show and, unless the user touched the player since
// the last check, compares the time since then with a limit (a server value,
// 18,000 seconds when there is none). Past the limit it builds the prompt
// dialog from arg_title, arg_message, arg_left_button_text, and
// arg_right_button_text.
//
// The limit is read once, right before that comparison:
//     iget-wide vLimit, vGate, <limit>
//     cmp-long vResult, vElapsed, vLimit
// The patch sets vLimit to Long.MAX_VALUE after the read, so the elapsed time
// is never past it and autoplay goes on.

private const val SHOW_STATE = "Lcom/tubitv/core/api/models/AutoplayNextContentState\$Show;"

internal object AutoplayPromptFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("arg_title", "arg_message", "arg_left_button_text", "arg_right_button_text"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.INSTANCE_OF &&
                ((instruction as ReferenceInstruction).reference as TypeReference).type == SHOW_STATE
        } == true
    },
)

@Suppress("unused")
val skipStillWatchingPatch = bytecodePatch(
    name = "Skip Are you still watching (experimental)",
    description = "Stops the prompt that pauses autoplay after a long time without touching the player. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.PLAYER_FEATURES_COMPATIBILITY)

    execute {
        val method = AutoplayPromptFingerprint.method
        val instructions = method.implementation!!.instructions.toList()
        val compares = instructions.indices.filter { index ->
            instructions[index].opcode == Opcode.CMP_LONG &&
                instructions.getOrNull(index - 1)?.opcode == Opcode.IGET_WIDE &&
                instructions.getOrNull(index - 2)?.opcode in setOf(Opcode.SUB_LONG_2ADDR, Opcode.SUB_LONG)
        }
        val compare = compares.singleOrNull()
            ?: throw PatchException("Expected one still-watching time check, found ${compares.size}")

        val limit = (instructions[compare - 1] as TwoRegisterInstruction).registerA
        method.addInstruction(compare, "const-wide v$limit, 0x7fffffffffffffffL")
    }
}
