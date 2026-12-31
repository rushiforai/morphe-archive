/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from the Notesnook "Unlock pro" patch in hxreborn/morphe-patches (GPLv3),
 * re-resolved for 3.4.18 (the OkHttp callback moved classes; see Fingerprints.kt) and
 * unchanged in 3.4.19.
 */

package dev.hyzor.patches.notesnook.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import dev.hyzor.patches.notesnook.misc.extension.notesnookExtensionPatch
import dev.hyzor.patches.notesnook.shared.Constants.NOTESNOOK
import dev.hyzor.patches.notesnook.shared.Constants.PRO_UNLOCK

/**
 * Notesnook Pro is decided client-side on the signed-in user's `subscription` object:
 * `/users/me` returns `{ …, "subscription": { "plan": …, "status": … } }` and every
 * JS-side surface reads `subscription.plan` and `subscription.status` from it. The OkHttp
 * callback that delivers that JSON into React Native runs in Java, so the rewrite happens
 * there, before the bytes ever reach the JS layer.
 *
 * The extension parses the body, forces `plan = 3` (Believer, the top tier) and
 * `status = 0` (active), and re-serialises it. Bodies that are not a user object (other
 * endpoints flow through the same callback), bodies over 64 KB, and anything that fails to
 * parse are passed through untouched.
 *
 * Requires a signed-in account: the entitlement rides the user response. The server still
 * enforces storage limits, attachment size, monographs and SMS-based 2FA; those are not
 * patchable client-side.
 */
@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks task lists, callouts, app lock, and the notebook, tag, colour and " +
        "reminder limits. Requires a signed-in account. The server still enforces storage, " +
        "attachment size, monographs and SMS 2FA.",
    default = true,
) {
    compatibleWith(NOTESNOOK)
    dependsOn(notesnookExtensionPatch)

    execute {
        val calls = ResponseHandlerFingerprint.instructionMatches
        if (calls.size != 1) {
            throw PatchException(
                "Notesnook: expected exactly one NetworkingModule\$ResponseHandler." +
                    "toResponseData([B) call inside the OkHttp onResponse callback but found " +
                    "${calls.size}. Re-derive the callback anchor; React Native moved it between " +
                    "releases (in 3.4.19 it is NetworkingModule\$sendRequestInternal\$2.onResponse).",
            )
        }
        val call = calls.single()

        // invoke-interface { handler, bytes }: the second listed register is the response
        // body. Overwriting it in place right before the call feeds the rewritten array to
        // toResponseData — the receiver register (first) must not be touched.
        val bytesRegister = when (val invoke = call.instruction) {
            is FiveRegisterInstruction -> invoke.registerD
            is RegisterRangeInstruction -> invoke.startRegister + 1
            else -> throw PatchException(
                "Notesnook: the toResponseData call is ${invoke::class.java.simpleName}, " +
                    "expected a 35c or 3rc invoke.",
            )
        }

        ResponseHandlerFingerprint.method.addInstructions(
            call.index,
            "invoke-static { v$bytesRegister }, $PRO_UNLOCK->rewriteSubscription([B)[B\n" +
                "move-result-object v$bytesRegister",
        )
    }
}
