package app.template.patches.lemurbrowser.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal const val NEWS_ARTICLE_BEAN = "Lorg/chromium/chrome/lemur/bean/NewsArticleBean;"
internal const val HOME_TILE_BEAN = "Lorg/chromium/chrome/lemur/bean/HomeTileBean;"

// The placement lookup (2.7.6.049: usg.banners(String)List): the bootstrap config's banner list for one
// placement name. The banner rows, the app pop-up and the community and plugin banners all read it.
internal object PlacementBannersFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("search_banner", "app_popup", "community_top_banner", "install_plugin_banner", "uninstall_plugin_banner"),
)

// Whether a Discover article can be shown; the feed list builder keeps only renderable items.
internal object NewsArticleRenderableFingerprint : Fingerprint(
    definingClass = NEWS_ARTICLE_BEAN,
    name = "isRenderable",
    returnType = "Z",
    parameters = listOf(),
)

// Whether a server-sent home tile can be shown; the bootstrap parser and the speed-dial merge skip
// tiles that are not displayable.
internal object HomeTileDisplayableFingerprint : Fingerprint(
    definingClass = HOME_TILE_BEAN,
    name = "isDisplayable",
    returnType = "Z",
    parameters = listOf(),
)
