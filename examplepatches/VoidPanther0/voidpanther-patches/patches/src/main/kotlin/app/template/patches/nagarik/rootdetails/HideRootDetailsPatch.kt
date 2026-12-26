package app.template.patches.nagarik.rootdetails

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_NAGARIK_APP

@Suppress("unused")
val hideRootDetailsPatch = patch(
    name = "Hide root detection details",
    description = "Makes the safe_device root, emulator and su-path detail checks return false. " +
        "This hides entries from the app's root report; it does not make the device unrooted.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NAGARIK_APP)

    execute {
        // Every target is a static ()Z with no monitor, so early return is safe.
        ObviousRootPathsFingerprint.method.returnEarly(false)
        DangerousBuildPropsFingerprint.method.returnEarly(false)
        EmulatorFingerprintStrings.method.returnEarly(false)
        SuBinaryPathsFingerprint.method.returnEarly(false)
        SecondarySuPathScanFingerprint.method.returnEarly(false)
    }
}
