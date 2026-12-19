package app.packpatches.patches.deliveries.sort

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.packpatches.patches.deliveries.shared.Constants.COMPATIBILITY_DELIVERIES
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val sortByLastStatusPatch = patch(
    name = "Sort by last status",
    description = "With the \"By last status\" sort, also sorts the deliveries without status after the others: " +
        "by estimated date (nearest first in descending order), then by creation.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DELIVERIES)

    extendWith("extensions/extension.mpe")

    execute {
        DeliveryListQueryFingerprint.method.apply {
            val instructions = instructions.toList()
            // The sort field is latestStatus.<status date>: the last read of the status date field.
            val dateIndex = instructions.indexOfLast {
                val field = (it as? ReferenceInstruction)?.reference as? FieldReference
                it.opcode == Opcode.SGET_OBJECT && field?.definingClass == "LR5/l;" && field.name == "j"
            }
            if (dateIndex < 0) throw PatchException("Status date field not found")
            val resultIndex = (dateIndex until instructions.size).firstOrNull {
                instructions[it].opcode == Opcode.MOVE_RESULT_OBJECT
            } ?: throw PatchException("Sort field not found")
            // The sort direction: the register tested right after (if-eqz ascending).
            val branch = instructions[resultIndex + 1]
            if (branch.opcode != Opcode.IF_EQZ) throw PatchException("Sort direction not found")

            val field = (instructions[resultIndex] as OneRegisterInstruction).registerA
            val ascending = (branch as OneRegisterInstruction).registerA
            addInstructions(
                resultIndex + 1,
                """
                    invoke-static { v$field, v$ascending }, Lapp/packpatches/extension/deliveries/LastStatusSortPatch;->orderField(Ljava/lang/Object;Z)Ljava/lang/Object;
                    move-result-object v$field
                    check-cast v$field, LJ5/m;
                """
            )
        }
    }
}
