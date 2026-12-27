package io.github.slyakotdev.patches.childgrowthtracker.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import io.github.slyakotdev.patches.childgrowthtracker.shared.Constants.COMPATIBILITY_CHILD_GROWTH_TRACKER

/**
 * Suspend function that reloads the Firebase user at every start (`aw.b` in A.2026.11.12,
 * `ty.b` in A.2026.12.15).
 *
 * The `if-eqz` after the "network error" check jumps to the branch that signs out.
 */
internal object ReloadUserFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("User auth no longer valid - logging out ("),
        string("network error"),
        opcode(Opcode.IF_EQZ),
        string("Network error, don't log out - ("),
        string("Error reloading user: '"),
    ),
)

@Suppress("unused")
val fixUnexpectedLogoutsPatch = patch(
    name = "Fix unexpected logouts",
    description = "Keeps you signed in when the app's login check is interrupted, for example by closing the " +
        "widget settings quickly. You are still signed out if the account itself is no longer valid.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHILD_GROWTH_TRACKER)

    dependsOn(installValidationBypassPatch)

    execute {
        // The app signs out on every error except "network error". That includes the
        // CancellationException thrown when the screen that started the check is closed, and the
        // widget settings screen starts its own check. Treat all other errors like a network error;
        // an invalid account is handled by an earlier branch, which is left alone.
        ReloadUserFingerprint.method.replaceInstruction(
            ReloadUserFingerprint.instructionMatches[2].index,
            "nop",
        )
    }
}
