package cv.nguoiquanli.nqlpatches.patches.tuya

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import cv.nguoiquanli.nqlpatches.patches.tuya.shared.Constants

private const val MANAGER = "Landroid/app/NotificationManager;"
private const val FILTER = "Lcv/nguoiquanli/nqlpatches/extension/tuya/AiReminders;"

val hideAiRemindersPatch = patch(
    name = "Hide AI reminders",
    description = "Filters Weekly Task Reminder and promotional notifications about Tuya AI.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_TUYA_SMART)
    category("Privacy")
    extendWith("extensions/extension.mpe")
    dependsOn(switchRow(Constants.AI_REMINDERS), settingsSwitchesPatch)
    execute {
        val owners = mutableSetOf<String>()
        classDefForEach { cls ->
            if (!cls.type.startsWith("Lcv/nguoiquanli/nqlpatches/") && cls.methods.any { method ->
                method.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == MANAGER && ref.name == "notify"
                } == true
            }) owners += cls.type
        }
        var count = 0
        for (owner in owners) for (method in mutableClassDefBy(owner).methods) {
            if (method.implementation == null) continue
            method.instructions.toList().forEachIndexed { i, ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                if (ref.definingClass != MANAGER || ref.name != "notify") return@forEachIndexed
                val args = ref.parameterTypes.joinToString("")
                if (args != "ILandroid/app/Notification;" && args != "Ljava/lang/String;ILandroid/app/Notification;") return@forEachIndexed
                val invoke = when {
                    ins is FiveRegisterInstruction && ins.opcode == Opcode.INVOKE_VIRTUAL -> {
                        val regs = listOf(ins.registerC,ins.registerD,ins.registerE,ins.registerF).take(ins.registerCount)
                        "invoke-static {" + regs.joinToString(", ") { "v$it" } + "}"
                    }
                    ins is RegisterRangeInstruction && ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE ->
                        "invoke-static/range {v${ins.startRegister} .. v${ins.startRegister + ins.registerCount - 1}}"
                    else -> return@forEachIndexed
                }
                method.replaceInstruction(i, "$invoke, $FILTER->post($MANAGER$args)V")
                count++
            }
        }
        require(count > 0) { "No Android notification posting sites found" }
    }
}
