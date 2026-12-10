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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode

// ChatView.Fa(Lbr4;)V: header action button dispatcher (BTN_VOICE_CALL, BTN_VIDEO_CALL, BTN_GROUP_CALL).
private object ChatHeaderActionFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        string("https://help.zalo.me/"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "CSC_HEADER"),
    ),
)

@Suppress("unused")
val confirmBeforeCallPatch = patch(
    name = "Confirm before call",
    description = "Shows a native confirmation dialog before placing voice, video, or group calls from the chat header, toggleable in Zaxor Settings.",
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
        registerApplied(PatchId.CONFIRM_BEFORE_CALL)
        check(ChatHeaderActionFingerprint.matchAll(1..1).size == 1)

        val method = ChatHeaderActionFingerprint.method
        check(method.implementation!!.registerCount >= 3) {
            "ChatView header action method has no free local register"
        }
        val first = method.implementation!!.instructions.first()
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, $CALL_CONFIRMATION->interceptChatAction(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :zaxor_proceed_chat_action
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_proceed_chat_action", first),
        )

        bakeStringStub(CALL_CONFIRMATION, "dispatchMethodName", method.name)
        registerHooks(PatchId.CONFIRM_BEFORE_CALL, method)
        attachZaxorSettings("attachConfirmBeforeCall")
    }
}
