package io.github.brycekrispy9.messagespatches

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PERMANENT_SNOOZE_TITLE = 0x7f150df6
private const val TIMED_SNOOZE_TITLE = 0x7f15160f

@Suppress("unused")
val hideAlwaysSnoozed = patch(
    name = "Hide Always snoozed banner",
    description = "Hides the in-chat banner for indefinitely snoozed conversations.",
    default = false,
) {
    compatibleWith(messagesTarget)

    execute {
        checkMessagesBuild()
        val provider = mutableClassDefBy("Lawlc;").methods.single {
            it.name == "c" && it.parameterTypes == listOf("Lbbua;", "Lhefw;") &&
                it.returnType == "Ljava/lang/Object;"
        }
        val instructions = provider.implementation!!.instructions
        val title = instructions.withIndex().single {
            (it.value as? NarrowLiteralInstruction)?.narrowLiteral == PERMANENT_SNOOZE_TITLE
        }.index
        check(instructions.any {
            (it as? NarrowLiteralInstruction)?.narrowLiteral == TIMED_SNOOZE_TITLE
        } && instructions.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "snooze_banner"
        } && provider.getInstruction(title - 1).opcode == Opcode.IGET_OBJECT &&
            provider.getInstruction(title + 1).opcode == Opcode.INVOKE_VIRTUAL &&
            provider.getInstruction(title + 2).opcode == Opcode.MOVE_RESULT_OBJECT &&
            provider.getInstruction(title + 3).opcode == Opcode.INVOKE_VIRTUAL &&
            provider.getInstruction(title + 4).opcode == Opcode.MOVE_OBJECT) {
            "Could not identify the permanent snooze banner branch."
        }

        // The permanent branch is a jump target. Keep its label on the first replacement.
        // The timed branch jumps past these instructions to create its banner as before.
        provider.replaceInstruction(title - 1, "const/4 v1, 0x0")
        provider.replaceInstruction(title, "return-object v1")
        provider.removeInstructions(title + 1, 3)
    }
}
