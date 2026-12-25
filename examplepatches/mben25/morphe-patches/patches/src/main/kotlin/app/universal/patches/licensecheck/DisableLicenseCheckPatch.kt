package app.universal.patches.licensecheck

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch

/**
 * pairip's `Application` wrapper and `LicenseContentProvider` call `LicenseClient.checkLicense(Context)`
 * on every process start. A re-signed APK is never Play-licensed, so the check sends the user to the
 * Play Store listing. pairip classes are not obfuscated, so one fingerprint fits every app that ships it.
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
    description = "Stops apps protected by pairip from opening the Play Store because the patched APK is not licensed. " +
        "Does nothing in apps without pairip.",
    default = true
) {
    execute {
        // Universal: apps without pairip have no such method, nothing to do.
        CheckLicenseFingerprint.methodOrNull?.addInstruction(0, "return-void")
    }
}
