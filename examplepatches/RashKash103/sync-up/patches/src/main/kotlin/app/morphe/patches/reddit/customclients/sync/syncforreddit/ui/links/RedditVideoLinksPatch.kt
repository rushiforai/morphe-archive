package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.links

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.instagram.openLinkFingerprint
import app.morphe.patches.util.requireExtensionMethods

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/links/RedditVideoLinks;"

private const val INSTEAD_OF_METHOD = "insteadOf(Ljava/lang/String;)Ljava/lang/String;"

@Suppress("unused")
val redditVideoLinksPatch = bytecodePatch(
    name = "Play Reddit video links in Sync",
    description = "Opens a reddit.com/link/…/video/ link, a video uploaded into a post or a " +
            "comment, in Sync's own video player instead of a browser.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EXTENSION_CLASS_DESCRIPTOR->$INSTEAD_OF_METHOD")

        // At the top of where Sync is handed an address to open, both for a link tapped in the
        // app and for one arriving from outside it. Anything else comes back unchanged.
        openLinkFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->$INSTEAD_OF_METHOD
                move-result-object p1
            """,
        )
    }
}
