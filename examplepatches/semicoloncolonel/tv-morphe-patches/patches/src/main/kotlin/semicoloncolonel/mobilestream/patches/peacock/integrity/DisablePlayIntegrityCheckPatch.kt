package semicoloncolonel.mobilestream.patches.peacock.integrity

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.peacock.shared.Constants

// Peacock 7.11.200. After the web app loads, IntegrityManager asks Play
// Integrity for a token and posts it to play-integrity.clients.peacocktv.com.
// A re-signed app gets a failing verdict (E1008, "Application Cert
// incorrect"), and the app shows its error screen when the remotely set
// preference integrityApiShouldShowErrorScreen is on. It is off today, so
// this keeps patched Peacock working if Peacock turns it on.

// IntegrityManager.e(String) starts the check (runIntegrityCheck). The method
// name is obfuscated, so it is anchored by its own log line.
internal object RunIntegrityCheckFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("failed to run integrity check, the context is not active anymore"),
    custom = { method, _ ->
        method.definingClass == "Lcom/peacock/peacocktv/integrity/IntegrityManager;"
    },
)

@Suppress("unused")
val disablePlayIntegrityCheckPatch = bytecodePatch(
    name = "Disable Play Integrity check",
    description = "Stops the app from checking the patched install with Google Play Integrity, so it cannot show an error screen for it.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        RunIntegrityCheckFingerprint.method.addInstructions(0, "return-void")
    }
}
