package app.template.patches.amazon.sortbyratingscount

import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.template.patches.shared.Constants.AMAZON_IN_COMPATIBILITY
import app.template.patches.shared.HELPER


@Suppress("unused")
val amazonSortByRatingsCountPatch = patch(
    name = "Sort by number of ratings",
    description = "Adds Sort (off / most / top / best rated), 4★+, Hide ads, remembered search filters, " +
        "a 'Ranked' list, and Price History lookup to Amazon India search and product pages.",
    default = false,
) {
    compatibleWith(AMAZON_IN_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Register JS interfaces before the document commits so window.MorpheTools works on the first page.
        MShopWebViewClientOnPageStartedFingerprint.method.addInstructions(
            0,
            "invoke-static {p1, p2}, $HELPER->registerAmazonBridges(Landroid/webkit/WebView;Ljava/lang/String;)V",
        )

        // Inject early when the page commits visually so the FAB appears without waiting for slow assets.
        MShopWebViewClientOnPageCommitVisibleFingerprint.method.addInstructions(
            0,
            "invoke-static {p1, p2}, $HELPER->injectSortByRatings(Landroid/webkit/WebView;Ljava/lang/String;)V",
        )

        // Non-jumpstarted: p1=WebView, p2=url.
        // Same register layout as PriceChartsPatch's onPageFinished hook.
        MShopWebViewClientOnPageFinishedFingerprint.method.addInstructions(
            0,
            "invoke-static {p1, p2}, $HELPER->injectSortByRatings(Landroid/webkit/WebView;Ljava/lang/String;)V",
        )

        // Jumpstarted + all: .locals 4, mWebView -> v0, url -> v1 via getNavRequestUrl.
        // Same register layout as PriceChartsPatch's onFragmentPostShown hook.
        InteractionWebFragmentPostShownFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/amazon/mobile/mash/MASHWebFragment;->mWebView:Lcom/amazon/mobile/mash/MASHWebView;
                invoke-virtual {p0}, Lcom/amazon/mobile/mash/MASHWebFragment;->getNavRequestUrl()Ljava/lang/String;
                move-result-object v1
                invoke-static {v0, v1}, $HELPER->injectSortByRatings(Landroid/webkit/WebView;Ljava/lang/String;)V
            """.trimIndent(),
        )
    }
}
