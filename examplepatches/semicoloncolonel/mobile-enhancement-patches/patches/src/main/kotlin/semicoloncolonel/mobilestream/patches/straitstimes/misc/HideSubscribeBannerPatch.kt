package semicoloncolonel.mobilestream.patches.straitstimes.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.straitstimes.shared.Constants
import semicoloncolonel.mobilestream.patches.straitstimes.shared.URL_LOADS
import semicoloncolonel.mobilestream.patches.straitstimes.shared.filterWebViewLoads

// The Straits Times 11.12.0. The "Subscribe" banner pinned to the top of an article
// is a WebView showing https://www.straitstimes.com/mobile-banners/subscribe-short.html.
// Pages under /mobile-banners/ are replaced with about:blank, so the banner shows
// nothing. Flutter sizes the bar itself and does not shrink it for an empty page, so
// an empty bar of the banner's height stays at the top of the article.

@Suppress("unused")
val hideSubscribeBannerPatch = bytecodePatch(
    name = "Hide subscribe banner",
    description = "Blanks the subscribe banner at the top of articles. An empty bar stays where it was.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        if (filterWebViewLoads(URL_LOADS, "filterUrl") == 0) {
            throw PatchException("The Straits Times: Flutter WebView URL loads not found")
        }
    }
}
