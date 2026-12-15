package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/notifications/DeleteDownload;"

/** The Delete button on a finished download. It is named in the manifest, so it keeps its name. */
private const val RECEIVER =
    "Lcom/laurencedawson/reddit_sync/receiver/download/DeleteReceiver;"

@Suppress("unused")
val deleteDownloadPatch = bytecodePatch(
    name = "Fix deleting a download",
    description = "Makes the Delete button on a finished download delete the saved file, " +
            "and say so only when it did.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->received(Landroid/content/Context;Landroid/content/Intent;)V",
        )
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        val onReceive = mutableClassDefBy(RECEIVER).methods.singleOrNull {
            it.name == "onReceive" && it.parameterTypes.size == 2
        } ?: throw PatchException("Sync's DeleteReceiver has no onReceive")

        // The whole of what it did is done by the extension, so it returns straight away.
        onReceive.addInstructions(
            0,
            """
            invoke-static { p1, p2 }, $EXTENSION_CLASS_DESCRIPTOR->received(Landroid/content/Context;Landroid/content/Intent;)V
            return-void
            """,
        )
    }
}
