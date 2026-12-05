package app.hagiahaya.patches.slack.markdown

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_SLACK
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.hagiahaya.patches.slack.settings.addPatchedFeature
import app.hagiahaya.patches.slack.settings.settingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getFreeRegisterProvider

internal const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/slack/StandardMarkdownPatch;"

/**
 * Typeface.BOLD and Typeface.ITALIC of Android, the styles of the bold and italic spans.
 */
private const val TYPEFACE_BOLD = 1
private const val TYPEFACE_ITALIC = 2

@Suppress("unused")
val standardMarkdownPatch = patch(
    name = "Standard Markdown",
    description = "Adds an option to format messages as you type standard Markdown, such as **bold**, " +
        "*italic*, ~~strikethrough~~ and [text](link), instead of Slack markup.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SLACK)

    dependsOn(settingsPatch)

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "tagResult", "newBoldSpan", "newItalicSpan", "newStrikethroughSpan")
        addPatchedFeature("standardMarkdown")

        // R8 removed the constructors of the bold, italic and strikethrough spans, which Java code
        // cannot do without, so create them like Slack does, with the constructor of their superclass,
        // in the placeholder methods of the extension.
        fun createSpan(placeholder: Fingerprint, spanClass: String, superConstructor: String, style: Int?) {
            val (method, addedInstructions) = placeholder.method.addFreeRegisters(1)
            val provider = method.getFreeRegisterProvider(addedInstructions, 2)
            val span = provider.getFreeRegister4Bit()
            val styleRegister = provider.getFreeRegister4Bit()
            method.addInstructions(
                addedInstructions,
                """
                    new-instance v$span, $spanClass
                    ${if (style == null) "" else "const/4 v$styleRegister, $style"}
                    invoke-direct { v$span${if (style == null) "" else ", v$styleRegister"} }, $superConstructor
                    return-object v$span
                """
            )
        }

        createSpan(
            NewBoldSpanFingerprint,
            "Lslack/textformatting/spans/BoldStyleSpan;",
            "Landroid/text/style/StyleSpan;-><init>(I)V",
            TYPEFACE_BOLD,
        )
        createSpan(
            NewItalicSpanFingerprint,
            "Lslack/textformatting/spans/ItalicStyleSpan;",
            "Landroid/text/style/StyleSpan;-><init>(I)V",
            TYPEFACE_ITALIC,
        )
        createSpan(
            NewStrikethroughSpanFingerprint,
            "Lslack/textformatting/spans/StrikethroughStyleSpan;",
            "Landroid/text/style/StrikethroughSpan;-><init>()V",
            null,
        )

        // p0 (this), p1 (text), p2 (cursor) and p3 (text view) are passed on.
        MarkdownTagResultFingerprint.method.apply {
            val register = findFreeRegister(0)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p3 }, $EXTENSION_CLASS->tagResult(Lslack/services/autotag/inline/MarkdownAutoInlineTagProvider;Landroid/text/Editable;ILslack/services/slacktextview/SlackTextView${'$'}autoInlineTagView${'$'}1;)I
                    move-result v$register
                    if-ltz v$register, :format
                    return v$register
                    :format
                    nop
                """
            )
        }
    }
}
