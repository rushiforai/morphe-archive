package app.template.patches.peptiq

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_PEPTIQ
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Bypasses the PairIP / Google Play licensing check that blocks PeptIQ when it
 * is installed outside the Play Store (which is what Morphe does when it
 * re-signs the patched APK).
 *
 * `com.pairip.application.Application.attachBaseContext()` calls
 * `LicenseClient.checkLicense(context)` before delegating to the real
 * application. We replace that call with a `nop`, so the license check never
 * runs and the "download this app from the Play Store" dialog never appears.
 */
@Suppress("unused")
val peptiqBypassLicenseCheckPatch = bytecodePatch(
    name = "PeptIQ Bypass Play License Check",
    description = "Disables the PairIP/Play licensing check so PeptIQ runs when installed outside the Play Store.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PEPTIQ)

    execute {
        val method = PairipApplicationAttachBaseContextFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        val checkLicenseIndex = instructions.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref != null &&
                ref.name == "checkLicense" &&
                ref.definingClass == "Lcom/pairip/licensecheck/LicenseClient;"
        }
        if (checkLicenseIndex < 0) {
            throw PatchException("PeptIQ: LicenseClient.checkLicense call not found in attachBaseContext")
        }

        method.replaceInstruction(checkLicenseIndex, "nop")
    }
}
