/*
 * Copyright (C) 2026 AbShaheen184
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.monet.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

private const val CERT_HASH = "4bec386a6baae56f0694d3be54f67e0625b973109e0dbb947df2a5d0254975e0"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all Premium features in Monet.",
    default = true,
) {
    compatibleWith(AppCompatibilities.MONET)

    execute {
        // 1. Cached entitlement gate: replace the whole body with `return true`.
        CachedEntitlementFingerprint.method.apply {
            removeInstructions(0, instructions.size)
            addInstructions(0, "const/4 p0, 0x1\nreturn p0")
        }

        // 2. Computed entitlement gate: replace the whole body with `return true`.
        //    Static method with no params → use .locals 1 + v0 (not p0) to avoid
        //    VerifyError: "register index out of range (0 >= 0)" on Android TV dex2oat.
        ComputedEntitlementFingerprint.method.apply {
            removeInstructions(0, instructions.size)
            addInstructions(0, ".locals 1\nconst/4 v0, 0x1\nreturn v0")
        }

        // 3. Build-authenticity gate: in 1.1.9, k is always 0 so packed-switch dispatches
        //    to :pswitch_5 (not the default case). :pswitch_5 returns false (auth check).
        //    Replace the entire method body with `return Boolean.TRUE` — all cases converge
        //    on a boolean return, so this is safe for every caller.
        AuthenticityFingerprint.method.apply {
            removeInstructions(0, instructions.size)
            addInstructions(
                0,
                """
                    const/4 p0, 0x1
                    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                    move-result-object p0
                    return-object p0
                """.trimIndent(),
            )
        }
    }
}
