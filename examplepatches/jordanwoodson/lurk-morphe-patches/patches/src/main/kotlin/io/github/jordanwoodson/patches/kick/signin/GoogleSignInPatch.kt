package io.github.jordanwoodson.patches.kick.signin

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.apps.GOOGLE_SIGN_IN
import io.github.jordanwoodson.patches.shared.apps.KICK
import io.github.jordanwoodson.patches.shared.apps.googleSignIn
import io.github.jordanwoodson.patches.shared.apps.googleSignInManifest
import io.github.jordanwoodson.patches.shared.compose.AppCode
import io.github.jordanwoodson.patches.shared.freeRegister
import io.github.jordanwoodson.patches.shared.invokeStatic

private const val TOKEN_ARGUMENTS = "(Landroid/content/Context;Landroid/accounts/Account;Ljava/lang/String;)Ljava/lang/String;"

private val manifestPatch = googleSignInManifest(KICK)

@Suppress("unused")
val googleSignInPatch = bytecodePatch(
    name = "Google sign-in",
    description = "Lets you sign in with Google in the patched app through MicroG RE, if it is installed.",
) {
    googleSignIn(KICK, kickSettingsPatch, manifestPatch) {
        openMicroGScreen()
        askMicroGForAccessToken()
    }
}

/** The library's activity starts the account screen by intent; the extension points that intent at microG. */
private fun BytecodePatchContext.openMicroGScreen() {
    val method = SignInScreenFingerprint.kickMatch("Google account screen").method
    val start = method.callIndex("startActivityForResult")
    val intent = method.getInstruction<FiveRegisterInstruction>(start).registerD
    method.addInstructions(start, """
        ${invokeStatic("$GOOGLE_SIGN_IN->screen(Landroid/content/Intent;)Landroid/content/Intent;", intent)}
        move-result-object v$intent
    """)
}

/** The library asks Play services for the token by account name, and that account is microG's. */
private fun BytecodePatchContext.askMicroGForAccessToken() {
    val method = AccessTokenFingerprint.kickMatch("Google access token").method
    val request = method.callIndex("getToken", TOKEN_ARGUMENTS)
    val arguments = method.getInstruction<FiveRegisterInstruction>(request)
    val result = method.getInstruction(request + 1)
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("Kick: the Google access token isn't used")
    val token = (result as OneRegisterInstruction).registerA
    val given = listOf(arguments.registerC, arguments.registerD, arguments.registerE)
    val scratch = method.freeRegister(AppCode(COMPATIBILITY_KICK), request, given + token, "the Google access token")
    method.addInstructionsWithLabels(
        request,
        """
            ${invokeStatic("$GOOGLE_SIGN_IN->accessToken$TOKEN_ARGUMENTS", *given.toIntArray())}
            move-result-object v$scratch
            if-eqz v$scratch, :lurk_stock
            move-object v$token, v$scratch
            goto :lurk_token
        """,
        ExternalLabel("lurk_stock", method.getInstruction(request)),
        ExternalLabel("lurk_token", method.getInstruction(request + 2)),
    )
}

/** Where the method calls [name], once. */
private fun MutableMethod.callIndex(name: String, signature: String? = null): Int {
    val calls = implementation!!.instructions.withIndex().filter { (_, instruction) ->
        val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
        call.name == name &&
            (signature == null || signature == call.parameterTypes.joinToString("", "(", ")") + call.returnType)
    }
    return calls.singleOrNull()?.index ?: throw PatchException("Kick: ${this.name} calls $name ${calls.size} times")
}
