package semicoloncolonel.mobilestream.patches.webmd.misc

import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch
import semicoloncolonel.mobilestream.patches.webmd.shared.Constants

// WebMD 11.37.1 signs in with Google through Google Sign-In
// (GoogleSignInManager), shows pharmacies on Google Maps in WebMDRx, and uses
// Firebase push messages. A re-signed copy cannot sign in with Google
// directly: Google answers only the app signed with its Play signing key.
// GmsCore presents the original package name and key instead. Email sign-in
// does not use Google, so this is off by default. See GmsCoreSupportBuilder
// for the details.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "WebMD",
    packageName = "com.webmd.android",
    clonePackageName = "app.mobilestream.webmd",
    // SHA-1 of the Play app signing certificate.
    signature = "cc222617aaff19e3b3f8adde08472590df0b8919",
    launcherActivity = "Lcom/webmd/android/SplashActivity;",
)
