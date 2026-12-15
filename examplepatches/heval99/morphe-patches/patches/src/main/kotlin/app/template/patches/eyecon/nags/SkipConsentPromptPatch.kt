package app.template.patches.eyecon.nags

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON

@Suppress("unused")
val skipConsentPromptPatch = bytecodePatch(
    name = "Skip contacts consent prompt",
    description = "Skips the 'How Eyecon works' consent dialog during setup.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // The "show the consent prompt?" check answers false, the answer it gives once consent was given,
        // so setup goes straight on at each of its three steps.
        val check = ConsentPromptCheckFingerprint.method
        if (check.implementation == null) throw PatchException("Skip contacts consent prompt: consent check has no implementation")
        check.returnEarly(false)
    }
}
