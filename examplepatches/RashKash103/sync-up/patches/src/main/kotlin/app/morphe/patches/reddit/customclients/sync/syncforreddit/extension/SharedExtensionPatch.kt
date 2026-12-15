package app.morphe.patches.reddit.customclients.sync.syncforreddit.extension

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.hooks.initHook
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.creditRowsPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.wireCredits

private val extensionPatch = sharedExtensionPatch("syncforreddit", initHook)

/**
 * The extension, and with it the credits on Everything else: nearly every patch depends on this,
 * so it is how the credits come with whichever patches were chosen. A patch that needs no
 * extension of its own depends on it anyway for that reason.
 */
val sharedExtensionPatch = bytecodePatch(
    description = "Adds the Sync Up extension and credits.",
) {
    dependsOn(extensionPatch, creditRowsPatch)

    execute {
        wireCredits()
    }
}
