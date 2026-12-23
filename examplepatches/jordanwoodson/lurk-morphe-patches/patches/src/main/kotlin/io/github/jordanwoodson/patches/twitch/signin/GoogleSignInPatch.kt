package io.github.jordanwoodson.patches.twitch.signin

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.shared.apps.GOOGLE_SIGN_IN
import io.github.jordanwoodson.patches.shared.apps.TWITCH
import io.github.jordanwoodson.patches.shared.apps.googleSignIn
import io.github.jordanwoodson.patches.shared.apps.googleSignInManifest
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.shared.requireLowRegisters
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.twitch.shared.freeRegister
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private val manifestPatch = googleSignInManifest(TWITCH)

@Suppress("unused")
val googleSignInPatch = bytecodePatch(
    name = "Google sign-in",
    description = "Lets you sign in with Google in the patched app through MicroG RE, if it is installed.",
) {
    googleSignIn(TWITCH, twitchSettingsPatch, manifestPatch) { askPlayServicesLibrary() }
}

/**
 * Twitch asks Credential Manager for the Google account. From Android 14 the request goes to Android, which hands
 * it to the real Play services. A request with only the Google option goes to Play services' library instead,
 * as on older Android versions, and the shared hook leads that to microG.
 */
private fun BytecodePatchContext.askPlayServicesLibrary() {
    val option = GoogleOptionFingerprint.twitchMatch("Google sign-in option")
    option.classDef.interfaces.add("${GOOGLE_SIGN_IN.removeSuffix(";")}\$Option;")

    val method = CredentialProviderFingerprint.twitchMatch("credential provider").method
    val references = method.implementation!!.instructions.mapNotNull { instruction ->
        (instruction as? ReferenceInstruction)?.let { instruction.opcode to it.reference }
    }
    // The request's options, read in the search for a restored credential.
    val options = references.mapNotNull { (opcode, reference) ->
        (reference as? FieldReference)?.takeIf { opcode == Opcode.IGET_OBJECT && it.type == "Ljava/util/List;" }
    }.distinct().singleOrNull() ?: throw PatchException("Twitch: the credential provider reads no list of options")
    // Play services' library: the first provider the method returns, for a restored credential.
    val library = references.firstNotNullOfOrNull { (_, reference) ->
        (reference as? MethodReference)?.takeIf {
            it.definingClass == method.parameterTypes[0].toString() && it.returnType == method.returnType &&
                it.parameterTypes.isEmpty()
        }
    } ?: throw PatchException("Twitch: the credential provider has no way to Play services' library")

    val chooser = method.parameterRegister(0)
    val request = method.parameterRegister(1)
    val scratch = method.freeRegister(0, listOf(chooser, request), "credential provider")
    method.requireLowRegisters("credential provider", chooser, request, scratch)
    method.addInstructionsWithLabels(
        0,
        """
            instance-of v$scratch, v$request, ${options.definingClass}
            if-eqz v$scratch, :lurk_stock
            check-cast v$request, ${options.definingClass}
            iget-object v$scratch, v$request, $options
            ${invokeStatic("$GOOGLE_SIGN_IN->throughLibrary(Ljava/util/List;)Z", scratch)}
            move-result v$scratch
            if-eqz v$scratch, :lurk_stock
            invoke-virtual { v$chooser }, $library
            move-result-object v$scratch
            if-eqz v$scratch, :lurk_stock
            return-object v$scratch
        """,
        ExternalLabel("lurk_stock", method.getInstruction(0)),
    )
}
