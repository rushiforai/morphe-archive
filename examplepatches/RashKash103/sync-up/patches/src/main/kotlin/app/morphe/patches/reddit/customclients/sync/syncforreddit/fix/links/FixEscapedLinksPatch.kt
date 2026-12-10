package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.links

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/links/EscapedLinks;"

private const val CLEAN_METHOD = "clean(Ljava/lang/String;)Ljava/lang/String;"

@Suppress("unused")
val fixEscapedLinksPatch = bytecodePatch(
    name = "Fix links broken by Reddit's escaping",
    description = "Opens a link whose address contains an underscore or other punctuation. " +
            "Reddit escapes those in the text it hands out, and Sync builds the link with the " +
            "backslashes still in it, so the link leads nowhere.",
    default = true,
) {
    category("6. Text")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        buildBodyFromMarkdownFingerprint.method.apply {
            // The raw text is the second of the two it is given. Named by its register rather
            // than as a parameter, since the assembler refuses a call written against one.
            val registers = implementation!!.registerCount
            val markdown = registers - 1
            if (markdown > 15) {
                throw PatchException("The text is in v$markdown, which a call cannot reach")
            }

            addInstructions(
                0,
                """
                    invoke-static { v$markdown }, $EXTENSION_CLASS_DESCRIPTOR->$CLEAN_METHOD
                    move-result-object v$markdown
                """
            )
        }
    }
}
