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
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private object QuickRenameChatViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private object ChatAliasOpenSheetFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("phonebook_update_alias_in_csc_right_menu"),
        string("STR_PROFILE_UID"),
        string("STR_PROFILE_DPN"),
    ),
)

@Suppress("unused")
val quickRenameInChatHeaderPatch = patch(
    name = "Quick rename in chat header",
    description = "Opt-in toggle in Zaxor Settings so long-pressing a 1:1 conversation's title header opens Zalo's native nickname sheet directly.",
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
        registerApplied(PatchId.QUICK_RENAME_IN_CHAT_HEADER)
        check(QuickRenameChatViewFingerprint.matchAll(1..1).size == 1)
        check(ChatAliasOpenSheetFingerprint.matchAll(1..1).size == 1)

        val chatView = QuickRenameChatViewFingerprint.method
        val aliasOpen = ChatAliasOpenSheetFingerprint.method
        val presenterType = aliasOpen.definingClass
        val presenterClass = classDefBy(presenterType)
        val isGroupMethod = presenterClass.methods.single { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() &&
                (m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.SGET_OBJECT &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "GROUP"
                } == true)
        }
        val chatViewClass = classDefBy("Lcom/zing/zalo/ui/chat/ChatView;")
        val presenterField = chatViewClass.fields.single { it.type == presenterType }

        bakeStringStub(CHAT_QUICK_RENAME, "bakedPresenterField", presenterField.name)
        bakeStringStub(CHAT_QUICK_RENAME, "bakedIsGroupMethod", isGroupMethod.name)
        bakeStringStub(CHAT_QUICK_RENAME, "bakedOpenAliasMethod", aliasOpen.name)

        val insns = chatView.implementation!!.instructions.toList()
        val superIdx = insns.indexOfFirst {
            it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE
        }
        check(superIdx >= 0) { "ChatView.onViewCreated missing invoke-super" }
        chatView.addInstruction(
            superIdx + 1,
            "invoke-static/range {p0 .. p1}, $CHAT_QUICK_RENAME->attach(Ljava/lang/Object;Landroid/view/View;)V",
        )
        registerHooks(PatchId.QUICK_RENAME_IN_CHAT_HEADER, chatView)
        attachZaxorSettings("attachQuickRenameInChatHeader")
    }
}
