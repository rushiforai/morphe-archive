package dev.hyzor.patches.chesscom.gms

import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.chesscom.shared.Constants.CHESSCOM_PACKAGE
import dev.hyzor.patches.chesscom.shared.Constants.COMPATIBILITY
import dev.hyzor.patches.shared.gms.routePlayServicesToMicroG
import dev.hyzor.patches.shared.gms.useCredentialProviderFromPlayServices
import dev.hyzor.patches.shared.signature.digest
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.shared.signature.stockSigningCertificate
import dev.hyzor.patches.shared.signature.toHexString

/**
 * Routes Chess.com's Google sign-in and FCM push to Morphe MicroG. Google refuses the re-signed
 * app itself with "This android application is not registered to use OAuth2.0".
 *
 * Off by default: without MicroG installed, it would also cut the app off from the real Play
 * services it can still use for push notifications.
 */
@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Makes signing in with Google work through Morphe MicroG instead of Google Play services, " +
        "which refuse a patched app. Needs Morphe MicroG 8.0 or newer (app.morphe.android.gms) installed, " +
        "with your Google account added to it.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)

    dependsOn(spoofCertificateHeaderPatch)

    execute {
        val certificateSha1 = packageMetadata.stockSigningCertificate().digest("SHA-1").toHexString().lowercase()
        routePlayServicesToMicroG(CHESSCOM_PACKAGE, certificateSha1)
        useCredentialProviderFromPlayServices()
    }
}
