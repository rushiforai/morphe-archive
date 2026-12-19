package app.morphed.patches.twitcasting.danmaku

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * A live comment arriving over TwitCasting's pubsub WebSocket. The API model classes keep
 * their names (Moshi generates adapters for them), so the class and constructor signature
 * are stable across app versions. The second constructor argument is the comment text.
 *
 * Past comments loaded when entering a stream come through a different REST model
 * (CommentResponse), so hooking this constructor only sees comments as they are posted.
 */
object CommentMessageFingerprint : Fingerprint(
    definingClass = "Lcom/sidefeed/api/pubsub/websocket/message/text/input/CommentMessage;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(
        "J", // id
        "Ljava/lang/String;", // message
        "Ljava/lang/String;", // specialImage
        "J", // createdAt
        "Lcom/sidefeed/api/pubsub/websocket/message/text/input/UserMessage;", // author
        "Ljava/lang/Boolean;", // tweet
        "Ljava/lang/String;", // hashTag
        "Ljava/lang/Boolean;", // isAnonymous
        "Ljava/lang/Boolean;", // isSystemComment
        "Lcom/sidefeed/api/v2/comment/response/TranslatedMessages;"
    )
)

/**
 * A comment loaded over REST, with its posting time. Recordings load their comments this
 * way; a live stream's past comments do too, but those are never flowed (no recording
 * overlay is up then). The message is the fourth argument, the posting time (epoch
 * seconds) the fifth.
 */
object CommentResponseFingerprint : Fingerprint(
    definingClass = "Lcom/sidefeed/api/v2/comment/response/CommentResponse;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(
        "J", // commentId
        "Ljava/lang/String;", // toUserId
        "Ljava/lang/String;", // userId
        "Ljava/lang/String;", // message
        "J", // create
        "Ljava/lang/String;", // specialImageUrl
        "Lcom/sidefeed/api/v2/response/UserResponse;", // user
        "Ljava/lang/Integer;", // premierGrade
        "Ljava/lang/String;", // premierGradeImageUrl
        "Ljava/lang/Boolean;", // withTweet
        "Ljava/lang/String;", // hashTag
        "Ljava/lang/Boolean;", // isAnonymous
        "Ljava/lang/Boolean;", // isSystemComment
        "Lcom/sidefeed/api/v2/comment/response/TranslatedMessages;"
    )
)

/**
 * Opening a recording: the first argument is the movie, whose summary carries when the
 * broadcast started, which is what recording comments are timed against.
 */
object ArchiveMovieFingerprint : Fingerprint(
    definingClass = "Lst/moi/twitcasting/core/domain/archive/ArchiveRestriction\$NoRestriction;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(
        "Lst/moi/twitcasting/core/domain/archive/Movie;",
        "Ljava/util/List;", // relatedMovies
        "Ljava/util/List;", // relatedClips
        "I", // relatedClipsCount
        "Ljava/lang/String;" // secretWord
    )
)

/**
 * The recording screen. Its layout has a FrameLayout named video holding the video
 * fragment, and the controller's seek bar reports the position in seconds.
 */
object ArchiveWatchActivityFingerprint : Fingerprint(
    definingClass = "Lst/moi/twitcasting/core/presentation/archive/watch/ArchiveWatchActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(
        "Landroid/os/Bundle;"
    )
)

/**
 * The live viewing screen. Its layout has a FrameLayout named videoContainer holding the
 * video fragment, which is where the danmaku overlay is put.
 */
object LiveFragmentFingerprint : Fingerprint(
    definingClass = "Lst/moi/twitcasting/core/presentation/liveview/LiveFragment;",
    name = "onViewCreated",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(
        "Landroid/view/View;",
        "Landroid/os/Bundle;"
    )
)
