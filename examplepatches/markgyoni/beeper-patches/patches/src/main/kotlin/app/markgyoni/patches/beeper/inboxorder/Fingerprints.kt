package app.markgyoni.patches.beeper.inboxorder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/** ORDER BY clause of the inbox lists. */
internal const val INBOX_ORDER_BY = "    ORDER BY R.stickyOrder DESC, R.isInvite = 1 DESC, timestamp DESC"

internal object BooperApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/beeper/chat/booper/BooperApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/**
 * DAO method that loads the first page of an inbox list. R8 inlined the query builder into it.
 *
 * Parameters: (dao, userId, protocols, accountId, networkId, bridgeId, spaceIds, excludeNetworkSpaces,
 * lowPriority, archived, forMainInbox, messageRequests, unread, unanswered, unanswered, isPinned, ...)
 */
internal object InboxQueryFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string(INBOX_ORDER_BY),
    ),
)

/** Suspend lambda that loads each page of the paging source. */
internal object InboxPagingQueryFingerprint : Fingerprint(
    name = "invokeSuspend",
    filters = listOf(
        string(INBOX_ORDER_BY),
    ),
)

/** The filters of an inbox list. The class name is obfuscated, but its toString() is not. */
internal object InboxSpaceQueryFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(
        string("Inbox4SpaceQuery(filterForMainInbox="),
    ),
)

/** Constructor of BeeperLimitOffsetPagingSource, the paging source of the inbox lists. */
internal object InboxPagingSourceConstructorFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("BeeperLimitOffsetPagingSource created"),
    ),
)

/** The app calls PagingSource.invalidate() right after this log message. */
internal object InboxPagingInvalidationFingerprint : Fingerprint(
    filters = listOf(
        string("Invalidation signal received, invalidating inbox PagingSource (present="),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf(),
            returnType = "V",
        ),
    ),
)

/** A method of the built-in main Inbox space class. Its toString() is "Inbox". */
internal object InboxSpaceFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("BI/inbox"),
    ),
)

/**
 * Last item ("Settings") of the inbox title menu for the built-in spaces.
 * footer(columnScope, space, dismissMenu, composer, changed)
 * The last filter is the call that draws the row.
 */
internal object InboxMenuFooterFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "action_settings"),
        resourceLiteral(ResourceType.DRAWABLE, "settings_24px"),
        // painterResource(id, composer, changed)
        methodCall(opcode = Opcode.INVOKE_STATIC, location = MatchAfterImmediately()),
        // MenuRow(label, icon, color, modifier, subtitle, trailingIcon, flag, onClick, composer, changed, defaults)
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, returnType = "V"),
    ),
    custom = { method, _ -> method.parameterTypes.size == 5 },
)
