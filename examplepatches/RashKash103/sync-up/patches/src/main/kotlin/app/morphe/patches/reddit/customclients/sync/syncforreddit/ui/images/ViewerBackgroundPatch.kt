package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.images

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods

private const val EXTENSION = "Lapp/morphe/extension/syncforreddit/ui/images/ViewerBackground;"

@Suppress("unused")
val viewerBackgroundPatch = bytecodePatch(
    name = "Colorful viewer backgrounds everywhere",
    description = "Sync's Use colorful backgrounds applies however a picture is opened, so one " +
        "opened from the feed is drawn on a color from the picture, as one opened from its post is.",
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION->watch(Landroid/app/Application;)V",
            "$EXTENSION->color(Landroid/app/Activity;)I",
        )

        // Before any window exists, so the first viewer is watched too.
        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION->watch(Landroid/app/Application;)V",
        )

        // Sync's answer for the viewer's background, asked first: with Use colorful backgrounds
        // on, a viewer opened from the feed is handed no color, and the picture is sampled
        // instead. Nothing is set at index 0, so v0 is free.
        Fingerprint(
            definingClass = "Lcom/laurencedawson/reddit_sync/ui/activities/media/AbstractImageActivity;",
            name = "G0",
            parameters = emptyList(),
            returnType = "I",
        ).method.apply {
            addInstructionsWithLabels(
                0,
                """
                invoke-static { p0 }, $EXTENSION->color(Landroid/app/Activity;)I
                move-result v0
                if-eqz v0, :sync_answers_it
                return v0
                """,
                ExternalLabel("sync_answers_it", getInstruction(0)),
            )
        }
    }
}
