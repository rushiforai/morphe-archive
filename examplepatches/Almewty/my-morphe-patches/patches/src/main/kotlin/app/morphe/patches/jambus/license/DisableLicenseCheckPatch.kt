package app.morphe.patches.jambus.license

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.jambus.shared.Constants.COMPATIBILITY_JAM_BUS

/**
 * Matches PairIP's LicenseClient.checkLicense(Context), the single entry
 * point that the PairIP Application and LicenseContentProvider both call at
 * startup.
 */
private object CheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Skips PairIP's Play license check. Any patched install has a different
 * signer and Morphe as its installer, so the check would fail and end the
 * app. Every Jam Bus Sandfall patch depends on this one, so it is unnamed
 * and never listed on its own.
 */
internal val disableLicenseCheckPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_JAM_BUS)

    execute {
        CheckLicenseFingerprint.method.addInstruction(0, "return-void")
    }
}
