/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

private const val NORMAL_MSG_MODULE_VIEW = "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"
private const val ORIGINAL_SUFFIX = "\$zaxorInboxOriginal"

internal val highlightChatsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, inboxRowAnchorPatch, bugLogPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIGHLIGHT_CHATS, selfReportedHook = true)
        installSharedConversationMenuHook(PatchId.HIGHLIGHT_CHATS)

        val attach = mainApplicationAttachBaseContext()
        val startIdx = attachBaseContextSuperIndex(attach) + 1
        attach.addInstructions(startIdx, "invoke-static {}, $CHAT_ROW_HIGHLIGHTER->registerMenu()V")

        val convRowType = ZaloConversationMenuAnchor.resolveConversationRowType()
        val rowCls = mutableClassDefBy(NORMAL_MSG_MODULE_VIEW)
        val candidates = rowCls.methods.filter {
            it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "Z")
        }
        val original = candidates.single { it.name.endsWith(ORIGINAL_SUFFIX) }
        val wrapper = candidates.single { it.name + ORIGINAL_SUFFIX == original.name }
        wrapper.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $CHAT_ROW_HIGHLIGHTER->onBindRow(Landroid/view/View;Ljava/lang/Object;)V",
        )

        registerHooks(PatchId.HIGHLIGHT_CHATS, attach, wrapper)
        attachZaxorSettings("attachHighlightChats")
    }
}
