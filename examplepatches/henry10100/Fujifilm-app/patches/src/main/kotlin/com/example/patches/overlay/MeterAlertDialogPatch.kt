package com.example.patches.overlay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TARGET_PACKAGE_NAME = "com.xerox.service"
private const val ACTIVITY_METER_CLICK = "Lcom/xerox/service/ui/home/ActivityMeter\$1;"

@Suppress("unused")
val meterAlertDialogPatch = bytecodePatch(
    name = "Meter Error AlertDialog",
    description = "將抄錶檢核失敗的 Toast 改為可完整顯示多行的 AlertDialog",
    default = true,
) {
    compatibleWith(
        Compatibility(
            packageName = TARGET_PACKAGE_NAME,
            name = "Xerox Service",
        ),
    )

    execute {
        val clickClass = mutableClassDefBy(ACTIVITY_METER_CLICK)
        val onClickMethod = clickClass.methods.firstOrNull { it.name == "onClick" }
            ?: throw PatchException("找不到 ActivityMeter\$1.onClick")

        val impl = onClickMethod.implementation
            ?: throw PatchException("找不到 ActivityMeter\$1.onClick 實作")

        val instructions = impl.instructions.toList()

        // 定位最後一組 Toast.makeText(Context, CharSequence, int) 與對應的 Toast.show()
        var makeTextIndex = -1
        var msgReg = ""
        var showIndex = -1

        instructions.forEachIndexed { index, inst ->
            if (inst.opcode == Opcode.INVOKE_STATIC || inst.opcode == Opcode.INVOKE_STATIC_RANGE) {
                val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
                if (ref?.definingClass == "Landroid/widget/Toast;" && ref.name == "makeText") {
                    val five = inst as? FiveRegisterInstruction
                    if (five != null && five.registerCount >= 2) {
                        makeTextIndex = index
                        msgReg = "v${five.registerD}"
                    }
                }
            }
            if (index > makeTextIndex && makeTextIndex != -1) {
                val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
                if (ref?.definingClass == "Landroid/widget/Toast;" && ref.name == "show") {
                    showIndex = index
                }
            }
        }

        if (makeTextIndex == -1 || showIndex == -1 || msgReg.isEmpty()) {
            throw PatchException("找不到 ActivityMeter\$1.onClick 的 Toast.makeText / show")
        }

        // 一次移除 makeText、move-result-object 與 show，避免殘留孤立的 move-result-object
        val removeCount = showIndex - makeTextIndex + 1
        onClickMethod.removeInstructions(makeTextIndex, removeCount)

        // 改用 v1..v4，保留原本存放錯誤訊息的 v0 (msgReg) 不被覆蓋
        onClickMethod.addInstructions(
            makeTextIndex,
            """
            iget-object v1, p0, $ACTIVITY_METER_CLICK->this${'$'}0:Lcom/xerox/service/ui/home/ActivityMeter;
            new-instance v2, Landroid/app/AlertDialog${'$'}Builder;
            invoke-direct {v2, v1}, Landroid/app/AlertDialog${'$'}Builder;-><init>(Landroid/content/Context;)V
            const-string v3, "抄錶檢核提醒"
            invoke-virtual {v2, v3}, Landroid/app/AlertDialog${'$'}Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog${'$'}Builder;
            invoke-virtual {v2, $msgReg}, Landroid/app/AlertDialog${'$'}Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog${'$'}Builder;
            const-string v3, "確定"
            const/4 v4, 0x0
            invoke-virtual {v2, v3, v4}, Landroid/app/AlertDialog${'$'}Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface${'$'}OnClickListener;)Landroid/app/AlertDialog${'$'}Builder;
            const/4 v3, 0x0
            invoke-virtual {v2, v3}, Landroid/app/AlertDialog${'$'}Builder;->setCancelable(Z)Landroid/app/AlertDialog${'$'}Builder;
            invoke-virtual {v2}, Landroid/app/AlertDialog${'$'}Builder;->show()Landroid/app/AlertDialog;
            """.trimIndent(),
        )
    }
}
