package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal object HistoryClearFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/feeds/impl/data/RedditRecentPostHistory\$clear\$2;",
    name = "invokeSuspend",
    strings = listOf("news_returned_post_ids_v1"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/AbstractCollection;", name = "clear"),
        fieldAccess(type = "Lcom/reddit/session/Session;"),
        methodCall(definingClass = "Lcom/reddit/session/Session;", name = "isIncognito"),
    ),
)

internal object HistoryReadFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/feeds/impl/data/RedditRecentPostHistory\$recordViews\$1;",
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(type = "Ljava/util/LinkedHashSet;"),
        methodCall(definingClass = "Lkotlin/collections/CollectionsKt;", returnType = "Ljava/util/List;"),
        fieldAccess(type = "Lcom/reddit/session/Session;"),
        methodCall(definingClass = "Lcom/reddit/session/Session;", name = "isIncognito"),
    ),
)

internal object RecentIdsFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/feeds/impl/data/RedditRecentPostHistory\$getIds\$2;",
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(type = "Ljava/util/LinkedHashSet;"),
        methodCall(definingClass = "Lkotlin/collections/CollectionsKt;", returnType = "Ljava/util/List;"),
    ),
)

internal object PersonalPostsFingerprint : Fingerprint(
    name = "name", parameters = emptyList(), returnType = "Ljava/lang/String;", strings = listOf("PostsByIds"),
)

internal object PersonalCommentsFingerprint : Fingerprint(
    name = "name", parameters = emptyList(), returnType = "Ljava/lang/String;", strings = listOf("LiveCommentsByIds"),
)

internal object SearchPostsFingerprint : Fingerprint(
    name = "name",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("SearchPosts"),
)

internal object SearchCommentsFingerprint : Fingerprint(
    name = "name",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("SearchComments"),
)

internal object SavedPostsFeedSduiFingerprint : Fingerprint(
    name = "name",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("SavedPostsFeedSdui"),
)

internal object SavedCommentsFingerprint : Fingerprint(
    name = "name",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("SavedComments"),
)

internal object UpvotedPostsFingerprint : Fingerprint(
    name = "name",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("UpvotedPosts"),
)

internal object DownvotedPostsFingerprint : Fingerprint(
    name = "name",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("DownvotedPosts"),
)

internal object HiddenPostsFingerprint : Fingerprint(
    name = "name",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("HiddenPosts"),
)

internal const val MOD_STATUS = "Lcom/reddit/ui/compose/ds/CreditBarModerationStatus;"
internal const val CREDIT_BAR_APPEARANCE = "Lcom/reddit/ui/compose/ds/CreditBarAppearance;"
internal const val CREDIT_BAR_ACTION_PLACEMENT = "Lcom/reddit/ui/compose/ds/CreditBarActionPlacement;"
internal const val FEED_CREDIT_BAR_SURFACE = "Lcom/reddit/feeds/impl/ui/converters/FeedCreditBarSurface;"
internal const val FEED_OPTIONS_VM = "Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetViewModel;"
internal const val SUBREDDIT_MODEL = "Lcom/reddit/domain/model/Subreddit;"
internal const val SORT_TYPE = "Lcom/reddit/listing/model/sort/SortType;"
internal const val SORT_TIMEFRAME = "Lcom/reddit/listing/model/sort/SortTimeFrame;"
internal const val LISTING_VIEW_MODE = "Lcom/reddit/listing/common/ListingViewMode;"

/** Profile/saved comment metadata row Composable ("saved_comment_metadata_row") containing score and native Icon draw. */
internal object SavedCommentMetadataRowFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "L", "I"),
    strings = listOf("saved_comment_metadata_row"),
    filters = listOf(
        methodCall(
            parameters = listOf("L", "Ljava/lang/String;", "L", "J", "Z", "L", "I", "I"),
            returnType = "V",
        ),
    ),
)

