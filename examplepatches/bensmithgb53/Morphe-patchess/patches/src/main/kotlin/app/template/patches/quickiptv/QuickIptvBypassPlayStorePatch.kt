package app.template.patches.quickiptv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_QUICK_IPTV

private const val EXTENSION_CLASS = "Lapp/template/extension/QuickIptvSearchChecker;"

@Suppress("unused")
val quickIptvBypassPlayStorePatch = patch(
    name = "Bypass Play Store Startup Prompt",
    description = "Removes/bypasses the \"Get this from Play Store to continue using Quick IPTV Player\" block on launch.",
    default = true
) {
    compatibleWith(COMPATIBILITY_QUICK_IPTV)

    extendWith("extensions/extension.mpe")

    execute {
        // Bypass PairIP Play Store / sideload check in LicenseClient.checkLicense(Context)
        PairipLicenseCheckFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->logPlayStoreBypass()V
                return-void
            """
        )
    }
}
