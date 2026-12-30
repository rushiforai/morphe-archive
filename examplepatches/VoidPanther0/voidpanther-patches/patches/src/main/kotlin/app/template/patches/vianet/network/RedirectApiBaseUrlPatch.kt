package app.template.patches.vianet.network

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val REDIRECT_BASE_URL = "http://10.0.2.2:8080/"

@Suppress("unused")
val redirectApiBaseUrlPatch = patch(
    name = "Redirect Vianet API base URL",
    description = "Rewrites the Retrofit base URL to http://10.0.2.2:8080/ so API requests target a local proxy host.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        ApiBaseUrlFingerprint.let { fingerprint ->
            val urlMatch = fingerprint.instructionMatches[0]
            val register = urlMatch.getInstruction<OneRegisterInstruction>().registerA
            fingerprint.method.replaceInstruction(
                urlMatch.index,
                "const-string v$register, \"$REDIRECT_BASE_URL\"",
            )
        }
    }
}
