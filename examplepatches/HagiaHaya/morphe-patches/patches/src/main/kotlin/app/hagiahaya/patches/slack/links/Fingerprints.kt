package app.hagiahaya.patches.slack.links

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal const val RICH_TEXT_ENCODER_CLASS = "Lslack/services/textformatting/impl/encoder/RichTextEncoderImpl;"

internal const val LINK_CHUNK_CLASS = "Lslack/model/text/richtext/chunks/FormattedChunk\$LinkChunk;"

/**
 * Parameters of the constructor of a link chunk: type, style, link, text, two flags,
 * and the bit mask of the parameters left at their defaults.
 */
internal val LINK_CHUNK_PARAMETERS = listOf(
    "Ljava/lang/String;",
    "Lslack/model/text/richtext/chunks/Style;",
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Z",
    "Z",
    "I",
)

/**
 * Encodes the text of the message composer into the chunks of rich text Slack sends,
 * with a link chunk for every link span and every link it detects in the text.
 */
internal object EncodeFormattedChunksFingerprint : Fingerprint(
    definingClass = RICH_TEXT_ENCODER_CLASS,
    name = "encodeFormattedChunks",
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/lang/CharSequence;", "Z"),
    filters = listOf(
        // Every link chunk created of the text, found by its constructor call. Matched with
        // matchAllMethodIndicesForEach(), which needs exactly one filter.
        methodCall(
            definingClass = LINK_CHUNK_CLASS,
            name = "<init>",
            parameters = LINK_CHUNK_PARAMETERS,
            opcode = Opcode.INVOKE_DIRECT_RANGE,
        ),
    ),
)
