package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.display

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/display/RefreshRate;"

private const val WATCH_METHOD = "watch(Landroid/app/Application;)V"

@Suppress("unused")
val highRefreshRatePatch = bytecodePatch(
    name = "Unlock 90 or 120 Hz where Sync is held at 60",
    description = "For phones that keep apps at 60 Hz unless they ask for more: Sync asks for the " +
            "screen's highest refresh rate. Phones that already run it faster see no change.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods("$EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD")

        // Before any window exists, so the first one is asked too. Index 0 is reached by every
        // path, and the call takes nothing but the application itself.
        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->$WATCH_METHOD",
        )
    }
}
