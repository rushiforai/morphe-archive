package app.rimixyz.patches.thenotch

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THENOTCH
import app.rimixyz.patches.shared.verifyTarget

/**
 * Keeps patched installs from being closed at startup.
 *
 * The manifest declares the PairIP wrapper as the application class. Its attachBaseContext calls
 * LicenseClient.checkLicense before delegating to the real application. That call starts both the
 * local installer check and the remote license check; a failure opens an activity that exits the
 * process. Removing only this invocation leaves the application initialization and the real
 * billing flow untouched. No licensing content provider is declared, so this is the only trigger.
 */
@Suppress("unused")
val disablePairIpLicenseCheckInTheNotchPatch = patch(
    name = "Disable PairIP license check",
    description = "Skips the startup license check that can close patched installs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THENOTCH)

    execute {
        verifyTarget(COMPATIBILITY_THENOTCH)

        PairIpLicenseCheckFingerprint.let { match ->
            val call = match.instructionMatches.first()
            match.method.replaceInstruction(call.index, "nop")
        }
    }
}
