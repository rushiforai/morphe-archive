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
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private object MessagesViewCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/msg/MessagesView;",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "messageslist"),
        fieldAccess(opcode = Opcode.SGET, name = "recycler_view_msgList"),
    ),
)

private object InboxMessagesListFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(
        string("LatestMention"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add"),
        literal(45),
    ),
)

@Suppress("unused")
val inboxFilterChipsPatch = patch(
    name = "Inbox filter chips",
    description = "Adds a Liquid Glass horizontal filter bar (All, Unread, Direct, Groups, Strangers, OA) with live unread counters and local custom Chat Tags (Tem chat) at the top of Messages and in conversation long-press menus.",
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
        registerApplied(PatchId.INBOX_FILTER_CHIPS)
        installSharedConversationMenuHook(PatchId.INBOX_FILTER_CHIPS)
        enableConversationMenuContributor("isChatTagsPatchApplied")
        check(MessagesViewCreateViewFingerprint.matchAll(1..1).size == 1)
        check(InboxMessagesListFingerprint.matchAll(1..1).size == 1)

        // 1. Attach the horizontal filter bar right before MessagesView.o5 returns its root view.
        val createView = MessagesViewCreateViewFingerprint.method
        val viewInsns = createView.implementation!!.instructions.toList()
        val viewReturns = viewInsns.indices.filter { viewInsns[it].opcode == Opcode.RETURN_OBJECT }
        check(viewReturns.isNotEmpty())
        viewReturns.reversed().forEach { idx ->
            val reg = (viewInsns[idx] as OneRegisterInstruction).registerA
            createView.addInstructions(
                idx,
                "invoke-static/range {v$reg .. v$reg}, $INBOX_FILTER->attachFilterBar(Landroid/view/View;)V",
            )
        }

        // 2. Filter the Messages list according to the active chip.
        val listMethod = InboxMessagesListFingerprint.method
        val listInsns = listMethod.implementation!!.instructions.toList()
        val listReturns = listInsns.indices.filter { listInsns[it].opcode == Opcode.RETURN_OBJECT }
        check(listReturns.size in 2..3)
        listReturns.reversed().forEach { idx ->
            val reg = (listInsns[idx] as OneRegisterInstruction).registerA
            check(reg < 16)
            listMethod.replaceInstruction(
                idx,
                "invoke-static {v$reg}, $INBOX_FILTER->filterList(Ljava/util/List;)Ljava/util/List;",
            )
            listMethod.addInstructions(idx + 1, "move-result-object v$reg\nreturn-object v$reg")
        }

        registerHooks(PatchId.INBOX_FILTER_CHIPS, createView, listMethod)
        attachZaxorSettings("attachInboxFilterChips")
    }
}
