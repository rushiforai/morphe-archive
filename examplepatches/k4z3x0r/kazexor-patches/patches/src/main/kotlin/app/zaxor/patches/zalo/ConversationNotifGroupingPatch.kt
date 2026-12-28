/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

private const val CONV_NOTIF_GROUPING = "Lapp/zaxor/extension/zalo/chat/ConversationNotifGrouping;"

private object ConvGroupNotificationPostFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "Landroid/app/Notification;", "L"),
    filters = listOf(
        string("notify_skipped"),
        string("uid_changed"),
        string("com.zing.zalo.intent.action.DELETE_NOTIFICATION"),
        string("com.zing.zalo.intent.action.OPEN_NOTIFICATION"),
        string("EXTRA_DATA_WRAP_NOTIFICATION_AUTO_CANCEL"),
    ),
)

internal val conversationNotifGroupingPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.GROUP_NOTIFICATIONS_BY_CONVERSATION)
        check(ConvGroupNotificationPostFingerprint.matchAll(1..1).size == 1)
        val post = ConvGroupNotificationPostFingerprint.method
        val impl = checkNotNull(post.implementation)
        check(impl.registerCount - 4 >= 1) { "Notification poster needs >= 1 free local register" }

        val first = impl.instructions.first()
        post.addInstructionsWithLabels(
            0,
            """
            invoke-static/range {p1 .. p2}, $CONV_NOTIF_GROUPING->shouldSkipAndRewrite(ILandroid/app/Notification;)Z
            move-result v0
            if-eqz v0, :continue_post
            return-void
            """.trimIndent(),
            ExternalLabel("continue_post", first),
        )
        registerHooks(PatchId.GROUP_NOTIFICATIONS_BY_CONVERSATION, post)
        attachZaxorSettings("attachGroupNotifsByConversation")
    }
}
