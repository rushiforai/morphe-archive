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
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

private object KeepScreenOnChatViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

@Suppress("unused")
val keepScreenOnInChatPatch = patch(
    name = "Keep screen on in chat",
    description = "Opt-in toggle in Zaxor Settings to keep the display awake while viewing a chat conversation.",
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
        registerApplied(PatchId.KEEP_SCREEN_ON_IN_CHAT)
        check(KeepScreenOnChatViewFingerprint.matchAll(1..1).size == 1)
        val chatView = KeepScreenOnChatViewFingerprint.method
        val insns = chatView.implementation!!.instructions.toList()
        val superIdx = insns.indexOfFirst {
            it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE
        }
        check(superIdx >= 0) { "ChatView.onViewCreated missing invoke-super" }
        chatView.addInstruction(
            superIdx + 1,
            "invoke-static/range {p1 .. p1}, $CHAT_OPTIONS->applyKeepScreenOn(Landroid/view/View;)V",
        )
        registerHooks(PatchId.KEEP_SCREEN_ON_IN_CHAT, chatView)
        attachZaxorSettings("attachKeepScreenOnInChat")
    }
}
