package app.zdrgon.patches.pikaspot.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.pikaspot.shared.Constants.COMPATIBILITY_PIKASPOT
import app.zdrgon.patches.pikaspot.shared.Strings
import java.util.logging.Logger

@Suppress("unused")
val bypassPairipLicenseCheckPatch = bytecodePatch(
    name = Strings.DISABLE_PAIRIP_NAME,
    description = Strings.DISABLE_PAIRIP_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIKASPOT)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val setLicensedAndReturn =
            """
                sget-object v0, Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;->FULL_CHECK_OK:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                sput-object v0, Lcom/pairip/licensecheck/LicenseClient;->licenseCheckState:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                return-void
            """.trimIndent()

        InitializeLicenseCheckFingerprint.method.addInstructions(0, setLicensedAndReturn)
        logger.info(Strings.DISABLE_PAIRIP_LOG_INITIALIZE)

        ProcessResponseFingerprint.method.addInstructions(0, "return-void")
        logger.info(Strings.DISABLE_PAIRIP_LOG_PROCESS_RESPONSE)

        StartPaywallActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info(Strings.DISABLE_PAIRIP_LOG_PAYWALL)

        StartErrorDialogActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info(Strings.DISABLE_PAIRIP_LOG_ERROR_DIALOG)
    }
}
