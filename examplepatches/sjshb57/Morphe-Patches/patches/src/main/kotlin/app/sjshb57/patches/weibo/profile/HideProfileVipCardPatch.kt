package app.sjshb57.patches.weibo.profile

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.sjshb57.patches.weibo.weiboMethod
import app.sjshb57.patches.weibo.referenceIndices
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideWeiboProfileVipCardPatch = patch(
    name = "Hide Profile VIP Card",
    description = "Hides the VIP promotion card on the profile page.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Profile")

    execute {
        val method = weiboMethod("ui/mainprofile/MainProfileViewModel", "displayCards(Ljava/util/List;)V")
        val setting = (method.referenceIndices(Opcode.CONST_STRING, "BOOL_VIP_LEAD") +
            method.referenceIndices(Opcode.CONST_STRING_JUMBO, "BOOL_VIP_LEAD")).single()
        val instructions = method.implementation!!.instructions
        val load = (setting + 1 until minOf(setting + 9, instructions.size)).first { index ->
            val instruction = instructions[index]
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                reference?.definingClass == "Lcom/weico/international/activity/v4/SettingNative;" &&
                reference.name == $$"loadBoolean$default" && reference.returnType == "Z"
        }
        val result = instructions[load + 1]
        val branch = instructions[load + 2]
        check(result.opcode == Opcode.MOVE_RESULT && branch.opcode == Opcode.IF_NEZ &&
            (result as OneRegisterInstruction).registerA == (branch as OneRegisterInstruction).registerA)
        method.removeInstruction(load + 2)
    }
}
