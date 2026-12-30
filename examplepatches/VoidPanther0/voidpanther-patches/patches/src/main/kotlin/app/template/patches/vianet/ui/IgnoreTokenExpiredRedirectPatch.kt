package app.template.patches.vianet.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val ignoreTokenExpiredRedirectPatch = patch(
    name = "Ignore Vianet token-expired redirect",
    description = "Skips the LoginActivity launch in MainScreenActivity when the expired-token path runs. UI-only: server requests still require a valid session token.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        MainScreenTokenExpiredRedirectFingerprint.let { fingerprint ->
            val launchCall = fingerprint.instructionMatches.first()
            fingerprint.method.replaceInstruction(launchCall.index, "nop")
        }
    }
}
