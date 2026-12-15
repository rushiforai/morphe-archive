package app.zdrgon.patches.digitaltoprintable.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.digitaltoprintable.shared.Constants.COMPATIBILITY_DIGITAL_TO_PRINTABLE
import java.util.logging.Logger

/**
 * Digital To Printable — Disable PairIP license check.
 *
 * This build carries PairIP only as its licensecheck SDK (manifest
 * Application com.pairip.application.Application, LicenseActivity
 * declared, no libpairipcore.so, no VM in any split). At cold start
 * attachBaseContext calls LicenseClient.checkLicense, which funnels
 * into initializeLicenseCheck: a local installer check (the installer
 * must be com.android.vending — a Morphe Manager install fails it),
 * then a bind to Play's licensing service. The verdict lands in
 * processResponse: LICENSED records FULL_CHECK_OK, NOT_LICENSED
 * opens LicenseActivity as the Play block page via
 * startPaywallActivity, errors go through startErrorDialogActivity,
 * and both launchers arm an app shutdown.
 *
 * Fix, at the funnel, following the shipped light-PairIP pattern in
 * this bundle: initializeLicenseCheck is replaced at entry with
 * "licenseCheckState = FULL_CHECK_OK; return" — FULL_CHECK_OK is the
 * genuine terminal state after a LICENSED response in this dex's
 * enum — and the verdict handler and both LicenseActivity launchers
 * return immediately as defense in depth. Nothing binds to Play and
 * the block screen can never open. Required for any re-signed build
 * to open, so it defaults on; it grants no Premium by itself.
 *
 * This patch also pins the app's own integrity check bc.b(Context)
 * true. That check (signing-cert hash vs two hardcoded certs,
 * installer allowlist, debugger/hooking/emulator scans) is what
 * shows the "Security Alert — unofficial or modified version"
 * dialog: Splash/Main/PdfSelection/ConversionProgress call
 * bc.h(activity) to post that dialog when bc.b returns false, and
 * a re-signed build always fails the cert hash. It originally lived
 * only in Unlock Premium, so a build with just this patch selected
 * died at launch with that dialog (confirmed on-device
 * 2026-12-10). The pin is duplicated here so any patch subset that
 * includes the launch companion launches; applying both patches
 * inserts the same const/return twice, which is harmless.
 *
 * Same story for the converter's own second cert check,
 * PDFConverterUtil.verifyDocOrigin: conversion gates on bc.b, then
 * on verifyDocOrigin, which SHA-256s the signing cert and only
 * accepts digests starting E3 5F / C3 50. A re-signed build fails
 * it and conversion dies with the disguised toast "PDF engine
 * initialization failed. Error code: 0xE3." (confirmed on-device
 * 2026-12-10, v1.79.251). Pinned true here too, duplicated in
 * Unlock Premium, so conversion works with any subset that
 * includes this companion.
 */
@Suppress("unused")
val disablePairIPLicenseCheckPatch = bytecodePatch(
    name = "Disable PairIP license check",
    description = "Stops the app checking its Play Store licence and showing the modified-version warning, so the patched app can open and convert notes. It does not unlock Premium by itself.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DIGITAL_TO_PRINTABLE)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        val setLicensedAndReturn =
            """
                sget-object v0, Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;->FULL_CHECK_OK:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                sput-object v0, Lcom/pairip/licensecheck/LicenseClient;->licenseCheckState:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                return-void
            """.trimIndent()

        InitializeLicenseCheckFingerprint.method.addInstructions(0, setLicensedAndReturn)
        logger.info("Digital To Printable: PairIP license check disabled (initializeLicenseCheck records FULL_CHECK_OK and returns).")

        ProcessResponseFingerprint.method.addInstructions(0, "return-void")
        logger.info("Digital To Printable: PairIP license verdict handler disabled (processResponse returns immediately).")

        StartPaywallActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info("Digital To Printable: PairIP paywall launcher disabled (startPaywallActivity returns immediately).")

        StartErrorDialogActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info("Digital To Printable: PairIP error-dialog launcher disabled (startErrorDialogActivity returns immediately).")

        IntegrityCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
        logger.info("Digital To Printable: integrity check bc.b now always returns true (no modified-version dialog).")

        VerifyDocOriginFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
        logger.info("Digital To Printable: converter cert check verifyDocOrigin now always returns true (no 0xE3 conversion failure).")
    }
}
