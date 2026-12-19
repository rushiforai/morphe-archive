package app.tweakbox.patches.reddit.signedout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val LINK = "Lcom/reddit/domain/model/Link;"
internal const val POST_DETAIL_PAGER_SCREEN =
    "Lcom/reddit/frontpage/presentation/listing/linkpager/refactor/PostDetailPagerScreen;"
internal const val COMMENT_COMPOSER_VIEW_MODEL =
    "Lcom/reddit/comments/elements/composer/CommentComposerElementViewModel;"

/** Writes a fetched `Link` into the local Room cache (`RedditLinkRepository.updateCachedLink`). */
internal object UpdateCachedLinkFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(LINK, "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    filters = listOf(
        newInstance("Lcom/reddit/link/impl/data/repository/RedditLinkRepository\$updateCachedLink\$1;"),
        newInstance("Lcom/reddit/link/impl/data/repository/RedditLinkRepository\$updateCachedLink\$2;"),
        opcode(Opcode.NEW_INSTANCE),
    ),
)

internal object ProfileDetailsInitFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/profile/ui/screens/detail/ProfileDetailsScreen;",
    name = "<init>", parameters = listOf("Landroid/os/Bundle;"), returnType = "V",
)

/** Native Post Detail screen Bundle constructor (`PostDetailPagerScreen.<init>(Bundle)`). */
internal object PostDetailPagerInitFingerprint : Fingerprint(
    definingClass = POST_DETAIL_PAGER_SCREEN,
    name = "<init>",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

/** Native Post Detail screen attach callback (`PostDetailPagerScreen.onAttach(View)`). */
internal object PostDetailPagerAttachFingerprint : Fingerprint(
    definingClass = POST_DETAIL_PAGER_SCREEN,
    parameters = listOf("Landroid/view/View;"),
    returnType = "V",
    filters = listOf(
        string("achievementsNotificationsProxy"),
        methodCall(definingClass = "Landroid/view/View;", name = "setTag", parameters = listOf("I", "Ljava/lang/Object;")),
    ),
)

/** Native Post Detail screen detach callback (`PostDetailPagerScreen.onDetach(View)`). */
internal object PostDetailPagerDetachFingerprint : Fingerprint(
    definingClass = POST_DETAIL_PAGER_SCREEN,
    parameters = listOf("Landroid/view/View;"),
    returnType = "V",
    filters = listOf(
        string("achievementsNotificationsProxy"),
        methodCall(parameters = emptyList(), returnType = "V"),
    ),
)

/** Emits `MatureContentClassification.MATURE` inside Post Detail when a loaded post is 18+. */
internal object PostDetailMatureInputFingerprint : Fingerprint(
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = LINK, name = "getOver18"),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/reddit/agegating/domain/model/v2/MatureContentClassification;",
            name = "MATURE",
        ),
    ),
)

/** `PostDetailScreenArguments`, which Post Detail passes to its handlers. */
internal object PostDetailScreenArgumentsFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("PostDetailScreenArguments(analyticsScreenData=", ", linkKindWithId="),
)

/** `CommentComposerElementUiState`, which draws the "Join the conversation" bar under a post. */
internal object CommentComposerUiStateFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("CommentComposerElementUiState(isLocked=", ", promotedComposerDisabled="),
)

/** `CommentComposerParams`, which names the post the bar belongs to. */
internal object CommentComposerParamsFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("CommentComposerParams(subredditId=", ", postId="),
)
