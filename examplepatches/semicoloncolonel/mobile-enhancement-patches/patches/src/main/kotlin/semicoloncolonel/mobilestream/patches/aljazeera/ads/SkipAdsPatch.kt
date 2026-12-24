package semicoloncolonel.mobilestream.patches.aljazeera.ads

import app.morphe.patcher.patch.rawResourcePatch
import semicoloncolonel.mobilestream.patches.aljazeera.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.HERMES_BUNDLE
import semicoloncolonel.mobilestream.patches.shared.misc.HermesBundle

// Al Jazeera 12.2.0 is React Native (Hermes bytecode version 99). Its ads are
// Google Ad Manager banners and native ads, drawn by the components below.
// Each now renders nothing, so the feed, article, and live blog slots are
// left out with no empty box in their place. Video ads are IMA pre-rolls,
// which the app already skips for short videos and below a play count:
// both checks now always answer "skip".
//
// The live-blog updates screen does not draw its ad through a named component;
// its list's renderItem returns jsx(LiveBlogAd) in the branch for the
// POST_LIST_AD item type, and LiveBlogAd has no standalone function to null.
// Nulling the inner ad components still leaves that row's fixed-height wrapper
// on screen, which is the blank band between updates. So that branch is made
// to render null, which removes the row and the band with it.
//
// The post lists' slot is PostListAdComponent up to 12.3.0. 12.4.0 splits it into
// FeedAdV1Component and AdRow, which both draw AdItem.

private val AD_COMPONENTS = listOf(
    "AdComponent",
    "AdPlaceholder",
    "ArticleAdComponent",
    "SportsLiveBlogAdSlot",
    "BannerAd",
    "GAMBannerAd",
)

private const val POST_LIST_AD = "PostListAdComponent"
private val SPLIT_POST_LIST_ADS = listOf("FeedAdV1Component", "AdRow", "AdItem")

@Suppress("unused")
val skipAdsPatch = rawResourcePatch(
    name = "Skip ads",
    description = "Removes the ads in the news feeds, articles, and live blogs, and the ads before videos.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val file = get(HERMES_BUNDLE)
        val bundle = HermesBundle(file.readBytes())
        val postListAds = if (bundle.hasFunction(POST_LIST_AD)) listOf(POST_LIST_AD) else SPLIT_POST_LIST_ADS
        (AD_COMPONENTS + postListAds).forEach { bundle.returnAtStart(it, HermesBundle.Value.NULL) }
        bundle.nullRenderBranch(
            using = listOf("LiveBlogAd", "LiveBlogDetailBody"),
            component = "LiveBlogAd",
        )
        bundle.returnAtStart("shouldSkipAdForShortVideo", HermesBundle.Value.TRUE)
        bundle.returnAtStart("shouldSkipAdForThreshold", HermesBundle.Value.TRUE)
        file.writeBytes(bundle.toByteArray())
    }
}
