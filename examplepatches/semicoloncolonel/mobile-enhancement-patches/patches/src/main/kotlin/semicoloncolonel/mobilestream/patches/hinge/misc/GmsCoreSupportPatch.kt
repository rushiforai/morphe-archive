package semicoloncolonel.mobilestream.patches.hinge.misc

import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch
import semicoloncolonel.mobilestream.patches.hinge.shared.Constants

// Hinge 10.16.0 offers "Continue with Google" (Firebase Auth / Google sign-in
// through Credential Manager). A re-signed copy cannot use it directly: Google
// answers only the app signed with its Play signing key, so the re-signed copy
// is rejected after an account is picked. GmsCore (microG) presents the
// original package name and signing key so the Google sign-in flow completes.
// Phone-number and email sign-in do not use Google, so this is off by default.
//
// NOTE: this only enables Google LOGIN. It does NOT help Hinge's Play Integrity
// attestation (co.hinge.attestation / attestation.logout) — microG does not
// provide hardware-backed attestation, so the integrity/ban risk of a re-signed
// build is unchanged by this patch. See dating-apps-teardown-deep-dive.md.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "Hinge",
    packageName = "co.hinge.app",
    clonePackageName = "app.mobilestream.hinge",
    // SHA-1 of Hinge's Play app signing certificate (co.hinge.app 10.16.0).
    signature = "7d5f1d2ace98a03b2c3a1a6b0dcb2b7f5d856f67",
    launcherActivity = "Lco/hinge/app/ui/AppActivity;",
)
