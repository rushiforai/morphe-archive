package app.mmukhil.patches.reddit.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val FEED_PAGING_PACKAGE = "Lcom/reddit/feeds/impl/domain/paging/"
private const val UNIT_CLASS = "Lkotlin/Unit;"

/**
 * Handles scrolling of the shown feed. Reads the state of the feed, then loads the next page near the end of it.
 */
internal object ScrolledFeedStateFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lcom/reddit/feeds/ui/events/OnScrollPositionChanged;", "L", "L"),
    filters = listOf(
        // State of the feed.
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            returnType = "Lkotlinx/coroutines/flow/",
            parameters = listOf()
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "getValue",
            parameters = listOf(),
            location = MatchAfterWithin(1)
        ),
        opcode(Opcode.CHECK_CAST, MatchAfterWithin(1)),
        // Posts and other items.
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            definingClass = "Ljava/util/List;",
            name = "size",
            location = MatchAfterImmediately()
        ),
        // Whether a page is loading.
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(1)),
        // Not loading, and there is a next page.
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        // Load the next page.
        methodCall(opcode = Opcode.INVOKE_INTERFACE, returnType = "V", parameters = listOf())
    )
)

/**
 * Loads a page of a feed. Ends after the page was added to the feed and saved.
 * The class name is not obfuscated.
 */
internal object FeedPageJobFingerprint : Fingerprint(
    definingClass = "${FEED_PAGING_PACKAGE}RedditFeedPager\$load\$1\$2;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        // The last call of the job, with the feed as parameter.
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "V", parameters = listOf(FEED_PAGING_PACKAGE)),
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = UNIT_CLASS, location = MatchAfterImmediately())
    )
)

/**
 * Loads a page of a feed that has a cache. The class name is not obfuscated.
 */
internal object CachedFeedPageJobFingerprint : Fingerprint(
    definingClass = "${FEED_PAGING_PACKAGE}RedditCachedFeedPager\$load\$2\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        // Continues here if loading the page had to wait.
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Lkotlin/",
            returnType = "V",
            parameters = listOf("Ljava/lang/Object;")
        ),
        // The feed.
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", type = FEED_PAGING_PACKAGE),
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = UNIT_CLASS)
    )
)
