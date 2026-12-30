package app.template.patches.camscanner.misc.gms

import app.template.patches.camscanner.misc.signature.resignedBuildPatch
import app.template.patches.shared.Constants.COMPATIBILITY_CAMSCANNER
import app.template.patches.shared.misc.gms.GmsCoreScope
import app.template.patches.shared.misc.gms.gmsCoreSupportPatch

// CamScanner signs in with the legacy Google sign-in (an ID token for CamScanner's web client id
// that goes to CamScanner's server). Google Play services ties that token to the original signing
// certificate, so the re-signed app needs MicroG RE, which spoofs it (emulator 2026-11-28: the
// button opens MicroG RE's account picker). With this patch, push (FCM) is routed to MicroG RE
// too; that path was not runtime-tested. The "Push via Google Play services" option (signInOnly)
// keeps push on Google Play services and sends only the sign-in to MicroG RE. Brings both spoof
// patches along like CamScanner's other patches (#287). Off by default: the app works without an
// account, and the extension asks the user to install MicroG RE on every launch until it is installed.
@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    fromPackageName = "com.intsig.camscanner",
    // SHA-1 of the original signing certificate (CN=IntSig).
    spoofedPackageSignature = "3573b53feb45b6bc34f56abcae5584c0071df854",
    mainActivityOnCreateFingerprint = MainActivityOnCreateFingerprint,
    compatibility = COMPATIBILITY_CAMSCANNER,
    default = false,
    dependencies = setOf(resignedBuildPatch),
    // No clone: the provider authorities (com.intsig.provider.Documents / .CSOpenApi) are not under
    // the package name, so the rename keeps them and the clone cannot be installed next to the
    // stock app; the dex hard-codes content://com.intsig.provider.* URIs, and the Firebase config
    // is registered for com.intsig.camscanner (a clone was not built or tested).
    allowClone = false,
    // Option "Push via Google Play services": only the sign-in client (start-service action
    // com.google.android.gms.auth.api.signin.service.START) binds to MicroG RE. The sign-in screen
    // is started with the action com.google.android.gms.auth.GOOGLE_SIGN_IN (SignInHubActivity and
    // the intent builder next to it), so those classes are in the scope too; FCM and everything
    // else keep the real Google Play services.
    signInOnlyScope = GmsCoreScope(
        serviceActions = setOf("com.google.android.gms.auth.api.signin.service.START"),
        anchorStrings = setOf("com.google.android.gms.auth.GOOGLE_SIGN_IN"),
    ),
)
