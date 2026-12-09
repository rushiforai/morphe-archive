package semicoloncolonel.mobilestream.patches.theathletic.misc

import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch
import semicoloncolonel.mobilestream.patches.theathletic.shared.Constants

// The Athletic 13.160.0 offers "Continue with Google" through Google Sign-In,
// and it gets push notifications through Firebase Cloud Messaging. A
// re-signed copy cannot use Google sign-in directly: Google answers only the
// app signed with the original key. GmsCore presents the original package
// name and key instead. Email sign-in works without it, so it is off by
// default. See GmsCoreSupportBuilder for the details.
//
// Like NYT's other apps, The Athletic shares a sign-in through a cross-app
// login permission and two providers named after the app ("athletic"), not
// its package. Clone mode renames them so the clone installs beside the stock
// app. The clone then does not share a sign-in with NYT's other apps.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "The Athletic",
    packageName = "com.theathletic",
    clonePackageName = "app.mobilestream.theathletic",
    // SHA-1 of the app signing certificate.
    signature = "62aec9e275ed6250342aa1932ba28d9b5a836ee4",
    launcherActivity = "Lcom/theathletic/activity/SplashActivity;",
    cloneSharedNames = setOf(
        "com.nytimes.android.subauth.crossapplogin.athletic.ReadPermission",
        "com.nytimes.android.xapp.login.provider.athletic",
        "com.nytimes.android.xapp.anon.provider.athletic",
    ),
)
