package app.template.patches.vianet.network

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val removePlatformHeaderPatch = patch(
    name = "Remove Vianet platform header",
    description = "Skips adding the platform header in the request interceptor. The content-type header and request body are unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        PlatformHeaderFingerprint.let { fingerprint ->
            val headerCall = fingerprint.instructionMatches.last()
            fingerprint.method.replaceInstruction(headerCall.index, "nop")
        }
    }
}
