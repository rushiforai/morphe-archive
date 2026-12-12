package semicoloncolonel.mobilestream.patches.starz.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.starz.shared.Constants

// Starz 6.12.3 counts the episodes it plays in a row without input. When the
// count is above the partner property "AutoRollEpisodeLimit" (3 when the
// server sends none), the player shows StillWatchingDialog ("Are you still
// watching?") instead of the next episode, and the playback operation stops
// the same way. Both read the limit with Entity.j0(default, key).
//
// Every read of that key is followed by the int result now being set to
// Integer.MAX_VALUE, so the count never passes it.

private const val LIMIT_KEY = "AutoRollEpisodeLimit"

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isLimitKey() =
    opcode == Opcode.CONST_STRING &&
        ((this as ReferenceInstruction).reference as StringReference).string == LIMIT_KEY

@Suppress("unused")
val skipStillWatchingPatch = bytecodePatch(
    name = "Skip Are you still watching (experimental)",
    description = "Stops the prompt that pauses autoplay after a few episodes in a row. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.PLAYER_FEATURES_COMPATIBILITY)

    execute {
        var reads = 0
        forEachMatchingMethod(
            classFilter = { true },
            methodFilter = { method -> method.implementation?.instructions?.any { it.isLimitKey() } == true },
        ) { method ->
            val instructions = method.instructions.toList()
            instructions.indices.filter { instructions[it].isLimitKey() }.asReversed().forEach { keyIndex ->
                val result = (keyIndex + 1 until instructions.size).firstOrNull {
                    instructions[it].opcode == Opcode.MOVE_RESULT
                } ?: throw PatchException("$LIMIT_KEY read has no result in ${method.definingClass}")
                val register = (instructions[result] as OneRegisterInstruction).registerA
                method.addInstruction(result + 1, "const v$register, 0x7fffffff")
                reads++
            }
        }
        if (reads == 0) throw PatchException("$LIMIT_KEY is not read in this build")
    }
}
