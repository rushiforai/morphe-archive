package semicoloncolonel.mobilestream.patches.seveneleven.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.seveneleven.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// ─────────────────────────────────────────────────────────────────────────────
// Disable session replay (OPT-IN, default OFF).
//
// 7-Eleven embeds Mixpanel Session Replay (com.mixpanel.android.sessionreplay),
// which records what you do in the app as a replayable session. The app's
// wrapper, BaseMixpanelSessionReplayManager, starts it: init() launches the
// coroutine that calls MPSessionReplay.initialize(...), and setupSessionReplay()
// attaches the recorder to each screen. Both are made no-ops, so no session is
// ever captured. Masking setup (setupSensitiveActivities) is left alone; it does
// nothing once recording never starts.
//
// init() and setupSessionReplay() are overrides of the manager's interface, so
// their names are kept even though the rest of the app is obfuscated.
// ─────────────────────────────────────────────────────────────────────────────

private const val MANAGER =
    "Lcom/sei/android/core/managers/sessionreplay/BaseMixpanelSessionReplayManager;"

internal object SessionReplayInitFingerprint : Fingerprint(
    definingClass = MANAGER,
    name = "init",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

internal object SessionReplaySetupFingerprint : Fingerprint(
    definingClass = MANAGER,
    name = "setupSessionReplay",
    returnType = "V",
)

@Suppress("unused")
val disableSessionReplayPatch = bytecodePatch(
    name = "Disable session replay (experimental)",
    description = "Experimental. Stops Mixpanel Session Replay from recording what you do in the app.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val init = SessionReplayInitFingerprint.methodOrNull
            ?: throw PatchException("Session replay init() was not found.")
        init.returnEarly("return-void")
        SessionReplaySetupFingerprint.methodOrNull?.returnEarly("return-void")
    }
}
