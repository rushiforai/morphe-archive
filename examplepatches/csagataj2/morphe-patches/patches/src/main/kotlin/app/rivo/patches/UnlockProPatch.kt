package app.rivo.patches

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rivo.patches.shared.Constants.COMPATIBILITY_RIVO

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks all Rivo Pro features without a subscription.",
    default = true
) {
    compatibleWith(COMPATIBILITY_RIVO)

    dependsOn(bypassPairipPatch)

    execute {
        // The active Pro getter calls the lifetime getter, so patching both
        // also disables ads through the app's own ad gate.
        RivoLifetimeProFingerprint.method.returnEarly(true)
        RivoActiveProFingerprint.method.returnEarly(true)
    }
}
