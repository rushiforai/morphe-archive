package app.zdrgon.patches.structured.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.structured.shared.Constants.COMPATIBILITY_STRUCTURED
import java.util.logging.Logger

/**
 * Structured — Bypass PairIP license check.
 *
 * New in 4.1.0: PairIP is live in this build (see
 * Fingerprints.kt for the census of this exact dex) — the
 * manifest Application is PairIP's own and runs the license
 * check at startup, which a re-signed build cannot pass. Same
 * light PairIP funnel as the shipped Floabuzz / Steel Tools /
 * Image Search Classic patches: initializeLicenseCheck is
 * replaced at entry with "licenseCheckState = FULL_CHECK_OK;
 * return", and the verdict handler plus both LicenseActivity
 * launchers return immediately. Nothing ever runs the
 * installer check or binds to Play's licensing service, so a
 * re-signed build can open. This grants no premium by itself;
 * it is the launch companion for "Unlock Pro".
 */
@Suppress("unused")
val bypassPairIPLicenseCheckPatch = bytecodePatch(
    name = "Bypass PairIP license check",
    description = "Stops the app checking its Play Store licence, so the patched app can open. It does not unlock premium by itself.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRUCTURED)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val setLicensedAndReturn =
            """
                sget-object v0, Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;->FULL_CHECK_OK:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                sput-object v0, Lcom/pairip/licensecheck/LicenseClient;->licenseCheckState:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                return-void
            """.trimIndent()

        InitializeLicenseCheckFingerprint.method.addInstructions(0, setLicensedAndReturn)
        logger.info("Structured: PairIP license check bypassed (LicenseClient.initializeLicenseCheck records FULL_CHECK_OK and returns).")

        ProcessResponseFingerprint.method.addInstructions(0, "return-void")
        logger.info("Structured: PairIP license verdict handler disabled (LicenseClient.processResponse returns immediately).")

        StartPaywallActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info("Structured: PairIP paywall launcher disabled (LicenseClient.startPaywallActivity returns immediately).")

        StartErrorDialogActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info("Structured: PairIP error-dialog launcher disabled (LicenseClient.startErrorDialogActivity returns immediately).")
    }
}
