package app.bin0culars.patches.reddit.layout.volumekeynav

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import com.android.tools.smali.dexlib2.AccessFlags

internal const val POST_DETAIL_PAGER_SCREEN_CLASS =
    "Lcom/reddit/frontpage/presentation/listing/linkpager/refactor/PostDetailPagerScreen;"

object NextRootInvokeSuspendFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/comments/elements/scrolltarget/request/ScrollToTargetRequester\$requestScrollToNextRoot\$1;",
    name = "invokeSuspend",
    filters = listOf(
        methodCall(smali = "Ljava/util/List;->subList(II)Ljava/util/List;"),
        methodCall(smali = "Lcom/reddit/domain/model/IComment;->getDepth()I"),
    ),
)

object RequestNextRootFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        newInstance("Lcom/reddit/comments/elements/scrolltarget/request/ScrollToTargetRequester\$requestScrollToNextRoot\$1;"),
    ),
)

object PagerPageSelectedFingerprint : Fingerprint(
    definingClass = POST_DETAIL_PAGER_SCREEN_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(POST_DETAIL_PAGER_SCREEN_CLASS, "I"),
    filters = listOf(
        anyInstruction(
            fieldAccess(definingClass = "Lcom/reddit/domain/model/SwipeDirection;"),
            methodCall(definingClass = "Lcom/reddit/domain/model/SwipeDirection;"),
        ),
    ),
)

object FeedListStateHolderInitFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/feeds/ui/composables/feed/LazyListStateWithPostTrackingKt\$rememberFeedListStateHolder\$8\$1;",
    name = "<init>",
)

object FeedListStateHolderInvokeSuspendFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/feeds/ui/composables/feed/LazyListStateWithPostTrackingKt\$rememberFeedListStateHolder\$8\$1;",
    name = "invokeSuspend",
)

object RequestScrollToItemFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "I"),
    filters = listOf(
        newInstance("Landroidx/compose/foundation/lazy/LazyListState\$requestScrollToItem\$1;"),
    ),
)
