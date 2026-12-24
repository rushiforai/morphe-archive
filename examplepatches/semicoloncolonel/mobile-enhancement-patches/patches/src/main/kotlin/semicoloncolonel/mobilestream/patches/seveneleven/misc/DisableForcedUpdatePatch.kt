package semicoloncolonel.mobilestream.patches.seveneleven.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.seveneleven.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// ─────────────────────────────────────────────────────────────────────────────
// Disable forced update (OPT-IN, default OFF).
//
// When 7-Eleven's app config names a minimum version newer than the installed
// one, the app shows a blocking "A new version of the 7-Eleven App is ready"
// screen and will not let you continue. Both that hard wall and the softer
// "advice" nudge are delivered through one chokepoint,
// AppUpdateManager.notifyForceUpdate(ForceUpdateState, Handler), which posts
// the state its observers act on. That method is made a no-op, so the update
// state stays None and the app keeps working on the installed version.
//
// Matched by signature (ForceUpdateState, Handler) -> void, not by the
// obfuscated method name.
// ─────────────────────────────────────────────────────────────────────────────

private const val FORCE_UPDATE_STATE = "Lcom/sei/android/core/viewstate/ForceUpdateState;"

internal object NotifyForceUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/sei/android/core/managers/AppUpdateManager;",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.map { it.toString() } ==
            listOf(FORCE_UPDATE_STATE, "Landroid/os/Handler;")
    },
)

@Suppress("unused")
val disableForcedUpdatePatch = bytecodePatch(
    name = "Disable forced update (experimental)",
    description = "Experimental. Stops the blocking \"please update\" screen so the app keeps working on the " +
        "installed version.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val method = NotifyForceUpdateFingerprint.methodOrNull
            ?: throw PatchException("AppUpdateManager.notifyForceUpdate was not found.")
        method.returnEarly("return-void")
    }
}
