package app.zdrgon.patches.divtracker.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.divtracker.shared.Constants.COMPATIBILITY_DIVTRACKER
import app.zdrgon.patches.divtracker.shared.Strings
import java.util.logging.Logger

@Suppress("unused")
val bypassPairIPLicenseCheckPatch = bytecodePatch(
    name = Strings.BYPASS_PAIRIP_NAME,
    description = Strings.BYPASS_PAIRIP_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_DIVTRACKER)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val setLicensedAndReturn =
            """
                sget-object v0, Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;->FULL_CHECK_OK:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                sput-object v0, Lcom/pairip/licensecheck/LicenseClient;->licenseCheckState:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                return-void
            """.trimIndent()

        InitializeLicenseCheckFingerprint.method.addInstructions(0, setLicensedAndReturn)
        logger.info(Strings.BYPASS_PAIRIP_LOG_INITIALIZE)

        ProcessResponseFingerprint.method.addInstructions(0, "return-void")
        logger.info(Strings.BYPASS_PAIRIP_LOG_PROCESS_RESPONSE)

        StartPaywallActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info(Strings.BYPASS_PAIRIP_LOG_PAYWALL)

        StartErrorDialogActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info(Strings.BYPASS_PAIRIP_LOG_ERROR_DIALOG)
    }
}
