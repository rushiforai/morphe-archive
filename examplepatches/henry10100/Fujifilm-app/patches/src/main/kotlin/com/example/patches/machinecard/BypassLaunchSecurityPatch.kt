package com.example.patches.machinecard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private val launchOnCreateFingerprint = fingerprint {
    returns("V")
    parameters("Landroid/os/Bundle;")
    custom { method, classDef ->
        classDef.type == "Lcom/fujifilm/machineCard/launch/LaunchActivity;" &&
            method.name == "onCreate"
    }
}

val bypassLaunchSecurityPatch = bytecodePatch(
    name = "Bypass Launch Security Check",
    description = "略過重簽後查詢 Portal 觸發的 SecurityException 彈窗，直接依 taskNo 進入主畫面",
) {
    compatibleWith(
        Compatibility(
            name = "台灣富士軟片資訊保養卡",
            packageName = "com.fujifilm.machineCard",
        )
    )

    execute {
        val launchClass = launchOnCreateFingerprint.classDef
        val onCreateMethod = launchOnCreateFingerprint.method
        val classType = launchClass.type

        // 1. 新增私有方法 bypassSecurityCheck()：讀取 Intent 的 taskNo 寫入 AppInfo，並延遲 1 秒跳轉 MainActivity
        val bypassMethod = ImmutableMethod(
            classType,
            "bypassSecurityCheck",
            emptyList(),
            "V",
            AccessFlags.PRIVATE.value,
            null,
            null,
            // v0..v3 (4 個本地暫存器) + p0 (this) = 5
            ImmutableMethodImplementation(5, emptyList(), null, null),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    sget-object v0, Lcom/fujifilm/machineCard/util/AppInfo;->INSTANCE:Lcom/fujifilm/machineCard/util/AppInfo;
                    const-string v1, ""
                    invoke-virtual {p0}, Lcom/fujifilm/machineCard/launch/LaunchActivity;->getIntent()Landroid/content/Intent;
                    move-result-object v2
                    if-eqz v2, :set_task
                    invoke-virtual {v2}, Landroid/content/Intent;->getExtras()Landroid/os/Bundle;
                    move-result-object v2
                    if-eqz v2, :set_task
                    const-string v3, "taskNo"
                    invoke-virtual {v2, v3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v2
                    if-eqz v2, :set_task
                    move-object v1, v2

                    :set_task
                    invoke-virtual {v0, v1}, Lcom/fujifilm/machineCard/util/AppInfo;->setTaskNo(Ljava/lang/String;)V

                    new-instance v0, Landroid/os/Handler;
                    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
                    move-result-object v1
                    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

                    new-instance v1, Lcom/fujifilm/machineCard/launch/LaunchActivity${'$'}onCreate${'$'}3;
                    invoke-direct {v1, p0}, Lcom/fujifilm/machineCard/launch/LaunchActivity${'$'}onCreate${'$'}3;-><init>(Lcom/fujifilm/machineCard/launch/LaunchActivity;)V

                    const-wide/16 v2, 0x3e8
                    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
                    return-void
                """.trimIndent()
            )
        }
        launchClass.methods.add(bypassMethod)

        // 2. 在 catch (SecurityException) 裡的 printStackTrace() 後方直接呼叫 bypassSecurityCheck() 並 return
        val instructions = onCreateMethod.implementation?.instructions ?: return@execute
        val printStackTraceIndex = instructions.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Ljava/lang/SecurityException;" && ref.name == "printStackTrace"
        }

        if (printStackTraceIndex != -1) {
            onCreateMethod.addInstructions(
                printStackTraceIndex + 1,
                """
                    invoke-direct {p0}, $classType->bypassSecurityCheck()V
                    return-void
                """.trimIndent()
            )
        }
    }
}
