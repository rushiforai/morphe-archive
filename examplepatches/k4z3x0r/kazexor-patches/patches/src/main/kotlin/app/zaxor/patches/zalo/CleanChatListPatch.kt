/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NORMAL_MSG_VIEW = "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"
private const val COMMON_ITEM_VIEW = "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;"

internal val cleanChatListPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CLEAN_CHAT_LIST)
        installSharedConversationMenuHook(PatchId.CLEAN_CHAT_LIST)
        enableConversationMenuContributor("isCleanChatListPatchApplied")

        // Dynamically resolve the obfuscated conversation-row descriptor (zero hardcoded R8 names).
        val convRowType = ZaloConversationMenuAnchor.resolveConversationRowType()
        val normalMsgCls = mutableClassDefBy(NORMAL_MSG_VIEW)
        val commonItemCls = mutableClassDefBy(COMMON_ITEM_VIEW)

        // Structurally resolve the list-item module preview & title CharSequence setters.
        val listItemType = commonItemCls.methods.single { it.name == "getMListItemModule" }.returnType
        val listItemCls = classDefBy(listItemType)
        val charSeqSetters = listItemCls.methods
            .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;") }
            .map { it.name }
        check(charSeqSetters.size == 2) { "Expected 2 CharSequence setters on $listItemType, found $charSeqSetters" }

        val bindRowCandidates = normalMsgCls.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "Z")
        }
        val bindRow = bindRowCandidates.singleOrNull { method ->
            method.implementation?.instructions?.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                ref.definingClass == listItemType && ref.name in charSeqSetters
            } == true
        } ?: bindRowCandidates.single { it.name == "R" }

        val bindUnreadCandidates = normalMsgCls.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "Z", "I")
        }
        val bindUnread = bindUnreadCandidates.singleOrNull()
            ?: bindUnreadCandidates.single { it.name == "T" }

        val normalHlCandidates = normalMsgCls.methods.filter {
            it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "I")
        }
        val normalHl = normalHlCandidates.singleOrNull()
            ?: normalHlCandidates.single { it.name == "Z" }

        val commonHlCandidates = commonItemCls.methods.filter {
            it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "I")
        }
        val commonHl = commonHlCandidates.singleOrNull()
            ?: commonHlCandidates.single { it.name == "Z" }

        val rowCalls = bindRow.implementation!!.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { ref -> ref.definingClass == listItemType && ref.name in charSeqSetters }
                ?.name
        }.distinct()
        check(rowCalls.size == 1) { "Expected 1 preview setter called in NormalMsgModuleView.${bindRow.name}, found $rowCalls" }
        val previewSetter = rowCalls.single()
        val titleSetter = charSeqSetters.single { it != previewSetter }

        val visSetter = bindUnread.implementation!!.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { ref -> ref.returnType == "V" && ref.parameterTypes.map(CharSequence::toString) == listOf("I") }
                ?.name
        }.distinct().single()

        val previewSetterMethod = listItemCls.methods.single {
            it.name == previewSetter && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;")
        }
        val previewField = previewSetterMethod.implementation!!.instructions.firstNotNullOf { ins ->
            if (ins.opcode == Opcode.IGET_OBJECT) {
                ((ins as ReferenceInstruction).reference as? FieldReference)
                    ?.takeIf { it.definingClass == listItemType }?.name
            } else null
        }

        bakeStringStub(CLEAN_CHAT_LIST, "bakedListItemPreviewSetter", previewSetter)
        bakeStringStub(CLEAN_CHAT_LIST, "bakedListItemTitleSetter", titleSetter)
        bakeStringStub(CLEAN_CHAT_LIST, "bakedModuleVisibilitySetter", visSetter)
        bakeStringStub(CLEAN_CHAT_LIST, "bakedListItemPreviewField", previewField)

        // 1. Wrap NormalMsgModuleView bind-row via verifier-safe trampoline (p0=View, p1=convRow).
        val bindRowWrapper = ZaloPolicyKernel.wrapVoidMethodWithPostHook(
            cls = normalMsgCls,
            orig = bindRow,
            postHookSmali = "invoke-static/range {p0 .. p1}, $CLEAN_CHAT_LIST->afterBindNormalRow(Landroid/view/View;Ljava/lang/Object;)V",
        )

        // 2. Wrap NormalMsgModuleView bind-unread via verifier-safe trampoline (p0=View, p1=convRow).
        val bindUnreadWrapper = ZaloPolicyKernel.wrapVoidMethodWithPostHook(
            cls = normalMsgCls,
            orig = bindUnread,
            postHookSmali = "invoke-static/range {p0 .. p1}, $CLEAN_CHAT_LIST->afterBindUnreadBadge(Landroid/view/View;Ljava/lang/Object;)V",
        )

        // 3. Hook NormalMsgModuleView & TabMsgCommonItemModuleView unread highlight checks.
        for (hl in listOf(normalHl, commonHl)) {
            check(hl.implementation!!.registerCount >= 3)
            check(ZaloPolicyKernel.isV0UnusedBeforeFirstWrite(hl)) {
                "${hl.definingClass}->${hl.name} reads p0 (v0); cannot reuse v0 safely"
            }
            val first = hl.implementation!!.instructions.first()
            hl.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1}, $CLEAN_CHAT_LIST->shouldSuppressUnreadHighlight(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :zaxor_keep_unread_hl
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_keep_unread_hl", first),
            )
        }

        registerHooks(PatchId.CLEAN_CHAT_LIST, bindRowWrapper, bindUnreadWrapper, normalHl, commonHl)
        attachZaxorSettings("attachCleanChatList")
    }
}
