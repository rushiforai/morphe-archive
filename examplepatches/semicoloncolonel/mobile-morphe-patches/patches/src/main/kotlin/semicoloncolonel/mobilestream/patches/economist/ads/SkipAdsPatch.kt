package semicoloncolonel.mobilestream.patches.economist.ads

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.economist.shared.Constants
import semicoloncolonel.mobilestream.patches.economist.shared.offFlags

// ─────────────────────────────────────────────────────────────────────────────
// The Economist 4.114.0 shows Google Ad Manager ads only where a remote flag
// turns a slot on: the home and Play feeds, articles, Topics, The World in
// Brief, The Weekly edition (the in-edition ads and the full-page ad you swipe
// past), and video. Those flags, the Google Mobile Ads start-up, sponsor
// branding, and DoubleVerify ad measurement now read as off
// (EconomistFlags.AD_FLAGS), so each slot takes the path it takes for a reader
// who gets no ads. See ConfigFlags.kt.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the ads in the feeds, articles, The Weekly edition, and videos.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute { offFlags("adOff") }
}
