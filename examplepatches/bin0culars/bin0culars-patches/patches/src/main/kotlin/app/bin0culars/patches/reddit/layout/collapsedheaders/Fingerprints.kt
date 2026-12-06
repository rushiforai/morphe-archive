package app.bin0culars.patches.reddit.layout.collapsedheaders

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal object TopBarStateConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        literal(1.0f),
        fieldAccess(definingClass = "Lkotlin/ranges/IntRange;", type = "Lkotlin/ranges/IntRange;"),
    ),
)

internal object SubredditHeaderCollapseFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/screens/pager/v2/SubredditPagerViewModel;",
    returnType = "V",
    parameters = listOf("Lcom/reddit/domain/model/Subreddit;", "Z"),
    filters = listOf(
        methodCall(definingClass = "Lcom/reddit/domain/model/Subreddit;", name = "getUserIsSubscriber"),
        methodCall(definingClass = "Lkotlin/jvm/internal/Intrinsics;", name = "areEqual"),
        methodCall(definingClass = "Lcom/reddit/domain/model/Subreddit;", name = "getUserIsModerator"),
        methodCall(definingClass = "Lkotlin/jvm/internal/Intrinsics;", name = "areEqual"),
        methodCall(
            definingClass = "Lcom/reddit/screens/pager/v2/SubredditPagerV2Screen;",
            returnType = "V",
            parameters = listOf("Z"),
        ),
    ),
)
