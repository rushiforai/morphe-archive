package app.sjshb57.patches.weibo.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.weibo.referenceIndices
import app.sjshb57.patches.weibo.requireReference
import app.sjshb57.patches.weibo.weiboMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hideSettingsPromotionsPatch = patch(
    name = "Hide Settings Promotions",
    description = "Hides Recommend to friends and Rate us from the settings page.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Settings")

    execute {
        val method = weiboMethod("ui/setting/SettingVM", "<init>()V")
        val type = "Lcom/weico/international/ui/setting/SettingType;"
        val add = "Ljava/util/Collection;->add(Ljava/lang/Object;)Z"
        val instructions = method.implementation!!.instructions
        val index = method.referenceIndices(Opcode.SGET_OBJECT, "$type->Ext:$type").single {
            instructions.getOrNull(it + 1)?.opcode == Opcode.IF_EQ &&
                instructions.getOrNull(it + 2)?.opcode == Opcode.INVOKE_INTERFACE
        }
        method.requireReference(index + 2, Opcode.INVOKE_INTERFACE, add)
        check(instructions[index + 3].opcode == Opcode.GOTO || instructions[index + 3].opcode == Opcode.GOTO_16)
        val enumRegister = (instructions[index] as OneRegisterInstruction).registerA
        val comparison = instructions[index + 1] as TwoRegisterInstruction
        val itemType = if (comparison.registerA == enumRegister) comparison.registerB else {
            check(comparison.registerB == enumRegister)
            comparison.registerA
        }
        val call = instructions[index + 2] as FiveRegisterInstruction
        val list = call.registerC
        val item = call.registerD
        check(enumRegister != list && enumRegister != item && itemType != list && itemType != item)
        method.replaceInstruction(index + 2, "sget-object v$enumRegister, $type->Recommend:$type")
        method.addInstructions(index + 3, """
            if-eq v$itemType, v$enumRegister, :skip
            sget-object v$enumRegister, $type->ScoreMe:$type
            if-eq v$itemType, v$enumRegister, :skip
            invoke-interface {v$list, v$item}, $add
            :skip
        """.trimIndent())
    }
}
