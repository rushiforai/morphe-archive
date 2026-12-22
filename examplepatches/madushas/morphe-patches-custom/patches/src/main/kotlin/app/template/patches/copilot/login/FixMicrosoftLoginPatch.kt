package app.template.patches.copilot.login

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import app.template.patches.shared.patchLog
import app.template.patches.shared.signature.spoofSignatureVerificationPatch

/** Original Microsoft Publisher signing certificate SHA-1, standard base64 (no wrap). */
internal const val COPILOT_ORIGINAL_SHA1_B64 = "Rk/ofRcGCDjlkwDBRy1r7wdFk6g="
internal const val COPILOT_PACKAGE_NAME = "com.microsoft.office.officehubrow"

internal val copilotSha1SignatureForPackage = Fingerprint(
    definingClass = "Lcom/microsoft/identity/common/internal/broker/PackageHelper;",
    name = "getSha1SignatureForPackage",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
)

/**
 * Microsoft Copilot's MSAL/OneAuth sign-in builds the OAuth redirect URI as
 * `msauth://com.microsoft.office.officehubrow/<url-encoded base64 SHA-1 of the signing cert>`
 * via `PackageHelper.getSha1SignatureForPackage`. Re-signing changes that cert hash, so
 * login.microsoftonline.com rejects the request with `invalid_request` (redirect_uri not
 * registered). Return the original Microsoft cert's SHA-1 base64 for this package only so
 * the registered redirect URI is sent; account, MFA and M365 licensing checks are untouched.
 */
@Suppress("unused")
val copilotFixMicrosoftLoginPatch = patch(
    name = "Fix Microsoft account sign-in",
    description = "Restores the original Microsoft signing-certificate SHA-1 in Copilot's " +
        "MSAL/OneAuth redirect URI so Microsoft account login no longer fails with " +
        "invalid_request after Morphe re-signing. Account, MFA and M365 licensing checks stay " +
        "native/server-side.",
    default = true,
) {
    category("Login")
    compatibleWith(COPILOT_COMPATIBILITY)
    dependsOn(spoofSignatureVerificationPatch)

    execute {
        val method = copilotSha1SignatureForPackage.matchOrNull()?.method
            ?: throw PatchException(
                "Missing Copilot MSAL PackageHelper anchor " +
                    "Lcom/microsoft/identity/common/internal/broker/PackageHelper;" +
                    "->getSha1SignatureForPackage(Ljava/lang/String;)Ljava/lang/String;",
            )
        method.addInstructions(
            0,
            """
            const-string v0, "$COPILOT_PACKAGE_NAME"
            invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :morphe_original_sha1
            const-string v0, "$COPILOT_ORIGINAL_SHA1_B64"
            return-object v0
            :morphe_original_sha1
            """.trimIndent(),
        )
        patchLog("Copilot Microsoft account redirect URI already matches the original MS cert hash")
    }
}
