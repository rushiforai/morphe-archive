package app.template.patches.amazon.sortbyratingscount

import app.morphe.patcher.Fingerprint

// Non-jumpstarted page loads — same hook as RemoveAds / PriceCharts,
// verified against in.amazon.mShop.android.shopping v32.20.x.
internal val MShopWebViewClientOnPageFinishedFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/web/MShopWebViewClient;",
    name = "onPageFinished",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
    strings = listOf("onPageFinished_withDuration"),
)

// Fires before the document commits so addJavascriptInterface takes effect on the very first page load.
internal val MShopWebViewClientOnPageStartedFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/web/MShopWebViewClient;",
    name = "onPageStarted",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;", "Landroid/graphics/Bitmap;"),
)

// Fires as soon as the new page starts rendering, before all subresources finish.
internal val MShopWebViewClientOnPageCommitVisibleFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/web/MShopWebViewClient;",
    name = "onPageCommitVisible",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
)

// Fires when any page (incl. jumpstarted) becomes visible — same hook as
// PriceCharts. Proven register layout: .locals 4, mWebView -> v0, url -> v1.
internal val InteractionWebFragmentPostShownFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/web/InteractionWebFragment;",
    name = "onFragmentPostShown",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("No animation associated with "),
)
