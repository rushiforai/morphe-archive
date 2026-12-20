package app.woyken.patches.reolink

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TOP_CONTROL = "Lcom/android/bc/player/playerv2/view/PlayerControlLayerTopControlView;"

/**
 * The bell in the PlayerV2 ("Fluent") top bar is the manual-alarm entry. It is
 * built programmatically and appended to the top control row:
 *
 *   getLlPlayerToolManualAlarmEntry() -> LinearLayout.addView(view)
 *
 * Replace that one addView with nop. The other top-bar controls (multi-view,
 * settings, more) stay in place.
 */
@Suppress("unused")
val hideAlarmBell = bytecodePatch(
    name = "Hide alarm bell",
    description = "Removes the manual-alarm bell button from the PlayerV2 live view top bar.",
    default = true,
) {
    compatibleWith(REOLINK)

    execute {
        val topControl = mutableClassDefBy(TOP_CONTROL)
        val method = topControl.methods.single { candidate ->
            candidate.name == "controlLinearLayout_delegate\$lambda\$43" &&
                candidate.returnType == "Landroid/widget/LinearLayout;"
        }
        val instructions = method.implementation!!.instructions.toList()

        val getterIndex = instructions.indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "getLlPlayerToolManualAlarmEntry"
        }
        check(getterIndex >= 0) { "manual alarm entry getter not found" }

        val addIndex = (getterIndex + 1..minOf(getterIndex + 12, instructions.lastIndex)).firstOrNull { index ->
            val instruction = instructions[index]
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == "Landroid/widget/LinearLayout;" && ref.name == "addView"
        } ?: error("manual alarm addView not found")

        method.replaceInstruction(addIndex, "nop")
    }
}
