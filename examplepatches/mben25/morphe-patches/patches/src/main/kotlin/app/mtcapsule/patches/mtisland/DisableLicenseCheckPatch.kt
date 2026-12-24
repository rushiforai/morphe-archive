package app.mtcapsule.patches.mtisland

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.mtcapsule.patches.shared.Constants.COMPATIBILITY_MT_CAPSULE

/**
 * pairip's `Application` wrapper calls `LicenseClient.checkLicense(Context)` on every process
 * start, the capsule's accessibility service included. A re-signed APK is never Play-licensed,
 * so the check sends the user to the Play Store listing. pairip classes are not obfuscated.
 */
private object CheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V"
)

@Suppress("unused")
val disableLicenseCheckPatch = bytecodePatch(
    name = "Disable License Check",
    description = "Stops the app from opening the Play Store because the patched APK is not licensed.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MT_CAPSULE)

    execute {
        CheckLicenseFingerprint.method.addInstruction(0, "return-void")
    }
}
