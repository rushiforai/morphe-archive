package semicoloncolonel.mobilestream.patches.betamaniac.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.betamaniac.shared.Constants

// Beta Maniac ships Google's Pairip licensing (com.pairip.licensecheck), the
// bytecode license-check tier only: no libpairipcore.so and no VMRunner. It
// asks Play whether this install came from Play and blocks the app when it did
// not, so every re-signed build fails it and LicenseActivity closes the app.
//
// This forces the check to pass and neutralises the error/close-app paths so
// the app proceeds to its own UI. It is the on-device license check only; it
// does not touch Play Integrity attestation and unlocks no paid content. The
// app cannot start without it on a re-signed install, so it is required there
// and unavailable on a root mount (which keeps Google's signature).
//
// Credit for the approach: hoo-dles / kondratjev (license check).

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
        // Force the local check to pass and treat every response as licensed.
        IsLocalCheckPassedFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        ProcessResponseFingerprint.method.addInstructions(0, "const/4 p1, 0x0")
        HandleErrorFingerprint.methodOrNull?.addInstructions(0, "return-void")
        ValidateResponseFingerprint.methodOrNull?.addInstructions(0, "return-void")

        // Neutralise LicenseActivity's error dialog and the app-close paths.
        licenseActivityVoidMethods.forEach { name ->
            named(LICENSE_ACTIVITY, name, "V").methodOrNull?.addInstructions(0, "return-void")
        }
        named(LICENSE_ACTIVITY, "logAndShowErrorDialog").methodOrNull?.addInstructions(0, "return-void")
    }
}
