/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private object ConversationMenuCreateFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;",
    name = "X6",
    parameters = listOf("Lxeq;"),
    returnType = "Lcom/zing/zalo/zdesign/component/popover/PopoverView;",
)

@Suppress("unused")
val conversationGlassMenuPatch = patch(
    name = "Conversation glass menu",
    description = "Applies the live Liquid Glass lens to the conversation long-press context menu when Liquid Glass is enabled.",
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

    dependsOn(nativeSignaturePatch, liquidGlassNavigationBarPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CONVERSATION_GLASS_MENU)
        check(ConversationMenuCreateFingerprint.matchAll(1..1).size == 1)
        val method = ConversationMenuCreateFingerprint.method
        val code = checkNotNull(method.implementation).instructions.toList()
        val returnIdx = code.indices.single { code[it].opcode == Opcode.RETURN_OBJECT }
        val popupReg = (code[returnIdx] as OneRegisterInstruction).registerA
        method.replaceInstruction(
            returnIdx,
            "invoke-static/range {v$popupReg .. v$popupReg}, $CONVERSATION_GLASS->attach(Landroid/view/View;)V",
        )
        method.addInstructions(returnIdx + 1, "return-object v$popupReg")
        registerHooks(PatchId.CONVERSATION_GLASS_MENU, method)
    }
}
