package com.example.patches.overlay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val TARGET_PACKAGE_NAME = "com.xerox.service"
private const val DEBRIEF_ACTIVITY = "Lcom/xerox/service/ui/debrief/DebriefActivity;"

@Suppress("unused")
val debriefBackButtonPatch = bytecodePatch(
    name = "Debrief Back Button",
    description = "在日報作業畫面左上角顯示返回箭頭，點箭頭或按手機返回鍵皆直接回到行程管理詳情頁",
) {
    compatibleWith(
        Compatibility(
            packageName = TARGET_PACKAGE_NAME,
            name = "Xerox Service",
        )
    )

    execute {
        val debriefClass = mutableClassDefBy(DEBRIEF_ACTIVITY)

        // 1. 將 AppBarConfiguration.Builder(int[]) 的陣列替換為空陣列，使所有日報頁面都顯示左上角 ← 箭頭
        val onCreateMethod = debriefClass.methods.firstOrNull { it.name == "onCreate" }
            ?: throw PatchException("找不到 DebriefActivity.onCreate")

        val instructions = onCreateMethod.implementation?.instructions?.toList()
            ?: throw PatchException("無法讀取 DebriefActivity.onCreate 指令")

        val appBarIndex = instructions.indexOfFirst { inst ->
            if (inst.opcode != Opcode.INVOKE_DIRECT) return@indexOfFirst false
            val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroidx/navigation/ui/AppBarConfiguration\$Builder;" &&
                ref.name == "<init>" &&
                ref.parameterTypes == listOf("[I")
        }

        if (appBarIndex == -1) {
            throw PatchException("找不到 AppBarConfiguration.Builder(int[]) 呼叫點")
        }

        val arrayReg = (instructions[appBarIndex] as FiveRegisterInstruction).registerD
        onCreateMethod.addInstructions(
            appBarIndex,
            """
            const/4 v$arrayReg, 0x0
            new-array v$arrayReg, v$arrayReg, [I
            """.trimIndent(),
        )

        // 2. 新增 onSupportNavigateUp()：點擊左上角 ← 箭頭直接退出 DebriefActivity
        val onSupportNavigateUpMethod = ImmutableMethod(
            DEBRIEF_ACTIVITY,
            "onSupportNavigateUp",
            emptyList(),
            "Z",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                const/4 v0, 0x1
                return v0
                """.trimIndent(),
            )
        }
        debriefClass.methods.add(onSupportNavigateUpMethod)

        // 3. 新增 onBackPressed()：按手機返回鍵直接退出 DebriefActivity
        val onBackPressedMethod = ImmutableMethod(
            DEBRIEF_ACTIVITY,
            "onBackPressed",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(1),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
                """.trimIndent(),
            )
        }
        debriefClass.methods.add(onBackPressedMethod)
    }
}
