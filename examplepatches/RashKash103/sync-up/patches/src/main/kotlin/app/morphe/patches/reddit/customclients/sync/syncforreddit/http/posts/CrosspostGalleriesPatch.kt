package app.morphe.patches.reddit.customclients.sync.syncforreddit.http.posts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/http/posts/CrosspostGalleriesPatch;"

/**
 * Draws a crosspost of a gallery with its pictures.
 *
 * <p>Reddit puts a gallery's pictures only on the original, and Sync, seeing that the original
 * is a gallery, writes the crosspost as an album with no picture at all. The extension copies
 * the gallery onto the crosspost so that Sync's own gallery path draws it.
 */
@Suppress("unused")
val crosspostGalleriesPatch = bytecodePatch(
    name = "Show crossposted galleries",
    description = "Draws a crosspost of a gallery with its pictures, as the original is drawn, " +
        "rather than as a link with none.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch, interceptHttpRequests)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)
    }
}
