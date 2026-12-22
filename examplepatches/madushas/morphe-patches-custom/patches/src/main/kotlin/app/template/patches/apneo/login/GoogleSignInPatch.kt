package app.template.patches.apneo.login

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.clearBody
import app.template.patches.shared.gms.gmsCorePatch
import app.template.patches.shared.Constants.APNEO_COMPATIBILITY

/**
 * Enables native MicroG/GmsCore Google Sign-In for Apneo's Capacitor Firebase
 * Authentication plugin. The plugin builds a classic Play Services GoogleSignInClient
 * (SignInHubActivity) with both idToken and serverAuthCode, then exchanges the
 * resulting Google account token through GoogleAuthUtil. After Morphe re-signing,
 * real GMS rejects the new signing identity out-of-process, so the shared GmsCore
 * patch supplies original-certificate identity metadata, package visibility,
 * account permissions and package/action rewrites, and this patch answers the
 * bundled Play Services availability checks with success.
 *
 * Requires an installed MicroG/gmsCore fork with a signed-in Google account; Google,
 * Firebase and Apneo server-side account checks still apply.
 */
@Suppress("unused")
val apneoGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native MicroG/GmsCore Google Sign-In compatibility for Apneo " +
        "after re-signing: original-certificate identity metadata, package visibility, " +
        "account permissions and bundled Play Services availability checks. Requires an " +
        "installed MicroG/gmsCore fork with a signed-in Google account; Google and Apneo " +
        "server-side account checks still apply.",
    default = true,
) {
    compatibleWith(APNEO_COMPATIBILITY)
    dependsOn(gmsCorePatch)

    execute {
        apneoGooglePlayServicesAvailable.method.apply {
            clearBody()
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
        apneoGooglePlayServicesAvailableWithVersion.method.apply {
            clearBody()
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
    }
}

internal val apneoGooglePlayServicesAvailable = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailability;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
)

internal val apneoGooglePlayServicesAvailableWithVersion = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailability;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)
