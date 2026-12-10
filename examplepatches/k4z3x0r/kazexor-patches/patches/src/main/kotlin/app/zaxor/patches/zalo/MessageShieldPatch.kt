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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private object ShieldMessagesViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/msg/MessagesView;",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "messageslist"),
        fieldAccess(opcode = Opcode.SGET, name = "recycler_view_msgList"),
    ),
)

private object ShieldChatViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

@Suppress("unused")
val messageShieldPatch = patch(
    name = "Message shield",
    description = "Opt-in anti-snooping privacy blur for the Messages list and chat conversations with a 1-tap floating toggle button.",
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
        registerApplied(PatchId.MESSAGE_SHIELD)
        check(ShieldMessagesViewFingerprint.matchAll(1..1).size == 1)
        check(ShieldChatViewCreatedFingerprint.matchAll(1..1).size == 1)

        val messagesView = ShieldMessagesViewFingerprint.method
        val msgInsns = messagesView.implementation!!.instructions.toList()
        val msgReturns = msgInsns.indices.filter { msgInsns[it].opcode == Opcode.RETURN_OBJECT }
        check(msgReturns.isNotEmpty())
        msgReturns.reversed().forEach { idx ->
            val reg = (msgInsns[idx] as OneRegisterInstruction).registerA
            messagesView.addInstructions(
                idx,
                "invoke-static/range {v$reg .. v$reg}, $MESSAGE_SHIELD->attachInbox(Landroid/view/View;)V",
            )
        }

        val chatView = ShieldChatViewCreatedFingerprint.method
        val chatInsns = chatView.implementation!!.instructions.toList()
        val superIdx = chatInsns.indexOfFirst {
            it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE
        }
        check(superIdx >= 0) { "ChatView.onViewCreated missing invoke-super" }
        // Verify p1 is never written before invoke-super (where it holds the root View).
        val p1Regs = app.zaxor.patches.shared.parameterRegistersFor(chatView, 1)
        val p1ClobberedBeforeSuper = chatInsns.take(superIdx + 1).any { ins ->
            ins is OneRegisterInstruction && ins.opcode.setsRegister() && ins.registerA in p1Regs
        }
        check(!p1ClobberedBeforeSuper) { "ChatView.onViewCreated clobbers p1 before invoke-super" }
        // Inject right after invoke-super while p1 still holds the root View (later overwritten in ChatView.I5).
        chatView.addInstruction(
            superIdx + 1,
            "invoke-static/range {p1 .. p1}, $MESSAGE_SHIELD->attachChat(Landroid/view/View;)V",
        )

        registerHooks(PatchId.MESSAGE_SHIELD, messagesView, chatView)
        attachZaxorSettings("attachMessageShield")
    }
}
