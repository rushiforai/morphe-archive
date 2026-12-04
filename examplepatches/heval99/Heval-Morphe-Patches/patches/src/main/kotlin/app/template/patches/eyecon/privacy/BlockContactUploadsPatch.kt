package app.template.patches.eyecon.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON

@Suppress("unused")
val blockContactUploadsPatch = bytecodePatch(
    name = "Disable contact upload",
    description = "Stops the app from uploading your contact list to Eyecon's servers.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // The upload gate answers false, which sends both callers down the app's own
        // "uploads disabled" path. Caller-ID lookups are separate requests and stay untouched.
        val gate = UploadGateFingerprint.method
        if (gate.implementation == null) throw PatchException("Disable contact upload: upload gate has no implementation")
        gate.returnEarly(false)
    }
}
