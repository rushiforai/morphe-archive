package app.zdrgon.patches.vehico.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.vehico.shared.Constants.COMPATIBILITY_VEHICO
import app.zdrgon.patches.vehico.shared.Strings.BYPASS_PAIRIP_LOG_INITIALIZE
import app.zdrgon.patches.vehico.shared.Strings.BYPASS_PAIRIP_LOG_PROCESS_RESPONSE
import app.zdrgon.patches.vehico.shared.Strings.BYPASS_PAIRIP_LOG_START_ERROR_DIALOG
import app.zdrgon.patches.vehico.shared.Strings.BYPASS_PAIRIP_LOG_START_PAYWALL
import app.zdrgon.patches.vehico.shared.Strings.BYPASS_PAIRIP_PATCH_DESCRIPTION
import app.zdrgon.patches.vehico.shared.Strings.BYPASS_PAIRIP_PATCH_NAME
import java.util.logging.Logger

@Suppress("unused")
val bypassPairIPLicenseCheckPatch = bytecodePatch(
    name = BYPASS_PAIRIP_PATCH_NAME,
    description = BYPASS_PAIRIP_PATCH_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_VEHICO)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val setLicensedAndReturn =
            """
                sget-object v0, Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;->FULL_CHECK_OK:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                sput-object v0, Lcom/pairip/licensecheck/LicenseClient;->licenseCheckState:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                return-void
            """.trimIndent()

        InitializeLicenseCheckFingerprint.method.addInstructions(0, setLicensedAndReturn)
        logger.info(BYPASS_PAIRIP_LOG_INITIALIZE)

        ProcessResponseFingerprint.method.addInstructions(0, "return-void")
        logger.info(BYPASS_PAIRIP_LOG_PROCESS_RESPONSE)

        StartPaywallActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info(BYPASS_PAIRIP_LOG_START_PAYWALL)

        StartErrorDialogActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info(BYPASS_PAIRIP_LOG_START_ERROR_DIALOG)
    }
}
