package app.sigstick.patches.login

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.sigstick.patches.shared.Constants.COMPATIBILITY_SIGSTICK
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * `GoogleLoginBtn(SettingsViewModel, Composer, I)V` (R8: `tl/a.b` in 5.28.1) — the only entry
 * to Credential Manager's "Sign in with Google" → `AccountService.signInWithCredential`, and
 * the only method holding the "Google Login" icon description. Shown in Settings and on the
 * sticker / single detail screens. Returning before `startRestartGroup` drops the whole
 * composable group, so callers stay balanced. The app keeps its Firebase anonymous account.
 */
private object GoogleLoginBtnFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    strings = listOf("Google Login"),
)

@Suppress("unused")
val removeGoogleLoginPatch = bytecodePatch(
    name = "Remove Google Login",
    description = "Removes the \"Sign in with Google\" button everywhere it appears. The app " +
        "keeps working with its anonymous account; anything that needs a Google account " +
        "(publishing under your name, synced collections) is no longer reachable.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SIGSTICK)

    execute {
        val loginBtn = GoogleLoginBtnFingerprint.method

        // Settings' account card: GoogleLoginBtn → SectionDivider(I, Composer) →
        // CurrentSubscriptionButton. The other two callers are not followed by a static
        // (I, Composer)V call, so this matches only the card.
        val accountSection = Fingerprint(
            filters = listOf(
                methodCall(loginBtn),
                methodCall(
                    parameters = listOf("I", loginBtn.parameterTypes[1].toString()),
                    returnType = "V",
                    opcode = Opcode.INVOKE_STATIC,
                    location = MatchAfterImmediately(),
                ),
            ),
        )

        loginBtn.addInstruction(0, "return-void")

        // Without this the account card would open on a lone divider.
        accountSection.let { it.method.replaceInstruction(it.instructionMatches[1].index, "nop") }
    }
}
