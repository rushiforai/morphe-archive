package app.spotifybyd.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

// Sign-in on head units (experimental).
//
// Spotify decides how sign-in works from its remote configuration (android-feature-login:…), read by name through a
// (String name, boolean default) boolean method. A head unit has no Google Play services, and a patched (re-signed,
// renamed) Spotify is not the app Google's reCAPTCHA and Credential Manager know, so those steps can fail or never
// answer, and sign-in stops. After Spotify reads each setting below, the patch replaces the value:
// - reCAPTCHA: off (and "non-blocking": on), so no reCAPTCHA check is asked for.
// - Credential Manager, passkeys, Google sign-in through Credential Manager, restoring saved credentials: off (they
//   need Google Play services).
// BYD Multi Patcher fixed sign-in for Spotify 9.1.78 in the same way, by turning on a sign-in setting (email codes);
// in 9.2 email codes need no change.

private val logger = Logger.getLogger("app.spotifybyd.patches.SignInPatch")
private const val PREFIX = "android-feature-login:"

private val RECAPTCHA = mapOf(
    "enable_recaptcha_sdk" to false,
    "enable_recaptcha_sdk_v2" to false,
    "enable_recaptcha_email_login" to false,
    "enable_recaptcha_email_otp_login" to false,
    "enable_recaptcha_google_login" to false,
    "enable_recaptcha_magiclink_login" to false,
    "enable_recaptcha_magiclink_generation" to false,
    "enable_recaptcha_non_blocking_all_auth" to true,
)

private val GOOGLE_SERVICES = mapOf(
    "disable_credential_manager" to true,
    "enable_credential_manager_google_sign_in" to false,
    "enable_passkeys_authentication" to false,
    "enable_restore_credentials_retrieval" to false,
    "enable_restore_credentials_enrollment" to false,
)

private val recaptchaOption = booleanOption(
    key = "noRecaptcha",
    default = true,
    title = "No reCAPTCHA",
    description = "Turn off Spotify's reCAPTCHA check at sign-in.",
)

private val googleServicesOption = booleanOption(
    key = "noGoogleServices",
    default = true,
    title = "No Google sign-in services",
    description = "Turn off Credential Manager, passkeys and saved sign-ins, which need Google Play services.",
)

@Suppress("unused")
val signInPatch = patch(
    name = "Sign-in on head units",
    description = "Experimental. Turns off sign-in steps that can't work on a head unit without Google Play " +
        "services or in a patched Spotify: reCAPTCHA, Credential Manager, passkeys and saved sign-ins.",
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    recaptchaOption()
    googleServicesOption()

    execute {
        val values = buildMap {
            if (recaptchaOption.value == true) putAll(RECAPTCHA)
            if (googleServicesOption.value == true) putAll(GOOGLE_SERVICES)
        }
        if (values.isEmpty()) return@execute

        var changed = 0
        val missing = values.keys.toMutableSet()
        for ((name, value) in values) {
            val full = PREFIX + name
            for (classDef in classDefByStrings(full)) {
                val mutable = mutableClassDefBy(classDef)
                for (method in mutable.methods) {
                    if (method.implementation == null) continue
                    val code = method.instructions.toList()
                    // Indexes of the move-result after each read of this setting, from the last.
                    val results = code.indices.mapNotNull { i ->
                        val ins = code[i]
                        if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) return@mapNotNull null
                        val literal = ((ins as ReferenceInstruction).reference as StringReference).string
                        if (literal != full) return@mapNotNull null
                        val register = (ins as OneRegisterInstruction).registerA
                        // The read: (name, default) boolean, the name in its second register, within a few instructions.
                        val read = (i + 1 until minOf(i + 8, code.size)).firstOrNull { j ->
                            val call = code[j]
                            val ref = (call as? ReferenceInstruction)?.reference as? MethodReference
                            (call.opcode == Opcode.INVOKE_INTERFACE || call.opcode == Opcode.INVOKE_VIRTUAL) &&
                                ref != null && ref.returnType == "Z" &&
                                ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z") &&
                                (call as FiveRegisterInstruction).registerD == register
                        } ?: return@mapNotNull null
                        (read + 1).takeIf { it < code.size && code[it].opcode == Opcode.MOVE_RESULT }
                    }
                    for (result in results.sortedDescending()) {
                        val target = (code[result] as OneRegisterInstruction).registerA
                        method.addInstruction(result + 1, "const/16 v$target, ${if (value) "0x1" else "0x0"}")
                        changed++
                        missing.remove(name)
                    }
                }
            }
        }
        if (changed == 0) throw PatchException("Sign-in on head units: none of Spotify's sign-in settings was found")
        logger.info("Sign-in on head units: $changed settings changed" +
            if (missing.isEmpty()) "" else "; not in this Spotify: ${missing.joinToString()}")
    }
}