/** Profile comment card Composable ("saved_comment_section_layout") that invokes the metadata row with commentId in scope. */
internal object SavedCommentSectionFingerprint : Fingerprint(
    strings = listOf("saved_comment_section_layout"),
)

/** Native CreditBar Row Composable ("Credit Bar") where trailing-right post status icons render before overflow. */
internal object CreditBarComposableFingerprint : CreditBarFingerprint(listOf("Z", "Z"))
internal object CreditBarComposableLegacyFingerprint : CreditBarFingerprint(listOf("Z"))

internal open class CreditBarFingerprint(flags: List<String>) : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    strings = listOf("Credit Bar"),
    filters = listOf(
        methodCall(
            parameters = listOf(
                "L", "L", CREDIT_BAR_APPEARANCE, "L", CREDIT_BAR_ACTION_PLACEMENT,
                "Lkotlin/jvm/functions/Function0;", "Lkotlin/jvm/functions/Function0;",
                "Lkotlin/jvm/functions/Function0;", "Lkotlin/jvm/functions/Function0;",
                "Lkotlin/jvm/functions/Function0;", "Lkotlin/jvm/functions/Function0;",
                "L",
            ) + flags + listOf("L", "I", "I"),
            returnType = "V",
        ),
    ),
)

/** SDUI feed CreditBar wrapper Composable that owns the post MetadataCell model (with getLinkId) for both profile and subreddit feeds. */
internal object FeedCreditBarWrapperFingerprint : Fingerprint(
    parameters = listOf("L", "L", "L", "L", "I"),
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = FEED_CREDIT_BAR_SURFACE, name = "Profile"),
        fieldAccess(definingClass = CREDIT_BAR_ACTION_PLACEMENT, name = "Trailing"),
    ),
)

/** Resolves Reddit's theme-aware secondary metadata icon tint for CreditBarModerationStatus. */
internal object CreditBarModerationTintFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(MOD_STATUS, CREDIT_BAR_APPEARANCE, "L"),
    returnType = "J",
)

/** Native Feed Options bottom sheet ViewModel constructor (shared by Profile Posts and Subreddits). */
internal object FeedOptionsViewModelInitFingerprint : Fingerprint(
    definingClass = FEED_OPTIONS_VM,
    name = "<init>",
    parameters = listOf("L", "L", "L", "L", SUBREDDIT_MODEL, "Ljava/util/List;", "L", "L"),
    returnType = "V",
)

/** Native Feed Options bottom sheet item-tap event handler (handles Sort, Timeframe, and View mode taps). */
internal object FeedOptionsTapHandlerFingerprint : FeedTapFingerprint(null, listOf("L", "Ljava/lang/Object;"))
internal object FeedOptionsTapHandlerLegacyFingerprint : FeedTapFingerprint("emit", listOf("Ljava/lang/Object;", "L"))

internal open class FeedTapFingerprint(methodName: String?, arguments: List<String>) : Fingerprint(
    name = methodName,
    parameters = arguments,
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(definingClass = FEED_OPTIONS_VM),
        fieldAccess(definingClass = SORT_TYPE, name = "BEST"),
        fieldAccess(definingClass = SORT_TYPE, name = "HOT"),
        fieldAccess(definingClass = SORT_TYPE, name = "NEW"),
        fieldAccess(definingClass = LISTING_VIEW_MODE, name = "CARD"),
    ),
)

internal const val MOD_ACTION_INDICATOR = "Lcom/reddit/feeds/model/PostMetadataModActionIndicator;"

/**
 * Maps a feed card's metadata header from Reddit's reply to its model, turning the reply's status indicators
 * (removed, locked, pinned, reported) into the header's action indicators.
 */
internal object MetadataCellMapperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "L"),
    filters = listOf(
        fieldAccess(definingClass = MOD_ACTION_INDICATOR, name = "PINNED"),
        fieldAccess(definingClass = MOD_ACTION_INDICATOR, name = "LOCKED"),
        fieldAccess(definingClass = MOD_ACTION_INDICATOR, name = "REMOVED"),
    ),
)
