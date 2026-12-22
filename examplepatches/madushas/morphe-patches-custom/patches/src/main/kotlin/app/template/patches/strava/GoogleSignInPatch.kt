package app.template.patches.strava

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.clearBody
import app.template.patches.shared.gms.gmsCorePatch
import app.template.patches.strava.shared.COMPATIBILITY_STRAVA

/**
 * Enables native MicroG/GmsCore Google Sign-In compatibility for Strava's classic Play
 * Services flow (`SignInHubActivity` → `SignInConfiguration` → `GoogleSignInAccount`).
 *
 * Strava builds `GoogleSignInOptions` with both `idTokenRequested` and
 * `serverAuthRequested` for server client id `541588808765.apps.googleusercontent.com`
 * and posts both tokens to `LoginApi.googleLogin`. After Morphe re-signing, real GMS
 * rejects the new signing identity out-of-process; the shared GmsCore patch supplies
 * original-certificate identity metadata, package visibility, account permissions and
 * action/package rewrites, and this patch answers the bundled Play Services availability
 * checks with success so classic SignInHubActivity can open MicroG's account picker.
 * Google and Strava server-side token/account checks still apply.
 */
@Suppress("unused")
val stravaGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native MicroG/GmsCore Google Sign-In compatibility for Strava " +
        "after re-signing: original-certificate identity metadata, package visibility, " +
        "account permissions and bundled Play Services availability checks. Requires an " +
        "installed MicroG/gmsCore fork with a signed-in Google account; Google and Strava " +
        "server-side account checks still apply.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRAVA)
    dependsOn(gmsCorePatch)

    execute {
        // Public GoogleApiAvailability methods are stable across Strava releases; return 0
        // (SUCCESS) unconditionally. The shared GmsCore patch still handles the older
        // bundled availability/utility paths where present.
        stravaGooglePlayServicesAvailable.method.apply {
            clearBody()
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
        stravaGooglePlayServicesAvailableWithVersion.method.apply {
            clearBody()
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
    }
}

internal val stravaGooglePlayServicesAvailable = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailability;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
)

internal val stravaGooglePlayServicesAvailableWithVersion = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailability;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)
