package com.example.patches.bytecode

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.example.patches.overlay.customResourceOverlayPatch

private const val TARGET_PACKAGE_NAME = "com.xerox.service"

private val notificationsListAdapterGetViewFingerprint = fingerprint {
    returns("Landroid/view/View;")
    parameters("I", "Landroid/view/View;", "Landroid/view/ViewGroup;")
    strings("MESSAGE_TYPE", "FXTW_SR", "GCM_MESSAGE")
    custom { method, classDef ->
        classDef.type == "Lcom/xerox/service/ui/notifications/NotificationsFragment\$ListAdapter;" &&
            method.name == "getView"
    }
}

@Suppress("unused")
val noticeLargeDarkModePatch = bytecodePatch(
    name = "Notice Large Dark Mode",
    description = "修正大型零件通知列表 (NotificationsFragment\$ListAdapter) 深／淺色字色並移除客戶名稱前多餘冒號",
) {
    compatibleWith(
        Compatibility(
            packageName = TARGET_PACKAGE_NAME,
            name = "Xerox Service",
        )
    )

    dependsOn(customResourceOverlayPatch)

    execute {
        val getViewMethod = notificationsListAdapterGetViewFingerprint.method
        val implementation = getViewMethod.implementation!!

        // 1. 修正深／淺色模式文字顏色
        val colorPairs = mapOf(
            -0xbfbfc0 to (-0xe3e3e2 to -0x1),       // 一般通知：深炭黑 (#FF1C1C1E) / 純白 (#FFFFFFFF)
            -0xcb3004 to (-0xff9934 to -0x9b4a0a),  // FXTW_SR 通知：深藍 (#FF0066CC) / 亮天藍 (#FF64B5F6)
        )

        val targets = implementation.instructions.mapIndexedNotNull { index, inst ->
            if (inst.opcode == Opcode.CONST && inst is WideLiteralInstruction) {
                val literal = inst.wideLiteral.toInt()
                val pair = colorPairs[literal]
                if (pair != null) index to pair else null
            } else {
                null
            }
        }.sortedByDescending { it.first }

        require(targets.isNotEmpty()) {
            "在 NotificationsFragment\$ListAdapter.getView 中找不到預期的色碼常數"
        }

        targets.forEachIndexed { idx, (instIndex, colors) ->
            val (lightColor, darkColor) = colors
            val labelSuffix = "notif_$idx"
            val beforeCount = implementation.instructions.size

            getViewMethod.addInstructionsWithLabels(
                instIndex,
                """
                iget-object v1, p0, Lcom/xerox/service/ui/notifications/NotificationsFragment${'$'}ListAdapter;->this${'$'}0:Lcom/xerox/service/ui/notifications/NotificationsFragment;
                invoke-virtual {v1}, Landroidx/fragment/app/Fragment;->getResources()Landroid/content/res/Resources;
                move-result-object v1
                invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
                move-result-object v1
                iget v1, v1, Landroid/content/res/Configuration;->uiMode:I
                and-int/lit8 v1, v1, 0x30
                const/16 v2, 0x20
                if-ne v1, v2, :use_light_$labelSuffix
                const v1, $darkColor
                goto :done_$labelSuffix
                :use_light_$labelSuffix
                const v1, $lightColor
                :done_$labelSuffix
                nop
                """.trimIndent(),
            )

            val insertedCount = implementation.instructions.size - beforeCount
            getViewMethod.removeInstruction(instIndex + insertedCount)
        }

        // 2. 移除「:客戶名稱:」前面多餘的冒號（在 replaceAll(" ", "\n") 與 move-result-object v3 之後插入）
        val replaceAllIndex = implementation.instructions.indexOfFirst { inst ->
            inst.opcode == Opcode.INVOKE_VIRTUAL &&
                inst is ReferenceInstruction &&
                (inst.reference as? MethodReference)?.let {
                    it.definingClass == "Ljava/lang/String;" && it.name == "replaceAll"
                } == true
        }

        if (replaceAllIndex != -1) {
            getViewMethod.addInstructions(
                replaceAllIndex + 2,
                """
                const-string v6, ":客戶名稱:"
                const-string v4, "客戶名稱:"
                invoke-virtual {v3, v6, v4}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
                move-result-object v3
                const-string v4, "\n"
                """.trimIndent(),
            )
        }
    }
}
