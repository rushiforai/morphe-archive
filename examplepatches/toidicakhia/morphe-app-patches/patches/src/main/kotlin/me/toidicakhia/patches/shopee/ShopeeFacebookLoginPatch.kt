package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.SHOPEE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.SHOPEE_PH_COMPATIBILITY

private const val FB_LOGIN_BEHAVIOR_FIELD = "loginBehavior"
private const val FB_LOGIN_BEHAVIOR_TYPE = "Lcom/facebook/login/LoginBehavior;"
private const val FB_BEHAVIOR_WEB_ONLY = "WEB_ONLY"

/**
 * Repacking with a different signing key changes the app's Facebook key
 * hash, so native Facebook app authorization fails. Forcing the login
 * request behavior to WEB_ONLY makes the SDK use the web_view handler,
 * which works with the re-signed package.
 */
@Suppress("unused")
val shopeeFacebookLoginPatch = patch(
    name = "Fix Facebook login",
    description = "Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key.",
    default = true,
) {
    compatibleWith(SHOPEE_COMPATIBILITY, SHOPEE_PH_COMPATIBILITY)

    execute {
        val requestCtor = ShopeeFacebookLoginRequestFingerprint.matchSingle().method
        val behaviorStore = requestCtor.indexOfFirstInstructionOrThrow {
            opcode == Opcode.IPUT_OBJECT &&
                getReference<FieldReference>()?.let { ref ->
                    ref.definingClass == requestCtor.definingClass &&
                        ref.name == FB_LOGIN_BEHAVIOR_FIELD &&
                        ref.type == FB_LOGIN_BEHAVIOR_TYPE
                } == true
        }
        // The primary Request constructor stores p1 into loginBehavior. p1
        // is overwritten again by the nonce-length / UUID path later, so
        // replacing it here only changes the stored login behavior.
        requestCtor.addInstruction(behaviorStore,
            "sget-object p1, $FB_LOGIN_BEHAVIOR_TYPE->$FB_BEHAVIOR_WEB_ONLY:$FB_LOGIN_BEHAVIOR_TYPE")
    }
}
