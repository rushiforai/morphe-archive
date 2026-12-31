/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private const val SMARTWATCH_CALL_NOTICE = "Lapp/zaxor/extension/zalo/call/SmartwatchCallNotice;"

private object SmartwatchCallPostFingerprint : Fingerprint(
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

internal val smartwatchCallNoticePatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.SMARTWATCH_CALL_NOTICE)
        check(SmartwatchCallPostFingerprint.matchAll(1..1).size == 1)
        val post = SmartwatchCallPostFingerprint.method
        post.addInstruction(
            0,
            "invoke-static/range {p2 .. p2}, $SMARTWATCH_CALL_NOTICE->enhanceIfCall(Landroid/app/Notification;)V",
        )
        registerHooks(PatchId.SMARTWATCH_CALL_NOTICE, post)
        attachZaxorSettings("attachSmartwatchCallNotice")
    }
}
