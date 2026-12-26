/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private object AvatarOnlineStatusFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/zdesign/component/Avatar;",
    name = "setOnlineStatus",
    returnType = "V",
)

internal val hideOnlineDotsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_ONLINE_DOTS)

        val method = AvatarOnlineStatusFingerprint.method
        val implementation = method.implementation!!
        check(implementation.registerCount - 2 >= 1) { "Avatar.setOnlineStatus has no free register" }
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SCREEN_TWEAKS->isOnlineDotHidden()Z
                move-result v0
                if-eqz v0, :zaxor_online_dot_orig
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_online_dot_orig", implementation.instructions.first()),
        )
        registerHooks(PatchId.HIDE_ONLINE_DOTS, method)
    }
}
