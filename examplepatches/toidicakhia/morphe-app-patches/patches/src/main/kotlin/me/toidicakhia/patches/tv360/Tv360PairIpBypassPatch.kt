package me.toidicakhia.patches.tv360

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.pairip.bakePairIpVmStrings
import me.toidicakhia.patches.pairip.findPairIpBridgeClasses
import me.toidicakhia.patches.pairip.loadBundledPairIpVmStrings
import me.toidicakhia.patches.pairip.restorePairIpBridgeMethods
import me.toidicakhia.patches.shared.Constants.TV360_COMPATIBILITY
import me.toidicakhia.patches.shared.bypassPairIpLicenseClient

private const val PATCH_NAME = "TV360 Bypass PairIP"

/**
 * TV360 6.7.4 ships PairIP 2.x: a modified `Application` wrapper, a native
 * interpreter (`libpairipcore.so`), a Play licensing client, signature
 * verification and 20 VM-extracted lifecycle methods whose bodies live inside
 * the encrypted startup asset. A re-signed APK aborts with SIGSEGV inside
 * libpairipcore.so as soon as the startup program runs, and Play licensing
 * shows its "Get this app from Play" dialog.
 *
 * This patch stubs the licensing client and signature check, makes
 * `VMRunner.invoke` return null without loading libpairipcore.so, bakes the
 * 1,553 VM-populated static strings (captured in
 * `pairip/vm-strings/com.viettel.tv360.tsv`) into the dex, and replaces the
 * reflective lifecycle stubs with the real method bodies read from the
 * embedded bridge dex inside the APK's startup asset. No bridge dex or
 * runtime helper is shipped in the APK.
 */
@Suppress("unused")
val tv360PairIpBypassPatch = patch(
    name = "Bypass PairIP",
    description = "Removes the PairIP VM and Play licensing checks so the re-signed app starts without its signature, " +
        "installer and \"Get this app from Play\" checks. Restores the VM-extracted lifecycle methods from the " +
        "startup asset and bakes the captured VM strings into the dex.",
    default = true,
) {
    compatibleWith(TV360_COMPATIBILITY)

    execute {
        // The VM used to decrypt and populate the app's static string fields
        // during startup. Bake those values into the dex instead.
        val vmStrings = loadBundledPairIpVmStrings(packageMetadata.packageName)
            ?: throw PatchException(
                "$PATCH_NAME: missing pairip/vm-strings/${packageMetadata.packageName}.tsv",
            )
        bakePairIpVmStrings(vmStrings, PATCH_NAME)

        // Stub the Play licensing client / dialog entry points and make the
        // local installer checks pass.
        bypassPairIpLicenseClient(includeLocalChecks = true, minRequired = 8)

        // The native interpreter aborts with SIGSEGV on a re-signed APK, so
        // the VM entry point returns null instead of executing.
        PairIpVmInvokeFingerprint.matchSingle().method.addInstructions(
            0,
            "const/4 v0, 0x0\nreturn-object v0",
        )

        // Skip loading libpairipcore.so: executeVM() above is its only user.
        PairIpVmStaticInitFingerprint.matchSingle().method.addInstructions(0, "return-void")

        // StartupLauncher.launch runs in App's static initializer and in the
        // PairIP ApplicationComponentFactory hooks; without the VM it has
        // nothing to launch.
        PairIpStartupLaunchFingerprint.matchSingle().method.returnEarly()

        // SignatureCheck.verifyIntegrity is called from PairIP's
        // Application.attachBaseContext before the original Application runs;
        // it would throw SignatureTamperedException on a re-signed APK.
        PairIpSignatureCheckFingerprint.matchSingle().method.returnEarly()

        // The VM-extracted lifecycle methods are stored in the bridge dex
        // embedded in the encrypted startup asset. Read it from the APK being
        // patched and replace the reflective stubs with the real bodies.
        val bridgeClasses = findPairIpBridgeClasses()
        if (bridgeClasses.isEmpty()) {
            throw PatchException(
                "$PATCH_NAME: PairIP bridge classes not found in the startup asset; " +
                    "TV360 6.7.4 is expected to contain 20 ...\$c20200603xx bridge classes.",
            )
        }
        restorePairIpBridgeMethods(bridgeClasses, PATCH_NAME)
    }
}
