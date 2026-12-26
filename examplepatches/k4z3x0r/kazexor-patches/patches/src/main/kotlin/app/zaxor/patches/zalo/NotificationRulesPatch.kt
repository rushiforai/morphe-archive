/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private object NotificationRulesPostFingerprint : Fingerprint(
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

internal val notificationRulesPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.NOTIFICATION_RULES)
        check(NotificationRulesPostFingerprint.matchAll(1..1).size == 1)
        val post = NotificationRulesPostFingerprint.method
        registerHooks(PatchId.NOTIFICATION_RULES, post)
        attachZaxorSettings("attachNotificationRules")
    }

    // Run only after stock account acceptance, but before history and cooldown.
    finalize {
        insertAcceptedNotificationRules(NotificationRulesPostFingerprint.method)
    }
}

internal fun insertAcceptedNotificationRules(post: MutableMethod) {
    val implementation = checkNotNull(post.implementation)
    val code = implementation.instructions.toList()
    val clock = acceptedNotificationHookIndex(post)
    val entry = acceptedNotificationHookIndex(post, beforeObservers = true)
    val result = code[clock + 1]
    check(result.opcode == Opcode.MOVE_RESULT_WIDE)
    val scratch = (result as OneRegisterInstruction).registerA
    check(scratch in 0..255 && scratch + 1 < implementation.registerCount - 4)
    val entryAddress = code.take(entry).sumOf { it.codeUnits }
    check(implementation.tryBlocks.none {
        entryAddress >= it.startCodeAddress && entryAddress < it.startCodeAddress + it.codeUnitCount
    })
    val original = if (entry == clock) NOTIFICATION_POST_CLOCK else
        "invoke-static/range {p1 .. p2}, ${(code[entry] as ReferenceInstruction).reference}"
    // Keep the native branch label at entry. The original call remains on the allow path.
    post.replaceInstruction(
        entry,
        "invoke-static/range {p1 .. p2}, $NOTIFICATION_RULES->shouldBlockNotification(ILandroid/app/Notification;)Z",
    )
    post.addInstructions(
        entry + 1,
        """
            move-result v$scratch
            if-eqz v$scratch, :zaxor_notif_rules_allow
            return-void
            :zaxor_notif_rules_allow
            $original
        """.trimIndent(),
    )
}
