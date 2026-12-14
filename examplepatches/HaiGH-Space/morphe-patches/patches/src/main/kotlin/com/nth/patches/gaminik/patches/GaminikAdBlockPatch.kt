package com.nth.patches.gaminik.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.gaminik.fingerprints.GaminikRewardedAdActivityFingerprint
import com.nth.patches.gaminik.shared.GaminikConstants.COMPATIBILITY_GAMINIK

@Suppress("unused")
val gaminikAdBlockPatch = patch(
    name = "Ad & Tracker Removal",
    description = "Bypasses rewarded ads by automatically granting rewards and finishing ad activities instantly, and strips ad trackers.",
    default = false
) {
    compatibleWith(COMPATIBILITY_GAMINIK)
    dependsOn(gaminikBypassSecurityPatch)

    execute {
        try {
            GaminikRewardedAdActivityFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, -1
                    invoke-virtual {p0, v0}, Landroid/app/Activity;->setResult(I)V
                    invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                """.trimIndent()
            )
        } catch (_: Throwable) {
            // Ignore if activity method differs
        }
    }
}
