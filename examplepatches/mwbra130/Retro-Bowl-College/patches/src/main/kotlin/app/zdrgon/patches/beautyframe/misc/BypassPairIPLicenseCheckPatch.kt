package app.zdrgon.patches.beautyframe.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.beautyframe.shared.Constants.COMPATIBILITY_BEAUTY_FRAME
import java.util.logging.Logger

@Suppress("unused")
val bypassPairIPLicenseCheckPatch = bytecodePatch(
    name = "Bypass PairIP license check",
    description = "Lets the patched app start without the PairIP licence check sending you to the Play Store. Turn this on together with the other Beauty Frame patches.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BEAUTY_FRAME)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        InitializeLicenseCheckFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;->FULL_CHECK_OK:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                sput-object v0, Lcom/pairip/licensecheck/LicenseClient;->licenseCheckState:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                return-void
            """.trimIndent()
        )
        for (fingerprint in listOf(
            ProcessResponseFingerprint,
            StartPaywallActivityFingerprint,
            StartErrorDialogActivityFingerprint
        )) {
            fingerprint.method.addInstructions(
                0,
                """
                    return-void
                """.trimIndent()
            )
        }
        logger.info("Beauty Frame: PairIP licence funnel pinned to FULL_CHECK_OK.")
    }
}
