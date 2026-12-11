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
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private object ChatAliasOpenSheetFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("phonebook_update_alias_in_csc_right_menu"),
        string("STR_PROFILE_UID"),
        string("STR_PROFILE_DPN"),
    ),
)

internal val quickRenameInChatHeaderPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.QUICK_RENAME_IN_CHAT_HEADER)
        check(ChatAliasOpenSheetFingerprint.matchAll(1..1).size == 1)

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
        val chatViewClass = classDefBy(ZALO_CHAT_VIEW)
        val presenterField = chatViewClass.fields.single { it.type == presenterType }

        bakeStringStub(CHAT_QUICK_RENAME, "bakedPresenterField", presenterField.name)
        bakeStringStub(CHAT_QUICK_RENAME, "bakedIsGroupMethod", isGroupMethod.name)
        bakeStringStub(CHAT_QUICK_RENAME, "bakedOpenAliasMethod", aliasOpen.name)

        val chatView = ZaloChatViewAnchor.hookAfterSuper(
            invokeSmali = "invoke-static/range {p0 .. p1}, $CHAT_QUICK_RENAME->attach(Ljava/lang/Object;Landroid/view/View;)V",
        )
        registerHooks(PatchId.QUICK_RENAME_IN_CHAT_HEADER, chatView)
        attachZaxorSettings("attachQuickRenameInChatHeader")
    }
}
