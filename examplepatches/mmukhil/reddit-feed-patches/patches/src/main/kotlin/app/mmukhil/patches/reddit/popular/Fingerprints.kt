package app.mmukhil.patches.reddit.popular

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * Saves a page of a feed to the `listing` table. The class name is not obfuscated.
 */
internal object SaveFeedPageFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/link/impl/data/datasource/DatabaseLinkDataSource\$saveFangornElements\$2;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        // First read after the coroutine state check.
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            name = "\$sort"
        ),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            type = "Lkotlin/Unit;"
        )
    )
)

/**
 * Loads a page of a feed, then saves it if it has posts. The class name is not obfuscated.
 */
internal object SaveLoadedPageFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/feeds/impl/domain/paging/RedditFeedPager\$load\$1\$2;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        // The other checks in this method are for lists.
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            definingClass = "Ljava/util/Collection;",
            name = "isEmpty"
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately())
    )
)

/**
 * Same as [SaveLoadedPageFingerprint], for feeds that have a cache.
 */
internal object SaveLoadedCachedPageFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            definingClass = "Lcom/reddit/feeds/impl/domain/paging/RedditCachedFeedPager\$handleSuccessfulLoad\$1;",
            name = "<init>"
        ),
        // The other checks in this method are for lists.
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            definingClass = "Ljava/util/Collection;",
            name = "isEmpty"
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately())
    )
)

/**
 * Creates the listing of a loaded page to save, if the page has posts.
 */
internal object CreateSavedPageFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            definingClass = "Lcom/reddit/feeds/impl/data/RedditFeedLinkRepository\$persistLocalFeedLinks\$1;",
            name = "<init>"
        ),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "isEmpty"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately())
    )
)

/**
 * Loads a saved page of a feed from the `listing` table for the screen that swipes between posts.
 */
internal object LoadFeedPageFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;", // Cursor of the page.
        "Lcom/reddit/listing/common/ListingType;",
        "Lcom/reddit/listing/model/sort/SortType;",
        "Lcom/reddit/listing/model/sort/SortTimeFrame;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "L"
    ),
    filters = listOf(
        // Database.
        opcode(Opcode.IGET_OBJECT),
        // Query.
        opcode(Opcode.NEW_INSTANCE, MatchAfterImmediately()),
        opcode(Opcode.INVOKE_DIRECT_RANGE),
        // Run the query.
        opcode(Opcode.INVOKE_STATIC, MatchAfterWithin(3)),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.CHECK_CAST, MatchAfterImmediately()),
        // Posts of the page. The similar method that loads full posts gets the page first.
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            returnType = "Ljava/util/List;",
            parameters = listOf(),
            location = MatchAfterWithin(4)
        ),
        // Page, and the cursors of this page and the next page.
        opcode(Opcode.INVOKE_VIRTUAL, MatchAfterWithin(2)),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;")
    )
)
