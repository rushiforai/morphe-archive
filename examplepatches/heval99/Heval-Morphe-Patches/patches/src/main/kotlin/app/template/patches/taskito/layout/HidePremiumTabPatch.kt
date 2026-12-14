package app.template.patches.taskito.layout

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TASKITO
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Taskito adds a "Premium" tab from the tab factory: the bottom-bar builder asks the feature
 * guard `u7.e$a.g(...)` whether the premium-tab feature is on, passes that boolean to
 * `c0$a.f(Z, String)` and iterates the returned tab list. 26.12.2 moved the "premium" tab route
 * out of the builder into that factory, so the old route-string guard no longer exists.
 *
 * The patch forces the feature-guard result false at the builder call site; the factory then
 * omits the Premium tab, as it does for every user outside the feature. The rest of the builder
 * (Timeline, the user's tabs, More, the "base_activity" listener) is unchanged.
 */
@Suppress("unused")
val hidePremiumTabPatch = bytecodePatch(
    name = "Hide Premium tab",
    description = "Hides the Premium tab in the bottom bar.",
) {
    compatibleWith(COMPATIBILITY_TASKITO)

    execute {
        BottomNavigationBuilderFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val guard = instructions.indexOfFirst { instruction ->
                val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                instruction.opcode == Opcode.INVOKE_STATIC && call?.returnType == "Z" &&
                    call.parameterTypes.isNotEmpty()
            }
            if (guard < 0) throw PatchException("No Boolean feature guard in $definingClass.$name")
            val moveResult = instructions.getOrNull(guard + 1)
            if (moveResult?.opcode != Opcode.MOVE_RESULT) {
                throw PatchException("The feature guard in $definingClass.$name is not followed by move-result")
            }
            val register = (moveResult as OneRegisterInstruction).registerA
            requireNoBranchTargetAt(guard + 2, "Hide Premium tab")
            val const = if (register < 16) "const/4" else "const/16"
            addInstructionChecked(guard + 2, "$const v$register, 0x0")
        }
    }
}
