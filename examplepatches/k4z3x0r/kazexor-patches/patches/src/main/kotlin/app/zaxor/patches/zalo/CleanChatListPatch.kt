/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NORMAL_MSG_VIEW = "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"
private const val COMMON_ITEM_VIEW = "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;"

internal val cleanChatListPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    dependsOn(inboxRowAnchorPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CLEAN_CHAT_LIST)
        installSharedConversationMenuHook(PatchId.CLEAN_CHAT_LIST)
        enableConversationMenuContributor("isCleanChatListPatchApplied")

        // Dynamically resolve the obfuscated conversation-row descriptor (zero hardcoded R8 names).
        val convRowType = ZaloConversationMenuAnchor.resolveConversationRowType()
        val normalMsgCls = mutableClassDefBy(NORMAL_MSG_VIEW)
        val commonItemCls = mutableClassDefBy(COMMON_ITEM_VIEW)

        val bindUnreadCandidates = normalMsgCls.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "Z", "I")
        }
        val bindUnread = bindUnreadCandidates.single()

        val normalHlCandidates = normalMsgCls.methods.filter {
            it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "I")
        }
        val normalHl = normalHlCandidates.single()

        val commonHlCandidates = commonItemCls.methods.filter {
            it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "I")
        }
        val commonHl = commonHlCandidates.single()

        val visSetter = bindUnread.implementation!!.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { ref -> ref.returnType == "V" && ref.parameterTypes.map(CharSequence::toString) == listOf("I") }
                ?.name
        }.distinct().single()

        bakeStringStub(CLEAN_CHAT_LIST, "bakedModuleVisibilitySetter", visSetter)
        val bindRowWrapper = installInboxRowCallback()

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
