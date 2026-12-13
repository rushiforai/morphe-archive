package app.rimixyz.patches.ampereflow

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_AMPEREFLOW
import app.rimixyz.patches.shared.verifyTarget

/**
 * Keeps patched installs from being closed at startup.
 *
 * The manifest declares the PairIP wrapper as the application class. Its
 * attachBaseContext calls LicenseClient.checkLicense before delegating to
 * the real application. That call starts the local installer check and
 * the remote license check; an install outside the Play Store fails the
 * installer check, and a failure opens a license activity that exits the
 * process. Returning early from checkLicense leaves the wrapper, the
 * super call, the application initialization, and the real billing flow
 * untouched. The repeated checks are scheduled from inside checkLicense
 * itself, so neutralizing this single entry point stops the whole chain.
 * The PairIP classes and libraries stay in place, inert.
 */
@Suppress("unused")
val disablePairIpLicenseCheckInAmpereFlowPatch = patch(
    name = "Disable PairIP license check",
    description = "Skips the startup PairIP license check so patched installs can launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AMPEREFLOW)

    execute {
        verifyTarget(COMPATIBILITY_AMPEREFLOW)

        PairIpLicenseCheckFingerprint.method.returnEarly()
    }
}
