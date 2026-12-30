package app.template.patches.vianet.network

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val removeAuthorizationHeaderPatch = patch(
    name = "Remove Vianet Authorization header",
    description = "Skips adding the Authorization header in the bearer auth interceptor so authenticated requests are sent without a token.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        AuthorizationHeaderFingerprint.let { fingerprint ->
            val headerCall = fingerprint.instructionMatches[2]
            fingerprint.method.replaceInstruction(headerCall.index, "nop")
        }
    }
}
