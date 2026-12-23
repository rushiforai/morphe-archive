package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/feed/HeaderState;"

private const val LATER = "later(Landroid/view/View;Landroid/os/Parcelable;)Z"

private const val APP_BAR =
    "Lcom/laurencedawson/reddit_sync/ui/views/app_bars/PostsAppBarLayout;"

@Suppress("unused")
val keepHeaderStatePatch = bytecodePatch(
    name = "Keep the feed's header when the screen changes",
    description = "Puts the feed's header back where it was after a fold or a rotation, " +
        "rather than losing it.",
    default = true,
) {
    category("4. Feed")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EXTENSION_CLASS_DESCRIPTOR->$LATER")

        // Sync reads Material's behavior field by this name, and so does the extension.
        val material = classDefByOrNull("Lcom/google/android/material/appbar/AppBarLayout;")
            ?: throw PatchException("Material's app bar is not in the app")
        if (material.fields.none { it.name == "K" }) {
            throw PatchException("Material's app bar no longer holds its behavior in K")
        }

        Fingerprint(
            definingClass = APP_BAR,
            parameters = listOf("Landroid/os/Parcelable;"),
            returnType = "V",
            strings = listOf("OH NO MY DRAWER"),
        ).method.apply {
            // At index 0, where nothing can branch over it; v0 is free there, the method's
            // own first use of it being a write.
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->$LATER
                    move-result v0
                    if-eqz v0, :restore
                    return-void
                """,
                ExternalLabel("restore", getInstruction(0)),
            )
        }
    }
}
