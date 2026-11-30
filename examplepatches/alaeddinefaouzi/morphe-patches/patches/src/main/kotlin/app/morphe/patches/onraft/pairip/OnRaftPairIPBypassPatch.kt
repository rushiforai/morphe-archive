package app.morphe.patches.onraft.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.Constants

private val licenseClientFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
)

private val licenseActivityFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
)

private val licenseContentProviderFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseContentProvider;",
    name = "onCreate",
    returnType = "Z",
)

@Suppress("unused")
val onRaftPairIPBypassPatch = bytecodePatch(
    name = "On Raft PairIP Anti-Tamper Bypass",
    description = "Disables Google Play Automatic Integrity Protection (PairIP) installer and licensing verification that blocks modified or sideloaded APKs. Neutralizes the 'Get this app from Play' dialog and background termination.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_ON_RAFT)

    execute {
        // 1. Neutralize LicenseClient checks and paywall launches
        val clientClass = licenseClientFingerprint.classDef
        for (m in clientClass.methods) {
            when (m.name) {
                "performLocalInstallerCheck", "isLocalCheckPassed" -> {
                    m.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
                }
                "checkLicense", "checkLicenseInternal", "startPaywallActivity",
                "scheduleAppShutdown", "startErrorDialogActivity", "retryOrThrow", "handleError" -> {
                    if (m.returnType == "V") {
                        m.addInstructions(0, "return-void")
                    }
                }
            }
        }

        // 2. Neutralize LicenseActivity paywall dialog and exit actions
        val activityClass = licenseActivityFingerprint.classDef
        for (m in activityClass.methods) {
            when (m.name) {
                "onStart" -> {
                    m.addInstructions(0, "invoke-virtual {p0}, Landroid/app/Activity;->finish()V\nreturn-void")
                }
                "showPaywallAndCloseApp", "closeApp", "exitApp", "closeAllTasks", "showErrorDialog" -> {
                    if (m.returnType == "V") {
                        m.addInstructions(0, "return-void")
                    }
                }
            }
        }

        // 3. Prevent LicenseContentProvider from triggering background licensing on startup
        licenseContentProviderFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
