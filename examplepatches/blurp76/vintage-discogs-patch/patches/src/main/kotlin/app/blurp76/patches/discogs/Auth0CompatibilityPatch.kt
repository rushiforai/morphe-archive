package app.blurp76.patches.discogs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.writeRegister
import com.android.tools.smali.dexlib2.Opcode

private const val ORIGINAL_SCHEME = "demo"
private const val AUTH0_SCHEME = "com.discogs.app.auth0"
private const val AUTH0_CLIENT_ID = "nIg9Lm2OHh6Ld7ZvVn4B0WFJ0XMlVV4s"
private const val ORIGINAL_CALLBACK =
    "demo://login.discogs.com/android/com.discogs.app/callback"
private const val AUTH0_CALLBACK =
    "com.discogs.app.auth0://login.discogs.com/android/com.discogs.app/callback"

private object MainActivityLogoutFingerprint : Fingerprint(
    definingClass = "Lcom/discogs/app/MainActivity;",
    name = "logOut",
    filters = listOf(
        methodCall(smali = "Lcom/launchdarkly/sdk/android/v0;->a(Ljava/lang/String;Z)Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

private object MainActivityAuthCallbackFingerprint : Fingerprint(
    definingClass = "Lcom/discogs/app/MainActivity;",
    name = "logOut",
    filters = listOf(
        string(ORIGINAL_SCHEME),
        string(ORIGINAL_CALLBACK),
    ),
)

private object AuthenticationFragmentLaunchFingerprint : Fingerprint(
    definingClass = "Lcom/discogs/app/fragments/profile/AuthenticationFragment;",
    name = "onCreateView",
    filters = listOf(
        methodCall(smali = "Lcom/launchdarkly/sdk/android/v0;->a(Ljava/lang/String;Z)Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

private object AuthenticationFragmentCallbackFingerprint : Fingerprint(
    definingClass = "Lcom/discogs/app/fragments/profile/AuthenticationFragment;",
    name = "startAuth0",
    filters = listOf(
        string(ORIGINAL_SCHEME),
        string(ORIGINAL_CALLBACK),
    ),
)

private object NetworkAuthFingerprint : Fingerprint(
    definingClass = "Lcom/discogs/app/misc/network/OkHttpInterceptor;",
    name = "intercept",
    filters = listOf(
        fieldAccess(smali = "Lcom/discogs/app/misc/StaticValues;->enable_auth0_flag_key:Ljava/lang/String;"),
        methodCall(smali = "Lcom/launchdarkly/sdk/android/v0;->a(Ljava/lang/String;Z)Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        fieldAccess(smali = "Lcom/discogs/app/misc/network/OkHttpInterceptor;->state:Lnet/openid/appauth/c;"),
    ),
)

private val auth0ResourcesPatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest
                .elementByAttribute("android:scheme", ORIGINAL_SCHEME)
                .setAttribute("android:scheme", AUTH0_SCHEME)
        }

        resourceXml("res/values/strings.xml").use { strings ->
            strings.resource("com_auth0_client_id").text = AUTH0_CLIENT_ID
        }
    }
}

@Suppress("unused")
val auth0CompatibilityPatch = patch(
    name = "Auth0 compatibility",
    description = "Uses the Auth0 flow and callback configuration expected by Discogs 2.39.8.",
    default = true,
) {
    compatibleWith(discogsCompatibility)
    dependsOn(auth0ResourcesPatch)

    execute {
        val networkMatches = NetworkAuthFingerprint.instructionMatchesOrNull
            ?: throw PatchException("Could not find the network Auth0 flag")
        val flagRegister = networkMatches[2].instruction.writeRegister
        NetworkAuthFingerprint.method.addInstructionsAtControlFlowLabel(
            networkMatches[3].index,
            "const/4 v$flagRegister, 0x1",
        )

        listOf(
            MainActivityLogoutFingerprint,
            AuthenticationFragmentLaunchFingerprint,
        ).forEach { fingerprint ->
            val match = fingerprint.instructionMatchesOrNull?.singleOrNull { matched ->
                matched.instruction.opcode == Opcode.MOVE_RESULT
            } ?: throw PatchException("Could not find the Auth0 feature flag result")

            fingerprint.method.addInstruction(
                match.index + 1,
                "const/4 v${match.instruction.writeRegister}, 0x1",
            )
        }

        listOf(
            MainActivityAuthCallbackFingerprint,
            AuthenticationFragmentCallbackFingerprint,
        ).forEach { fingerprint ->
            val matches = fingerprint.instructionMatchesOrNull
                ?: throw PatchException("Could not find the Auth0 callback strings")

            if (matches.size != 2) {
                throw PatchException("Expected two Auth0 callback strings")
            }
            val scheme = matches[0]
            val callback = matches[1]

            fingerprint.method.replaceInstruction(
                scheme.index,
                "const-string v${scheme.instruction.writeRegister}, \"$AUTH0_SCHEME\"",
            )
            fingerprint.method.replaceInstruction(
                callback.index,
                "const-string v${callback.instruction.writeRegister}, \"$AUTH0_CALLBACK\"",
            )
        }
    }
}

