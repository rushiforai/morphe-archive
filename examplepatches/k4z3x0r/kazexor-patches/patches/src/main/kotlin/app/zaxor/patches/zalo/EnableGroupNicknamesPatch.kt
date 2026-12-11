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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

private object EnableNicknameInGroupFingerprint : Fingerprint(
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("ENABLE_NICKNAME_IN_GROUP")),
)

internal val enableGroupNicknamesPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.ENABLE_GROUP_NICKNAMES)
        check(EnableNicknameInGroupFingerprint.matchAll(1..1).size == 1)

        val method = EnableNicknameInGroupFingerprint.method
        val impl = method.implementation!!
        check(impl.registerCount >= 1) { "EnableNicknameInGroup method has no free local register" }

        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isGroupNicknamesEnabled()Z
                move-result v0
                if-eqz v0, :zaxor_stock_group_nicknames
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_stock_group_nicknames", impl.instructions.first()),
        )

        registerHooks(PatchId.ENABLE_GROUP_NICKNAMES, method)
        attachZaxorSettings("attachEnableGroupNicknames")
    }
}
