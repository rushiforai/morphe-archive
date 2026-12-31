package me.toidicakhia.patches.calc991

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.pairip.PairIpUniversalSignatureCheckFingerprint
import me.toidicakhia.patches.pairip.PairIpUniversalStartupLaunchFingerprint
import me.toidicakhia.patches.pairip.PairIpUniversalVmInvokeFingerprint
import me.toidicakhia.patches.pairip.PairIpUniversalVmStaticInitFingerprint
import me.toidicakhia.patches.pairip.bakePairIpVmStrings
import me.toidicakhia.patches.pairip.findPairIpBridgeClasses
import me.toidicakhia.patches.pairip.loadBundledPairIpVmStrings
import me.toidicakhia.patches.pairip.restorePairIpBridgeMethods
import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY

private const val PATCH_NAME = "Calc991 Bypass PairIP"

/**
 * CalcES 7.8.4.99 ships PairIP 2.x: a modified `Application` wrapper, a
 * native interpreter (`libpairipcore.so`), a Play licensing client, signature
 * verification and 16 lifecycle methods whose bodies live in an encrypted
 * startup asset. A re-signed APK aborts with SIGSEGV inside libpairipcore.so
 * as soon as the startup program runs.
 *
 * This patch stubs the signature check and the VM entry points (never loading
 * libpairipcore.so), bakes the 1,475 VM-populated static strings (captured in
 * `pairip/vm-strings/advanced.scientific.calculator.calc991.plus.tsv`) into
 * the dex, and inlines the 16 `...$c20200603xx` bridge methods - read from
 * the APK's encrypted startup asset at patch time - over the reflective
 * stubs. No bridge dex or runtime helper is shipped.
 */
@Suppress("unused")
val pairIpBypassPatch = patch(
    name = "Bypass PairIP",
    description = "Removes the PairIP VM so the repacked app starts without its signature, installer and Play redirect checks.",
    default = true,
) {
    compatibleWith(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY)

    execute {
        // The VM used to decrypt and populate the app's static string fields
        // during startup. Bake those values into the dex instead.
        val vmStrings = loadBundledPairIpVmStrings(packageMetadata.packageName)
            ?: throw PatchException(
                "$PATCH_NAME: missing pairip/vm-strings/${packageMetadata.packageName}.tsv",
            )
        bakePairIpVmStrings(vmStrings, PATCH_NAME)

        // The native interpreter aborts with SIGSEGV on a re-signed APK, so
        // the VM entry point returns null instead of executing. The
        // background call sites discard the null result or tolerate it.
        PairIpUniversalVmInvokeFingerprint.match().method.addInstructions(
            0,
            "const/4 v0, 0x0\nreturn-object v0",
        )

        // Skip loading libpairipcore.so: executeVM() above is its only user.
        PairIpUniversalVmStaticInitFingerprint.match().method.addInstructions(0, "return-void")

        // StartupLauncher.launch runs the encrypted startup program; without
        // the VM it has nothing to launch.
        PairIpUniversalStartupLaunchFingerprint.match().method.addInstructions(0, "return-void")

        // SignatureCheck.verifyIntegrity is called from PairIP's
        // Application.attachBaseContext before the original Application runs;
        // it would throw SignatureTamperedException on a re-signed APK.
        PairIpUniversalSignatureCheckFingerprint.match().method.addInstructions(0, "return-void")

        // The VM-extracted lifecycle methods are stored in the bridge dex
        // embedded in the encrypted startup asset. Read it from the APK being
        // patched and replace the reflective stubs with the real bodies.
        val bridgeClasses = findPairIpBridgeClasses()
        if (bridgeClasses.isEmpty()) {
            throw PatchException(
                "$PATCH_NAME: PairIP bridge classes not found in the startup asset; " +
                    "calc991 7.8.4.99 is expected to contain 16 ...\$c20200603xx bridge classes.",
            )
        }
        restorePairIpBridgeMethods(bridgeClasses, PATCH_NAME)
    }
}
