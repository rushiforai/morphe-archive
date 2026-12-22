package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.settings.section
import dev.syrup.tekelsilen.extension.bindings.Trackers
import dev.syrup.tekelsilen.vodafone.settings.PrivacySettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings

private const val INTERCEPT_REQUEST =
    "(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Landroid/webkit/WebResourceResponse;"

val blockTrackers = patch(PatchStrings.blockTrackers) {
    description(PatchStrings.blockTrackersDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionPrivacy, PrivacySettings.blockTrackers))

    execute {
        // The trackers are libraries, some of them obfuscated, so their connections are caught where every
        // library makes them. The extension lets everything else through, and everything when the setting is off.
        val connections = bytecode.redirectCalls("java.net.URL", "openConnection", Trackers.openConnection)
        val streams = bytecode.redirectCalls("java.net.URL", "openStream", Trackers.openStream)
        val pages = bytecode.redirectCalls("android.webkit.WebView", "loadUrl", Trackers.loadUrl)
        if (connections == 0 || pages == 0) error("No connections or web pages to filter")
        log.info("Trackers: filters $connections connections, $streams downloads and $pages web pages.")

        // The client has no request filter of its own, and WebViewClient's lets everything through.
        val interceptRequest = webClient.addMethod("shouldInterceptRequest", INTERCEPT_REQUEST) {
            returnValue(Trackers.intercept(param(1)))
        }
        log.info("Trackers: ${interceptRequest.descriptor} blocks the trackers of the app's web pages.")

        appEntry { Trackers.start(application) }
        log.info("Trackers: Firebase Analytics follows the setting when the app starts.")
    }
}
