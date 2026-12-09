package app.strava.patches.login

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA

private object UsePasswordFingerprint : Fingerprint(
    definingClass = "Lcom/strava/authorization/data/RequestOtpLogInNetworkResponse;",
    name = "getUsePassword",
    returnType = "Z",
    parameters = emptyList(),
)

// doom and madushas folded this into Unlock Premium; Proteus split it out and turned it off
// after a user confirmed it breaks both log-in and sign-up for accounts with no password.
@Suppress("unused")
val forcePasswordLoginPatch = bytecodePatch(
    name = "Force password login",
    description = "Shows the password field instead of the emailed one-time code at log-in. " +
        "Only enable if your Strava account has a password: OTP-only accounts can no longer " +
        "log in or sign up with it on.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    execute {
        UsePasswordFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
