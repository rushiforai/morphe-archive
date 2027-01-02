/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 * The GmsCore support mechanism comes from Morphe/ReVanced, GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.gms

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.shared.gms.routePlayServicesToMicroG
import dev.hyzor.patches.shared.gms.useCredentialProviderFromPlayServices
import dev.hyzor.patches.shared.signature.digest
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.shared.signature.stockSigningCertificate
import dev.hyzor.patches.shared.signature.toHexString
import dev.hyzor.patches.yahoofinance.shared.Constants.PACKAGE_NAME
import dev.hyzor.patches.yahoofinance.shared.Constants.YAHOO_FINANCE
import org.w3c.dom.Element

/** Forces Yahoo's own login WebView instead of a Chrome Custom Tab. */
private fun forceLoginWebView() {
    document("res/values/bools.xml").use { document ->
        val wanted = mapOf("force_use_web_view" to "true", "force_use_custom_tab" to "false")
        val found = mutableSetOf<String>()
        val bools = document.getElementsByTagName("bool")
        for (i in 0 until bools.length) {
            val element = bools.item(i) as? Element ?: continue
            val value = wanted[element.getAttribute("name")] ?: continue
            element.textContent = value
            found += element.getAttribute("name")
        }
        if (found != wanted.keys) {
            throw PatchException(
                "Yahoo Finance: force_use_web_view/force_use_custom_tab not found in res/values/bools.xml; " +
                    "found $found. Re-resolve the login WebView switch.",
            )
        }
    }
}

/**
 * Routes Yahoo Finance's Google sign-in (Credential Manager), price alert notifications and
 * Firebase push to Morphe MicroG (`app.morphe.android.gms`). Google refuses a re-signed app
 * because its signing certificate no longer matches; MicroG answers Google with Yahoo's
 * original package and certificate, which the Google sign-in client is registered for.
 *
 * Off by default: Yahoo Finance also offers its own sign-in, and without Morphe MicroG
 * installed this would also cut the app off from real Play services.
 */
@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Makes signing in with Google (and push notifications) work through Morphe MicroG instead of " +
        "Google Play services, which refuse a patched app. Needs Morphe MicroG 8.0 or newer " +
        "(app.morphe.android.gms) installed, with your Google account added to it.",
    default = false,
) {
    compatibleWith(YAHOO_FINANCE)

    dependsOn(spoofCertificateHeaderPatch)

    execute {
        // Yahoo's login page calls /phoenix/getgoogleaccount only inside the app's own WebView;
        // that hook runs Credential Manager, which goes to MicroG. A Custom Tab hands the same
        // button to the browser's Google account and never reaches MicroG.
        forceLoginWebView()

        val certificateSha1 = packageMetadata.stockSigningCertificate().digest("SHA-1").toHexString().lowercase()
        routePlayServicesToMicroG(PACKAGE_NAME, certificateSha1)
        useCredentialProviderFromPlayServices()
    }
}
