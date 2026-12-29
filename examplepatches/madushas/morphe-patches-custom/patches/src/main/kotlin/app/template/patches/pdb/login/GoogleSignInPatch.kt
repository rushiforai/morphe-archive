package app.template.patches.pdb.login

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.gms.gmsCorePatch

/**
 * Enables native MicroG/GmsCore Google Sign-In compatibility for Pdb's classic Play
 * Services flow (`GoogleSignInOptions` -> `SignInHubActivity` via `getSignInIntent()`).
 *
 * Pdb builds GoogleSignInOptions with `requestIdToken` + server client id
 * `525360879715-3kfn0tge3t1nouvk9ol5jgaiv2rtp0s9.apps.googleusercontent.com` and
 * checks GoogleApiAvailability before launching SignInHubActivity. After Morphe
 * re-signing, real GMS rejects the new signing identity out-of-process; the shared
 * GmsCore patch supplies original-certificate identity metadata, package visibility,
 * account permissions and package/action rewrites, and this patch answers the bundled
 * Play Services availability check with success (0) so the normal Google Sign-In intent
 * reaches MicroG's account picker. Google and Pdb server-side account/token checks
 * still apply.
 */
@Suppress("unused")
val pdbGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native MicroG/GmsCore Google Sign-In compatibility for Pdb " +
        "after re-signing: original-certificate identity metadata, package visibility, " +
        "account permissions and the bundled Play Services availability check. Requires " +
        "an installed MicroG/gmsCore fork with a signed-in Google account; Google and Pdb " +
        "server-side account checks still apply.",
    default = true,
) {
    compatibleWith(PDB_COMPATIBILITY)
    dependsOn(gmsCorePatch)

    execute {
        // R8-renamed GoogleApiAvailabilityLight.isGooglePlayServicesAvailable(int, Context);
        // returning 0 (SUCCESS) makes GoogleSignInClient choose the normal
        // com.google.android.gms.auth.GOOGLE_SIGN_IN SignInHubActivity intent.
        pdbGooglePlayServicesAvailable.method.apply {
            clearBody()
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
    }
}

/**
 * Matches Pdb 2.145.0's R8-renamed availability method by shape and GMS metadata
 * literals rather than its renamed class/method names. The strings survive the
 * shared GmsCore DEX rewrite (only "com.google"/vendor-prefixed names are rewritten).
 */
internal val PDB_GOOGLE_SIGNIN_ANCHOR_STRINGS = listOf(
    "com.google.app.id",
    "com.google.android.gms.version",
    "MetadataValueReader",
    "This should never happen.",
)

internal val pdbGooglePlayServicesAvailable = Fingerprint(
    returnType = "I",
    parameters = listOf("I", "Landroid/content/Context;"),
    filters = PDB_GOOGLE_SIGNIN_ANCHOR_STRINGS.map(::string),
)
