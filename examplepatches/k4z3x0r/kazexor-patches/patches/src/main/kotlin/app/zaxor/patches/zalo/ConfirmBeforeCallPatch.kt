/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode

// ChatView.Fa(Lbr4;)V: header action button dispatcher (BTN_VOICE_CALL, BTN_VIDEO_CALL, BTN_GROUP_CALL).
internal object ChatHeaderActionFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        string("https://help.zalo.me/"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "CSC_HEADER"),
    ),
)

internal val confirmBeforeCallPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    // Owns only the local chat dialog, its view binding, and the Settings row.
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CONFIRM_BEFORE_CALL)
        check(ChatHeaderActionFingerprint.matchAll(1..1).size == 1)

        val chatRoot = ZaloChatViewAnchor.hookAfterSuper(
            invokeSmali = "invoke-static/range {p0 .. p1}, Lapp/zaxor/extension/zalo/call/ChatCallWindow;->bind(Ljava/lang/Object;Landroid/view/View;)V",
            verifyP1Untouched = true,
            matchSameMethodSuper = true,
        )
        registerTouched(PatchId.CONFIRM_BEFORE_CALL, chatRoot)
        val method = ChatHeaderActionFingerprint.method
        check(method.implementation!!.registerCount >= 3) {
            "ChatView header action method has no free local register"
        }
        val first = method.implementation!!.instructions.first()
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $CALL_CONFIRMATION->interceptChatAction(Ljava/lang/Object;Ljava/lang/Object;)Z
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
