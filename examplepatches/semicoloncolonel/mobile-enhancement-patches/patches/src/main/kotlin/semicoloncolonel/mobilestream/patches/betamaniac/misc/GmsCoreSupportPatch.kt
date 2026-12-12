package semicoloncolonel.mobilestream.patches.betamaniac.misc

import semicoloncolonel.mobilestream.patches.betamaniac.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch

// Beta Maniac signs in with Google through its own GoogleAuthActivity, and it
// uses Firebase Installations and Analytics. All three reach Google's servers,
// which answer only the app signed with Beta Maniac's Play signing key, so a
// re-signed copy cannot sign in with Google or register with Firebase on its
// own. Account sign-in is the gate to the app's saved and followed apps.
//
// GmsCore presents the original package name and certificate instead, so the
// app signs in and registers through microG. Off by default; not needed for
// browsing without an account. See GmsCoreSupportBuilder for the details.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "Beta Maniac",
    packageName = "it.mirko.beta",
    clonePackageName = "app.mobilestream.betamaniac",
    // SHA-1 of the Play app signing certificate.
    signature = "0392442eb701ea924ce9796ebb28f97490148ef8",
    launcherActivity = "Lit/mirko/beta/onboarding/OnboardingActivity;",
)
