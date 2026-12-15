package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

val hideAiTabPatch = patch(
    name = "Hide AI tab",
    description = "Hides the AI button in bottom navigation and lets the remaining tabs distribute their width equally.",
    default = true,
) {
    category("\u200BAppearance & Interface")
    compatibleWith(homeUiCompatibility)
    execute {
        val method = resolveUi("Lcom/ants360/yicamera/activity/MainActivity;", "initView", 5, 2)
        val instructions = method.implementation!!.instructions
        val matches = instructions.withIndex().filter { (_, instruction) ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC &&
                ref?.definingClass == "Lcom/ants360/yicamera/config/u;" &&
                ref.name == "O" && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
        }
        val index = matches.singleOrNull()?.index
            ?: throw PatchException("[YI UI] Expected exactly one AI visibility gate in MainActivity.initView")
        val result = instructions.getOrNull(index + 1) as? OneRegisterInstruction
            ?: throw PatchException("[YI UI] Missing AI visibility result")
        if (index != 40 || result.opcode != Opcode.MOVE_RESULT || result.registerA != 0 ||
            instructions.getOrNull(index + 3)?.opcode != Opcode.IF_EQZ)
            throw PatchException("[YI UI] Unexpected AI visibility branch")
        // activity_main.xml declares both ivTabAi and overlay spacer vProSecurity GONE.
        // Skip only the branch making them visible and installing the AI click listener.
        // Keep the original config function and all AI/alert feature flags intact elsewhere.
        // The other tab containers already have width=0dp, weight=1, so GONE redistributes width.
        method.replaceInstruction(index + 1, "const/4 v0, 0x0")
        homeUiLog.info("[YI UI] AI tab and its overlay spacer remain GONE; native weighted layout retained")
    }
}
