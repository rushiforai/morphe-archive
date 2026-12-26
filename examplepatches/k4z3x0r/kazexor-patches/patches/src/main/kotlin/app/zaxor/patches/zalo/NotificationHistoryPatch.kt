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
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

// Zalo's centralized notification poster, invoked with (int id, Notification, ...) before NotificationManager.notify.
private object NotificationHistoryPostFingerprint : Fingerprint(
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

internal const val NOTIFICATION_POST_CLOCK = "invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J"

/** Find the clock call on the branch that accepted the account, not at method entry. */
internal fun acceptedNotificationHookIndex(post: MutableMethod, beforeObservers: Boolean = false): Int {
    val implementation = checkNotNull(post.implementation)
    val code = implementation.instructions.toList()
    val skipped = code.indices.single {
        ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == "uid_changed"
    }
    val clock = (skipped + 1 until code.size).first {
        code[it].opcode == Opcode.INVOKE_STATIC &&
            (code[it] as? ReferenceInstruction)?.reference?.toString() ==
            "Landroid/os/SystemClock;->elapsedRealtime()J"
    }
    var entry = clock
    while (entry > skipped + 1 && code[entry - 1].opcode == Opcode.INVOKE_STATIC_RANGE &&
        (code[entry - 1] as? ReferenceInstruction)?.reference?.toString().orEmpty().let {
            it.startsWith("$NOTIFICATION_HISTORY->record(") ||
                it.startsWith("$NOTIFICATION_COOLDOWN->apply(")
        }) {
        entry--
    }
    check(code[entry - 2].opcode == Opcode.RETURN_VOID && code[entry - 1].opcode == Opcode.CONST_16)
    val addresses = IntArray(code.size)
    for (index in 1 until code.size) addresses[index] = addresses[index - 1] + code[index - 1].codeUnits
    fun target(index: Int): Int =
        addresses[index] + (code[index] as OffsetInstruction).codeOffset
    check((0 until skipped).count {
        code[it].opcode == Opcode.IF_NEZ && target(it) == addresses[entry]
    } == 1)
    check((0 until skipped).count {
        code[it].opcode == Opcode.IF_EQZ && target(it) == addresses[entry - 1]
    } == 1)
    val paramStart = implementation.registerCount - 4
    assertRegistersNotWritten(code.take(clock), intArrayOf(paramStart + 1, paramStart + 2, paramStart + 3),
        "Accepted notification arguments")
    return if (beforeObservers) entry else clock
}

internal val notificationHistoryPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    // Notification handling and settings are independent of the native patch.
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.NOTIFICATION_HISTORY)
        check(NotificationHistoryPostFingerprint.matchAll(1..1).size == 1)
        val post = NotificationHistoryPostFingerprint.method
        check(post.parameters.map { it.type }.take(2) == listOf("I", "Landroid/app/Notification;"))
        val call = "invoke-static/range {p1 .. p2}, $NOTIFICATION_HISTORY->record(ILandroid/app/Notification;)V"
        val clock = acceptedNotificationHookIndex(post)
        // Preserve the accepted branch label and keep the original move-result-wide paired.
        post.replaceInstruction(clock, call)
        post.addInstruction(clock + 1, NOTIFICATION_POST_CLOCK)
        registerHooks(PatchId.NOTIFICATION_HISTORY, post)
        attachZaxorSettings("attachNotificationHistory")
    }
}
