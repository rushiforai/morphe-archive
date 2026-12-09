package semicoloncolonel.mobilestream.patches.nytgames.misc

import semicoloncolonel.mobilestream.patches.nytgames.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch

// NYT Games 6.51.0 offers "Continue with Google" through Google Sign-In, and
// it gets push notifications through Firebase Cloud Messaging. A re-signed
// copy cannot use Google sign-in directly: Google answers only the app signed
// with NYT's key. GmsCore presents the original package name and key instead.
// Email sign-in works without it, so it is off by default. See
// GmsCoreSupportBuilder for the details.
//
// NYT's apps share a sign-in with each other through a cross-app login
// permission and two providers that are named after the app ("games"), not
// its package. Clone mode renames them so the clone installs beside the stock
// app. The clone then does not share a sign-in with NYT's other apps.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "NYT Games",
    packageName = "com.nytimes.crossword",
    clonePackageName = "app.mobilestream.nytgames",
    // SHA-1 of the Play app signing certificate.
    signature = "1930fd34123c5493d7e54659548637d163678b69",
    launcherActivity = "Lcom/nytimes/games/core/activity/MainActivity;",
    cloneSharedNames = setOf(
        "com.nytimes.android.subauth.crossapplogin.games.ReadPermission",
        "com.nytimes.android.xapp.login.provider.games",
        "com.nytimes.android.xapp.anon.provider.games",
    ),
)
