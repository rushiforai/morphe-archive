package app.dutchpharaoh.patches.gearslip.waze

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/WazeMapControlsPatch;"

/**
 * Removes Waze's sound button from the top row and keeps its place at the right end free, so the
 * other buttons stay where they were and Waze's trip bar (De-Waze "Alerts bar") can start in that
 * corner.
 */
@Suppress("unused")
val wazeHideSoundButtonPatch = patch(
    name = "Waze hide sound button",
    description = "Removes Waze's sound button from the top row. Its place stays free, so the other " +
        "buttons don't move and Waze's trip bar can start in the top-right corner.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    dependsOn(wazeMapButtonsPatch)

    execute {
        RightEdgeControlsFingerprint.method.apply {
            // Keep the sound button's place free: pad the end of the top row's modifier.
            // The row's modifier is materialized right after its measure policy.
            val rowPolicyIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.let {
                        it.definingClass == "Landroidx/compose/foundation/layout/RowKt;" &&
                            it.name == "rowMeasurePolicy"
                    } == true
            }
            if (rowPolicyIndex < 0) throw PatchException("rowMeasurePolicy not found")

            val materializeIndex = (rowPolicyIndex + 1 until instructions.size).firstOrNull { index ->
                val instruction = getInstruction(index)
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.name == "materializeModifier"
            } ?: throw PatchException("Row modifier not found")

            val moveResultIndex = materializeIndex + 1
            if (getInstruction(moveResultIndex).opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Unexpected instruction after materializeModifier")
            }
            val modifierRegister = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA

            addInstructions(
                moveResultIndex + 1,
                """
                    invoke-static/range { v$modifierRegister .. v$modifierRegister }, $EXTENSION_CLASS->topRowModifier(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$modifierRegister
                    check-cast v$modifierRegister, Landroidx/compose/ui/Modifier;
                """,
            )

            // Before the strips are reworked (the "Waze map buttons" code at the start).
            addInstruction(0, "invoke-static { }, $EXTENSION_CLASS->enableHideSound()V")
        }
    }
}
