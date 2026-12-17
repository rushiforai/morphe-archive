package app.bin0culars.patches.reddit.layout.viewedposts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

object MarkLinkAsReadFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    filters = listOf(
        instanceOf("Lcom/reddit/link/impl/data/repository/RedditLinkRepository\$markLinkAsRead\$1;"),
    ),
)

object MarkLinksAsSeenFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/util/List;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    filters = listOf(
        instanceOf("Lcom/reddit/link/impl/data/repository/RedditLinkRepository\$markLinksAsSeen\$1;"),
    ),
)

object LinkConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/domain/model/Link;",
    name = "<init>",
    filters = listOf(
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, definingClass = "this", name = "isBlankAd"),
    ),
)

object SwitchSessionFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Lcom/reddit/session/Session;",
        "Z",
        "Z",
        "Z",
        "Lcom/reddit/session/manager/storage/ExplicitLogoutStateChange;",
    ),
    filters = listOf(
        string("active_session_mode"),
    ),
)
