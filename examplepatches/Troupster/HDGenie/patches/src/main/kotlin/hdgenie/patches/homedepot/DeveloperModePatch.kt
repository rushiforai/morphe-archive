package hdgenie.patches.homedepot

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.rawResourcePatch
import hdgenie.patches.homedepot.Constants.HOME_DEPOT
import hdgenie.patches.homedepot.Constants.LIVE_ASSET

// The marker the extension looks for.
private val liveMarkerPatch = rawResourcePatch {
    execute {
        val asset = get(LIVE_ASSET)
        asset.parentFile?.mkdirs()
        asset.writeText("1")
    }
}

/**
 * With the marker in place, the extension reads its page scripts (the item card, the fast item
 * page and the fast search page) from the HDGenie repository each time they are used, and falls
 * back to the copies built into the patch. A pushed script change is then live without patching
 * the app again. Whoever can push to the repository decides what runs in the app's pages.
 */
@Suppress("unused")
val developerModePatch = patch(
    name = "Developer mode: live scripts",
    description = "Reads the page scripts from the HDGenie repository each time, so script changes are live " +
        "without re-patching. Leave off for normal use: the repository then controls what runs in the app's pages.",
) {
    compatibleWith(HOME_DEPOT)

    dependsOn(liveMarkerPatch)
}
