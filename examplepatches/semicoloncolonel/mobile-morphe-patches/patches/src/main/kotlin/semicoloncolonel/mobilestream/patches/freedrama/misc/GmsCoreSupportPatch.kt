package semicoloncolonel.mobilestream.patches.freedrama.misc

import semicoloncolonel.mobilestream.patches.freedrama.pairip.disablePairipVmPatch
import semicoloncolonel.mobilestream.patches.freedrama.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.gms.gmsCoreSupportPatch

// FreeDrama 6.2.0 signs in with Google (GoogleSignIn with requestIdToken) and
// registers for push with Firebase Cloud Messaging. Google answers only the app
// signed with FreeDrama's Play signing key, so a re-signed copy cannot sign in
// with Google on its own. GmsCore presents the original package name and key
// instead. The app also has other ways in, so this is off by default. See
// GmsCoreSupportBuilder for the details.
//
// It depends on the Pairip VM bypass so that the restored string holders are
// already merged when GmsCore rewrites the Play services names.

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    compatibility = Constants.COMPATIBILITY,
    appName = "FreeDrama",
    packageName = "com.drama.free",
    clonePackageName = "app.mobilestream.freedrama",
    // SHA-1 of the Play app signing certificate.
    signature = "689e015df52ef5dad15c2be5434513bb5931d991",
    launcherActivity = "Lcom/vlv/aravali/login/presentation/EntryActivity;",
    extraPatches = setOf(disablePairipVmPatch),
)
