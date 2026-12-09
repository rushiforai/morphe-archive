package semicoloncolonel.mobilestream.patches.nytcooking.misc

import semicoloncolonel.mobilestream.patches.nytcooking.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch

// NYT Cooking 2.144.0 offers "Continue with Google" through Google Sign-In,
// and it gets push notifications through Firebase Cloud Messaging. A
// re-signed copy cannot use Google sign-in directly: Google answers only the
// app signed with NYT's key. GmsCore presents the original package name and
// key instead. Email sign-in works without it, so it is off by default. See
// GmsCoreSupportBuilder for the details.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "NYT Cooking",
    packageName = "com.nytimes.cooking",
    clonePackageName = "app.mobilestream.nytcooking",
    // SHA-1 of the Play app signing certificate.
    signature = "1930fd34123c5493d7e54659548637d163678b69",
    launcherActivity = "Lcom/nytimes/cooking/SplashScreenActivity;",
)
