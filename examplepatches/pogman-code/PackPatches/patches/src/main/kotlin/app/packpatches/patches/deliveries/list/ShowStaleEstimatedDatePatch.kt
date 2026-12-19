package app.packpatches.patches.deliveries.list

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.packpatches.patches.deliveries.shared.Constants.COMPATIBILITY_DELIVERIES
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val EXTENSION_CLASS = "Lapp/packpatches/extension/deliveries/StaleEstimatedDatePatch;"

@Suppress("unused")
val showStaleEstimatedDatePatch = patch(
    name = "Show past estimated dates",
    description = "Shows the estimated date in the delivery list also when it is past, as a negative value.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DELIVERIES)

    extendWith("extensions/extension.mpe")

    execute {
        DeliveryListItemFingerprint.method.apply {
            val instructions = instructions.toList()
            fun Instruction.calls(signature: String) =
                (this as? ReferenceInstruction)?.reference?.toString() == "LQ5/k;->$signature"
            fun indexOf(signature: String, from: Int = 0) =
                (from until instructions.size).firstOrNull { instructions[it].calls(signature) }
                    ?: throw PatchException("$signature not found")

            // kVarG.h(): is the estimated date not past.
            val upcoming = indexOf("h()Z")
            val estimated = (instructions[upcoming] as FiveRegisterInstruction).registerC
            val upcomingResult = (instructions[upcoming + 1] as OneRegisterInstruction).registerA
            // kVarG.f(inDays): the shown value; kVarG.d(): its spoken wording.
            val shown = indexOf("f(Z)Ljava/lang/String;", upcoming)
            val shownResult = (instructions[shown + 1] as OneRegisterInstruction).registerA
            val spoken = indexOf("d()Ljava/lang/String;", shown)
            val spokenResult = (instructions[spoken + 1] as OneRegisterInstruction).registerA
            if (listOf(upcoming, shown, spoken).any { instructions[it + 1].opcode !in setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT) }) {
                throw PatchException("Unexpected estimated date code")
            }

            // From the last to the first, so the indexes stay valid.
            addInstructions(
                spoken + 2,
                """
                    invoke-static { v$spokenResult, v$shownResult }, $EXTENSION_CLASS->description(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$spokenResult
                """
            )
            addInstructions(
                shown + 2,
                """
                    invoke-static { v$shownResult, v$estimated }, $EXTENSION_CLASS->signed(Ljava/lang/String;Ljava/util/Date;)Ljava/lang/String;
                    move-result-object v$shownResult
                """
            )
            addInstructions(
                shown,
                "invoke-static { v$estimated }, $EXTENSION_CLASS->alignPastDate(Ljava/util/Date;)V"
            )
            addInstructions(upcoming + 2, "const/4 v$upcomingResult, 0x1")
        }
    }
}
