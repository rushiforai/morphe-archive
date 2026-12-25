/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private object NotificationCooldownPostFingerprint : Fingerprint(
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

internal val notificationCooldownPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    // Notification handling and settings are independent of the native patch.
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.NOTIFICATION_BURST_COOLDOWN)
        check(NotificationCooldownPostFingerprint.matchAll(1..1).size == 1)
        val post = NotificationCooldownPostFingerprint.method
        check(post.parameters.map { it.type }.take(2) == listOf("I", "Landroid/app/Notification;"))
        val clock = acceptedNotificationHookIndex(post)
        // Preserve the accepted branch label and keep the original move-result-wide paired.
        post.replaceInstruction(
            clock,
            "invoke-static/range {p1 .. p2}, $NOTIFICATION_COOLDOWN->apply(ILandroid/app/Notification;)V",
        )
        post.addInstruction(clock + 1, NOTIFICATION_POST_CLOCK)
        registerHooks(PatchId.NOTIFICATION_BURST_COOLDOWN, post)
        attachZaxorSettings("attachNotificationCooldown")
    }
}
