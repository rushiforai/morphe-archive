package app.hagiahaya.patches.slack.markdown

import app.morphe.patcher.Fingerprint

/**
 * Formats the text of the message composer after the user typed the closing marker
 * of Slack markup, such as the second asterisk of *bold*.
 */
internal object MarkdownTagResultFingerprint : Fingerprint(
    definingClass = "Lslack/services/autotag/inline/MarkdownAutoInlineTagProvider;",
    name = "tagResult",
    returnType = "Z",
    parameters = listOf(
        "Landroid/text/Editable;",
        "I",
        "Lslack/services/slacktextview/SlackTextView\$autoInlineTagView\$1;",
    ),
)

/**
 * Placeholders of the extension that the patch writes the code of, as R8 removed the constructors
 * of the spans they create.
 */
internal object NewBoldSpanFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "newBoldSpan",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
)

internal object NewItalicSpanFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "newItalicSpan",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
)

internal object NewStrikethroughSpanFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "newStrikethroughSpan",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
)
