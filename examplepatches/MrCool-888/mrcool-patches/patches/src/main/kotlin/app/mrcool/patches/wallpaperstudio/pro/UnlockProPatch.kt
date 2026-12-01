package app.mrcool.patches.wallpaperstudio.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.mrcool.patches.wallpaperstudio.wallpaperStudio

@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks Pro features, removes the paywall and disables analytics tracking."
) {
    compatibleWith(wallpaperStudio)

    execute {
        // The repository ORs the lifetime and subscription licenses. Play Billing
        // has no purchases for a sideloaded app, so force the shared getter.
        HasProAccessFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // Screens that observe the license flow read the status data class
        // instead of the getter. Force its hasProAccess field at construction.
        LicenseStatusCtorFingerprint.method.addInstructions(0, "const/4 v1, 0x1")

        // Close the paywall before its UI is built so any leftover upgrade
        // entry point cannot show an upsell. Keep the delegated onCreate call.
        PaywallOnCreateFingerprint.method.addInstructions(
            1,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """.trimIndent()
        )

        // The app enables Firebase Analytics at startup. Force the switch off
        // so events, screen views and automatic session data are not collected.
        SetAnalyticsCollectionFingerprint.method.addInstructions(0, "const/4 p1, 0x0")
    }
}
