/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.imdb.shared.Constants.FLOW_EMPTY
import dev.hyzor.patches.imdb.shared.Constants.IMDB
import dev.hyzor.patches.imdb.shared.removeNamed
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.returnEarlyVoid

/** Google Mobile Ads starts itself at every app start through this content provider. */
private const val MOBILE_ADS_INIT_PROVIDER = "com.google.android.gms.ads.MobileAdsInitProvider"

/**
 * IMDb's own "Sponsored" banners (home, title pages, search, video feed) come from the GraphQL
 * `DisplayAdsForApp` query, not from the ad networks. The consumer data service runs it; the
 * IMDbPro one (`ProIMDbAdsZukoDataService`) answers with an empty flow instead, which every
 * page already handles as "no ads".
 */
@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Hides IMDb's own \"Sponsored\" banners (on the home screen, title pages, search and the " +
        "video feed) and the video ads before trailers, and doesn't start the ad networks (Amazon Publisher " +
        "Services and Google Ad Manager). IMDb is free with no paid ad-removal tier, so nothing you pay for " +
        "is unlocked.",
    default = true,
) {
    compatibleWith(IMDB)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        // Google Mobile Ads' manifest provider would otherwise start on every process launch.
        document("AndroidManifest.xml").use { document ->
            document.removeNamed("provider", setOf(MOBILE_ADS_INIT_PROVIDER))
        }

        // init() runs initializeAmazonPublisherService(): AdRegistration.getInstance (APS) and the
        // coroutine that calls MobileAds.initialize (GMA). Returning at once starts neither SDK, so
        // nothing bids, loads or renders an ad.
        AmazonAdInitterInitFingerprint.method.returnEarlyVoid()

        // Render safety-net. Ads are server-gated: updateThirdPartyAdsEligibility(Boolean) is where
        // the GraphQL answer turns the pipeline on. No-opping it pins thirdPartyAdsEligible at its
        // default false, so getGoogleAdFlow() takes the app's own "ads not active" branch and
        // returns null for every slot. MultiSourceAdRequest already skips null flows, so no ad view
        // is ever built — this reuses a code path the stock app runs whenever the server disables
        // ads, which is why it can't NPE on a null ad flow.
        ThirdPartyAdsEligibilityFingerprint.method.returnEarlyVoid()

        // IMDb's own ads: answer the ads query as IMDbPro's service does, with an empty flow. The
        // pages then get the app's own "no ads" data, so every slot stays empty.
        DisplayAdsForAppFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $FLOW_EMPTY
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // Video ads before a trailer: ask for the video without its preroll.
        // videoPlayback is an instance method: p0 = this, p1 = videoId, p2 = adParameters,
        // p3 = showPreroll (the first boolean argument). The register is not the third boolean.
        VideoPlaybackFingerprint.method.addInstructions(0, "const/16 p3, 0x0")
    }
}
