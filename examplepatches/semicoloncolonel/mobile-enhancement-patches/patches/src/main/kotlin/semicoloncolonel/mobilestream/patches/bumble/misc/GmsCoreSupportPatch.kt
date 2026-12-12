package semicoloncolonel.mobilestream.patches.bumble.misc

import semicoloncolonel.mobilestream.patches.bumble.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch

// Bumble and Bumble For Friends offer Google sign-in (Google Identity
// Services) and use Firebase Cloud Messaging for push. A re-signed copy cannot
// use either directly: Google answers only the app signed with its Play
// signing key. GmsCore (microG) presents the original package name and signing
// key so Google sign-in and push work. Phone-number sign-in does not use
// Google, so this is off by default, like Hinge.
//
// This does not change the re-signing ban risk described in Constants: microG
// does not provide hardware-backed attestation.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "Bumble",
    packageName = "com.bumble.app",
    clonePackageName = "app.mobilestream.bumble",
    // SHA-1 of Bumble's signing certificate (com.bumble.app 5.495.0).
    signature = "35b6eb5804395e071f16e741034b6f739d7069b9",
    launcherActivity = "Lcom/bumble/app/ui/launcher/BumbleLauncherActivity;",
)

@Suppress("unused")
val bffGmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.BFF_COMPATIBILITY,
    appName = "Bumble For Friends",
    packageName = "com.bumblebff.app",
    clonePackageName = "app.mobilestream.bumblebff",
    // SHA-1 of Bumble For Friends' signing certificate (com.bumblebff.app 5.439.0).
    signature = "dbb4c74e119ac8a921017d49038353d19d22b905",
    launcherActivity = "Lcom/bumble/app/ui/launcher/BumbleLauncherActivity;",
)
