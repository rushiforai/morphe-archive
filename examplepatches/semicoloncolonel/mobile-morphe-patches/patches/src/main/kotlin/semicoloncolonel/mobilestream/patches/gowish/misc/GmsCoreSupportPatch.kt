package semicoloncolonel.mobilestream.patches.gowish.misc

import semicoloncolonel.mobilestream.patches.gowish.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch

// GoWish signs in with Google (Google Sign-In, SignInHubActivity), registers
// for push through Firebase Cloud Messaging, and uses Firebase Installations
// and Analytics. All of these reach Google's servers, which answer only the
// app signed with GoWish's Play signing key, so a re-signed copy cannot sign
// in with Google or receive push on its own.
//
// GmsCore presents the original package name and certificate instead, so the
// app signs in and registers through microG. Off by default; e-mail and Apple
// sign-in do not use Google. See GmsCoreSupportBuilder for the details.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "GoWish",
    packageName = "com.gowish.app",
    clonePackageName = "app.mobilestream.gowish",
    // SHA-1 of the Play app signing certificate.
    signature = "b25cca4e0350105c05c4fb44ee4b17fc17ea2b68",
    launcherActivity = "Lcom/gowish/app/MainActivity;",
)
