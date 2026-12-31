package app.x70ny0.patches.folha

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addMethod
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.noOp
import com.android.tools.smali.dexlib2.AccessFlags

private const val BLOCKER = "Lapp/x70ny0/extension/folha/RequestBlocker;"
private const val WEB_VIEW_CLIENT = "Lbr/com/folha/app/ui/folhaWebView/FolhaWebViewClient;"
private const val ADVERTISING_LINK_PAGE = "Lbr/com/folha/app/ui/issue/page/AdvertisingLinkPage;"

private const val WEB_VIEW = "Landroid/webkit/WebView;"
private const val WEB_REQUEST = "Landroid/webkit/WebResourceRequest;"
private const val WEB_RESPONSE = "Landroid/webkit/WebResourceResponse;"
private const val RECT = "Landroid/graphics/Rect;"

// There is no native ad SDK. Ads reach the app two ways: the Folha website loaded in the app's
// WebViews pulls ad and tracker scripts, and the digital edition reader draws an interactive ad
// over print pages. The manifest still declares the advertising-ID permission, the ad-services
// permissions, the Ad Manager application id and an ad-services config, left from a past ad
// integration. This patch strips those manifest entries, answers ad and tracker hosts in the
// WebView with an empty response, and removes the interactive print ad. Requests to Folha and UOL
// content hosts, and to the paywall host the local access patch controls, are never matched.
private val adsManifestPatch = manifestPatch(
    remove = setOf(
        "com.google.android.gms.permission.AD_ID",
        "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
        "android.permission.ACCESS_ADSERVICES_AD_ID",
        "com.google.android.gms.ads.AD_MANAGER_APP",
        "android.adservices.AD_SERVICES_CONFIG",
    ),
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes the advertising-ID and ad-services permissions and the Ad Manager " +
        "application id from the manifest, answers ad and tracker requests inside the app's " +
        "WebViews with an empty response, and removes the interactive advertisement drawn over " +
        "print edition pages. Folha and UOL content requests are left untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOLHA)

    dependsOn(adsManifestPatch)

    extendWith(EXTENSION)

    execute {
        // The app's WebViews load the Folha website, which pulls its own ad and tracker scripts.
        // FolhaWebViewClient does not override shouldInterceptRequest, so add it. The modern request
        // form and the deprecated url form both answer blocked hosts with an empty response and
        // return null for everything else, so content loads normally. onPageFinished is matched only
        // to locate the class the method is added to.
        val webViewClient = Fingerprint(
            definingClass = WEB_VIEW_CLIENT,
            name = "onPageFinished",
            returnType = "V",
            parameters = listOf(WEB_VIEW, STRING),
        ).classDef
        webViewClient.addMethod(
            "shouldInterceptRequest",
            listOf(AccessFlags.PUBLIC),
            WEB_RESPONSE,
            listOf(WEB_VIEW, WEB_REQUEST),
            """
                if-nez p2, :request
                const/4 v0, 0x0
                return-object v0
                :request
                invoke-interface { p2 }, $WEB_REQUEST->getUrl()Landroid/net/Uri;
                move-result-object v0
                invoke-virtual { v0 }, Landroid/net/Uri;->toString()$STRING
                move-result-object v0
                invoke-static { v0 }, $BLOCKER->responseFor($STRING)$WEB_RESPONSE
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
        webViewClient.addMethod(
            "shouldInterceptRequest",
            listOf(AccessFlags.PUBLIC),
            WEB_RESPONSE,
            listOf(WEB_VIEW, STRING),
            """
                invoke-static { p2 }, $BLOCKER->responseFor($STRING)$WEB_RESPONSE
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // The digital edition draws an interactive ad over print pages. AnnotationOverlay builds an
        // AdvertisingLinkPage for annotations whose link type is "ads" and calls bind to lay it out
        // and start it. No-op bind so the ad view stays empty, nothing is shown and the auto-open
        // timer never runs. The empty region remains in the overlay, so its ad landing page can
        // still be reached by a tap on that area, but nothing advertises it.
        noOp(ADVERTISING_LINK_PAGE, "bind", RECT)
    }
}
