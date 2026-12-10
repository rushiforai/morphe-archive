/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

@Suppress("unused")
val chatAvatarCometPatch = patch(
    name = "Chat avatar comet",
    description = "Draws a customizable animated glowing comet border around avatars in chats and the conversation list.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CHAT_AVATAR_COMET)

        val chatRow = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatRow;")
        val drawRow = chatRow.methods.single {
            it.name == "onDraw" && it.parameterTypes == listOf("Landroid/graphics/Canvas;") && it.returnType == "V"
        }
        val drawRowInsns = drawRow.implementation!!.instructions.toList()
        val restoreIndex = drawRowInsns.indices.single {
            (drawRowInsns[it] as? ReferenceInstruction)?.reference?.toString() == "Landroid/graphics/Canvas;->restore()V"
        }
        val restoreCall = drawRowInsns[restoreIndex] as FiveRegisterInstruction
        check(restoreCall.registerCount == 1 && restoreCall.registerC == 2) {
            "Unexpected Canvas.restore() register in ChatRow.onDraw"
        }
        drawRow.replaceInstruction(
            restoreIndex,
            "invoke-static {v1, v2}, $CHAT_AVATAR_COMET->drawRowAvatarAndRestore(Landroid/view/View;Landroid/graphics/Canvas;)V",
        )

        val normalRow = mutableClassDefBy("Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;")
        val createRow = normalRow.methods.single { it.name == "V" && it.returnType == "Lt3h;" }
        val createInsns = createRow.implementation!!.instructions.toList()
        val setAvatarIdx = createInsns.indices.single {
            (createInsns[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;->setMAvatar(Lhx0;)V"
        }
        val setAvatarCall = createInsns[setAvatarIdx] as FiveRegisterInstruction
        check(setAvatarCall.registerCount == 2)
        createRow.addInstructions(
            setAvatarIdx + 1,
            "invoke-static {v${setAvatarCall.registerC}, v${setAvatarCall.registerD}}, " +
                "$CHAT_AVATAR_COMET->markListAvatar(Landroid/view/View;Ljava/lang/Object;)V",
        )

        val avatarModule = mutableClassDefBy("Lhx0;")
        val drawAvatar = avatarModule.methods.single {
            it.name == "t" && it.parameterTypes == listOf("Landroid/graphics/Canvas;") && it.returnType == "V"
        }
        val avatarInsns = drawAvatar.implementation!!.instructions.toList()
        val drawChildrenIdx = avatarInsns.indices.single {
            (avatarInsns[it] as? ReferenceInstruction)?.reference?.toString() == "Lddc;->t(Landroid/graphics/Canvas;)V"
        }
        check(drawAvatar.implementation!!.registerCount == 9)
        drawAvatar.addInstructions(
            drawChildrenIdx + 1,
            """
                iget v0, p0, Lt3h;->l:I
                iget v1, p0, Lt3h;->m:I
                invoke-static {p0, p1, v0, v1}, $CHAT_AVATAR_COMET->drawListAvatar(Ljava/lang/Object;Landroid/graphics/Canvas;II)V
            """.trimIndent(),
        )

        registerHooks(PatchId.CHAT_AVATAR_COMET, drawRow, createRow, drawAvatar)
        attachZaxorSettings("attachAvatarComet")
    }
}
