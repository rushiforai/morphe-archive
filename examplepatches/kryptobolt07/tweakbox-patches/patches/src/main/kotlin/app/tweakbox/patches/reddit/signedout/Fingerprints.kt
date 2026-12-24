package app.tweakbox.patches.reddit.signedout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val LINK = "Lcom/reddit/domain/model/Link;"
internal const val COMMENTS_PARAMS = "Lcom/reddit/comments/models/CommentsParams;"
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

/** Reddit's query for why an account may not see a community. Its class also holds the persisted id. */
internal object CommunityReasonQueryFingerprint : Fingerprint(
    name = "name",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("GetUnavailableSubredditReason"),
)

/** Reveals a loaded mature post, or shows the first-visit notice unless the screen arguments say to skip it. */
internal object PostVisitNoticeFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/postdetail/refactor/events/handlers/" +
        "PostLoadedNsfwIncognitoVerifyEventHandler\$continueVerifyNsfwIncognito\$3;",
    name = "invokeSuspend",
    filters = listOf(
        methodCall(name = "access\$getScreenArguments\$p"),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, location = MatchAfterWithin(2)),
    ),
)

/** `PostDetailScreenArguments`, which Post Detail passes to its handlers. */
internal object PostDetailScreenArgumentsFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("PostDetailScreenArguments(analyticsScreenData=", ", linkKindWithId="),
)

/** The inputs of the classic reply bar. The comments screen builds them unless it shows the newer reply box. */
internal object ReplyBarPropsFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("CommentComposerElementProps(isLocked="),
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
