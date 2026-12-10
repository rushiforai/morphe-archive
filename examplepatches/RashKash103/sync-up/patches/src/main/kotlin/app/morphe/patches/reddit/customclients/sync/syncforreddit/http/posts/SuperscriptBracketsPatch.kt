package app.morphe.patches.reddit.customclients.sync.syncforreddit.http.posts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/posts/SuperscriptBracketsPatch;"

/**
 * Corrects a superscript holding brackets, which Sync's markdown draws as broken characters.
 *
 * <p>`^(\[2\])` comes out as `\2])` — the bracket eaten, its backslash kept, and the
 * superscript's own closing parenthesis left in the words. Wikipedia's citations are written
 * exactly that way and carry a link besides, so a post quoting an article reads as though a
 * piece of the sentence had been lost.
 *
 * <p>The correction is one character: an escape is read correctly everywhere but inside a
 * superscript, and a bracket that was never escaped is read correctly everywhere, so the
 * backslash comes off a bracket that is inside one. See the extension, which carries the whole
 * table of what was measured on a device.
 */
@Suppress("unused")
val superscriptBracketsPatch = bytecodePatch(
    name = "Fix a superscript holding brackets",
    description = "Draws a superscript holding brackets, such as a Wikipedia citation marker, " +
        "as the marker rather than as broken characters.",
    default = true,
) {
    category("6. Text")

    dependsOn(sharedExtensionPatch, interceptHttpRequests)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)
    }
}
