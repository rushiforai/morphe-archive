package me.toidicakhia.patches.htnct

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY

private const val FB_LOGIN_REQUEST = "Lcom/facebook/login/q;"
private const val FB_LOGIN_BEHAVIOR_FIELD = "a"
private const val FB_BEHAVIOR_WEB_ONLY = 4
private const val FB_INITIAL_STATE = 1

/**
 * Repacking with a different signing key changes the app's Facebook key
 * hash, so native Facebook app authorization fails. Forcing the login
 * behavior to WEB_ONLY makes the SDK use the web_view handler, which works
 * with the re-signed package.
 */
@Suppress("unused")
val htNctFacebookLoginPatch = bytecodePatch(
    name = "Fix Facebook login",
    description = "Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key.",
    default = true,
) {
    compatibleWith(HTNCT_COMPATIBILITY)

    execute {
        val method = HtNctFacebookLoginBehaviorFingerprint.matchSingle().method
        val behaviorStore = method.indexOfFirstInstructionOrThrow {
            opcode == Opcode.IPUT &&
                getReference<FieldReference>()?.let { ref ->
                    ref.definingClass == FB_LOGIN_REQUEST && ref.name == FB_LOGIN_BEHAVIOR_FIELD && ref.type == "I"
                } == true
        }
        // Insert before the original store: v0 becomes WEB_ONLY and the
        // original iput writes it into field a. Restore v0 to 1 afterwards so
        // the later iput of v0 into field n still marks the request pending.
        method.addInstruction(behaviorStore, "const/4 v0, 0x$FB_BEHAVIOR_WEB_ONLY")
        method.addInstruction(behaviorStore + 2, "const/4 v0, 0x$FB_INITIAL_STATE")
    }
}
