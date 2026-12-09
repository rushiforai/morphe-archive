package semicoloncolonel.mobilestream.patches.zedge.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.zedge.shared.Constants

// Google's Pairip licensing (com.pairip.licensecheck) asks Play whether this
// install came from Play and blocks the app when it did not. Every re-signed
// build fails it and is shown the LicenseActivity error dialog, then closed.
//
// This forces the check to pass and neutralises the error/close-app paths so
// the app proceeds to its own UI. It is the on-device license check only; it
// does not touch Play Integrity attestation and unlocks no paid content.
//
// Credit for the approach: hoo-dles / kondratjev (license check). Same shape as
// the repo's other Pairip license patches (FreeDrama, Fox One, DealSeek, ...).

private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val LICENSE_ACTIVITY = "Lcom/pairip/licensecheck/LicenseActivity;"

private fun named(classType: String, methodName: String, ret: String? = null) = Fingerprint(
    custom = { method, classDef ->
        classDef.type == classType && method.name == methodName &&
            (ret == null || method.returnType == ret)
    },
)

internal object IsLocalCheckPassedFingerprint : Fingerprint(
    returnType = "Z",
    custom = { method, classDef ->
        classDef.type == LICENSE_CLIENT && method.name == "isLocalCheckPassed"
    },
)
private val HandleErrorFingerprint = named(LICENSE_CLIENT, "handleError", "V")
private val ProcessResponseFingerprint = named(LICENSE_CLIENT, "processResponse", "V")
internal object ValidateResponseFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        (classDef.type == "Lcom/pairip/licensecheck/LicenseResponseHelper;" ||
            classDef.type == "Lcom/pairip/licensecheck/ResponseValidator;") &&
            method.name == "validateResponse"
    },
)

private val licenseActivityVoidMethods = listOf(
    "showErrorDialog", "showPaywallAndCloseApp", "closeApp", "exitApp", "closeAllTasks",
)

@Suppress("unused")
val disablePairipLicensePatch = bytecodePatch(
    name = "Disable Pairip license check",
    description = "Lets the re-signed app start by passing Pairip's license check and skipping its error dialog.",
) {
    category("Setup")
    compatibleWith(Constants.COMPATIBILITY)

    // A root mount keeps the stock package name and Google's signature, so it
    // has no use for this patch. Every re-signed install needs it to start.
    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.REQUIRED
        }
    }

    execute {
        IsLocalCheckPassedFingerprint.methodOrNull?.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        ProcessResponseFingerprint.methodOrNull?.addInstructions(0, "const/4 p1, 0x0")
        HandleErrorFingerprint.methodOrNull?.addInstructions(0, "return-void")
        ValidateResponseFingerprint.methodOrNull?.addInstructions(0, "return-void")

        licenseActivityVoidMethods.forEach { name ->
            named(LICENSE_ACTIVITY, name, "V").methodOrNull?.addInstructions(0, "return-void")
        }
        // logAndShowErrorDialog has two overloads ((String) and
        // (String, Exception)); neutralise both.
        classDefByOrNull(LICENSE_ACTIVITY)?.let {
            mutableClassDefBy(LICENSE_ACTIVITY).methods
                .filter { it.name == "logAndShowErrorDialog" && it.returnType == "V" }
                .forEach { it.addInstructions(0, "return-void") }
        }
    }
}
