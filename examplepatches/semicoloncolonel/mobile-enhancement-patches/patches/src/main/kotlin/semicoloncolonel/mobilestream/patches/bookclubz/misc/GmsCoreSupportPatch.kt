package semicoloncolonel.mobilestream.patches.bookclubz.misc

import semicoloncolonel.mobilestream.patches.bookclubz.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch

// Bookclubs 3.0.129 signs in with Google through react-native-google-signin
// and registers for push with Firebase Cloud Messaging. Both reach Google's
// servers, which answer only the app signed with Bookclubs's Play signing key,
// so a re-signed copy cannot sign in with Google or receive push on its own. It
// also uses Firebase Installations and Analytics, which call Google's servers
// with the app's package name and signing certificate.
//
// GmsCore presents the original package name and certificate instead, so the
// app signs in and registers through microG. The app also offers Facebook and
// email sign-in, so this is an opt-in patch (off by default). See
// GmsCoreSupportBuilder for the details.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "Bookclubs",
    packageName = "com.bookclubz",
    clonePackageName = "app.mobilestream.bookclubz",
    // SHA-1 of the Play app signing certificate.
    signature = "bd76f1ad465a4cb1d6a885e4ddfa09ff17c4556f",
    launcherActivity = "Lcom/bookclubz/MainActivity;",
)
