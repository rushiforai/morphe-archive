package app.southstar21.patches.reddit.misc.extension

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.reddit.shared.takes
import app.southstar21.patches.reddit.shared.theOnly

internal const val MAIN_ACTIVITY = "Lcom/reddit/launch/main/MainActivity;"
private const val REDDIT_HOOKS = "Lapp/southstar21/extension/reddit/RedditHooks;"

/**
 * Bundles the Reddit extension (extensions/reddit) into the app and tells it about the main activity.
 * Every Reddit patch depends on this.
 */
val redditSharedExtensionPatch = bytecodePatch {
    // Morphe Patches ship an extensions/reddit.mpe of their own (see extensions/reddit/build.gradle.kts).
    extendWith("extensions/southstar21-reddit.mpe")

    execute {
        mutableClassDefBy(MAIN_ACTIVITY).methods
            .filter { it.name == "onCreate" && it.takes("Landroid/os/Bundle;") }
            .theOnly("onCreate in the main activity")
            .addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $REDDIT_HOOKS->onMainActivityCreate(Landroid/app/Activity;)V",
            )
    }
}
