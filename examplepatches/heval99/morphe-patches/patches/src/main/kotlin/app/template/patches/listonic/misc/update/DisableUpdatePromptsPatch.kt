package app.template.patches.listonic.misc.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_LISTONIC

private const val UPDATE_LIBRARY = "Lcom/listonic/updatelibrary/UpdateLibrary;"

// Listonic's own Play in-app update wrapper keeps its class and method names. Each check asks
// Google Play for update info and opens the update or forced-update screen from its callback.
private fun updateCheck(name: String) = Fingerprint(
    definingClass = UPDATE_LIBRARY,
    name = name,
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ -> method.implementation != null },
)

internal val CheckForAppUpdateFingerprint = updateCheck("checkForAppUpdate")
internal val CheckForFrozenAppUpdateFingerprint = updateCheck("checkForFrozenAppUpdate")

@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = "Disable update prompts",
    description = "Stops Listonic from asking you to update the app.",
) {
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        // The regular and the forced ("frozen") update checks never ask Google Play, so neither
        // screen opens.
        CheckForAppUpdateFingerprint.method.returnEarly()
        CheckForFrozenAppUpdateFingerprint.method.returnEarly()
    }
}
