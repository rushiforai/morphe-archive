package com.abadi718.morphe.patches.teams.integrity

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

private fun MutableMethod.replaceWithBooleanReturn(value: Boolean) {
    val constVal = if (value) "0x1" else "0x0"
    addInstructions(
        0,
        """
            const/4 v0, $constVal
            return v0
        """.trimIndent(),
    )
}

private fun MutableMethod.replaceWithVoidReturn() {
    addInstructions(0, "return-void")
}

private fun MutableMethod.replaceWithBoxedFalseReturn() {
    addInstructions(
        0,
        """
            sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            return-object v0
        """.trimIndent(),
    )
}

private val oneAuthFlagKeys = listOf("oneauthEnabled", "oneauthEnabledSDM")

private val oneAuthFingerprints = oneAuthFlagKeys.map { key ->
    Fingerprint(
        returnType = "Z",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.STATIC),
        filters = listOf(string(key)),
    )
}

/**
 * Hidden dependency patch that allows a modified/re-signed Microsoft Teams APK
 * to pass DEX code-transparency checks and Azure AD/MSAL authentication.
 */
internal val teamsIntegrityBypassPatch = bytecodePatch {
    execute {
        // 1. Disable Play Store Code Transparency DEX hash validation.
        mutableClassDefByOrNull("Lcom/microsoft/skype/teams/applifecycle/task/CodeValidationTask;")
            ?.methods
            ?.firstOrNull { it.name == "isApplicable" && it.returnType == "Z" }
            ?.replaceWithBooleanReturn(false)

        // 2. Route authentication through MSAL instead of native libOneAuth.so cert pinning.
        oneAuthFingerprints.forEach { fp ->
            fp.methodOrNull?.replaceWithBooleanReturn(false)
        }

        // 3. Skip MSAL's runtime APK signature vs redirect_uri verification & disable brokered auth
        //    (avoids Microsoft Authenticator broker rejecting re-signed APK signature).
        mutableClassDefByOrNull("Lcom/microsoft/identity/client/PublicClientApplicationConfiguration;")
            ?.methods
            ?.let { methods ->
                methods.firstOrNull {
                    it.name == "verifyRedirectUriWithAppSignature" &&
                        it.returnType == "V" &&
                        it.parameters.isEmpty()
                }?.replaceWithVoidReturn()

                methods.firstOrNull {
                    it.name == "getUseBroker" &&
                        it.returnType == "Ljava/lang/Boolean;" &&
                        it.parameters.isEmpty()
                }?.replaceWithBoxedFalseReturn()
            }
    }
}
