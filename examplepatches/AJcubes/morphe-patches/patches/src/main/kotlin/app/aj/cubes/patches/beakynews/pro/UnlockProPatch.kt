package app.aj.cubes.patches.beakynews.pro

import app.aj.cubes.patches.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks Pro and Smart Launcher Pro status flags and closes the paywall activity (always up to date with latest version!)"
) {
    compatibleWith(Constants.BEAKYNEWS_COMPATIBILITY)

    execute {
        // Force synchronous repository check (h90.c) to return true.
        CheckPremiumAccessFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // Force both hasPremiumAccess (p1) and hasSmartLauncherPro (p3) to true
        // on LicenseStatus (d90) construction so Flow/Compose observers see them.
        LicenseStatusCtorFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p3, 0x1
            """.trimIndent()
        )

        // Close PaywallActivity right after super.onCreate if it is launched.
        PaywallOnCreateFingerprint.method.addInstructions(
            1,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """.trimIndent()
        )
    }
}
