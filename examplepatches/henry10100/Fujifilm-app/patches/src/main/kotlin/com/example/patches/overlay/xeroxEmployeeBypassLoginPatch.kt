package com.example.patches.overlay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

val xeroxEmployeeBypassLoginPatch = bytecodePatch(
    name = "Bypass Login Check",
    description = "跳過員工資料查詢 App 的 Portal 登入檢查",
) {
    compatibleWith(
        Compatibility(
            name = "員工資料查詢",
            packageName = "com.xerox.mobility.employee",
        )
    )

    execute {
        val mainActivityClass = mutableClassDefBy("Lcom/xerox/mobility/employee/MainActivity;")

        // 1. 讓 doLogin() 直接返回，不再跳轉到 com.xerox.mobility.portal
        val doLoginMethod = mainActivityClass.methods.first { it.name == "doLogin" }
        doLoginMethod.addInstructions(0, "return-void")

        // 2. 在 onCreate() 找到 ProgressDialog.show("驗證中...") 的位置，
        //    改為直接設為已登入並呼叫 initView() 後返回
        val onCreateMethod = mainActivityClass.methods.first { it.name == "onCreate" }
        val instructions = onCreateMethod.implementation!!.instructions.toList()

        val progressDialogIndex = instructions.indexOfFirst { inst ->
            inst.opcode == Opcode.INVOKE_STATIC &&
                ((inst as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Landroid/app/ProgressDialog;" && ref.name == "show"
                } == true
        }

        if (progressDialogIndex != -1) {
            // 往前退 2 條指令（避開載入 "... " 與 "驗證中..." 字串的 const-string）
            val insertIndex = (progressDialogIndex - 2).coerceAtLeast(0)
            onCreateMethod.addInstructions(
                insertIndex,
                """
                const/4 v0, 0x1
                iput-boolean v0, p0, Lcom/xerox/mobility/employee/MainActivity;->valid:Z
                sput-boolean v0, Lcom/xerox/mobility/employee/util/Constant;->isLogin:Z
                invoke-direct {p0}, Lcom/xerox/mobility/employee/MainActivity;->initView()V
                return-void
                """.trimIndent()
            )
        }
    }
}
