package app.brokenn.patches.jiohotstar.ui.navbar

import app.brokenn.patches.jiohotstar.misc.settings.openBrokennSettingsPatch
import app.brokenn.patches.jiohotstar.shared.Constants.COMPATIBILITY_JIOHOTSTAR
import app.brokenn.patches.jiohotstar.shared.enableStatus
import app.brokenn.patches.shared.firstInstructionIndex
import app.brokenn.patches.shared.instructionIndices
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val NAV_HOOK_CLASS = "Lapp/brokenn/extension/jiohotstar/navbar/NavHook;"
private const val LIST_FIELD_READ = "Lkf/r;->a:Ljava/util/List;"
private const val LIST_WRAP_CALL = "Lkf/q;->c("

private fun staticHookCall(register: Int, method: String): String =
    if (register <= 15) {
        "invoke-static {v$register}, $NAV_HOOK_CLASS->$method(Ljava/lang/Object;)V"
    } else {
        "invoke-static/range {v$register .. v$register}, $NAV_HOOK_CLASS->$method(Ljava/lang/Object;)V"
    }

@Suppress("unused")
val navTabsPatch = bytecodePatch(
    name = "Customize navigation bar",
    description = "Hides and reorders buttons in the bottom navigation bar."
) {
    compatibleWith(COMPATIBILITY_JIOHOTSTAR)

    dependsOn(openBrokennSettingsPatch)

    execute {
        enableStatus("navbar")

        var hooked = false

        val renderMethod = runCatching { NavRenderFingerprint.method }.getOrNull()
        if (renderMethod != null) {
            val listReadIndex = renderMethod.firstInstructionIndex { ins ->
                ins.opcode.name == "iget-object" &&
                    (ins as? ReferenceInstruction)?.reference?.toString()
                        ?.contains(LIST_FIELD_READ) == true
            }
            if (listReadIndex >= 0) {
                val listReg = renderMethod
                    .getInstruction<TwoRegisterInstruction>(listReadIndex).registerA
                renderMethod.addInstruction(
                    listReadIndex + 1,
                    staticHookCall(listReg, "processNavItems")
                )
                hooked = true
            }
        }

        val assemblerMethod = runCatching { NavItemsAssemblerFingerprint.method }.getOrNull()
        if (assemblerMethod != null) {
            val wrapIndices = assemblerMethod.instructionIndices { ins ->
                (ins.opcode.name == "invoke-static" || ins.opcode.name == "invoke-static/range") &&
                    (ins as? ReferenceInstruction)?.reference?.toString()
                        ?.contains(LIST_WRAP_CALL) == true
            }

            for (index in wrapIndices.sortedDescending()) {
                val argumentRegister = when (val invoke = assemblerMethod.getInstruction<Instruction>(index)) {
                    is FiveRegisterInstruction -> invoke.registerC
                    is RegisterRangeInstruction -> invoke.startRegister
                    else -> throw IllegalStateException(
                        "Customize navigation bar: unexpected invoke format at $index in ${assemblerMethod.name}"
                    )
                }
                assemblerMethod.addInstruction(index, staticHookCall(argumentRegister, "applyNavItems"))
            }
            if (wrapIndices.isNotEmpty()) hooked = true
        }

        require(hooked) { "Customize navigation bar: no navigation hook point found" }
    }
}
