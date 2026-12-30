package app.template.patches.easylauncher.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val SEARCH_MODEL = "Lcom/eet/core/search/data/model/"

// Response models of the search/news backend (kept: Parcelable and deserialized by name). Every
// screen that shows sponsored links, sponsored sites or sponsored articles reads these getters.
internal object SponsoredLinksDataFingerprint : Fingerprint(
    definingClass = "${SEARCH_MODEL}SponsoredLinksResponse;",
    name = "getData",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    custom = { method, _ -> method.implementation != null },
)

internal object SponsoredSitesFingerprint : Fingerprint(
    definingClass = "${SEARCH_MODEL}SponsoredSites;",
    name = "getSponsoredSites",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    custom = { method, _ -> method.implementation != null },
)

// The news feed's articles. The feed is built from this response, so it can end up short or
// empty.
internal object SponsoredPostsArticlesFingerprint : Fingerprint(
    definingClass = "${SEARCH_MODEL}SponsoredPostsResponse;",
    name = "getArticles",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    custom = { method, _ -> method.implementation != null },
)

// Search suggestions provider for sponsored links (suspend; returns the list or COROUTINE_SUSPENDED).
internal object SponsoredLinkSuggestionsFingerprint : Fingerprint(
    definingClass = "Lcom/eet/feature/search2/suggest/SponsoredLinkSuggestionProvider;",
    name = "getSuggestions",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;", "I", "L"), // Continuation is R8-renamed since 1.10.31
    custom = { method, _ -> method.implementation != null },
)

private const val TILES_API = "Lcom/eet/promos/shopping/data/TilesApi;"

// The sponsored stores of the Shopping folder, the app drawer's Shopping icon and the Shopping page come
// from TilesRepository (class and methods are R8-renamed). Its two suspend loaders are the only
// callers of the kept Retrofit interface and return a List.
internal object ShoppingTilesFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("I", "Ljava/lang/String;", "L"),
    filters = listOf(methodCall(definingClass = TILES_API, name = "getTiles")),
)

internal object ShoppingCategoriesFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(methodCall(definingClass = TILES_API, name = "getCategories")),
)

// The "Shopping, Best Deals & Offers" card in search.
internal object ShoppingCardIsEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/eet/promos/shopping/search/ShoppingActionCardProvider;",
    name = "isEnabled",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    custom = { method, _ -> method.implementation != null },
)

// Lists the app's own features (activities with the APP_FEATURE action) for the search suggestions of
// both search screens. The loop reads each feature's id and skips the ones without one.
internal object AppFeatureListFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("feature_query_matcher"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Iterator;", name = "hasNext"),
        string("feature_id"),
        methodCall(name = "getString", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
    ),
)
