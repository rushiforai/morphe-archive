package app.mmukhil.patches.reddit.swipe

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val PAGER_PACKAGE = "Lcom/reddit/frontpage/presentation/listing/linkpager/refactor/"
private const val PAGER_CLASS = "${PAGER_PACKAGE}PostDetailPagerViewModel;"
private const val FEED_PAGING_PACKAGE = "Lcom/reddit/feeds/impl/domain/paging/"
private const val PAGER_SCREEN_CLASS = "${PAGER_PACKAGE}PostDetailPagerScreen;"
private const val COMMENTS_PACKAGE = "Lcom/reddit/comments/presentation/"
internal const val COMMENTS_CLASS = "${COMMENTS_PACKAGE}CommentsViewModel;"
private const val STRING_CLASS = "Ljava/lang/String;"

/**
 * Loads the posts of the screen that swipes between posts, when it opens and each time the post changes.
 * The class name is not obfuscated.
 */
internal object LoadPagerPostsFingerprint : Fingerprint(
    definingClass = PAGER_CLASS,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(PAGER_CLASS, STRING_CLASS, "L"),
    filters = listOf(
        // Set when the screen opens.
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, definingClass = PAGER_CLASS, type = "Z"),
        // Checked before loading the next page.
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = PAGER_CLASS, type = "Z")
    )
)

/**
 * Looks up the next saved page of the feed, for the screen that swipes between posts.
 */
internal object NextPagerPageFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(
        newInstance("${PAGER_PACKAGE}StandardParamsPagedLinksProvider\$nextPage\$1;"),
        // Cursor of the page to look up.
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", type = STRING_CLASS),
        // The page was not found, clear the cursor. Once for posts and once for full posts.
        opcode(Opcode.MOVE_OBJECT),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "this",
            type = STRING_CLASS,
            location = MatchAfterImmediately()
        ),
        opcode(Opcode.MOVE_OBJECT),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "this",
            type = STRING_CLASS,
            location = MatchAfterImmediately()
        )
    )
)

/**
 * Handles scrolling of the shown feed. Loads the next page near the end of the feed.
 */
internal object ScrollFeedFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lcom/reddit/feeds/ui/events/OnScrollPositionChanged;", "L", "L"),
    filters = listOf(
        // Load the next page.
        methodCall(opcode = Opcode.INVOKE_INTERFACE, returnType = "V", parameters = listOf()),
        // Last visible position.
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            returnType = "V",
            parameters = listOf("I"),
            location = MatchAfterWithin(3)
        )
    )
)

/**
 * Loads a page of a feed. The class name is not obfuscated.
 */
internal object LoadFeedPageJobFingerprint : Fingerprint(
    definingClass = "${FEED_PAGING_PACKAGE}RedditFeedPager\$load\$1\$2;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        // Cursor of the next page.
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = STRING_CLASS, parameters = listOf("L"))
    )
)

/**
 * Reports a loaded page of a feed that has a cache. Gets the cursor of the next page from the loaded pages.
 */
internal object CachedFeedPageLoadedFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        // Loaded pages.
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Lkotlinx/coroutines/flow/"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "getValue",
            parameters = listOf(),
            location = MatchAfterImmediately()
        ),
        opcode(Opcode.CHECK_CAST, MatchAfterWithin(1)),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/reddit/feeds/analytics/FeedLoadType;",
            name = "RESPONSIVE_INJECT"
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Lcom/reddit/feeds/caching/data/DataSourceType;",
            name = "isStale"
        ),
        // Last page from the cache.
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "L", parameters = listOf()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = STRING_CLASS, location = MatchAfterWithin(2)),
        // Last page from Reddit.
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "L", parameters = listOf()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = STRING_CLASS, location = MatchAfterWithin(2))
    )
)

/**
 * The shown post changed in the screen that swipes between posts. The class name is not obfuscated.
 */
internal object PagerPostSelectedFingerprint : Fingerprint(
    definingClass = PAGER_SCREEN_CLASS,
    returnType = "V",
    parameters = listOf(PAGER_SCREEN_CLASS, "I"),
    filters = listOf(
        // Id of the shown post.
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = PAGER_SCREEN_CLASS, type = STRING_CLASS),
        // Posts of the screen.
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = PAGER_SCREEN_CLASS,
            returnType = "L",
            parameters = listOf()
        ),
        // Post at the position.
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            returnType = "L",
            parameters = listOf("I"),
            location = MatchAfterWithin(1)
        ),
        // Id of the post.
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = STRING_CLASS, location = MatchAfterWithin(3)),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/reddit/domain/model/SwipeDirection;",
            name = "NEXT"
        )
    )
)

/**
 * The posts of the screen that swipes between posts changed. The class name is not obfuscated.
 */
internal object PagerPostsChangedFingerprint : Fingerprint(
    definingClass = "${PAGER_PACKAGE}PostDetailPagerScreen\$Content\$3\$1\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        // Read from the screen, which stays in its register.
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = PAGER_SCREEN_CLASS,
            type = "Lcom/reddit/listing/common/ListingType;"
        ),
        // Set the posts.
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            returnType = "V",
            parameters = listOf("Ljava/util/List;", "Z", "L")
        )
    )
)

/**
 * Whether the comments of a post can load: `{ isVisible }`. The class names are not obfuscated.
 */
internal object CommentsReadyToLoadFingerprint : Fingerprint(
    definingClass = "${COMMENTS_PACKAGE}CommentsViewModel\$SideEffects\$1;",
    name = "get",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    filters = isVisibleFilters()
)

internal object CommentsLoadFingerprint : Fingerprint(
    definingClass = "${COMMENTS_PACKAGE}CommentsViewModel\$SideEffects\$4;",
    name = "get",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    filters = isVisibleFilters()
)

private fun isVisibleFilters() = listOf(
    methodCall(
        opcode = Opcode.INVOKE_VIRTUAL,
        definingClass = "Lcom/reddit/screen/presentation/CompositionViewModel;",
        returnType = "Z",
        parameters = listOf()
    )
)

/**
 * The first field it reads is the id of the post.
 */
internal object CommentsParamsToStringFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/comments/models/CommentsParams;",
    name = "toString",
    filters = listOf(
        string("CommentsParams(linkKindWithId="),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = STRING_CLASS,
            location = MatchAfterWithin(3)
        )
    )
)
