package app.template.patches.eyecon.updates

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON

@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = "Disable update prompts",
    description = "Stops Eyecon from asking you to update the app.",
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // The update query returns before it asks Play, the same exit the app takes when its
        // remote config turns update checks off.
        val query = UpdateQueryFingerprint.method
        if (query.implementation == null) throw PatchException("Disable update prompts: update query has no implementation")
        query.returnEarly()
    }
}
