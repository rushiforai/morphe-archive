package app.journal.patches.journal

import app.journal.patches.shared.Constants.COMPATIBILITY_JOURNAL
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

internal object LicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

@Suppress("unused")
val bypassLicenseCheckPatch = patch(
    name = "Bypass PairIP license check",
    description = "Skips the PairIP license verification that closes the app after re-signing.",
    default = true
) {
    compatibleWith(COMPATIBILITY_JOURNAL)

    execute {
        LicenseCheckFingerprint.method.replaceInstructions(0, "return-void")
    }
}
