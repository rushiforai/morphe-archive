package app.template.patches.esewa.root

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val bypassRootDetectionPatch = patch(
    name = "Bypass root detection",
    description = "Makes the client-side root check return false, so the root detection dialog is not shown. " +
        "Play Integrity verdicts are evaluated server-side and are unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        RootDetectionFingerprint.method.returnEarly(false)
    }
}
