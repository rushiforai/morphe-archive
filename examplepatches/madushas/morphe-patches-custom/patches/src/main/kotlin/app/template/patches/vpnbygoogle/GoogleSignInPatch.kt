package app.template.patches.vpnbygoogle

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.WILDLIFE_COMPATIBILITY
import app.template.patches.shared.gms.gmsCorePatch

/**
 * Enables native MicroG/GmsCore compatibility for VPN by Google's Google account sign-in.
 * The host uses the classic Android AccountManager "com.google" flow and bundled Google Play
 * Services availability checks. After Morphe re-signing, the shared GmsCore metadata and
 * package/action rewrites let MicroG's account UI handle the Google sign-in; this wrapper
 * also answers the bundled availability check with success so the account screen opens.
 * Google account eligibility and VPN provisioning remain server/account gated.
 */
@Suppress("unused")
val wildlifeGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native MicroG/GmsCore Google Sign-In compatibility for VPN by Google " +
        "after re-signing: original-certificate identity metadata, package visibility, " +
        "account permissions and bundled Play Services availability checks. Requires an " +
        "installed MicroG/gmsCore fork with a signed-in Google account; Google account " +
        "eligibility, Play Integrity and VPN provisioning checks still apply.",
    default = true,
) {
    compatibleWith(WILDLIFE_COMPATIBILITY)
    dependsOn(gmsCorePatch)

    execute {
        wildlifeGooglePlayServicesAvailable.method.apply {
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
    }
}

internal val wildlifeGooglePlayServicesAvailable = Fingerprint(
    definingClass = "Lfmt;",
    name = "k",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)
