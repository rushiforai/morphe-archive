package app.sjshb57.patches.weibo.home

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.referenceIndices
import app.sjshb57.patches.weibo.weiboMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val defaultWeiboHomeTabPatch = patch(
    name = "Default Home Tab",
    description = "Opens the Recommendations tab by default when available.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Home")

    execute {
        val method = weiboMethod("ui/maintab/MainTabFragment", "preferredTab()I")
        val defaults = method.referenceIndices(Opcode.IGET, "${method.definingClass}->DEFAULT_TAB:I")
        val instructions = method.implementation!!.instructions
        check(defaults.size == 2)
        val index = defaults.first()
        val register = (instructions[index] as TwoRegisterInstruction).registerA
        check(instructions[index + 1].opcode == Opcode.RETURN &&
            (instructions[index + 1] as OneRegisterInstruction).registerA == register)
        method.replaceInstruction(index, "const/16 v$register, 0x1")
    }
}
