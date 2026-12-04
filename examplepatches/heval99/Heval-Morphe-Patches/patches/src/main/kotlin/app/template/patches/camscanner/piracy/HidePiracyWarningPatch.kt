package app.template.patches.camscanner.piracy

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.camscanner.PirateDialogFingerprint
import app.template.patches.camscanner.PirateToastFingerprint
import app.template.patches.shared.Constants.COMPATIBILITY_CAMSCANNER

/**
 * PirateAppControl.O8 shows the "This CamScanner copy is not genuine" dialog and returns true;
 * callers use that value to stay on the local fallback path. The dialog and the matching toast are
 * removed, but the return value stays true: forcing false sends editing into the genuine path,
 * which then fails the signature check.
 */
@Suppress("unused")
val hidePiracyWarningPatch = bytecodePatch(
    name = "Hide piracy warning",
    description = "Removes the not-genuine dialog and toast.",
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)

    execute {
        PirateDialogFingerprint.method.returnEarly(true)
        PirateToastFingerprint.method.returnEarly()
    }
}
