package me.toidicakhia.patches.pairip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.bypassPairIpLicenseClient

private const val PATCH_NAME = "Bypass PairIP (universal)"

/**
 * Universal PairIP bypass that works on any PairIP-protected APK:
 *
 * - **PairIP 1.x (license-only)**: stubs the Play licensing client, license
 *   dialog entry points and local installer checks.
 * - **PairIP 2.x (VM + license)**: additionally replaces `StartupLauncher`,
 *   `VMRunner` and `SignatureCheck` so the native `libpairipcore.so`
 *   interpreter never runs on a re-signed APK. The lifecycle methods that
 *   PairIP extracted into `...$c<digits>` bridge classes (found inside the
 *   encrypted IAP startup asset) get their real bodies back in place of the
 *   reflective stubs, and the VM-populated static strings captured for the
 *   package (under `pairip/vm-strings/<package>.tsv`) are baked into the dex.
 *
 * The patch is opt-in (`default = false`) because app-specific `Bypass PairIP`
 * patches already cover the supported apps; use this one for new PairIP apps
 * or when an app has no dedicated patch yet. Apps with no PairIP classes are
 * left untouched.
 */
@Suppress("unused")
val pairIpUniversalPatch = patch(
    name = PATCH_NAME,
    description = "Universal PairIP bypass: stubs Play licensing, signature and VM checks, restores the VM-extracted " +
        "bridge methods from the embedded startup dex and bakes the captured VM strings. Opt-in; app-specific " +
        "Bypass PairIP patches are preferred for supported apps.",
    default = false,
) {
    execute {
        val hasPairIp = PAIRIP_CLASS_MARKERS.any { classDefByOrNull(it) != null }
        if (!hasPairIp) return@execute

        // 1. Play licensing client / dialog and local installer checks.
        bypassPairIpLicenseClient(requireAtLeastOne = false, includeLocalChecks = true)

        // 2. Signature verification, native VM loader and VM entry points.
        var stubbed = 0
        PairIpUniversalSignatureCheckFingerprint.methodOrNull?.let {
            it.returnEarly()
            stubbed++
        }
        PairIpUniversalVmStaticInitFingerprint.methodOrNull?.let {
            it.returnEarly()
            stubbed++
        }
        PairIpUniversalVmInvokeFingerprint.methodOrNull?.let {
            it.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
            stubbed++
        }
        PairIpUniversalStartupLaunchFingerprint.methodOrNull?.let {
            it.returnEarly()
            stubbed++
        }

        // 3. PairIP 2.x: restore the lifecycle methods that the startup VM
        // pulled into its hidden bridge dex and bake the VM strings.
        val pairIpVm = classDefByOrNull("Lcom/pairip/StartupLauncher;") != null ||
            classDefByOrNull("Lcom/pairip/VMRunner;") != null
        val bridgeClasses = if (pairIpVm) findPairIpBridgeClasses() else emptyList()
        if (bridgeClasses.isNotEmpty()) {
            restorePairIpBridgeMethods(bridgeClasses, PATCH_NAME)
        }

        val vmStrings = loadBundledPairIpVmStrings(packageMetadata.packageName)
        if (vmStrings != null) {
            bakePairIpVmStrings(vmStrings, PATCH_NAME)
        } else if (pairIpVm) {
            if (hasPairIpStringHolders()) {
                throw PatchException(
                    "$PATCH_NAME: PairIP VM strings for ${packageMetadata.packageName} are not bundled. " +
                        "Capture them from a stock install into " +
                        "patches/src/main/resources/pairip/vm-strings/${packageMetadata.packageName}.tsv " +
                        "(see patches/src/main/resources/pairip/README.md).",
                )
            }
        }

        if (stubbed == 0 &&
            classDefByOrNull("Lcom/pairip/licensecheck/LicenseClient;") == null &&
            bridgeClasses.isEmpty() &&
            vmStrings == null
        ) {
            throw PatchException(
                "$PATCH_NAME: PairIP classes were found but none of the known PairIP entry points matched.",
            )
        }
    }
}
