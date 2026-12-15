package app.zdrgon.patches.inotes.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.inotes.shared.Constants.COMPATIBILITY_INOTES

@Suppress("unused")
val disablePairIPLicenseCheckPatch = bytecodePatch(
    name = "Disable PairIP license check",
    description = "Disables PairIP license verification, VM checks, and repeated background checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INOTES)

    execute {

        InitializeLicenseCheckFingerprint.method.addInstructions(
            0,
            """
            sget-object v0, Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;->FULL_CHECK_OK:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
            sput-object v0, Lcom/pairip/licensecheck/LicenseClient;->licenseCheckState:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
            return-void
            """,
        )

        ProcessResponseFingerprint.method.addInstructions(
            0,
            """
            return-void
            """,
        )
        StartPaywallActivityFingerprint.method.addInstructions(
            0,
            """
            return-void
            """,
        )
        StartErrorDialogActivityFingerprint.method.addInstructions(
            0,
            """
            return-void
            """,
        )
    }
}
