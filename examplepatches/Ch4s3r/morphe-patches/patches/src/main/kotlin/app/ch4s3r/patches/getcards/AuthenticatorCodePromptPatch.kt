package app.ch4s3r.patches.getcards

import app.ch4s3r.patches.shared.Constants.COMPATIBILITY_GETCARDS
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val WEB_APP_DIRECTORY = "assets/public/"

@Suppress("unused")
val authenticatorCodePromptPatch = patch(
    name = "Authenticator code prompt",
    description = "Asks for the authenticator app (TOTP) code when logging in. " +
        "Without it, accounts with authenticator 2FA are rejected as \"wrong email or password\".",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GETCARDS)

    execute {
        val patchedScriptCount = listApkEntries(WEB_APP_DIRECTORY)
            .filter { path -> path.endsWith(".js") }
            .count { path ->
                val script = resourceFile(path)
                val original = script.readText()
                val patched = addAuthenticatorCodePrompt(original)
                val changed = patched != original
                if (changed) script.writeText(patched)
                changed
            }

        if (patchedScriptCount == 0) {
            throw PatchException("Login error handler not found in $WEB_APP_DIRECTORY*.js")
        }
    }
}
