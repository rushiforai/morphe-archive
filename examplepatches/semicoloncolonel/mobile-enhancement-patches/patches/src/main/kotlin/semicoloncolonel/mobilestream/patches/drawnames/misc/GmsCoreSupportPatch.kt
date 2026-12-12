package semicoloncolonel.mobilestream.patches.drawnames.misc

import semicoloncolonel.mobilestream.patches.drawnames.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch

// DrawNames 1.81.24 is a Flutter app. It signs in with Google through the
// google_sign_in plugin (GoogleSignInPlugin, the Sign in with Google and the
// One Tap / Credential Manager flows), and it registers for push with Firebase
// Cloud Messaging. Both reach Google's servers, which answer only the app
// signed with DrawNames' Play signing key, so a re-signed copy cannot sign in
// with Google or receive push on its own. It also uses Firebase Installations,
// Analytics, and Remote Config, which call Google's servers with the app's
// package name and signing certificate.
//
// GmsCore presents the original package name and certificate instead, so the
// app signs in and registers through microG. See GmsCoreSupportBuilder for the
// details.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "DrawNames",
    packageName = "com.meetrixonline.drawnames",
    clonePackageName = "app.mobilestream.drawnames",
    // SHA-1 of the Play app signing certificate.
    signature = "07b1054fa44bf85a06802e5132ed451d3c5fcf8d",
    launcherActivity = "Lio/flutter/embedding/android/FlutterActivity;",
)
