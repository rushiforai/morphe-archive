package app.archivetune.patches.cookies

import app.archivetune.patches.shared.Constants.COMPATIBILITY_ARCHIVETUNE
import app.archivetune.patches.shared.archiveTuneExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/archivetune/microg/extension/TokenCookies;"

@Suppress("unused")
val keepTokenCookiesPatch = patch(
    name = "Keep playback token cookies",
    description = "For the \"BotGuard request was redirected more than 5 times\" error. Before playing, ArchiveTune " +
        "visits youtube.com to make a playback token and throws away the cookies YouTube sets, so when Google's " +
        "\"unusual traffic\" check lets it through, it gets sent straight back to the check. This keeps those " +
        "youtube.com cookies in memory and sends them back on the next token requests, as a browser would. " +
        "Your account and sign-in are not involved.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ARCHIVETUNE)
    dependsOn(archiveTuneExtensionPatch)

    execute {
        // 1. Keep the cookies each token response sets.
        TokenResponseFingerprint.method.let { method ->
            if (method.parameterTypes.size != 1) {
                throw PatchException("outcomeOf has an unexpected signature; the patch needs updating.")
            }
            val response = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p0" else "p1"
            method.addInstructions(
                0,
                "invoke-static/range { $response .. $response }, $EXTENSION_CLASS->remember(Ljava/lang/Object;)V",
            )
        }

        // 2. Add them to the Cookie header the app sets on youtube.com token requests, right after it loads its own
        //    "SOCS=CAE=" value and before it passes it to Request.Builder.header().
        TokenRequestFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val constIndex = fingerprint.instructionMatches.first().index
            val valueRegister = method.getInstruction<OneRegisterInstruction>(constIndex).registerA

            val call = method.getInstruction<FiveRegisterInstruction>(constIndex + 1)
            val target = (call as? ReferenceInstruction)?.reference as? MethodReference
            if (call.opcode != Opcode.INVOKE_VIRTUAL || target?.name != "header" ||
                target.definingClass != "Lokhttp3/Request\$Builder;" || call.registerCount != 3 ||
                call.registerE != valueRegister
            ) {
                throw PatchException("The token request's cookie header was compiled differently; the patch needs updating.")
            }
            val builderRegister = call.registerC
            if (builderRegister > 15 || valueRegister > 15) {
                throw PatchException("Token request registers are out of range for the cookie hook.")
            }

            method.addInstructions(
                constIndex + 1,
                """
                    invoke-static { v$builderRegister, v$valueRegister }, $EXTENSION_CLASS->header(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$valueRegister
                """,
            )
        }
    }
}
