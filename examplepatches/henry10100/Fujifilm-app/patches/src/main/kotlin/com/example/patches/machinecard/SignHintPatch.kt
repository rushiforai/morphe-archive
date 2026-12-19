package com.example.patches.machinecard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val executeBindingsFingerprint = fingerprint {
    returns("V")
    parameters()
    custom { method, classDef ->
        classDef.type == "Lcom/fujifilm/machineCard/databinding/FragmentSignBindingImpl;" &&
            method.name == "executeBindings"
    }
}

private val getSendEnableFingerprint = fingerprint {
    parameters()
    custom { method, classDef ->
        classDef.type == "Lcom/fujifilm/machineCard/main/viewModel/SignViewModel;" &&
            method.name == "getSendEnable"
    }
}

private val signClickObserverFingerprint = fingerprint {
    returns("V")
    parameters("Ljava/lang/Integer;")
    custom { method, classDef ->
        classDef.type == "Lcom/fujifilm/machineCard/main/fragment/SignFragment\$mClickObserver\$1;" &&
            method.name == "onChanged"
    }
}

val signHintPatch = bytecodePatch(
    name = "Unsigned Send Button Hint",
    description = "未簽名時點擊灰色的送出資料按鈕會跳出提示",
) {
    compatibleWith(
        Compatibility(
            name = "台灣富士軟片資訊保養卡",
            packageName = "com.fujifilm.machineCard",
        )
    )

    execute {
        // 1. 移除 FragmentSignBindingImpl.executeBindings() 裡的 btnSendData.setEnabled(z3)
        //    保留灰色背景，但讓按鈕維持可點擊
        executeBindingsFingerprint.method.apply {
            val instructions = implementation?.instructions ?: return@apply
            instructions.forEachIndexed { index, insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                if (ref?.name == "setEnabled") {
                    replaceInstruction(index, "nop")
                }
            }
        }

        // 2. 取得 SignViewModel.getSendEnable() 的實際回傳型別（LiveData 或 MutableLiveData）
        val sendEnableReturnType = getSendEnableFingerprint.method.returnType

        // 3. 在 SignFragment$mClickObserver$1.onChanged(Integer) 開頭攔截未簽名時的送出點擊
        signClickObserverFingerprint.method.addInstructions(
            0,
            """
                if-eqz p1, :continue
                invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I
                move-result v0
                const v1, 0x7f080060
                if-ne v0, v1, :continue

                iget-object v0, p0, Lcom/fujifilm/machineCard/main/fragment/SignFragment${'$'}mClickObserver${'$'}1;->this${'$'}0:Lcom/fujifilm/machineCard/main/fragment/SignFragment;
                invoke-static {v0}, Lcom/fujifilm/machineCard/main/fragment/SignFragment;->access${'$'}getMViewModel${'$'}p(Lcom/fujifilm/machineCard/main/fragment/SignFragment;)Lcom/fujifilm/machineCard/main/viewModel/SignViewModel;
                move-result-object v1
                invoke-virtual {v1}, Lcom/fujifilm/machineCard/main/viewModel/SignViewModel;->getSendEnable()$sendEnableReturnType
                move-result-object v1
                invoke-virtual {v1}, Landroidx/lifecycle/LiveData;->getValue()Ljava/lang/Object;
                move-result-object v1

                sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual {v2, v1}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-nez v1, :continue

                invoke-virtual {v0}, Lcom/fujifilm/machineCard/main/fragment/SignFragment;->requireContext()Landroid/content/Context;
                move-result-object v0
                const-string v1, "請先請客戶簽名或關閉願意簽名開關"
                const/4 v2, 0x0
                invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
                move-result-object v0
                invoke-virtual {v0}, Landroid/widget/Toast;->show()V
                return-void

                :continue
                nop
            """.trimIndent()
        )
    }
}
