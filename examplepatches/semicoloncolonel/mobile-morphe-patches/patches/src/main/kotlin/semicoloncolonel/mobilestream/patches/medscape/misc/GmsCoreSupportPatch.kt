package semicoloncolonel.mobilestream.patches.medscape.misc

import semicoloncolonel.mobilestream.patches.medscape.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch

// Medscape 13.5.0 signs in with Google through Credential Manager (Sign in with
// Google) and Google Sign-In, and uses Firebase push messages and Google Maps.
// A re-signed copy cannot sign in with Google directly: Google answers only the
// app signed with its Play signing key. GmsCore presents the original package
// name and key instead. Email sign-in does not use Google, so this is off by
// default. See GmsCoreSupportBuilder for the details.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "Medscape",
    packageName = "com.medscape.android",
    clonePackageName = "app.mobilestream.medscape",
    // SHA-1 of the Play app signing certificate.
    signature = "cc222617aaff19e3b3f8adde08472590df0b8919",
    launcherActivity = "Lcom/medscape/android/welcome/WelcomeActivity;",
)
