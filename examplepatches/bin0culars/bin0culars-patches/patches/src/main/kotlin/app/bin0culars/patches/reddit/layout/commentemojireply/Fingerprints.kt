package app.bin0culars.patches.reddit.layout.commentemojireply

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/CommentEmojiReplyPatch;"

internal object CommentLayoutPointerInputFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/comments/elements/usercomment/composables/",
    name = "invoke",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "Ljava/lang/Object;", "Landroidx/compose/ui/input/pointer/PointerInputEventHandler;"),
        ),
        string("comment_layout", location = MatchAfterWithin(3)),
    ),
)

internal object CommentRepositoryCreateMarkdownFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/comment/data/repository/",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        newInstance("Lcom/reddit/comment/data/repository/RedditCommentRepository\$createMarkdown\$1;"),
    ),
)

internal object ReceiveCommentReplyEventFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("OnReceiveCommentReplyEvent(comment="),
    ),
)
