package me.toidicakhia.patches.tv360

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.TV360_COMPATIBILITY

private const val FB_LOGIN_REQUEST = "Lcom/facebook/login/LoginClient\$Request;"
private const val FB_LOGIN_BEHAVIOR_TYPE = "Ll73;"
private const val FB_LOGIN_BEHAVIOR_FIELD = "a"
private const val FB_BEHAVIOR_WEB_ONLY = "WEB_ONLY"

/**
 * Repacking with a different signing key changes the app's Facebook key
 * hash, so native Facebook app authorization fails. Forcing the login
 * request behavior to WEB_ONLY makes the SDK use the web-view handler,
 * which works with the re-signed package. TV360 sets LoginManager to
 * NATIVE_ONLY in LoginFragment.loginFacebook, so overriding the stored
 * behavior in LoginClient.Request covers that call site and any other.
 */
@Suppress("unused")
val tv360FacebookLoginPatch = patch(
    name = "Fix Facebook login",
    description = "Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key.",
    default = true,
) {
    compatibleWith(TV360_COMPATIBILITY)
    dependsOn(tv360PairIpBypassPatch)

    execute {
        val requestCtor = Tv360FacebookLoginRequestFingerprint.matchSingle().method
        val behaviorStore = requestCtor.indexOfFirstInstructionOrThrow {
            opcode == Opcode.IPUT_OBJECT &&
                getReference<FieldReference>()?.let { ref ->
                    ref.definingClass == FB_LOGIN_REQUEST &&
                        ref.name == FB_LOGIN_BEHAVIOR_FIELD &&
                        ref.type == FB_LOGIN_BEHAVIOR_TYPE
                } == true
        }
        // The primary constructor stores p1 (LoginBehavior) into field a.
        // Replace p1 with WEB_ONLY just before the store; p1 is not read
        // again by the constructor.
        requestCtor.addInstruction(
            behaviorStore,
            "sget-object p1, $FB_LOGIN_BEHAVIOR_TYPE->$FB_BEHAVIOR_WEB_ONLY:$FB_LOGIN_BEHAVIOR_TYPE",
        )
    }
}
